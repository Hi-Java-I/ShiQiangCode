CREATE TABLE `workorder_info`
(
    `id`               bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '工单id',
    `title`            varchar(100)        NOT NULL DEFAULT '' COMMENT '工单标题',
    `type`             int(11)             NOT NULL DEFAULT 0 COMMENT '工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单',
    `priority`         int(11)             NOT NULL DEFAULT 0 COMMENT '工单等级，10:低;20:中;30:高;',
    `source`           int(11)             NOT NULL DEFAULT 0 COMMENT '工单来源，1:系统;2:个人;',
    `state`            int(11)             NOT NULL DEFAULT 0 COMMENT '工单状态，100:待处理;200:已完成;300:已过期;400:已失效;',
    `parent_id`        bigint(20)          NOT NULL DEFAULT 0 COMMENT '关联的工单id,例如：如果工单类型为跟进工单或抄送工单，则关联的工单id为BD工单id',
    `business_type`    int(11)             NOT NULL DEFAULT 0 COMMENT '业务类型',
    `system_id`        int(11)             NOT NULL DEFAULT 0 COMMENT '系统类型',
    `remark`           varchar(500)        NOT NULL DEFAULT '' COMMENT '工单备注',
    `belong_user_id`   bigint(20)          NOT NULL DEFAULT 0 COMMENT '工单所属用户id',
    `start_time`       datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '工单开始时间',
    `timeout_time`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '工单超时时间',
    `complete_time`    datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '工单完成时间',
    `complete_user_id` bigint(20)          NOT NULL DEFAULT 0 COMMENT '工单完成用户id',
    `duration`         bigint(20)          NOT NULL DEFAULT 0 COMMENT '工单完成耗时',
    `extra_info`       text COMMENT '扩展信息,json格式',
    `created_on`       datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`       bigint(20)          NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`      datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`      bigint(20)          NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`       tinyint(1)          NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_belong_user_id` (`belong_user_id`) USING BTREE,
    KEY `idx_parent_id` (`parent_id`) USING BTREE
) DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = COMPACT COMMENT ='工单信息表';
alter table workorder_info
    AUTO_INCREMENT = 22000000,
    add index `idx_timeout_time` (`timeout_time`) USING BTREE,
    add index `idx_start_time` (`start_time`, `belong_user_id`, `type`) USING BTREE;

CREATE TABLE `workorder_group`
(
    `id`             bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '工单流程id',
    `workorder_id`   bigint(20)          NOT NULL DEFAULT 0 COMMENT '工单id',
    `workorder_type` int(11)             NOT NULL DEFAULT 0 COMMENT '工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单',
    `group_id`       varchar(64)         NOT NULL DEFAULT '' COMMENT '工单组id',
    `group_type`     int(11)             NOT NULL DEFAULT 0 COMMENT '组类型，1:私聊工单类型的sessionId;',
    `created_on`     datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`     bigint(20)          NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`    datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`    bigint(20)          NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`     tinyint(1)          NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`) USING BTREE
) DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = COMPACT COMMENT ='工单组关联表';

alter table `workorder_group`
    add index `idx_workorder_id_type` (`workorder_id`, `workorder_type`) USING BTREE,
    add index `idx_group_id_type` (`group_id`, `group_type`) USING BTREE;


CREATE TABLE `work_order_dept`
(
    `id`             bigint(20) unsigned             NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workorder_id`   bigint(20)                      NOT NULL DEFAULT 0 COMMENT '工单ID',
    `business_type`  int(11)                         NOT NULL DEFAULT 0 COMMENT '业务类型',
    `belong_user_id` bigint(20)                      NOT NULL DEFAULT 0 COMMENT '工单所属用户id',
    `dept_id`        bigint(20)                      NOT NULL DEFAULT '0' COMMENT '公司部门ID',
    `dept_name`      varchar(255) CHARACTER SET utf8 NOT NULL DEFAULT '' COMMENT '部门名称',
    `leader_id`      bigint(20)                      NOT NULL DEFAULT '0' COMMENT '部门领导ID',
    `leader_name`    varchar(100)                    NOT NULL DEFAULT '' COMMENT '部门领导名称',
    `version`        int(11)                         NOT NULL DEFAULT '0' COMMENT '版本号',
    `bd_depart`      tinyint(1)                      NOT NULL DEFAULT '0' COMMENT 'BD部门 0：是，1：否',
    `job_type`       tinyint(1)                      NOT NULL DEFAULT '0' COMMENT '岗位类型 0：主岗，1：副岗',
    `content`        varchar(200)                    NOT NULL DEFAULT '' COMMENT '架构层级',
    `created_on`     datetime                        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`     bigint(20)                      NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`    datetime                        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`    bigint(20)                      NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`     tinyint(1)                      NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`),
    KEY `idx_workorder_id` (`workorder_id`),
    KEY `idx_user_workorder_id` (`belong_user_id`, `workorder_id`)
) DEFAULT CHARSET = utf8mb4 COMMENT = '工单-组织架构关系';


