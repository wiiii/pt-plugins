create table t_bank_config
(
    id                    int auto_increment comment '主键id'
        primary key,
    user_detail_table     varchar(100)     not null comment '用户信息表明',
    user_id_column        varchar(50)      not null comment '用户ID字段名称',
    user_mana_column      varchar(50)      not null comment '魔力值字段名称',
    seeding_points_column varchar(50)      null comment '做种积分字段',
    init_mana             decimal(30, 2)   not null comment '魔力池初始值',
    deposit_rate          decimal(6, 1)    null comment '存款利率',
    interest_rate         decimal(6, 1)    null comment '贷款利率',
    create_time           datetime         not null comment '创建时间',
    update_time           datetime         not null comment '更新时间',
    is_deleted            int    default 0 null comment '逻辑删除标记',
    version               bigint default 0 null comment '乐观锁'
)
    comment '银行初始化配置表' charset = utf8mb4
                               row_format = DYNAMIC;

INSERT INTO `t_bank_config` (`id`, `user_detail_table`, `user_id_column`, `user_mana_column`, `seeding_points_column`,
                             `init_mana`, `deposit_rate`, `interest_rate`, `create_time`, `update_time`, `is_deleted`,
                             `version`)
VALUES (1, 'user', 'id', 'seedbonus', 'seed_points', 100000000, 15.0, 20.0, '2025-04-13 01:19:20',
        '2025-06-01 00:30:00', 0, 57);


create table t_bank_deposit
(
    id            bigint auto_increment comment '主键ID'
        primary key,
    user_id       bigint            not null comment '用户ID',
    deposit_mana  decimal(20, 2)    null comment '存款金额',
    drawn_mana    decimal(20, 2)    null comment '已取走金额',
    create_time   datetime          null comment '创建时间',
    update_time   datetime          null comment '更新时间',
    all_drawn_tag tinyint default 0 null comment '是否全部取走',
    is_deleted    int               null comment '逻辑删除标记'
)
    comment '银行-用户存款明细表' charset = utf8mb4
                                  row_format = DYNAMIC;

create table t_bank_drawn
(
    id          bigint auto_increment comment '主键id'
        primary key,
    user_id     bigint         null comment '用户id',
    drawn_mana  decimal(20, 2) null comment '取款金额',
    create_time datetime       null comment '创建时间',
    update_time datetime       null comment '更新时间',
    is_deleted  int            null comment '逻辑删除标记'
)
    comment '取款明细表' charset = utf8mb4
                         row_format = DYNAMIC;

create table t_bank_interest
(
    id            bigint auto_increment comment '主键ID'
        primary key,
    user_id       bigint               null comment '用户ID',
    interest_mana decimal(20, 2)       null comment '利息结算金额',
    send_tag      tinyint(1) default 0 null comment '发放标记 false未发放 true已发放',
    create_time   datetime             null comment '创建时间',
    update_time   datetime             null comment '更新时间',
    is_deleted    int                  null comment '逻辑删除标记'
)
    comment '用户利息结算明细表' charset = utf8mb4
                                 row_format = DYNAMIC;

create table t_bank_month_interest
(
    id             bigint auto_increment comment '主键Id'
        primary key,
    user_id        bigint         not null comment '用户id',
    interest_count decimal(20, 2) null comment '利息结算金额',
    create_time    datetime       null comment '创建时间',
    update_time    datetime       null comment '更新时间',
    is_deleted     int            null comment '逻辑删除标记'
)
    charset = utf8mb4
    row_format = DYNAMIC;

create table t_bank_user_detail
(
    id           bigint auto_increment comment '主键id'
        primary key,
    account      varchar(64)      not null comment '开户行账号',
    user_id      bigint           not null comment '用户ID',
    deposit_mana decimal(20, 2)   null comment '存款金额',
    loan_mana    decimal(20, 2)   null comment '贷款金额',
    create_time  datetime         null comment '创建时间',
    update_time  datetime         null comment '更新时间',
    is_deleted   int              null comment '逻辑删除标记',
    version      bigint default 0 null comment '乐观锁',
    constraint unique_bank_id
        unique (account) comment '开户账号唯一索引',
    constraint unique_user
        unique (user_id) comment '用户id唯一索引'
)
    comment '银行-用户信息表' charset = utf8mb4
                              row_format = DYNAMIC;

