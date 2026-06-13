package com.drstrong.health.user.service.survey;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.SurveyAnswerParam;
import com.drstrong.health.user.entity.SurveyEntity;
import com.drstrong.health.user.entity.SurveySendEntity;
import com.drstrong.health.user.vo.survery.SurveyDetailVO;

import java.util.List;


/**
 * <p>
 * 问卷基础数据 服务类
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
public interface ISurveyService extends IService<SurveyEntity> {


    /**
     * 获取随访问卷详情
     * @param surveyId
     * @return
     */
    Result<SurveyDetailVO> getDetail(Long surveyId, Long surveySendId);


    /**
     * 回答随访问卷
     * @param param
     * @return
     */
    Result answer(SurveyAnswerParam param);

    /**
     * 根据患者id和量表id查询患者已填写记录
     * @param patientId
     * @param userType
     * @param scaleId
     * @param beforeDay  X天前
     * @return
     */
    List<SurveySendEntity> querySurveyListByPatientIdAndScaleId(Long patientId, Integer userType, Long scaleId, Integer beforeDay, Integer status);

}
