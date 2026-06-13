package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bs.recommend.controller.v2.vo.LastRecomServiceVO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.SendRecommendCheckRequest;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IPrescriptionV2Service {

    Integer getIsDrugArchiveByDoctorPatientId(Long doctorId, Long patientId);

    /**
     * 批量获取医患是否建档
     *
     * @param doctorId   医生id
     * @param patientIds 患者id
     * @return {@link Map}<{@link String}, {@link Integer}>
     */
    Map<String, Long> batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds);

    Integer getDoctorPatientArchiveByUcId(Long ucDoctorId, Long ucPatientId);

    /**
     * 销售端获取医患最近一次服务【线上处方/线下处方/健康辅助方】
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return {@link LastRecomServiceVO}
     */
    LastRecomServiceVO getDoctorPatientLastRecomService(Long doctorId, Long patientId);




    /**
     * 获取线上病历建档患者id
     * 新逻辑：该医生是否给患者发送过审核通过的处方
     */
    List<Long> getPatientIdArchiveListByDoctorId(Long doctorId);

    Integer getIsDrugArchiveByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId);

    Integer getIsDrugArchiveByUcDoctorPatientIdBusinessTime(Long ucDoctorId, Long ucPatientId, Long businessTimeTimeStamp);

    void check(SendRecommendCheckRequest request);
}
