package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface DrMessageConsultOrderMapper extends BaseMapper<DrMessageConsultOrder> {
    @Transactional(readOnly = true)
    List<DrMessageConsultOrder> getSessionIdAndPriceByDoctorId(@Param("doctorId") Long doctorId);
}
