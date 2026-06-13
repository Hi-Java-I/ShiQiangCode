package com.drstrong.health.cure.service.impl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.*;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.cure.ConsultOrderTypeEnum;
import com.drstrong.health.common.enums.cure.ConsultReservationStatusEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.common.mq.ConsultReservationInfoMqMsg;
import com.drstrong.health.common.request.ConsultReservationBacklogListReq;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.common.request.cure.ConfirmConsultReservationRequest;
import com.drstrong.health.common.response.cure.*;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.response.doctorassistant.ConsultReservationBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.ConsultReservationStatusVO;
import com.drstrong.health.common.utils.*;
import com.drstrong.health.common.vo.DoctorInfoVO;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.common.vo.tccc.PatientDoctorCallStatusVO;
import com.drstrong.health.cure.config.SmsConfig;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.RedisConstant;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.dto.redis.Consult;
import com.drstrong.health.cure.entity.*;
import com.drstrong.health.cure.enums.ConsultStatusEnum;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.handler.PatientBacklogHandler;
import com.drstrong.health.cure.mapper.ConsultReservationInfoMapper;
import com.drstrong.health.cure.plus.*;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.request.LastTimeSmsRequest;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.cure.IConsultFeeConfigDetailService;
import com.drstrong.health.cure.service.cure.strategy.im.AbstractConsultReservationImStrategy;
import com.drstrong.health.cure.service.cure.strategy.im.ConsultReservationImStrategyFactory;
import com.drstrong.health.cure.service.eventTrace.factory.*;
import com.drstrong.health.cure.service.handler.DoctorAssistantMqHandler;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.service.handler.SmsMqHandler;
import com.drstrong.health.eventtrace.model.event.content.ConfirmConsultReservationEventContent;
import com.drstrong.health.eventtrace.model.event.content.ConsultStatusChangeEventContent;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.drstrong.health.third.party.model.meeting.tencent.request.RoomInfoRequest;
import com.drstrong.health.third.party.model.meeting.tencent.request.RoomMeetingCreateRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 咨询预约信息 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-11-10
 */
@Service
@Slf4j
public class ConsultReservationInfoServiceImpl extends ServiceImpl<ConsultReservationInfoMapper, ConsultReservationInfo> implements IConsultReservationInfoService {

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private ImServicePlus imServicePlus;

    @Resource
    private ICureConsultService cureConsultService;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private IMedicalConditionDescriptionService descriptionService;

    @Resource
    private EmrFeignPlus emrFeignPlus;

    @Resource
    private ICureConsultOrderService cureConsultOrderService;

    @Resource
    private IConsultReservationConfirmRecordService confirmRecordService;

    @Resource
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Resource
    private ConsultReservationImStrategyFactory imStrategyFactory;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private IConsultFeeConfigDetailService consultFeeConfigDetailService;

    @Resource
    private TcccServiceFeignPlus tcccServiceFeignPlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Resource
    private ConsultReservationProperties consultReservationProperties;

    @Resource
    private SmsMqHandler smsMqHandler;

    @Resource
    private ConfirmConsultTraceEventRecordFactory confirmConsultTraceEventRecordFactory;

    @Resource
    private ConsultStatusChangeTraceEventRecordFactory consultStatusChangeTraceEventRecordFactory;

    @Resource
    private IVideoMeetingRoomService videoMeetingRoomService;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private SmsConfig smsConfig;

    @Resource
    private ITrtcRecordTaskService trtcRecordTaskService;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Value("${doctor.img-url}")
    private String doctorUrl;

