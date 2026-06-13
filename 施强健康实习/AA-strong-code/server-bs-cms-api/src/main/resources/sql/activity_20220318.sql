-- sql变更
-- 活动模板表
CREATE TABLE `activity_template` (
 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
 `activity_template_name` varchar(50) DEFAULT NULL COMMENT '模板名称',
 `activity_type` tinyint(2) DEFAULT NULL COMMENT '模板类型 1: 线上 2：线下',
 `agency_id` tinyint(2) DEFAULT NULL COMMENT '互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院',
 `begin_time` datetime DEFAULT NULL COMMENT '模板生效开始时间',
 `end_time` datetime DEFAULT NULL COMMENT '模板生效结束时间',
 `template_status` tinyint(2) DEFAULT '0' COMMENT '模板启用状态 0：正常启用  1：停用',
 `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
 `created_by` varchar(20) DEFAULT NULL COMMENT '创建人',
 `changed_at` timestamp NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
 `changed_by` varchar(20) DEFAULT NULL COMMENT '更新人',
 `delete_flag` tinyint(1) DEFAULT '0' COMMENT '删除标记  1：已删除  0 ：正常未删除',
 PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='活动模板表';

--活动模板关联表
CREATE TABLE `activity_template_relation` (
`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
`activity_template_id` BIGINT ( 20 ) NOT NULL DEFAULT '0' COMMENT '活动模板id',
`activity_type` TINYINT ( 1 ) NOT NULL DEFAULT '0' COMMENT '活动类型',
`relation_id` BIGINT ( 20 ) NOT NULL DEFAULT '0' COMMENT '线上时为recommend_id线下为sku_id or spu_id',
`created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
`created_by` VARCHAR ( 20 ) NOT NULL DEFAULT 0 COMMENT '创建人',
`changed_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
`changed_by` VARCHAR ( 20 ) DEFAULT NULL COMMENT '更新人',
PRIMARY KEY ( `id` ),
KEY `idx_activity_template_id` ( `activity_template_id` )
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COMMENT = '活动模板关联表';



--活动实例关联表
CREATE TABLE `activity_relation` (
 `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
 `activity_id` BIGINT ( 20 ) NOT NULL DEFAULT '0' COMMENT '活动id',
 `relation_type` TINYINT ( 1 ) NOT NULL DEFAULT '0' COMMENT '1: 推荐处方  2 关联药品 3 关联诊断 4 量表 5 检查单 6 检查单表单',
 `relation_id` BIGINT ( 20 ) NOT NULL DEFAULT '0' COMMENT '关联id',
 `relation_name` VARCHAR ( 50 ) DEFAULT NULL COMMENT '关联名称',
 `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
 `created_by` BIGINT ( 20 ) NOT NULL DEFAULT 0 COMMENT '创建人',
 `changed_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
 `changed_by` BIGINT ( 20 ) DEFAULT NULL COMMENT '更新人',
 PRIMARY KEY ( `id` ),
 KEY `idx_activity_id` ( `activity_id` )
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COMMENT = '活动实例关联表';