create table t_bank_loan_info
(
    id                    bigint auto_increment comment '主键id'
        primary key,
    user_id               bigint                   not null comment '用户ID',
    loan_amt              decimal(20, 2) comment '贷款金额',
    loan_interest         decimal(20, 2) default 0.00 comment '贷款利息',
    loan_term             int            default 1 comment '贷款期限',
    loan_status           varchar(10) comment '借据状态,1:正常,2:逾期,3:结清',
    loan_penalty_interest decimal(20, 2) comment '逾期罚息',
    loan_start_date       varchar(10) comment '始贷日期',
    loan_end_date         varchar(10) comment '结束日期',
    create_time           datetime                 null comment '创建时间',
    update_time           datetime                 null comment '更新时间',
    is_deleted            int                      null comment '逻辑删除标记',
    version               bigint         default 0 null comment '乐观锁'
)
    comment '银行-用户贷款信息表' charset = utf8mb4
                                  row_format = DYNAMIC;
CREATE TABLE t_plugins_lucky_config
(
    id          bigint PRIMARY KEY AUTO_INCREMENT,
    name        varchar(255)     NOT NULL COMMENT '参数名称',
    value       varchar(255)     NOT NULL COMMENT '参数值',
    type        varchar(255)     NOT NULL COMMENT '类型',
    `desc`      varchar(4000)    NOT NULL COMMENT '描述',
    create_time datetime         null comment '创建时间',
    update_time datetime         null comment '更新时间',
    is_deleted  int              null comment '逻辑删除标记',
    version     bigint default 0 null comment '乐观锁'
);


INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (1, 'cost_magic', '2000', 'lucky_draw_config', '抽奖每次消耗魔力值', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (2, 'discount', '0.80', 'lucky_draw_config', '折扣', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (3, 'TEMP_CODE_EXPIRE_DAY', '30', 'lucky_draw_config', '临时邀请码过期时间', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (30, '01', '333333', 'LUCKY_EVERY_DAY', '一等奖,3', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (31, '01', '222222', 'LUCKY_EVERY_DAY', '二等奖,4', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (32, '01', '111111', 'LUCKY_EVERY_DAY', '三等奖,5', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (40, '02', '20', 'LUCKY_EVERY_DAY', '四等奖,3', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (41, '02', '10', 'LUCKY_EVERY_DAY', '五等奖,4', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (42, '02', '5', 'LUCKY_EVERY_DAY', '六等奖,5', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (43, 'SHOUT_MAGIC_MAX', '3000', 'SHOUT_BOX', '魔力值', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);
INSERT INTO t_plugins_lucky_config (id, name, value, type, `desc`, create_time, update_time, is_deleted, version) VALUES (44, 'SHOUT_UPLOAD_MAX', '3', 'SHOUT_BOX', '上传量GB', '2025-05-25 23:03:41', '2025-05-25 23:03:41', 0, 1);


CREATE TABLE t_plugins_lucky_prize_config
(
    id          bigint PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(255)     NOT NULL COMMENT '奖品名称',
    prize_type  VARCHAR(2)       NOT NULL COMMENT '奖品类型: 01-魔力值, 02-VIP天数, 03-上传量, 04-彩虹ID时长, 05-补签卡, 06-邀请码, 99-未中奖',
    unit_name   VARCHAR(255) COMMENT '01-魔力, 02-天, 03-GB, 04-天, 05-天, 06-个, 99-',
    probability DECIMAL(5, 2)    NOT NULL COMMENT '概率百分比，如 50.00 表示 50%',
    value       DECIMAL(10) COMMENT '奖品值（如数量、天数等）',
    create_time datetime         null comment '创建时间',
    update_time datetime         null comment '更新时间',
    is_deleted  int              null comment '逻辑删除标记',
    version     bigint default 0 null comment '乐观锁'
);


INSERT INTO `t_plugins_lucky_prize_config` (`id`, `name`, `prize_type`, `unit_name`, `probability`, `value`, `create_time`, `update_time`, `is_deleted`, `version`) VALUES
(10, '魔力值', '01', '魔力', 15.00, 2000, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(11, '魔力值', '01', '魔力', 6.00, 4000, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(12, '魔力值', '01', '魔力', 2.20, 8888, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(13, '魔力值', '01', '魔力', 0.30, 18888, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(20, 'VIP', '02', '天', 1.00, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(21, 'VIP', '02', '天', 0.30, 7, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(22, 'VIP', '02', '天', 0.10, 30, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(30, '上传量', '03', 'GB', 15.00, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(31, '上传量', '03', 'GB', 3.60, 2, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(32, '上传量', '03', 'GB', 0.60, 10, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(40, '彩虹ID', '04', '天', 9.00, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(41, '彩虹ID', '04', '天', 1.00, 7, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(42, '彩虹ID', '04', '天', 0.50, 30, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(50, '补签卡', '05', '个', 1.00, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(51, '补签卡', '05', '个', 0.50, 2, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(60, '邀请码', '06', '个', 0.50, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 1, 0),
(70, '临时邀请码', '07', '个', 8.00, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(80, '勋章', '08', '个', 0.30, 1, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0),
(999, '未中奖', '99', '', 60.00, 0, '2025-05-24 20:23:09', '2025-05-24 20:23:12', 0, 0);

CREATE TABLE `t_plugins_lucky_draw_record`
(
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    `user_id`     BIGINT          NOT NULL COMMENT '用户 ID',
    `cost_magic`  DECIMAL(10, 2)  NOT NULL COMMENT '消耗魔力',
    `prize_id`    bigint          NOT NULL COMMENT '奖品ID',
    `prize_type`  VARCHAR(255)    NOT NULL COMMENT '奖品类型',
    `prize_name`  VARCHAR(255)    NOT NULL COMMENT '奖品名称',
    `prize_value` VARCHAR(255)             DEFAULT NULL COMMENT '奖品值（如天数、数量等）',
    `unit_name`   VARCHAR(255)             DEFAULT NULL COMMENT '奖品单位',
    `draw_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '抽奖时间',
    `claim_time`  DATETIME        NULL     DEFAULT NULL COMMENT '领取时间',
    `ip_address`  VARCHAR(45)              DEFAULT NULL COMMENT 'IP 地址（可选）',
    `device_id`   VARCHAR(255)             DEFAULT NULL COMMENT '设备标识（可选）',
    `extra_info`  TEXT COMMENT '扩展信息（JSON 格式存储）',
    create_time   datetime        null comment '创建时间',
    update_time   datetime        null comment '更新时间',
    is_deleted    int             null comment '逻辑删除标记',
    version       bigint                   default 0 null comment '乐观锁',
    INDEX idx_user_id (`user_id`),
    INDEX idx_draw_time (`draw_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='抽奖记录表';

CREATE TABLE `t_plugins_prize_receipt_record`
(
    `id`           bigint      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`      bigint      NOT NULL COMMENT '用户ID',
    `prize_type`   varchar(50) NOT NULL COMMENT '奖品类型,',
    `prize_name`   varchar(100) COMMENT '中奖名称',
    `prize_value`  varchar(255)         DEFAULT NULL COMMENT '中奖值',
    `prize_msg`    varchar(4000)        DEFAULT NULL COMMENT '中奖信息描述',
    `winning_time` varchar(20)          DEFAULT NULL COMMENT '中奖时间(奖品日期)',
    `winner`       tinyint(1)  NOT NULL DEFAULT '0' COMMENT '是否中奖(0-未中奖,1-中奖)',
    `receipt_time` datetime             DEFAULT NULL COMMENT '领取时间',
    `create_time`  datetime             DEFAULT NULL COMMENT '创建时间',
    `update_time`  datetime             DEFAULT NULL COMMENT '更新时间',
    `is_deleted`   int                  DEFAULT NULL COMMENT '逻辑删除标记',
    `version`      bigint               DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`),
    KEY `idx_prize_type` (`prize_type`),
    KEY `idx_winning_time` (`winning_time`),
    KEY `idx_receipt_time` (`receipt_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='奖品领取参与记录表';

create table t_plugins_user_medal_info
(
    id              bigint auto_increment comment '主键ID'
        primary key,
    medal_real_id   int              null comment '勋章页对应的真实ID',
    medal_id        varchar(32)      not null comment '主键ID',
    user_id         bigint                  comment '用户id',
    create_time     datetime         null comment '创建时间',
    update_time     datetime         null comment '更新时间',
    is_deleted      int              null comment '逻辑删除标记',
    version         bigint default 0 null comment '乐观锁'
)
    comment '用户勋章拥有信息表' charset = utf8mb4;


create table t_plugins_torrents_keep_record
(
    id              bigint auto_increment comment '主键ID'
        primary key,
    user_id         bigint                  comment '用户id',
    torrent_id   int              null comment '种子id',
    torrent_type varchar(20)       null comment '种子类型:01:官种,02:非官种',
    torrent_size        bigint      comment '种子大小',
    keep_date        varchar(20)      comment '保种时间yyyy-mm-dd',
    create_time     datetime         null comment '创建时间',
    update_time     datetime         null comment '更新时间',
    is_deleted      int              null comment '逻辑删除标记',
    version         bigint default 0 null comment '乐观锁'
)
    comment '用户种子保种记录表' charset = utf8mb4;

commit;