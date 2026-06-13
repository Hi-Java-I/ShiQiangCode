package com.naiterui.ehp.bs.cms.modules.survey.service;

import java.util.List;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.cms.modules.survey.entity.Survey;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySend;
import com.naiterui.ehp.bs.cms.modules.survey.vo.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * <pre>
 * 问卷相关业务逻辑
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:54
 * @since 1.0.0
 */
public interface ISurveyService {

    void saveOrUpdate(SurveyParamVO paramVO) throws BusinessException;

    PageVO<SurveyVO> pageList(PageParamsVO pageParamsVO, String name, Long id);

    /**
     * 获取随访量表详情
     *
     * @param surveyId 随访量表ID
     * @return
     */
    SurveyDetailVO getDetail(Long surveyId) throws BusinessException;

    /**
     * 获取顶级科室列表
     */
    List<DepartmentVO> getTopDepartmentList();

    /**
     * 设置随访量表关联的科室
     *
     * @param surveyId 随访量表ID
     * @param deptIds  科室ID列表
     */
    void updateDepartments(Long surveyId, List<Integer> deptIds);

    void removeSurvey(Long surveyId) throws BusinessException;

    /**
     * 随访量表实际推送分页数据
     *
     * @param pageParamsVO 分页参数
     */
    SurveySendPageVO getSendPage(PageParamsVO pageParamsVO, GaugaParamVO gaugaParamVO);

    PageVO<SendSurveyInfoVO> sendSurveyInfo(PageParamsVO pageParamsVO, Long patientId);

    List<SurveySendVO> getGaugeList(GaugaParamVO paramVO);

    List<SurveySend> getActivityGaugeList(List<Long> recomIds, Integer onLine);

    /**
     * 随访计划保存或更新图片量表
     */
    void saveOrUpdatePictureSurvey(PictureSurveySendDTO pictureSurveySendDto) throws BusinessException;

    /**
     * 修改临观量表
     * @param surveyParamVO
     * @throws BusinessException
     */
    void updateClincal(SurveyParamVO surveyParamVO) throws BusinessException;
}

