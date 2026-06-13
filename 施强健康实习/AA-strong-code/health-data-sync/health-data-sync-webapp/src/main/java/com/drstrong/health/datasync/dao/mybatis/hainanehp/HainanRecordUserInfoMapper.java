package com.drstrong.health.datasync.dao.mybatis.hainanehp;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.hainanehp.entity.HainanRecordUserInfo;

@DS(DsName.HAI_NAN_EHP)
public interface HainanRecordUserInfoMapper extends BaseMapper<HainanRecordUserInfo> {

}
