package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrBusinessSwitch;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DrBusinessSwitchMapper extends BaseMapper<DrBusinessSwitch> {


    Integer getDrBusinessSwitch(Long doctorId);
}