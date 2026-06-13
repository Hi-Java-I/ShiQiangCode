package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrBusinessSwitch;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Mapper;

/**
* 医生业务开关表
*
* @author zzw
* @date 2022-06-10 11:57:21
*/
@DS(DsName.EHP)
public interface DrBusinessSwitchMapper extends BaseMapper<DrBusinessSwitch>{


    void modifyEvaluationFlag(Long doctorId, Integer status);
}