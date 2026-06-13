package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.ICureConsultTaskService;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CureConsultTaskServiceImpl implements ICureConsultTaskService {

    @Autowired
    ICureConsultService iCureConsultService;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value(value = "${health.cure.rocketmq.topic.consult-24h-auto-close-delay-msg}")
    private String _24hAutoCloseConsultTopic;

    @Value(value = "${health.cure.consult.closeConsulDoing.delayHours:24}")
    private Integer doingStatusDelayHours;

    @Value("${health.cure.rocketmq.topic.doctor-accept-timeout-new}")
    private String _48hDoctorAcceptTimeOutTopicNew;

    @Value(value = "${health.cure.consult.closeConsulToAccept.delayHours:48}")
    private Integer toAcceptStatusDelayHours;

    public String repairUnClose(String consultIds, Integer beforeDays) {

        log.info("【{}】---【定时任务】---【关闭未正常关闭的问诊】---", "cureConsultTaskController.repairUnClose");

        // consultIds 是逗号分割的字符串，转为List
        List<Long> consultIdList = convertToIdList(consultIds);
        Date beforeDate = getDaysBefore(beforeDays);

        // 处理进行中的问诊关闭
        Integer doingNum = handleCureConsultStatusDoing(consultIdList, beforeDate);

        // 处理待接诊的问诊关闭
        Integer toAcceptNumber = handleCureConsultStatusToAccept(consultIdList, beforeDate);
        String msg = "repairUnClose 处理完成，进行中问诊关闭：" + doingNum + "，待接诊问诊关闭：" + toAcceptNumber;
        return msg;
    }

    private Integer handleCureConsultStatusToAccept(List<Long> consultIdList, Date beforeDate) {
        // 查询出超时未正常关闭的问诊
        // 获取 当前时间 - 48小时 10分钟
        Date startTime = new Date(System.currentTimeMillis() - toAcceptStatusDelayHours * 60 * 60 * 1000L - 10 * 60 * 1000L);
        List<CureConsult> list = iCureConsultService.list(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getConsultStatus, 5)
                .le(CureConsult::getStartTime, startTime)
                .ge(beforeDate != null, CureConsult::getCreatedAt, beforeDate)
                .in(CollectionUtil.isNotEmpty(consultIdList), CureConsult::getId, consultIdList));

        if (CollectionUtil.isEmpty(list)) {
            log.info("repairUnClose 未查询出异常待接诊数据");
            return 0;
        }

        // 重发mq处理
        for (CureConsult cureConsult : list) {
            // 发送未接诊自动关闭mq 48小时自动结束
            ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
            consultCureMqMsg.setConsultId(cureConsult.getId());
            mqMessageHandler.sendMsg(_48hDoctorAcceptTimeOutTopicNew, null, consultCureMqMsg);
        }
        log.info("repairUnClose 查询出异常待接诊问诊待处理的数据  总数量：{}， 循环发送mq处理, cureConsultIds={}", list.size(), list.stream().map(CureConsult::getId).collect(Collectors.toList()));

        return list.size();
    }

    private Integer handleCureConsultStatusDoing(List<Long> consultIdList, Date beforeDate) {
        // 查询出超时未正常关闭的问诊
        // 获取 当前时间 - 24小时 10分钟
        Date startTime = new Date(System.currentTimeMillis() - doingStatusDelayHours * 60 * 60 * 1000L - 10 * 60 * 1000L);
        List<CureConsult> list = iCureConsultService.list(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getConsultStatus, 1)
                .le(CureConsult::getStartTime, startTime)
                .ge(beforeDate != null, CureConsult::getCreatedAt, beforeDate)
                .in(CollectionUtil.isNotEmpty(consultIdList), CureConsult::getId, consultIdList));

        if (CollectionUtil.isEmpty(list)) {
            log.info("repairUnClose 未查询出异常进行中问诊数据");
            return 0;
        }

        // 重发mq处理
        for (CureConsult cureConsult : list) {
            ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
            consultCureMqMsg.setConsultId(cureConsult.getId());
            mqMessageHandler.sendMsg(_24hAutoCloseConsultTopic, null, consultCureMqMsg);
        }
        log.info("repairUnClose 查询出异常进行中问诊待处理的数据  总数量：{}， 循环发送mq处理, cureConsultIds={}", list.size(), list.stream().map(CureConsult::getId));
        return list.size();
    }

    public List<Long> convertToIdList(String consultIds) {
        if (StrUtil.isEmpty(consultIds)) {
            return Lists.newArrayList();
        }
        return Arrays.stream(consultIds.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    public Date getDaysBefore(Integer daysBefore) {
        if (daysBefore == null) {
            return null;
        }
        return DateUtil.offsetDay(DateUtil.date(), -daysBefore);
    }

}
