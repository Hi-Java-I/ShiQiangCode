package com.naiterui.ehp.bs.doctor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.DrBusinessSwitch;
import org.apache.ibatis.annotations.Mapper;

/**
* 医生业务开关表
*
* @author zzw
* @date 2022-06-10 11:57:21
*/
@Mapper
public interface DrBusinessSwitchMapper extends BaseMapper<DrBusinessSwitch>{


    /**
     * 获取满意度评价开关
     * @param doctorId
     * @return
     */
    Integer getDrBusinessSwitch(Long doctorId);
}