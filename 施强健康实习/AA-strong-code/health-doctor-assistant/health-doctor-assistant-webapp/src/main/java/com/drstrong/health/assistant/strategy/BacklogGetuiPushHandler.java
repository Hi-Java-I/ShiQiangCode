package com.drstrong.health.assistant.strategy;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.ThirdPartyClientPlus;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.IBacklogService;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.CureConsultStatusEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.PushBacklogNoticeMqMsg;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.third.party.model.push.getui.request.BacklogGeTuiPayloadInfo;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description BacklogGetuiHandler
 * @since 2025/6/12
 */
@Service
@Slf4j
public class BacklogGetuiPushHandler {

    @Resource
    private ThirdPartyClientPlus thirdPartyClientPlus;

    @Resource
    private IBacklogService backlogService;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Value("${doctor.assistant.rocketmq.topic.push.backlog.notice}")
    private String pushBacklogNoticeTopic;

    private static final SimpleDateFormat DATE_FORMAT_NO_SECOND = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    private static final String BACKLOG_APP_TERMINAL_CODE = "DOCTOR_PLATFORM";

    private static final Integer BACKLOG_PUSHTYPE_NORMAL = 0;

    private static final Integer BACKLOG_PUSHTYPE_SILENCE = 1;

    /**
     * 续方
     */
    private static final Integer PUSH_MESSAGE_TYPE_XU_FANG = 1;

    /**
     * 图文问诊
     */
    private static final Integer PUSH_MESSAGE_TYPE_CONSULT = 2;

    /**
     * 预病历
     */
    private static final Integer PUSH_MESSAGE_TYPE_PRE_PRESCRIPTION = 3;

    /**
     * 其他待办
     */
    private static final Integer PUSH_MESSAGE_TYPE_OTHER_BACKLOG = 4;

    /**
     * 待办刷新
     */
    private static final Integer PUSH_MESSAGE_TYPE_REFRESH = 5;

    /**
     * 电话咨询待办
     */
    private static final Integer PUSH_MESSAGE_TYPE_PHONE_CONSULT = 6;

    /**
     * 视频咨询待办
     */
    private static final Integer PUSH_MESSAGE_TYPE_VIDEO_CONSULT = 7;

    /**
     * 发送待办个推通知MQ
     *
     * @param backlogIdList 待办ID
     * @param refreshFlag   是否刷新
     */
    public void sendPushBacklogNoticeMq(List<Long> backlogIdList, Boolean refreshFlag) {
        PushBacklogNoticeMqMsg backlogNoticeMqMsg = PushBacklogNoticeMqMsg.builder()
                .backlogIdList(backlogIdList)
                .refreshFlag(refreshFlag)
                .build();
        mqMessageHandler.sendMsg(pushBacklogNoticeTopic, null, backlogNoticeMqMsg);
        log.info("invoke BacklogGetuiPushHandler.sendPushBacklogNoticeMq success,backlogNoticeMqMsg:{}", JSON.toJSONString(backlogNoticeMqMsg));
    }

    public void sendPushBacklogNoticeMq(List<Long> backlogIdList, Boolean refreshFlag, Boolean isAutoRequire) {
        PushBacklogNoticeMqMsg backlogNoticeMqMsg = PushBacklogNoticeMqMsg.builder()
                .backlogIdList(backlogIdList)
                .refreshFlag(refreshFlag)
                .isAutoRequire(isAutoRequire)
                .build();
        mqMessageHandler.sendMsg(pushBacklogNoticeTopic, null, backlogNoticeMqMsg);
        log.info("invoke BacklogGetuiPushHandler.sendPushBacklogNoticeMq success,backlogNoticeMqMsg:{}", JSON.toJSONString(backlogNoticeMqMsg));
    }

    /**
     * 处理待办个推通知 MQ
     *
     * @param backlogNoticeMqMsg
     */
    public void dealPushBacklogNoticeMq(PushBacklogNoticeMqMsg backlogNoticeMqMsg) {
        if (CollectionUtil.isEmpty(backlogNoticeMqMsg.getBacklogIdList())) {
            return;
        }
        if (backlogNoticeMqMsg.getRefreshFlag()) {
            backlogNoticeMqMsg.getBacklogIdList().forEach(this::refreshBacklog);
        } else {
            log.info("dealPushBacklogNoticeMq isAutoRequire:{}", backlogNoticeMqMsg.getIsAutoRequire());
            if (Objects.isNull(backlogNoticeMqMsg.getIsAutoRequire()) || !backlogNoticeMqMsg.getIsAutoRequire()) {
                backlogNoticeMqMsg.getBacklogIdList().forEach(s -> this.singlePushBacklogNotice(s, null));
            }
        }
    }

