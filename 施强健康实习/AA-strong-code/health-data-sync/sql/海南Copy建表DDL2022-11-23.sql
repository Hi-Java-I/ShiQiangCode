USE ehp_hainan;
CREATE TABLE `dr_department`
(
    `id`         int(11)     NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`       varchar(45) NOT NULL COMMENT '部门名称',
    `parent_id`  int(11)     DEFAULT '0' COMMENT '父类ID,当为0时表示一级科室',
    `available`  tinyint(1)  DEFAULT '1' COMMENT '是否有效',
    `created_by` varchar(20) DEFAULT NULL COMMENT '创建人',
    `created_at` datetime    DEFAULT NULL COMMENT '创建时间',
    `changed_by` varchar(20) DEFAULT NULL COMMENT '修改人',
    `changed_at` datetime    DEFAULT NULL COMMENT '修改时间',
    `version`    smallint(6) DEFAULT '0' COMMENT '版本号',
    `sort`       int(11)     DEFAULT NULL COMMENT '排序字段',
    PRIMARY KEY (`id`),
    KEY `idx_parentId` (`parent_id`) USING BTREE,
    KEY `idx_available_sort` (`id`, `available`, `sort`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 290
  DEFAULT CHARSET = utf8mb4 COMMENT = '医生部门数据字典，暂时没有管理后台，后续会增加管理。-周培培'


CREATE TABLE `dr_hospital`
(
    `id`              int(11)      NOT NULL AUTO_INCREMENT,
    `city_id`         int(11)               DEFAULT NULL COMMENT '城市ID',
    `name`            varchar(125)          DEFAULT NULL COMMENT '医院名称',
    `created_at`      datetime              DEFAULT NULL COMMENT '创建时间',
    `created_by`      varchar(255)          DEFAULT NULL COMMENT '创建人',
    `changed_at`      datetime              DEFAULT NULL COMMENT '修改时间',
    `changed_by`      varchar(255)          DEFAULT NULL COMMENT '修改人',
    `address`         varchar(255)          DEFAULT NULL COMMENT '地址信息',
    `level`           varchar(45)           DEFAULT NULL COMMENT '级别',
    `phone`           varchar(255)          DEFAULT NULL,
    `spec_department` varchar(600)          DEFAULT NULL COMMENT '特色专科',
    `equipment`       varchar(1500)         DEFAULT NULL COMMENT '主要设备',
    `website`         varchar(255)          DEFAULT NULL COMMENT '网址',
    `bus_route`       varchar(255)          DEFAULT NULL COMMENT '巴士路线',
    `level_type`      int(1)       NOT NULL DEFAULT '0' COMMENT '等级类型 0：无；1：一级甲等；2：一级乙等；3：一级丙等；4：二级甲等；5：二级乙等；6：二级丙等；7：三甲特等；8：三级甲等；9：三级乙等；10：三级丙等',
    `hide`            int(1)       NOT NULL DEFAULT '0' COMMENT '屏蔽状态 0：正常；1：屏蔽',
    `service_pack_on` tinyint(1)   NOT NULL DEFAULT '1' COMMENT '服务包状态 0 开启 1 关闭',
    `hospital_type`   tinyint(1)   NOT NULL DEFAULT '0' COMMENT '医院性质 0-无,1-专科医院,2-综合医院',
    `coordinate`      varchar(120) NOT NULL DEFAULT '' COMMENT '经纬度坐标值',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 30176
  DEFAULT CHARSET = utf8mb4 COMMENT = '医院表'


CREATE TABLE `cms_record_agency`
(
    `id`                        int(11)     NOT NULL AUTO_INCREMENT,
    `name`                      varchar(45) NOT NULL COMMENT '医院名',
    `level`                     int(11)     NOT NULL DEFAULT '0' COMMENT '优先级，默认为0，最低优先级，',
    `physical_hospital`         varchar(100)         DEFAULT NULL COMMENT '关联实体医院',
    `physical_hospital_address` varchar(100)         DEFAULT NULL COMMENT '关联实体医院地址',
    `created_at`                datetime             DEFAULT NULL COMMENT '创建人',
    `created_by`                varchar(45)          DEFAULT NULL COMMENT '创建人',
    `changed_at`                datetime             DEFAULT NULL COMMENT '修改时间',
    `changed_by`                varchar(45)          DEFAULT NULL COMMENT '修改人',
    `version`                   int(10)     NOT NULL DEFAULT '0' COMMENT '数据库锁',
    PRIMARY KEY (`id`),
    KEY `level` (`level`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 3
  DEFAULT CHARSET = utf8mb4 COMMENT = '互联网备案机构基础表'


CREATE TABLE `dr_city`
(
    `id`         int(11)    NOT NULL AUTO_INCREMENT,
    `doctor_id`  bigint(20) NOT NULL COMMENT '医生id',
    `city_id`    int(11)     DEFAULT NULL COMMENT '城市id',
    `created_by` varchar(20) DEFAULT NULL COMMENT '创建人',
    `created_at` datetime    DEFAULT NULL COMMENT '创建时间',
    `changed_by` varchar(20) DEFAULT NULL COMMENT '修改人',
    `changed_at` datetime    DEFAULT NULL COMMENT '修改时间',
    `version`    smallint(6) DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT = '医生城市关系表(目前只存储需要走特殊药品价格医生信息，city_id固化为ODC的某个城市ID)'


CREATE TABLE `cms_city`
(
    `id`           int(11) NOT NULL AUTO_INCREMENT,
    `name`         varchar(20)      DEFAULT NULL COMMENT '省 市 区 名称',
    `full_name`    varchar(255)     DEFAULT NULL COMMENT '省市区全名',
    `type`         int(11)          DEFAULT NULL COMMENT '类型:0:全国 1:省 2;市 3:区',
    `parent_id`    int(11)          DEFAULT NULL COMMENT '父类ID',
    `available`    tinyint(1)       DEFAULT '1' COMMENT '是否有效0无效，1有效',
    `created_by`   varchar(20)      DEFAULT NULL COMMENT '创建人',
    `created_at`   datetime         DEFAULT NULL COMMENT '创建时间',
    `changed_by`   varchar(20)      DEFAULT NULL COMMENT '修改人',
    `changed_at`   datetime         DEFAULT NULL COMMENT '修改时间',
    `version`      smallint(6)      DEFAULT '0' COMMENT '版本号',
    `parent_name`  varchar(255)     DEFAULT NULL,
    `municipality` int(1)  NOT NULL DEFAULT '0' COMMENT '直辖市 0：不是；1：是',
    `weight`       int(10) NOT NULL DEFAULT '0' COMMENT '权重 0：默认权重',
    `hot`          int(10)          DEFAULT '0' COMMENT '是否热门城市 0：否 1：是 用于代发货项目',
    PRIMARY KEY (`id`),
    KEY `idx_parid_avbl` (`parent_id`, `available`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 4120
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC COMMENT = '省市区表'

CREATE TABLE `p_city`
(
    `id`           bigint(20) NOT NULL AUTO_INCREMENT,
    `name`         varchar(20)         DEFAULT NULL COMMENT '省 市 区 名称',
    `full_name`    varchar(255)        DEFAULT NULL COMMENT '省市区全名',
    `type`         int(11)             DEFAULT NULL COMMENT '类型:0:全国 1:省 2;市 3:区',
    `parent_id`    int(11)             DEFAULT NULL COMMENT '父类ID',
    `parent_name`  varchar(255)        DEFAULT NULL,
    `municipality` int(1)     NOT NULL DEFAULT '0' COMMENT '直辖市 0：不是；1：是',
    `weight`       int(10)    NOT NULL DEFAULT '0' COMMENT '权重 0：默认权重',
    `hot`          int(10)             DEFAULT '0' COMMENT '是否热门城市 0：否 1：是 用于代发货项目',
    `available`    tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否有效0无效，1有效',
    `created_at`   datetime            DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`   varchar(40)         DEFAULT 'system' COMMENT '创建人',
    `changed_at`   datetime            DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
    `changed_by`   varchar(40)         DEFAULT 'system' COMMENT '修改人',
    `version`      smallint(10)        DEFAULT '0' COMMENT '版本号',
    PRIMARY KEY (`id`) USING BTREE,
    KEY `parent_id` (`parent_id`) USING BTREE,
    KEY `parent_id_2` (`parent_id`, `available`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 4089
  DEFAULT CHARSET = utf8mb4 COMMENT = '省市区表'

CREATE TABLE `doctor`
(
    `id`                  bigint(20)       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`             bigint(20)                DEFAULT NULL,
    `name`                varchar(45)               DEFAULT NULL COMMENT '姓名',
    `gender`              int(11)                   DEFAULT NULL COMMENT '性别',
    `phone`               varchar(11)               DEFAULT NULL COMMENT '联系电话',
    `doctor_type`         int(11)                   DEFAULT '1' COMMENT '医生类型（0：A类，1：B类，2：C类）',
    `status`              int(11)          NOT NULL DEFAULT '4' COMMENT '认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善',
    `title_id`            int(11)                   DEFAULT NULL COMMENT '职级。0医师，1副主任医师，2主任医师，3主治医师，4主院医师',
    `department_id`       int(11)                   DEFAULT NULL COMMENT '部门id',
    `custom_department`   varchar(255)              DEFAULT NULL COMMENT '自定义科室department_id=0时有效',
    `hospital_id`         int(11)                   DEFAULT NULL COMMENT '医院ID，0代表其他',
    `hospital_name`       varchar(255)              DEFAULT NULL COMMENT '其他医院名称',
    `introduction`        text COMMENT '医生简介',
    `expertise`           text COMMENT '专业与专长',
    `notice`              text COMMENT '个人公告',
    `consultation_baymax` varchar(45)               DEFAULT NULL COMMENT '大白出诊时间',
    `consultation_time`   varchar(255)              DEFAULT NULL COMMENT '出诊时间',
    `outpatien_on`        varchar(45)               DEFAULT NULL COMMENT '门诊地址',
    `account_status`      int(11)                   DEFAULT '0' COMMENT '账户状态0:正常，1:禁用',
    `head_url`            varchar(255)              DEFAULT NULL COMMENT '头像地址',
    `city_id`             int(11)                   DEFAULT NULL COMMENT '城市id',
    `recomm_code`         varchar(256)     NOT NULL COMMENT '推荐码',
    `old_id`              int(11)                   DEFAULT NULL COMMENT '旧数据id，倒数据用',
    `old_user_id`         int(11)                   DEFAULT NULL COMMENT '旧数据b2c用户，倒数据用',
    `old_parent_id`       int(10) unsigned NOT NULL DEFAULT '0',
    `type`                int(11)          NOT NULL DEFAULT '0' COMMENT '测试帐号状态：0正式，1测试',
    `partner_id`          bigint(20)                DEFAULT NULL COMMENT '合作方ID(关联cms_bs_partner表ID)',
    `seal_image_origin`   varchar(255)              DEFAULT NULL COMMENT '签名图片文件路径(源文件)',
    `seal_image`          varchar(255)              DEFAULT NULL COMMENT '签名图片文件路径',
    `created_at`          datetime                  DEFAULT NULL COMMENT '创建时间',
    `changed_at`          datetime                  DEFAULT NULL COMMENT '修改时间',
    `label_type`          int(11)          NOT NULL DEFAULT '0' COMMENT '用户标签类型:0：默认无标签；1.种子医生标签；2：乡村医生；此标签业务逻辑采用二进制形式运算，支持混合标签。例如（01标示种子医生；10标示乡村医生；11标示种子医生+乡村医生）',
    `created_by`          varchar(255)              DEFAULT NULL COMMENT '创建人',
    `changed_by`          varchar(255)              DEFAULT NULL COMMENT '修改人',
    `submit_audit_time`   datetime                  DEFAULT NULL COMMENT '提交审核时间(最后提交审核时间)',
    `id_no`               varchar(255)              DEFAULT NULL COMMENT '身份证号',
    `cert_no`             varchar(255)              DEFAULT NULL COMMENT '资格证号',
    `record_status`       int(11)          NOT NULL DEFAULT '2' COMMENT '备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败',
    `is_public`           int(1)           NOT NULL DEFAULT '1' COMMENT '阳光化标识；1：非阳光化，2：阳光化',
    `authorize_status`    int(1)                    DEFAULT '1' COMMENT '授权医助0:禁止，1:允许',
    `prac_type`           int(1)           NOT NULL DEFAULT '0' COMMENT '医师执业类别(0:无 1：临床 2：中医)',
    `uc_user_id`          bigint(20)       NOT NULL DEFAULT '0' COMMENT '用户中心的用户id',
    `flag`                tinyint(1)       NOT NULL DEFAULT '0' COMMENT '标记是否注册环信',
    `encrypt_mobile`      varchar(64)      NOT NULL DEFAULT '' COMMENT '手机密文',
    `register_flag`       int(1)           NOT NULL DEFAULT '0' COMMENT '预约挂号开关:0-开，1-关',
    `register_limit`      int(11)          NOT NULL DEFAULT '0' COMMENT '挂号数量限制阈值',
    PRIMARY KEY (`id`),
    UNIQUE KEY `user_id` (`user_id`) USING BTREE,
    UNIQUE KEY `doctor_phone` (`phone`),
    KEY `idx_name` (`name`) USING BTREE,
    KEY `idx_ucUserId` (`uc_user_id`),
    KEY `idx_encrypt_mobile` (`encrypt_mobile`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 58647
  DEFAULT CHARSET = utf8mb4 COMMENT = '医生基础信息-培培'

CREATE TABLE `dr_medication_recom_detail`
(
    `id`                bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `recommend_id`      bigint(20) NOT NULL DEFAULT '0' COMMENT '推荐ID',
    `pid`               bigint(20)          DEFAULT NULL COMMENT '商品ID',
    `sku_id`            bigint(20) NOT NULL DEFAULT '0' COMMENT 'skuId',
    `name`              varchar(255)        DEFAULT NULL COMMENT '商品名',
    `common_name`       varchar(255)        DEFAULT NULL COMMENT '通用名',
    `quantity`          int(10)             DEFAULT NULL COMMENT '商品数量',
    `created_at`        datetime            DEFAULT NULL COMMENT '创建时间',
    `changed_at`        datetime            DEFAULT NULL COMMENT '修改时间',
    `usages`            varchar(255)        DEFAULT NULL COMMENT '用法用量',
    `bakup`             varchar(2000)       DEFAULT NULL COMMENT '备注',
    `dosage_cycle`      double(10, 2)       DEFAULT NULL COMMENT '用量周期',
    `dosage_cycle_unit` varchar(10)         DEFAULT NULL COMMENT '用量周期单位',
    `dosage_count`      varchar(20)         DEFAULT NULL COMMENT '用量次数',
    `each_dosage_count` varchar(20)         DEFAULT NULL COMMENT '每次用量',
    `each_dose_unit`    varchar(10)         DEFAULT NULL COMMENT '每次用量单位',
    `usage_method`      varchar(20)         DEFAULT NULL COMMENT '用法',
    `usage_time`        varchar(20)         DEFAULT NULL COMMENT '使用时间',
    `drug_cycle`        double(10, 2)       DEFAULT NULL COMMENT '用药周期',
    `drug_cycle_unit`   varchar(10)         DEFAULT NULL COMMENT '用药周期单位',
    `quantity_unit`     varchar(10)         DEFAULT NULL COMMENT '推荐购买数量单位',
    `sale_price`        int(10)             DEFAULT '0' COMMENT '药品销售价格(单位：分)',
    `recom_name`        varchar(255)        DEFAULT NULL COMMENT '处方合规化药品名称：通用名+规格',
    `prescription_type` tinyint(2) NOT NULL DEFAULT '0' COMMENT '处方类型 0：线上 1：线下',
    PRIMARY KEY (`id`),
    KEY `idx_recommendId_pid` (`recommend_id`, `pid`),
    KEY `idx_sku_id` (`sku_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 4932650
  DEFAULT CHARSET = utf8mb4 COMMENT = '用药推荐详情'

CREATE TABLE `recomm_prescription`
(
    `id`                      bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `recommend_id`            bigint(20)            DEFAULT NULL COMMENT '处方ID',
    `prescription_photo_name` varchar(50)  NOT NULL COMMENT '签名文件名称',
    `prescription_photo_url`  varchar(200) NOT NULL COMMENT '签名文件位置',
    `type`                    int(1)                DEFAULT NULL COMMENT '文件类型(1:原始处方, 2:医师签名, 3:药师签名)',
    `created_at`              datetime     NOT NULL COMMENT '创建时间',
    `version`                 int(10)      NOT NULL DEFAULT '0' COMMENT '版本控制',
    PRIMARY KEY (`id`),
    KEY `PRESIGN_DETAIL_INDEX_PRESIGN_ID` (`recommend_id`) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 3463726
  DEFAULT CHARSET = utf8mb4 COMMENT = '推荐药方原始信息'


CREATE TABLE `p_product`
(
    `id`                    bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `number`                varchar(20)  NOT NULL COMMENT '产品编号',
    `type`                  int(1)       NOT NULL COMMENT '商品种类 1:药品 2:保健品',
    `name`                  varchar(80)  NOT NULL COMMENT '商品名',
    `pinyin`                varchar(80)  NOT NULL COMMENT '汉语简拼',
    `common_name`           varchar(80)  NOT NULL COMMENT '通用名',
    `brand_name`            varchar(80)  NOT NULL COMMENT '品牌名称',
    `classification_id`     bigint(20)   NOT NULL COMMENT '基础分类',
    `relation_sku`          int(11)               DEFAULT '0' COMMENT '关联的sku数量',
    `data_integrity`        int(1)       NOT NULL DEFAULT '0' COMMENT '资料完整 0：不完整，1：完整',
    `nmpa_type`             int(1)                DEFAULT NULL COMMENT '安全分类，1：处方药；2：otc',
    `approval_number`       varchar(100) NOT NULL COMMENT '批准文号/注册证号',
    `production_enterprise` varchar(100) NOT NULL COMMENT '生产企业',
    `valid`                 int(1)       NOT NULL DEFAULT '1' COMMENT '是否有效，0：无效；1：有效',
    `created_at`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`            varchar(45)  NOT NULL DEFAULT 'system' COMMENT '创建人',
    `changed_by`            varchar(45)  NOT NULL DEFAULT 'system' COMMENT '修改人',
    `changed_at`            datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `version`               int(10)      NOT NULL DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`),
    UNIQUE KEY `number` (`number`) USING BTREE,
    KEY `idx_common_name` (`common_name`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 40741
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC COMMENT = '商品主表'

CREATE TABLE `patient`
(
    `id`              bigint(20)       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `party_user_id`   bigint(20)                DEFAULT NULL COMMENT '用户id',
    `open_id`         varchar(100)              DEFAULT NULL COMMENT '用户微信openId',
    `union_id`        varchar(100)     NOT NULL,
    `app_open_id`     varchar(100)              DEFAULT NULL COMMENT 'app用户微信openId',
    `qlk_id`          bigint(20)                DEFAULT NULL COMMENT '七乐康b2c用户id',
    `name`            varchar(45)               DEFAULT NULL COMMENT '真实姓名',
    `status`          int(1)           NOT NULL DEFAULT '0' COMMENT '认证状态 0：未认证；1：已认证',
    `gender`          int(11)                   DEFAULT NULL COMMENT '性别 0女1男',
    `age`             int(11)                   DEFAULT NULL COMMENT '龄年',
    `city_id`         int(11)                   DEFAULT NULL COMMENT '城市信息',
    `phone`           varchar(11)               DEFAULT NULL COMMENT '联系电话',
    `token`           varchar(256)              DEFAULT NULL COMMENT '患者已登陆token',
    `height`          int(11)                   DEFAULT NULL COMMENT '身高',
    `weight`          int(11)                   DEFAULT NULL COMMENT '体重',
    `created_at`      datetime         NOT NULL COMMENT '注册时间',
    `head_url`        varchar(255)              DEFAULT NULL COMMENT '头像地址',
    `account_status`  int(11)                   DEFAULT '0' COMMENT '账户状态0:正常，1:禁用',
    `nick_name`       varchar(45)               DEFAULT NULL COMMENT '昵称',
    `marital_status`  smallint(1)               DEFAULT NULL COMMENT '婚姻状况：0未婚；1已婚',
    `recom_doctor`    bigint(20)                DEFAULT NULL COMMENT '推广来源，第一个推荐患者关注公众号的医生，如果患者是自己搜索关注则无此记录',
    `old_id`          int(11)                   DEFAULT NULL COMMENT '旧数据表id，倒数据用',
    `label_type`      int(11)          NOT NULL DEFAULT '0' COMMENT '患者标签类型，0：默认无标签；1：有效患者标签',
    `regist_source`   int(1)           NOT NULL DEFAULT '0' COMMENT '注册来源 0：未知；1：自主注册；2：医生推荐；3：DM引流；4：咨询活动注册',
    `cancel`          int(1)           NOT NULL DEFAULT '0' COMMENT '取消关注 0：未知；1：未取消；2：已取消',
    `cancel_at`       datetime                  DEFAULT NULL COMMENT '取消关注时间',
    `type`            int(11)          NOT NULL DEFAULT '0' COMMENT '测试帐号状态：0正式，1测试',
    `first_case_tag`  int(1)           NOT NULL DEFAULT '0' COMMENT '首次上传病例标签。0:未上传；1:已上传',
    `device_sn`       varchar(255)              DEFAULT NULL COMMENT '设备编号',
    `model`           varchar(255)              DEFAULT NULL COMMENT '机型',
    `ip`              varchar(255)              DEFAULT NULL COMMENT '登录IP',
    `login_addr`      varchar(255)              DEFAULT NULL COMMENT '登录地',
    `id_card`         varchar(255)              DEFAULT NULL COMMENT '身份证号',
    `birthday`        datetime                  DEFAULT NULL COMMENT '出生日期',
    `changed_at`      datetime                  DEFAULT NULL COMMENT '修改时间',
    `agency_id`       int(11) unsigned NOT NULL DEFAULT '1' COMMENT '机构id，关联cms_record_agency表',
    `wx_union_id`     varchar(100)     NOT NULL DEFAULT '' COMMENT '微信用户的unionid',
    `uc_user_id`      bigint(20)       NOT NULL DEFAULT '0' COMMENT '用户中心的用户id',
    `flag`            tinyint(1)       NOT NULL DEFAULT '0' COMMENT '标记是否注册环信',
    `encrypt_mobile`  varchar(64)      NOT NULL DEFAULT '' COMMENT '手机密文',
    `encrypt_id_card` varchar(64)      NOT NULL DEFAULT '' COMMENT '身份证密文',
    PRIMARY KEY (`id`),
    KEY `open_id` (`open_id`),
    KEY `index_app_open_id` (`app_open_id`),
    KEY `patient_phone` (`phone`),
    KEY `idx_union_id` (`union_id`) USING BTREE,
    KEY `idx_wxUnionId` (`wx_union_id`),
    KEY `idx_ucUserId` (`uc_user_id`),
    KEY `idx_encrypt_mobile` (`encrypt_mobile`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1461434
  DEFAULT CHARSET = utf8mb4 COMMENT = '病人基础信息-培培'

CREATE TABLE `recom_audit_log`
(
    `id`              bigint(20)  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `recom_id`        bigint(20)  NOT NULL COMMENT '处方ID',
    `serial_number`   varchar(30) NOT NULL COMMENT '处方编号',
    `doctor_id`       bigint(20)  NOT NULL COMMENT '医生ID',
    `doctor_name`     varchar(40)          DEFAULT NULL COMMENT '医生姓名',
    `patient_id`      bigint(20)  NOT NULL COMMENT '患者ID',
    `patient_name`    varchar(40)          DEFAULT NULL COMMENT '患者姓名',
    `status`          int(1)      NOT NULL DEFAULT '0' COMMENT '审核状态(0:待审核,1:通过,2:不通过)',
    `audit_type`      int(1)      NOT NULL COMMENT '审核类型(1:系统,2:人工)',
    `remark`          varchar(200)         DEFAULT NULL COMMENT '审核备注',
    `pharmacist_id`   bigint(20)           DEFAULT NULL COMMENT '审核药师id',
    `pharmacist_name` varchar(20)          DEFAULT NULL COMMENT '审核药师姓名',
    `audit_time`      datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审核时间',
    `created_at`      datetime             DEFAULT NULL COMMENT '创建时间',
    `created_by`      varchar(40)          DEFAULT 'system' COMMENT '创建人',
    `changed_at`      datetime             DEFAULT NULL COMMENT '修改时间',
    `changed_by`      varchar(40)          DEFAULT NULL COMMENT '修改人',
    `version`         int(10)              DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uniq_recomId` (`recom_id`),
    KEY `idx_changeAt_doctorId_recomId_status` (`changed_at`, `doctor_id`, `recom_id`, `status`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1131764
  DEFAULT CHARSET = utf8mb4

CREATE TABLE `cure_consult`
(
    `id`                  bigint(20) unsigned NOT NULL COMMENT '主键',
    `group_id`            varchar(50)         NOT NULL COMMENT '群组id',
    `consult_type`        int(11)             NOT NULL COMMENT '问诊类型：0图文问诊、1音视频问诊',
    `consult_status`      tinyint(1)          NOT NULL DEFAULT '0' COMMENT '问诊状态：0待问诊（待支付）、1进行中、2问诊自动结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊',
    `creator_type`        int(11)             NOT NULL COMMENT '发起人类型：0患者发起、1医生发起、2医助发起',
    `doctor_id`           bigint(20)          NOT NULL COMMENT '医生用户中心id',
    `patient_id`          bigint(20)          NOT NULL COMMENT '患者用户中心id',
    `start_time`          datetime            NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '开始时间（付费从支付成功算起；免费和创建时间相同）',
    `end_time`            datetime            NOT NULL DEFAULT '1970-01-01 00:00:00' COMMENT '结束时间',
    `free`                tinyint(4)          NOT NULL DEFAULT '0' COMMENT '是否免费：0是、1否',
    `price`               int(11)             NOT NULL DEFAULT '0' COMMENT '价格，以分为单位',
    `created_at`          timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`          bigint(20)          NOT NULL COMMENT '创建人',
    `changed_at`          timestamp           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `changed_by`          bigint(20)          NOT NULL COMMENT '更新人',
    `delete_flag`         tinyint(4)          NOT NULL DEFAULT '0' COMMENT '删除标记：1已删除，0未删除',
    `doctor_assistant_id` bigint(20)          NOT NULL DEFAULT '0' COMMENT '医助id',
    `old_patient_id`      bigint(20)          NOT NULL DEFAULT '0' COMMENT '患者旧id',
    `agency_id`           int(11)             NOT NULL DEFAULT '0' COMMENT '互联网医院id',
    `consult_source`      int(11)             NOT NULL DEFAULT '0' COMMENT '问诊来源：0：在线问诊 1：预约挂号 6:医生主动续方 7:患者申请续方',
    PRIMARY KEY (`id`),
    KEY `idx_doctor_id_patient_id_status` (`doctor_id`, `patient_id`, `consult_status`),
    KEY `idx_group_id` (`group_id`),
    KEY `idx_created` (`created_at`),
    KEY `idx_patientId` (`patient_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT = '问诊'

CREATE TABLE `dr_medication_recom_info`
(
    `id`                     bigint(20)   NOT NULL AUTO_INCREMENT,
    `recommend_id`           bigint(20)   NOT NULL COMMENT '推荐ID',
    `doctor_id`              bigint(20)   NOT NULL COMMENT '医生ID',
    `patient_id`             bigint(20)   NOT NULL COMMENT '患者ID',
    `doctor_name`            varchar(45)  NOT NULL COMMENT '医生姓名',
    `patient_name`           varchar(45)  NOT NULL COMMENT '患者姓名',
    `patient_age`            int(3)       NOT NULL COMMENT '患者年龄',
    `patient_age_unit`       varchar(10)           DEFAULT NULL COMMENT '患者年龄单位',
    `patient_gender`         int(1)       NOT NULL COMMENT '患者性别 0:女,1:男',
    `hospital_name`          varchar(255) NOT NULL,
    `department_name`        varchar(45)  NOT NULL COMMENT '科室名',
    `record_hospital_id`     int(11)      NOT NULL COMMENT '备案医院ID',
    `doctor_sign_status`     int(1)       NOT NULL DEFAULT '-1' COMMENT '医生电子签名状态(-1:不需要签名 0:未签名,1:已签名(含部分签名成功),2:签名失败)',
    `doctor_sign_time`       datetime              DEFAULT NULL COMMENT '医生电子签名时间',
    `pharmacist_name`        varchar(45)           DEFAULT NULL COMMENT '药师姓名',
    `pharmacist_sign_status` int(1)       NOT NULL DEFAULT '0' COMMENT '药师电子签名状态(0:未签名,1:已签名)',
    `pharmacist_sign_time`   datetime              DEFAULT NULL COMMENT '药师电子签名时间',
    `checking_status`        int(1)       NOT NULL DEFAULT '0' COMMENT '处方审核状态 0:默认(不需要审核), 1:审核中, 2:审核通过, 3:审核不通过',
    `checking_desc`          varchar(500)          DEFAULT NULL COMMENT '处方审核结果描述',
    `checking_config`        int(1)       NOT NULL DEFAULT '0' COMMENT '审核开关(0:关闭,1:自动审核,2:人工审核)',
    `checking_delay`         int(11)      NOT NULL DEFAULT '0' COMMENT '自动审核延迟时间(秒)',
    `checking_pin_status`    int(1)       NOT NULL DEFAULT '0' COMMENT '审核PIN码开关状态(0:关闭,1:开启)',
    `pharmacist_sign_config` int(1)       NOT NULL DEFAULT '0' COMMENT '药师签名开关配置(0:关闭,1:开启)',
    `send_type`              tinyint(2)   NOT NULL DEFAULT '0' COMMENT '处方开具方式(0:签名开出 1:免签开出)',
    `tips`                   varchar(255)          DEFAULT NULL COMMENT 'B2C处方提示',
    `show_public_fee`        int(1)       NOT NULL DEFAULT '0' COMMENT '患者是否展示阳光化诊金费用(0:不展示,1:展示)',
    `consult_fee`            int(11)      NOT NULL DEFAULT '0' COMMENT '咨询费金额(单位分)',
    `visit_fee`              int(11)      NOT NULL DEFAULT '0' COMMENT '随访服务费金额(单位分)',
    `created_at`             datetime              DEFAULT NULL COMMENT '创建时间',
    `created_by`             varchar(45)           DEFAULT NULL COMMENT '创建人',
    `changed_at`             datetime              DEFAULT NULL COMMENT '修改时间',
    `changed_by`             varchar(45)           DEFAULT NULL COMMENT '修改人',
    `version`                int(10)               DEFAULT '0' COMMENT '乐观锁',
    `check_medication_name`  varchar(45)           DEFAULT NULL COMMENT '核对发药人',
    `check_medication_time`  datetime              DEFAULT NULL COMMENT '核对发药时间',
    `uc_doctor_id`           bigint(20)   NOT NULL DEFAULT '0' COMMENT '用户中心的医生用户ID',
    `uc_patient_id`          bigint(20)   NOT NULL DEFAULT '0' COMMENT '用户中心的患者用户ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `recommend_id_UNIQUE` (`recommend_id`),
    KEY `doctor_Id_patientId_IDX` (`doctor_id`, `patient_id`),
    KEY `idx_ucPatientId` (`uc_patient_id`),
    KEY `idx_ucDoctorId` (`uc_doctor_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1221556
  DEFAULT CHARSET = utf8mb4 COMMENT = '推荐处方信息'

CREATE TABLE `dr_patient_remarkname`
(
    `id`            bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `doctor_id`     bigint(20) NOT NULL COMMENT '医生id',
    `patient_id`    bigint(20) NOT NULL COMMENT '患者id',
    `remark_name`   varchar(45)         DEFAULT NULL COMMENT '备注名',
    `created_at`    datetime            DEFAULT NULL COMMENT '创建时间',
    `changed_at`    datetime            DEFAULT NULL COMMENT '最后修改时间',
    `gender`        tinyint(1)          DEFAULT NULL COMMENT '性别 0女 1男 2未知',
    `age`           int(11)             DEFAULT NULL COMMENT '年龄',
    `phone`         varchar(11)         DEFAULT NULL COMMENT '联系电话',
    `address`       varchar(100)        DEFAULT NULL COMMENT '地址',
    `edited`        tinyint(1)          DEFAULT '0' COMMENT '医生是否编辑过患者资料：0.未编辑 1.编辑过',
    `created_by`    varchar(100)        DEFAULT NULL COMMENT '创建人',
    `changed_by`    varchar(100)        DEFAULT NULL COMMENT '修改人',
    `version`       int(10)             DEFAULT '0' COMMENT '版本号',
    `uc_doctor_id`  bigint(20) NOT NULL DEFAULT '0' COMMENT '用户中心的医生用户ID',
    `uc_patient_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户中心的患者用户ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `drid_patid_un_idx` (`doctor_id`, `patient_id`) USING BTREE,
    KEY `patien_remarkname_index` (`remark_name`) USING BTREE,
    KEY `idx_ucPatientId` (`uc_patient_id`),
    KEY `idx_ucDoctorId` (`uc_doctor_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 62969
  DEFAULT CHARSET = utf8mb4 COMMENT = '医生下患者备注名表'



CREATE TABLE `dr_login`
(
    `id`              bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `phone_num`       varchar(11)  NOT NULL DEFAULT '' COMMENT '电话',
    `password`        varchar(50)  NOT NULL DEFAULT '' COMMENT '密码',
    `inviter_code`    varchar(10)           DEFAULT NULL COMMENT '推荐人的推荐码(上级)',
    `type`            int(11)               DEFAULT NULL COMMENT '推广类型0:商务代表，1:医生,2:其他(主动注册)',
    `relation_id`     bigint(20)            DEFAULT '0' COMMENT '关联Id(上级)，即邀请码对应的商务代表或者医生的id',
    `salt`            varchar(256) NOT NULL COMMENT '密码盐',
    `recomm_code`     varchar(256) NOT NULL DEFAULT '' COMMENT '推荐码（本人）',
    `last_login_time` datetime              DEFAULT NULL COMMENT '最后一次登陆时间',
    `token`           varchar(256)          DEFAULT NULL COMMENT '医生已登陆token',
    `device_sn`       varchar(255)          DEFAULT NULL COMMENT '设备编号',
    `model`           varchar(255)          DEFAULT NULL COMMENT '机型',
    `ip`              varchar(255)          DEFAULT NULL COMMENT '登录IP',
    `login_addr`      varchar(255)          DEFAULT NULL COMMENT '登录地',
    `last_pwd_modify` datetime              DEFAULT NULL COMMENT '最近改密时间',
    `created_by`      varchar(255)          DEFAULT NULL COMMENT '创建人',
    `created_at`      datetime              DEFAULT NULL COMMENT '创建时间',
    `changed_by`      varchar(255)          DEFAULT NULL COMMENT '修改人',
    `changed_at`      datetime              DEFAULT NULL COMMENT '修改时间',
    `reg_type`        int(11)               DEFAULT '0' COMMENT '页面注册类型(推广),0:app，1:微信，2:dayone小程序,3:H5注册页',
    `uc_user_id`      bigint(20)   NOT NULL DEFAULT '0' COMMENT '用户中心的用户id',
    `encrypt_mobile`  varchar(64)  NOT NULL DEFAULT '' COMMENT '手机密文',
    PRIMARY KEY (`id`),
    KEY `phoneIndex` (`phone_num`) USING BTREE,
    KEY `idx_ucUserId` (`uc_user_id`),
    KEY `idx_encrypt_mobile` (`encrypt_mobile`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 60179
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC


CREATE TABLE `p_sku`
(
    `id`                  bigint(20)  NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id`          bigint(20)  NOT NULL COMMENT '商品ID',
    `number`              varchar(20)          DEFAULT NULL COMMENT 'SKU 编码',
    `name`                varchar(80)          DEFAULT NULL COMMENT 'SKU名称（商品名 通用名 规格）',
    `packing_spec`        varchar(100)         DEFAULT NULL COMMENT '包装规格(0.25g*12片*2板/盒)',
    `packing_unit`        varchar(20)          DEFAULT '' COMMENT '外包装单位（盒,瓶...)',
    `packing_unit_limit`  varchar(20)          DEFAULT '' COMMENT '最小包装单位（片,粒...）',
    `packing_unit_number` int(5)               DEFAULT NULL COMMENT '单位包装规格数量（24）',
    `spec_unit`           varchar(100)         DEFAULT NULL COMMENT '规格单位（板）',
    `spec_value`          int(11)              DEFAULT NULL COMMENT '规格值',
    `specification`       varchar(50)          DEFAULT '' COMMENT '规格',
    `total_sale`          int(10)     NOT NULL DEFAULT '0' COMMENT '累计售出',
    `sale_price`          int(10)     NOT NULL COMMENT '售价(分)',
    `weight`              int(5)      NOT NULL DEFAULT '0' COMMENT '重量(克)',
    `status`              int(1)      NOT NULL DEFAULT '0' COMMENT '状态(0:下架,1:正常)',
    `default_sku`         int(1)      NOT NULL DEFAULT '1' COMMENT '是否默认 0：是 1：否',
    `created_at`          datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`          varchar(40) NOT NULL DEFAULT 'system' COMMENT '创建人',
    `changed_at`          datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `changed_by`          varchar(40) NOT NULL DEFAULT 'system' COMMENT '修改人',
    `version`             int(10)     NOT NULL DEFAULT '0' COMMENT '乐观锁',
    `comm_attribute`      tinyint(1)           DEFAULT '0' COMMENT '商品属性 以数字字典配置为准 ',
    PRIMARY KEY (`id`),
    UNIQUE KEY `number` (`number`) USING BTREE,
    KEY `idx_changed_at` (`changed_at`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 40942
  DEFAULT CHARSET = utf8mb4 COMMENT = '单品表'

CREATE TABLE `dr_medication_recom`
(
    `id`                  bigint(20)       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `doctor_id`           bigint(20)                DEFAULT NULL COMMENT '医生ID',
    `patient_id`          bigint(20)                DEFAULT NULL COMMENT '患者ID',
    `order_id`            varchar(255)              DEFAULT NULL COMMENT '订单ID',
    `session_id`          bigint(20)                DEFAULT '0' COMMENT '问诊记录id（对应表consult_session）',
    `order_amount`        int(11)                   DEFAULT '0' COMMENT '订单金额，单位分',
    `status`              int(11)          NOT NULL DEFAULT '0' COMMENT '推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消',
    `created_at`          datetime                  DEFAULT NULL COMMENT '创建时间',
    `changed_at`          datetime                  DEFAULT NULL COMMENT '修改时间',
    `ext_id`              varchar(255)              DEFAULT NULL COMMENT '部批次ID，用于标记区分同一次请求',
    `type`                int(1)           NOT NULL DEFAULT '1' COMMENT '荐类型：1:普通推荐,2:求药推荐,3系统推荐',
    `require_id`          bigint(20)       NOT NULL DEFAULT '0' COMMENT '求药ID',
    `expire_at`           datetime                  DEFAULT NULL COMMENT '推荐有效期',
    `diagnosis`           varchar(800)              DEFAULT NULL COMMENT '方笺临床诊断 V2.5.0',
    `serial_number`       varchar(200)              DEFAULT NULL COMMENT '方笺流水编号 V2.5.0',
    `main_complaint`      varchar(200)     NOT NULL DEFAULT '' COMMENT '主诉',
    `force_recom`         int(1)           NOT NULL DEFAULT '0' COMMENT '强制推荐标识 0:推荐未发送, 1:非强制推荐,2:强制推荐(不进行电子签名)',
    `visiable`            tinyint(1)                DEFAULT '0' COMMENT '是否在续方列表中删除(0-否,1-是)',
    `last_require_at`     datetime                  DEFAULT NULL COMMENT '上次患者求药时间',
    `collect_status`      int(1)           NOT NULL DEFAULT '1' COMMENT '病历数据收集状态：1:同意收集,2:不同意收集,3未达到提示标准（不通知） 4 暂不同意',
    `origin_recom`        bigint(20)                DEFAULT NULL COMMENT '推荐来源Id（续方的推荐）',
    `data_source`         int(1)                    DEFAULT '0' COMMENT '数据来源渠道：0 app（默认）',
    `safe_status`         int(1)                    DEFAULT '0' COMMENT '触发安全用药发送标记：0 正常 1 非安全用药强制发送',
    `invalid`             int(1)                    DEFAULT '0' COMMENT '作废状态：0 正常 1 作废',
    `invalid_at`          datetime                  DEFAULT NULL COMMENT '作废时间',
    `recom_type`          int(1) unsigned  NOT NULL DEFAULT '1' COMMENT '处方类型：1 西药处方 2 中药处方 --中药需求添加字段',
    `dosage_type`         int(1) unsigned           DEFAULT '0' COMMENT '剂量类型：1 颗粒剂量 2 饮片剂量 --中药需求添加字段',
    `medicine_detail`     text COMMENT '药品详情 --中药需求添加字段',
    `summation`           varchar(255)              DEFAULT '' COMMENT '小计 --中药需求添加字段',
    `usage_dosage`        varchar(255)              DEFAULT '' COMMENT '用法用量 --中药需求添加字段',
    `advice`              varchar(255)              DEFAULT '' COMMENT '医嘱 --中药需求添加字段',
    `consult_reminder`    int(10) unsigned          DEFAULT '0' COMMENT '复诊提醒 --中药需求添加字段',
    `taboo`               varchar(255)              DEFAULT '' COMMENT '服用禁忌 --中药需求添加字段',
    `posts_num`           int(10) unsigned          DEFAULT '0' COMMENT '贴数 --中药需求添加字段',
    `prescription_amount` bigint(20) unsigned       DEFAULT '0' COMMENT '开方金额 --中药需求添加字段',
    `agency_id`           int(11) unsigned NOT NULL DEFAULT '1' COMMENT '机构id，关联cms_record_agency表',
    `business_id`         bigint(20)                DEFAULT NULL COMMENT '医药代表id',
    `recom_name`          varchar(200)              DEFAULT '' COMMENT '处方名称',
    `recom_source`        int(1)                    DEFAULT '0' COMMENT '处方来源：1推荐方 2常用方 3历史处方 4新建处方 5续方处方',
    `prescription_id`     bigint(20) unsigned       DEFAULT '0' COMMENT '处方ID',
    `uc_doctor_id`        bigint(20)       NOT NULL DEFAULT '0' COMMENT '用户中心的医生用户ID',
    `uc_patient_id`       bigint(20)       NOT NULL DEFAULT '0' COMMENT '用户中心的患者用户ID',
    `prescription_source` int(1)           NOT NULL DEFAULT '0' COMMENT '处方来源：1推荐方 2常用方 3历史处方 4新建处方 5续方处方 8预约挂号',
    `refund_status`       tinyint(1)       NOT NULL DEFAULT '0' COMMENT '售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款 ',
    `refund_amount`       bigint(20) unsigned       DEFAULT '0' COMMENT '退款金额',
    `is_modify`           tinyint(2)       NOT NULL DEFAULT '0' COMMENT '推荐处方模板是否修改0：否，1：是 2:不计修改',
    `pharmacy_remark`     varchar(400)              DEFAULT '' COMMENT '药房备注 --中医需求添加字段',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uniq_serialNumber` (`serial_number`),
    KEY `idx_patientId_doctorId` (`patient_id`, `doctor_id`) USING BTREE,
    KEY `doctor_id` (`doctor_id`, `patient_id`, `ext_id`) USING BTREE,
    KEY `session_index` (`session_id`, `patient_id`),
    KEY `idx_doctorId_created_at` (`doctor_id`, `created_at`) USING BTREE,
    KEY `idx_createdAt` (`created_at`),
    KEY `idx_prescriptionId` (`prescription_id`),
    KEY `idx_ucPatientId` (`uc_patient_id`),
    KEY `idx_ucDoctorId` (`uc_doctor_id`),
    KEY `idx_requireId` (`require_id`) USING BTREE,
    KEY `idx_expireAt` (`expire_at`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1222219
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC COMMENT = '用药推荐'



CREATE TABLE `p_medicine`
(
    `id`                             bigint(20)    NOT NULL AUTO_INCREMENT COMMENT '主键',
    `product_id`                     bigint(20)    NOT NULL COMMENT '商品ID',
    `number`                         varchar(20)   NOT NULL COMMENT '产品编号',
    `name`                           varchar(200)  NOT NULL COMMENT '商品名称 拼接规则：品牌 商品名 通用名',
    `drug_name`                      varchar(200)           DEFAULT NULL COMMENT '药品名',
    `common_name`                    varchar(200)  NOT NULL COMMENT '通用名',
    `brand_name`                     varchar(200)           DEFAULT NULL COMMENT '品牌名称',
    `english_name`                   varchar(200)           DEFAULT NULL COMMENT '英文名',
    `pinyin`                         varchar(200)           DEFAULT NULL COMMENT '汉语拼音',
    `nmpa_type`                      int(1)        NOT NULL COMMENT '安全分类，1：处方药；2：otc',
    `pharmacology_classification_id` bigint(20)    NOT NULL COMMENT '药理分类ID',
    `agent_classification_id`        bigint(20)    NOT NULL COMMENT '型剂分类ID',
    `drug_classification_id`         bigint(20)    NOT NULL COMMENT '药品分类ID',
    `approval_number`                varchar(100)  NOT NULL COMMENT '批准文号/注册证号',
    `standard_code`                  varchar(100)  NOT NULL COMMENT '药品本位码',
    `material_type`                  int(2)        NOT NULL COMMENT '原料分类，1：中药；2：西药；3：血液制品；4：诊断制剂',
    `category_id`                    bigint(20)    NOT NULL COMMENT '展示分类ID',
    `packing_unit`                   varchar(20)   NOT NULL COMMENT '外包装单位（盒、瓶。。。)',
    `packing_unit_limit`             varchar(20)   NOT NULL COMMENT '最小包装单位（片、粒。。。）',
    `specification`                  varchar(500)  NOT NULL COMMENT '规格',
    `storage`                        varchar(500)  NOT NULL COMMENT '贮藏',
    `chemical_name`                  varchar(500)           DEFAULT NULL COMMENT '化学名称',
    `ingredients`                    varchar(500)           DEFAULT NULL COMMENT '成分',
    `phenotypic_trait`               varchar(500)           DEFAULT NULL COMMENT '性状',
    `indications`                    varchar(500)  NOT NULL COMMENT '适应症',
    `usage_dosage`                   varchar(2000) NOT NULL COMMENT '用法用量',
    `adverse_effects`                varchar(2000)          DEFAULT NULL COMMENT '不良反应',
    `contraindications`              varchar(2000)          DEFAULT NULL COMMENT '禁忌',
    `matters_needing_attention`      varchar(5000)          DEFAULT NULL COMMENT '注意事项',
    `production_enterprise`          varchar(100)  NOT NULL COMMENT '生产企业',
    `period_validity`                varchar(100)  NOT NULL COMMENT '有效期',
    `execution_standard`             varchar(100)  NOT NULL COMMENT '执行标准',
    `created_at`                     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by`                     varchar(45)   NOT NULL DEFAULT 'system' COMMENT '创建人',
    `changed_at`                     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `changed_by`                     varchar(45)   NOT NULL DEFAULT 'system' COMMENT '修改人',
    `version`                        int(10)       NOT NULL DEFAULT '0' COMMENT '乐观锁',
    `medicine_attribute_id`          tinyint(1)    NOT NULL DEFAULT '1' COMMENT '药品属性：1常用药，2特效药',
    PRIMARY KEY (`id`),
    KEY `idx_productId` (`product_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 40658
  DEFAULT CHARSET = utf8mb4
  ROW_FORMAT = DYNAMIC COMMENT = '药品表'


CREATE TABLE `p_classification`
(
    `id`         bigint(11)   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`  bigint(11)   NOT NULL COMMENT '上级分类id，为0代表当前分类为一级',
    `name`       varchar(100) NOT NULL COMMENT '名称',
    `type`       int(1)       NOT NULL COMMENT '类型：1 药理分类，2型剂分类， 3药品分类',
    `order_num`  int(10)      NOT NULL DEFAULT '0' COMMENT '排序',
    `code`       varchar(50)           DEFAULT NULL COMMENT '编码',
    `created_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `created_by` varchar(255) NOT NULL COMMENT '创建人',
    `changed_at` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `changed_by` varchar(255) NOT NULL COMMENT '修改人',
    `version`    int(10)      NOT NULL DEFAULT '0' COMMENT '乐观锁',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 462
  DEFAULT CHARSET = utf8mb4 COMMENT = '基础分类'





