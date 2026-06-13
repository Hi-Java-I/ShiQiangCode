package com.drstrong.health.assistant.performance.role.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.enums.CdrEndStatusEnum;
import com.drstrong.health.message.tccc.response.CdrVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 虚拟电话
 */
@Component
@Slf4j
public class TcccRecordPerformanceRole extends BasePerformanceRole {

    @Resource
    private TcccRecordApi tcccRecordApi;

    @Value("${performanceRole.chatTime:0}")
    private Long chatTime;

    @Value("${performanceRole.goal.tccc.end.status:ok}")
    private List<String> goalTcccEndStatus;

    @Value("${performanceRole.goal.tccc.end.status.must.patient.end:outOfCredit,busy,numberNotExist,powerOff,userReject,notAnswer}")
    private List<String> goalTcccEndStatusMustPatientEnd;


    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return this.reachGoalWithChatTime(workCompleteMsg,info,chatTime) ;
    }

    public boolean reachGoalWithChatTime(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Long chatTime) {
        boolean flag;
        List<CdrVO> cdrVOList = getTcccWorkOrderOneWayBetween(workCompleteMsg,info,chatTime);
        super.saveLog(workCompleteMsg,info,cdrVOList);
        List<CdrVO> successList = new ArrayList<>();
        successList.addAll(
                cdrVOList.stream()
                        .filter(i-> goalTcccEndStatusMustPatientEnd.contains(i.getEndStatus()))
                        .filter(i-> !Objects.equals(i.getTcccHungUpside(),CdrVO.TCCC_HUNG_UPSIDE_SEAT))
                        .collect(Collectors.toList())
        );
        successList.addAll(
                cdrVOList.stream()
                        .filter(i->goalTcccEndStatus.contains(i.getEndStatus()))
                        .collect(Collectors.toList())
        );
        flag = CollectionUtil.isNotEmpty(successList);
        return flag;
    }

    public List<CdrVO> getTcccWorkOrderOneWayBetween(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info,Long time) {
        TcccTimeRequest request = TcccTimeRequest.builder()
                .ucUserSecond(info.getUcPatientId())
                .timeFrom(LocalDateTimeUtil.of(workCompleteMsg.getDealTime()))
                .timeTo(LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()))
                .callerType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                .chatTime(time)
                .build();
        log.info("获取工单处理期间医生助手虚拟电话 :{}", JSONObject.toJSONString(request));
        List<CdrVO> cdrVOList = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(request);
        log.info("获取工单处理期间医生助手虚拟电话 resp:{}", cdrVOList);
        return cdrVOList;
    }

}
