package com.drstrong.health.assistant.service.toDoWork.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.create.RenewalApplicationCreateEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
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

/**
 * @author huangpeng
 * @description ContinuedPrescriptionToDoWorkStrategyServiceImpl 续方待办处理类
 * @since 2024/4/15
 */
@Slf4j
@Component
public class ContinuedPrescriptionToDoWorkStrategyServiceImpl implements ToDoWorkStrategyService, InitializingBean {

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
        ToDoWorkStrategyFactory.registService(WorkOrderBusinessType.RENEWAL_APPLICATION, this);
    }

    /**
     * 创建续方待办
     *
     * @throws Exception
     */
    @Override
    public void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        RenewalApplicationCreateEventReq renewalApplicationCreateEventReq = JSON.parseObject(jsonObject.toString(), RenewalApplicationCreateEventReq.class);
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(getBsUserInfoVO(request));
        taskCreateEventRequest.setTitle(renewalApplicationCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setMsgText(renewalApplicationCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.HEALTH_CONTINUED_PRESCRIPTION.getValue());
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
            log.error("续方待办处理失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 续方工单完成
     *
     * @param workOrderId
     */
    @Override
    public void complete(String workOrderId) {
        Boolean complete = letaoTaskRemotePlus.complete(workOrderId);
        if (!complete) {
            log.error("完成续方工单失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public void invalid(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.invalid(workOrderId);
        if (!invalid) {
            log.error("续方工单失效失败,workOrderId:{}", workOrderId);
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
