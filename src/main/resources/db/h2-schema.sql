-- 自测用 H2 建表脚本（结构与 db/init.sql 的 MySQL 版本一致，仅去掉 MySQL 专有语法）
DROP TABLE IF EXISTS t_feed_record;
DROP TABLE IF EXISTS t_station;
DROP TABLE IF EXISTS t_user;

CREATE TABLE t_user
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(32) NOT NULL UNIQUE,
    password    CHAR(64)    NOT NULL,
    real_name   VARCHAR(32) NOT NULL,
    role        VARCHAR(16) NOT NULL DEFAULT 'VOLUNTEER',
    create_time TIMESTAMP   NOT NULL
);

CREATE TABLE t_station
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    station_name    VARCHAR(32)  NOT NULL UNIQUE,
    station_address VARCHAR(128) NOT NULL,
    morning_fed     TINYINT      NOT NULL DEFAULT 0,
    noon_fed        TINYINT      NOT NULL DEFAULT 0,
    evening_fed     TINYINT      NOT NULL DEFAULT 0,
    latitude        DOUBLE,
    longitude       DOUBLE,
    state_date      DATE,
    last_feed_time  TIMESTAMP,
    create_by       BIGINT,
    create_time     TIMESTAMP NOT NULL,
    update_time     TIMESTAMP NOT NULL
);

CREATE TABLE t_feed_record
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    station_id  BIGINT      NOT NULL,
    feed_date   DATE        NOT NULL,
    period      VARCHAR(8)  NOT NULL,
    operator_id BIGINT,
    feed_time   TIMESTAMP   NOT NULL,
    CONSTRAINT uk_record UNIQUE (station_id, feed_date, period)
);
