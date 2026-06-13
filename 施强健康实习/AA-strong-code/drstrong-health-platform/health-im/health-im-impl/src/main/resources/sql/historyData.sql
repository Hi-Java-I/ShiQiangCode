ALTER TABLE `ehp`.`doctor`
ADD COLUMN `flag` tinyint(2) NOT NULL DEFAULT 0 COMMENT '标记是否注册环信';

ALTER TABLE `ehp`.`patient`
ADD COLUMN `flag` tinyint(2) NOT NULL DEFAULT 0 COMMENT '标记是否注册环信';

ALTER TABLE `ehp`.`bs_user_info`
ADD COLUMN `flag` tinyint(2) NOT NULL DEFAULT 0 COMMENT '标记是否注册环信';

ALTER TABLE `ehp`.`uc_user`
ADD COLUMN `flag` tinyint(2) NOT NULL DEFAULT 0 COMMENT '标记是否注册环信';

ALTER TABLE `ehp`.`patient_personal_doctor`
ADD COLUMN `flag` tinyint(2) NOT NULL DEFAULT 0 COMMENT '标记是否创建群聊';


