package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.MedicationRecomDetail;

@DS(DsName.EHP)
public interface MedicationRecomDetailMapper extends BaseMapper<MedicationRecomDetail> {

}
