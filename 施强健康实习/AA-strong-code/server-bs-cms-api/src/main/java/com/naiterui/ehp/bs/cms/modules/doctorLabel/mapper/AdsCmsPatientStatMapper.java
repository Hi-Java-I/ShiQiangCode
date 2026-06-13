package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计新增患者数
 *
 * @author xushaohua
 * @date 2022/2/17
 */
@DS(DsName.ANALYSE)
public interface AdsCmsPatientStatMapper extends BaseMapper<Object> {

    List<Long> getIncreaseDoctorIds(@Param("stat15daysBefore") LocalDateTime stat15daysBefore, @Param("statDate") LocalDateTime statDate);
}
