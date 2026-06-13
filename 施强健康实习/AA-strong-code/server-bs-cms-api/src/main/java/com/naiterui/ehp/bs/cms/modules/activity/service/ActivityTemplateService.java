package com.naiterui.ehp.bs.cms.modules.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.*;
import com.naiterui.ehp.bs.cms.modules.activity.request.ActivityTemplateRequest;
import com.naiterui.ehp.bs.cms.modules.activity.vo.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ActivityTemplateService extends IService<ActivityTemplate> {

    /**
     * 活动名称有效性校验
     *
     * @param activityTemplateName
     * @return
     */
    boolean nameIfValid(String activityTemplateName, Integer activityType);

    /**
     * 活动详情
     *
     * @param id
     * @return
     */
    ActivityTemplateVO getActivityTemplateDetailById(Long id);

    /**
     * 当前是否存在有效活动
     *
     * @param activityType
     * @return
     */
    boolean getCurrentIfExistValidActivity(Integer activityType);

    /**
     * 有效活动列表
     *
     * @return
     */
    List<ActivityTemplateVO> getValidActivityList(Integer activityType);

    /**
     * 关联药品列表
     *
     * @param activityTemplateId
     * @return
     */
    List<ActivityReleationVO> activityMedicationList(Long activityTemplateId);

    PageVO<ActivityTemplateVO> queryActivityTemplatePage(ActivityTemplateRequest request);

    /**
     * 获取推荐方活动标签
     *
     * @param ids 推荐方id
     * @return
     */
    Map<Long, Integer> getActivityLabel(Set<Long> ids);

    /**
     * 根据
     *
     * @param activityTemplateId
     * @return
     */
    ActivityTemplateBO getActivityTemplateInfoById(Long activityTemplateId);

    /**
     * 获取推荐处方所在的活动模板的id
     *
     * @param prescriptionId
     * @return
     */
    Long getActivityTemplateId(Long prescriptionId);

    ActivityTemplate getActivityTemplateById(Long id);

    /**
     * 活动分页列表
     *
     * @param activityInfoDTO
     * @return
     */
    PageResult<ActivityInfoVO> getActivityInfoPage(ActivityInfoDTO activityInfoDTO);

    /**
     * 导活动数据
     * @param request
     * @param response
     * @throws BusinessException
     * @throws IOException
     */
    void exportActivityData(HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;


    /**
     * 临观报表详情
     * @param activityDataDTO
     */
    Page<ActivityDataVO> activityData(ActivityDataDTO activityDataDTO);

    void exportPrescriptViewData(ActivityInfoDTO activityDataDTO,PageParamsVO pageParamsVO, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;

    ActivityRelationMsgVO addOrUpdateNew(ActivityTemplateNewDTO activityTemplateNewDTO) throws BusinessException;


    void activityTemplateOff(ActivityTemplateOffDTO activityTemplateOffDTO);

    ActivityTemplateNewVO getActivityTemplateDetailNew(Long activityTemplateId);

    boolean expiredExitGroupCheck(Long activityTemplateId);
}