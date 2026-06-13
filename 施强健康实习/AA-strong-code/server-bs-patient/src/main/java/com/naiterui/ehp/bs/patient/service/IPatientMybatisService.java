package com.naiterui.ehp.bs.patient.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.naiterui.ehp.bp.domain.Patient;

import java.util.List;
import java.util.Set;

public interface IPatientMybatisService extends IService<Patient> {
    Patient getPatientByOpenId(String openId);

    Patient getPatientByUnionId(String unionId);

    List<Patient> queryPatientByIds(Set<Long> ucPatientIds);

    Patient getByPhone(String phoneNum);

    Patient getByPhone(String phoneNum, Integer agencyId);

    Patient getPatientByUcUserId(Long ucUserId);

    Patient getPatientByUcUserIdAndAgencyId(Long ucUserId, Integer code);

    /**
     * 更新患者基础信息
     *
     * @author liuqiuyi
     * @date 2025/8/18 10:30
     */
    void updateBaseInfoById(Patient patient);
}
