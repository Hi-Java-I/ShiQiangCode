package com.naiterui.ehp.bs.patient.service;

import com.drstrong.health.common.request.SavePatientHealthColumnReq;
import com.drstrong.health.common.vo.PatientHealthColumnVO;

import java.util.List;

/**
 * @author huangpeng
 * @description HealthColumnService
 * @since 2025/8/6
 */

public interface HealthColumnService {

    void batchSave(List<SavePatientHealthColumnReq> savePatientHealthColumnReqList);

    List<PatientHealthColumnVO> carouselList(Long ucUserId);
}
