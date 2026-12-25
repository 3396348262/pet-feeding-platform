/**
 * 流浪动物投喂调度平台 —— 前端逻辑（Vue 3，由 Spring Boot 静态资源提供，无需构建）
 * 后端接口统一前缀 /api，除登录外都需要请求头 X-Token
 */
const { createApp } = Vue;
const TOKEN_KEY = 'pet_feeding_token';
const USER_KEY = 'pet_feeding_user';

/** 请求封装：自动带 token，统一解析 Result，401 时退回登录页 */
async function api(url, options = {}) {
    const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
        headers['X-Token'] = token;
    }
    const resp = await fetch(url, Object.assign({}, options, { headers }));
    if (!resp.ok) {
        throw new Error('请求失败（HTTP ' + resp.status + '）');
    }
    const body = await resp.json();
    if (body.code === 401) {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
        window.dispatchEvent(new CustomEvent('auth-expired'));
        throw new Error(body.msg || '登录已失效');
    }
    if (body.code !== 200) {
        throw new Error(body.msg || '操作失败');
    }
    return body.data;
}

function emptyForm() {
    return {
        id: null,
        stationName: '',
        stationAddress: '',
        morningFed: false,
        noonFed: false,
        eveningFed: false,
        latitude: '',
        longitude: ''
    };
}

/** 动物档案表单，stationId 用空串表示“未选择”，提交前再转数字 */
function emptyAnimalForm() {
    return {
        id: null,
        stationId: '',
        animalName: '',
        species: '猫',
        gender: '未知',
        sterilized: false,
        vaccinated: false,
        healthNote: '',
        adoptable: false
    };
}

/** 领养公告表单 */
function emptyAdoptionForm() {
    return {
        id: null,
        animalId: '',
        title: '',
        description: '',
        contact: '',
        status: 'OPEN'
    };
}

