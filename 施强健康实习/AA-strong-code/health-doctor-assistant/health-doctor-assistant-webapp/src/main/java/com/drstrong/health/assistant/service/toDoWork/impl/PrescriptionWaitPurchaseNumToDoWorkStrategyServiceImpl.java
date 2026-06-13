package com.drstrong.health.assistant.service.toDoWork.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.create.PrescriptionWaitPurchaseNumCreateEventReq;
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
import com.drstrong.health.common.mq.PrescriptionPurchaseNumReminderMqMsg;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * 处方待购数待办处理类
 */
@Slf4j
@Component
public class PrescriptionWaitPurchaseNumToDoWorkStrategyServiceImpl implements ToDoWorkStrategyService, InitializingBean {


    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Value("${prescription.wait.purchase.url:https://infratest4.drstrong.cn/bd-work-bench/#/pending-buss?workOrderId=%s&isCross=true}")
    private String prescriptionWaitPurchaseUrl;

    @Override
    public void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        PrescriptionWaitPurchaseNumCreateEventReq purchaseNumCreateEventReq = JSON.parseObject(jsonObject.toString(), PrescriptionWaitPurchaseNumCreateEventReq.class);
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(getBsUserInfoVO(request));
        taskCreateEventRequest.setTitle(purchaseNumCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setMsgText(purchaseNumCreateEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.PRESCRIPTION_WAIT_PURCHASE_NUM.getValue());
        taskCreateEventRequest.setBizId(workOrderId);
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        Map<String, String> urlParams = Maps.newHashMap();
        urlParams.put("workOrderId", workOrderId);
        taskCreateEventRequest.setUrlParams(urlParams);
        TaskCreateEventRequest.UrlDTO urlDTO = new TaskCreateEventRequest.UrlDTO();
        urlDTO.setType(2);
        urlDTO.setUrl(String.format(prescriptionWaitPurchaseUrl, workOrderId));
        urlDTO.setMsg(null);
        taskCreateEventRequest.setTargetUrls(Collections.singletonList(urlDTO));
        letaoTaskRemotePlus.create(taskCreateEventRequest);
    }

    @Override
    public Long getBsUserInfoVO(WorkOrderEventRequest request) {
        PrescriptionPurchaseNumReminderMqMsg message = new ObjectMapper().convertValue(request.getRequest(), PrescriptionPurchaseNumReminderMqMsg.class);
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdInfoByUcUserId(message.getBdUcId());
        Ensure.that(bsUserInfoVO).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        return leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(bsUserInfoVO.getErpId());
    }

    @Override
    public void deal(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.deal(workOrderId);
        if (!invalid) {
            log.error("处方待购数待办处理失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 协定方待审核待办完成
     *
     * @param workOrderId
     */
    @Override
    public void complete(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.complete(workOrderId);
        if (!invalid) {
            log.error("处方待购数待办完成失败,workOrderId:{}", workOrderId);
        }
    }

    /**
     * 协定方待审核待办失效
     *
     * @param workOrderId
     */
    @Override
    public void invalid(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.invalid(workOrderId);
        if (!invalid) {
            log.error("处方待购数待办失效失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        ToDoWorkStrategyFactory.registService(WorkOrderBusinessType.PRESCRIPTION_WAIT_PURCHASE_NUM, this);
    }
}