    /**
     * 单个待办通知推送
     *
     * @param backlogId 待办ID
     */
    public void singlePushBacklogNotice(Long backlogId, Long ucUserId) {
        log.info("start invoke BacklogGetuiPushHandler.singlePushBacklogNotice,backlogId:{}", backlogId);
        BacklogEntity backlogEntity = backlogService.getById(backlogId);
        if (Objects.isNull(backlogEntity)) {
            log.info("backlogEntity is null,backlogId:{}", backlogId);
            return;
        }
        if (Objects.nonNull(ucUserId)) {
            backlogEntity.setUcOwnerId(ucUserId);
        }
        String redisLockKey = RedisKeyGenerator.genPushBacklogGeTuiNoticeRedisLockKey(backlogEntity.getUcOwnerId());
        try {
            Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(redisLockKey, backlogId.toString(), 3, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(lockResult)) {
                //判断医生消息接收是否打开
                Boolean pushSwitch = imRemotePlus.getPushSwitch(backlogEntity.getUcOwnerId(), AccountTypeEnum.DOCTOR.getValue());
                if (!pushSwitch) {
                    refreshBacklog(backlogEntity.getId());
                    log.info("医生消息接收未打开,流程结束");
                    return;
                }
                BacklogGeTuiPayloadInfo.BacklogGeTuiPayloadExtra payloadExtra = BacklogGeTuiPayloadInfo.BacklogGeTuiPayloadExtra.builder()
                        .backlogId(backlogEntity.getId())
                        .businessId(backlogEntity.getBusinessId())
                        .businessType(backlogEntity.getBusinessType())
                        .backlogUrl(backlogEntity.getBacklogUrl())
                        .remark(backlogEntity.getRemark())
                        .createTime(backlogEntity.getCreatedAt())
                        .build();
                Integer type = buildPayloadExtraInfo(payloadExtra, backlogEntity);
                BacklogGeTuiPayloadInfo backlogGeTuiPayloadInfo = BacklogGeTuiPayloadInfo.builder()
                        .type(type)
                        .extra(payloadExtra)
                        .build();
                //获取未处理待办角标数量
                Integer count = backlogService.getBaseMapper().selectCount(new LambdaQueryWrapper<BacklogEntity>().eq(BacklogEntity::getUcOwnerId, backlogEntity.getUcOwnerId())
                        .notIn(BacklogEntity::getBusinessType, Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT.getValue()))
                        .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                        .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.NO.getValue()));
                // 特殊逻辑（待办已完成，仍需要个推）：电话咨询/视频咨询待处理 -> 待通话，也会发送个推，问诊仍然在进行中，数量也要+1
                List<BacklogEntity> specialBacklogEntityList = backlogService.getBaseMapper().selectList(new LambdaQueryWrapper<BacklogEntity>().eq(BacklogEntity::getUcOwnerId, backlogEntity.getUcOwnerId())
                        .in(BacklogEntity::getBusinessType, Arrays.asList(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue()))
                        .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_DONE)
                        .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.NO.getValue()));
                if (CollectionUtil.isNotEmpty(specialBacklogEntityList)) {
                    List<Long> consultIdList = specialBacklogEntityList.stream().map(BacklogEntity::getBusinessId).collect(Collectors.toList());
                    List<CureConsultVO> cureConsultVOList = cureFeignPlus.queryCureConsultInfoList(consultIdList);
                    // 过滤出问诊在进行中，说明问诊仍在继续，只是咨询状态由待通话 -> 通话中
                    long specialCount = cureConsultVOList.stream().filter(c -> ObjectUtil.equals(CureConsultStatusEnum.CONSULTING.getValue(), c.getConsultStatus())).count();
                    // 个推外部红点数量加上特殊逻辑的个数
                    count += Math.toIntExact(specialCount);
                }
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm"));
                SingleCidRequest singleCidRequest = SingleCidRequest.builder()
                        .appTerminalCode(BACKLOG_APP_TERMINAL_CODE)
                        .ucUserId(backlogEntity.getUcOwnerId())
                        .ucUserRole(AccountTypeEnum.DOCTOR.getValue())
                        .title(payloadExtra.getBacklogTitle())
                        .body(payloadExtra.getBacklogContent())
                        .pushType(BACKLOG_PUSHTYPE_NORMAL)
                        .payload(objectMapper.writeValueAsString(backlogGeTuiPayloadInfo))
                        .number(count)
                        .build();
                thirdPartyClientPlus.singleCid(singleCidRequest);
            }
        } catch (Exception e) {
            log.error("invoke BacklogGetuiPushHandler.singlePushBacklogNotice error", e);
        } finally {
            redisTemplate.delete(redisLockKey);
        }
    }

    /**
     * 刷新待办数量
     *
     * @param backlogId
     */
    private void refreshBacklog(Long backlogId) {
        log.info("start invoke BacklogGetuiPushHandler.refreshBacklog,backlogId:{}", backlogId);
        try {
            BacklogEntity backlogEntity = backlogService.getById(backlogId);
            if (Objects.isNull(backlogEntity)) {
                log.info("backlogEntity is null,backlogId:{}", backlogId);
                return;
            }
            BacklogGeTuiPayloadInfo backlogGeTuiPayloadInfo = BacklogGeTuiPayloadInfo.builder()
                    .type(PUSH_MESSAGE_TYPE_REFRESH)
                    .build();
            //获取未处理待办角标数量
            Integer count = backlogService.getBaseMapper().selectCount(new LambdaQueryWrapper<BacklogEntity>().eq(BacklogEntity::getUcOwnerId, backlogEntity.getUcOwnerId())
                    .notIn(BacklogEntity::getBusinessType, Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT.getValue()))
                    .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                    .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.NO.getValue()));
            // 特殊逻辑：电话咨询/视频咨询通话中 -> 结束，咨询状态不在进行中了，数量要 -1
            List<BacklogEntity> specialBacklogEntityList = backlogService.getBaseMapper().selectList(new LambdaQueryWrapper<BacklogEntity>().eq(BacklogEntity::getUcOwnerId, backlogEntity.getUcOwnerId())
                    .in(BacklogEntity::getBusinessType, Arrays.asList(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue()))
                    .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_DONE)
                    .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.NO.getValue()));
            if (CollectionUtil.isNotEmpty(specialBacklogEntityList)) {
                List<Long> consultIdList = specialBacklogEntityList.stream().map(BacklogEntity::getBusinessId).collect(Collectors.toList());
                List<CureConsultVO> cureConsultVOList = cureFeignPlus.queryCureConsultInfoList(consultIdList);
                // 过滤出问诊不在进行中，说明问诊已结束（5防止问诊还未修改状态，导致出错）
                long specialCount = cureConsultVOList.stream().filter(c -> ObjectUtil.notEqual(CureConsultStatusEnum.CONSULTING.getValue(), c.getConsultStatus()) && ObjectUtil.notEqual(CureConsultStatusEnum.TO_ACCEPT.getValue(), c.getConsultStatus())).count();
                // 个推外部红点数量减去特殊逻辑的个数
                count -= Math.toIntExact(specialCount);
                // 兜底校验，最小为0
                count = Math.max(0, count);
            }
            SingleCidRequest singleCidRequest = SingleCidRequest.builder()
                    .appTerminalCode(BACKLOG_APP_TERMINAL_CODE)
                    .ucUserId(backlogEntity.getUcOwnerId())
                    .ucUserRole(AccountTypeEnum.DOCTOR.getValue())
                    .pushType(BACKLOG_PUSHTYPE_SILENCE)
                    .payload(JSON.toJSONString(backlogGeTuiPayloadInfo))
                    .number(count)
                    .build();
            thirdPartyClientPlus.singleCid(singleCidRequest);
        } catch (Exception e) {
            log.error("invoke BacklogGetuiPushHandler.refreshBacklog error", e);
        }
    }

    /**
     * 组装信息
     *
     * @param payloadExtra
     * @param backlogEntity
     */
    private Integer buildPayloadExtraInfo(BacklogGeTuiPayloadInfo.BacklogGeTuiPayloadExtra payloadExtra, BacklogEntity backlogEntity) {
        payloadExtra.setBacklogTitle(BacklogBusinessTypeEnum.getBacklogBusinessTypeByValue(backlogEntity.getBusinessType()).getDesc());
        payloadExtra.setBacklogContent(backlogEntity.getBacklogContent());
        if (Lists.newArrayList(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue()).contains(backlogEntity.getBusinessType())) {
            payloadExtra.setBusinessRelationType(recomRemoteFeignClient.getAdvanceMedicalRecordTypeById(backlogEntity.getBusinessId()).getData());
        }
        if (Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_BIND_BANK_CARD.getValue(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue(), BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue()).contains(backlogEntity.getBusinessType())) {
            payloadExtra.setBacklogContent(backlogEntity.getBacklogTitle());
        }
        if (Lists.newArrayList(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue()).contains(backlogEntity.getBusinessType())) {
            return PUSH_MESSAGE_TYPE_XU_FANG;
        } else if (Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue(), BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue(), BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getValue()).contains(backlogEntity.getBusinessType())) {
            return PUSH_MESSAGE_TYPE_CONSULT;
        } else if (Lists.newArrayList(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue()).contains(backlogEntity.getBusinessType())) {
            return PUSH_MESSAGE_TYPE_PRE_PRESCRIPTION;
        } else if (Lists.newArrayList(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue()).contains(backlogEntity.getBusinessType())) {
            if (ObjectUtil.equals(BacklogConstant.BACKLOG_STATUS_DONE, backlogEntity.getBacklogStatus())) {
                // 查询咨询记录
                ConsultReservationInfoResponse reservationInfoResponse = cureFeignPlus.getConsultReservationInfoByConsultId(backlogEntity.getBusinessId());
                if (ObjectUtil.isNull(reservationInfoResponse)) {
                    throw new BusinessException("电话咨询记录不存在");
                }
                String completePhoneConsultBacklog = RedisKeyGenerator.getCompletePhoneConsultBacklog(reservationInfoResponse.getConsultId());
                String confirmDate = redisTemplate.opsForValue().get(completePhoneConsultBacklog);
                if (StrUtil.isEmpty(confirmDate)) {
                    log.error("电话咨询记录不存在:{}", reservationInfoResponse.getConsultId());
                    throw new BusinessException("电话咨询记录不存在");
                }
                // 当前待办状态是已确认(需要修改文案)
                payloadExtra.setBacklogTitle(DoctorAssistantConstant.PHONE_CONSULT_CONFIRM_WORK_ORDER_PROCESS_TITLE);
                payloadExtra.setBacklogContent(String.format(DoctorAssistantConstant.PHONE_CONSULT_CONFIRM_WORK_ORDER_PROCESS_CONTENT, reservationInfoResponse.getPatientName(), DATE_FORMAT_NO_SECOND.format(DateUtil.parseDateTime(confirmDate))));
            }
            return PUSH_MESSAGE_TYPE_PHONE_CONSULT;
        } else if (Lists.newArrayList(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue()).contains(backlogEntity.getBusinessType())) {
            if (ObjectUtil.equals(BacklogConstant.BACKLOG_STATUS_DONE, backlogEntity.getBacklogStatus())) {
                // 查询咨询记录
                ConsultReservationInfoResponse reservationInfoResponse = cureFeignPlus.getConsultReservationInfoByConsultId(backlogEntity.getBusinessId());
                if (ObjectUtil.isNull(reservationInfoResponse)) {
                    throw new BusinessException("视频咨询记录不存在");
                }
                String completePhoneConsultBacklog = RedisKeyGenerator.getCompletePhoneConsultBacklog(reservationInfoResponse.getConsultId());
                String confirmDate = redisTemplate.opsForValue().get(completePhoneConsultBacklog);
                if (StrUtil.isEmpty(confirmDate)) {
                    log.error("视频咨询记录不存在:{}", reservationInfoResponse.getConsultId());
                    throw new BusinessException("视频咨询记录不存在");
                }
                // 当前待办状态是已确认(需要修改文案)
                payloadExtra.setBacklogTitle(DoctorAssistantConstant.VIDEO_CONSULT_CONFIRM_WORK_ORDER_PROCESS_TITLE);
                payloadExtra.setBacklogContent(String.format(DoctorAssistantConstant.VIDEO_CONSULT_CONFIRM_WORK_ORDER_PROCESS_CONTENT, reservationInfoResponse.getPatientName(), DATE_FORMAT_NO_SECOND.format(DateUtil.parseDateTime(confirmDate))));
            }
            return PUSH_MESSAGE_TYPE_VIDEO_CONSULT;
        }
        return PUSH_MESSAGE_TYPE_OTHER_BACKLOG;
    }
}
