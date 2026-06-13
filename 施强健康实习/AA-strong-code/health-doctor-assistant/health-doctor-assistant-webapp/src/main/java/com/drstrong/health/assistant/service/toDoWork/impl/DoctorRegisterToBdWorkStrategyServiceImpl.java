package com.drstrong.health.assistant.service.toDoWork.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.create.DoctorRegisterEventReq;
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
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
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
 * @ClassName: DoctorRegisterToBdWorkStategyServiceImpl
 * @Description: 健管生成bd工单的同时需要生成bd代办
 * @Author: yaofeng
 * @create: 2024-08-11 10:30
 **/
@Slf4j
@Component
public class DoctorRegisterToBdWorkStrategyServiceImpl implements ToDoWorkStrategyService, InitializingBean {
    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;
    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;


    @Override
    public void create(WorkOrderEventRequest request, JSONObject jsonObject, String workOrderId) throws Exception {
        log.info("开始创建医生注册工单BD代办");
        if (Objects.isNull(jsonObject)) {
            log.info("接收到创建医生注册bd代办jsonObject=null");
            return;
        }
        DoctorRegisterEventReq doctorRegisterEventReq = JSON.parseObject(jsonObject.toString(), DoctorRegisterEventReq.class);
        TaskCreateEventRequest taskCreateEventRequest = new TaskCreateEventRequest();
        taskCreateEventRequest.setType(1);
        taskCreateEventRequest.setBelongUserId(getBsUserInfoVO(request));
        taskCreateEventRequest.setTitle(doctorRegisterEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setMsgText(doctorRegisterEventReq.getExtraInfo().getWorkOrderTask());
        taskCreateEventRequest.setTaskTypeCode(LetaoBusinessCodeEnum.DOCTOR_REGISTER_REMINDER.getValue());
        taskCreateEventRequest.setBizId(workOrderId);
        taskCreateEventRequest.setOperatorId(0L);
        taskCreateEventRequest.setRemark(CharSequenceUtil.EMPTY);
        Map<String, String> urlParams = Maps.newHashMap();
        urlParams.put("workOrderId", workOrderId);
        taskCreateEventRequest.setUrlParams(urlParams);
        log.info("调用乐淘创建接口入参={}",JSON.toJSONString(taskCreateEventRequest));
        Long aLong = letaoTaskRemotePlus.create(taskCreateEventRequest);
        log.info("接收到乐淘返回值={}",aLong);
    }

    @Override
    public Long getBsUserInfoVO(WorkOrderEventRequest request) {
        CreateDoctorRegisterOrderRequest msg = new ObjectMapper().convertValue(request.getRequest(), CreateDoctorRegisterOrderRequest.class);
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        Ensure.that(bsUserInfoVO).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        return leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(bsUserInfoVO.getErpId());
    }

    @Override
    public void deal(String workOrderId) {
        Boolean invalid = letaoTaskRemotePlus.deal(workOrderId);
        if (!invalid) {
            log.error("医生注册工单处理失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public void complete(String workOrderId) {
        Boolean complete = letaoTaskRemotePlus.complete(workOrderId);
        if (!complete) {
            log.error("完成医生注册工单失败,workOrderId:{}", workOrderId);
        }
    }

    @Override
    public void invalid(String workOrderId) {

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        ToDoWorkStrategyFactory.registService(WorkOrderBusinessType.DOCTOR_REGISTER, this);
    }
}
