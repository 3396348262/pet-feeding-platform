# 流浪动物投喂调度平台

校园流浪动物投喂点管理与投喂调度系统。后端 Spring Boot + Spring MVC + MyBatis，前端 Vue 3 静态页面，无需 Node 构建。

## 功能

- 站台台账：站台名称、站台地址、早晨/中午/晚上是否投喂，支持新增、编辑、删除、分页与关键字检索
- 距离计算：按浏览器定位用 Haversine 公式计算本人与各站台的距离，列表可按距离由近到远排序
- 投喂打卡：按三餐打卡，重复点击即撤销；站台状态与投喂记录在同一事务内同步，跨天自动复位
- 智能推荐：按“未喂餐数 45% + 就近度 35% + 近 7 天关注度 20%”打分排序，并给出中文理由
- 路线规划：最近邻构造 + 2-opt 优化，输出投喂顺序、分段里程、总里程与步行耗时
- 中文检索：输入“1公里内晚上还没喂的”，解析半径、时段、是否只看未喂完，并回显识别结论
- 数据看板：今日完成率、近 7 天投喂趋势、漏喂预警、最近投喂动向
- 动物档案：为每个站台登记常驻动物（昵称、种类、性别、绝育与疫苗情况、健康备注），支持按站台筛选、关键字检索、只看可领养
- 领养公告：把动物档案发布成公告（标题、正文、联系方式、状态），支持一键标记已领养 / 重新上架，标记后自动同步动物的可领养状态

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 运行环境 | JDK 11+ |
| Web | Spring Boot 2.7.18（内嵌 Tomcat 9） |
| MVC | Spring MVC（拦截器、统一异常、参数校验） |
| 持久层 | MyBatis 2.3.1（Mapper 接口 + XML 手写 SQL） |
| 数据库 | MySQL 8（演示可用内置 H2） |
| 前端 | Vue 3.4 运行时 + 原生 CSS |

## 动物档案与领养公告接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/animals` | 动物分页列表（keyword、stationId、adoptable、page、size） |
| GET | `/api/animals/all` | 全部动物（公告下拉、站点展开用） |
| GET | `/api/animals/stats` | 档案概览（总数、可领养数、按种类分布） |
| POST / PUT / DELETE | `/api/animals`、`/api/animals/{id}` | 新增、修改、删除动物档案 |
| GET | `/api/adoptions` | 公告分页列表（keyword、status、page、size） |
| GET | `/api/adoptions/stats` | 公告状态统计（待领养 / 已领养 / 已下架） |
| POST / PUT / DELETE | `/api/adoptions`、`/api/adoptions/{id}` | 发布、修改、删除公告 |
| PATCH | `/api/adoptions/{id}/status?status=OPEN\|DONE\|CLOSED` | 标记已领养、重新上架、下架 |

业务约束：同一只动物同时只能有一条“待领养”公告；公告置为已领养时自动把动物档案改为不可领养；动物还有公告时不允许删除档案。

## 目录

```
src/main/java/com/lisenhang/petfeeding/
├── common/      Result、BusinessException、全局异常处理
├── config/      WebConfig、AuthInterceptor、UserContext
├── controller/  Auth、Station、Plan、Dashboard、Animal、Adoption
├── dto/         22 个传输对象
├── entity/      User、Station、FeedRecord、Animal、Adoption
├── mapper/      UserMapper、StationMapper、FeedRecordMapper、AnimalMapper、AdoptionMapper
└── service/     Auth、Station、Geo、Plan、SmartQuery、Dashboard、Animal、Adoption
db/init.sql      MySQL 建库建表与示例数据
db/upgrade-动物档案与领养公告.sql   在已有库上补建两张新表的增量脚本
docs/            代码说明文档与运行截图
```

## 运行

1. 导入数据库：`mysql -u root -p < db/init.sql`（或在 SQLyog 中执行）
2. 修改 `src/main/resources/application.yml` 中的数据库账号密码
3. 构建并启动：

```bash
mvn clean package -DskipTests
java -jar target/pet-feeding-platform.jar
```

4. 浏览器打开 http://localhost:8080

Windows 下也可直接双击 `启动平台.bat`，按菜单选择 MySQL 模式或演示模式（内置 H2，无需安装 MySQL）。

## 演示账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| admin | 123456 | 管理员 |
| volunteer | 123456 | 志愿者 |

## 说明

本项目为智能系统开发课程期末大作业，申报轨道 B（AI 辅助）。系统设计、数据模型、算法参数与界面打磨由本人完成，AI 参与工程骨架与样板代码。

## Git 仓库

远程仓库（公开）：https://github.com/3396348262/pet-feeding-platform

```bash
git clone https://github.com/3396348262/pet-feeding-platform.git
```
