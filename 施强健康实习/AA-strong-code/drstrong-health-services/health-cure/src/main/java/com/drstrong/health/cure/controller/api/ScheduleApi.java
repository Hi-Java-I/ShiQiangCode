package com.drstrong.health.cure.controller.api;

import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.ServicePackMqMsg;
import com.drstrong.health.cure.entity.servicepack.CureService;
import com.drstrong.health.cure.entity.servicepack.CureServiceBought;
import com.drstrong.health.cure.mapper.CureConsultMapper;
import com.drstrong.health.cure.mapper.CureServicePackMapper;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 15:07 2021/9/14
 */
@RestController()
@RequestMapping("/cure/schedule-api")
@Api(tags = "调度任务")
public class ScheduleApi {
    @Autowired
    CureServicePackMapper cureServicePackMapper;
    @Autowired
    MqMessageHandler mqMessageHandler;
    @Value(value = "${health.cure.rocketmq.topic.service-pack-status-expired-delay-msg}")
    private String servicePackStatusExpired;

    /**
     * 定时任务每小时调用本接口：查询数据库中过期时间小于1小时的向rocketMq发送延时消息
     */
    @PostMapping(value = "/hour-schedule")
    public void hourSchedule() {
        List<CureServiceBought> expiresInOneHourService = cureServicePackMapper.getExpiresInOneHourService(new Date(System.currentTimeMillis() + 1000 * 60 * 60));
        for (CureServiceBought b:expiresInOneHourService){
            ServicePackMqMsg servicePackMqMsg = new ServicePackMqMsg();
            servicePackMqMsg.setPackId(b.getPackId());
            servicePackMqMsg.setUcPatientId(b.getUcPatientId());
            mqMessageHandler.sendDelayMsg(servicePackStatusExpired, null, MqDelayLevelEnum._1_HOUR.getDelayLevel(), servicePackMqMsg);
        }
    }

}