    @Value("${health.cure.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Value(value = "${health.cure.rocketmq.topic.consult-24h-auto-close-delay-msg}")
    private String _24hAutoCloseConsultTopic;

    @Override
    @Transactional
    public void confirmReservationTime(ConfirmConsultReservationRequest request) {
        log.info("提交电话咨询或视频咨询确认时间参数request:{}", JSONUtil.toJsonStr(request));
        CureConsult cureConsult = cureConsultService.getById(request.getConsultId());
        AssertUtils.notNull(cureConsult, "问诊记录不存在");
        checkConfirmReservationTimeParam(request, cureConsult);
        ConsultReservationInfo reservationInfo = getByConsultId(request.getConsultId());
        AssertUtils.notNull(reservationInfo, "预约信息不存在");

        if (ObjectUtil.isNotNull(request.getConfirmTime())) {
            PatientDoctorCallStatusVO callStatusVO = getPatientAndDoctorOnTheCall(reservationInfo.getConsultId(), reservationInfo.getUcPatientId(), reservationInfo.getUcDoctorId());
            if (BooleanUtil.isTrue(callStatusVO.getIsInCall()) || BooleanUtil.isTrue(callStatusVO.getValidCallRecords()) || callStatusVO.getCallDuration() > 0) {
                throw new BusinessException("医患已进行咨询，无法修改确认通话时间");
            }
        }

        String key = RedisConstant.getDoctorAcceptConsultKey(reservationInfo.getConsultId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("doctorAcceptConsult:频繁请求");
            throw new BusinessException("正在处理中，请勿频繁操作");
        }
        // 权限校验与核心状态判断
        UserTypeEnum userTypeEnum = validateOperatorPermission(request, reservationInfo);
        try {
            boolean firstConfirm = ObjectUtil.equal(reservationInfo.getConfirmStatus(), 0);
            ConsultReservationConfirmRecord confirmRecord = null;
            if (ObjectUtil.isNotNull(request.getConfirmTime())) {
                reservationInfo.setConfirmTime(cn.hutool.core.date.DateUtil.toLocalDateTime(request.getConfirmTime()));
                // 保存确认记录
                confirmRecord = confirmRecordService.saveConfirmRecord(reservationInfo.getId(), reservationInfo.getConfirmTime(), LocalDateTimeUtil.of(request.getConfirmTime()), request.getRole(), request.getOperatorId());
                reservationInfo.setConfirmRecordId(confirmRecord.getId());

                //更新问诊状态为进行中
                confirmTimeAppointment(cureConsult, request.getConfirmTime(), confirmRecord);

                // 发送IM消息
                sendImMessage(userTypeEnum, request.getOperatorId(), firstConfirm, cureConsult, reservationInfo);

                // 完成【电话咨询/视频咨询】医生待办
                completeConsultReservationBacklog(cureConsult, request.getConfirmTime());

                // 发送确认预约短信 or 调整预约短信通知患者
                sendConsultReservationTimeSms(reservationInfo, firstConfirm, cureConsult.getConsultType());

                // 判断是否为视频咨询
                boolean isVideoConsult = ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue());

                // 发送延迟MQ，超时未通话IM提醒患者
                sendConsultReservationRemindMq(reservationInfo, cureConsult, isVideoConsult ? ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue() : ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue());

                //问诊状态变更埋点
                consultStatusChangeEvent(firstConfirm, request, cureConsult, BusinessConstant.ConsultStatus.CONSULTING);

                //创建患者待办
                if (isVideoConsult && firstConfirm) {
                    patientBacklogHandler.sendCreateVideoConsultBacklogMq(cureConsult.getPatientId(), cureConsult.getDoctorId(), StrUtil.toString(cureConsult.getId()));
                }
            }
            // 更新预约信息
            updateReservationInfo(request, reservationInfo, Optional.ofNullable(confirmRecord).map(ConsultReservationConfirmRecord::getId).orElse(0L));

            //确认电话咨询预约埋点
            confirmConsultReservationEvent(request, cureConsult);

            // 发送延迟MQ，预约时间前5min给患者和医生发送提醒消息
            sendConsultReservationTimeDelaySms(reservationInfo, cureConsult.getConsultType());

            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue()) && ObjectUtil.isNotNull(request.getConfirmTime()) && firstConfirm) {
                //视频咨询创建会议
                creatRoomMeeting(cureConsult);
            }
        } catch (Exception e) {
            log.error("确认咨询预约时间异常", e);
        } finally {
            redisTemplate.delete(key);
        }
    }

    /**
     * 完成【电话咨询/视频咨询】医生待办
     */
    private void completeConsultReservationBacklog(CureConsult cureConsult, Date confirmTime) {
        try {
            BacklogMqMsg backlogCompleteMqMsg = new BacklogMqMsg();
            // 完成【电话咨询/视频咨询】医生待办
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                backlogCompleteMqMsg
                        .setBusinessType(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                        .setBusinessId(cureConsult.getId())
                        .setBacklogType(BacklogTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                        .setRemark(DateUtil.formatDate(confirmTime, "yyyy-MM-dd HH:mm:ss"))
                        .setBacklogOperation(BacklogOperationEnum.PHONE_CONSULTATION_WAIT_AUDIT_COMPLETE.getValue());
            } else if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                // 视频咨询
                backlogCompleteMqMsg
                        .setBusinessType(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                        .setBusinessId(cureConsult.getId())
                        .setBacklogType(BacklogTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                        .setRemark(DateUtil.formatDate(confirmTime, "yyyy-MM-dd HH:mm:ss"))
                        .setBacklogOperation(BacklogOperationEnum.VIDEO_CONSULTATION_WAIT_AUDIT_COMPLETE.getValue());
            }
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogCompleteMqMsg);
            //完成工单、待办
            doctorAssistantMqHandler.completePhoneConsultCreateEvent(cureConsult.getDoctorId(), cureConsult.getPatientId(), cureConsult.getId(), cureConsult.getConsultType());
        } catch (Exception e) {
            log.error("完成【电话咨询/视频咨询】医生待办异常,cureConsult={}", cureConsult, e);
        }
    }

    /**
     * 发送预约短信通知患者
     */
    private void sendConsultReservationTimeSms(ConsultReservationInfo reservationInfo, boolean firstConfirm, Integer consultType) {
        try {
            if (firstConfirm) {
                // 第一次（确认咨询时间）
                smsMqHandler.sendConsultReservationTimeConfirmNotice(reservationInfo, consultType);
                return;
            }
            // 调整咨询时间
            smsMqHandler.sendConsultReservationTimeAdjustNotice(reservationInfo, consultType);
        } catch (Exception e) {
            log.error("发送预约短信通知患者异常,reservationInfo={}", reservationInfo, e);
        }
    }

    /**
     * 预约时间延迟发送短信（最后5min提醒患者和医生）
     */
    private void sendConsultReservationTimeDelaySms(ConsultReservationInfo reservationInfo, Integer consultType) {
        try {
            smsMqHandler.sendConsultReservationTimeDelaySms(reservationInfo, consultType);
        } catch (Exception e) {
            log.error("预约时间延迟发送短信（最后5min提醒患者和医生）异常,reservationInfo={}", reservationInfo, e);
        }
    }

    @Override
    public ConsultReservationInfo getByConsultId(Long consultId) {
        LambdaQueryWrapper<ConsultReservationInfo> queryWrapper = Wrappers.<ConsultReservationInfo>lambdaQuery()
                .eq(ConsultReservationInfo::getConsultId, consultId)
                .eq(ConsultReservationInfo::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ConsultReservationInfo::getId).last("limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ConsultReservationInfo> getByConsultIds(List<Long> consultIds) {
        LambdaQueryWrapper<ConsultReservationInfo> queryWrapper = Wrappers.<ConsultReservationInfo>lambdaQuery()
                .in(ConsultReservationInfo::getConsultId, consultIds)
                .eq(ConsultReservationInfo::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ConsultReservationInfo::getId);
        return this.list(queryWrapper);
    }

    @Override
    public ConsultReservationInfoResponse getReservationInfoByConsultId(Long consultId) {
        Integer role = UserUtil.getRole();

        // 校验咨询信息
        CureConsult cureConsult = validateAndGetCureConsult(consultId);

        // 校验并获取预约信息
        ConsultReservationInfo reservationInfo = validateAndGetReservationInfo(consultId);

        ConsultReservationInfoResponse response = getConsultReservationInfo(reservationInfo, cureConsult, role);

        // 医生信息
        fillDoctorInfoAndPatientInfo(response, cureConsult);

        // 病情描述和检查单图片
        fillMedicalConditionInfo(response, reservationInfo);

        // 订单信息
        fillConsultOrderInfo(response, consultId, cureConsult);

        //通话记录
        filCallDetailRecords(response, role);
        return response;
    }


    private UserTypeEnum validateOperatorPermission(ConfirmConsultReservationRequest req, ConsultReservationInfo reservation) {
        Integer role = req.getRole();
        Long operatorId = req.getOperatorId();
        Long ucDoctorId = reservation.getUcDoctorId();

        if (ObjectUtil.equals(role, AccountTypeEnum.ASSISTANT.getValue())) {
            BsUserInfoVO bindInfo = userFeignPlus.selectBDByUcDoctorId(ucDoctorId);
            AssertUtils.notTrue(
                    bindInfo == null || ObjectUtil.notEqual(bindInfo.getUcUserId(), operatorId),
                    "未绑定该医生"
            );
            return UserTypeEnum.ASSISTANT;

        } else if (ObjectUtil.equals(role, AccountTypeEnum.DOCTOR.getValue())) {
            AssertUtils.notTrue(ObjectUtil.notEqual(ucDoctorId, operatorId), "非本人操作！");
            return UserTypeEnum.DOCTOR;
        } else if (ObjectUtil.equals(role, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())) {
            return UserTypeEnum.DOCTOR_ASSISTANT;
        }
        throw new BusinessException("角色不支持");
    }

    private void updateReservationInfo(ConfirmConsultReservationRequest req, ConsultReservationInfo reservation, Long confirmRecordId) {
        if (ObjectUtil.isNotNull(req.getConfirmTime())) {
            reservation.setConfirmTime(LocalDateTimeUtil.of(req.getConfirmTime()));
            reservation.setConfirmRecordId(confirmRecordId);
            reservation.setConfirmStatus(1);
        }
        if (StrUtil.isNotEmpty(req.getAdditionalNotes())) {
            reservation.setAdditionalNotes(req.getAdditionalNotes());
        }
        if (ObjectUtil.isNotNull(req.getCompletionStatus())) {
            reservation.setCompletionStatus(req.getCompletionStatus());
        }
        reservation.setChangedAt(LocalDateTime.now());
        this.updateById(reservation);
    }

    /**
     * 校验并获取咨询信息
     */
    private CureConsult validateAndGetCureConsult(Long consultId) {
        CureConsult cureConsult = cureConsultService.getByConsultId(consultId);
        AssertUtils.notNull(cureConsult, "咨询信息不存在");
        return cureConsult;
    }

    /**
     * 校验并获取预约信息
     */
    private ConsultReservationInfo validateAndGetReservationInfo(Long consultId) {
        ConsultReservationInfo reservationInfo = this.getByConsultId(consultId);
        AssertUtils.notNull(reservationInfo, "咨询预约信息不存在");
        return reservationInfo;
    }

    /**
     * 填充医生信息（包含头像地址拼接）
     */
    private void fillDoctorInfoAndPatientInfo(ConsultReservationInfoResponse response, CureConsult cureConsult) {
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(cureConsult.getDoctorId());
        if (ObjectUtil.isNotNull(doctorVO)) {
            DoctorInfoVO doctorInfoVO = BeanUtil.copyProperties(doctorVO, DoctorInfoVO.class);
            String fullHeadUrl = ObjectUtil.isNotNull(doctorVO.getHeadUrl()) ? doctorUrl + doctorVO.getHeadUrl() : doctorUrl;
            doctorInfoVO.setHeadUrl(fullHeadUrl);
            doctorInfoVO.setTitle(doctorVO.getAcademicTitle());
            response.setDoctorInfo(doctorInfoVO);
            response.setDoctorId(doctorInfoVO.getId());
        }
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(cureConsult.getPatientId());
        response.setPatientId(Optional.ofNullable(patientVO).map(PatientVO::getId).orElse(0L));
        response.setDoctorPrivateGroupId(imServicePlus.getDoctorDaGroupId(cureConsult.getDoctorId()));
        response.setPatientHeadUrl(patientVO.getHeadUrl());
    }

    /**
     * 填充病情描述和检查单图片
     */
    private void fillMedicalConditionInfo(ConsultReservationInfoResponse response, ConsultReservationInfo reservationInfo) {
        Long descriptionId = reservationInfo.getMedicalConditionDescriptionId();
        // 简化条件判断（去除冗余的>0判断，Long类型直接判空即可，若数据库允许0需保留）
        if (ObjectUtil.isNull(descriptionId)) {
            return;
        }

        MedicalConditionDescriptionEntity conditionDescription = descriptionService.getById(descriptionId);
        if (ObjectUtil.isNull(conditionDescription)) {
            return;
        }

        // 填充病情描述
        response.setDescription(conditionDescription.getDescription());

        // 填充检查单图片
        Long checklistId = conditionDescription.getChecklistId();
        if (ObjectUtil.isNotNull(checklistId)) {
            // Feign调用结果防护（避免返回null导致NPE）
            List<String> checklistImages = Optional.ofNullable(emrFeignPlus.getChecklistImageDetail(checklistId))
                    .orElseGet(ArrayList::new);
            response.setCheckListImages(checklistImages);
        }
    }

    /**
     * 填充咨询订单信息（取最早创建的普通订单）
     */
    private void fillConsultOrderInfo(ConsultReservationInfoResponse response, Long consultId, CureConsult cureConsult) {
        // 1. 查询订单
        List<CureConsultOrder> orderList = cureConsultOrderService.queryByConsultIdAndOrderTypeAndPayStatus(
                consultId,
                ConsultOrderTypeEnum.NORMAL_ORDER.getCode(),
                null
        );

        // 2. 订单列表为空直接返回
        if (CollUtil.isEmpty(orderList)) {
            return;
        }

        // 3. 排序取最早创建的订单
        CureConsultOrder earliestOrder = orderList.stream()
                .max(Comparator.comparing(CureConsultOrder::getId))
                .orElseThrow(() -> new IllegalStateException("订单列表非空但获取最新订单失败"));

        List<ConsultFeeConfigDetail> consultFeeConfigDetailList = consultFeeConfigDetailService.listByConsultIdList(Collections.singletonList(consultId));
        Map<Long, ConsultFeeConfigDetail> consultFeeConfigDetailMap = consultFeeConfigDetailList.stream().collect(Collectors.toMap(ConsultFeeConfigDetail::getConsultId, dto -> dto, (v1, v2) -> v1));
        ConsultFeeConfigDetail consultFeeConfigDetail = consultFeeConfigDetailMap.get(consultId);

        // 4. 构建订单响应
        ConsultOrderInfoResponse orderResponse = ConsultOrderInfoResponse.builder()
                .orderSn(earliestOrder.getOrderNo())
                .consultType(cureConsult.getConsultType())
                .freeConfigId(cureConsult.getFreeConfigId())
                .originalDuration(consultFeeConfigDetail.getDuration())
                .paymentAmount(Optional.ofNullable(earliestOrder.getShouldPayAmount())
                        .map(Long::valueOf)
                        .orElse(0L))
                .paymentMethod(earliestOrder.getPayWay())
                .orderTime(earliestOrder.getCreatedAt())
                .payTime(earliestOrder.getPayTime())
                .servicePrice(Optional.ofNullable(cureConsult.getPrice())
                        .map(Long::valueOf)
                        .orElse(0L))
                .leftSeconds(0L)
                .payStatus(earliestOrder.getPayStatus())
                .build();
        if (ObjectUtil.equals(cureConsult.getConsultStatus(), ConsultStatusEnum.TO_BE_CONSULTED.getValue())) {
            orderResponse.setLeftSeconds((getTimestamp(cureConsult.getCreatedAt(), 24) - System.currentTimeMillis()) / 1000);
        }
        response.setConsultOrderInfo(orderResponse);
    }

    @Override
    public PageResult<ConsultReservationBacklogInfoVO> queryConsultReservationBacklogPage(ConsultReservationBacklogListReq request) {
        if (ObjectUtil.isNull(request)) {
            log.error("电话咨询/视频咨询医生待办列表入参为空");
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getPageNo());
        }
        Long ucDoctorId = getDoctorUcId(request.getDoctorId());
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.error("电话咨询/视频咨询医生待办列表获取医生信息为空, request:{}", JSONObject.toJSONString(request));
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getPageNo());
        }
        // 查询【电话咨询/视频咨询】医生待办信息
        List<BacklogVO> backlogVOList = queryDoctorConsultReservationBacklog(ucDoctorId, request);
        if (CollectionUtil.isEmpty(backlogVOList)) {
            log.info("查询电话咨询/视频咨询医生待办为空, request:{}", JSONObject.toJSONString(request));
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getPageNo());
        }

        // 获取对应的电话咨询/视频咨询问诊ID
        List<Long> consultIdList = backlogVOList.stream().map(BacklogVO::getBusinessId).distinct().collect(Collectors.toList());

        // 查询对应的电话咨询/视频咨询信息（关键字根据就诊人姓名、拼音、首字母、电话精确搜索）
        List<ConsultReservationInfo> consultReservationInfoList = queryConsultReservationInfoBySearchKey(consultIdList, request.getSearchKey());
        if (CollectionUtil.isEmpty(consultReservationInfoList)) {
            log.error("查询电话咨询/视频咨询数据为空, request:{}", JSONObject.toJSONString(request));
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getPageNo());
        }
        // 搜索过后的数据
        Map<Long, ConsultReservationInfo> consultReservationInfoMap = consultReservationInfoList.stream().collect(Collectors.toMap(ConsultReservationInfo::getConsultId, dto -> dto, (v1, v2) -> v1));

        // 查询问诊数据（服务项目）
        List<ConsultFeeConfigDetail> consultFeeConfigDetailList = consultFeeConfigDetailService.listByConsultIdList(consultIdList);
        if (CollectionUtil.isEmpty(consultFeeConfigDetailList)) {
            log.error("查询电话咨询/视频咨询费用详情数据为空, request:{}", JSONObject.toJSONString(request));
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getPageNo());
        }
        Map<Long, ConsultFeeConfigDetail> consultFeeConfigDetailMap = consultFeeConfigDetailList.stream().collect(Collectors.toMap(ConsultFeeConfigDetail::getConsultId, dto -> dto, (v1, v2) -> v1));

        // 查询病情描述数据（可能是没有值）
        List<MedicalConditionDescriptionEntity> medicalConditionDescriptionList = descriptionService.listByConsultIdList(consultIdList);
        Map<Long, MedicalConditionDescriptionEntity> medicalConditionDescriptionMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(medicalConditionDescriptionList)) {
            medicalConditionDescriptionMap = medicalConditionDescriptionList.stream().collect(Collectors.toMap(MedicalConditionDescriptionEntity::getId, dto -> dto, (v1, v2) -> v1));
        }

        // 查询患者信息
        List<Long> ucPatientIdList = consultReservationInfoList.stream().map(ConsultReservationInfo::getUcPatientId).distinct().collect(Collectors.toList());
        Map<Long, PatientVO> patientMap = userFeignPlus.selectByUcUserIdsPost(ucPatientIdList);

        // 查询问诊数据
        List<CureConsult> cureConsultList = cureConsultService.listByConsultIdList(consultIdList);
        if (CollectionUtil.isEmpty(cureConsultList)) {
            log.error("查询电话问诊数据为空, request:{}", JSONObject.toJSONString(request));
            return new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getPageNo());
        }
        Map<Long, CureConsult> cureConsultMap = cureConsultList.stream().collect(Collectors.toMap(CureConsult::getId, dto -> dto, (v1, v2) -> v1));

        // 判断待办类型：电话咨询还是视频咨询
        boolean isPhoneConsultation;
        boolean isVideoConsultation;

        if (ObjectUtil.equals(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), request.getBacklogBusinessType())) {
            isVideoConsultation = false;
            isPhoneConsultation = true;
        } else {
            isPhoneConsultation = false;
            if (ObjectUtil.equals(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue(), request.getBacklogBusinessType())) {
                isVideoConsultation = true;
            } else {
                isVideoConsultation = false;
            }
        }

        // 根据咨询类型决定是否查询通话情况
        Map<Long, CallInfoVO> callInfoVOMap;
        if (isPhoneConsultation) {
            // 只有电话咨询才需要查询通话情况
            callInfoVOMap = this.getCallInfoVOMap(consultIdList);
        } else {
            callInfoVOMap = Maps.newHashMap();
        }

        List<ConsultReservationBacklogInfoVO> phoneConsultBacklogInfoVOList = Lists.newArrayList();
        Map<Long, MedicalConditionDescriptionEntity> finalMedicalConditionDescriptionMap = medicalConditionDescriptionMap;

        // 构建Stream处理逻辑
        Stream<BacklogVO> backlogStream = backlogVOList.stream()
                .filter(backlogVO -> MapUtil.isNotEmpty(consultReservationInfoMap) && consultReservationInfoMap.containsKey(backlogVO.getBusinessId()))
                .filter(backlogVO -> MapUtil.isNotEmpty(consultFeeConfigDetailMap) && consultFeeConfigDetailMap.containsKey(backlogVO.getBusinessId()))
                .filter(backlogVO -> MapUtil.isNotEmpty(cureConsultMap) && cureConsultMap.containsKey(backlogVO.getBusinessId()));

        // 根据咨询类型添加不同的过滤条件
        if (isPhoneConsultation) {
            backlogStream = backlogStream.filter(backlogVO -> callInfoVOMap.containsKey(backlogVO.getBusinessId()));
        }

        phoneConsultBacklogInfoVOList.addAll(backlogStream
                .map(backlogVO -> {
                    ConsultReservationInfo consultReservationInfo = consultReservationInfoMap.get(backlogVO.getBusinessId());
                    ConsultFeeConfigDetail consultFeeConfigDetail = consultFeeConfigDetailMap.get(backlogVO.getBusinessId());
                    PatientVO patientVO = patientMap.get(consultReservationInfo.getUcPatientId());
                    MedicalConditionDescriptionEntity medicalConditionDescriptionEntity = finalMedicalConditionDescriptionMap.get(consultReservationInfo.getMedicalConditionDescriptionId());
                    CureConsult cureConsult = cureConsultMap.get(backlogVO.getBusinessId());

                    ConsultReservationBacklogInfoVO vo = new ConsultReservationBacklogInfoVO();
                    vo.setUcDoctorId(consultReservationInfo.getUcDoctorId());
                    vo.setUcPatientId(consultReservationInfo.getUcPatientId());
                    // 就诊人信息
                    vo.setPatientProfileId(consultReservationInfo.getPatientProfileId());
                    vo.setPatientName(consultReservationInfo.getPatientName());
                    vo.setPatientGender(consultReservationInfo.getPatientGender());
                    vo.setPatientAge(consultReservationInfo.getPatientAge());
                    // 患者头像
                    if (ObjectUtil.isNotNull(patientVO)) {
                        vo.setPatientHeadUrl(patientVO.getHeadUrl());
                    }
                    vo.setConsultId(String.valueOf(backlogVO.getBusinessId()));

                    // 判断对应的咨询状态（待确认 / 待通话 / 通话中 / 已取消 / 已结束）
                    Integer consultReservationStatus = null;
                    Integer remainingDuration = 0;

                    if (isPhoneConsultation) {
                        // 电话咨询：使用通话记录判断状态
                        CallInfoVO callInfoVO = callInfoVOMap.get(backlogVO.getBusinessId());
                        remainingDuration = callInfoVO.getTcccRemainDuration();
                        int performStatus = callInfoVO.getTcccDuration() >= consultReservationProperties.getEffectiveCallDuration() ? 1 : 0;
                        consultReservationStatus = determineConsultReservationStatus(cureConsult.getConsultStatus(), performStatus);
                    } else if (isVideoConsultation) {
                        // 视频咨询：不需要通话记录，直接根据咨询状态判断
                        Integer communicationStatus = consultReservationInfo.getCommunicationStatus();
                        consultReservationStatus = determineConsultReservationStatus(cureConsult.getConsultStatus(), communicationStatus);

                        // 总配置时长（秒）
                        if (ObjectUtil.equals(ConsultReservationInfo.IN_PROGRESS, communicationStatus)) {
                            int totalConfigDurationInSeconds = consultFeeConfigDetail.getDuration().intValue() * 60;
                            LocalDateTime realStartTime = consultReservationInfo.getRealStartTime();
                            remainingDuration = totalConfigDurationInSeconds;
                            if (realStartTime != null && totalConfigDurationInSeconds > 0) {
                                long usedSeconds = Duration.between(realStartTime, LocalDateTime.now()).getSeconds();
                                remainingDuration = Math.max(0, totalConfigDurationInSeconds - (int) usedSeconds);
                            }
                        }
                    }

                    vo.setRemainingDuration(Long.valueOf(remainingDuration));
                    vo.setConsultReservationStatus(consultReservationStatus);

                    // 服务项目（300元 / 15分钟）这里的单位是分和秒
                    vo.setServicePrice(consultFeeConfigDetail.getCharge());
                    vo.setServiceTime(consultFeeConfigDetail.getDuration());
                    // 期望时间（09:00-12:00）
                    vo.setExpectedStartTime(Date.from(consultReservationInfo.getExpectedStartTime().atZone(ZoneId.systemDefault()).toInstant()));
                    vo.setExpectedEndTime(Date.from(consultReservationInfo.getExpectedEndTime().atZone(ZoneId.systemDefault()).toInstant()));
                    // 确认时间（9:00）
                    if (ObjectUtil.equals(ConsultReservationInfo.CONFIRMED, consultReservationInfo.getConfirmStatus())) {
                        // 已确认状态下
                        vo.setConfirmTime(Date.from(consultReservationInfo.getConfirmTime().atZone(ZoneId.systemDefault()).toInstant()));
                    }
                    vo.setCreateTime(backlogVO.getCreatedAt());
                    // 失效时间（时间戳）
                    if (ObjectUtil.equals(cureConsult.getConsultStatus(), ConsultStatusEnum.CONSULTING.getValue())) {
                        LocalDateTime confirmTime = consultReservationInfo.getConfirmTime();
                        LocalDateTime expiredTime = confirmTime.plusHours(BusinessConstant.CONSULT_EFFECTIVE_HOURS);
                        vo.setExpiredSeconds(Math.max(0, ChronoUnit.SECONDS.between(LocalDateTime.now(), expiredTime)));
                    } else {
                        vo.setExpiredSeconds(getExpiredRemainSeconds(backlogVO.getExpiredTime()));
                    }
                    // 设置病情描述
                    if (ObjectUtil.isNotNull(medicalConditionDescriptionEntity)) {
                        vo.setDescription(medicalConditionDescriptionEntity.getDescription());
                    }
                    return vo;
                })
                // 筛选过滤状态（如果为全部，那就都返回，如果不是全部是对应状态，那只返回对应状态的数据）
                .filter(vo -> filterByConsultReservationStatus(vo.getConsultReservationStatus(), request.getConsultReservationStatus()))
                .sorted(Comparator.comparing(ConsultReservationBacklogInfoVO::getCreateTime).reversed())
                .collect(Collectors.toList()));

        // 实现分页逻辑
        int totalCount = phoneConsultBacklogInfoVOList.size();
        int pageSize = request.getPageSize();
        int pageNo = request.getPageNo();

        // 计算当前页的数据
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalCount);

        List<ConsultReservationBacklogInfoVO> pagedList = new ArrayList<>();
        if (fromIndex < totalCount) {
            pagedList = phoneConsultBacklogInfoVOList.subList(fromIndex, toIndex);
        }

        return new PageResult<>(pagedList, totalCount, pageSize, pageNo);
    }

    /**
     * 根据咨询状态和通话状态确定预约状态
     */
    private Integer determineConsultReservationStatus(Integer consultStatus, Integer performStatus) {
        if (ObjectUtil.equals(ConsultStatusEnum.TO_ACCEPT.getValue(), consultStatus)) {
            // 待确认
            return ConsultReservationStatusEnum.TO_BE_CONFIRMED.getCode();
        } else if (ObjectUtil.equals(ConsultStatusEnum.CONSULTING.getValue(), consultStatus)
                && ObjectUtil.equals(ConsultReservationInfo.NOT_IN_PROGRESS, performStatus)) {
            // 待通话
            return ConsultReservationStatusEnum.PENDING_CALL.getCode();
        } else if (ObjectUtil.equals(ConsultStatusEnum.CONSULTING.getValue(), consultStatus)
                && ObjectUtil.equals(ConsultReservationInfo.IN_PROGRESS, performStatus)) {
            // 通话中
            return ConsultReservationStatusEnum.PENDING.getCode();
        } else if (ObjectUtil.equals(CommonConsultStatusEnum.DOCTOR_REJECT_FINISHED.getValue(), consultStatus)
                || (ObjectUtil.equals(ConsultStatusEnum.FINISHED.getValue(), consultStatus) && ObjectUtil.equals(ConsultReservationInfo.NOT_IN_PROGRESS, performStatus))
                || ObjectUtil.equals(CommonConsultStatusEnum.DOCTOR_ACCEPT_TIMEOUT_FINISHED.getValue(), consultStatus)
                || ObjectUtil.equals(CommonConsultStatusEnum.PATIENT_FINISHED.getValue(), consultStatus)) {
            // 已取消
            return ConsultReservationStatusEnum.CANCELED.getCode();
        } else if (ObjectUtil.equals(ConsultStatusEnum.FINISHED.getValue(), consultStatus)
                || ObjectUtil.equals(CommonConsultStatusEnum.DOCTOR_FINISHED.getValue(), consultStatus)) {
            // 已结束
            return ConsultReservationStatusEnum.INVALID.getCode();
        }
        // 默认返回待确认状态
        return ConsultReservationStatusEnum.TO_BE_CONFIRMED.getCode();
    }

    /**
     * 根据请求状态筛选数据
     *
     * @param voStatus      VO中的状态
     * @param requestStatus 请求中的状态（null或特定值表示全部）
     * @return 是否保留该数据
     */
    private boolean filterByConsultReservationStatus(Integer voStatus, Integer requestStatus) {
        // 如果请求状态为空或者是"全部"状态，则返回所有数据
        if (ObjectUtil.isNull(requestStatus) || ObjectUtil.equals(ConsultReservationStatusEnum.ALL.getCode(), requestStatus)) {
            return true;
        } else if (ObjectUtil.equals(ConsultReservationStatusEnum.PENDING_CALL.getCode(), requestStatus)) {
            // 待通话 = 待通话 + 通话中
            return ObjectUtil.equals(ConsultReservationStatusEnum.PENDING_CALL.getCode(), voStatus)
                    || ObjectUtil.equals(ConsultReservationStatusEnum.PENDING.getCode(), voStatus);
        }
        // 如果请求状态是特定的状态码，只返回匹配的数据
        return ObjectUtil.equals(voStatus, requestStatus);
    }

    /**
     * 获取医生UC ID
     */
    private Long getDoctorUcId(Long doctorId) {
        if (ObjectUtil.isNotNull(doctorId)) {
            // 兼容BD端处理
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoById(doctorId);
            return doctorVO != null ? doctorVO.getUcUserId() : null;
        }
        return UserUtil.getUserId();
    }

    /**
     * 查询电话咨询/视频咨询医生待办信息
     */
    private List<BacklogVO> queryDoctorConsultReservationBacklog(Long ucDoctorId, ConsultReservationBacklogListReq request) {
        // 查询所有的电话咨询/视频咨询医生待办
        List<Integer> backlogStatusList = Lists.newArrayList(BacklogConstant.BACKLOG_STATUS_TODO, BacklogConstant.BACKLOG_STATUS_DONE, BacklogConstant.BACKLOG_STATUS_EXPIRE);
        if (CollectionUtil.isEmpty(backlogStatusList)) {
            return Lists.newArrayList();
        }
        QueryDoctorBacklogReq backlogReq = QueryDoctorBacklogReq.builder()
                .backlogStatusList(backlogStatusList)
                .doctorUcId(ucDoctorId)
                .backlogBusinessTypeList(Lists.newArrayList(request.getBacklogBusinessType()))
                // 这里搜索查的是待办的区间，而不是关联咨询单的区间，因为待办是患者支付完才生成，咨询单提交申请就可以生成
                .searchStartTime(request.getStartTime())
                .searchEndTime(request.getEndTime())
                .sortType(QueryDoctorBacklogReq.SORTBY_CREATETIME_DESC)
                .build();
        return doctorAssistantFeignPlus.doctorBacklogList(backlogReq);
    }

    /**
     * 查询咨询预约信息（关键字根据就诊人姓名、拼音、首字母、电话精确搜索）
     */
    private List<ConsultReservationInfo> queryConsultReservationInfoBySearchKey(List<Long> consultIdList, String searchKey) {
        // 查询对应的电话咨询/视频咨询信息（关键字根据就诊人姓名、拼音、首字母、电话精确搜索）
        LambdaQueryWrapper<ConsultReservationInfo> wrapper = Wrappers.<ConsultReservationInfo>lambdaQuery()
                .in(ConsultReservationInfo::getConsultId, consultIdList)
                .eq(ConsultReservationInfo::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ConsultReservationInfo::getId);
        if (StrUtil.isNotEmpty(searchKey)) {
            wrapper.and(qw -> {
                if (StrUtil.isEmpty(searchKey)) {
                    return;
                }
                // 姓名模糊搜索
                qw.like(ConsultReservationInfo::getPatientName, searchKey);
                // 拼音模糊搜索（从就诊人同步过来，拼音小写）
                qw.or().like(ConsultReservationInfo::getPatientFullNamePinyin, searchKey.toLowerCase());
                // 首字母模糊搜索（从就诊人同步过来，首字母大写）
                qw.or().like(ConsultReservationInfo::getPatientFirstNamePinyin, searchKey.toUpperCase());
                // 电话精确搜索
                qw.or().eq(ConsultReservationInfo::getPatientPhone, searchKey);
            }).orderByDesc(ConsultReservationInfo::getId);
        }
        return this.list(wrapper);
    }

    /**
     * 根据过期时间返回剩余时间
     *
     * @param expiredTime 过期时间
     * @return 秒
     */
    public Long getExpiredRemainSeconds(Date expiredTime) {
        return (expiredTime.getTime() - System.currentTimeMillis()) / 1000;
    }

    @Override
    public List<ConsultReservationStatusVO> queryConsultReservationStatus(Long doctorId, Integer backlogBusinessType, Date startTime, Date endTime) {
        // 创建默认状态列表，确保三种状态都有默认值0
        List<ConsultReservationStatusVO> consultReservationStatusVOList = createDefaultStatusList(backlogBusinessType);

        if (ObjectUtil.isNull(backlogBusinessType)) {
            return consultReservationStatusVOList;
        }

        Long ucDoctorId = getDoctorUcId(doctorId);
        if (ObjectUtil.isNull(ucDoctorId)) {
            return consultReservationStatusVOList;
        }
        // 获取该医生所有的咨询待办列表
        QueryDoctorBacklogReq queryDoctorBacklogReq = QueryDoctorBacklogReq.builder()
                .doctorUcId(ucDoctorId)
                .backlogBusinessTypeList(Lists.newArrayList(backlogBusinessType))
                .searchStartTime(startTime)
                .searchEndTime(endTime)
                .sortType(QueryDoctorBacklogReq.SORTBY_CREATETIME_DESC)
                .build();
        List<BacklogVO> backlogVOList = doctorAssistantFeignPlus.doctorBacklogList(queryDoctorBacklogReq);
        if (CollectionUtil.isEmpty(backlogVOList)) {
            return consultReservationStatusVOList;
        }

        // 获取对应的电话咨询问诊/视频咨询问诊 ID
        List<Long> consultIdList = backlogVOList.stream().map(BacklogVO::getBusinessId).distinct().collect(Collectors.toList());
        // 查询电话咨询/视频咨询详情
        LambdaQueryWrapper<ConsultReservationInfo> wrapper = Wrappers.<ConsultReservationInfo>lambdaQuery()
                .in(ConsultReservationInfo::getConsultId, consultIdList)
                .eq(ConsultReservationInfo::getDelFlag, DelFlagEnum.NO.getValue());
        List<ConsultReservationInfo> consultReservationInfoList = this.list(wrapper);
        if (CollectionUtil.isEmpty(consultReservationInfoList)) {
            return consultReservationStatusVOList;
        }
        // 查询咨询问诊数据
        List<CureConsult> cureConsultList = cureConsultService.listByConsultIdList(consultIdList);
        if (CollectionUtil.isEmpty(cureConsultList)) {
            return consultReservationStatusVOList;
        }

        if (ObjectUtil.equals(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)) {
            Map<Long, CallInfoVO> callInfoVOMap = this.getCallInfoVOMap(consultIdList);
            if (CollectionUtil.isEmpty(callInfoVOMap)) {
                return consultReservationStatusVOList;
            }
            // 更新电话咨询状态数量
            updatePhoneStatusCounts(consultReservationStatusVOList, consultReservationInfoList, cureConsultList, callInfoVOMap);
        } else if (ObjectUtil.equals(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)) {
            // 更新视频咨询状态数量
            updateVideoStatusCounts(consultReservationStatusVOList, consultReservationInfoList, cureConsultList);
        }

        return consultReservationStatusVOList;
    }

    @Override
    public void sendConsultReservationRemindMq(ConsultReservationInfo consultReservationInfo, CureConsult cureConsult, Integer eventType) {
        try {
            Duration duration = null;
            if (ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS.getValue())) {
                duration = Duration.between(LocalDateTime.now(), consultReservationInfo.getExpectedEndTime());
            } else if (ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue())) {
                duration = Duration.between(LocalDateTime.now(), consultReservationInfo.getConfirmTime());
            } else if (ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO.getValue())) {
                duration = Duration.between(LocalDateTime.now(), consultReservationInfo.getExpectedEndTime());
            } else if (ObjectUtil.equals(eventType, ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue())) {
                duration = Duration.between(LocalDateTime.now(), consultReservationInfo.getConfirmTime());
            } else {
                throw new BusinessException("暂不支持的事件类型");
            }
            ConsultReservationInfoMqMsg consultReservationInfoMqMsg = ConsultReservationInfoMqMsg
                    .builder()
                    .consultId(cureConsult.getId())
                    .consultType(cureConsult.getConsultType())
                    .ucPatientId(cureConsult.getPatientId())
                    .ucDoctorId(cureConsult.getDoctorId())
                    .consultReservationInfoId(consultReservationInfo.getId())
                    .consultReservationEventType(eventType)
                    .confirmRecordId(consultReservationInfo.getConfirmRecordId())
                    .build();
            long seconds = Optional.ofNullable(duration).map(Duration::getSeconds).orElse(0L);
            if (NumberUtil.isLessOrEqual(BigDecimal.valueOf(seconds), BigDecimal.ZERO)) {
                log.warn("提醒时间较短，不发送电话咨询提醒im消息，param:{}", JSONUtil.toJsonStr(consultReservationInfo));
                return;
            }
            log.info("发送咨询预约延时事件mq,second:{},param:{}", seconds, JsonUtils.toJSONString(consultReservationInfoMqMsg));
            mqMessageHandler.sendSelfDefineDelayMsg(consultReservationProperties.getConsultReservationRemindTopic(), null, seconds, consultReservationInfoMqMsg);
        } catch (Exception e) {
            log.error("发送咨询预约提醒延时消息异常", e);
        }
    }

    @Override
    public PatientDoctorCallStatusVO getPatientAndDoctorOnTheCall(Long consultId, Long ucPatientId, Long ucDoctorId) {
        // 构建返回对象
        PatientDoctorCallStatusVO callStatusVO = PatientDoctorCallStatusVO.builder()
                .consultId(consultId)
                .callDuration(0L)
                .isInCall(false)
                .validCallRecords(false)
                .build();

        // 构建请求
        TcccInspectionRequest request = TcccInspectionRequest.builder()
                .businessId(consultId)
                .businessType(2)
                .calleeType(AccountTypeEnum.PATIENT.getValue())
                .calleeUcUserId(StrUtil.toString(ucPatientId))
                .callerType(AccountTypeEnum.DOCTOR.getValue())
                .callerUcUserId(StrUtil.toString(ucDoctorId))
                .build();

        List<CallDetailRecordVO> records = tcccServiceFeignPlus.findConsultCallRecords(request);

        // 无通话记录
        if (CollUtil.isEmpty(records)) {
            callStatusVO.setIsInCall(false);
            callStatusVO.setValidCallRecords(false);
            return callStatusVO;
        }

        // 是否有有效通话（有 endStatus = ok 的）
        boolean hasValid = records.stream()
                .anyMatch(r -> StrUtil.equals(r.getTcccEndStatus(), "ok") && r.getTcccDuration() > 0);
        callStatusVO.setValidCallRecords(hasValid);

        // 找最近一条通话记录（ID 最大）
        CallDetailRecordVO latest = records.stream()
                .max(Comparator.comparing(CallDetailRecordVO::getId))
                .orElse(null);

        // 正在通话中：有会话ID 且 endStatus 为空
        boolean inCall = ObjectUtil.isNotNull(latest)
                && StrUtil.isNotEmpty(latest.getTcccSessionId())
                && StrUtil.isEmpty(latest.getTcccEndStatus());
        callStatusVO.setIsInCall(inCall);
        long totalDuration = records.stream()
                .filter(r -> StrUtil.equals(r.getTcccEndStatus(), "ok"))
                .map(CallDetailRecordVO::getTcccDuration)
                .filter(Objects::nonNull)
                .mapToLong(Number::longValue)
                .sum();
        callStatusVO.setCallDuration(totalDuration);
        return callStatusVO;
    }

    /**
     * 创建默认状态列表，包含三种状态且数量为0
     */
    private List<ConsultReservationStatusVO> createDefaultStatusList(Integer backlogBusinessType) {
        List<ConsultReservationStatusVO> defaultList = Lists.newArrayList();

        defaultList.add(ConsultReservationStatusVO.builder()
                .consultReservationStatus(ConsultReservationStatusEnum.TO_BE_CONFIRMED.getCode())
                .consultReservationStatusStr(ConsultReservationStatusEnum.TO_BE_CONFIRMED.getDesc())
                .consultReservationBacklogCount(0)
                .build());

        defaultList.add(ConsultReservationStatusVO.builder()
                .consultReservationStatus(ConsultReservationStatusEnum.PENDING_CALL.getCode())
                // 判断是电话咨询/视频咨询，加上兜底
                .consultReservationStatusStr(ObjectUtil.equals(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)
                        ? "待通话" : ObjectUtil.equals(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)
                        ? "待视频" : "待咨询")
                .consultReservationBacklogCount(0)
                .build());

        defaultList.add(ConsultReservationStatusVO.builder()
                .consultReservationStatus(ConsultReservationStatusEnum.ALL.getCode())
                .consultReservationStatusStr(ConsultReservationStatusEnum.ALL.getDesc())
                .consultReservationBacklogCount(0)
                .build());

        return defaultList;
    }

    /**
     * 更新电话咨询状态列表中的数量
     */
    private void updatePhoneStatusCounts(List<ConsultReservationStatusVO> statusList, List<ConsultReservationInfo> consultReservationInfoList,
                                         List<CureConsult> cureConsultList, Map<Long, CallInfoVO> callInfoVOMap) {
        // 创建cureConsult的Map，便于通过consultId快速查找
        Map<Long, CureConsult> cureConsultMap = cureConsultList.stream()
                .collect(Collectors.toMap(CureConsult::getId, c -> c));

        // 获取待确认的电话咨询
        List<CureConsult> unConfirmedConsultList = cureConsultList.stream()
                .filter(c -> ObjectUtil.equals(ConsultStatusEnum.TO_ACCEPT.getValue(), c.getConsultStatus()))
                .collect(Collectors.toList());

        // 获取已确认待通话的电话咨询（通过consultId关联到CureConsult的状态）
        List<ConsultReservationInfo> confirmedConsultList = consultReservationInfoList.stream()
                .filter(c -> {
                    CureConsult cureConsult = cureConsultMap.get(c.getConsultId());
                    CallInfoVO callInfoVO = callInfoVOMap.get(c.getConsultId());
                    int performStatus = callInfoVO.getTcccDuration() >= consultReservationProperties.getEffectiveCallDuration() ? 1 : 0;
                    // 通过consultId找到对应的CureConsult，并检查状态
                    return ObjectUtil.isNotNull(cureConsult) &&
                            ObjectUtil.equals(ConsultStatusEnum.CONSULTING.getValue(), cureConsult.getConsultStatus()) &&
                            (ObjectUtil.equals(ConsultReservationInfo.NOT_IN_PROGRESS, performStatus));
                })
                .collect(Collectors.toList());

        // 更新状态数量
        for (ConsultReservationStatusVO statusVO : statusList) {
            switch (ConsultReservationStatusEnum.getByCode(statusVO.getConsultReservationStatus())) {
                case TO_BE_CONFIRMED:
                    statusVO.setConsultReservationBacklogCount(unConfirmedConsultList.size());
                    break;
                case PENDING_CALL:
                    statusVO.setConsultReservationBacklogCount(confirmedConsultList.size());
                    break;
                case ALL:
                    statusVO.setConsultReservationBacklogCount(cureConsultList.size());
                    break;
                default:
                    // 保持默认值0
                    break;
            }
        }
    }


    private void updateVideoStatusCounts(List<ConsultReservationStatusVO> statusList, List<ConsultReservationInfo> consultReservationInfoList, List<CureConsult> cureConsultList) {
        // 创建cureConsult的Map，便于通过consultId快速查找
        Map<Long, CureConsult> cureConsultMap = cureConsultList.stream()
                .collect(Collectors.toMap(CureConsult::getId, c -> c));

        // 获取待确认的视频咨询
        List<CureConsult> unConfirmedConsultList = cureConsultList.stream()
                .filter(c -> ObjectUtil.equals(ConsultStatusEnum.TO_ACCEPT.getValue(), c.getConsultStatus()))
                .collect(Collectors.toList());

        // 获取已确认待通话的视频咨询（通过consultId关联到CureConsult的状态）
        List<ConsultReservationInfo> confirmedConsultList = consultReservationInfoList.stream()
                .filter(c -> {
                    CureConsult cureConsult = cureConsultMap.get(c.getConsultId());
                    // 通过consultId找到对应的CureConsult，并检查状态
                    return ObjectUtil.isNotNull(cureConsult) &&
                            ObjectUtil.equals(ConsultStatusEnum.CONSULTING.getValue(), cureConsult.getConsultStatus()) &&
                            (ObjectUtil.equals(ConsultReservationInfo.NOT_IN_PROGRESS, c.getCommunicationStatus()));
                })
                .collect(Collectors.toList());

        // 更新状态数量
        for (ConsultReservationStatusVO statusVO : statusList) {
            switch (ConsultReservationStatusEnum.getByCode(statusVO.getConsultReservationStatus())) {
                case TO_BE_CONFIRMED:
                    statusVO.setConsultReservationBacklogCount(unConfirmedConsultList.size());
                    break;
                case PENDING_CALL:
                    statusVO.setConsultReservationBacklogCount(confirmedConsultList.size());
                    break;
                case ALL:
                    statusVO.setConsultReservationBacklogCount(cureConsultList.size());
                    break;
                default:
                    // 保持默认值0
                    break;
            }
        }
    }

    /**
     * 发送IM消息
     */
    private void sendImMessage(UserTypeEnum operatorType, Long operatorUcId, boolean firstConfirm, CureConsult cureConsult, ConsultReservationInfo reservationInfo) {
        ConsultReservationEventTypeEnum eventType = getEventType(operatorType, firstConfirm, cureConsult.getConsultType());
        AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(eventType);
        if (strategy != null) {
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder().consult(cureConsult).reservationInfo(reservationInfo).fromUserId(StrUtil.toString(operatorUcId))
                    .fromUserType(operatorType).firstConfirm(firstConfirm).eventTypeEnum(eventType).build();
            strategy.sendConsultReservationMessage(request);
            log.debug("发送IM消息成功，事件类型：{}，预约ID：{}", eventType.name(), reservationInfo.getId());
        } else {
            log.warn("未找到对应IM策略，事件类型：{}，预约ID：{}", eventType.name(), reservationInfo.getId());
        }
    }

    /**
     * 获取事件类型
     */
    private ConsultReservationEventTypeEnum getEventType(UserTypeEnum operatorType, boolean firstConfirm, Integer consultType) {
        // 判断是视频咨询还是电话咨询
        boolean isVideoConsult = ObjectUtil.equals(consultType, ConsultTypeEnum.AUDIO_VIDEO.getValue());
        if (firstConfirm) {
            switch (operatorType) {
                case DOCTOR:
                    return isVideoConsult
                            ? ConsultReservationEventTypeEnum.DOCTOR_CONFIRMS_VIDEO_CONSULTATION
                            : ConsultReservationEventTypeEnum.DOCTOR_CONFIRMS_PHONE_CONSULTATION;
                case ASSISTANT:
                    return isVideoConsult
                            ? ConsultReservationEventTypeEnum.BD_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION
                            : ConsultReservationEventTypeEnum.BD_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION;
                case DOCTOR_ASSISTANT:
                    return isVideoConsult
                            ? ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION
                            : ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION;
                default:
                    throw new IllegalArgumentException("不支持的首次确认操作人类型：" + operatorType);
            }
        } else {
            switch (operatorType) {
                case DOCTOR:
                    return isVideoConsult
                            ? ConsultReservationEventTypeEnum.DOCTOR_ADJUSTS_VIDEO_CALL_TIME
                            : ConsultReservationEventTypeEnum.DOCTOR_ADJUSTS_CALL_TIME;
                case ASSISTANT:
                    return isVideoConsult
                            ? ConsultReservationEventTypeEnum.BD_ASSISTANT_DOCTOR_ADJUSTS_VIDEO_CALL_TIME
                            : ConsultReservationEventTypeEnum.BD_ASSISTANT_DOCTOR_ADJUSTS_CALL_TIME;
                case DOCTOR_ASSISTANT:
                    return isVideoConsult
                            ? ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_DOCTOR_ADJUSTS_VIDEO_CALL_TIME
                            : ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_DOCTOR_ADJUSTS_CALL_TIME;
                default:
                    throw new IllegalArgumentException("不支持的调整预约操作人类型：" + operatorType);
            }
        }
    }

    private ConsultReservationInfoResponse getConsultReservationInfo(ConsultReservationInfo reservationInfo, CureConsult cureConsult, Integer role) {
        ConsultReservationInfoResponse response = BeanUtil.copyProperties(reservationInfo, ConsultReservationInfoResponse.class);
        Integer consultStatus = cureConsult.getConsultStatus();
        response.setConsultStatus(consultStatus);
        response.setConsultType(cureConsult.getConsultType());
        String existKey = RedisKeyGenerator.genNewConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId(), cureConsult.getConsultType());
        Object cacheConsultTimeStamp = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY);
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            if (ObjectUtil.isNull(cacheConsultTimeStamp)) {
                Long h24 = getTimestamp(cureConsult.getStartTime(), BusinessConstant.CONSULT_EFFECTIVE_HOURS);
                response.setLeftMillisecond(h24 - System.currentTimeMillis());
            } else {
                Date startTime = new Date(Long.parseLong(cacheConsultTimeStamp.toString()));
                Long h24 = getTimestamp(startTime, BusinessConstant.CONSULT_EFFECTIVE_HOURS);
                response.setLeftMillisecond(h24 - System.currentTimeMillis());
            }
        }
        CommonResponse<String> resp = imServicePlus.getGroupId(response.getUcDoctorId(), response.getUcPatientId());
        response.setGroupId(Optional.ofNullable(resp).map(CommonResponse::getData).orElse(StrUtil.EMPTY));
        response.setConfirmTime(ObjectUtil.equals(response.getConfirmStatus(), 1) ? response.getConfirmTime() : null);

        if ((ObjectUtil.equals(consultStatus, ConsultStatusEnum.CONSULTING.getValue()) || ObjectUtil.equals(consultStatus, ConsultStatusEnum.TO_ACCEPT.getValue())) && ObjectUtil.equals(role, AccountTypeEnum.ASSISTANT.getValue())) {
            LocalDate today = cn.hutool.core.date.LocalDateTimeUtil.now().toLocalDate();
            LocalDate tomorrow = today.plusDays(1);
            // 查询已确认列表
            List<ConsultReservationConfirmedResponse> confirmedList = this.baseMapper.queryConfirmedByUcDoctorIdAndTime(cureConsult.getDoctorId(), Arrays.asList(today, tomorrow));
            //分组
            Map<LocalDate, List<ConsultReservationConfirmedResponse>> grouped = Optional
                    .ofNullable(confirmedList)
                    .orElse(Collections.emptyList())
                    .stream()
                    .collect(Collectors.groupingBy(
                            x -> cn.hutool.core.date.DateUtil.toLocalDateTime(x.getConfirmStartTime()).toLocalDate(),
                            Collectors.mapping(
                                    x -> BeanUtil.copyProperties(x, ConsultReservationConfirmedResponse.class),
                                    Collectors.toList()
                            )
                    ));
            List<ConsultReservationConfirmedResponse> day1List = grouped.getOrDefault(today, new ArrayList<>());
            List<ConsultReservationConfirmedResponse> day2List = grouped.getOrDefault(tomorrow, new ArrayList<>());
            response.setConfirmedConsults(Arrays.asList(
                    new DateConfirmConsultReservationResponse(cn.hutool.core.date.DateUtil.date(today), day1List),
                    new DateConfirmConsultReservationResponse(cn.hutool.core.date.DateUtil.date(tomorrow), day2List)
            ));
        }
        if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            VideoMeetingRoom room = videoMeetingRoomService.getByBizIdAndBizType(StrUtil.toString(cureConsult.getId()), MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType());
            response.setRoomId(Optional.ofNullable(room).map(VideoMeetingRoom::getRoomId).orElse(StrUtil.EMPTY));
            response.setRoomStatus(Optional.ofNullable(room).map(VideoMeetingRoom::getRoomStatus).orElse(StrUtil.EMPTY));
            response.setPerformStatus(reservationInfo.getCommunicationStatus());
            // 总配置时长（秒）
            int totalConfigDurationInSeconds = consultFeeConfigDetailService
                    .listByConsultIdList(Collections.singletonList(Long.valueOf(response.getConsultId())))
                    .stream()
                    .mapToInt(cfg -> cfg.getDuration().intValue() * 60)
                    .sum();
            if (ObjectUtil.equals(reservationInfo.getCommunicationStatus(), 1)) {
                LocalDateTime realStartTime = reservationInfo.getRealStartTime();
                int remainingDuration = totalConfigDurationInSeconds;
                if (realStartTime != null && totalConfigDurationInSeconds > 0) {
                    long usedSeconds = Duration.between(realStartTime, LocalDateTime.now()).getSeconds();
                    remainingDuration = Math.max(0, totalConfigDurationInSeconds - (int) usedSeconds);
                }
                response.setRemainingDuration(remainingDuration);
                if (realStartTime != null) {
                    int callDuration = 0;
                    if (Objects.equals(consultStatus, BusinessConstant.ConsultStatus.CONSULTING)) {
                        callDuration = (int) Duration.between(realStartTime, LocalDateTime.now()).getSeconds();
                    } else {
                        callDuration = (int) Duration.between(realStartTime, realStartTime).getSeconds();
                    }
                    response.setCallDuration(Math.max(0, callDuration));
                }
            } else {
                response.setCallDuration(0);
                response.setRemainingDuration(totalConfigDurationInSeconds);
            }
        }
        response.setRoomOperationGuideToPatient(consultReservationProperties.getRoomOperationGuideToPatient());
        return response;
    }

    private void confirmTimeAppointment(CureConsult cureConsult, Date confirmTime, ConsultReservationConfirmRecord confirmRecord) {
        Long duration = Objects.nonNull(cureConsult.getDuration()) && cureConsult.getDuration() > 0L ? cureConsult.getDuration() : 24 * 60;
        Date now = DateUtil.getCurrentDate();
        Wrapper<CureConsult> updateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING)
                .set(CureConsult::getStartTime, now)
                .set(CureConsult::getEndTime, new Date(now.getTime() + duration * 60 * 1000))
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED)
                .eq(CureConsult::getId, cureConsult.getId());
        cureConsultService.update(updateWrapper);

        /**
         * 更新redis中问诊状态和重置过期时间
         */
        DateTime expireTime = cn.hutool.core.date.DateUtil.offsetSecond(confirmTime, consultReservationProperties.getPhoneConsultConfirmAfterDelaySecond());
        long expireSeconds = cn.hutool.core.date.DateUtil.between(cn.hutool.core.date.DateUtil.date(), expireTime, DateUnit.SECOND);
        expireSeconds = expireSeconds > 0 ? expireSeconds : 24 * 60 * 60;
        String existKey = RedisKeyGenerator.genNewConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId(), ConsultTypeEnum.PHONE_CONSULT.getValue());
        if (redisTemplate.hasKey(existKey)) {
            // 更新redis中问诊状态
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_STATUS_KEY, BusinessConstant.ConsultStatus.CONSULTING);
            // 缓存问诊的开始时间
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY, now.getTime());
            // 重置过期时间,确认通话时间加24小时
            redisTemplate.expire(existKey, expireSeconds, TimeUnit.SECONDS);
        } else {
            log.error("更新问诊状态和重置过期时间时，发现redis中已经不存在该问诊，consultId:[{}],redisKey:[{}]", cureConsult.getId(), existKey);
        }

        log.info("电话咨询确认通话时间,expireSeconds:{}后自动关闭问诊", expireSeconds);
        ConsultCureMqMsg consultCureMqMsg = ConsultCureMqMsg.builder()
                .consultId(cureConsult.getId()).confirmRecordId(confirmRecord.getId()).build();
        mqMessageHandler.sendSelfDefineDelayMsg(_24hAutoCloseConsultTopic, null, expireSeconds, consultCureMqMsg);
    }

    private void filCallDetailRecords(ConsultReservationInfoResponse response, Integer role) {
        if (ObjectUtil.equals(response.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
            // 查询医生与患者通话记录
            TcccInspectionRequest request = buildConsultCallRecordRequest(response);
            List<CallDetailRecordVO> consultCallRecords = tcccServiceFeignPlus.findConsultCallRecords(request)
                    .stream().peek(r -> r.setCalleeName(response.getPatientName()))
                    .collect(Collectors.toList());
            response.setCallDetailRecords(consultCallRecords);

            // 计算 TCCC 已通话时长（ok 状态）（秒）
            int tcccDuration = consultCallRecords.stream()
                    .filter(this::isOkRecord)
                    .mapToInt(CallDetailRecordVO::getTcccDuration).sum();

            // 计算配置总时长（秒
            int totalConfigDurationInSeconds = Optional
                    .ofNullable(consultFeeConfigDetailService.listByConsultIdList(
                            Collections.singletonList(Long.valueOf(response.getConsultId()))))
                    .orElse(Collections.emptyList())
                    .stream()
                    .mapToInt(cfg -> cfg.getDuration().intValue() * 60)
                    .sum();

            // 设置时长相关信息
            response.setCallDuration(tcccDuration);
            response.setRemainingDuration(Math.max(totalConfigDurationInSeconds - tcccDuration, 0));
            response.setPerformStatus(tcccDuration >= consultReservationProperties.getEffectiveCallDuration() ? 1 : 0);
        } else if (ObjectUtil.equals(response.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            try {
                String consultId = response.getConsultId();
                List<RoomMeetingRecordResponse> roomMeetingRecordList =
                        videoMeetingRoomService.getListByBizIdAndBizType(consultId, MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType())
                                .stream()
                                .map(VideoMeetingRoom::getRoomId)
                                .collect(Collectors.collectingAndThen(
                                        Collectors.toList(),
                                        roomIds -> CollUtil.isEmpty(roomIds)
                                                ? Collections.<TrtcRecordTask>emptyList()
                                                : trtcRecordTaskService.getByRoomIdsAndRecordStatus(roomIds, TrTcRecordStatusEnum.ENDED.getValue()
                                        )
                                ))
                                .stream()
                                .map(task -> RoomMeetingRecordResponse.builder()
                                        .startTime(DateUtils.dateToStr(task.getStartTime(), DateUtil.DATE_TIME_FORMAT))
                                        .endTime(DateUtils.dateToStr(task.getEndTime(), DateUtil.DATE_TIME_FORMAT))
                                        .fileUrl(task.getFileUrl())
                                        .fileDurationSecond(
                                                Optional.ofNullable(task.getDuration()).map(Long::valueOf).orElse(0L)
                                        ).build()
                                ).collect(Collectors.toList());
                response.setRoomMeetingRecordList(roomMeetingRecordList);
            } catch (Exception e) {
                log.error("查询视频会议记录异常", e);
            }
        }
        // BD → 医生通话记录
        if (AccountTypeEnum.isDoctorAssistant(role) && ObjectUtil.isNotNull(response.getConsultOrderInfo()) && ObjectUtil.isNotNull(response.getConsultOrderInfo().getPayTime())) {
            Long bdUcUserId = userFeignPlus.getBdUcUserIdByDoctorId(response.getUcDoctorId());
            if (ObjectUtil.isNotNull(bdUcUserId)) {
                TcccInspectionRequest inspectionRequest = TcccInspectionRequest.builder()
                        .callerType(AccountTypeEnum.ASSISTANT.getValue())
                        .callerUcUserId(StrUtil.toString(bdUcUserId))
                        .calleeUcUserId(StrUtil.toString(response.getUcDoctorId()))
                        .calleeType(AccountTypeEnum.DOCTOR.getValue())
                        .startTime(response.getConsultOrderInfo().getPayTime())
                        .endTime(DateUtil.addHours(response.getConsultOrderInfo().getPayTime(), 24))
                        .build();
                List<CallDetailRecordVO> bdCallDoctorRecords = Optional.ofNullable(tcccServiceFeignPlus.findUserCallRecordList(inspectionRequest))
                        .orElse(Collections.emptyList()).stream().filter(this::isOkRecord).collect(Collectors.toList());

                response.setBdCallDoctorRecordsText(bdCallDoctorRecords.stream()
                        .map(rec -> String.format(
                                consultReservationProperties.getBdCallDoctorRecordText(),
                                DateUtil.formatDate(rec.getTcccStartTime(), DateUtil.MONTH_DAY_HH_DD_FORMAT)
                        )).collect(Collectors.toList()));
            }
        }
    }

    @Override
    public Map<Long, CallInfoVO> getCallInfoVOMap(List<Long> cureConsultIdList) {
        if (CollectionUtil.isEmpty(cureConsultIdList)) {
            return Maps.newHashMap();
        }

        // 初始化结果Map，默认所有consultId状态为0
        Map<Long, CallInfoVO> callInfoVOMap = cureConsultIdList.stream()
                .collect(Collectors.toMap(consultId -> consultId, consultId -> CallInfoVO.builder()
                        .tcccDuration(0).tocalConfigDuration(0).tcccRemainDuration(0).build()));

        try {
            // 通话记录
            TcccInspectionRequest request = TcccInspectionRequest.builder()
                    .businessIdList(cureConsultIdList)
                    .businessType(2)
                    .build();
            List<CallDetailRecordVO> consultCallRecords = tcccServiceFeignPlus.findConsultCallRecordListByBusinessIdList(request);

            if (CollectionUtil.isEmpty(consultCallRecords)) {
                return callInfoVOMap; // 返回默认值
            }

            // 按consultId分组通话记录
            Map<Long, List<CallDetailRecordVO>> callRecordsByConsultId = consultCallRecords.stream()
                    .collect(Collectors.groupingBy(record -> {
                        // 从business_info中解析consultId
                        try {
                            if (StrUtil.isNotBlank(record.getBusinessInfo())) {
                                List<Long> businessIds = JSON.parseArray(record.getBusinessInfo(), Long.class);
                                if (CollectionUtil.isNotEmpty(businessIds)) {
                                    return businessIds.get(0); // 第一个是consultId
                                }
                            }
                        } catch (Exception e) {
                            log.warn("解析business_info失败: {}, recordId: {}", record.getBusinessInfo(), record.getId(), e);
                        }
                        return null;
                    }))
                    .entrySet().stream()
                    .filter(entry -> entry.getKey() != null)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            // 查询配置信息
            List<ConsultFeeConfigDetail> consultFeeConfigDetailList = consultFeeConfigDetailService.listByConsultIdList(cureConsultIdList);
            if (CollectionUtil.isEmpty(consultFeeConfigDetailList)) {
                return callInfoVOMap;
            }
            Map<Long, List<ConsultFeeConfigDetail>> consultFeeConfigDetailMap = consultFeeConfigDetailList.stream().collect(Collectors.groupingBy(ConsultFeeConfigDetail::getConsultId));

            // 更新有通话记录的consultId状态
            for (Long consultId : cureConsultIdList) {
                CallInfoVO callInfoVO = new CallInfoVO();
                List<CallDetailRecordVO> callRecordList = callRecordsByConsultId.get(consultId);
                List<ConsultFeeConfigDetail> feeDetailList = consultFeeConfigDetailMap.get(consultId);

                if (CollectionUtil.isNotEmpty(callRecordList) && CollectionUtil.isNotEmpty(feeDetailList)) {

                    // 已通话时长（秒）- 只计算通话成功的记录
                    int totalDuration = callRecordList.stream()
                            .filter(r -> StrUtil.equals(r.getTcccEndStatus(), "ok"))
                            .mapToInt(CallDetailRecordVO::getTcccDuration)
                            .sum();

                    // 计算配置总时长（秒）
                    int totalConfigDurationInSeconds = feeDetailList.stream()
                            .filter(ObjectUtil::isNotNull)
                            .mapToInt(cfg -> cfg.getDuration().intValue() * 60)
                            .sum();

                    // 剩余时间
                    int remainingTime = Math.max(totalConfigDurationInSeconds - totalDuration, 0);

                    callInfoVO.setTcccDuration(totalDuration);
                    callInfoVO.setTocalConfigDuration(totalConfigDurationInSeconds);
                    callInfoVO.setTcccRemainDuration(remainingTime);
                    callInfoVOMap.put(consultId, callInfoVO);
                }
                // 如果没有记录，保持默认值0
            }

        } catch (Exception e) {
            log.error("获取通话状态异常, consultIds: {}", cureConsultIdList, e);
            // 异常情况下返回默认值，所有状态为0
        }

        return callInfoVOMap;
    }

    @Override
    public ConsultReservationInfoResponse getConfirmAppointmentByConsultId(Long consultId) {

        // 校验咨询信息
        CureConsult cureConsult = validateAndGetCureConsult(consultId);

        // 校验并获取预约信息
        ConsultReservationInfo reservationInfo = validateAndGetReservationInfo(consultId);

        ConsultReservationInfoResponse response = BeanUtil.copyProperties(reservationInfo, ConsultReservationInfoResponse.class);

        List<CureConsultOrder> orderList = cureConsultOrderService.queryByConsultIdAndOrderTypeAndPayStatus(
                cureConsult.getId(),
                ConsultOrderTypeEnum.NORMAL_ORDER.getCode(),
                PayStatusEnum.HAVE_PAID.getCode()
        );
        if (ObjectUtil.isNotEmpty(orderList)) {
            LocalDate today = cn.hutool.core.date.LocalDateTimeUtil.now().toLocalDate();
            LocalDate tomorrow = today.plusDays(1);

            // 查询已确认列表
            List<ConsultReservationConfirmedResponse> confirmedList = baseMapper.queryConfirmedByUcDoctorIdAndTime(cureConsult.getDoctorId(),
                    Arrays.asList(today, tomorrow));
            //分组
            Map<LocalDate, List<ConsultReservationConfirmedResponse>> grouped = Optional
                    .ofNullable(confirmedList)
                    .orElse(Collections.emptyList())
                    .stream()
                    .collect(Collectors.groupingBy(
                            x -> cn.hutool.core.date.DateUtil.toLocalDateTime(x.getConfirmStartTime()).toLocalDate(),
                            Collectors.mapping(
                                    x -> BeanUtil.copyProperties(x, ConsultReservationConfirmedResponse.class),
                                    Collectors.toList()
                            )
                    ));
            List<ConsultReservationConfirmedResponse> day1List = grouped.getOrDefault(today, new ArrayList<>());
            List<ConsultReservationConfirmedResponse> day2List = grouped.getOrDefault(tomorrow, new ArrayList<>());
            response.setConfirmedConsults(Arrays.asList(
                    new DateConfirmConsultReservationResponse(cn.hutool.core.date.DateUtil.date(today), day1List),
                    new DateConfirmConsultReservationResponse(cn.hutool.core.date.DateUtil.date(tomorrow), day2List)
            ));
        }
        return response;
    }

    @Override
    public ConsultReservationInfoResponse getSimpleInfoByConsultId(Long consultId) {
        // 校验咨询信息
        CureConsult cureConsult = validateAndGetCureConsult(consultId);
        // 校验并获取预约信息
        ConsultReservationInfo reservationInfo = validateAndGetReservationInfo(consultId);
        ConsultReservationInfoResponse response = BeanUtil.copyProperties(reservationInfo, ConsultReservationInfoResponse.class);
        response.setConsultStatus(cureConsult.getConsultStatus());
        if (ObjectUtil.isNotNull(cureConsult.getDoctorId())) {
            // 转换一下
            DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(cureConsult.getDoctorId());
            if (ObjectUtil.isNotNull(doctorVO)) {
                response.setDoctorId(doctorVO.getId());
            }
        }
        return response;
    }

    private static Long getTimestamp(Date date, int hour) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR_OF_DAY, hour);
        return cal.getTimeInMillis();
    }

    private void checkConfirmReservationTimeParam(ConfirmConsultReservationRequest request, CureConsult cureConsult) {
        log.info("确认预约时间参数，param:{}", JSONUtil.toJsonStr(request));
        AssertUtils.notNull(request.getConsultId(), "问诊ID不能为空");
        String additionalNotes = request.getAdditionalNotes();
        Date confirmTime = request.getConfirmTime();
        Integer completionStatus = request.getCompletionStatus();
        if (ObjectUtil.isNull(confirmTime) && ObjectUtil.isNull(completionStatus) && StrUtil.isEmpty(additionalNotes)) {
            throw new BusinessException("参数不能为空");
        }
        if (ObjectUtil.isNotNull(confirmTime)) {
            Integer confirmTimeRepeatCount = this.baseMapper.getConfirmTimeRepeatCount(
                    cureConsult.getDoctorId(),
                    DateUtil.parseDateToString(request.getConfirmTime(), DateUtil.DATE_TIME_FORMAT),
                    Arrays.asList(cureConsult.getId())
            );
            if (confirmTimeRepeatCount > 0) {
                throw new BusinessException("该时间已存在预约");
            }
        }
    }

    private TcccInspectionRequest buildConsultCallRecordRequest(ConsultReservationInfoResponse response) {
        return TcccInspectionRequest.builder()
                .businessId(Long.valueOf(response.getConsultId()))
                .businessType(2)
                .calleeType(AccountTypeEnum.PATIENT.getValue())
                .calleeUcUserId(String.valueOf(response.getUcPatientId()))
                .callerType(AccountTypeEnum.DOCTOR.getValue())
                .callerUcUserId(String.valueOf(response.getUcDoctorId()))
                .build();
    }

    private boolean isOkRecord(CallDetailRecordVO r) {
        return StrUtil.equals(r.getTcccEndStatus(), "ok");
    }


    private void consultStatusChangeEvent(boolean firstConfirm, ConfirmConsultReservationRequest request, CureConsult cureConsult, Integer changeConsultStatus) {
        try {
            if (!BooleanUtil.isTrue(firstConfirm)) {
                return;
            }
            //状态变更埋点
            ConsultStatusChangeEventContent content = new ConsultStatusChangeEventContent();
            content.setConsultId(cureConsult.getId());
            content.setConsultType(cureConsult.getConsultType());
            content.setBeforeConsultStatus(cureConsult.getConsultStatus());
            content.setChangeConsultStatus(changeConsultStatus);
            ConsultStatusChangeTraceEvent traceEvent = ConsultStatusChangeTraceEvent.builder()
                    .consultId(request.getConsultId()).confirmRole(request.getRole())
                    .confirmUcId(request.getOperatorId()).content(content).build();
            consultStatusChangeTraceEventRecordFactory.sendEvent(traceEvent);
        } catch (Exception e) {
            log.error("问诊状态变更埋点异常", e);
        }
    }

    private void confirmConsultReservationEvent(ConfirmConsultReservationRequest request, CureConsult cureConsult) {
        try {
            if (!AccountTypeEnum.isDoctorAssistant(request.getRole())) {
                return;
            }
            ConfirmConsultReservationEventContent content = new ConfirmConsultReservationEventContent();
            content.setConsultId(cureConsult.getId());
            content.setConsultType(cureConsult.getConsultType());
            content.setConfirmTime(DateUtil.getCurrentDate());
            content.setConfirmRole(request.getRole());
            content.setConfirmUcId(request.getOperatorId());
            content.setCompletionStatus(request.getCompletionStatus());
            content.setAdditionalNotes(request.getAdditionalNotes());
            ConfirmConsultTraceEvent traceEvent = ConfirmConsultTraceEvent.builder()
                    .consultId(request.getConsultId()).content(content)
                    .confirmRole(request.getRole()).confirmUcId(request.getOperatorId()).build();
            confirmConsultTraceEventRecordFactory.sendEvent(traceEvent);
        } catch (Exception e) {
            log.error("确认电话咨询问诊预约埋点异常", e);
        }
    }

    @Override
    public void sendSmsToLastMinuteReservation(LastTimeSmsRequest request) {
        try {
            log.info("电话咨询还剩下最后一分钟，发送短信，入参request:{}", JSONObject.toJSONString(request));
            if (ObjectUtil.isNull(request) || ObjectUtil.isNull(request.getConsultId())) {
                log.error("电话咨询还剩下最后一分钟，发送短信，入参consultId不能为空");
                return;
            }
            Long consultId = request.getConsultId();
            ConsultReservationInfoResponse consultReservationInfoResponse = this.getSimpleInfoByConsultId(consultId);
            if (ObjectUtil.isNull(consultReservationInfoResponse)) {
                log.error("电话咨询还剩下最后一分钟，发送短信，查询问诊信息失败，consultId:{}", consultId);
                return;
            }
            CureConsult cureConsult = cureConsultService.getByConsultId(consultId);
            if (ObjectUtil.isNull(cureConsult)) {
                log.error("电话咨询还剩下最后一分钟，发送短信，查询问诊信息失败，consultId:{}", consultId);
                return;
            }

            // 发送最后一分钟提醒短信
            smsMqHandler.sendSmsToLastMinuteReservation(consultReservationInfoResponse, cureConsult.getConsultType());

            // 公众号消息发送
            pushConsultReservationLastMinuteMsg(consultReservationInfoResponse);
        } catch (Exception e) {
            log.error("电话咨询还剩下最后一分钟，发送短信/公众号消息异常", e);
        }
    }

    @Override
    public Long calculateVideoConsultEffectiveDuration(ConsultReservationInfo reservationInfo, CureConsult consult) {

        if (ObjectUtil.isNull(reservationInfo)) {
            log.warn("预约信息为空，无法计算有效通话时长, consultId:{}", consult.getId());
            return 0L;
        }

        Integer communicationStatus = reservationInfo.getCommunicationStatus();
        LocalDateTime realStartTime = reservationInfo.getRealStartTime();

        // 未沟通，返回 null
        if (ObjectUtil.equals(communicationStatus, ConsultReservationInfo.NOT_IN_PROGRESS)) {
            return 0L;
        }

        // 已沟通但实际开始时间为空，返回 null
        if (ObjectUtil.isNull(realStartTime)) {
            log.warn("视频咨询已沟通但实际开始时间为空, consultId:{}", consult.getId());
            return 0L;
        }

        long durationSeconds = 0L;

        if (ObjectUtil.equals(consult.getConsultStatus(), BusinessConstant.ConsultStatus.CONSULTING)) {
            // 问诊中：当前时间 - 实际开始时间
            durationSeconds = Duration.between(realStartTime, LocalDateTime.now()).getSeconds();
            log.info("视频咨询问诊中，计算通话时长, consultId:{}, durationSeconds:{}", consult.getId(), durationSeconds);
        } else {
            // 问诊结束或其它状态 实际结束时间 - 实际开始时间
            LocalDateTime endTime = reservationInfo.getRealEndTime();
            durationSeconds = Duration.between(realStartTime, endTime).getSeconds();
            log.info("视频咨询已结束，计算通话时长, consultId:{}, durationSeconds:{}", consult.getId(), durationSeconds);
        }

        return durationSeconds;
    }

    @Override
    public ConsultRoomInfoResponse getConsultRoomByConsultId(Long consultId) {
        String redisKey = RedisKeyGenerator.genCreatConsultRoomKey(consultId);
        // 2. 用当前线程ID作为锁的value（唯一标识当前线程的锁）
        String lockValue = String.valueOf(Thread.currentThread().getId());
        // 3. 尝试获取锁（setIfAbsent：原子性操作，不存在则设置，返回true）
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, lockValue, 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", redisKey);
            throw new BusinessException("操作频繁，请稍后重试");
        }
        ConsultRoomInfoResponse response = ConsultRoomInfoResponse.builder().consultId(StrUtil.toString(consultId)).build();
        CureConsult cureConsult = cureConsultService.getByConsultId(consultId);
        if (ObjectUtil.isNull(consultId)) {
            throw new BusinessException("视频咨询不存在");
        }
        if (ObjectUtil.notEqual(cureConsult.getConsultStatus(), BusinessConstant.ConsultStatus.CONSULTING)) {
            throw new BusinessException("咨询已结束");
        }
        response.setUcDoctorId(cureConsult.getDoctorId());
        response.setUcPatientId(cureConsult.getPatientId());
        try {
            VideoMeetingRoom room = videoMeetingRoomService.getByBizIdAndBizType(StrUtil.toString(cureConsult.getId()), MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType());
            String roomStatus = room.getRoomStatus();
            if (ObjectUtil.equals(roomStatus, TencentRoomStatusEnum.RUNNING.getValue()) || ObjectUtil.equals(roomStatus, TencentRoomStatusEnum.NONE.getValue())) {
                response.setRoomId(room.getRoomId());
                response.setRoomStatus(roomStatus);
            } else if (ObjectUtil.equals(roomStatus, TencentRoomStatusEnum.FINISHED.getValue())) {
                //是否有剩余时间
                ConsultReservationInfo reservationInfo = this.getByConsultId(consultId);
                Long durationSeconds = calculateVideoConsultEffectiveDuration(reservationInfo, cureConsult);
                int totalConfigDurationInSeconds = consultFeeConfigDetailService
                        .listByConsultIdList(Collections.singletonList(Long.valueOf(response.getConsultId())))
                        .stream()
                        .mapToInt(cfg -> cfg.getDuration().intValue() * 60)
                        .sum();
                if (durationSeconds >= totalConfigDurationInSeconds) {
                    throw new BusinessException("视频咨询时长已用完");
                }
                //创建room
                String roomId = creatRoomMeeting(cureConsult);
                response.setRoomId(roomId);
                response.setRoomStatus(TencentRoomStatusEnum.NONE.getValue());
            }
        } catch (Exception e) {
            log.error("获取视频咨询最新roomId异常,consultId:{}", consultId, e);
        } finally {
            redisTemplate.delete(redisKey);
        }
        return response;
    }

    public void pushConsultReservationLastMinuteMsg(ConsultReservationInfoResponse response) {
        Map<String, Object> paramMap = new HashMap<>();
        if (ObjectUtil.isNull(response)) {
            return;
        }
        Long ucDoctorId = response.getUcDoctorId();
        Long ucPatientId = response.getUcPatientId();
        String consultId = response.getConsultId();
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        if (ObjectUtil.isNull(patientVO) || ObjectUtil.isNull(doctorVO)) {
            log.error("发送公众号消息患者/医生信息不存在");
            return;
        }
        paramMap.put("doctorName", doctorVO.getName());
        paramMap.put("patientId", patientVO.getId());
        paramMap.put("content", String.format(consultReservationProperties.getConsultReservationLastMinuteMsg(), smsConfig.getSmsConsultReservationLastMinute(), smsConfig.getSmsConsultReservationLastMinute()));
        paramMap.put("targetPage", String.format(consultReservationProperties.getConsultReservationInfoPage(), consultId));
        log.info("准备发送电话咨询最后一分钟提醒患者微信模板消息，参数内容：paramMap={}", JSON.toJSONString(paramMap));
        patientFeignPlus.sendMessageNew(new TemplateMessageVO(consultReservationProperties.getPlatformId(), consultReservationProperties.getScalePhoneConsultTemplateId(), JSON.toJSONString(paramMap)));
    }

    private VideoMeetingRoom buildVideoMeetingRoom(CureConsult cureConsult) {
        VideoMeetingRoom room = new VideoMeetingRoom();
        room.setRoomId(StrUtil.toString(IdUtil.getSnowflake().nextId()));
        room.setBizType(MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType());
        room.setBizId(StrUtil.toString(cureConsult.getId()));
        room.setRoomType("Conference");
        room.setMaxMemberCount(5);
        room.setActualStartTime(LocalDateTime.now());
        room.setRoomStatus(TencentRoomStatusEnum.NONE.getValue());
        return room;
    }

    private String creatRoomMeeting(CureConsult cureConsult) {
        if (ObjectUtil.notEqual(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            return StrUtil.EMPTY;
        }
        try {
            VideoMeetingRoom videoMeetingRoom = buildVideoMeetingRoom(cureConsult);
            videoMeetingRoomService.creatMeetingRoom(videoMeetingRoom);
            RoomInfoRequest roomInfoRequest = RoomInfoRequest.builder()
                    .RoomId(videoMeetingRoom.getRoomId())
                    .RoomType(videoMeetingRoom.getRoomType())
                    .MaxMemberCount(videoMeetingRoom.getMaxMemberCount())
                    .IsAutoRecycleDisabled(Boolean.TRUE)
                    .build();
            RoomMeetingCreateRequest meetingCreateRequest = RoomMeetingCreateRequest.builder()
                    .RoomInfo(roomInfoRequest)
                    .build();
            thirdPartyFeignPlus.createRoom(meetingCreateRequest);
            return videoMeetingRoom.getRoomId();
        } catch (Exception e) {
            log.error("确认咨询时间创建腾讯会议异常", e);
        }
        return StrUtil.EMPTY;
    }
}
