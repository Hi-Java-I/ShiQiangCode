package com.drstrong.health.assistant.job;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.drstrong.health.assistant.constants.RedisConstant;
import com.drstrong.health.assistant.enums.DoctorAssistantRestOperationTypeEnum;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DoctorAssistantRestMsg;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 医生助手自动休息任务
 *
 * @Author ：leonis wu
 * @Date ： Created in 16:00 2024/8/25
 * @Description： 医生助手自动休息任务 每天0点触发，设置医生自动休息时间，所以配置生效，隔天才执行
 * @Modified By：
 */
@Component
@Slf4j
public class DoctorAssistantAutoRestJob {

    @Resource
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource(name = "genericRedisTemplate")
    private RedisTemplate<String, String> redisTemplate;

    @Value("${doctor.assistant.auto.rest.startTime:0}")
    private Integer autoRestStartTime;

    @Value("${doctor.assistant.auto.rest.endTime:28800}")
    private Integer autoRestEndTime;

    @Value("${doctor.assistant.auto.rest.triggerTime:3600}")
    private Integer autoRestTriggerTime;

    @Value("${rocketmq.doctor.assistant.auto.rest.topic}")
    private String doctorAssistantAutoRestTopic;

    @Resource
    private MqMessageHandler mqMessageHandler;


    @XxlJob("doctorAssistantAutoRest")
    public void handleDoctorAssistantAutoRest() {
        log.info("doctorAssistantAutoRest start");
        Date now = new Date();
        Date restTime = DateUtil.offsetSecond(now, autoRestStartTime + autoRestTriggerTime).toJdkDate();
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectAllNotDel();
        if (!result.isSuccess()) {
            log.error("查询全部医助信息失败，message:{}", result.getMsg());
            return;
        }

        if (CollUtil.isNotEmpty(result.getData())) {
            log.info("查询全部医助信息成功，size:{}", result.getData().size());
            result.getData().forEach(da -> {
                try {
                    //发送延时任务，自动休息
                    DoctorAssistantRestMsg doctorAssistantRestMsg = new DoctorAssistantRestMsg();
                    doctorAssistantRestMsg.setUserId(da.getUcUserId());
                    doctorAssistantRestMsg.setType(DoctorAssistantRestOperationTypeEnum.REST.getType());
                    mqMessageHandler.sendSelfDefineDelayMsg(doctorAssistantAutoRestTopic, null, autoRestStartTime + autoRestTriggerTime, doctorAssistantRestMsg);
                    //发送延时任务，开启自动休息
                    doctorAssistantRestMsg.setType(DoctorAssistantRestOperationTypeEnum.REST_OPEN.getType());
                    mqMessageHandler.sendSelfDefineDelayMsg(doctorAssistantAutoRestTopic, null, autoRestStartTime, doctorAssistantRestMsg);
                    //发送延时任务，关闭自动休息
                    doctorAssistantRestMsg.setType(DoctorAssistantRestOperationTypeEnum.REST_CLOSE.getType());
                    mqMessageHandler.sendSelfDefineDelayMsg(doctorAssistantAutoRestTopic, null, autoRestEndTime, doctorAssistantRestMsg);
                    String daAutoRestTimeKey = RedisConstant.getDaAutoRestTimeKey(da.getUcUserId());
                    redisTemplate.opsForValue().set(daAutoRestTimeKey, restTime.toString(), autoRestEndTime, TimeUnit.SECONDS);
                }catch (Exception e) {
                    log.error("处理健管自动休息异常, doctor-assistant:{}", da);
                }

            });
        }

    }

}
