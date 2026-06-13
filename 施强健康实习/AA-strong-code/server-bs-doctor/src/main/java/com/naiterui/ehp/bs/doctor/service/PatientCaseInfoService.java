package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.drstrong.health.common.response.doctor.PatientCaseInfoVO;
import com.naiterui.ehp.bs.doctor.domain.PatientCaseInfo;
import com.naiterui.ehp.bs.doctor.vo.DealShareCaseVo;

/**
 * @Author: zsy
 * @Date: 2025/5/19 10:53
 */
public interface PatientCaseInfoService extends IService<PatientCaseInfo> {

    void shareCase(PatientCaseInfoRequest request);

    PatientCaseInfoVO detailById(Long id);

    void updateReadStatus(Long id, Long reviewerUcUserId);

    void whetherShareCase(PatientCaseInfoRequest request);

    void updateGuidanceAdvice(PatientCaseInfoRequest request);

    void dealShareCase(DealShareCaseVo request);
}
