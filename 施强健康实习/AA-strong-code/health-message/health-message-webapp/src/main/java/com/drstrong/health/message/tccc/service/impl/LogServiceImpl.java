package com.drstrong.health.message.tccc.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.message.service.handle.MqMessageHandler;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.service.ILogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;


/**
 * @author zws
 * 日志
 */
@Service
@Slf4j
public class LogServiceImpl implements ILogService {

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @Override
    public void pushCallRecordLog(CallDetailRecord callDetailRecord) {
        log.info("通话日志参数:{}", callDetailRecord);

        //医助、患者操作健康信息日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(callDetailRecord.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.CALL_RECORD.getLogType())
                .operation(HealthArchivesActionTypeEnum.CONNECT.getDes())
                .operationType(HealthArchivesActionTypeEnum.CONNECT.getActionType())
                .snapshot(JSON.toJSONString(callDetailRecord)).build();
        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });

        //如果存在患者ucId，则取患者，没有取主叫方
        Long ucUserId = AccountTypeEnum.isPatient(callDetailRecord.getCalleeType()) ? callDetailRecord.getCalleeUcUserId() : callDetailRecord.getCallerUcUserId();

        //发送日志
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(callDetailRecord.getId().toString())
                .objectId(ucUserId.toString())
                .createdById(callDetailRecord.getCallerUcUserId().toString())
                .createdBy(callDetailRecord.getCallerName())
                .createdAt(new Date())
                .uploaderType(callDetailRecord.getCallerType())
                .contentMaps(parseObject).build();
        final BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(healthLog);
        log.info(String.format("通讯记录日志存储，发送mq内容:%s", msg));
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

}
