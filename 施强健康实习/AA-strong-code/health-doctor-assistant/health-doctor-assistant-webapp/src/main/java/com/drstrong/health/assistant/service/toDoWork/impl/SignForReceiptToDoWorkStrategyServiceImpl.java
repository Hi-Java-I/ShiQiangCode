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
import com.drstrong.health.common.mq.SignForFollowupCreateMqMsg;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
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
 * @author huangpeng
 * @description SignForReceiptToDoWorkStrategyServiceImpl 签收待办处理类
 * @since 2024/4/15
 */
@Slf4j
@Component
public class SignForReceiptToDoWorkStrategyServiceImpl implements ToDoWorkStrategyService, InitializingBean {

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
        ToDoWorkStrategyFactory.registService(WorkOrderBusinessType.SIGN_FOR, this);
    }

    /**
     * 创建待办
     *
     * @return
     */
    @Override
    public void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        RenewalApplicationCreateEventReq saleCreateEventReq = JSON.parseObject(jsonObject.toString(), RenewalApplicationCreateEventReq.class);
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(getBsUserInfoVO(request));
        taskCreateEventRequest.setTitle(saleCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setMsgText(saleCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.HEALTH_SIGN_FOR_RECEIPT.getValue());
        taskCreateEventRequest.setBizId(workOrderId);
        taskCreateEventRequest.setOperatorId(Optional.ofNullable(saleCreateEventReq.getExtraInfo().getUcPatientId()).orElse(0L));
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        Map<String, String> urlParams = Maps.newHashMap();
        urlParams.put("workOrderId", workOrderId);
        taskCreateEventRequest.setUrlParams(urlParams);
        letaoTaskRemotePlus.create(taskCreateEventRequest);
    }

    @Override
    public Long getBsUserInfoVO(WorkOrderEventRequest request) {
        SignForFollowupCreateMqMsg message = new ObjectMapper().convertValue(request.getRequest(), SignForFollowupCreateMqMsg.class);
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcId(message.getUcDoctorId());
        if (Objects.isNull(doctorVO)) {
            return null;
        }
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorId(doctorVO.getId());
        Ensure.that(bsUserInfoVO).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        return leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(bsUserInfoVO.getErpId());
    }

    @Override
    public void deal(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.deal(workOrderId);
        if (!invalid) {
            log.error("签收待办处理失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 签收待办完成
     *
     * @param workOrderId
     */
    @Override
    public void complete(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.complete(workOrderId);
        if (!invalid) {
            log.error("签收待办完成失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 签收待办失效
     *
     * @param workOrderId
     */
    @Override
    public void invalid(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.invalid(workOrderId);
        if (!invalid) {
            log.error("签收待办失效失败,workOrderId:{}", workOrderId);
        }
    }
}
