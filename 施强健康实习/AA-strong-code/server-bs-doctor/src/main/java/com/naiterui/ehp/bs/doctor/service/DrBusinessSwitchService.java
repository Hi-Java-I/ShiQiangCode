package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.doctor.DoctorSwitchVO;
import com.naiterui.ehp.bp.domain.DrBusinessSwitch;
import com.naiterui.ehp.bp.support.exception.BusinessException;

import java.util.Map;

/**
* 医生业务开关表
*
* @author zzw
* @date 2022-06-10 11:57:21
*/

public interface DrBusinessSwitchService extends IService<DrBusinessSwitch>{

    boolean pharmacyRemarkSwitchOperat(Long ucDoctorId, Integer switchStatus) throws BusinessException;

    Integer getPharmacyRemarkSwitchStatus(Long ucDoctorId) throws BusinessException;

    Integer getDoctorSwitchStatus(Long ucDoctorId, Integer switchType);

    Map<String, Integer> getEvaluationAndPennantSwitchStatus(Long ucDoctorId);

    Boolean updateDoctorBusinessSwitchStatus(Long ucDoctorId, Integer switchType, Integer switchStatus);

    DoctorSwitchVO getDoctorBusinessSwitch(Long ucDoctorId);
}