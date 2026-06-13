package com.drstrong.health.assistant.service.toDoWork.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.create.PhoneConsultBdCreateEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.feign.pro.LeTaoOrgCenterFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.assistant.service.toDoWork.ToDoWorkStrategyService;
import com.drstrong.health.assistant.service.toDoWork.factory.ToDoWorkStrategyFactory;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.CureConsultTypeEnum;
import com.drstrong.health.common.mq.ToBeReceivedCreateEventMqMsg;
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
 * @author zhangzhenwu
 * @description PhoneConsultConfirmToDoWorkStrategyServiceImpl 电话咨询确认待办处理类
 * @since 2025/11/19
 */
@Slf4j
@Component
public class PhoneConsultConfirmToDoWorkStrategyServiceImpl implements ToDoWorkStrategyService, InitializingBean {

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
        ToDoWorkStrategyFactory.registService(WorkOrderBusinessType.PHONE_CONSULT, this);
    }

    /**
     * 创建待接诊待办
     *
     * @return
     */
    @Override
    public void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception {
        if (Objects.isNull(jsonObject) || StrUtil.equals(request.getEventName(), WorkOrderEventConstant.PHONE_CONSULT_CREATE_DA_EVENT)) {
            return;
        }
        PhoneConsultBdCreateEventReq toBeReceivedCreateEventReq = JSON.parseObject(jsonObject.toString(), PhoneConsultBdCreateEventReq.class);
        Integer consultType = toBeReceivedCreateEventReq.getExtraInfo().getConsultType();
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(getBsUserInfoVO(request));
        taskCreateEventRequest.setTitle(toBeReceivedCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setMsgText(toBeReceivedCreateEventReq.getExtraInfo().getWorkOrderTask());
        if (ObjectUtil.isNull(consultType) || ObjectUtil.equals(consultType, CureConsultTypeEnum.PHONE_CONSULTATION.getValue())) {
            taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.PHONE_CONSULT.getValue());
        } else if (ObjectUtil.equals(consultType, CureConsultTypeEnum.VIDEO_CONSULTATION.getValue())) {
            taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.VIDEO_CONSULT.getValue());
        }
        taskCreateEventRequest.setBizId(workOrderId);
        taskCreateEventRequest.setOperatorId(Optional.ofNullable(toBeReceivedCreateEventReq.getExtraInfo().getUcPatientId()).orElse(0L));
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        Map<String, String> urlParams = Maps.newHashMap();
        urlParams.put("workOrderId", workOrderId);
        taskCreateEventRequest.setUrlParams(urlParams);
        letaoTaskRemotePlus.create(taskCreateEventRequest);
    }

    @Override
    public Long getBsUserInfoVO(WorkOrderEventRequest request) {
        ToBeReceivedCreateEventMqMsg eventMqMsg = new ObjectMapper().convertValue(request.getRequest(), ToBeReceivedCreateEventMqMsg.class);
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByUcId(eventMqMsg.getUcDoctorId());
        Ensure.that(bsUserInfoVO).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        return leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(bsUserInfoVO.getErpId());
    }

    @Override
    public void deal(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.deal(workOrderId);
        if (!invalid) {
            log.error("电话咨询确认待办处理失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public void complete(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.complete(workOrderId);
        if (!invalid) {
            log.error("电话咨询确认待办完成失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 电话咨询确认待办失效
     *
     * @param workOrderId
     */
    @Override
    public void invalid(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.invalid(workOrderId);
        if (!invalid) {
            log.error("电话咨询确认待办失效失败,workOrderId:{}", workOrderId);
        }
    }
}

