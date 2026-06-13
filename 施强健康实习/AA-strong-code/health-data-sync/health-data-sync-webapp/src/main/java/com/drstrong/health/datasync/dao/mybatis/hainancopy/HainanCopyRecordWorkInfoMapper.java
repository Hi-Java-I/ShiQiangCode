package com.drstrong.health.datasync.dao.mybatis.hainancopy;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.hainancopy.entity.HainanCopyRecordWorkInfo;

@DS(DsName.HAI_NAN_EHP_COPY)
public interface HainanCopyRecordWorkInfoMapper extends BaseMapper<HainanCopyRecordWorkInfo> {

}
