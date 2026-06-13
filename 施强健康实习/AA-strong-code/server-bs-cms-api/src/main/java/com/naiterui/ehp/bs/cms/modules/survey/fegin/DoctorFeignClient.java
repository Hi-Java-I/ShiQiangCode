package com.naiterui.ehp.bs.cms.modules.survey.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.bo.survey.SurveyBO;
import com.naiterui.ehp.bp.bo.survey.SurveyDepartmentListBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureSurveySendNewDTO;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveyResultVO;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveySendDetailVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("inner")
//@FeignClient(name = "surveyAd", url = "${ehp.domain.ad}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = BusinessFeignClientsConfiguration.class)
public interface DoctorFeignClient {

    @PostMapping("survey/saveOrUpdate")
    Long saveOrUpdate(@RequestBody SurveyBO param) throws BusinessException;

    @PostMapping("survey/saveDepartments")
    void saveDepartments(@RequestBody SurveyDepartmentListBO param) throws BusinessException;

    @PostMapping("survey/result")
    SurveyResultVO surveyResult(@RequestParam(name = "recordId") Long recordId);

    @PostMapping("survey/sendDetail")
    SurveySendDetailVO surveySendDetail(@RequestParam("surveySendId") Long surveySendId);


    /**
     * 新增随访图片量表，图片量表目前没有im，直接增加记录
     */
    @PostMapping("survey/saveOrUpdate/picture/survey")
    PictureSurveySendNewDTO saveOrUpdatePictureSurvey(@RequestBody PictureSurveySendDTO pictureSurveySendDto);
}
