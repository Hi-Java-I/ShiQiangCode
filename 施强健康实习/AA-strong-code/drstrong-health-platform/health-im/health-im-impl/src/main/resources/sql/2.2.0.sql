-- 新增身份字段  修改索引
ALTER TABLE `ehp`.`im_user_group_setting`
ADD COLUMN `identity_type` int(11) NOT NULL DEFAULT 1 COMMENT '身份：1 医生，0患者，6医助',
DROP INDEX `index_user_id_group_id`,
ADD UNIQUE INDEX `uniq_user_id_group_id`(`user_id`, `group_id`, `identity_type`) USING BTREE;