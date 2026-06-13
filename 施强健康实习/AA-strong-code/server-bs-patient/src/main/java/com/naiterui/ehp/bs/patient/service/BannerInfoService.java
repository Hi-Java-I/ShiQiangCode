package com.naiterui.ehp.bs.patient.service;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.PatientBannerInfoReq;
import com.drstrong.health.common.request.SavePatientBannerInfoReq;
import com.drstrong.health.common.response.PatientBannerInfoVO;

import java.util.List;

/**
 * @author huangpeng
 * @description BannerInfoService
 * @since 2025/8/4
 */

public interface BannerInfoService {

    void saveOrUpdateBannerInfo(SavePatientBannerInfoReq savePatientBannerInfoReq);

    PatientBannerInfoVO detail(Long id);

    PageResult<PatientBannerInfoVO> pageQueryBannerInfo(PatientBannerInfoReq patientBannerInfoReq);

    List<PatientBannerInfoVO> carouselList();

}
