package com.drstrong.health.assistant.controller.toDoWork.factory.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.controller.toDoWork.factory.DoWorkFactory;
import com.drstrong.health.assistant.controller.toDoWork.factory.WorkOrderDataDealHandle;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName: DoctorRegisterFactoryImpl
 * @Description:
 * @Author: yaofeng
 * @create: 2024-08-12 20:16
 **/
@Component
@Slf4j
public class DoctorRegisterFactoryImpl implements WorkOrderDataDealHandle, InitializingBean {
    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    private TaskCreateEventRequest taskCreateEventRequest;


    @Override
    public void doWork(WorkOrderInfoResp workOrderResp, WorkOrderBusinessType workOrderBusinessType) {
        log.info("接收到中台创建bd代办工单返回体={}",JSON.toJSONString(workOrderResp));
        if (Objects.isNull(workOrderResp)) {
            log.error("未查询到工单");
            return;
        }
        if (StringUtils.isEmpty(workOrderResp.getExtraInfo())) {
            log.error("查询工单id={}结果健康扩展信息为空", workOrderResp.getId());
            return;
        }
        log.info("build param start");
        HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrderResp.getExtraInfo(), HealthExtraInfo.class);
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(workOrderResp.getBelongUserId());
        taskCreateEventRequest.setTitle(healthExtraInfo.getWorkOrderTask());
        taskCreateEventRequest.setMsgText(healthExtraInfo.getWorkOrderTask());
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.DOCTOR_REGISTER_REMINDER.getValue());
        taskCreateEventRequest.setBizId(workOrderResp.getId().toString());
        taskCreateEventRequest.setOperatorId(0L);
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        Map<String, String> urlParams = Maps.newHashMap();
        urlParams.put("workOrderId", workOrderResp.getId().toString());
        taskCreateEventRequest.setUrlParams(urlParams);
        log.info("换绑事件调用乐淘创建接口入参={}", JSON.toJSONString(taskCreateEventRequest));
        this.taskCreateEventRequest = taskCreateEventRequest;
        this.create();
    }

    @Override
    public void create() {
        if (Objects.isNull(taskCreateEventRequest)) {
            log.error("调用乐淘创建代办失败,请求参数为空");
            return;
        }
        letaoTaskRemotePlus.create(taskCreateEventRequest);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        DoWorkFactory.registService(WorkOrderBusinessType.DOCTOR_REGISTER, this);
    }
}
