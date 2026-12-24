-- =====================================================================
-- 流浪动物投喂调度平台 —— 数据库初始化脚本（MySQL 8）
-- 使用方式：mysql -u root -p < init.sql
-- 或在 SQLyog / Navicat 中整段执行
-- 说明：包含建库、建表、索引、测试账号与 7 天示例数据
-- =====================================================================

CREATE DATABASE IF NOT EXISTS pet_feeding
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE pet_feeding;

DROP TABLE IF EXISTS t_feed_record;
DROP TABLE IF EXISTS t_station;
DROP TABLE IF EXISTS t_user;

-- ---------------------------------------------------------------------
-- 志愿者账号：password 为 SHA-256 摘要（示例账号密码均为 123456）
-- ---------------------------------------------------------------------
CREATE TABLE t_user
(
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '用户编号',
    username    VARCHAR(32) NOT NULL COMMENT '登录账号',
    password    CHAR(64)    NOT NULL COMMENT 'SHA-256 密码摘要',
    real_name   VARCHAR(32) NOT NULL COMMENT '姓名',
    role        VARCHAR(16) NOT NULL DEFAULT 'VOLUNTEER' COMMENT '角色：ADMIN / VOLUNTEER',
    create_time DATETIME    NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '志愿者账号表';

-- ---------------------------------------------------------------------
-- 投喂站台：四个业务属性 + 坐标 + 当日状态日期
-- ---------------------------------------------------------------------
CREATE TABLE t_station
(
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '站台编号',
    station_name    VARCHAR(32)  NOT NULL COMMENT '站台名称',
    station_address VARCHAR(128) NOT NULL COMMENT '站台地址',
    morning_fed     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '早晨是否投喂',
    noon_fed        TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '中午是否投喂',
    evening_fed     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '晚上是否投喂',
    latitude        DOUBLE       NULL COMMENT '纬度（距离计算用）',
    longitude       DOUBLE       NULL COMMENT '经度（距离计算用）',
    state_date      DATE         NULL COMMENT '三餐状态所属日期，跨天自动复位',
    last_feed_time  DATETIME     NULL COMMENT '最后一次投喂时间',
    create_by       BIGINT       NULL COMMENT '创建人',
    create_time     DATETIME     NOT NULL COMMENT '创建时间',
    update_time     DATETIME     NOT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_station_name (station_name),
    KEY idx_station_state_date (state_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '投喂站台表';

-- ---------------------------------------------------------------------
-- 投喂记录：某站台某天某餐已投喂；撤销打卡即删除记录
-- 数据看板的 7 天趋势与漏喂预警都由这张表统计得到
-- ---------------------------------------------------------------------
CREATE TABLE t_feed_record
(
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '记录编号',
    station_id  BIGINT      NOT NULL COMMENT '站台编号',
    feed_date   DATE        NOT NULL COMMENT '投喂日期',
    period      VARCHAR(8)  NOT NULL COMMENT '时段：morning / noon / evening',
    operator_id BIGINT      NULL COMMENT '操作人',
    feed_time   DATETIME    NOT NULL COMMENT '投喂时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_record (station_id, feed_date, period),
    KEY idx_record_date (feed_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '投喂记录表';

-- ---------------------------------------------------------------------
-- 账号（123456 的 SHA-256 摘要）
-- ---------------------------------------------------------------------
INSERT INTO t_user (username, password, real_name, role, create_time)
VALUES ('admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李森航', 'ADMIN', NOW()),
       ('volunteer', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王小雨', 'VOLUNTEER', NOW());

-- ---------------------------------------------------------------------
-- 站台示例数据（坐标为信阳师范学院周边大致位置，便于演示距离排序）
-- ---------------------------------------------------------------------
INSERT INTO t_station (station_name, station_address, morning_fed, noon_fed, evening_fed,
                       latitude, longitude, state_date, last_feed_time, create_by, create_time, update_time)
VALUES ('图书馆后门投喂点', '河南省信阳市浉河区信阳师范学院图书馆', 1, 1, 1, 32.147300, 114.091900, CURDATE(), TIMESTAMP(CURDATE(), '18:05:00'), 1, NOW(), NOW()),
       ('一食堂旁小树林', '河南省信阳市浉河区信阳师范学院第一食堂', 1, 1, 0, 32.145100, 114.088800, CURDATE(), TIMESTAMP(CURDATE(), '12:10:00'), 1, NOW(), NOW()),
       ('北门快递驿站角落', '河南省信阳市浉河区信阳师范学院北门', 0, 0, 0, 32.151200, 114.094200, CURDATE(), NULL, 1, NOW(), NOW()),
       ('教师公寓花坛', '河南省信阳市浉河区信阳师范学院教师公寓', 1, 0, 0, 32.149500, 114.086500, CURDATE(), NOW(), 2, NOW(), NOW()),
       ('东操场围栏边', '河南省信阳市浉河区信阳师范学院东操场', 0, 0, 0, 32.143800, 114.095600, CURDATE(), NULL, 2, NOW(), NOW()),
       ('南门旧车库门口', '河南省信阳市浉河区信阳师范学院南门', 0, 1, 0, 32.142000, 114.089000, CURDATE(), NOW(), 2, NOW(), NOW());

-- ---------------------------------------------------------------------
-- 今日投喂记录（与上面三餐状态保持一致）
-- ---------------------------------------------------------------------
INSERT INTO t_feed_record (station_id, feed_date, period, operator_id, feed_time)
VALUES (1, CURDATE(), 'morning', 1, TIMESTAMP(CURDATE(), '07:25:00')),
       (1, CURDATE(), 'noon', 1, TIMESTAMP(CURDATE(), '12:10:00')),
       (1, CURDATE(), 'evening', 1, TIMESTAMP(CURDATE(), '18:05:00')),
       (2, CURDATE(), 'morning', 1, TIMESTAMP(CURDATE(), '07:25:00')),
       (2, CURDATE(), 'noon', 1, TIMESTAMP(CURDATE(), '12:10:00')),
       (4, CURDATE(), 'morning', 2, TIMESTAMP(CURDATE(), '07:25:00')),
       (6, CURDATE(), 'noon', 2, TIMESTAMP(CURDATE(), '12:10:00'));

-- ---------------------------------------------------------------------
-- 近 6 天历史记录：让趋势图与“漏喂预警”有真实数据
-- 1、2、4 号站台保持较好；3、5 号长期没人投喂
-- ---------------------------------------------------------------------
INSERT INTO t_feed_record (station_id, feed_date, period, operator_id, feed_time)
VALUES
    (1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '07:25:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'noon', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '12:10:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'evening', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '18:05:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '07:25:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'noon', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '12:10:00')),
    (4, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'morning', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '07:25:00')),

    (1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '07:25:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'noon', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '12:10:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'evening', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '18:05:00')),
    (4, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'morning', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '07:25:00')),
    (4, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'noon', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '12:10:00')),

    (1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '07:25:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'noon', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '12:10:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'evening', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '18:05:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '07:25:00')),
    (4, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'morning', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '07:25:00')),

    (1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '07:25:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'noon', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '12:10:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'morning', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '07:25:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'noon', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '12:10:00')),

    (1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '07:25:00')),
    (1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'evening', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '18:05:00')),
    (4, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'noon', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '12:10:00')),

    (1, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '07:25:00')),
    (2, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'morning', 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '07:25:00')),
    (4, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'evening', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '18:05:00')),

    -- 5 号站台只在 4 天前被喂过一次，3 号站台一次都没有 → 触发预警
    (5, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'noon', 2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '12:10:00'));

SELECT COUNT(*) AS station_count FROM t_station;
SELECT COUNT(*) AS record_count FROM t_feed_record;
