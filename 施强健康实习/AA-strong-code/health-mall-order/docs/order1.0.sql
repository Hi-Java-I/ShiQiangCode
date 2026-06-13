#mongodb的索引
db.whole_order_info.createIndex({"orderBaseInfo.orderSn":1},{background: true});
db.whole_order_info.createIndex({"orderBaseInfo.parentOrderSn":1},{background: true});
db.whole_order_info.createIndex({"orderBaseInfo.createdAt":1},{background: true});

#mysql
CREATE TABLE oms_order  (
   id BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键id',
   order_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '订单编号',
   parent_order_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '0' COMMENT '父订单编号，如果是父订单，则此值为0',
   user_id bigint(20) NOT NULL DEFAULT 0 COMMENT '下单用户id',
   store_id bigint(20) NOT NULL DEFAULT 0 COMMENT '店铺id,如果是父订单，则此值0',
   order_status tinyint(4) NOT NULL DEFAULT 1 COMMENT '订单状态，1：待支付，2：待发货；3.待收货；4:已完成；5：已取消；默认为1待付款',
   order_sub_status tinyint(4) NOT NULL DEFAULT 11 COMMENT '(11, \"待支付\"),(12,\"支付失败\"),(21,\"待发货：待审核\"),(22,\"待发货：系统自动审核通过\"),(23,\"待发货：客服手动审核通过\"),(24,\"待发货：推送三方系统中\"),(25,\"待发货：推送订单成功\"),(26,\"待发货：推送订单失败\"),(31,\"待收货：有物流信息\"),(32,\"待收货：无物流信息\"),(41, \"已完成\"),(51,\"已取消：系统自动取消\"),(52,\"已取消：客服审核手动取消\"),(53,\"已取消：用户手动取消\"),(54,\"已取消：全额退款取消\"),(55,\"已取消：三方系统取消\"),默认为11待付款',
   pay_type tinyint(4) NOT NULL DEFAULT 1 COMMENT '支付方式：1微信支付；2中台宁波银行支付 默认为1微信支付',
   pay_status tinyint(4) NOT NULL DEFAULT 0  COMMENT '支付状态：0未支付；1已支付；2部分退款；3全部退款（可以通过此字段判断是否有售后单）默认为0，未支付',
   pay_transaction_id varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '支付流水号',
   pay_channel tinyint(1) NOT NULL DEFAULT 1 COMMENT '收款渠道 1：微信 2宁波银行 默认为1，微信',
   delivery_type tinyint(4) NOT NULL DEFAULT 1 COMMENT '配送方式：1 物流配送；目前仅有1物流配送',
   order_type tinyint(4) NOT NULL DEFAULT 0 COMMENT '订单类型：0：未知类型；1：仅普通商品；2：包含健康辅助方的订单；3：问诊订单，默认为0，未知类型',
   source_type tinyint(4) NOT NULL DEFAULT 1 COMMENT '订单来源：0公众号 1小程序 2app 默认为1，小程序',
   has_discount tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否有积分或者优惠券抵扣?1：是，0：否。默认为0，没有抵扣',
   pay_total_amount int(11) NOT NULL DEFAULT 0 COMMENT '实际支付金额(分) ',
   delivery_amount int(11) NOT NULL DEFAULT 0 COMMENT '运费金额(分)',
   product_total_amount int(11) NOT NULL DEFAULT 0 COMMENT '订单商品总金额(分)',
   need_invoice tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否需要发票(0:不需要，1：需要)，默认为0，不需要',
   remark varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '订单备注',
   payment_time timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '支付时间',
   delivery_time timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发货时间',
   receiver_time timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '确认收货时间',
   completed_time timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '订单完成时间',
   created_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建(提交)时间',
   created_by bigint(20) NOT NULL DEFAULT 0 COMMENT '创建人',
   changed_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
   changed_by bigint(20) NOT NULL DEFAULT 0 COMMENT '修改人',
   del_flag tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0：正常 1：删除',
   version int(10) NOT NULL DEFAULT 0 COMMENT '乐观锁',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_sn`(`order_sn`) USING BTREE,
  INDEX `idx_parent_order_sn`(`parent_order_sn`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT = '订单主表';

CREATE TABLE oms_order_item  (
   id BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键id',
   order_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '订单编号',
   buy_way tinyint(4) NOT NULL DEFAULT 0 COMMENT '0：健康辅助方；1：处方；2：自主购买',
   health_id bigint(20) NOT NULL DEFAULT 0 COMMENT '健康辅助方id',
   doctor_id bigint(20) NOT NULL DEFAULT 0 COMMENT '医生id',
   prescription_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '中药/西药处方编号',
   store_id bigint(20) NOT NULL DEFAULT 0 COMMENT '店铺id',
   sku_id varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '商品skuId',
   sku_code varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT 'sku编码',
   sku_name varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '商品skuName',
   master_image_url varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '商品图片：第一张',
   product_id bigint(20) NOT NULL DEFAULT 0 COMMENT '商品id',
   spu_code varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '商品编码',
   product_name varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '商品名称',
   product_amount int(11) NOT NULL DEFAULT 0 COMMENT '售价(分)',
   single_delivery_amount int(11) NOT NULL DEFAULT 0 COMMENT '单件商品分摊运费（分）',
   pay_amount int(11) NOT NULL DEFAULT 0 COMMENT '不含运费，商品经过优惠后(目前没有优惠券，就是售价)的分解实付价格（分）',
   pack_value varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '商品规格',
   has_discount tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否有积分或者优惠券抵扣？1是：0：否',
   quantity int(11) NOT NULL DEFAULT 0 COMMENT '购买数量',
   purchase_price int(11) NOT NULL DEFAULT 0 COMMENT '三方药店商品进货价(分)',
   product_category_id bigint(20) NOT NULL DEFAULT 0 COMMENT '商品分类id',
   comm_attribute tinyint(1) NOT NULL DEFAULT 0 COMMENT '0-主推  1-常规',
   created_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   created_by bigint(20) NOT NULL DEFAULT 0 COMMENT '创建人',
   changed_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
   changed_by bigint(20) NOT NULL DEFAULT 0 COMMENT '修改人',
   del_flag tinyint(1) NOT NULL DEFAULT 0 COMMENT '1删除0正常',
   version int(10) NOT NULL DEFAULT 0 COMMENT '乐观锁',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_orderSn`(`order_sn`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT = '订单中的单个商品明细表，保存下单商品快照信息';

CREATE TABLE oms_order_operate_history  (
   id BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键id',
   order_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '订单编号',
   operate_type tinyint(4) NOT NULL DEFAULT 2 COMMENT '操作人：0：用户；2：系统；3：后台管理员',
   operate_user_id bigint(20) NOT NULL DEFAULT 0 COMMENT '操作人id，系统操作则为0',
   content varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '操作内容',
   before_order_status tinyint(4) NOT NULL DEFAULT 0 COMMENT '操作之前订单主状态',
   before_order_sub_status tinyint(4) NOT NULL DEFAULT 0 COMMENT '操作之前订单子状态',
   after_order_status tinyint(4) NOT NULL DEFAULT 0 COMMENT '操作之后订单主状态',
   after_order_sub_status tinyint(4) NOT NULL DEFAULT 0 COMMENT '操作之后订单子状态',
   remark varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
   created_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   created_by bigint(20) NOT NULL DEFAULT 0 COMMENT '创建人',
   changed_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
   changed_by bigint(20) NOT NULL DEFAULT 0 COMMENT '修改人',
   del_flag tinyint(1) NOT NULL DEFAULT 0 COMMENT '1删除0正常',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_orderSn`(`order_sn`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT = '订单历史操作记录表';

CREATE TABLE oms_order_prescription  (
   id BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键id',
   order_parent_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '父订单编号',
   prescription_type tinyint(4) NOT NULL DEFAULT 0 COMMENT '处方类型，0：健康辅助方，1：西药处方，2：中药处方',
   hospital_id tinyint(4) NOT NULL DEFAULT 1 COMMENT '医院id 1-海南，2-桐庐',
   health_id bigint(20) NOT NULL DEFAULT 0 COMMENT '健康辅助方id',
   doctor_id bigint(20) NOT NULL DEFAULT 0 COMMENT '医生id',
   prescription_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '中药处方/西药处方/健康辅助方编号',
   created_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   created_by bigint(20) NOT NULL DEFAULT 0 COMMENT '创建人',
   changed_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
   changed_by bigint(20) NOT NULL DEFAULT 0 COMMENT '修改人',
   del_flag tinyint(1) NOT NULL DEFAULT 0 COMMENT '1删除0正常',
  PRIMARY KEY (id) USING BTREE,
  INDEX idx_healthId(health_id) USING BTREE,
  INDEX idx_order_parent_sn(order_parent_sn) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT = '订单扩展表：订单包含的西药/中药/健康辅助方信息主表';

CREATE TABLE oms_order_receiver  (
  id BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键id',
  order_sn varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '订单编号',
  shipping_info_id bigint(20) NOT NULL DEFAULT 0 COMMENT '地址id',
  order_type tinyint(4) NOT NULL DEFAULT 0 COMMENT '0:购物订单，1:退货订单',
  receiver_name varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '收货人姓名',
  phone varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '收货人电话',
  post_code varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '收货人邮编',
  province varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '省份/直辖市',
  city_id bigint(20) NOT NULL DEFAULT 0 COMMENT '前端回写的cityId',
  city varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '城市',
  county varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '区县',
  detail_address varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '详细地址',
  created_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  created_by bigint(20) NOT NULL DEFAULT 0 COMMENT '创建人',
  changed_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  changed_by bigint(20) NOT NULL DEFAULT 0 COMMENT '修改人',
  del_flag tinyint(1) NOT NULL DEFAULT 0 COMMENT '1删除0正常',
  PRIMARY KEY (id) USING BTREE,
  INDEX idx_order_sn(order_sn) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT = '订单扩展表：收货人信息存储';

CREATE TABLE `oms_deposit_order_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `order_id` bigint unsigned NOT NULL DEFAULT 0 COMMENT '订单id',
  `order_sn` varchar(32) NOT NULL DEFAULT '' COMMENT '订单编号',
  `order_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '订单状态 1 :正式订单 2 :确认订单 3 :已发货 8 :已取消（未发货前取消） 9 :已退费',
  `returned` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否退货 0：未退货 1：退货中 2：已退货',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(40) NOT NULL DEFAULT 'system' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `changed_by` varchar(40) NOT NULL DEFAULT 'system' COMMENT '修改人',
  `del_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
  PRIMARY KEY (`id`),
  KEY `idx_orderStatus` (`order_status`),
  KEY `idx_orderId` (`order_id`)
) AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COMMENT = '进销存订单信息';

CREATE TABLE `oms_logistics_route_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `order_id` bigint unsigned NOT NULL DEFAULT 0 COMMENT '订单id',
  `order_sn` varchar(32) NOT NULL DEFAULT '' COMMENT '订单编号',
  `logistics_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '物流状态(0:暂无,1:已揽收,2:运输中,3:已签收,4:拒收)',
  `content` varchar (500) NOT NULL DEFAULT '' COMMENT '路由信息',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar (40) NOT NULL DEFAULT 'system' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `changed_by` varchar (40) NOT NULL DEFAULT 'system' COMMENT '修改人',
  `del_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
  PRIMARY KEY (`id`),
  KEY `idx_orderId` (`order_id`),
  KEY `idx_orderSn` (`order_sn`)
) AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COMMENT = '物流路由信息表';

CREATE TABLE `oms_logistics_company` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `company_name` varchar(16) NOT NULL DEFAULT '' COMMENT '物流公司名称',
  `company_code` varchar(32) NOT NULL DEFAULT '' COMMENT '物流公司编码',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` bigint NOT NULL DEFAULT 0 COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `changed_by` bigint NOT NULL DEFAULT 0 COMMENT '修改人',
  `del_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
  PRIMARY KEY (`id`)
) AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COMMENT = '物流公司表';

-- 初始化物流公司数据
truncate table `oms_logistics_company`;
INSERT INTO `oms_logistics_company` (`id`, `name`, `code`, `created_at`, `created_by`, `changed_at`, `changed_by`, `del_flag`) VALUES (1, '中通快递', 'zhongtong', now(), 'system', now(), 'system', 0);
INSERT INTO `oms_logistics_company` (`id`, `name`, `code`, `created_at`, `created_by`, `changed_at`, `changed_by`, `del_flag`) VALUES (2, '百世快递', 'huitongkuaidi', now(), 'system', now(), 'system', 0);
INSERT INTO `oms_logistics_company` (`id`, `name`, `code`, `created_at`, `created_by`, `changed_at`, `changed_by`, `del_flag`) VALUES (3, '顺丰速运', 'shunfeng', now(), 'system', now(), 'system', 0);
INSERT INTO `oms_logistics_company` (`id`, `name`, `code`, `created_at`, `created_by`, `changed_at`, `changed_by`, `del_flag`) VALUES (4, '中药顺丰速运', 'chineseMedicineShunfeng', now(), 'system', now(), 'system', 0);
INSERT INTO `oms_logistics_company` (`id`, `name`, `code`, `created_at`, `created_by`, `changed_at`, `changed_by`, `del_flag`) VALUES (5, '邮政快递', 'chineseMedicineYouzheng', now(), 'system', now(), 'system', 0);

CREATE TABLE `oms_order_invoice` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint unsigned NOT NULL DEFAULT 0 COMMENT '订单id',
  `order_sn` varchar(30) NOT NULL DEFAULT '' COMMENT '订单编号',
  `user_id` bigint NOT NULL DEFAULT 0 COMMENT '下单用户ID',
  `user_name` varchar(40) NOT NULL DEFAULT '' COMMENT '下单用户姓名',
  `user_phone` varchar(40) NOT NULL DEFAULT '' COMMENT '下单用户手机号',
  `invoice_tax_no` varchar(40) NOT NULL DEFAULT '' COMMENT '购方发票税号',
  `buyer_name` varchar(255) NOT NULL DEFAULT '' COMMENT '购买者姓名',
  `buyer_tel` varchar(20) NOT NULL DEFAULT '' COMMENT '开票购方电话',
  `buyer_address` varchar(100) NOT NULL DEFAULT '' COMMENT '开票购方地址',
  `buyer_account` varchar(100) NOT NULL DEFAULT '' COMMENT '开票购方银行账号及开户行地址',
  `invoice_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '发票类型(1:正票,2:红票)',
  `invoice_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '开票状态(1:待开票,2:开票提交成功,3:开票成功,4开票失败)',
  `invoice_title` varchar(255) NOT NULL DEFAULT '' COMMENT '发票抬头',
  `apply_result_msg` varchar(255) NOT NULL DEFAULT '' COMMENT '第三方开票提交申请结果描述',
  `result_msg` varchar(255) NOT NULL DEFAULT '' COMMENT '查询第三方开票结果描述',
  `apply_url` varchar(255) NOT NULL DEFAULT '' COMMENT 'h5开票url',
  `result_url` varchar(255) NOT NULL DEFAULT '' COMMENT '查看诺诺发票url',
  `invoice_code` varchar(40) NOT NULL DEFAULT '' COMMENT '开正票时第三方返回的发票代码',
  `invoice_num` varchar(40) NOT NULL DEFAULT '' COMMENT '开票时第三方返回的发票号码',
  `invoice_serial_num` varchar(40) NOT NULL DEFAULT '' COMMENT '开票时第三方返回的发票流水号,发票流水号是唯一的',
  `invoice_file_url` varchar(255) NOT NULL DEFAULT '' COMMENT '开票时第三方返回的发票pdf地址',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(40) NOT NULL DEFAULT 'system' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `changed_by` varchar(40) NOT NULL DEFAULT 'system' COMMENT '修改人',
  `del_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除 0：正常 1：删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_orderSn_invoiceType` (`order_sn`,`invoice_type`)
) AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COMMENT = '订单开发票记录表';

CREATE TABLE `oms_logistics_order` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `order_id` bigint unsigned NOT NULL DEFAULT 0 COMMENT '订单id',
  `order_sn` varchar(32) NOT NULL DEFAULT '' COMMENT '订单编号',
  `logistics_company_id` varchar(32) NOT NULL DEFAULT '' COMMENT '快递公司单号',
  `delivery_id` varchar(32) NOT NULL DEFAULT '' COMMENT '物流单号',
  `route_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '路由状态（0：暂无，1：已揽收，2：运输中，3:已签收，4：拒收）',
  `logistics_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '0:正常配送；1：上门取件；2：退货单',
  `logistics_status` tinyint(1) NOT NULL DEFAULT 0 COMMENT '物流单状态：0正常；1：异常',
  `remark` varchar(100) NOT NULL DEFAULT '' COMMENT '备注',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(40) NOT NULL DEFAULT 'system' COMMENT '创建人',
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `changed_by` varchar(40) NOT NULL DEFAULT 'system' COMMENT '修改人',
  `del_flag` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0：正常 1：删除',
  PRIMARY KEY (`id`),
  KEY `idx_orderId` ( `order_id` ),
  KEY `idx_orderSn` ( `order_sn` )
) AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COMMENT = '订单物流表';