CREATE TABLE `workorder_process`
(
    `id`                 bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '工单流程id',
    `workorder_id`       bigint(20)          NOT NULL DEFAULT 0 COMMENT '流程关联的工单id',
    `workorder_type`     int(11)             NOT NULL DEFAULT 0 COMMENT '工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单',
    `process_title`      varchar(255)        NOT NULL DEFAULT '' COMMENT '流程标题',
    `process_event_type` int(11)             NOT NULL DEFAULT 0 COMMENT '流程事件类型',
    `process_state`      int(11)             NOT NULL DEFAULT 0 COMMENT '流程状态，同工单状态',
    `user_info`          text COMMENT '流程处理人信息,json格式',
    `content`            text COMMENT '内容,json格式',
    `created_on`         datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`         bigint(20)          NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`        datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`        bigint(20)          NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`         tinyint(1)          NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`) USING BTREE
) DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = COMPACT COMMENT ='工单流程表';
alter table `workorder_process`
    add index `idx_workorder_id` (`workorder_id`) USING BTREE;

create TABLE `workorder_info_change_record`
(
    `id`           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workorder_id` bigint(20)          NOT NULL DEFAULT 0 COMMENT '流程关联的工单id',
    `change_type`  int(11)             NOT NULL DEFAULT 0 COMMENT '变更类型',
    `old_value`    varchar(500)        NOT NULL DEFAULT '' COMMENT '旧值',
    `new_value`    varchar(500)        NOT NULL DEFAULT '' COMMENT '新值',
    `extra_info`   text COMMENT '扩展属性',
    `operator_id`  bigint(20)          NOT NULL DEFAULT 0 COMMENT '操作人id',
    `created_on`   datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`   bigint(20)          NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`  datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`  bigint(20)          NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`   tinyint(1)          NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_workorder_id` (`workorder_id`, `change_type`)
) DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = COMPACT COMMENT ='工单信息变更记录表';



create TABLE `workorder_event_retry_record`
(
    `id`            bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workorder_id`  bigint(20)          NOT NULL DEFAULT 0 COMMENT '工单id',
    `event_type`    int(11)             NOT NULL DEFAULT 0 COMMENT '事件类型',
    `event_request` text COMMENT '事件请求',
    `retry_times`   int(11)             NOT NULL DEFAULT 0 COMMENT '重试次数',
    `retry_state`   int(11)             NOT NULL DEFAULT 0 COMMENT '重试状态，0:初始化;1:进行中;100:重试成功;200:重试次数超出上限;201:手动取消重试',
    `created_on`    datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`    bigint(20)          NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`   datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`   bigint(20)          NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`    tinyint(1)          NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_workorder_id_event_type` (`workorder_id`, `event_type`)
) DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = COMPACT COMMENT ='工单重试记录表';

create TABLE `workorder_stat_time_section_config`
(
    `id`                    bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `business_id`           int(11)             NOT NULL DEFAULT 0 COMMENT '业务类型，1: 茴茴私聊工单',
    `section_name`          varchar(255)        NOT NULL DEFAULT '' COMMENT '区间名称',
    `section_start_seconds` bigint(20)          NOT NULL DEFAULT 0 COMMENT '区间开始秒数',
    `section_end_seconds`   bigint(20)          NOT NULL DEFAULT 0 COMMENT '区间结束秒数，-1表示max',
    `created_on`            datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`            bigint(20)          NOT NULL DEFAULT 0 COMMENT '创建人',
    `modified_on`           datetime            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modified_by`           bigint(20)          NOT NULL DEFAULT 0 COMMENT '修改人',
    `is_deleted`            tinyint(1)          NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `idx_business_id` (`business_id`)
) DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = COMPACT COMMENT ='工单统计时间区间配置表';

insert into `workorder_stat_time_section_config`(`business_id`, `section_name`, `section_start_seconds`,
                                                 `section_end_seconds`, `created_on`, `created_by`, `modified_on`,
                                                 `modified_by`, `is_deleted`)
values (1, '0.5小时以下', 0, 1800, now(), 0, now(), 0, 0),
       (1, '0.5-2小时', 1801, 7200, now(), 0, now(), 0, 0),
       (1, '2小时以上', 7201, -1, now(), 0, now(), 0, 0);

create table letao_work_order.ads_letao_work_order_day_week_month_stat
(
    id                       bigint unsigned auto_increment  not null comment '自增主键'
        primary key,
    user_id                  bigint     default -1           not null comment '用户id',
    user_type                tinyint(1) default -1           not null comment '用户类型（1-BD 2-三级部门（最小层级部门））',
    create_work_order_cnt    int        default 0            not null comment '新增工单数量',
    completed_work_order_cnt int        default 0            not null comment '已完成工单数量',
    invalid_work_order_cnt   int        default 0            not null comment '已失效工单数量',
    expired_work_order_cnt   int        default 0            not null comment '已过期工单数量',
    pending_work_order_cnt   int        default 0            not null comment '待处理工单数量',
    stat_type                tinyint(1) default -1           not null comment '时间类型（1-日 2-周 3-月）',
    stat_date                date       default '9999-12-01' not null comment '统计时间(周即周一，月即月的第一天)'
)
    comment '乐桃工单统计日周月表' charset = utf8;


create table letao_work_order.ads_letao_work_order_duration_day_week_month_stat
(
    id             bigint unsigned auto_increment    not null comment '自增主键'
        primary key,
    user_id        bigint       default -1           not null comment '用户id',
    user_type      tinyint(1)   default -1           not null comment '用户类型（1-BD 2-三级部门（最小层级部门））',
    section_id     bigint       default -1           not null comment '工单耗时时间区间id',
    section_name   varchar(255) default ''           not null comment '工单耗时时间区间名称',
    work_order_cnt int          default 0            not null comment '工单数量',
    stat_type      tinyint(1)   default -1           not null comment '时间类型（1-日 2-周 3-月）',
    stat_date      date         default '9999-12-01' not null comment '统计时间(周即周一，月即月的第一天)'
)
    comment '乐桃工单耗时统计日周月表' charset = utf8;