createApp({
    data() {
        return {
            token: localStorage.getItem(TOKEN_KEY) || '',
            user: JSON.parse(localStorage.getItem(USER_KEY) || '{}'),
            view: 'work',
            todayText: '',

            login: { username: '', password: '', loading: false, error: '' },

            myLocation: null,
            locating: false,

            stats: { total: 0, complete: 0, pending: 0, coverage: 0, nearestName: null, nearestText: null },
            all: [],
            loadingStations: false,
            onlyUnfed: false,

            stations: [],
            page: { page: 1, size: 8, total: 0 },
            query: { keyword: '', sort: 'distance', unfedOnly: false },
            debounceTimer: null,

            recommend: [],
            loadingPlan: false,
            route: null,
            routing: false,

            dashboard: null,
            loadingDashboard: false,

            smartQuery: '',
            smartResult: null,
            smartLoading: false,

            formVisible: false,
            form: emptyForm(),
            errors: {},
            geoMessage: '',
            resolving: false,
            submitting: false,
            deleteTarget: null,
            deleting: false,
            busyId: null,

            /* 动物档案 */
            stationOptions: [],
            animals: [],
            animalPage: { page: 1, size: 8, total: 0 },
            animalQuery: { keyword: '', stationId: '', adoptable: false },
            animalStats: {},
            animalOptions: [],
            loadingAnimals: false,
            animalDebounceTimer: null,
            animalFormVisible: false,
            animalForm: emptyAnimalForm(),
            animalErrors: {},
            submittingAnimal: false,

            /* 领养公告 */
            adoptions: [],
            adoptPage: { page: 1, size: 9, total: 0 },
            adoptQuery: { keyword: '', status: '' },
            adoptStats: {},
            loadingAdoptions: false,
            adoptDebounceTimer: null,
            adoptionFormVisible: false,
            adoptionForm: emptyAdoptionForm(),
            adoptionErrors: {},
            submittingAdoption: false,

            toast: { text: '', type: 'ok' },
            toastTimer: null
        };
    },

    computed: {
        viewTitle() {
            return {
                work: '今日工作台',
                stations: '站台管理',
                animals: '动物档案',
                adoptions: '领养公告',
                dashboard: '数据看板'
            }[this.view];
        },
        animalTotalPages() {
            return Math.max(1, Math.ceil(this.animalPage.total / this.animalPage.size));
        },
        adoptTotalPages() {
            return Math.max(1, Math.ceil(this.adoptPage.total / this.adoptPage.size));
        },
        myLocationText() {
            return this.myLocation ? this.myLocation.lat.toFixed(4) + ', ' + this.myLocation.lng.toFixed(4) : '';
        },
        workStations() {
            return this.onlyUnfed ? this.all.filter(s => !s.complete) : this.all;
        },
        totalPages() {
            return Math.max(1, Math.ceil(this.page.total / this.page.size));
        },
        totalFeeds() {
            if (!this.dashboard) {
                return 0;
            }
            return this.dashboard.trend.reduce((sum, t) => sum + t.count, 0);
        },
        maxTrend() {
            if (!this.dashboard) {
                return 1;
            }
            return Math.max(1, ...this.dashboard.trend.map(t => t.count));
        }
    },

    mounted() {
        const d = new Date();
        this.todayText = d.getFullYear() + ' 年 ' + (d.getMonth() + 1) + ' 月 ' + d.getDate() + ' 日 · ' +
            ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()];

        // 演示/分享用：URL 带 ?lat=&lng= 时直接采用该坐标（无法授权定位的环境也能展示距离）
        const params = new URLSearchParams(location.search);
        const lat = parseFloat(params.get('lat'));
        const lng = parseFloat(params.get('lng'));
        if (!isNaN(lat) && !isNaN(lng)) {
            this.myLocation = { lat, lng };
        }

        window.addEventListener('auth-expired', () => {
            this.token = '';
            this.user = {};
            this.showToast('登录已失效，请重新登录', 'err');
        });

        if (this.token) {
            this.bootstrap();
        }
    },

    methods: {
        /* ------------------------------------------------ 登录 */
        async doLogin() {
            this.login.error = '';
            if (!this.login.username.trim() || !this.login.password) {
                this.login.error = '请输入账号和密码';
                return;
            }
            this.login.loading = true;
            try {
                const data = await api('/api/auth/login', {
                    method: 'POST',
                    body: JSON.stringify({
                        username: this.login.username.trim(),
                        password: this.login.password
                    })
                });
                localStorage.setItem(TOKEN_KEY, data.token);
                localStorage.setItem(USER_KEY, JSON.stringify({
                    userId: data.userId,
                    username: data.username,
                    realName: data.realName,
                    role: data.role
                }));
                this.token = data.token;
                this.user = data;
                this.login.password = '';
                await this.bootstrap();
            } catch (e) {
                this.login.error = e.message;
            } finally {
                this.login.loading = false;
            }
        },

        async logout() {
            try {
                await api('/api/auth/logout', { method: 'POST' });
            } catch (e) {
                /* 退出失败也继续清理本地状态 */
            }
            localStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(USER_KEY);
            this.token = '';
            this.user = {};
            this.all = [];
            this.dashboard = null;
        },

        async bootstrap() {
            await Promise.all([this.loadStats(), this.loadWorkList(), this.loadPlan()]);
        },

        /* ------------------------------------------------ 数据加载 */
        pos() {
            if (!this.myLocation) {
                return '';
            }
            return '&lat=' + this.myLocation.lat + '&lng=' + this.myLocation.lng;
        },

        async loadStats() {
            try {
                const data = await api('/api/stations/stats?' + this.pos().replace(/^&/, ''));
                this.stats = Object.assign({ coverage: 0 }, data);
            } catch (e) {
                this.showToast(e.message, 'err');
            }
        },

        async loadWorkList() {
            this.loadingStations = true;
            try {
                this.all = await api('/api/stations/all?' + this.pos().replace(/^&/, ''));
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.loadingStations = false;
            }
        },

        async loadStations() {
            this.loadingStations = true;
            try {
                const params = new URLSearchParams();
                params.set('page', this.page.page);
                params.set('size', this.page.size);
                params.set('sort', this.query.sort);
                if (this.query.keyword.trim()) {
                    params.set('keyword', this.query.keyword.trim());
                }
                if (this.query.unfedOnly) {
                    params.set('unfedOnly', 'true');
                }
                if (this.myLocation) {
                    params.set('lat', this.myLocation.lat);
                    params.set('lng', this.myLocation.lng);
                }
                const data = await api('/api/stations?' + params.toString());
                this.stations = data.list;
                this.page.total = data.total;
                this.page.page = data.page;
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.loadingStations = false;
            }
        },

        async loadPlan() {
            this.loadingPlan = true;
            try {
                this.recommend = await api('/api/plan/recommend?' + this.pos().replace(/^&/, '') + '&limit=6');
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.loadingPlan = false;
            }
        },

        async loadDashboard() {
            this.loadingDashboard = true;
            try {
                this.dashboard = await api('/api/dashboard?' + this.pos().replace(/^&/, ''));
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.loadingDashboard = false;
            }
        },

        async switchView(view) {
            this.view = view;
            if (view === 'stations') {
                await this.loadStations();
            } else if (view === 'animals') {
                this.stationOptions = this.all.length ? this.all : await this.loadStationOptions();
                await Promise.all([this.loadAnimals(), this.loadAnimalStats()]);
            } else if (view === 'adoptions') {
                this.stationOptions = this.all.length ? this.all : await this.loadStationOptions();
                await Promise.all([this.loadAdoptions(), this.loadAdoptionStats(), this.loadAnimalStats()]);
            } else if (view === 'dashboard') {
                await this.loadDashboard();
            } else {
                await this.bootstrap();
            }
        },

        reloadStations() {
            this.page.page = 1;
            this.loadStations();
        },

        debouncedLoad() {
            clearTimeout(this.debounceTimer);
            this.debounceTimer = setTimeout(() => this.reloadStations(), 300);
        },

        goPage(p) {
            this.page.page = p;
            this.loadStations();
        },

        barHeight(count) {
            return Math.max(6, Math.round(count / this.maxTrend * 120)) + 'px';
        },

        /* ------------------------------------------------ 定位 */
        locateMe() {
            if (!navigator.geolocation) {
                this.showToast('当前浏览器不支持定位，请使用 Chrome 或 Edge', 'err');
                return;
            }
            this.locating = true;
            navigator.geolocation.getCurrentPosition(
                pos => {
                    this.myLocation = { lat: pos.coords.latitude, lng: pos.coords.longitude };
                    this.locating = false;
                    this.showToast('定位成功，距离已按当前位置重新计算', 'ok');
                    this.bootstrap();
                    if (this.view === 'stations') {
                        this.loadStations();
                    }
                    if (this.view === 'dashboard') {
                        this.loadDashboard();
                    }
                },
                err => {
                    this.locating = false;
                    const tips = {
                        1: '你拒绝了定位权限，请在浏览器地址栏左侧重新允许',
                        2: '暂时无法获取位置，请检查系统定位服务',
                        3: '定位超时，请重试'
                    };
                    this.showToast(tips[err.code] || '定位失败，请重试', 'err');
                },
                { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
            );
        },

        /* ------------------------------------------------ 打卡 */
        async toggleFeed(station, period) {
            this.busyId = station.id;
            try {
                await api('/api/stations/' + station.id + '/feed?period=' + period, { method: 'PATCH' });
                await Promise.all([this.loadWorkList(), this.loadStats(), this.loadPlan()]);
                if (this.view === 'stations') {
                    await this.loadStations();
                }
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.busyId = null;
            }
        },

        /* ------------------------------------------------ 智能检索 */
        async runSmartQuery() {
            if (!this.smartQuery.trim()) {
                this.showToast('请输入查询内容', 'err');
                return;
            }
            this.smartLoading = true;
            try {
                const params = new URLSearchParams();
                params.set('q', this.smartQuery.trim());
                if (this.myLocation) {
                    params.set('lat', this.myLocation.lat);
                    params.set('lng', this.myLocation.lng);
                }
                this.smartResult = await api('/api/stations/smart-search?' + params.toString());
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.smartLoading = false;
            }
        },

        clearSmartQuery() {
            this.smartResult = null;
            this.smartQuery = '';
        },

        /* ------------------------------------------------ 路线 */
        async planRoute() {
            if (!this.myLocation) {
                this.showToast('请先获取当前位置，再生成路线', 'err');
                return;
            }
            this.routing = true;
            try {
                this.route = await api('/api/plan/route?lat=' + this.myLocation.lat + '&lng=' + this.myLocation.lng);
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.routing = false;
            }
        },

        /* ------------------------------------------------ 新增 / 编辑 */
        openCreate() {
            this.form = emptyForm();
            this.errors = {};
            this.geoMessage = '';
            this.formVisible = true;
        },

        openEdit(s) {
            this.form = {
                id: s.id,
                stationName: s.stationName,
                stationAddress: s.stationAddress,
                morningFed: s.morningFed,
                noonFed: s.noonFed,
                eveningFed: s.eveningFed,
                latitude: s.latitude == null ? '' : s.latitude,
                longitude: s.longitude == null ? '' : s.longitude
            };
            this.errors = {};
            this.geoMessage = '';
            this.formVisible = true;
        },

        closeForm() {
            this.formVisible = false;
        },

        validateForm() {
            const errors = {};
            if (!this.form.stationName.trim()) {
                errors.stationName = '站台名称不能为空';
            } else if (this.form.stationName.trim().length > 32) {
                errors.stationName = '站台名称不能超过 32 个字符';
            }
            if (!this.form.stationAddress.trim()) {
                errors.stationAddress = '站台地址不能为空';
            }
            if ((this.form.latitude === '' && this.form.longitude !== '')
                || (this.form.latitude !== '' && this.form.longitude === '')) {
                this.geoMessage = '纬度和经度需要同时填写';
                return false;
            }
            this.errors = errors;
            return Object.keys(errors).length === 0;
        },

        async submitForm() {
            if (!this.validateForm()) {
                this.showToast('请先补全必填项', 'err');
                return;
            }
            this.submitting = true;
            const payload = {
                stationName: this.form.stationName.trim(),
                stationAddress: this.form.stationAddress.trim(),
                morningFed: this.form.morningFed,
                noonFed: this.form.noonFed,
                eveningFed: this.form.eveningFed,
                latitude: this.form.latitude === '' ? null : Number(this.form.latitude),
                longitude: this.form.longitude === '' ? null : Number(this.form.longitude)
            };
            try {
                if (this.form.id) {
                    await api('/api/stations/' + this.form.id, { method: 'PUT', body: JSON.stringify(payload) });
                    this.showToast('站台已更新', 'ok');
                } else {
                    await api('/api/stations', { method: 'POST', body: JSON.stringify(payload) });
                    this.showToast('站台已添加', 'ok');
                }
                this.formVisible = false;
                await this.bootstrap();
                if (this.view === 'stations') {
                    await this.loadStations();
                }
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.submitting = false;
            }
        },

        async resolveAddress() {
            if (!this.form.stationAddress.trim()) {
                this.showToast('请先填写站台地址', 'err');
                return;
            }
            this.resolving = true;
            this.geoMessage = '';
            try {
                const point = await api('/api/stations/geocode?address=' + encodeURIComponent(this.form.stationAddress.trim()));
                this.form.latitude = Number(point.latitude.toFixed(6));
                this.form.longitude = Number(point.longitude.toFixed(6));
                this.geoMessage = '解析成功（来源：' + (point.source === 'amap' ? '高德地图' : 'OpenStreetMap') + '）';
            } catch (e) {
                this.geoMessage = e.message;
            } finally {
                this.resolving = false;
            }
        },

        useMyLocation() {
            const fill = (lat, lng) => {
                this.form.latitude = Number(lat.toFixed(6));
                this.form.longitude = Number(lng.toFixed(6));
                this.geoMessage = '已用当前定位作为站台坐标';
            };
            if (this.myLocation) {
                fill(this.myLocation.lat, this.myLocation.lng);
                return;
            }
            if (!navigator.geolocation) {
                this.geoMessage = '当前浏览器不支持定位';
                return;
            }
            this.locating = true;
            navigator.geolocation.getCurrentPosition(
                pos => {
                    this.locating = false;
                    this.myLocation = { lat: pos.coords.latitude, lng: pos.coords.longitude };
                    fill(pos.coords.latitude, pos.coords.longitude);
                },
                err => {
                    this.locating = false;
                    this.geoMessage = err.code === 1 ? '你拒绝了定位权限' : '定位失败，请重试';
                },
                { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
            );
        },

        /* ------------------------------------------------ 动物档案 */
        async loadStationOptions() {
            try {
                this.stationOptions = await api('/api/stations/all');
                return this.stationOptions;
            } catch (e) {
                this.showToast(e.message, 'err');
                return [];
            }
        },

        async loadAnimalStats() {
            try {
                this.animalStats = await api('/api/animals/stats');
            } catch (e) {
                this.showToast(e.message, 'err');
            }
        },

        async loadAnimals() {
            this.loadingAnimals = true;
            try {
                const params = new URLSearchParams();
                params.set('page', this.animalPage.page);
                params.set('size', this.animalPage.size);
                if (this.animalQuery.keyword.trim()) {
                    params.set('keyword', this.animalQuery.keyword.trim());
                }
                if (this.animalQuery.stationId !== '' && this.animalQuery.stationId !== null) {
                    params.set('stationId', this.animalQuery.stationId);
                }
                if (this.animalQuery.adoptable) {
                    params.set('adoptable', 'true');
                }
                const data = await api('/api/animals?' + params.toString());
                this.animals = data.list;
                this.animalPage.total = data.total;
                this.animalPage.page = data.page;
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.loadingAnimals = false;
            }
        },

        reloadAnimals() {
            this.animalPage.page = 1;
            this.loadAnimals();
        },

        debouncedAnimals() {
            clearTimeout(this.animalDebounceTimer);
            this.animalDebounceTimer = setTimeout(() => this.reloadAnimals(), 300);
        },

        animalsGoPage(p) {
            this.animalPage.page = p;
            this.loadAnimals();
        },

        openAnimalCreate() {
            this.animalForm = emptyAnimalForm();
            if (this.animalQuery.stationId !== '') {
                this.animalForm.stationId = this.animalQuery.stationId;
            }
            this.animalErrors = {};
            this.animalFormVisible = true;
        },

        openAnimalEdit(a) {
            this.animalForm = {
                id: a.id,
                stationId: a.stationId,
                animalName: a.animalName,
                species: a.species,
                gender: a.gender || '未知',
                sterilized: a.sterilized,
                vaccinated: a.vaccinated,
                healthNote: a.healthNote,
                adoptable: a.adoptable
            };
            this.animalErrors = {};
            this.animalFormVisible = true;
        },

        closeAnimalForm() {
            this.animalFormVisible = false;
        },

        validateAnimalForm() {
            const errors = {};
            if (this.animalForm.stationId === '' || this.animalForm.stationId === null) {
                errors.stationId = '请选择所属站台';
            }
            if (!this.animalForm.animalName.trim()) {
                errors.animalName = '动物昵称不能为空';
            }
            this.animalErrors = errors;
            return Object.keys(errors).length === 0;
        },

        async submitAnimalForm() {
            if (!this.validateAnimalForm()) {
                this.showToast('请先补全必填项', 'err');
                return;
            }
            this.submittingAnimal = true;
            const payload = {
                stationId: Number(this.animalForm.stationId),
                animalName: this.animalForm.animalName.trim(),
                species: this.animalForm.species,
                gender: this.animalForm.gender,
                sterilized: this.animalForm.sterilized,
                vaccinated: this.animalForm.vaccinated,
                healthNote: this.animalForm.healthNote.trim(),
                adoptable: this.animalForm.adoptable
            };
            try {
                if (this.animalForm.id) {
                    await api('/api/animals/' + this.animalForm.id, { method: 'PUT', body: JSON.stringify(payload) });
                    this.showToast('动物档案已更新', 'ok');
                } else {
                    await api('/api/animals', { method: 'POST', body: JSON.stringify(payload) });
                    this.showToast('动物档案已添加', 'ok');
                }
                this.animalFormVisible = false;
                await Promise.all([this.loadAnimals(), this.loadAnimalStats()]);
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.submittingAnimal = false;
            }
        },

        askDeleteAnimal(a) {
            this.deleteTarget = {
                type: 'animal',
                id: a.id,
                name: a.animalName,
                title: '删除动物档案',
                hint: '该动物的档案会从列表中移除，操作不可撤销。'
            };
        },

        /* ------------------------------------------------ 领养公告 */
        async loadAdoptionStats() {
            try {
                this.adoptStats = await api('/api/adoptions/stats');
            } catch (e) {
                this.showToast(e.message, 'err');
            }
        },

        async loadAdoptions() {
            this.loadingAdoptions = true;
            try {
                const params = new URLSearchParams();
                params.set('page', this.adoptPage.page);
                params.set('size', this.adoptPage.size);
                if (this.adoptQuery.keyword.trim()) {
                    params.set('keyword', this.adoptQuery.keyword.trim());
                }
                if (this.adoptQuery.status) {
                    params.set('status', this.adoptQuery.status);
                }
                const data = await api('/api/adoptions?' + params.toString());
                this.adoptions = data.list;
                this.adoptPage.total = data.total;
                this.adoptPage.page = data.page;
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.loadingAdoptions = false;
            }
        },

        reloadAdoptions() {
            this.adoptPage.page = 1;
            this.loadAdoptions();
        },

        debouncedAdoptions() {
            clearTimeout(this.adoptDebounceTimer);
            this.adoptDebounceTimer = setTimeout(() => this.reloadAdoptions(), 300);
        },

        adoptionsGoPage(p) {
            this.adoptPage.page = p;
            this.loadAdoptions();
        },

        /** 动物下拉：只取一次，发布公告时复用 */
        async ensureAnimalOptions() {
            if (this.animalOptions.length) {
                return;
            }
            try {
                this.animalOptions = await api('/api/animals/all');
            } catch (e) {
                this.showToast(e.message, 'err');
            }
        },

        async openAdoptionCreate() {
            await this.ensureAnimalOptions();
            this.adoptionForm = emptyAdoptionForm();
            this.adoptionErrors = {};
            this.adoptionFormVisible = true;
        },

        async openAdoptionEdit(ad) {
            await this.ensureAnimalOptions();
            this.adoptionForm = {
                id: ad.id,
                animalId: ad.animalId,
                title: ad.title,
                description: ad.description,
                contact: ad.contact,
                status: ad.status
            };
            this.adoptionErrors = {};
            this.adoptionFormVisible = true;
        },

        closeAdoptionForm() {
            this.adoptionFormVisible = false;
        },

        validateAdoptionForm() {
            const errors = {};
            if (this.adoptionForm.animalId === '' || this.adoptionForm.animalId === null) {
                errors.animalId = '请选择要领养的动物';
            }
            if (!this.adoptionForm.title.trim()) {
                errors.title = '公告标题不能为空';
            }
            if (!this.adoptionForm.contact.trim()) {
                errors.contact = '请留下联系方式';
            }
            this.adoptionErrors = errors;
            return Object.keys(errors).length === 0;
        },

        async submitAdoptionForm() {
            if (!this.validateAdoptionForm()) {
                this.showToast('请先补全必填项', 'err');
                return;
            }
            this.submittingAdoption = true;
            const payload = {
                animalId: Number(this.adoptionForm.animalId),
                title: this.adoptionForm.title.trim(),
                description: this.adoptionForm.description.trim(),
                contact: this.adoptionForm.contact.trim(),
                status: this.adoptionForm.status
            };
            try {
                if (this.adoptionForm.id) {
                    await api('/api/adoptions/' + this.adoptionForm.id, { method: 'PUT', body: JSON.stringify(payload) });
                    this.showToast('领养公告已更新', 'ok');
                } else {
                    await api('/api/adoptions', { method: 'POST', body: JSON.stringify(payload) });
                    this.showToast('领养公告已发布', 'ok');
                }
                this.adoptionFormVisible = false;
                await Promise.all([this.loadAdoptions(), this.loadAdoptionStats(), this.loadAnimalStats()]);
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.submittingAdoption = false;
            }
        },

        async changeAdoptionStatus(ad, status) {
            try {
                await api('/api/adoptions/' + ad.id + '/status?status=' + status, { method: 'PATCH' });
                this.showToast(status === 'DONE' ? '已标记为领养成功' : '公告已重新上架', 'ok');
                await Promise.all([this.loadAdoptions(), this.loadAdoptionStats(), this.loadAnimalStats()]);
            } catch (e) {
                this.showToast(e.message, 'err');
            }
        },

        askDeleteAdoption(ad) {
            this.deleteTarget = {
                type: 'adoption',
                id: ad.id,
                name: ad.title,
                title: '删除领养公告',
                hint: '删除后公告不再展示，操作不可撤销。'
            };
        },

        /* ------------------------------------------------ 删除 */
        askDelete(s) {
            this.deleteTarget = {
                type: 'station',
                id: s.id,
                name: s.stationName,
                title: '删除站台',
                hint: '该站台的历史投喂记录也会一并清除，操作不可撤销。'
            };
        },

        async doDelete() {
            if (!this.deleteTarget) {
                return;
            }
            const target = this.deleteTarget;
            const urls = { station: '/api/stations/', animal: '/api/animals/', adoption: '/api/adoptions/' };
            this.deleting = true;
            try {
                await api((urls[target.type] || urls.station) + target.id, { method: 'DELETE' });
                this.deleteTarget = null;
                if (target.type === 'animal') {
                    this.showToast('动物档案已删除', 'ok');
                    await Promise.all([this.loadAnimals(), this.loadAnimalStats()]);
                } else if (target.type === 'adoption') {
                    this.showToast('领养公告已删除', 'ok');
                    await Promise.all([this.loadAdoptions(), this.loadAdoptionStats(), this.loadAnimalStats()]);
                } else {
                    this.showToast('站台已删除', 'ok');
                    await this.bootstrap();
                    if (this.view === 'stations') {
                        await this.loadStations();
                    }
                }
            } catch (e) {
                this.showToast(e.message, 'err');
            } finally {
                this.deleting = false;
            }
        },

        showToast(text, type) {
            this.toast = { text, type: type || 'ok' };
            clearTimeout(this.toastTimer);
            this.toastTimer = setTimeout(() => {
                this.toast.text = '';
            }, 2600);
        }
    }
}).mount('#app');
