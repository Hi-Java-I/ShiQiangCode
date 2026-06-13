package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import com.drstrong.health.common.vo.scale.SurveySendParamVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.doctor.dto.SurveyAdminSendDTO;
import com.naiterui.ehp.bs.doctor.dto.SurveyListDTO;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * v2.18版本im改造接口
 */
public interface INewImService {

    /**
     * <pre>
     * 删除医患关系
     * </pre>
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     */
    CommonResponse<String> deletePatientRelation(Long doctorId, Long patientId) throws BusinessException;

    /**&
     * 批量恢复患者
     * @param doctorId
     * @param convertLongStr2List
     */
    void updatePatientRecover(Long doctorId, List<Long> convertLongStr2List) throws BusinessException;


    /**
     * 随访计划
     * @param param
     */
    void saveUsePlan(UsePlanParamVO param) throws BusinessException;


    /**
     * 随访问卷
     * @param param
     */
    void saveUseSurvey(UseSurveyParamVO param) throws BusinessException;

    /**
     * 指导意见
     * @param surveySendId
     * @param paramGuidance
     * @param groupId
     */
    void guide(Long surveySendId, String paramGuidance, Long groupId) throws BusinessException;

    /**
     * 问卷推送回调接口
     * @param sendId
     * @param surveySendId
     */
    void send(Long sendId, Integer surveyType, Integer sendPersonType, Long surveySendId, Long assistant, Long doctorId, Integer followUpSurvey, Boolean ifNoDisturb);

    void send(Long surveySendId, Integer surveyType, Integer sendPersonType, Long businessId, Long assistantId, String groupId, Long doctorId, Integer followUpSurvey, Boolean ifNoDisturb);

    /**
     * 新医生授权或者取消授权医助
     * @param doctorId
     * @param isAuthorize
     */
    void newDoctorAuthorizeAssistent(Long doctorId, Boolean isAuthorize) throws BusinessException;


    Long saveUseSurveyByUserCenter(UseSurveyParamVO param, MedicationRecomBO recomId) throws BusinessException;

    void saveUseSurveyByUserCenterV2(SurveySendParamVO param) throws BusinessException;

    /**
     * 批量发送随访量表
     * @param param
     * @param recomId
     * @throws BusinessException
     */
    void batchSaveUseSurveyByUserCenter(UseSurveyParamVO param, MedicationRecomBO recomId) throws BusinessException;

    /**
     * 批量发送随访量表V2
     */
    void batchSaveUseSurveyByUserCenterV2(SurveySendParamVO param);

    /**
     * 系统批量发送量表
     */
    void batchSaveUseSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO);

    /**
     * 系统发送量表
     */
    Long saveUseSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO);

    /**
     * 会话结束处理随访计划
     * @param sessionId
     * @throws BusinessException
     */
    void saveCloseSessionSurveySend(Long sessionId) throws BusinessException;

    /**
     * 医患随访量表列表
     * @param surveyListDTO
     * @return
     */
    IPage<SurveyListVO> personalList(SurveyListDTO surveyListDTO) throws BusinessException;

    PageResult<SurveyCommonVO> surveyList(SurveyListDTO surveyListDTO);

    SurveyCommonVO surveyList(Long id);

    PictureSurveySendDTO saveOrUpdatePictureSurvey(PictureSurveySendDTO pictureSurveySendDto);

    /**
     * 删除图片量表
     */
    void deletePictureSurvey(Long surveySendId);

    BatchSurveySendDTO batchSurveySendDTO(BatchSurveySendDTO batchSurveySendDTO);

    BatchSurveySendDTO batchSurveySendDTOV2(BatchSurveySendDTO batchSurveySendDTO);

    void openAllDoctorAuthorizeAssistant(List<Long> doctorIds);

    /**
     * 三方发送量表
     */
    CustomFormFillThirdPartyResponse saveForThirdParty(CustomFormFillThirdPartyRequest request);

    QuestionnaireResultVO getQuestionnaireResults(String businessId, Integer subBusinessType);
}
