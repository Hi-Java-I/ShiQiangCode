package com.drstrong.health.assistant.service.toDoWork.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.feign.pro.LeTaoOrgCenterFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.assistant.service.toDoWork.ToDoWorkStrategyService;
import com.drstrong.health.assistant.service.toDoWork.factory.ToDoWorkStrategyFactory;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.mq.RequireMedicationWorkOrderMsg;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zzw
 * @description PrescriptionRecomDeniedToDoWorkStrategyServiceImpl 处方审核未通过处理类
 * @since 2024/06/13
 */
@Slf4j
@Component
public class PrescriptionRecomDeniedToDoWorkStrategyServiceImpl implements ToDoWorkStrategyService, InitializingBean {

    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    /**
     * Bean初始化数据,注册待办类型到工厂
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        ToDoWorkStrategyFactory.registService(WorkOrderBusinessType.PRESCRIPTION_RECOM_DENIED, this);
    }

    /**
     * 创建处方审核未通过待办
     *
     * @throws Exception
     */
    @Override
    public void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        SaleCreateEventReq saleCreateEventReq = JSON.parseObject(jsonObject.toString(), SaleCreateEventReq.class);
        HealthExtraInfo extraInfo = saleCreateEventReq.getExtraInfo();
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(getBsUserInfoVO(request));
        taskCreateEventRequest.setTitle(DoctorAssistantConstant.RECOMMENDED_PRESCRIPTION_NOT_PASS_TASK_TITLE);
        taskCreateEventRequest.setMsgText(Optional.ofNullable(extraInfo).map(HealthExtraInfo::getWorkOrderTask).orElse(StrUtil.EMPTY));
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.RECOMMEND_PRESCRIPTION.getValue());
        taskCreateEventRequest.setBizId(workOrderId);
        taskCreateEventRequest.setOperatorId(0L);
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        Map<String, String> urlParams = Maps.newHashMap();
        urlParams.put("workOrderId", workOrderId);
        taskCreateEventRequest.setUrlParams(urlParams);
        letaoTaskRemotePlus.create(taskCreateEventRequest);
    }

    @Override
    public void deal(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.deal(workOrderId);
        if (!invalid) {
            log.error("处方审核未通过待办处理失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 处方审核未通过工单完成
     *
     * @param workOrderId
     */
    @Override
    public void complete(String workOrderId) {
        Boolean complete = letaoTaskRemotePlus.complete(workOrderId);
        if (!complete) {
            log.error("完成处方审核未通过工单失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public void invalid(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.invalid(workOrderId);
        if (!invalid) {
            log.error("处方审核未通过失效失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public Long getBsUserInfoVO(WorkOrderEventRequest request) {
        RequireMedicationWorkOrderMsg msg = new ObjectMapper().convertValue(request.getRequest(), RequireMedicationWorkOrderMsg.class);
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        Ensure.that(bsUserInfoVO).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        return leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(bsUserInfoVO.getErpId());
    }

}
