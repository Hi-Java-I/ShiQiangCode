-- 创建个人消息模板
CREATE TABLE `im_msg_template` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '环信username, 即用户id ',
  `template_type` int(11) NOT NULL DEFAULT '0' COMMENT '模板类型，0患者，1医生，6医助，2自定义',
  `content` varchar(100) NOT NULL DEFAULT '' COMMENT '模板内容',
  `sequence` int(11) NOT NULL DEFAULT '10' COMMENT '序号',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `changed_by` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新人',
  `delete_flag` tinyint(1) NOT NULL DEFAULT '0' COMMENT '删除标记  1：已删除  0 ：正常未删除',
  PRIMARY KEY (`id`)
)  AUTO_INCREMENT=1 DEFAULT CHARSET=utf8 COMMENT='个人消息模板';

-- 问诊表
CREATE TABLE `cure_consult` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `group_id` varchar(50) NOT NULL DEFAULT '0' COMMENT '群组id',
  `consult_type` int(11) NOT NULL DEFAULT '0' COMMENT '发起人类型：0患者发起、1医生发起',
  `consult_status` int(11) NOT NULL DEFAULT '0' COMMENT '问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3已取消',
  `creator_type` int(11) NOT NULL DEFAULT -1  COMMENT '发起人类型：0患者发起、1医生发起',
  `doctor_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '医生id',
  `patient_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '患者id',
  `start_time` datetime NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '开始时间（付费从支付成功算起；免费和创建时间相同）',
  `end_time` datetime NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '结束时间',
  `free` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否免费：0是、1否',
  `price` int(11) NOT NULL DEFAULT '0' COMMENT '价格，以分为单位',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `changed_by` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新人',
  `delete_flag` tinyint(4) NOT NULL DEFAULT '0' COMMENT '删除标记：1已删除，0未删除',
  PRIMARY KEY (`id`)
)  DEFAULT CHARSET=utf8 COMMENT='问诊';

-- 问诊订单表
CREATE TABLE `cure_consult_order` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `consult_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '问诊id',
  `order_no` varchar(40) NOT NULL DEFAULT '0' COMMENT '订单号',
  `should_pay_amount` int(11) NOT NULL DEFAULT '0' COMMENT '应付金额，以分为单位',
  `discount_amount` int(11) NOT NULL DEFAULT '0' COMMENT '优惠金额，以分为单位',
  `pay_status` int(11) NOT NULL DEFAULT '0' COMMENT '支付状态：0待支付、1支付失败、2支付成功、3取消支付',
  `pay_way` int(11) NOT NULL DEFAULT '-1' COMMENT '支付方式：0微信、1支付宝',
  `pay_time` datetime NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '支付时间',
  `cancel_time` datetime NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '取消时间',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `changed_by` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新人',
  `delete_flag` tinyint(4) NOT NULL DEFAULT '0' COMMENT '删除标记：1已删除，0未删除',
  PRIMARY KEY (`id`)
)  DEFAULT CHARSET=utf8 COMMENT='问诊订单';




-- mongo:
db.createCollection("im_chat_record");

db.getCollection("im_chat_record").createIndex({
    "msg_id": NumberInt("1")
}, {
    name: "msg_id_1",
    background: true,
    unique: true
});

db.getCollection("im_chat_record").createIndex({
    from: NumberInt("1")
}, {
    name: "from_1",
    background: true
});

db.getCollection("im_chat_record").createIndex({
    to: NumberInt("1")
}, {
    name: "to_1",
    background: true
});

db.getCollection("im_chat_record").createIndex({
    timestamp: NumberInt("1")
}, {
    name: "timestamp_1",
    background: true
});



db.createCollection("im_group");

db.getCollection("im_group").createIndex({
    groupId: 1
}, {
    name: "groupId_1",
    background: true,
    unique: true
});

db.getCollection("im_group").createIndex({
    owner: 1
}, {
    name: "owner_1",
    background: true
});

db.getCollection("im_group").createIndex({
    "groupBusinessId": 1
}, {
    name: "groupBusinessId_1",
    background: true
});

