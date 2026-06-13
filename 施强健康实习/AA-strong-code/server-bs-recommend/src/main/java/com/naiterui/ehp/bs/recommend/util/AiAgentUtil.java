package com.naiterui.ehp.bs.recommend.util;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.BooleanUtil;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.AiSaveAgentServiceMqMsg;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.request.ai.SceneInfoRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.enums.ScaleCategoryCodeEnum;
import com.naiterui.ehp.bs.recommend.constant.AiSceneConstant;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.remote.plus.AIAssistantFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ImRemotePlus;
import com.naiterui.ehp.bs.recommend.service.ai.AIAgentService;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionWaitBuyAiAgentProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.*;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class AiAgentUtil {

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private PrescriptionWaitBuyAiAgentProperties waitBuyAiAgentProperties;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private AIAgentService aiAgentService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private PrescriptionWaitBuyAiAgentProperties aiAgentProperties;

    public void savePreWaitBuyAiScene(Long ucPatientId, Long ucDoctorId, String parentSn) {
        log.info("注册开方AI场景 ucPatientId={} ucDoctorId={} parentSn={}", ucPatientId, ucDoctorId, parentSn);
        if (StrUtil.isEmpty(parentSn)) {
            log.error("处方方编号不能为空");
            return;
        }
        if (!BooleanUtil.isTrue(waitBuyAiAgentProperties.getAiAgentGlobalSwitch())) {
            log.info("当前全局开关未开启,不注册智能体场景");
            return;
        }
        String lockKey = String.format(AiSceneConstant.SAVE_PRE_WAIT_BUY_AI_SCENE_KEY, parentSn);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, parentSn);
        if (absent == null || !absent) {
            return;
        }
        try {
            if (!PatientUtils.checkPatientIdExist(ucPatientId)) {
                return;
            }
            redisTemplate.expire(lockKey, 60, TimeUnit.SECONDS);
            AiSceneRequest request = new AiSceneRequest();
            request.setSceneCode(AiSceneConstant.PRESCRIPTION_ISSUANCE);
            request.setPatientUserId(ucPatientId);
            request.setDoctorUserId(ucDoctorId);
            request.setOpenState(1);
            List<AiSceneResponse> aiSceneList = aiAssistantFeignPlus.aiSceneList(request);
            log.info("注册智能体查询是否存在进行中的ai场景,aiSceneList:{}", JSONUtil.toJsonStr(aiSceneList));
            if (CollUtil.isEmpty(aiSceneList)) {
                //推送5min延时mq
                PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg = PreWaitBuyAiAgentServiceMqMsg.builder()
                        .parentSn(parentSn).prePushTime(DateUtil.getCurrentDate()).ucDoctorId(ucDoctorId).ucPatientId(ucPatientId).build();
                //计算延迟秒数，跨越免打扰
                long delaySeconds = calculateDelaySeconds(DateUtil.getCurrentDate(), waitBuyAiAgentProperties.getAiAgentServiceFirstDelaySeconds());
                log.info("开方注册AI场景延迟秒数:{}, parentSn:{}, param:{}", delaySeconds, parentSn, JSONUtil.toJsonStr(aiAgentServiceMqMsg));
                mqMessageHandler.sendSelfDefineDelayMsg(waitBuyAiAgentProperties.getPreWaitBuyAiAgentServiceTopic(), null, delaySeconds, aiAgentServiceMqMsg);

                //注册保存ai处方待购场景
                SceneInfoRequest sceneInfoRequest = SceneInfoRequest.builder()
                        .businessType(AiSceneBusinessTypeEnum.PRESCRIPTION.getCode()).businessId(parentSn)
                        .groupId(Optional.ofNullable(imRemotePlus.getGroupBaseInfoByBusinessInfo(ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())).map(GroupBaseInfoVO::getGroupId).orElse(null)).build();
                request.setSceneInfo(JSONUtil.toJsonStr(sceneInfoRequest));
                request.setOpenState(null);
                request.setBusinessId(parentSn);
                aiAssistantFeignPlus.aiSceneSave(request);

                //注册未确认场景
                buildUnConfirmDateScene(ucPatientId, ucDoctorId, delaySeconds);
            }
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    private void buildUnConfirmDateScene(Long ucPatientId, Long ucDoctorId, Long delaySeconds) {
        try {
            CureReserveInfoResponse cureRecently = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
            if (Objects.isNull(cureRecently)) {
                log.info("不存在预约单ucPatientId：{} ucDoctorId:{}", ucPatientId, ucDoctorId);
                return;
            }
            if (!Objects.equals(cureRecently.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)) {
                log.info("不存在未确认预约单ucPatientId：{} ucDoctorId:{}", ucPatientId, ucDoctorId);
                return;
            }
            PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
            preWaitBuyAiAgentServiceMqMsg.setUcPatientId(ucPatientId);
            preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(ucDoctorId);
            preWaitBuyAiAgentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName());
            preWaitBuyAiAgentServiceMqMsg.setCureReserveId(cureRecently.getReserveId());
            preWaitBuyAiAgentServiceMqMsg.setUnConfirmDateBuy(Boolean.TRUE);
            preWaitBuyAiAgentServiceMqMsg.setUnConfirmDateDelaySeconds(delaySeconds);
            aiAgentService.saveAiAgentAndMsgSendCommonService(preWaitBuyAiAgentServiceMqMsg);
        } catch (Exception e) {
            log.error("代购场景，注册未确认智能体失败,ucPatientId:{},ucDoctorId:{}, error:{}", ucPatientId, ucDoctorId, e);
        }
    }


    public void aiPreWaitBuySceneClose(Long ucPatientId, Long ucDoctorId, String businessId) {
        log.info("处方购买关闭智能体服务场景,ucPatientId:{},ucDoctorId:{},businessId:{}", ucPatientId, ucDoctorId, businessId);
        //延迟5min终止
        PreWaitBuyAiAgentServiceMqMsg mqMsg = PreWaitBuyAiAgentServiceMqMsg.builder().ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId).parentSn(businessId).terminatesAiAgent(Boolean.TRUE).build();
        mqMessageHandler.sendSelfDefineDelayMsg(aiAgentProperties.getPreWaitBuyAiAgentServiceTopic(), null, aiAgentProperties.getPrescriptionBuyTerminateAgentDelaySeconds(), mqMsg);
    }

    public Boolean checkAssistantPreWaitBuySceneWhetherChat(List<String> groupIds, Long startTime, Long endTime) {
        Boolean bdChat = imRemotePlus.whetherUsersChatInGroups(groupIds, null, AccountTypeEnum.ASSISTANT.getValue(), startTime, endTime, null);
        if (BooleanUtil.isTrue(bdChat)) {
            log.info("处方待购场景BD存在im聊天,groupIds:{}, startTime:{}, endTime:{}", groupIds, startTime, endTime);
            return Boolean.TRUE;
        }
        Boolean result = imRemotePlus.whetherUsersChatInGroups(groupIds, null, AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), startTime, endTime, null);
        if (BooleanUtil.isTrue(result)) {
            log.info("处方待购场景健管存在im聊天,groupIds:{}, startTime:{}, endTime:{}", groupIds, startTime, endTime);
        }
        return result;
    }


    /**
     * 计算实际需要延迟的秒数，考虑免打扰时间（now 为 java.util.Date 类型）
     *
     * @param now          当前时间（Date 类型）
     * @param delaySeconds 原始延迟秒数
     * @return 实际应该延迟的秒数
     */

    public long calculateDelaySeconds(Date now, long delaySeconds) {
        LocalDateTime nowLocal = LocalDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault());
        LocalDateTime expectedSendTime = nowLocal.plusSeconds(delaySeconds);
        LocalTime sendTimeOfDay = expectedSendTime.toLocalTime();
        LocalTime disturbStart = waitBuyAiAgentProperties.getDisturbStartTime();
        LocalTime disturbEnd = waitBuyAiAgentProperties.getDisturbEndTime();
        if (!isInDisturbPeriod(sendTimeOfDay, disturbStart, disturbEnd)) {
            return delaySeconds;
        }
        LocalDateTime nextDisturbEnd = getNextDisturbEndTime(expectedSendTime, disturbEnd, disturbStart);
        long seconds = Duration.between(nowLocal, nextDisturbEnd).getSeconds();
        if (seconds > 300) {
            //加上3分钟随机秒数，防止早上8点并发推送
            seconds += ThreadLocalRandom.current().nextLong(181);
        }
        return seconds;
    }

    /**
     * 计算实际需要延迟的秒数，考虑免打扰时间（now 为 java.util.Date 类型）
     *
     * @param now          当前时间（Date 类型）
     * @param delaySeconds 原始延迟秒数
     * @return 实际应该延迟的秒数
     */

    public long calculateDelaySecondsForCommon(Date now, long delaySeconds) {
        LocalDateTime nowLocal = LocalDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault());
        LocalDateTime expectedSendTime = nowLocal.plusSeconds(delaySeconds);
        LocalTime sendTimeOfDay = expectedSendTime.toLocalTime();
        LocalTime disturbStart = waitBuyAiAgentProperties.getDisturbStartTime();
        LocalTime disturbEnd = waitBuyAiAgentProperties.getDisturbEndTime();
        if (!isInDisturbPeriod(sendTimeOfDay, disturbStart, disturbEnd)) {
            return delaySeconds;
        }
        LocalDateTime nextDisturbEnd = getNextDisturbEndTime(expectedSendTime, disturbEnd, disturbStart);
        return Duration.between(nowLocal, nextDisturbEnd).getSeconds();
    }

    public void sendAiAgentCommonService(PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg, AiSceneRequest request) {
        String key = RedisKeyGenerator.genAiAgentCommonCreateKey(aiAgentServiceMqMsg.getUcPatientId(), aiAgentServiceMqMsg.getUcDoctorId(), aiAgentServiceMqMsg.getSceneCode());
        if (Objects.equals(Boolean.TRUE, redisTemplate.hasKey(key))) {
            log.info("存在创建场景缓存，幂等校验不通过：{}", key);
            return;
        }

        //场景校验，智能体开关
        if (CollectionUtils.isNotEmpty(aiAgentProperties.getAiAgentScentNotCreateList()) && aiAgentProperties.getAiAgentScentNotCreateList().contains(aiAgentServiceMqMsg.getSceneCode())) {
            log.info("场景开关关闭，该类型不服务：{}", aiAgentProperties.getAiAgentScentNotCreateList());
            return;
        }

        //计算延迟秒数，跨越免打扰
        Long delayTimes = waitBuyAiAgentProperties.getDelayAiChatSeconds().get(aiAgentServiceMqMsg.getSceneCode());
        //未确认需要区分是否购买处方场景
        Boolean buyUnConfirmBoolean = Objects.equals(aiAgentServiceMqMsg.getSceneCode(), AiSceneActiveTriggerTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getCode())
                && Objects.nonNull(aiAgentServiceMqMsg.getUnConfirmDateBuy())
                && Objects.equals(aiAgentServiceMqMsg.getUnConfirmDateBuy(), Boolean.TRUE);
        if (buyUnConfirmBoolean) {
            Long unConfirmTimes = aiAgentServiceMqMsg.getUnConfirmDateDelaySeconds();
            if (Objects.nonNull(unConfirmTimes)){
                log.info("代购场景，未确认智能体注册时间:{}",unConfirmTimes);
                delayTimes = unConfirmTimes;
            }else {
                String sceneCode = aiAgentServiceMqMsg.getSceneCode() + "_buy";
                delayTimes = waitBuyAiAgentProperties.getDelayAiChatSeconds().get(sceneCode);
            }
        }
        // 时间兜底
        if (Objects.isNull(delayTimes)) {
            delayTimes = 0L;
        }

        long delaySeconds = calculateDelaySecondsForCommon(DateUtil.getCurrentDate(), delayTimes);
        AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg = BeanUtil.copyProperties(request, AiSaveAgentServiceMqMsg.class);
        //场景注册mq
        mqMessageHandler.sendSelfDefineDelayMsg(waitBuyAiAgentProperties.getAiAgentSaveServiceTopic(), null, delaySeconds, aiSaveAgentServiceMqMsg);

        //生成 [0, 180] 的随机秒数
        long randomSeconds = ThreadLocalRandom.current().nextLong(181);
        //加上随机秒数，防止早上并发推送
        if (buyUnConfirmBoolean){
            randomSeconds = waitBuyAiAgentProperties.getAiAgentCommonBuyUnConfirmDelaySeconds();
        }
        delaySeconds += randomSeconds;
        //ai主动服务mq
        log.info("注册AI场景延迟秒数:{}, param:{}", delaySeconds, JSONUtil.toJsonStr(aiAgentServiceMqMsg));
        mqMessageHandler.sendSelfDefineDelayMsg(waitBuyAiAgentProperties.getPreWaitBuyAiAgentServiceTopic(), null, delaySeconds, aiAgentServiceMqMsg);

        //新增缓存避免重复发放
        if (!Objects.equals(delaySeconds,0L)){
            redisTemplate.opsForValue().set(key, key, delaySeconds, TimeUnit.SECONDS);
        }
    }

    private boolean isInDisturbPeriod(LocalTime time, LocalTime start, LocalTime end) {
        if (start.equals(end)) {
            return true; // 全天免打扰
        } else if (start.isBefore(end)) {
            return !time.isBefore(start) && time.isBefore(end);
        } else {
            return !time.isBefore(start) || time.isBefore(end);
        }
    }

    private LocalDateTime getNextDisturbEndTime(LocalDateTime referenceTime, LocalTime disturbEnd, LocalTime disturbStart) {
        LocalDateTime todayDisturbEnd = LocalDateTime.of(referenceTime.toLocalDate(), disturbEnd);
        if (disturbStart.isBefore(disturbEnd)) {
            if (referenceTime.toLocalTime().isBefore(disturbEnd)) {
                return todayDisturbEnd;
            } else {
                return todayDisturbEnd.plusDays(1);
            }
        } else {
            if (referenceTime.toLocalTime().isBefore(disturbEnd)) {
                return todayDisturbEnd;
            } else {
                return todayDisturbEnd.plusDays(1);
            }
        }
    }
}
