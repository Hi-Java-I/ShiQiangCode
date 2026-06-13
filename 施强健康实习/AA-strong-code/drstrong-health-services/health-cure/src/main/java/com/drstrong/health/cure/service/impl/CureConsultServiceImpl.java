package com.drstrong.health.cure.service.impl;

import java.time.LocalDateTime;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.model.dto.SaveMedicalGuideRecordDTO;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.MedicalConditionDescriptionDTO;
import com.drstrong.health.common.dto.PatientCountDTO;
import com.drstrong.health.common.dto.cure.PhoneConsultCallBackDTO;
import com.drstrong.health.common.dto.cure.PhoneConsultTimerDTO;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.enums.cure.ConsultFeeRecordTypeEnum;
import com.drstrong.health.common.enums.cure.ConsultOrderTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.CommonCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.DoctorCureRecordReq;
import com.drstrong.health.common.request.cure.NoFollowUpReconsultCntRequest;
import com.drstrong.health.common.response.cure.ConsultDurationInfoResponse;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.NoFollowUpReconsultCntResponse;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.drstrong.health.common.vo.OrderPayInfo;
import com.drstrong.health.common.vo.PatientDoctorConsultInfoVO;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.common.vo.doctor.DoctorSurveyVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.common.vo.workBench.ReconsultPatientInfoVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.cure.bo.old.MeetingInviteContextBO;
import com.drstrong.health.cure.bo.old.MeetingInviteUserBO;
import com.drstrong.health.cure.config.RocketMqDelayLevelProperties;
import com.drstrong.health.cure.constants.*;
import com.drstrong.health.cure.constants.old.BusiConstant;
import com.drstrong.health.cure.dto.*;
import com.drstrong.health.cure.dto.ef.ConsultEvaluationDTO;
import com.drstrong.health.cure.dto.redis.Consult;
import com.drstrong.health.cure.dto.request.ConsultDoctorStatisticsRequest;
import com.drstrong.health.cure.dto.request.DoctorCureRecordQueryReq;
import com.drstrong.health.cure.entity.*;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ConsultSourceEnum;
import com.drstrong.health.cure.enums.*;
import com.drstrong.health.cure.facade.ConsultFeeConfigFacade;
import com.drstrong.health.cure.feign.CMSFeign;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.feign.RecomFeign;
import com.drstrong.health.cure.feign.pro.PaymentPlus;
import com.drstrong.health.cure.handler.PatientBacklogHandler;
import com.drstrong.health.cure.mapper.ConsultFeeConfigDetailMapper;
import com.drstrong.health.cure.mapper.CureConsultGiftRecordMapper;
import com.drstrong.health.cure.handler.AIHandler;
import com.drstrong.health.cure.mapper.CureConsultMapper;
import com.drstrong.health.cure.mapper.DoctorMapper;
import com.drstrong.health.cure.plus.*;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.request.ConsultationPushScaleRequest;
import com.drstrong.health.cure.request.GiftConsultTimesReq;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.cure.ConsultFeeConfigService;
import com.drstrong.health.cure.service.cure.ConsultStartStrategy;
import com.drstrong.health.cure.service.cure.IConsultFeeConfigDetailService;
import com.drstrong.health.cure.service.cure.strategy.startConsult.ConsultStartStrategyFactory;
import com.drstrong.health.cure.service.handler.*;
import com.drstrong.health.cure.util.*;
import com.drstrong.health.cure.vo.LatestDoctorVO;
import com.drstrong.health.cure.vo.consult.ConsultInfoVO;
import com.drstrong.health.cure.vo.consult.CureConsultVO;
import com.drstrong.health.cure.vo.consult.*;
import com.drstrong.health.cure.vo.doctor.CureDoctorVO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.cure.vo.patient.CurePatientVO;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.message.tccc.request.CdrUpdateRequest;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.payment.model.response.inner.PayRecordInfoResponse;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;
import com.drstrong.health.third.party.model.push.getui.request.VideoInvitationGeTuiPayloadInfo;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordListRequest;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientIdVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.primitives.Longs;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 问诊 服务实现类
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@Slf4j
@Service
public class CureConsultServiceImpl extends ServiceImpl<CureConsultMapper, CureConsult> implements ICureConsultService {

    private static final Set<Integer> GET_CONSULT_INFO_STATUS = Sets.newHashSet(BusinessConstant.ConsultStatus.TO_BE_CONSULTED, BusinessConstant.ConsultStatus.CONSULTING, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);

    @Value("${health.cure.rocketmq.topic.patient-24h-no-paid-delay-msg}")
    private String _24hPatientNoPaidTopic;

    @Value("${health.cure.rocketmq.reduce.times.delay-msg}")
    private String reduceConsultTimesTopic;

    @Value("${health.cure.rocketmq.topic.patient-1h-no-paid}")
    private String _1hPatientNoPaidTopic;

    @Value("${health.cure.rocketmq.topic.doctor_not_accept_consult_after_47h}")
    private String _47hDoctorNotAcceptTopic;

    @Value("${health.cure.rocketmq.topic.doctor-accept-timeout}")
    private String _48hDoctorAcceptTimeOutTopic;

    @Value("${health.cure.rocketmq.topic.doctor-accept-timeout-new}")
    private String _48hDoctorAcceptTimeOutTopicNew;

    @Value(value = "${health.cure.rocketmq.topic.consult-24h-auto-close-delay-msg}")
    private String _24hAutoCloseConsultTopic;

    @Value("${health.cure.rocketmq.topic.remind-event-new}")
    private String remindEventMsgTopicNew;

    @Value("${health.cure.consult.message:您好！欢迎进入施强健康！管控放松防疫不松，平台现有预防、治疗新冠中药协定方，欢迎您在线咨询、就诊！让您居家更安心、出行更放心！}")
    private String consultMessage;

    @Value("${health.cure.consult.message.switch:true}")
    private Boolean consultMessageSwitch;

    @Value("${not.Bind.Doctor.HelpMsgContent:您好，欢迎进入施强健康，我是医生助手。请问有什么可以帮助您？<br>" +
            "我们可提供以下全病程管理服务：<br>" +
            "1.个人健康档案信息维护与管理；<br>" +
            "2.用药、复诊提醒，检查提醒与疗效追踪；<br>" +
            "3.及时找到医生进行问诊，随时与医生助手咨询；<br>" +
            "4.线下就诊提前预约（不含挂号）；<br>" +
            "5.健康管家服务，包括健康科普，饮食指导，疑问解答等。}")
    private String notBindDoctorHelpMsgContent;

    @Value("${cooperative.department.HelpMsgContent:您好，欢迎进入施强健康!请问有什么可以帮助您？}")
    private String cooperativeDepartmentHelpMsgContent;

    @Value("${health.cure.rocketmq.topic.cure-no-reception-message}")
    private String cureNoReceptionMessageTopic;

    @Value("${health.cure.rocketmq.topic.cure-no-reception-second}")
    private Long cureNoReceptionMessageSecond;

    @Value("${health.cure.rocketmq.topic.cure-no-reception-second-test:5}")
    private Long cureNoReceptionMessageSecondTest;

    @Value("#{'${health.cure.rocketmq.topic.cure-no-reception-second-test-ucdoctorid:}'.split(',')}")
    private List<Long> cureNoReceptionMessageSecondTestUcDoctorId = new ArrayList<>();

    @Value("${consult.fee.merge.limit.version:4.7.0}")
    private String consultFeeMergeLimitVersion;

    @Autowired
    ICureConsultOrderService cureConsultOrderService;

    @Autowired
    RocketMQTemplate rocketMQTemplate;

    @Autowired
    PatientFacade patientFacade;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Autowired
    DoctorFacade doctorFacade;

    @Autowired
    DoctorMapper doctorMapper;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    IDrMessageConsultChargeService chargeService;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    ConsultHandler consultHandler;

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    ICureServicePackService iCureServicePackService;

    @Autowired
    PayFeign payFeign;

    @Autowired
    UcUserFacade ucUserFacade;

    @Value("${doctor.img-url}")
    private String doctorUrl;

    @Autowired
    CureConsultMapper cureConsultMapper;

    @Value("${health.cure.rocketmq.topic.doctor-60m-no-reply-delay-msg}")
    private String doctorAccept1hNoReply;

    @Autowired
    private UserHandler userHandler;

    @Autowired
    private SmsMqHandler smsMqHandler;

    @Autowired
    private AIHandler aiHandler;

    @Autowired
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Autowired
    private RefundHandler refundHandler;

    @Autowired
    RocketMqDelayLevelProperties mqDelayLevelProperties;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Autowired
    private ICureConsultRejectInfoService iCureConsultRejectInfoService;

    @Autowired
    private IEfEvaluationService efEvaluationService;

    @Autowired
    private INotFreeConsultSendPatientDiseaseService iNotFreeConsultSendPatientDiseaseService;

    @Autowired
    private ICureReserveOrderService cureReserveOrderService;

    @Autowired
    private ConsultDataHandler consultDataHandler;

    @Autowired
    private CMSFeign cmsFeign;

    @Autowired
    private RecomFeign recomFeign;

    @Autowired
    private ImServicePlus imServicePlus;

    @Autowired
    private PatientFeign patientFeign;

    @Resource
    PatientFeignPlus patientFeignPlus;

    @Value("${doctor.assistant.send.event.topic}")
    private String doctorAssistantTopic;

    @Value("${doctor.assistant.biz.complete.event.tag}")
    private String workOrderBizCompleteTag;

    @Value("${health.cure.rocketmq.topic.effective.scan.code}")
    private String effectiveScanCodeTopic;

    @Value("${health.cure.cureConsult.autoTimeout.seconds:2}")
    private Integer autoTimeoutSeconds;

    @Autowired
    private ICureConsultOrderRelationService cureConsultOrderRelationService;

    @Autowired
    private ImGroupCommonApi imGroupCommonApi;

    @Resource
    private UcUserSourceFacade ucUserSourceFacade;

    @Autowired
    private ILogService logService;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private IDrConsultChargeGlobalService drConsultChargeGlobalService;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PaymentPlus paymentPlus;

    @Resource
    private IServicePayInfoService servicePayInfoService;

    @Resource
    private OrderRemoteApi orderRemoteApi;

    @Resource
    private PatientProfileHandler patientProfileHandler;

    @Value("${health.cure.patient.guide.delay.check.IMMsg.topic}")
    private String patientGuideDelayCheckIMMqMsgTopic;

    @Value("${health.cure.patient.guide.delay.check.IMMsg.tag}")
    private String patientGuideDelayCheckIMMqMsgTag;

    @Value("${patient.guide.delay.check.IMMsg.Seconds:300}")
    private Integer patientGuideDelayCheckIMMqMsgSeconds;
    @Value("${patient.cancel.send.card.switch:true}")
    private Boolean patientCancelSendCardSwitch;

    @Value("${send.scale.result.card.msg.switch:false}")
    private Boolean sendScaleResultCardMsgSwitch;

    @Autowired
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Resource
    private ImMsgSettingUtil imMsgSettingUtil;

    @Resource
    private ConsultFeeConfigDetailMapper consultFeeConfigDetailMapper;

    @Resource
    private CureConsultGiftRecordMapper cureConsultGiftRecordMapper;

    @Resource
    private ConsultFeeConfigService consultFeeConfigService;
    @Resource
    ConsultFeeConfigFacade consultFeeConfigFacade;

    @Resource
    private IMedicalConditionDescriptionService medicalConditionDescriptionService;

    @Resource
    private Redisson redisson;

    /**
     * 免费问诊咨询的配置ID
     */
    @Value("${free.consult.config.id:1}")
    private Long freeConsultConfigId;

    /**
     * 咨询配置新版本开关
     */
    @Value("${new.consult.config.switch:true}")
    private Boolean newConsultConfigSwitch;

    @Resource
    private ConsultReservationProperties consultReservationProperties;

    @Resource
    private ConsultStartStrategyFactory consultStartStrategyFactory;

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @Resource
    private TcccServiceFeignPlus tcccServiceFeignPlus;

    @Resource
    private PatientProfileUtil patientProfileUtil;

    @Resource
    private IVideoMeetingRoomService videoMeetingRoomService;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private MeetingInviteContextBO meetingInviteContextBO;

    @Resource
    private IMeetingInvitationRecordService invitationRecordService;

    @Resource
    private ConsultReservationProperties reservationProperties;

    @Resource
    private IConsultFeeConfigDetailService consultFeeConfigDetailService;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Value("${health.cure.doctor.phone.consult.timer.topic}")
    private String doctorPhoneConsultTimerTopic;

    private static final List<Integer> SPECIAL_FREE_CONSULT_SOURCE_LIST = Lists.newArrayList(com.drstrong.health.common.enums.ConsultSourceEnum.DOCTOR_ACTIVE_PRESCRIPTION.getValue(),
            com.drstrong.health.common.enums.ConsultSourceEnum.PATIENT_APPLY_PRESCRIPTION.getValue(),
            com.drstrong.health.common.enums.ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(),
            com.drstrong.health.common.enums.ConsultSourceEnum.INTELLIGENT_PRESCRIPTION.getValue(),
            com.drstrong.health.common.enums.ConsultSourceEnum.NEW_PRESCRIPTION.getValue());

    @Override
    public CommonResponse<PageResult<CureConsultListVO>> listMyConsults(Long doctorUcId, Integer consultType, Integer consultStatus, String patientProfileSearchKey, Integer current, Integer size) {
        //从请求头中获取userId
        Long userId = UserUtil.getUserId();
        List<CureConsultListVO> resultList = new ArrayList<>();

        // 如果搜索关键字不为空，则先根据关键字和患者id 查询患者就诊人ids
        List<Long> patientIdProfileIds = null;
        if (StrUtil.isNotEmpty(patientProfileSearchKey)) {
            patientIdProfileIds = patientFeignPlus.searchPatientProfileIds(new PatientProfileSearchDTO().setUcPatientId(userId).setPatientProfileSearchKey(patientProfileSearchKey));
            if (CollectionUtils.isEmpty(patientIdProfileIds)) {
                log.info("根据关键字和患者id 搜索患者就诊人ids为空");
                return CommonResponse.success(new PageResult<>(resultList, 0, current, size));
            }
        }
        Page<CureConsult> page = new Page<>(current, size);
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(Objects.nonNull(doctorUcId), CureConsult::getDoctorId, doctorUcId)
                .eq(Objects.nonNull(consultType), CureConsult::getConsultType, consultType)
                .eq(Objects.nonNull(consultStatus), CureConsult::getConsultStatus, consultStatus)
                .in(CollectionUtil.isNotEmpty(patientIdProfileIds), CureConsult::getPatientProfileId, patientIdProfileIds)
                .eq(CureConsult::getPatientId, userId)
                .orderByDesc(CureConsult::getId);
        IPage<CureConsult> consultIPage = this.page(page, queryWrapper);
        List<CureConsult> records = consultIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(resultList, (int) consultIPage.getTotal(), current, size));
        }
        List<Long> doctorIds = records.stream().map(CureConsult::getDoctorId).collect(Collectors.toList());
        List<Long> patientIds = records.stream().map(CureConsult::getPatientId).collect(Collectors.toList());
        List<Long> cureIds = records.stream().map(CureConsult::getId).collect(Collectors.toList());

        // 远程根据医生id获取医生信息
        List<DoctorVO> doctorVOS;
        Result<List<DoctorVO>> doctorFacadeResult = doctorFacade.selectByUcUserIds(doctorIds.stream().distinct().collect(Collectors.toList()));
        if (ResultStatus.SUCCESS.getCode().equals(doctorFacadeResult.getCode())) {
            doctorVOS = doctorFacadeResult.getData();
        } else {
            return CommonResponse.fail("获取医生信息失败");
        }
        List<CureDoctorVO> doctorVOList = BeanMapper.mapList(doctorVOS, DoctorVO.class, CureDoctorVO.class);

        // 远程根据患者id获取患者信息
        List<PatientVO> patientVOS;
        Result<List<PatientVO>> patientFacadeResult = patientFacade.selectByUcUserIds(patientIds.stream().distinct().collect(Collectors.toList()));
        if (ResultStatus.SUCCESS.getCode().equals(patientFacadeResult.getCode())) {
            patientVOS = patientFacadeResult.getData();
        } else {
            return CommonResponse.fail("获取患者信息失败");
        }
        List<CurePatientVO> patientVOList = BeanMapper.mapList(patientVOS, PatientVO.class, CurePatientVO.class);

        Map<Long, CureDoctorVO> doctorMap = doctorVOList.stream().map(doctorVO -> {
            // 医生头像拼接域名
            doctorVO.setHeadUrl(doctorUrl + doctorVO.getHeadUrl());
            return doctorVO;
        }).collect(Collectors.toMap(CureDoctorVO::getUcUserId, t -> t, (v1, v2) -> v1));

        Map<Long, CurePatientVO> patientMap = patientVOList.stream()
                .collect(Collectors.toMap(CurePatientVO::getUcUserId, t1 -> t1, (v1, v2) -> v1));

        // 查询就诊人信息
        List<PatientProfileCommonVO> profileCommonVOS = patientFeignPlus.listPatientProfileCommonBatch(new PatientProfileListCommonDTO().setUcPatientIds(Collections.singletonList(userId)));

        for (CureConsult record : records) {
            CureConsultListVO consultListVO = new CureConsultListVO();
            BeanUtils.copyProperties(record, consultListVO);
            consultListVO.setConsultId(record.getId());
            consultListVO.setDoctor(doctorMap.get(record.getDoctorId()));
            // 小程序客户端展示的问诊归属医院是患者信息的hospital字段，为了不让小程序重新发版，问诊的互联网医院暂用hospital这个字段
            CurePatientVO patient = patientMap.get(record.getPatientId());
            patient.setHospital(AgencyNewContant.getNameByCode(record.getAgencyId(), record.getCreatedAt()));
            CurePatientVO finalPatient = new CurePatientVO();
            BeanUtils.copyProperties(patient, finalPatient);
            consultListVO.setPatient(finalPatient);
            consultListVO.setConsultCreateTime(record.getCreatedAt());
            Wrapper<CureConsultOrder> orderWrapper = Wrappers.<CureConsultOrder>lambdaQuery().eq(CureConsultOrder::getConsultId, record.getId())
                    .eq(CureConsultOrder::getOrderType, 0)
                    .orderByDesc(CureConsultOrder::getId)
                    .last("limit 1");
            CureConsultOrder consultOrder = cureConsultOrderService.getOne(orderWrapper);
            if (consultOrder != null) {
                consultListVO.setOrderNo(consultOrder.getOrderNo());
            }

            // 处理就诊人
            consultListVO.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(record.getPatientId(), record.getPatientProfileId(), profileCommonVOS));

            resultList.add(consultListVO);
        }
        //设置是否评价
        Map<Long, ConsultEvaluationDTO> consultEvaluationMapByConsultIds = efEvaluationService.getConsultEvaluationMapByConsultIds(cureIds);

        //查询电话、视频咨询预约信息
        List<ConsultReservationInfo> reservationInfos = consultReservationInfoService.getByConsultIds(cureIds);
        Map<Long, ConsultReservationInfo> reservationInfoMap = CollUtil.isNotEmpty(reservationInfos) ? reservationInfos.stream().collect(Collectors.toMap(ConsultReservationInfo::getConsultId, Function.identity(), (k1, k2) -> k1)) : Collections.emptyMap();

        Map<Long, CallInfoVO> callInfoVOMap = consultReservationInfoService.getCallInfoVOMap(resultList.stream().map(CureConsultListVO::getConsultId).collect(Collectors.toList()));
        for (CureConsultListVO cureConsultListVO : resultList) {
            ConsultEvaluationDTO consultEvaluationDTO = consultEvaluationMapByConsultIds.get(cureConsultListVO.getConsultId());
            if (consultEvaluationDTO != null) {
                cureConsultListVO.setEvaluateStatus(consultEvaluationDTO.getEvaluateStatus());
                cureConsultListVO.setEvaluationId(consultEvaluationDTO.getEvaluationId());
            }
            // 设置预约信息
            Optional.ofNullable(reservationInfoMap.get(cureConsultListVO.getConsultId()))
                    .ifPresent(info -> {
                        cureConsultListVO.setConfirmStatus(info.getConfirmStatus());
                        cureConsultListVO.setExpectedEndTime(com.drstrong.health.common.utils.DateUtil.toDate(info.getExpectedEndTime()));
                        if (ObjectUtil.equal(info.getConfirmStatus(), 1)) {
                            cureConsultListVO.setConfirmTime(com.drstrong.health.common.utils.DateUtil.toDate(info.getConfirmTime()));
                        }
                        if (ObjectUtil.equals(cureConsultListVO.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                            CallInfoVO callInfoVO = callInfoVOMap.get(cureConsultListVO.getConsultId());
                            cureConsultListVO.setPerformStatus(ObjectUtil.isNotNull(callInfoVO) && callInfoVO.getTcccDuration() >= consultReservationProperties.getEffectiveCallDuration() ? 1 : 0);
                        } else if (ObjectUtil.equals(cureConsultListVO.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                            cureConsultListVO.setPerformStatus(info.getCommunicationStatus());
                        }
                    });
        }
        // 设置consultTypeString字段返回给前端
        resultList.stream().forEach(res -> res.setConsultTypeString(ConsultTypeEnum.getNewDescByValue(res.getConsultType())));
        PageResult<CureConsultListVO> pageResult = new PageResult<>(resultList, (int) consultIPage.getTotal(), size, current);
        return CommonResponse.success(pageResult);
    }

    @Override
    public Integer getCureConsultStatusVoById(Long id) {
        log.info("通过问诊ID查询问诊状态 id:{}", id);
        CureConsult cureConsult = this.baseMapper.selectOne(new LambdaQueryWrapper<CureConsult>().eq(CureConsult::getId, id).eq(CureConsult::getDeleteFlag, Boolean.FALSE));
        log.info("通过问诊ID查询问诊状态 cureConsult:{}", cureConsult);
        return cureConsult != null ? cureConsult.getConsultStatus() : null;
    }

    @Override
    public CureConsultListVO getCureConsultListVoById(Long id) {
        CureConsultListVO consultListVO = new CureConsultListVO();
        CureConsult cureConsult = this.baseMapper.selectById(id);

        if (Objects.nonNull(cureConsult)) {
            // 远程根据医生id获取医生信息
            DoctorVO doctorVO = doctorFacade.selectByUcUserId(cureConsult.getDoctorId()).getData();
            CureDoctorVO cureDoctorVO = BeanMapper.map(doctorVO, CureDoctorVO.class);
            cureDoctorVO.setHeadUrl(doctorUrl + cureDoctorVO.getHeadUrl());

            // 远程根据患者id获取患者信息
            PatientVO patientVO = patientFacade.selectByUcUserId(cureConsult.getPatientId()).getData();
            patientVO.setName(Objects.nonNull(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            CurePatientVO curePatientVO = BeanMapper.map(patientVO, CurePatientVO.class);

            BeanUtils.copyProperties(cureConsult, consultListVO);
            consultListVO.setConsultId(cureConsult.getId());
            consultListVO.setDoctor(cureDoctorVO);

            // 小程序客户端展示的问诊归属医院是患者信息的hospital字段，为了不让小程序重新发版，问诊的互联网医院暂用hospital这个字段
            curePatientVO.setHospital(AgencyEnum.isHaiNan(cureConsult.getAgencyId()) ? "海南施强互联网医院" : "桐庐施强互联网医院");
            consultListVO.setPatient(curePatientVO);
            consultListVO.setConsultCreateTime(cureConsult.getCreatedAt());

            Wrapper<CureConsultOrder> orderWrapper = Wrappers.<CureConsultOrder>lambdaQuery().eq(CureConsultOrder::getConsultId, cureConsult.getId())
                    .eq(CureConsultOrder::getOrderType, 0);
            CureConsultOrder consultOrder = cureConsultOrderService.getOne(orderWrapper);
            if (consultOrder != null) {
                consultListVO.setOrderNo(consultOrder.getOrderNo());
            }
        }
        return consultListVO;
    }

    @Override
    public CommonResponse<CureConsultDetailVO> detail(Long consultId) {
        CureConsultDetailVO resultVO = new CureConsultDetailVO();
        //查询问诊
        CureConsult consult = this.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        if (consult == null) {
            log.warn("consult not exist, consult id:[{}]", consultId);
            return CommonResponse.fail("问诊不存在");
        }
        BeanUtils.copyProperties(consult, resultVO);
        //查询问诊订单
        List<CureConsultOrder> cureConsultOrderList = cureConsultOrderService.getBaseMapper().selectList(Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .orderByAsc(CureConsultOrder::getId)
                .select());

        Long leftSeconds = 0L;
        Integer consultStatus = consult.getConsultStatus();
        String existKey = ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                RedisKeyGenerator.genConsultKey(consult.getDoctorId(), consult.getPatientId()) : RedisKeyGenerator.genNewConsultKey(consult.getDoctorId(), consult.getPatientId(), consult.getConsultType());
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            // 始终使用问诊的创建时间
            // 待支付状态 未生成问诊订单，剩余时间 = 创建问诊后的24h - 当前时间 - 问诊创建时间
            leftSeconds = (getTimestamp(consult.getCreatedAt(), 24) - System.currentTimeMillis()) / 1000;
        } else if (consultStatus == BusinessConstant.ConsultStatus.CONSULTING) {
            // 问诊中状态
            Object cacheConsultTimeStamp = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY);
            if (consult.getEndTime().getYear() == 1970) {
                leftSeconds = (Long.parseLong(cacheConsultTimeStamp.toString()) + 24 * 60 * 60 * 1000 - System.currentTimeMillis()) / 1000;
            } else {
                long afterTimeStamp = Long.parseLong(cacheConsultTimeStamp.toString()) + (consult.getDuration() * 60 * 1000);
                leftSeconds = (afterTimeStamp - System.currentTimeMillis()) / 1000;
            }
        }
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(consult.getDoctorId());
        DoctorVO doctorVO = new DoctorVO();
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(doctorIds);
        if (listResult.isSuccess()) {
            List<DoctorVO> data = listResult.getData();
            if (!CollectionUtils.isEmpty(data)) {
                doctorVO = data.get(0);
            }
        } else {
            return CommonResponse.fail("获取医生信息失败");
        }
        CureDoctorVO cureDoctorVO = new CureDoctorVO();
        BeanUtils.copyProperties(doctorVO, cureDoctorVO);
        // 医生头像拼接域名
        cureDoctorVO.setHeadUrl(doctorUrl + cureDoctorVO.getHeadUrl());
        resultVO.setConsultId(consultId);
        resultVO.setConsultCreateTime(consult.getCreatedAt());
        Object cacheTimes = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY);
        if (Objects.nonNull(cacheTimes)) {
            resultVO.setRemainTimes(Long.valueOf(cacheTimes.toString()));
        } else {
            resultVO.setRemainTimes(consult.getRemainTimes());
        }
        resultVO.setLeftSeconds(leftSeconds);
        resultVO.setDoctor(cureDoctorVO);
        if (CollectionUtil.isNotEmpty(cureConsultOrderList)) {
            CureConsultOrder cureConsultOrder = cureConsultOrderList.iterator().next();
            Long shouldPayAmount = 0L;
            Long discountAmount = 0L;
            if (cureConsultOrder.getPayStatus().equals(BusinessConstant.PayStatus.SUCCEED)) {
                shouldPayAmount = cureConsultOrderList.stream().filter(s -> s.getPayStatus().equals(BusinessConstant.PayStatus.SUCCEED)).mapToLong(CureConsultOrder::getShouldPayAmount).sum();
                discountAmount = cureConsultOrderList.stream().filter(s -> s.getPayStatus().equals(BusinessConstant.PayStatus.SUCCEED)).mapToLong(CureConsultOrder::getDiscountAmount).sum();
            } else {
                shouldPayAmount = cureConsultOrderList.stream().mapToLong(CureConsultOrder::getShouldPayAmount).sum();
                discountAmount = cureConsultOrderList.stream().mapToLong(CureConsultOrder::getDiscountAmount).sum();
            }
            resultVO.setConsultFeeDatailList(cureConsultOrderList.stream().filter(s -> s.getPayStatus().equals(BusinessConstant.PayStatus.SUCCEED)).map(s -> {
                return CureConsultDetailVO.ConsultFeeDatail.builder()
                        .type(s.getOrderNo().equals(cureConsultOrder.getOrderNo()) ? 1 : 2)
                        .payAmount(s.getShouldPayAmount() - s.getDiscountAmount())
                        .createAt(s.getPayTime()).build();
            }).collect(Collectors.toList()));
            resultVO.setConsultOrderStatus(cureConsultOrder.getPayStatus());
            resultVO.setOrderNo(cureConsultOrder.getOrderNo());
            resultVO.setPayWay(cureConsultOrder.getPayWay());
            resultVO.setPayTime(cureConsultOrder.getPayTime());
            resultVO.setShouldPayAmount(shouldPayAmount.intValue());
            resultVO.setRealPayAmount(shouldPayAmount.intValue() - discountAmount.intValue());
            resultVO.setTotalAmount(shouldPayAmount.intValue() - discountAmount.intValue());
            resultVO.setCancelTime(cureConsultOrder.getCancelTime());
            resultVO.setConsultOrderCreateTime(cureConsultOrder.getCreatedAt());
        }
        //病情描述入口
        handleDiseaseDescription(resultVO);

        // 处理就诊人  查询就诊人信息
        List<PatientProfileCommonVO> profileCommonVOS = patientFeignPlus.listPatientProfileCommonBatch(new PatientProfileListCommonDTO().setUcPatientIds(Collections.singletonList(consult.getPatientId())));
        resultVO.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(consult.getPatientId(), consult.getPatientProfileId(), profileCommonVOS));
        return CommonResponse.success(resultVO);
    }

    @Override
    public CommonResponse<CureConsultVO> getConsultInfoBeforePay(Long consultId) {
        CureConsultVO resultVO = new CureConsultVO();
        CureConsult consult = this.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        if (consult == null) {
            return CommonResponse.fail("问诊不存在");
        }
        BeanUtils.copyProperties(consult, resultVO);
        Wrapper<CureConsultOrder> queryWrapper = Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consult.getId())
                .eq(CureConsultOrder::getOrderType, 0)
                .orderByDesc(CureConsultOrder::getId)
                .last("limit 1");
        CureConsultOrder consultOrder = cureConsultOrderService.getOne(queryWrapper);
        if (consultOrder == null) {
            resultVO.setConsultOrderStatus(BusinessConstant.PayStatus.TO_BE_PAID);
        } else {
            resultVO.setConsultOrderStatus(consultOrder.getPayStatus());
        }

        if (consult != null) {
            Long doctorId = consult.getDoctorId();
            Result<List<DoctorVO>> doctorFacadeResult = doctorFacade.selectByUcUserIds(Arrays.asList(doctorId));
            DoctorVO doctorVO = new DoctorVO();
            if (ResultStatus.SUCCESS.getCode().equals(doctorFacadeResult.getCode())) {
                List<DoctorVO> data = doctorFacadeResult.getData();
                if (!CollectionUtils.isEmpty(data)) {
                    doctorVO = data.get(0);
                }
            } else {
                return CommonResponse.fail("获取医生信息失败");
            }
            CureDoctorVO cureDoctorVO = new CureDoctorVO();
            BeanUtils.copyProperties(doctorVO, cureDoctorVO);
            // 医生头像拼接域名
            cureDoctorVO.setHeadUrl(doctorUrl + cureDoctorVO.getHeadUrl());
            resultVO.setDoctor(cureDoctorVO);

            resultVO.setConsultCreateTime(consult.getCreatedAt());
            resultVO.setConsultId(consult.getId());
        }
        return CommonResponse.success(resultVO);
    }


    @Override
    public CureConsultVO selectCureByUcPatientIdUcDoctorId(Long ucPatientId, Long ucDoctorId, Integer consultStatus) {
        CureConsultVO resultVO = new CureConsultVO();
        CureConsult consult = this.getOne(
                Wrappers.<CureConsult>lambdaQuery()
                        .eq(CureConsult::getDoctorId, ucDoctorId)
                        .eq(CureConsult::getPatientId, ucPatientId)
                        .eq(CureConsult::getConsultStatus, consultStatus)
                        .eq(CureConsult::getDeleteFlag, 0)
                        .orderByDesc(CureConsult::getId)
                        .last("limit 1")
        );
        if (consult == null) {
            log.warn("问诊不存在");
            return null;
        }
        resultVO.setConsultId(consult.getId());
        return resultVO;
    }

    //新写接口避免影响老业务
    @Override
    public CureConsultVO selectCureByUcPatientIdUcDoctorIdV2(Long ucPatientId, Long ucDoctorId, Integer consultStatus) {
        CureConsultVO resultVO = new CureConsultVO();
        CureConsult consult = this.getOne(
                Wrappers.<CureConsult>lambdaQuery()
                        .eq(CureConsult::getDoctorId, ucDoctorId)
                        .eq(CureConsult::getPatientId, ucPatientId)
                        .eq(CureConsult::getConsultStatus, consultStatus)
                        .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                        .eq(CureConsult::getDeleteFlag, 0)
                        .last("limit 1")
        );
        if (consult == null) {
            log.warn("问诊不存在");
            return null;
        }
        BeanUtils.copyProperties(consult, resultVO);
        //置空，避免返回报错
        resultVO.setPrice(null);
        resultVO.setPriceV2(consult.getPrice());
        resultVO.setConsultId(consult.getId());
        return resultVO;
    }

    @Override
    public Boolean checkLastConsultByGroupId(String groupId) {
        CureConsult consult = this.getOne(
                Wrappers.<CureConsult>lambdaQuery()
                        .eq(CureConsult::getGroupId, groupId)
                        .orderByDesc(CureConsult::getId)
                        .eq(CureConsult::getDeleteFlag, 0)
                        .last("limit 1"));
        if (consult == null) {
            log.warn("问诊不存在");
            return Boolean.FALSE;
        }
        return consult.getConsultStatus().equals(CommonConsultStatusEnum.CONSULTING.getValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<SimpleCureConsultVO> startConsult(CureConsultDTO cureConsultDTO) {
        // 将环信id转成用户中心id
        Long patientId = UserUtil.getUcUserIdByEmUserId(cureConsultDTO.getPatientId());
        Long doctorId = UserUtil.getUcUserIdByEmUserId(cureConsultDTO.getDoctorId());
        cureConsultDTO.setPatientProfileId(checkPatientProfileId(cureConsultDTO.getPatientProfileId(), patientId));

        String groupId = cureConsultDTO.getGroupId();
        String doctorName = cureConsultDTO.getDoctorName();
        Integer consultType = cureConsultDTO.getConsultType();

        // 第一层防止重复提交key  5秒内自动释放
        String duplicateKey = RedisKeyGenerator.genConsultStartKeyDuplicate(doctorId, patientId);
        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(duplicateKey, "1", autoTimeoutSeconds, TimeUnit.SECONDS);
        if (isLocked == null || !isLocked) {
            log.error("当前存在正在处理的请求，请勿重复提交");
            return CommonResponse.fail("当前存在正在处理的请求，请勿重复提交");
        }

        // 校验
        StringBuilder sb = new StringBuilder();
        if (!checkBeforeDoctorStartConsult(doctorId, patientId, sb)) {
            return CommonResponse.fail(sb.toString());
        }
        try {
            Long consultId;
            //查询医患服务配置
            ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(freeConsultConfigId);
            DoctorStartConsultDTO doctorStartConsultDTO = DoctorStartConsultDTO.builder()
                    .patientProfileId(cureConsultDTO.getPatientProfileId())
                    .groupId(groupId)
                    .consultType(consultType)
                    .creatorType(BusinessConstant.CreatorType.DOCTOR)
                    .doctorId(doctorId)
                    .patientId(patientId)
                    .price(consultFeeConfigEntity.getCharge().intValue())
                    .times(consultFeeConfigEntity.getTimes())
                    .duration(consultFeeConfigEntity.getDuration())
                    .freeConfigId(consultFeeConfigEntity.getId())
                    .build();
            if (doctorStartConsultDTO.getPrice() == 0) {
                // 免费问诊，不生成问诊订单，直接开始问诊
                consultId = handleDoctorStartFree(doctorStartConsultDTO);
            } else {
                // 查询患者是否有可用的服务包
                Long availableId = iCureServicePackService.serviceIsAvailable(patientId, doctorId, null, CureServiceEnum.ONLINE_COMM);
                if (availableId > 0) {
                    // 付费问诊，使用服务包支付问诊
                    consultId = handleDoctorStartNotFreeConsultUseServicePack(availableId, doctorStartConsultDTO);
                } else {
                    // 付费问诊，生成问诊订单，给患者发送支付卡片消息
                    consultId = handleDoctorStartNotFreeConsult(doctorName, doctorStartConsultDTO);
                }
                effectiveScanCodeWorkOrderCheck(patientId, doctorId, AccountTypeEnum.DOCTOR.getValue());
            }
            //缓存付费问诊咨询次数信息
            String existKey = RedisKeyGenerator.genConsultKey(doctorId, patientId);
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_ORIGINAL_TIMES_KEY, consultFeeConfigEntity.getTimes());
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY, consultFeeConfigEntity.getTimes());
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_DURATION_KEY, consultFeeConfigEntity.getDuration());
            //服务日志记录
            try {
                CureConsult cureConsult = this.baseMapper.selectById(consultId);
                logService.pushOnlineInquiryLog(cureConsult);

                // 处理关闭智能体 复诊跟踪和复诊提醒
                aiHandler.doHandleCloseIntelligentFollowup(cureConsult.getDoctorId(), cureConsult.getPatientId());
            } catch (Exception e) {
                log.error("在线问诊服务日志记录失败", e);
            }
            return CommonResponse.success(SimpleCureConsultVO.builder().consultId(consultId).build());
        } finally {
            redisTemplate.delete(RedisKeyGenerator.genConsultDoctorStartKey(doctorId, patientId));
        }
    }

    private Long checkPatientProfileId(Long profileId, Long ucPatientId) {
        if (ucPatientId == null || ucPatientId <= 0) {
            log.warn("checkPatientProfileId 获取就诊人id时 ucPatientId为空, 直接返回0");
            if (profileId == null) {
                return 0L;
            }
            return profileId;
        }

        // 查询所有就诊人
        List<PatientProfileCommonVO> patientProfileCommonVOS = patientFeignPlus.listPatientProfileCommonBatch(new PatientProfileListCommonDTO().setUcPatientIds(Collections.singletonList(ucPatientId)));
        if (CollectionUtil.isEmpty(patientProfileCommonVOS)) {
            return 0L;
        }
        // 为空时 默认赋值本人就诊人
        if (profileId == null || profileId == 0) {
            List<Long> selfProfileIds = patientProfileCommonVOS.stream().filter(i -> i.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode()))
                    .map(PatientProfileCommonVO::getPatientProfileId).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(selfProfileIds)) {
                return selfProfileIds.get(0);
            }
        }

        // 否则校验是否存在即可
        List<Long> effectProfileIds = patientProfileCommonVOS.stream().filter(i -> i.getProfileStatus() == 0).map(PatientProfileCommonVO::getPatientProfileId).collect(Collectors.toList());
        AssertUtils.notTrue(!effectProfileIds.contains(profileId), "请选择正确的就诊人");
        return profileId;
    }

    private boolean checkBeforeDoctorStartConsult(Long doctorId, Long patientId, StringBuilder stringBuilder) {
        // 幂等处理
        String key = RedisKeyGenerator.genConsultStartKey(doctorId, patientId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            stringBuilder.append("正在处理中，请勿频繁操作");
            return false;
        }

        try {
            // 查询未关闭的问诊，存在则返回对应错误提示语
            List<CureConsult> list = this.getUnclosedConsult(doctorId, patientId, ConsultTypeEnum.IMAGE_TEXT.getValue());
            CureConsult consult = consultDataHandler.repairErrorConsultData(list);
            if (ObjectUtil.isNotNull(consult)) {
                String failMsg = getDoctorStartFailMsg(consult);
                stringBuilder.append(failMsg);
                return false;
            }
        } finally {
            redisTemplate.delete(key);
        }
        return true;
    }

    private Long handleDoctorStartFree(DoctorStartConsultDTO doctorStartConsultDTO) {
        String groupId = doctorStartConsultDTO.getGroupId();
        Long doctorId = doctorStartConsultDTO.getDoctorId();
        Long patientId = doctorStartConsultDTO.getPatientId();

        // 保存问诊记录
        if (SPECIAL_FREE_CONSULT_SOURCE_LIST.contains(doctorStartConsultDTO.getConsultSource())) {
            doctorStartConsultDTO.setCreatorType(BusinessConstant.CreatorType.DOCTOR);
            doctorStartConsultDTO.setConsultStatus(BusinessConstant.ConsultStatus.FINISHED);
        } else {
            doctorStartConsultDTO.setConsultStatus(BusinessConstant.ConsultStatus.CONSULTING);
        }
        // 免费问诊：开始时间就是问诊创建的时间；付费问诊(不使用服务包)：开始时间是支付成功后的时间
        doctorStartConsultDTO.setStartTime(new Date());
        Long consultId = saveConsultToDb(doctorStartConsultDTO);
        // 医生发起问诊埋点
        //拿到刚保存的问诊单
        CureConsult cureConsult = this.getByConsultId(consultId);
        List<String> list = getRoleNameById(doctorId, patientId);
        //拼接语句，格式为某某医生向某某患者发起问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
        String eventDetail = String.format("%s医生向%s患者发起问诊", list.get(0), list.get(1));
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.DOCTOR, EventTraceConstant.CONSULT_TRACE_TYPE_START);
        //患者接受问诊埋点
        //拼接语句，格式为某某患者接受某某医生发起问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
        String eventDetailAccept = String.format("%s患者接受%s医生发起问诊", list.get(1), list.get(0));
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetailAccept, BusinessConstant.CreatorType.PATIENT, EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT);

        //问诊次数+1
        increaseConsultTimes(doctorId, patientId);

        if (!SPECIAL_FREE_CONSULT_SOURCE_LIST.contains(doctorStartConsultDTO.getConsultSource())) {
            // 医生助手da工单：问诊开始后，医生1h内未开处方
            doctorAssistantMqHandler.consultHaveStartedBut1hNotKaifang(doctorId, patientId, consultId, groupId);

            // 解除患者禁言
            log.info("startConsult调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
            CommonResponse<Void> commonResponse = imServiceApi.unblockUserSendMsgToGroup(patientId, groupId);
            log.info("startConsult调用im服务解除禁言，返回值：[{}]", commonResponse);

            // 发送问诊开始消息
            String content = PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-start");
            SystemMessage systemMessage = SystemMessage.builder().content(content).build();
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(systemMessage);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.START_CONSULT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.CONSULT_START.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.START_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);

            //24h自动关闭问诊mq消息
            ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
            consultCureMqMsg.setConsultId(consultId);
            //mqMessageHandler.sendDelayMsg(_24hAutoCloseConsultTopic, null, mqDelayLevelProperties.getConsultAutoFinished(), consultCureMqMsg);
            /**
             * 关闭问诊延迟消息(延迟时间非固定,依赖问诊配置)
             */
            mqMessageHandler.sendSelfDefineDelayMsg(_24hAutoCloseConsultTopic, null, doctorStartConsultDTO.getDuration() * 60, consultCureMqMsg);

            // 保存问诊信息到redis
            saveConsultToRedis(consultId, doctorStartConsultDTO);
        }

        // 医生助手da工单：作废上次免费拒诊工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartFreeConsult(doctorId, patientId, consultId, groupId);

        effectiveScanCodeWorkOrderCheck(patientId, doctorId, AccountTypeEnum.DOCTOR.getValue());

        // 发生卡片消息 就诊人
        consultHandler.sendImCardPatientProfileMediaConsultation(cureConsult);
        return consultId;
    }

    private Long handleDoctorStartNotFreeConsult(String doctorName, DoctorStartConsultDTO doctorStartConsultDTO) {
        String groupId = doctorStartConsultDTO.getGroupId();
        Long doctorId = doctorStartConsultDTO.getDoctorId();
        Long patientId = doctorStartConsultDTO.getPatientId();

        // 保存问诊记录
        doctorStartConsultDTO.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_CONSULTED);
        Long consultId = saveConsultToDb(doctorStartConsultDTO);
        //医生发起问诊埋点
        // build问诊单
        CureConsult cureConsult = this.getByConsultId(consultId);
        List<String> list = getRoleNameById(doctorId, patientId);
        //拼接语句，格式为某某医生向某某患者发起问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
        String eventDetail = String.format("%s医生向%s患者发起问诊", list.get(0), list.get(1));
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.DOCTOR, EventTraceConstant.CONSULT_TRACE_TYPE_START);

        // 发送24h延时消息：如果患者24小时未支付，则更新问诊状态为【自动取消】；如果已经生成问诊订单，同时更新问诊订单状态为【已取消】
        ConsultCureMqMsg consultCureMqMsg = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendDelayMsg(_24hPatientNoPaidTopic, null, mqDelayLevelProperties.getPatientNotPay24h(), consultCureMqMsg);

        // 患者禁言
        log.info("startConsult调用im服务禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
        CommonResponse<Void> voidCommonResponse = imServiceApi.blockUserSendMsgToGroup(patientId, groupId);
        log.info("startConsult调用im服务禁言，返回值：[{}]", voidCommonResponse);

        // 向患者发送支付卡片消息
        String payInfo = PropertiesHolderUtils.getPropertyFromImMsg("msg.pay-info");
        PayInfoMessage payInfoMessage = PayInfoMessage.builder()
                .consultId(String.valueOf(consultId))
                .consultType(doctorStartConsultDTO.getConsultType())
                .doctorId(doctorId)
                .doctorName(doctorName)
                .price(doctorStartConsultDTO.getPrice())
                .canceled(BusinessConstant.ConsultPayInfoCanceled.CAN_CANCELED)
                .remark(payInfo)
                .build();
        imMessageHandler.sendMessageAndExtWithGroupId(UserTypeEnum.DOCTOR, String.valueOf(doctorId), groupId, MsgTypeEnum.PAYMENT_NOTICE.getBusinessType(), payInfoMessage, ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT);

        // 医生助手da工单：作废上次付费拒诊工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartNotFreeConsult(doctorId, patientId, consultId, groupId);

        // 保存问诊信息到redis
        saveConsultToRedis(consultId, doctorStartConsultDTO);

        return consultId;
    }

    private Long handleDoctorStartNotFreeConsultUseServicePack(Long availableId, DoctorStartConsultDTO doctorStartConsultDTO) {
        String groupId = doctorStartConsultDTO.getGroupId();
        Long doctorId = doctorStartConsultDTO.getDoctorId();
        Long patientId = doctorStartConsultDTO.getPatientId();

        // 保存问诊记录
        doctorStartConsultDTO.setConsultStatus(BusinessConstant.ConsultStatus.CONSULTING);
        // 免费问诊：开始时间就是问诊创建的时间；付费问诊(不使用服务包)：开始时间是支付成功后的时间
        doctorStartConsultDTO.setStartTime(new Date());
        Long consultId = saveConsultToDb(doctorStartConsultDTO);

        // 保存服务包使用记录
        iCureServicePackService.saveServiceUsageRecord(consultId, availableId, CureServiceEnum.ONLINE_COMM);

        // 生成问诊订单
        createConsultOrder(patientId, consultId, doctorStartConsultDTO.getPrice());

        //24h自动关闭问诊mq消息
        ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
        consultCureMqMsg.setConsultId(consultId);
        //mqMessageHandler.sendDelayMsg(_24hAutoCloseConsultTopic, null, mqDelayLevelProperties.getConsultAutoFinished(), consultCureMqMsg);
        /**
         * 关闭问诊延迟消息(延迟时间非固定,依赖问诊配置)
         */
        mqMessageHandler.sendSelfDefineDelayMsg(_24hAutoCloseConsultTopic, null, doctorStartConsultDTO.getDuration() * 60, consultCureMqMsg);

        // 医生助手da工单：问诊开始后，医生1h内未开处方
        doctorAssistantMqHandler.consultHaveStartedBut1hNotKaifang(doctorId, patientId, consultId, groupId);

        // 解除患者禁言
        log.info("startConsult调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
        CommonResponse<Void> commonResponse = imServiceApi.unblockUserSendMsgToGroup(patientId, groupId);
        log.info("startConsult调用im服务解除禁言，返回值：[{}]", commonResponse);

        //问诊次数+1
        increaseConsultTimes(doctorId, patientId);

        // 发送问诊开始消息
        String content = PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-start");
        SystemMessage useService = SystemMessage.builder()
                .content(content)
                // 用来区分使用服务包付费情况，客户段根据这个字段显示不同的文案
                .msgTypeDesc(BusinessConstant.USE_SERVICE_PACK)
                .build();
        imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.CONSULT_START.getBusinessType(), useService);

        // 医生助手da工单：作废上次付费拒诊工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartNotFreeConsult(doctorId, patientId, consultId, groupId);

        // 保存问诊信息到redis
        saveConsultToRedis(consultId, doctorStartConsultDTO);
        return consultId;
    }

    private void createConsultOrder(Long patientId, Long consultId, Integer price) {
        CureConsultOrder consultOrder = new CureConsultOrder();
        consultOrder.setConsultId(consultId);
        consultOrder.setPayStatus(BusinessConstant.PayStatus.SUCCEED);
        consultOrder.setPayTime(new Date());
        consultOrder.setPayWay(BusinessConstant.PayWay.SERVICE_PACK);
        ResponseVO<Map<String, String>> orderSnResponseVO = payFeign.getOrderSn(BusiConstant.MESSAGE_CONSULT_ORDERSN);
        if (orderSnResponseVO.getCode() != 0) {
            log.error("发起问诊时，使用服务包支付，生成订单号失败");
            throw new BusinessException("生成订单号失败");
        }
        String orderSn = orderSnResponseVO.getData().get(0).get("orderSn");
        consultOrder.setOrderNo(orderSn);
        consultOrder.setShouldPayAmount(price);
        consultOrder.setDiscountAmount(price);
        consultOrder.setCreatedBy(patientId);
        consultOrder.setChangedBy(patientId);
        cureConsultOrderService.save(consultOrder);
    }

    private Long saveConsultToDb(DoctorStartConsultDTO doctorStartConsultDTO) {
        Long ucDoctorId = doctorStartConsultDTO.getDoctorId();
        Long ucPatientId = doctorStartConsultDTO.getPatientId();

        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Ensure.that(doctorVO).isNotNull().orThrowBusinessException("未查询到医生信息");
        Result<Long> patientIdResult = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
        Long patientId = Optional.ofNullable(patientIdResult).map(Result::getData).orElseThrow(() -> new BusinessException("未查询到患者信息"));

        CureConsult cureConsult = new CureConsult();
        cureConsult.setPatientProfileId(doctorStartConsultDTO.getPatientProfileId());
        cureConsult.setGroupId(doctorStartConsultDTO.getGroupId());
        cureConsult.setConsultType(doctorStartConsultDTO.getConsultType());
        cureConsult.setCreatorType(doctorStartConsultDTO.getCreatorType());
        cureConsult.setDoctorId(ucDoctorId);
        cureConsult.setPatientId(ucPatientId);
        cureConsult.setPrice(doctorStartConsultDTO.getPrice());
        cureConsult.setCreatedBy(ucDoctorId);
        cureConsult.setChangedBy(ucDoctorId);

        cureConsult.setOriginalTimes(doctorStartConsultDTO.getTimes());
        cureConsult.setRemainTimes(doctorStartConsultDTO.getTimes());
        cureConsult.setDuration(doctorStartConsultDTO.getDuration());
        cureConsult.setFreeConfigId(doctorStartConsultDTO.getFreeConfigId());

        cureConsult.setFree(doctorStartConsultDTO.getPrice() > 0 ? 1 : 0);
        cureConsult.setConsultStatus(doctorStartConsultDTO.getConsultStatus());
        cureConsult.setStartTime(doctorStartConsultDTO.getStartTime());

        cureConsult.setOldPatientId(patientId);
        cureConsult.setAgencyId(doctorVO.getAgencyId());
        cureConsult.setConsultSource(doctorStartConsultDTO.getConsultSource());
        if (SPECIAL_FREE_CONSULT_SOURCE_LIST.contains(doctorStartConsultDTO.getConsultSource())) {
            cureConsult.setEndTime(doctorStartConsultDTO.getStartTime());
        }
        this.saveAndSendWorkOrder(cureConsult);
        // 发送失效复诊提醒MQ
        doctorAssistantMqHandler.sendReminderInvalidEvent(cureConsult.getPatientId(), cureConsult.getDoctorId(), 1);
        return cureConsult.getId();
    }

    /**
     * 发起问诊
     * 发送复诊提醒完成事件
     *
     * @param cureConsult
     */
    private void saveAndSendWorkOrder(CureConsult cureConsult) {
        this.save(cureConsult);
        try {
            BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
            bizCompleteWorkOrderMqMsg.setEventName("bizCompleteEvent");
            //WorkOrderBusinessType # REMINDER(6, "复诊提醒工单")
            bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(6);
            //WorkOrderType # BD_REPLY(1001, "回复工单", 1001, "医助系统工单ID")
            bizCompleteWorkOrderMqMsg.setWorkOrderType(1001);
            bizCompleteWorkOrderMqMsg.setCompleteType(CommonCompleteWorkOrderMqMsg.REMINDER_BC_COMPLETE_TYPE_$_CREATE_CURE);
            bizCompleteWorkOrderMqMsg.setUcPatientId(cureConsult.getPatientId());
            bizCompleteWorkOrderMqMsg.setUcDoctorId(cureConsult.getDoctorId());
            mqMessageHandler.sendMsg(doctorAssistantTopic, workOrderBizCompleteTag, bizCompleteWorkOrderMqMsg);
        } catch (Exception e) {
            log.info("发起问诊发送完成复诊提醒工单失败!cureConsultId{}", cureConsult.getId());
            e.printStackTrace();
        }
    }

    private void saveConsultToRedis(Long consultId, DoctorStartConsultDTO doctorStartConsultDTO) {
        Consult redisConsult = new Consult();
        redisConsult.setConsultId(consultId);
        redisConsult.setCreatorType(doctorStartConsultDTO.getCreatorType());
        redisConsult.setConsultType(doctorStartConsultDTO.getConsultType());
        redisConsult.setConsultPrice(doctorStartConsultDTO.getPrice());
        Integer consultStatus = doctorStartConsultDTO.getConsultStatus();
        redisConsult.setConsultStatus(consultStatus);
        if (Objects.equals(consultStatus, BusinessConstant.ConsultStatus.CONSULTING)) {
            redisConsult.setConsultTimeStamp(System.currentTimeMillis());
        }

        String existKey = RedisKeyGenerator.genConsultKey(doctorStartConsultDTO.getDoctorId(), doctorStartConsultDTO.getPatientId());
        redisTemplate.opsForHash().putAll(existKey, JacksonUtils.beanToMap(redisConsult));
        redisTemplate.expire(existKey, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
        log.info("医生发起问诊保存问诊信息到redis, redisKey:{}, value:{}", existKey, redisConsult);
    }

    @Override
    public CommonResponse doctorCloseConsult(Long consultId) {
        String key = RedisConstant.getDoctorCloseConsultKey(consultId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("doctorCloseConsult:频繁请求");
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }

        try {
            consultHandler.closeConsult(consultId, CloseConsultConditionEnum.DOCTOR_FINISHED);
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse doctorCancelConsult(Long consultId) {
        String key = RedisConstant.getDoctorCancelConsultKey(consultId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("doctorCancelConsult:频繁请求");
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }
        try {
            consultHandler.closeConsult(consultId, CloseConsultConditionEnum.DOCTOR_CANCELED);
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse patientCancelConsult(Long consultId, String orderSn) {
        String key = RedisConstant.getDoctorCancelConsultKey(consultId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("patientCancelConsult:频繁请求");
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }
        try {
            CureConsult cureConsult = this.getByConsultId(consultId);
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                if (StrUtil.isNotEmpty(orderSn) && Lists.newArrayList(BusinessConstant.ConsultStatus.TO_BE_ACCEPTED, BusinessConstant.ConsultStatus.CONSULTING).contains(cureConsult.getConsultStatus())) {
                    //仅仅取消订单
                    CureConsultOrder consultOrder = cureConsultOrderService.getOne(new LambdaQueryWrapper<CureConsultOrder>()
                            .eq(CureConsultOrder::getOrderNo, orderSn)
                            .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.TO_BE_PAID));
                    if (Objects.nonNull(consultOrder)) {
                        consultOrder.setPayStatus(BusinessConstant.PayStatus.CANCELED);
                        cureConsultOrderService.updateById(consultOrder);
                    }
                } else {
                    consultHandler.closeConsult(consultId, CloseConsultConditionEnum.PATIENT_CANCELED);
                }
            } else {
                consultHandler.closeConsult(consultId, CloseConsultConditionEnum.PATIENT_CANCELED);
            }
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse<ConsultInfoVO> getConsultInfo(Long doctorId, Long patientId) {
        ConsultInfoVO consultInfoVO = new ConsultInfoVO();
        Wrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, doctorId)
                .eq(CureConsult::getPatientId, patientId)
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING)
                .orderByDesc(CureConsult::getId);
        List<CureConsult> consults = this.list(wrapper);
        Long leftMillisecond = 0L;
        Long consultId = null;
        if (!CollectionUtils.isEmpty(consults)) {
            //取最近的一条
            CureConsult consult = consults.get(0);
            long afterTimeStamp = consult.getStartTime().getTime() + (consult.getDuration() * 60 * 1000);
            leftMillisecond = afterTimeStamp - System.currentTimeMillis();
            consultId = consult.getId();

            if (consults.size() > 1) {
                log.error("查询正在进行的问诊发现有多条,doctorId:[{}],patientId:[{}],consults:[{}]", doctorId, patientId, consults);
                ExecutorService executorService = Executors.newSingleThreadExecutor();
                Long finalConsultId = consultId;
                List<Long> dirtyIds = consults.stream()
                        .filter(cureConsult -> !finalConsultId.equals(cureConsult.getId()))
                        .map(CureConsult::getId).collect(Collectors.toList());
                executorService.execute(new ClearDirtyConsultWorker(dirtyIds));
                executorService.shutdown();
            }
        }
        consultInfoVO.setConsultId(consultId);
        consultInfoVO.setLeftMillisecond(leftMillisecond);
        return CommonResponse.success(consultInfoVO);
    }

    @Override
    public CommonResponse<List<PatientDoctorConsultInfoVO>> getConsultInfoByDoctorAndPatient(Long patientId, List<Long> doctorIds) {
        log.info("患者获取医生的问诊状态和诊费，入参：patientId:[{}],doctorIds:[{}]", patientId, doctorIds);
        if (CollectionUtils.isEmpty(doctorIds) || patientId == null) {
            return CommonResponse.fail("参数不能为null");
        }
        // 1、查询ucId,获取图文咨询费配置，这里的id都是ucId,坑啊
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucPatientId(patientId)
                .ucDoctorIds(Sets.newHashSet(doctorIds))
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                .build();
        Map<Long, CureConsultFeeResponse> ucDoctorIdFeeConfigMap = consultFeeConfigFacade.queryConsultFeeConfigByUcPatientIdFindOne(cureChargeFeeRequest).stream().collect(Collectors.toMap(CureConsultFeeResponse::getUcDoctorId, dto -> dto, (v1, v2) -> v1));
        // 2.获取配置
        List<PatientDoctorConsultInfoVO> consultInfoVOList = doctorIds.stream().map(ucDoctorId -> {
            CureConsultFeeResponse cureConsultFeeResponse = ucDoctorIdFeeConfigMap.get(ucDoctorId);
            if (Objects.nonNull(cureConsultFeeResponse)) {
                PatientDoctorConsultInfoVO resultVO = new PatientDoctorConsultInfoVO();
                resultVO.setPatientId(patientId);
                resultVO.setDoctorId(ucDoctorId);
                resultVO.setCharge(cureConsultFeeResponse.getCharge().intValue());
                resultVO.setConsultFeeConfigId(cureConsultFeeResponse.getConsultFeeConfigId());
                return resultVO;
            } else {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(consultInfoVOList)) {
            return CommonResponse.fail("未获取到医患图文咨询配置信息");
        }
        // 3.查询是否正在问诊
        Wrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getPatientId, patientId)
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING)
                .in(CureConsult::getDoctorId, doctorIds);
        List<CureConsult> cureConsults = getBaseMapper().selectList(queryWrapper);
        Map<Long, CureConsult> consultMap = cureConsults.stream().collect(Collectors.toMap(CureConsult::getDoctorId, n -> n, (v1, v2) -> v2));

        List<PatientDoctorConsultInfoVO> resultList = consultInfoVOList.stream().map(patientDoctorConsultInfoVO -> {
            patientDoctorConsultInfoVO.setConsulting(consultMap.containsKey(patientDoctorConsultInfoVO.getDoctorId()));
            return patientDoctorConsultInfoVO;
        }).collect(Collectors.toList());

        CommonResponse<List<PatientDoctorConsultInfoVO>> response = CommonResponse.success(resultList);
        log.info("患者获取医生的问诊状态和诊费，出参：[{}]", response);
        return response;
    }

    @Override
    public CommonResponse<DoctorPatientConsultInfoVO> countConsultByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        CommonResponse<DoctorPatientConsultInfoVO> result = CommonResponse.success();
        DoctorPatientConsultInfoVO doctorPatientConsultInfo = new DoctorPatientConsultInfoVO();
        doctorPatientConsultInfo.setDoctorId(doctorId);
        doctorPatientConsultInfo.setPatientId(patientId);

        // 根据医生旧id获取医生用户中心id
        BusinessUserIdDTO build = BusinessUserIdDTO.builder()
                .doctorId(doctorId)
                .patientId(patientId)
                .build();
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(build);
        if (!ucUserIdVOResult.isSuccess()) {
            throw new BusinessException("获取医生用户中心id失败");
        }
        UcUserIdVO ucUserIdVO = ucUserIdVOResult.getData();
        Long ucDoctorId = ucUserIdVO.getUcDoctorId();
        Long ucPatientId = ucUserIdVO.getUcPatientId();

        Date lastConsultTime = null;
        // 查询最近一次问诊
        LambdaQueryWrapper<CureConsult> lastConsultWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                .orderByDesc(CureConsult::getStartTime)
                .in(CureConsult::getConsultStatus, Arrays.asList(BusinessConstant.ConsultStatus.CONSULTING,
                        BusinessConstant.ConsultStatus.FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED))
                .last("limit 1");
        List<CureConsult> cureConsults = this.list(lastConsultWrapper);
        if (!CollectionUtils.isEmpty(cureConsults)) {
            lastConsultTime = cureConsults.get(0).getStartTime();
        }

        String consultTimesKey = RedisConstant.getConsultTimesKey(ucDoctorId, ucPatientId);
        if (redisTemplate.hasKey(consultTimesKey)) {
            Integer redisCount = (Integer) redisTemplate.opsForValue().get(consultTimesKey);
            doctorPatientConsultInfo.setConsultTimes(redisCount);
        } else {
            int dbCount = getConsultTimesByDoctorIdAndPatientId(ucDoctorId, ucPatientId);
            redisTemplate.opsForValue().set(consultTimesKey, dbCount, 1, TimeUnit.DAYS);
            doctorPatientConsultInfo.setConsultTimes(dbCount);
        }
        doctorPatientConsultInfo.setLastConsultTime(lastConsultTime);
        result.setData(doctorPatientConsultInfo);
        return result;
    }

    @Override
    public Integer getConsultTimesByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, doctorId)
                .eq(CureConsult::getPatientId, patientId)
                .in(CureConsult::getConsultStatus, Arrays.asList(BusinessConstant.ConsultStatus.FINISHED,
                        BusinessConstant.ConsultStatus.CONSULTING,
                        BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED));
        return this.count(queryWrapper);
    }

    /**
     * 获取指定时间n小时后的时间戳
     *
     * @param date
     * @param hour
     * @return
     */
    private static Long getTimestamp(Date date, int hour) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR_OF_DAY, hour);
        return cal.getTimeInMillis();
    }

    /**
     * 获取指定时间n分钟后的分钟后的时间戳
     *
     * @param date   基准时间
     * @param minute 需要增加的分钟数（正数为之后，负数为之前）
     * @return 计算后的毫秒级时间戳
     */
    private static Long getTimestampAsMinute(Date date, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MINUTE, minute);
        return cal.getTimeInMillis();
    }

    /**
     * 问诊次数+1
     *
     * @param doctorId
     * @param patientId
     */
    @Override
    public void increaseConsultTimes(Long doctorId, Long patientId) {
        String consultTimesKey = RedisConstant.getConsultTimesKey(doctorId, patientId);
        if (redisTemplate.hasKey(consultTimesKey)) {
            redisTemplate.opsForValue().increment(consultTimesKey);
        } else {
            int dbCount = getConsultTimesByDoctorIdAndPatientId(doctorId, patientId);
            redisTemplate.opsForValue().set(consultTimesKey, dbCount, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
        }
    }

    @Override
    public CommonResponse<List<DoctorPatientConsultInfoVO>> batchCountConsultByDoctorIdAndPatientId(List<DoctorPatientConsultInfoVO> params) {
        log.info("医生服务批量获取患者的问诊次数，入参个数：[{}]", params == null ? 0 : params.size());
        if (CollectionUtils.isEmpty(params)) {
            return CommonResponse.fail("参数不能为空");
        }
        Long doctorId = params.get(0).getDoctorId();
        // 根据医生旧id获取医生用户中心id
        BusinessUserIdDTO build = BusinessUserIdDTO.builder().doctorId(doctorId).build();
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(build);
        if (!ucUserIdVOResult.isSuccess()) {
            throw new BusinessException("获取医生用户中心id失败");
        }
        UcUserIdVO ucUserIdVO = ucUserIdVOResult.getData();
        Long ucDoctorId = ucUserIdVO.getUcDoctorId();

        List<Long> patientIds = params.stream().map(DoctorPatientConsultInfoVO::getPatientId).collect(Collectors.toList());
        Result<List<PatientIdVO>> PatientIdVOResult = patientFacade.selectUcPatientIdsByPatientIds(patientIds);
        if (!PatientIdVOResult.isSuccess()) {
            return CommonResponse.fail("批量获取患者用户中心id失败");
        }
        List<PatientIdVO> patientIdVOS = PatientIdVOResult.getData();
        if (CollectionUtils.isEmpty(patientIdVOS)) {
            return CommonResponse.fail("批量获取患者用户中心id为空");
        }
        List<PatientCureInfoVO> patientCureInfoVOS = cureConsultMapper.getPatientCureInfoByDoctorId(ucDoctorId);
        if (CollectionUtils.isEmpty(patientCureInfoVOS)) {
            return CommonResponse.success(new ArrayList<>());
        }
        Map<Long, PatientCureInfoVO> statisticsMap = patientCureInfoVOS.stream()
                .collect(Collectors.toMap(PatientCureInfoVO::getUcPatientId, Function.identity()));

        List<DoctorPatientConsultInfoVO> resultList = new ArrayList<>();
        for (PatientIdVO patientIdVO : patientIdVOS) {
            DoctorPatientConsultInfoVO resultVO = new DoctorPatientConsultInfoVO();
            resultVO.setDoctorId(doctorId);
            resultVO.setPatientId(patientIdVO.getPatientId());

            PatientCureInfoVO patientCureInfoVO = statisticsMap.get(patientIdVO.getUcPatientId());
            if (patientCureInfoVO != null) {
                resultVO.setLastConsultTime(patientCureInfoVO.getLastConsultTime());
                resultVO.setConsultTimes(patientCureInfoVO.getConsultTimes());
            }
            resultList.add(resultVO);
        }
        return CommonResponse.success(resultList);
    }

    @Override
    public CommonResponse<List<DoctorPatientConsultInfoVO>> batchGetDoctorPatientConsultInfo(List<DoctorPatientConsultInfoVO> params) {
        if (CollectionUtils.isEmpty(params)) {
            return CommonResponse.fail("参数不能为空");
        }
        Set<Long> doctorIds = params.stream().map(DoctorPatientConsultInfoVO::getDoctorId).collect(Collectors.toSet());
        List<Long> doctorIdslist = new ArrayList<>(doctorIds);
        Result<List<DoctorVO>> doctorResult = doctorFacade.selectByIds(doctorIdslist);
        // 根据医生旧id获取医生用户中心id
        if (!doctorResult.isSuccess()) {
            return CommonResponse.fail("获取医生用户中心id失败");
        }
        List<DoctorVO> doctorIdVOS = doctorResult.getData();
        if (CollectionUtils.isEmpty(doctorIdVOS)) {
            return CommonResponse.fail("批量获取医生用户中心id为空");
        }
        Map<Long, Long> doctorIdMap = doctorIdVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, DoctorVO::getId));
        List<Long> patientIds = params.stream().map(DoctorPatientConsultInfoVO::getPatientId).collect(Collectors.toList());
        Result<List<PatientIdVO>> patientIdVOResult = patientFacade.selectUcPatientIdsByPatientIds(patientIds);
        if (!patientIdVOResult.isSuccess()) {
            return CommonResponse.fail("批量获取患者用户中心id失败");
        }
        List<PatientIdVO> patientIdVOS = patientIdVOResult.getData();
        if (CollectionUtils.isEmpty(patientIdVOS)) {
            return CommonResponse.fail("批量获取患者用户中心id为空");
        }

        List<Long> ucDoctorIds = doctorIdVOS.stream().map(DoctorVO::getUcUserId).collect(Collectors.toList());
        List<PatientCureInfoVO> patientCureInfoVOS = cureConsultMapper.batchGetPatientCureInfoByDoctorIds(ucDoctorIds);
        if (CollectionUtils.isEmpty(patientCureInfoVOS)) {
            return CommonResponse.success(new ArrayList<>());
        }
        Map<Long, PatientIdVO> ucIdMap = patientIdVOS.stream()
                .filter(patientIdVO -> patientIdVO.getUcPatientId() != 0)
                .collect(Collectors.toMap(PatientIdVO::getUcPatientId, Function.identity(), (v1, v2) -> AgencyEnum.isTongLu(v1.getAgencyId()) ? v1 : v2));


        List<DoctorPatientConsultInfoVO> vos = patientCureInfoVOS.stream().map(patientCureInfoVO -> {
            DoctorPatientConsultInfoVO resultVO = new DoctorPatientConsultInfoVO();
            resultVO.setDoctorId(doctorIdMap.get(patientCureInfoVO.getUcDoctorId()));
            resultVO.setLastConsultTime(patientCureInfoVO.getLastConsultTime());
            resultVO.setConsultTimes(patientCureInfoVO.getConsultTimes());
            PatientIdVO patientIdVO = ucIdMap.get(patientCureInfoVO.getUcPatientId());
            if (patientIdVO != null) {
                resultVO.setPatientId(patientIdVO.getPatientId());
            }
            return resultVO;
        }).collect(Collectors.toList());
        return CommonResponse.success(vos);
    }

    private class ClearDirtyConsultWorker implements Runnable {

        private List<Long> consultIds;

        public ClearDirtyConsultWorker(List<Long> consultIds) {
            this.consultIds = consultIds;
        }

        @Override
        public void run() {
            log.info("start handleDirtyConsult,consultIds:[{}]", consultIds);
            List<Long> failArray = new ArrayList<>();
            for (Long consultId : consultIds) {
                LambdaUpdateWrapper<CureConsult> updateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                        .eq(CureConsult::getId, consultId)
                        .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.FINISHED)
                        .set(CureConsult::getChangedBy, 444444L)
                        .set(CureConsult::getChangedAt, new Date());
                boolean update = CureConsultServiceImpl.this.update(updateWrapper);
                if (!update) {
                    failArray.add(consultId);
                }
            }
            log.info("handleDirtyConsult,共[{}]个，失败[{}]个，失败的问诊id：[{}]", consultIds.size(), failArray.size(), failArray);
        }
    }

    /**
     * 医生接诊，问诊开始
     * #更新问诊状态为【问诊中】
     * #发送1小时、23小时、24小时mq延时消息
     * #问诊次数+1
     * #更新redis问诊状态
     * #解除患者禁言
     * #发送默认量表
     *
     * @param consultId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/12/22 19:39
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> doctorAcceptConsult(Long consultId) {
        String key = RedisConstant.getDoctorAcceptConsultKey(consultId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("doctorAcceptConsult:频繁请求");
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }

        try {
            CureConsult consult = this.getById(consultId);
            if (consult == null) {
                return CommonResponse.fail("问诊不存在");
            }

            Long doctorId = consult.getDoctorId();
            Long patientId = consult.getPatientId();
            Integer consultStatus = consult.getConsultStatus();
            if (BusinessConstant.ConsultStatus.TO_BE_ACCEPTED != consultStatus) {
                if (consultStatus == BusinessConstant.ConsultStatus.CONSULTING) {
                    log.warn("doctorAcceptConsult,已接诊，请勿重复操作，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
                    return CommonResponse.fail("已接诊，请勿重复操作");
                }
                log.error("doctorAcceptConsult,问诊状态异常，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
                return CommonResponse.fail("问诊状态异常");
            }

            /**
             * 更新问诊状态为【问诊中】和问诊开始/结束时间
             */
            //问诊时长
            Long duration = Objects.nonNull(consult.getDuration()) && consult.getDuration() > 0L ? consult.getDuration() : 24 * 60;
            Date now = new Date();
            Wrapper<CureConsult> updateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                    .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING)
                    .set(CureConsult::getStartTime, now)
                    .set(CureConsult::getEndTime, new Date(now.getTime() + duration * 60 * 1000))
                    .eq(CureConsult::getId, consultId)
                    .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
            boolean update = this.update(updateWrapper);
            if (!update) {
                log.error("doctorAcceptConsult,更新失败，查询不到待问诊的数据，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
                return CommonResponse.fail("问诊状态异常");
            }
            // 医生接诊埋点
            // build问诊单
            CureConsult cureConsultContent = this.getByConsultId(consultId);
            List<String> list = getRoleNameById(doctorId, patientId);
            String eventDetail;
            //拼接语句，格式为某某医生接受某某患者发起的问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
            if (!Objects.equals(cureConsultContent.getCreatorType(), BusinessConstant.CreatorType.DOCTOR_ASSISTANT)) {
                eventDetail = String.format("%s医生接受%s患者发起的问诊", list.get(0), list.get(1));
            } else {
                Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(cureConsultContent.getDoctorAssistantId());
                AssertUtils.notTrue(((!daDoctorAssistantVOResult.isSuccess()) || Objects.isNull(daDoctorAssistantVOResult.getData())), "找不到该医助");
                eventDetail = String.format("%s医生接受%s医助发起的问诊", list.get(0), daDoctorAssistantVOResult.getData().getRealName());
            }
            consultHandler.handleConsultRecordTrace(cureConsultContent, eventDetail, BusinessConstant.CreatorType.DOCTOR, EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT);
            /**
             * 发送接诊消息
             */
            String groupId = consult.getGroupId();
            sendAcceptConsultSystemMsgToGroup(doctorId, patientId, groupId);

            /**
             * 发送延时mq消息
             */
            ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
            consultCureMqMsg.setConsultId(consultId);
            // 医生1小时未响应患者
            mqMessageHandler.sendDelayMsg(doctorAccept1hNoReply, null, mqDelayLevelProperties.getDoctorNotReply1h(), consultCureMqMsg);
            // 24h自动关闭问诊mq消息
            //mqMessageHandler.sendDelayMsg(_24hAutoCloseConsultTopic, null, mqDelayLevelProperties.getConsultAutoFinished(), consultCureMqMsg);
            /**
             * 关闭问诊延迟消息(延迟时间非固定,依赖问诊配置)
             */
            mqMessageHandler.sendSelfDefineDelayMsg(_24hAutoCloseConsultTopic, null, duration * 60, consultCureMqMsg);

            /**
             * 问诊次数+1
             */
            increaseConsultTimes(doctorId, patientId);

            /**
             * 给患者发送短信
             */
            smsMqHandler.doctorAcceptConsultToPatient(doctorId, patientId, consultId);
            /**
             * 医生助手da工单：问诊开始后，医生1h内未开处方
             */
            doctorAssistantMqHandler.consultHaveStartedBut1hNotKaifang(doctorId, patientId, consultId, groupId);
            /**
             * 医生助手da工单：医生1小时未接诊【作废工单】
             */
            if (consult.getFree() == BusinessConstant.IsFree.FREE) {
                doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
            } else {
                doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultForPatientPaidConsult(doctorId, patientId, consultId, groupId);
            }
            //关闭【医生待接诊】代办
            doctorAssistantMqHandler.closeDoctorAcceptConsultBacklog(consultId);
            doctorAssistantMqHandler.sendToBeReceivedInvalidEvent(doctorId, patientId, WorkOrderConstant.AutoCompleteReason.RECEIVED_DOCTOR_ACCEPT);
            //完成待接诊工单
            doctorAssistantMqHandler.sendToBeReceivedCompleteEvent(doctorId, patientId, "医生接诊,工单完成", null);

            //完成工单、待办
            if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue()) || ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                doctorAssistantMqHandler.completePhoneConsultCreateEvent(consult.getDoctorId(), consult.getPatientId(), consult.getId(), null);
            } else {
                doctorAssistantMqHandler.sendToBeReceivedCompleteEvent(doctorId, patientId, "医生接诊,工单完成", null);
            }

            /**
             * 更新redis中问诊状态和重置过期时间
             */
            String existKey = ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                    RedisKeyGenerator.genConsultKey(doctorId, patientId) : RedisKeyGenerator.genNewConsultKey(doctorId, patientId, cureConsultContent.getConsultType());
            if (redisTemplate.hasKey(existKey)) {
                // 更新redis中问诊状态
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_STATUS_KEY, BusinessConstant.ConsultStatus.CONSULTING);
                // 缓存问诊的开始时间
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY, now.getTime());
                // 重置过期时间
                redisTemplate.expire(existKey, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
            } else {
                log.error("doctorAcceptConsult，更新问诊状态和重置过期时间时，发现redis中已经不存在该问诊，consultId:[{}],redisKey:[{}]", consultId, existKey);
            }
            /**
             * 发送默认量表
             */
            try {
                log.info("发送默认量表  consult:{}", JSONObject.toJSONString(consult));
                sendDefaultSurvey(consult);
            } catch (Exception e) {
                log.error("发送默认量表 发送默认量表失败 consult:{} e:{}", JSONObject.toJSONString(consult), e.getMessage());
            }
            //服务日志记录
            try {
                CureConsult cureConsult = this.baseMapper.selectById(consultId);
                logService.pushOnlineInquiryLog(cureConsult);
            } catch (Exception e) {
                log.error("在线问诊医生接诊服务日志记录失败", e);
            }
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(key);
        }
    }


    private void sendDefaultSurvey(CureConsult consult) {
        if (!Objects.equals(consult.getCreatorType(), 0)) {
            log.info("当前问诊非患者发起 不发送量表 cure:{}", JSONObject.toJSONString(consult));
            return;
        }
        // 是否为首次问诊
        Boolean isFirst = !checkConsult(consult.getDoctorId(), consult.getPatientId(), consult.getId());//
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(consult.getDoctorId());
        if (Objects.isNull(doctorVO)) {
            log.error("查询医生失败 CureConsult:{}", consult);
        }
        List<DoctorSurveyVO> onlyFirst = doctorFeignPlus.getDoctorSurveyListByDoctorId(doctorVO.getId(), DoctorSurveyEnum.DEFAULT_TYPE_ALL.getValue(), DoctorSurveyEnum.DEFAULT_VALUE_YES, DoctorSurveyEnum.DEFAULT_VALUE_ONLY_FIRST);
        List<DoctorSurveyVO> all = doctorFeignPlus.getDoctorSurveyListByDoctorId(doctorVO.getId(), DoctorSurveyEnum.DEFAULT_TYPE_ALL.getValue(), DoctorSurveyEnum.DEFAULT_VALUE_YES, DoctorSurveyEnum.DEFAULT_VALUE_ALL_SEND);
        if (CollectionUtils.isEmpty(onlyFirst) && CollectionUtils.isEmpty(all)) {
            log.info("医生没有配置默认量表 consult:{}", JSONObject.toJSONString(consult));
        }
        // 预构建量表发送参数
        BatchSurveySendDTO batchSurveySendDTO = new BatchSurveySendDTO();
        batchSurveySendDTO.setUcDoctorId(consult.getDoctorId());
        batchSurveySendDTO.setUcPatientId(consult.getPatientId());
        batchSurveySendDTO.setPatientId(consult.getOldPatientId());
        // 填充医生老ID
        batchSurveySendDTO.setDoctorId(doctorVO.getId());
        batchSurveySendDTO.setGroupId(consult.getGroupId());
        //填充量表推送记录默认值
        batchSurveySendDTO.setSurveySource(0);
        batchSurveySendDTO.setFuPlanRelationId(0L);
        batchSurveySendDTO.setFrom(String.valueOf(consult.getDoctorId()));
        batchSurveySendDTO.setFromType(UserTypeEnum.DOCTOR);

        //如果为首次线下问诊
        if (Objects.equals(Boolean.TRUE, isFirst)) {
            // 存在针对首次则优先首次
            if (cn.strong.common.utils.CollectionUtils.isNotEmpty(onlyFirst)) {
                DoctorSurveyVO doctorSurveyVO = onlyFirst.get(0);
                batchSurveySendDTO.setSurveyIds(new HashSet<>(doctorSurveyVO.getSurveyIdList()));
            }
            if (cn.strong.common.utils.CollectionUtils.isEmpty(onlyFirst) && cn.strong.common.utils.CollectionUtils.isNotEmpty(all)) {
                DoctorSurveyVO doctorSurveyVO = all.get(0);
                batchSurveySendDTO.setSurveyIds(new HashSet<>(doctorSurveyVO.getSurveyIdList()));
            }
        }
        if (Objects.equals(Boolean.FALSE, isFirst)
                && cn.strong.common.utils.CollectionUtils.isNotEmpty(all)) {
            DoctorSurveyVO doctorSurveyVO = all.get(0);
            batchSurveySendDTO.setSurveyIds(new HashSet<>(doctorSurveyVO.getSurveyIdList()));
        }
        if (CollectionUtils.isEmpty(batchSurveySendDTO.getSurveyIds())) {
            log.warn("没有要发送的量表 consult:{}", JSONObject.toJSONString(consult));
            return;
        }
        // 调用接口发送
        doctorFeignPlus.batchSendSurvey(batchSurveySendDTO);
    }

    /**
     * 医生拒诊
     * #更新问诊状态为【问诊结束22】和问诊结束时间
     * #发送拒诊消息
     * #患者禁言
     * #清除redis
     * #付费，要退费
     *
     * @param consultId
     * @param rejectType
     * @param rejectReason
     * @param remindTime
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/12/23 17:28
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> doctorRejectConsult(Long consultId, Integer rejectType, String rejectReason, Date remindTime) {
        String key = RedisConstant.getDoctorRejectConsultKey(consultId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("doctorRejectConsult:频繁请求");
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }

        try {
            CureConsult consult = new CureConsult();
            StringBuilder errorMsg = new StringBuilder();
            if (!checkBeforeRejectConsult(consultId, rejectType, remindTime, consult, errorMsg)) {
                return CommonResponse.fail(errorMsg.toString());
            }

            Long doctorId = consult.getDoctorId();
            Long patientId = consult.getPatientId();
            Integer consultStatus = consult.getConsultStatus();

            /**
             * 更新问诊状态为【问诊中】和问诊结束时间
             */
            Wrapper<CureConsult> updateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                    .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED)
                    .set(CureConsult::getEndTime, new Date())
                    .eq(CureConsult::getId, consultId)
                    .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
            boolean update = this.update(updateWrapper);
            if (!update) {
                log.error("doctorRejectConsult,更新失败，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
                return CommonResponse.fail("问诊状态异常");
            }
            // 医生拒诊埋点
            // build问诊单
            CureConsult cureConsult = this.getByConsultId(consultId);
            List<String> list = getRoleNameById(doctorId, patientId);
            String eventDetail;
            //拼接语句，格式为某某医生拒绝某某患者发起的问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
            if (!Objects.equals(cureConsult.getCreatorType(), BusinessConstant.CreatorType.DOCTOR_ASSISTANT)) {
                eventDetail = String.format("%s医生拒绝%s患者发起的问诊", list.get(0), list.get(1));
            } else {
                Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(cureConsult.getDoctorAssistantId());
                AssertUtils.notTrue(((!daDoctorAssistantVOResult.isSuccess()) || Objects.isNull(daDoctorAssistantVOResult.getData())), "找不到该医助");
                eventDetail = String.format("%s医生拒绝%s医助发起的问诊", list.get(0), daDoctorAssistantVOResult.getData().getRealName());
            }
            consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.DOCTOR, EventTraceConstant.CONSULT_TRACE_TYPE_REJECT);
            if (rejectType != null) {
                CureConsultRejectInfo rejectInfo = CureConsultRejectInfo.builder()
                        .consultId(consultId)
                        .reason(rejectReason)
                        .rejectType(rejectType)
                        .createdBy(doctorId)
                        .changedBy(doctorId)
                        .build();
                iCureConsultRejectInfoService.save(rejectInfo);
            }

            if (remindTime != null) {
                ConsultRemindEventMqMsg remindMqMsg = ConsultRemindEventMqMsg.builder()
                        .consultId(consultId)
                        .doctorId(doctorId)
                        .patientId(patientId)
                        .remindTime(remindTime)
                        .delaySeconds(DateUtil.between(new Date(), remindTime, DateUnit.SECOND, false))
                        .createBy(doctorId)
                        .remindType(RemindTypeEnum.DOCTOR_REJECT_CONSULT_REMIND.getValue())
                        .build();
                mqMessageHandler.sendMsg(remindEventMsgTopicNew, null, remindMqMsg);
            }

            /**
             * 发送拒诊消息
             */
            String groupId = consult.getGroupId();
            Integer free = consult.getFree();
            sendRejectConsultSystemMsgToGroup(doctorId, patientId, groupId, free, remindTime, rejectReason, cureConsult.getConsultType());

            /**
             * 付费问诊，退费
             */
            if (BusinessConstant.IsFree.NO_FREE == free) {
                Wrapper<CureConsultOrder> eq = Wrappers.<CureConsultOrder>lambdaQuery()
                        .eq(CureConsultOrder::getConsultId, consultId)
                        .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED)
                        .eq(CureConsultOrder::getOrderType, 0);
                List<CureConsultOrder> cureConsultOrderList = cureConsultOrderService.getBaseMapper().selectList(eq);
                if (CollectionUtil.isNotEmpty(cureConsultOrderList)) {
                    for (CureConsultOrder cureConsultOrder : cureConsultOrderList) {
                        Integer refundFee = cureConsultOrder.getShouldPayAmount() - cureConsultOrder.getDiscountAmount();
                        refundHandler.refund(cureConsultOrder.getOrderNo(), refundFee);
                    }
                }
            }

            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                /**
                 * 患者禁言
                 */
                log.info("doctorRejectConsult调用im服务禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
                CommonResponse<Void> voidCommonResponse = imServiceApi.blockUserSendMsgToGroup(patientId, groupId);
                log.info("doctorRejectConsult调用im服务禁言，返回值：[{}]", voidCommonResponse);
            }

            /**
             * 医生助手da工单：拒诊理由是其他再生成工单
             */
            if (rejectType == null) {
                // 旧版本客户端
                handleDaWorkOrder(consultId, consult, doctorId, patientId, groupId);
            } else {
                if (RejectTypeEnum.OTHER.getValue().equals(rejectType)) {
                    handleDaWorkOrder(consultId, consult, doctorId, patientId, groupId);
                }
            }
            //关闭【医生待接诊】代办
            doctorAssistantMqHandler.closeDoctorAcceptConsultBacklog(consultId);
            doctorAssistantMqHandler.sendToBeReceivedInvalidEvent(doctorId, patientId, WorkOrderConstant.AutoCompleteReason.RECEIVED_DOCTOR_REFUSE);

            //完成待接诊工单
            if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue()) || ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                //完成工单、待办
                doctorAssistantMqHandler.completePhoneConsultCreateEvent(cureConsult.getDoctorId(), cureConsult.getPatientId(), cureConsult.getId(), null);
            } else {
                doctorAssistantMqHandler.sendToBeReceivedCompleteEvent(doctorId, patientId, "医生拒诊,工单完成", null);
            }

            // 关闭【电话咨询/视频咨询】医生待办
            doctorAssistantMqHandler.closeConsultReservationBacklog(cureConsult);

            // 完成患者待办
            if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.VIDEO_CONSULT.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_VIDEO_CONSULT.getValue(), StrUtil.toString(consultId));
            }

            /**
             * 清除redis中问诊信息
             */
            Integer consultType = cureConsult.getConsultType();
            String existKey = ObjectUtil.equals(consultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                    ? RedisKeyGenerator.genConsultKey(doctorId, patientId)
                    : RedisKeyGenerator.genNewConsultKey(doctorId, patientId, consultType);
            redisTemplate.delete(existKey);
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(key);
        }
    }

    private boolean checkBeforeRejectConsult(Long consultId, Integer rejectType, Date remindTime, CureConsult consult, StringBuilder errorMsg) {
        CureConsult resultConsult = this.getById(consultId);
        if (resultConsult == null) {
            errorMsg.append("问诊不存在");
            return false;
        }
        Integer consultStatus = resultConsult.getConsultStatus();
        if (BusinessConstant.ConsultStatus.TO_BE_ACCEPTED != consultStatus) {
            if (consultStatus == BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED) {
                log.warn("doctorRejectConsult,已拒诊，请勿重复操作，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
                errorMsg.append("已拒诊，请勿重复操作");
                return false;
            }
            log.error("doctorRejectConsult,问诊状态异常，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
            errorMsg.append("问诊状态异常");
            return false;
        }

        if (rejectType != null) {
            RejectTypeEnum rejectTypeEnum = RejectTypeEnum.getByValue(rejectType);
            if (rejectTypeEnum == null) {
                errorMsg.append("不合法的拒诊类型");
                return false;
            }
        }
        if (remindTime != null) {
            long between = DateUtil.between(new Date(), remindTime, DateUnit.SECOND, false);
            if (between < 0) {
                errorMsg.append("提醒时间不能小于当前系统时间");
                return false;
            }
        }

        BeanUtils.copyProperties(resultConsult, consult);
        return true;
    }

    private void handleDaWorkOrder(Long consultId, CureConsult consult, Long doctorId, Long patientId, String groupId) {
        if (consult.getFree() == BusinessConstant.IsFree.FREE) {
            // 作废 医生1小时未接免费问诊工单
            doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
            // 医生拒绝免费问诊工单
            doctorAssistantMqHandler.doctorRejectConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
        } else {
            // 作废 医生1小时未接付费问诊工单
            doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultForPatientPaidConsult(doctorId, patientId, consultId, groupId);
            // 医生拒绝付费问诊工单
            doctorAssistantMqHandler.doctorRejectConsultWhenPatientPaidConsult(doctorId, patientId, consultId, groupId);
        }
    }

    @Override
    public CommonResponse<PageResult<CureConsultListVO>> listDoctorMyConsults(Integer current, Integer size, Integer consultStatus) {
        Long ucDoctorId = UserUtil.getUserId();
        List<CureConsultListVO> resultList = new ArrayList<>();
        LambdaQueryWrapper<CureConsult> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(CureConsult::getDoctorId, ucDoctorId)
                .orderByDesc(CureConsult::getId);
        if (consultStatus != null) {
            if (BusinessConstant.ConsultStatus.FINISHED == consultStatus) {
                // 结束
                queryWrapper.in(CureConsult::getConsultStatus, Arrays.asList(BusinessConstant.ConsultStatus.FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED,
                        BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED));
            } else {
                // 待问诊和待接诊
                queryWrapper.eq(CureConsult::getConsultStatus, consultStatus);
            }
        } else {
            // 全部问诊，并非真正的全部，排除待支付的和取消的
            queryWrapper.in(CureConsult::getConsultStatus, Arrays.asList(BusinessConstant.ConsultStatus.CONSULTING,
                    BusinessConstant.ConsultStatus.TO_BE_ACCEPTED,
                    BusinessConstant.ConsultStatus.FINISHED,
                    BusinessConstant.ConsultStatus.DOCTOR_FINISHED,
                    BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED,
                    BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED));
        }
        Page<CureConsult> page = new Page<>(current, size);
        IPage<CureConsult> consultIPage = this.page(page, queryWrapper);
        List<CureConsult> records = consultIPage.getRecords();

        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(resultList, (int) consultIPage.getTotal(), current, size));
        }

        List<Long> patientIds = records.stream().map(CureConsult::getPatientId).collect(Collectors.toList());
        Map<Long, CurePatientVO> patientMap = userHandler.selectPatientRemarkVOMapByUcPatientIds(ucDoctorId, patientIds);
        for (CureConsult record : records) {
            CureConsultListVO consultListVO = new CureConsultListVO();
            BeanUtils.copyProperties(record, consultListVO);
            String statusStr = String.valueOf(record.getConsultStatus());
            if (statusStr.startsWith("2")) {
                // 以2开头的问诊状态，归为结束
                consultListVO.setConsultStatus(BusinessConstant.ConsultStatus.FINISHED);
            }
            consultListVO.setConsultId(record.getId());
            consultListVO.setPatient(patientMap.get(record.getPatientId()));
            consultListVO.setConsultCreateTime(record.getStartTime());
            resultList.add(consultListVO);
        }
        PageResult<CureConsultListVO> pageResult = new PageResult<>(resultList, (int) consultIPage.getTotal(), size, current);
        return CommonResponse.success(pageResult);
    }

    @Override
    public CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        // 查询 就诊人信息  动态
        ConsultInfoAndTimeLeftVO result = new ConsultInfoAndTimeLeftVO();
        PatientProfileCommonVO profileInfo = patientFeignPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO().setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId).setSortType(1));
        result.setPatientProfileCommonVO(profileInfo);

        Wrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                .orderByDesc(CureConsult::getId)
                .last("limit 1");
        List<CureConsult> consults = this.list(wrapper);
        SimpleConsultChargeVO simpleConsultChargeVO = chargeService.getDoctorFeeByUcId(ucDoctorId, ucPatientId);
        Integer charge = 0;
        if (simpleConsultChargeVO != null) {
            charge = simpleConsultChargeVO.getCharge();
        }
        // 诊费取医生给患者实时设置的
        result.setPrice(charge);
        if (CollectionUtils.isEmpty(consults)) {
            result.setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT);
            return CommonResponse.success(result);
        }
        CureConsult consult = consults.get(0);
        Integer consultStatus = consult.getConsultStatus();
        result.setConsultId(consult.getId());
        String statusStr = String.valueOf(consultStatus);
        if (statusStr.startsWith("2")) {
            consultStatus = BusinessConstant.ConsultStatus.FINISHED;
        }
        result.setConsultStatus(consultStatus);
        result.setCreatorType(consult.getCreatorType());
        result.setConsultType(consult.getConsultType());
        result.setGroupId(consult.getGroupId());
        result.setEffectiveHours(BusinessConstant.CONSULT_EFFECTIVE_HOURS);
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            Date createdAt = consult.getCreatedAt();
            Long h24 = getTimestamp(createdAt, BusinessConstant.CONSULT_PAY_TIMEOUT_HOURS);
            result.setLeftMillisecond(h24 - System.currentTimeMillis());
        }
        if (consultStatus == BusinessConstant.ConsultStatus.CONSULTING) {
            Date startTime = consult.getStartTime();
            Long h24 = getTimestamp(startTime, BusinessConstant.CONSULT_EFFECTIVE_HOURS);
            result.setLeftMillisecond(h24 - System.currentTimeMillis());
        }
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            Date startTime = consult.getStartTime();
            Long h48 = getTimestamp(startTime, BusinessConstant.CONSULT_ACCEPT_EFFECTIVE_HOURS);
            result.setLeftMillisecond(h48 - System.currentTimeMillis());
        }
        result.setFree(consult.getFree());
        result.setCurrentPrice(consult.getPrice());
        return CommonResponse.success(result);
    }

    /**
     * 获取问诊状态和剩余时间，参照之前的代码
     * 如果问诊进心中，取问诊的，否者取配置的
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @author liuqiuyi
     * @date 2025/11/1 19:31
     */
    @Override
    public CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientIdAndStatus(Long ucDoctorId, Long ucPatientId, Integer consultType) {
        consultType = ObjectUtil.isNull(consultType) ? ConsultTypeEnum.IMAGE_TEXT.getValue() : consultType;
        if (!newConsultConfigSwitch) {
            return getConsultStatusInfoByUcDoctorIdAndUcPatientIdV1(ucDoctorId, ucPatientId);
        }
        ConsultInfoAndTimeLeftVO result = new ConsultInfoAndTimeLeftVO();
        PatientProfileCommonVO profileInfo = patientFeignPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO().setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId).setSortType(1));
        result.setPatientProfileCommonVO(profileInfo);
        // 查询图文咨询费信息
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(consultType)
                .build();
        CureConsultFeeResponse consultFeeResponse = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest).get(0);
        result.setNewestConsultFeeConfigId(consultFeeResponse.getConsultFeeConfigId());
        // 查询问诊信息
        Wrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getConsultType, consultType)
                .eq(CureConsult::getPatientId, ucPatientId)
                .orderByDesc(CureConsult::getId)
                .last("limit 1");
        CureConsult consult = this.getOne(wrapper);
        if (Objects.nonNull(consult)) {
            result.setRemainTimes(consult.getRemainTimes().intValue());
        }
        result.setGroupId(Optional.ofNullable(consult).map(CureConsult::getGroupId).orElse(null));
        if (Objects.isNull(consult) || !GET_CONSULT_INFO_STATUS.contains(consult.getConsultStatus())) {
            result.setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT);
            result.setPrice(consultFeeResponse.getCharge().intValue());
            result.setCurrentPrice(consultFeeResponse.getCharge().intValue());
            result.setOriginalTimes(consultFeeResponse.getTimes().intValue());
            result.setEffectiveHours(consultFeeResponse.getDuration().intValue() / 60);
            result.setConsultFeeConfigId(consultFeeResponse.getConsultFeeConfigId());
            return CommonResponse.success(result);
        } else if (consult.getFree() == 0) {
            result.setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT);
            result.setPrice(consult.getPrice());
            result.setCurrentPrice(consult.getPrice());
            result.setOriginalTimes(consult.getOriginalTimes().intValue());
            result.setEffectiveHours(consult.getDuration().intValue() / 60);
            result.setConsultFeeConfigId(consult.getFreeConfigId());
        } else {
            // 问诊是进行中状态，取医生给患者设置的最新的诊费
            result.setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT);
            ConsultFeeConfigDetail consultFeeConfigDetail = consultFeeConfigDetailMapper.selectOne(new LambdaQueryWrapper<ConsultFeeConfigDetail>()
                    .eq(ConsultFeeConfigDetail::getConsultId, consult.getId())
                    .eq(ConsultFeeConfigDetail::getDelFlag, DelFlagEnum.NO.getValue())
                    .orderByDesc(ConsultFeeConfigDetail::getId)
                    .last("limit 1"));
            if (Objects.nonNull(consultFeeConfigDetail)) {
                result.setPrice(consultFeeConfigDetail.getCharge().intValue());
                result.setCurrentPrice(consultFeeConfigDetail.getCharge().intValue());
                result.setOriginalTimes(consultFeeConfigDetail.getTimes().intValue());
                result.setEffectiveHours(consultFeeConfigDetail.getDuration().intValue() / 60);
                result.setConsultFeeConfigId(consultFeeConfigDetail.getFreeConfigId());
            } else {
                result.setPrice(consultFeeResponse.getCharge().intValue());
                result.setCurrentPrice(consultFeeResponse.getCharge().intValue());
                result.setOriginalTimes(consultFeeResponse.getTimes().intValue());
                result.setEffectiveHours(consultFeeResponse.getDuration().intValue() / 60);
                result.setConsultFeeConfigId(consultFeeResponse.getConsultFeeConfigId());
            }
        }
        // 查询当前问诊是否存在待支付的订单信息（续费购买次数的场景下，会存在问诊中但是未支付的情况）
        List<CureConsultOrder> cureConsultOrderList = cureConsultOrderService.queryByConsultIdAndOrderTypeAndPayStatus(consult.getId(), ConsultOrderTypeEnum.NORMAL_ORDER.getCode(), PayStatusEnum.NOT_PAID.getCode());
        if (CollectionUtil.isNotEmpty(cureConsultOrderList)) {
            result.setHasNoPayOrder(Boolean.TRUE);
            result.setNoPayOrderSn(cureConsultOrderList.get(0).getOrderNo());
        }
        Integer consultStatus = consult.getConsultStatus();
        result.setConsultId(consult.getId());
        String statusStr = String.valueOf(consultStatus);
        if (statusStr.startsWith("2")) {
            consultStatus = BusinessConstant.ConsultStatus.FINISHED;
        }
        result.setConsultStatus(consultStatus);
        result.setCreatorType(consult.getCreatorType());
        result.setConsultType(consult.getConsultType());
        //result.setGroupId(consult.getGroupId());
        result.setEffectiveHours((int) (consult.getDuration() / 60));
        // 根据问诊状态设置结束时间
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            Date createdAt = consult.getCreatedAt();
            Long h24 = getTimestamp(createdAt, BusinessConstant.CONSULT_PAY_TIMEOUT_HOURS);
            result.setLeftMillisecond(h24 - System.currentTimeMillis());
        }
        String existKey = RedisKeyGenerator.genConsultKey(consult.getDoctorId(), consult.getPatientId());
        if (ObjectUtil.notEqual(consultType, ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            existKey = RedisKeyGenerator.genNewConsultKey(consult.getDoctorId(), consult.getPatientId(), consultType);
        }
        Object cacheConsultTimeStamp = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY);
        if (consultStatus == BusinessConstant.ConsultStatus.CONSULTING) {
            long afterTimeStamp = Long.parseLong(cacheConsultTimeStamp.toString()) + (consult.getDuration() * 60 * 1000);
            result.setLeftMillisecond(afterTimeStamp - System.currentTimeMillis());
        }
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            Date startTime = new Date(Long.parseLong(cacheConsultTimeStamp.toString()));
            Long h48 = getTimestamp(startTime, BusinessConstant.CONSULT_ACCEPT_EFFECTIVE_HOURS);
            result.setLeftMillisecond(h48 - System.currentTimeMillis());
        }
        result.setFree(consult.getFree());
        return CommonResponse.success(result);
    }

    private CommonResponse<ConsultInfoAndTimeLeftVO> getConsultStatusInfoByUcDoctorIdAndUcPatientIdV1(Long ucDoctorId, Long ucPatientId) {
        ConsultInfoAndTimeLeftVO result = new ConsultInfoAndTimeLeftVO();
        Wrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .orderByDesc(CureConsult::getId)
                .last("limit 1");
        List<CureConsult> consults = this.list(wrapper);
        SimpleConsultChargeVO simpleConsultChargeVO = chargeService.getDoctorFeeByUcId(ucDoctorId, ucPatientId);
        Integer charge = 0;
        if (simpleConsultChargeVO != null) {
            charge = simpleConsultChargeVO.getCharge();
        }
        // 诊费取医生给患者实时设置的
        result.setPrice(charge);
        if (CollectionUtils.isEmpty(consults)) {
            result.setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT);
            return CommonResponse.success(result);
        }
        CureConsult consult = consults.get(0);
        Integer consultStatus = consult.getConsultStatus();
        result.setConsultId(consult.getId());
        String statusStr = String.valueOf(consultStatus);
        if (statusStr.startsWith("2")) {
            consultStatus = BusinessConstant.ConsultStatus.FINISHED;
        }
        result.setConsultStatus(consultStatus);
        result.setCreatorType(consult.getCreatorType());
        result.setConsultType(consult.getConsultType());
        result.setGroupId(consult.getGroupId());
        result.setEffectiveHours(BusinessConstant.CONSULT_EFFECTIVE_HOURS);
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            Date createdAt = consult.getCreatedAt();
            Long h24 = getTimestamp(createdAt, BusinessConstant.CONSULT_PAY_TIMEOUT_HOURS);
            result.setLeftMillisecond(h24 - System.currentTimeMillis());
        }
        if (consultStatus == BusinessConstant.ConsultStatus.CONSULTING) {
            Date startTime = consult.getStartTime();
            Long h24 = getTimestamp(startTime, BusinessConstant.CONSULT_EFFECTIVE_HOURS);
            result.setLeftMillisecond(h24 - System.currentTimeMillis());
        }
        if (consultStatus == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            Date startTime = consult.getStartTime();
            Long h48 = getTimestamp(startTime, BusinessConstant.CONSULT_ACCEPT_EFFECTIVE_HOURS);
            result.setLeftMillisecond(h48 - System.currentTimeMillis());
        }
        result.setFree(consult.getFree());
        result.setCurrentPrice(consult.getPrice());
        return CommonResponse.success(result);
    }

    @Override
    public CommonResponse<ConsultCountVO> countDoctorNotHandleConsult() {
        Long ucDoctorId = UserUtil.getUserId();
        ConsultCountVO consultCountVO = new ConsultCountVO();
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .in(CureConsult::getConsultStatus, Arrays.asList(BusinessConstant.ConsultStatus.TO_BE_ACCEPTED, BusinessConstant.ConsultStatus.CONSULTING))
                .select(CureConsult::getId, CureConsult::getConsultStatus);
        List<CureConsult> consults = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(consults)) {
            consultCountVO.setConsultingCnt(0);
            consultCountVO.setToBeAcceptedCnt(0);
            consultCountVO.setTotalCnt(0);
        } else {
            Long toBeAcceptedCnt = consults.stream()
                    .filter(cureConsult -> BusinessConstant.ConsultStatus.TO_BE_ACCEPTED == cureConsult.getConsultStatus())
                    .count();
            Long consultingCnt = consults.stream()
                    .filter(cureConsult -> BusinessConstant.ConsultStatus.CONSULTING == cureConsult.getConsultStatus())
                    .count();
            Long totalCnt = consults.stream().count();
            consultCountVO.setConsultingCnt(Math.toIntExact(consultingCnt));
            consultCountVO.setToBeAcceptedCnt(Math.toIntExact(toBeAcceptedCnt));
            consultCountVO.setTotalCnt(Math.toIntExact(totalCnt));
        }
        return CommonResponse.success(consultCountVO);
    }

    @Override
    public Long reduceConsultTimes(Long consultId, String groupId, Long ucDoctorId) {
        if (Objects.isNull(consultId) || StrUtil.isEmpty(groupId) || Objects.isNull(ucDoctorId)) {
            throw new BusinessException("参数不为空");
        }
        Long remainTimes = 0L;
        RLock lock = redisson.getLock(RedisKeyGenerator.genReduceConsultTimesKey(consultId));
        try {
            lock.tryLock(3, TimeUnit.SECONDS);
            String existKey = RedisKeyGenerator.genConsultKey(ucDoctorId, UserUtil.getUserId());
            Object cacheTimes = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY);
            if (Objects.isNull(cacheTimes) || Long.parseLong(cacheTimes.toString()) == 0L) {
                return remainTimes;
            }
            remainTimes = Long.parseLong(cacheTimes.toString()) - 1 >= 0 ? Long.parseLong(cacheTimes.toString()) - 1 : 0;
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY, remainTimes);
            if (remainTimes == 0L) {
                //发送IM消息提醒
                mqMessageHandler.sendSelfDefineDelayMsg(reduceConsultTimesTopic, null, 1, ReduceConsultTimesMqMsg.builder().consultId(consultId).sendImMsg(Boolean.TRUE).build());
            }
            // 延迟MQ更新问诊记录
            mqMessageHandler.sendMsg(reduceConsultTimesTopic, null, ReduceConsultTimesMqMsg.builder().consultId(consultId).remainTimes(remainTimes).build());
        } catch (Exception e) {
            log.error("扣减医患付费咨询次数异常", e);
        } finally {
            lock.unlock();
        }
        return remainTimes;
    }

    @Override
    @Transactional
    public void giftConsultTimes(GiftConsultTimesReq giftConsultTimesReq) {
        CureConsult cureConsult = cureConsultMapper.selectById(giftConsultTimesReq.getConsultId());
        if (!Lists.newArrayList(BusinessConstant.ConsultStatus.TO_BE_CONSULTED, BusinessConstant.ConsultStatus.CONSULTING, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED).contains(cureConsult.getConsultStatus())) {
            throw new BusinessException("非咨询期间不能赠送");
        }
        if (cureConsult.getOriginalTimes() == -1L || cureConsult.getRemainTimes() == -1L) {
            log.info("无限次不再赠送,giftConsultTimesReq:{}", JSONObject.toJSON(giftConsultTimesReq));
            return;
        }
        RLock lock = redisson.getLock(RedisKeyGenerator.genReduceConsultTimesKey(giftConsultTimesReq.getConsultId()));
        try {
            lock.tryLock(3, TimeUnit.SECONDS);
            Long ucDoctorId = UserUtil.getUserId();
            LocalDateTime now = LocalDateTime.now();
            PatientVO patientVO = patientFacade.selectByUcUserId(cureConsult.getPatientId()).getData();
            CureConsultGiftRecord giftRecord = CureConsultGiftRecord.builder()
                    .consultId(cureConsult.getId())
                    .giftDuration(giftConsultTimesReq.getGiftDuration() * 60)
                    .giftTimes(giftConsultTimesReq.getGiftTimes())
                    .giftTime(now)
                    .ucDoctorId(ucDoctorId)
                    .ucPatientId(patientVO.getUcUserId())
                    .createdAt(now)
                    .createdBy(ucDoctorId)
                    .changedAt(now)
                    .changedBy(ucDoctorId)
                    .build();
            cureConsultGiftRecordMapper.insert(giftRecord);
            //更新缓存
            String existKey = RedisKeyGenerator.genConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId());
            Object cacheTimes = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY);
            if (Objects.isNull(cacheTimes)) {
                log.error("invoke giftConsultTimes 问诊已结束");
                return;
            }
            Long remainTimes = giftConsultTimesReq.getGiftTimes().longValue() + Integer.parseInt(cacheTimes.toString());
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY, remainTimes);
            //更新问诊记录
            cureConsult.setRemainTimes(remainTimes);
            if (Lists.newArrayList(BusinessConstant.ConsultStatus.TO_BE_CONSULTED, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED).contains(cureConsult.getConsultStatus())) {
                //待接诊
                cureConsult.setDuration(cureConsult.getDuration() > giftConsultTimesReq.getGiftDuration() * 60 ? cureConsult.getDuration() : giftConsultTimesReq.getGiftDuration() * 60);
            } else if (BusinessConstant.ConsultStatus.CONSULTING == cureConsult.getConsultStatus()) {
                //接诊中
                Date endTime = cureConsult.getEndTime().getTime() > System.currentTimeMillis() + giftConsultTimesReq.getGiftDuration() * 60 * 60 * 1000 ? cureConsult.getEndTime() : new Date(System.currentTimeMillis() + giftConsultTimesReq.getGiftDuration() * 60 * 60 * 1000);
                cureConsult.setDuration((endTime.getTime() - cureConsult.getStartTime().getTime()) / 60000);
                cureConsult.setEndTime(endTime);
            }
            cureConsultMapper.updateById(cureConsult);
            Object cacheDuration = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_DURATION_KEY);
            if (Objects.nonNull(cacheDuration)) {
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_DURATION_KEY, cureConsult.getDuration());
            }
            //消息透传(40015)
            sendRefreshConsultTimesCmdMessage(cureConsult.getId(), cureConsult.getGroupId(), remainTimes);
            //发送IM消息提醒
            sendGiftMessage(giftRecord, giftConsultTimesReq.getGiftDuration(), cureConsult.getGroupId());
        } catch (Exception e) {
            log.error("医生赠送患者付费咨询次数异常", e);
        } finally {
            lock.unlock();
        }
    }

    private void sendRefreshConsultTimesCmdMessage(Long cureConsultId, String groupId, Long remainTimes) {
        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType("chatgroups");
        cmdMessageDTO.setTo(groupId);
        cmdMessageDTO.setAction(MsgTypeEnum.CMD_REFRESH_CONSULT_TIMES.getBusinessType());
        Map<String, Object> data = Maps.newHashMap();
        data.put("type", 1);
        data.put("consultId", cureConsultId);
        data.put("remainTimes", remainTimes);
        cmdMessageDTO.setData(data);
        imServicePlus.sendCmdMessage(cmdMessageDTO);
    }

    private void sendGiftMessage(CureConsultGiftRecord giftRecord, Integer giftDuration, String groupId) {
        String assistantMsg = String.format(ConsultMsgConstant.GIFT_MESSAGE_TO_ASSISTANT, giftRecord.getGiftTimes());
        ConsultationMessage consultationMessage = ConsultationMessage.builder()
                .ucDoctorId(StrUtil.toString(giftRecord.getUcDoctorId())).ucPatientId(StrUtil.toString(giftRecord.getUcPatientId()))
                .toPatient(String.format(ConsultMsgConstant.GIFT_MESSAGE_TO_PATIENT, giftRecord.getGiftTimes()))
                .toBd(assistantMsg).toDa(assistantMsg)
                .toDoctor(String.format(ConsultMsgConstant.GIFT_MESSAGE_TO_DOCTOR, giftRecord.getGiftTimes()))
                .giftTimes(StrUtil.toString(giftRecord.getGiftTimes()))
                .giftDuration(StrUtil.toString(giftDuration))
                .build();
        Map<String, Object> map = BeanUtil.beanToMap(consultationMessage, new HashMap<>(), CopyOptions.create().setIgnoreNullValue(true));
        MsgVO msgVO = imServicePlus.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.DOCTOR_INCREASE_CONSULTATION.getBusinessType(), map);
        log.info("赠送咨询消息卡片msgId:{}", msgVO.getMsgId());
    }

    /**
     * 续费问诊
     *
     * @param dto
     * @return
     */
    private CommonResponse<SimpleCureConsultVO> renewalConsult(PatientStartConsultDTO dto) {
        CureConsult cureConsult = cureConsultMapper.selectById(dto.getConsultId());
        if (Objects.isNull(cureConsult)) {
            return CommonResponse.fail("问诊不存在");
        }
        List<CureConsultOrder> cureConsultOrderList = cureConsultOrderService.getBaseMapper().selectList(new LambdaQueryWrapper<CureConsultOrder>()
                .eq(CureConsultOrder::getConsultId, dto.getConsultId())
                .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.TO_BE_PAID));
        if (CollectionUtil.isNotEmpty(cureConsultOrderList)) {
            throw new BusinessException("问诊状态异常");
        }
        //查询医患服务配置
        ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(dto.getConsultConfigId());
        // 创建待支付问诊订单
        Long consultOrderId = null;
        Date now = new Date();
        String existKey = RedisKeyGenerator.genConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId());
        if (consultFeeConfigEntity.getCharge() > 0L) {
            cureConsult.setFreeConfigId(dto.getConsultConfigId());
            cureConsultMapper.updateById(cureConsult);
            cureConsult.setPrice(consultFeeConfigEntity.getCharge().intValue());
            consultOrderId = saveConsultOrder(cureConsult);
        } else {
            //更新问诊记录
            if (cureConsult.getConsultStatus() == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
                cureConsult.setStartTime(now);
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY, now.getTime());
                cureConsult.setDuration(cureConsult.getDuration() > consultFeeConfigEntity.getDuration() ? cureConsult.getDuration() : consultFeeConfigEntity.getDuration());
            } else {
                Date endTime = cureConsult.getEndTime().getTime() > System.currentTimeMillis() + consultFeeConfigEntity.getDuration() * 60 * 1000 ? cureConsult.getEndTime() : new Date(System.currentTimeMillis() + consultFeeConfigEntity.getDuration() * 60 * 1000);
                cureConsult.setEndTime(endTime);
                cureConsult.setDuration((cureConsult.getEndTime().getTime() - cureConsult.getStartTime().getTime()) / 60000);
            }
            cureConsult.setRemainTimes(consultFeeConfigEntity.getTimes() == -1 ? -1 : cureConsult.getRemainTimes() + consultFeeConfigEntity.getTimes());
            cureConsultMapper.updateById(cureConsult);
            //更新缓存信息
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY, cureConsult.getRemainTimes());
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_DURATION_KEY, cureConsult.getDuration());
        }
        //插入咨询配置详情记录
        ConsultFeeConfigDetail consultFeeConfigDetail = ConsultFeeConfigDetail.builder()
                .consultId(cureConsult.getId())
                .freeConfigId(cureConsult.getFreeConfigId())
                .type(ConsultFeeRecordTypeEnum.RENEWAL_CONSULT.getCode())
                .orderNo(Objects.nonNull(consultOrderId) ? cureConsultOrderService.getById(consultOrderId).getOrderNo() : null)
                .duration(consultFeeConfigEntity.getDuration())
                .times(consultFeeConfigEntity.getTimes())
                .charge(consultFeeConfigEntity.getCharge())
                .createdAt(LocalDateTime.now())
                .createdBy(cureConsult.getPatientId())
                .changedAt(LocalDateTime.now())
                .changedBy(cureConsult.getPatientId())
                .build();
        consultFeeConfigDetailMapper.insert(consultFeeConfigDetail);
        return CommonResponse.success(SimpleCureConsultVO.builder()
                .consultId(cureConsult.getId())
                .consultOrderId(consultOrderId)
                .build());
    }

    private ConsultFeeConfigEntity getConsultFeeConfig(Long ucDoctorId, Long ucPatientId, PatientStartConsultDTO dto) {
        ConsultFeeConfigEntity consultFeeConfigEntity = null;
        if (newConsultConfigSwitch) {
            //查询医患服务配置
            Long consultConfigId = dto.getConsultConfigId();
            if (drConsultChargeGlobalService.checkFirstConsult(ucDoctorId, ucPatientId, null)) {
                log.info("首诊免费 PatientStartConsultDTO:{}", dto);
                consultConfigId = freeConsultConfigId;
            }
            if (Objects.nonNull(dto.getPriceFree()) && Objects.equals(Boolean.TRUE, dto.getPriceFree())) {
                log.info("免费问诊 PatientStartConsultDTO:{}", dto);
                consultConfigId = freeConsultConfigId;
            }
            consultFeeConfigEntity = consultFeeConfigService.getById(consultConfigId);
        } else {
            SimpleConsultChargeVO doctorFee = chargeService.getDoctorFeeByUcId(ucDoctorId, ucPatientId);
            consultFeeConfigEntity = ConsultFeeConfigEntity.builder()
                    .id(-1L)
                    .charge(doctorFee.getCharge().longValue())
                    .times(-1L)
                    .duration(24 * 60L)
                    .build();
            if (drConsultChargeGlobalService.checkFirstConsult(ucDoctorId, ucPatientId, null)) {
                log.info("首诊免费 PatientStartConsultDTO:{}", dto);
                consultFeeConfigEntity.setCharge(0L);
            }
            if (Objects.nonNull(dto.getPriceFree()) && Objects.equals(Boolean.TRUE, dto.getPriceFree())) {
                log.info("免费问诊 PatientStartConsultDTO:{}", dto);
                consultFeeConfigEntity.setCharge(0L);
            }
        }
        if (Objects.isNull(consultFeeConfigEntity)) {
            throw new BusinessException("咨询费变更，请重新进入小程序");
        }
        return consultFeeConfigEntity;
    }

    @Override
    public CommonResponse<SimpleCureConsultVO> patientStartConsult(PatientStartConsultDTO dto) {

        // 登录人不是患者或者获取ucId为空时，报错
        if (!AccountTypeEnum.PATIENT.getValue().equals(UserUtil.getRole()) || ObjectUtil.isNull(dto.getUcPatientId())) {
            return CommonResponse.fail("获取患者信息失败");
        }

        // 防止重复提交key  5秒内自动释放
        String duplicateKey = RedisKeyGenerator.genConsultStartKeyDuplicate(dto.getUcDoctorId(), dto.getUcPatientId());
        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(duplicateKey, "1", autoTimeoutSeconds, TimeUnit.SECONDS);
        if (isLocked == null || !isLocked) {
            log.error("当前存在正在处理的请求，请勿重复提交");
            return CommonResponse.fail("当前存在正在处理的请求，请勿重复提交");
        }

        ConsultStartStrategy strategy = consultStartStrategyFactory.getStrategy(dto.getConsultType());
        if (strategy == null) {
            throw new BusinessException("不支持的问诊类型: " + dto.getConsultType());
        }
        return strategy.startConsult(dto);
    }

    @Override
    @Transactional
    public CommonResponse<SimpleCureConsultVO> patientStartGraphicConsult(PatientStartConsultDTO dto) {
        Long ucPatientId = dto.getUcPatientId();

        // 业务上 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genConsultStartKey(dto.getUcDoctorId(), ucPatientId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的请求，请稍后再试");
            return CommonResponse.fail("当前存在正在处理的请求，请稍后再试");
        }

        try {
            if (Objects.nonNull(dto.getConsultId()) && Objects.nonNull(dto.getConsultConfigId())) {
                if (!this.getByConsultId(dto.getConsultId()).getConsultStatus().equals(BusinessConstant.ConsultStatus.TO_BE_CONSULTED)) {
                    //续费问诊
                    return renewalConsult(dto);
                }
            }
            dto.setPatientProfileId(checkPatientProfileId(dto.getPatientProfileId(), ucPatientId));
            Long ucDoctorId = dto.getUcDoctorId();
            // 查询未关闭的问诊，存在则返回对应错误提示语
            List<CureConsult> list = this.getUnclosedConsult(ucDoctorId, ucPatientId, ConsultTypeEnum.IMAGE_TEXT.getValue());
            CureConsult consult = consultDataHandler.repairErrorConsultData(list);
            if (ObjectUtil.isNotNull(consult)) {
                return CommonResponse.fail(getPatientStartFailMsg(consult));
            }

            Boolean whetherConsult = patientFeign.teamDoctorWhetherConsult(ucPatientId, dto.getUcDoctorId());
            if (!whetherConsult) {
                return CommonResponse.fail("抱歉，该医生问诊号源已满，建议您咨询团队内的其他医生。");
            }
            //校验是否存在医患关系、群组id
            if (PatientStartConsultDTO.DEFAULT_GROUP.equals(dto.getGroupId())) {
                PatientPersonalDoctorDTO patientPersonalDoctorDTO = patientFacade.selectDoctorAndPatientRelation(ucPatientId, dto.getUcDoctorId());
                if (Objects.nonNull(patientPersonalDoctorDTO)) {
                    log.error("发起问诊异常，存在医患关系且群组id为0, ucPatientId:{}, param:{}", ucPatientId, dto);
                    return CommonResponse.fail("发起问诊异常，请刷新页面后重试");
                }
                log.info("患者{}发起问诊无医患关系，先付费后绑定", ucPatientId);
                SimpleConsultChargeVO doctorFee = chargeService.getDoctorFeeByUcId(dto.getUcDoctorId(), ucPatientId);
                if (doctorFee.getCharge() == 0) {
                    return CommonResponse.fail("当前医生无需付费，请刷新页面后重试");
                }
                //插入临时表并返回id
                CureConsultOrderRelation cureConsultOrderRelation = saveCureConsultOrderRelation(dto.getUcDoctorId(), ucPatientId);
                return CommonResponse.success(SimpleCureConsultVO.builder().consultId(0L).consultOrderId(0L).consultOrderRelationId(cureConsultOrderRelation.getId()).build());
            }
            // 获取诊费配置
            ConsultFeeConfigEntity consultFeeConfigEntity = getConsultFeeConfig(ucDoctorId, ucPatientId, dto);
            String redisKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
            ConsultParamDTO params = new ConsultParamDTO().setConsultRedisKey(redisKey)
                    .setPatientProfileId(dto.getPatientProfileId())
                    .setUcDoctorId(ucDoctorId)
                    .setUcPatientId(ucPatientId)
                    .setConsultPrice(consultFeeConfigEntity.getCharge().intValue())
                    .setFree(consultFeeConfigEntity.getCharge() == 0L)
                    .setTimes(consultFeeConfigEntity.getTimes())
                    .setDuration(consultFeeConfigEntity.getDuration())
                    .setFreeConfigId(consultFeeConfigEntity.getId())
                    .setGroupId(dto.getGroupId())
                    .setConsultType(dto.getConsultType())
                    .setDoctorAssistantStart(false);
            if (Objects.nonNull(dto.getSendConsultMessage())) {
                params.setSendConsultMessage(dto.getSendConsultMessage());
            }
            CommonResponse<SimpleCureConsultVO> vo;
            try {
                if (params.isFree()) {
                    // 处理免费问诊
                    vo = handlePatientStartFree(params);
                } else {
                    // 处理收费问诊
                    vo = handlePatientStartNotFree(params);
                    if (params.getTimes() != -1L) {
                        //缓存付费问诊咨询次数信息
                        String existKey = RedisKeyGenerator.genCacheConsultTimesKey(vo.getData().getConsultId());
                        redisTemplate.opsForValue().set(existKey, params.getTimes(), 48, TimeUnit.HOURS);
                    }
                }

                //缓存问诊相关信息
                String existKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_ORIGINAL_TIMES_KEY, consultFeeConfigEntity.getTimes());
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY, consultFeeConfigEntity.getTimes());
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_DURATION_KEY, consultFeeConfigEntity.getDuration());

                //团队医生剩余问诊次数维护
                patientFeign.teamDoctorConsultCount(ucPatientId, ucDoctorId);
                effectiveScanCodeWorkOrderCheck(ucPatientId, ucDoctorId, AccountTypeEnum.PATIENT.getValue());
                // 发送项目量表（女性协会）
                firstConsultationPushScale(ConsultationPushScaleRequest.builder()
                        .doctorPatientGroupId(dto.getGroupId())
                        .consultId(vo.getData().getConsultId())
                        .build());

                // 处理关闭智能体 复诊跟踪和复诊提醒
                aiHandler.doHandleCloseIntelligentFollowup(ucDoctorId, ucPatientId);

                return vo;
            } catch (Exception e) {
                log.error("处理患者发起问诊异常", e);
                // 发生异常要回滚时需要将redis清空
                if (redisTemplate.hasKey(redisKey)) {
                    log.info("清空redisKey:{}", redisKey);
                    redisTemplate.delete(redisKey);
                }
                throw new BusinessException("处理患者发起问诊异常，开始回滚并清空redis");
            }
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    @Transactional
    public CommonResponse<SimpleCureConsultVO> patientStartPhoneConsult(PatientStartConsultDTO dto) {
        // 校验参数
        checkStartConsult(dto);

        // 获取电话咨询服务配置
        ConsultFeeConfigEntity config = validateAndGetConsultConfig(dto.getConsultConfigId());

        // 问诊参数
        ConsultParamDTO params = buildConsultParam(dto, config, com.drstrong.health.common.enums.ConsultSourceEnum.PHONE_CONSULTATION.getValue());

        // 保存问诊
        CommonResponse<SimpleCureConsultVO> response = handlePatientStartNotFree(params);

        // 保存病情咨询
        MedicalConditionDescriptionEntity descriptionEntity = saveConditionDescription(dto, response.getData());

        //保存预约信息
        ConsultReservationInfo consultReservationInfo = buildConsultReservationInfo(dto, response.getData());
        consultReservationInfo.setMedicalConditionDescriptionId(Optional.ofNullable(descriptionEntity).map(MedicalConditionDescriptionEntity::getId).orElse(0L));
        consultReservationInfoService.save(consultReservationInfo);

        return response;
    }

    @Override
    public CommonResponse<SimpleCureConsultVO> patientStartVideoConsult(PatientStartConsultDTO dto) {
        // 校验参数
        checkStartConsult(dto);

        // 获取视频咨询服务配置
        ConsultFeeConfigEntity config = validateAndGetConsultConfig(dto.getConsultConfigId());

        // 问诊参数
        ConsultParamDTO params = buildConsultParam(dto, config, com.drstrong.health.common.enums.ConsultSourceEnum.VIDEO_CONSULTATION.getValue());

        // 保存问诊
        CommonResponse<SimpleCureConsultVO> response = handlePatientStartNotFree(params);

        // 保存病情咨询
        MedicalConditionDescriptionEntity descriptionEntity = saveConditionDescription(dto, response.getData());

        //保存预约信息
        ConsultReservationInfo consultReservationInfo = buildConsultReservationInfo(dto, response.getData());
        consultReservationInfo.setMedicalConditionDescriptionId(Optional.ofNullable(descriptionEntity).map(MedicalConditionDescriptionEntity::getId).orElse(0L));
        consultReservationInfoService.save(consultReservationInfo);

        return response;
    }

    private CommonResponse<SimpleCureConsultVO> handlePatientStartNotFree(ConsultParamDTO params) {
        Long ucDoctorId = params.getUcDoctorId();
        Long ucPatientId = params.getUcPatientId();
        String groupId = params.getGroupId();

        params.setCreatorType(BusinessConstant.CreatorType.PATIENT);
        // 创建问诊记录 状态为待支付 并存redis
        CureConsult cureConsult = saveConsultAndSetRedis(params);

        Long consultId = cureConsult.getId();

        // 创建问诊订单,状态为待支付
        Long consultOrderId = saveConsultOrder(cureConsult);

        // 发送24h延时消息：如果患者24小时未支付，则更新问诊状态为【自动取消】；如果已经生成问诊订单，同时更新问诊订单状态为【已取消】
        ConsultCureMqMsg consultCureMqMsg = ConsultCureMqMsg.builder().consultId(cureConsult.getId()).build();
        mqMessageHandler.sendDelayMsg(_24hPatientNoPaidTopic, null, mqDelayLevelProperties.getPatientNotPay24h(), consultCureMqMsg);

        // 发送1小时延时mq，（提交支付问诊订单）
        ConsultCureMqMsg mqMsg = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendDelayMsg(_1hPatientNoPaidTopic, null, mqDelayLevelProperties.getPatientNotPay1h(), mqMsg);

        // 医生助手da工单：作废上次医生拒绝付费问诊的工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartNotFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);

        //插入咨询配置详情记录
        ConsultFeeConfigDetail consultFeeConfigDetail = ConsultFeeConfigDetail.builder()
                .consultId(cureConsult.getId())
                .freeConfigId(params.getFreeConfigId())
                .type(ConsultFeeRecordTypeEnum.START_CONSULT.getCode())
                .orderNo(cureConsultOrderService.getById(consultOrderId).getOrderNo())
                .duration(params.getDuration())
                .times(params.getTimes())
                .charge(params.getConsultPrice().longValue())
                .createdAt(LocalDateTime.now())
                .createdBy(cureConsult.getPatientId())
                .changedAt(LocalDateTime.now())
                .changedBy(cureConsult.getPatientId())
                .build();
        consultFeeConfigDetailMapper.insert(consultFeeConfigDetail);

        SimpleCureConsultVO vo = new SimpleCureConsultVO();
        vo.setConsultId(consultId);
        vo.setConsultOrderId(consultOrderId);
        return CommonResponse.success(vo);
    }


    @Override
    public CureConsult handleCallBackBind(ConsultParamDTO params) {
        log.info("问诊支付回调同步问诊信息入参：{}", params);
        // 创建问诊记录 状态为待支付 并存redis
        CureConsult cureConsult = saveConsultAndSetRedis(params);
        return cureConsult;
    }

    private Long saveConsultOrder(CureConsult cureConsult) {
        if (cureConsult.getPrice() == 0) {
            // 免费问诊暂时不生成订单
            return null;
        }

        // 付费问诊生成订单  未支付时暂时不写支付方式
        ResponseVO<Map<String, String>> orderSnResponseVO = payFeign.getOrderSn(BusiConstant.MESSAGE_CONSULT_ORDERSN);
        if (orderSnResponseVO.getCode() != 0) {
            throw new BusinessException("生成订单号失败");
        }
        String orderNo = orderSnResponseVO.getData().get(0).get("orderSn");

        CureConsultOrder newConsultOrder = new CureConsultOrder();
        newConsultOrder.setConsultId(cureConsult.getId());
        newConsultOrder.setOrderNo(orderNo);
        newConsultOrder.setShouldPayAmount(cureConsult.getPrice());
        newConsultOrder.setPayStatus(BusinessConstant.PayStatus.TO_BE_PAID);

        newConsultOrder.setCreatedBy(cureConsult.getPatientId());
        newConsultOrder.setChangedBy(cureConsult.getPatientId());
        cureConsultOrderService.save(newConsultOrder);
        log.info("创建问诊订单成功：{}", newConsultOrder);
        return newConsultOrder.getId();
    }

    private CureConsultOrderRelation saveCureConsultOrderRelation(Long ucDoctorId, Long ucPatientId) {
        Wrapper<CureConsultOrderRelation> queryWrapper = Wrappers.<CureConsultOrderRelation>lambdaQuery()
                .eq(CureConsultOrderRelation::getPatientId, ucPatientId)
                .eq(CureConsultOrderRelation::getDoctorId, ucDoctorId)
                .orderByDesc(CureConsultOrderRelation::getId)
                .last("limit 1");
        CureConsultOrderRelation consultOrderRelation = cureConsultOrderRelationService.getOne(queryWrapper);

        if (Objects.nonNull(consultOrderRelation)) {
            long createTime = consultOrderRelation.getCreatedAt().getTime();
            //超过一小时则重新生成
            if ((createTime + 60 * 60 * 1000 - System.currentTimeMillis()) < 0) {
                consultOrderRelation = null;
            }
        }

        if (consultOrderRelation != null) {
            log.info("get old consult order success：{}", consultOrderRelation);
            return consultOrderRelation;
        }

        SimpleConsultChargeVO doctorFee = chargeService.getDoctorFeeByUcId(ucDoctorId, ucPatientId);
        if (doctorFee.getCharge() == 0) {
            throw new BusinessException("当前医生无需付费，请刷新页面后重试");
        }

        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Ensure.that(doctorVO).isNotNull().orThrowBusinessException("未查询到医生信息");
        Result<Long> patientIdResult = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
        Long patientId = Optional.ofNullable(patientIdResult).map(Result::getData).orElseThrow(() -> new BusinessException("未查询到患者信息"));

        Date now = new Date();
        CureConsultOrderRelation cureConsultOrderRelation = new CureConsultOrderRelation();


        cureConsultOrderRelation.setCreatorType(BusinessConstant.CreatorType.PATIENT);
        cureConsultOrderRelation.setDoctorId(ucDoctorId);
        cureConsultOrderRelation.setPatientId(ucPatientId);

        cureConsultOrderRelation.setConsultType(0);
        cureConsultOrderRelation.setPrice(doctorFee.getCharge());
//        cureConsultOrderRelation.setGroupId(params.getGroupId());
        cureConsultOrderRelation.setCreatedBy(ucPatientId);
        cureConsultOrderRelation.setChangedBy(ucPatientId);
        cureConsultOrderRelation.setCreatedAt(now);
        cureConsultOrderRelation.setChangedAt(now);
        cureConsultOrderRelation.setOldPatientId(patientId);
        cureConsultOrderRelation.setAgencyId(doctorVO.getAgencyId());
        cureConsultOrderRelation.setFree(BusinessConstant.IsFree.NO_FREE);

        cureConsultOrderRelation.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_CONSULTED);


        // 付费问诊生成订单  未支付时暂时不写支付方式
        ResponseVO<Map<String, String>> orderSnResponseVO = payFeign.getOrderSn(BusiConstant.MESSAGE_CONSULT_ORDERSN);
        if (orderSnResponseVO.getCode() != 0) {
            throw new BusinessException("生成订单号失败");
        }
        String orderNo = orderSnResponseVO.getData().get(0).get("orderSn");

        cureConsultOrderRelation.setOrderNo(orderNo);
        cureConsultOrderRelation.setShouldPayAmount(doctorFee.getCharge());
        cureConsultOrderRelation.setPayStatus(BusinessConstant.PayStatus.TO_BE_PAID);

        try {
            cureConsultOrderRelationService.save(cureConsultOrderRelation);
        } catch (Exception e) {
            log.info("创建问诊临时信息失败：ucDoctorId：{}， ucPatientId：{}", ucDoctorId, ucPatientId, e);
            throw new BusinessException("请刷新页面重试");
        }
        log.info("创建问诊临时信息成功：{}", cureConsultOrderRelation);
        return cureConsultOrderRelation;
    }

    private CureConsult saveConsultAndSetRedis(ConsultParamDTO params) {
        Long ucDoctorId = params.getUcDoctorId();
        Long ucPatientId = params.getUcPatientId();

        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Ensure.that(doctorVO).isNotNull().orThrowBusinessException("未查询到医生信息");
        Result<Long> patientIdResult = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
        Long patientId = Optional.ofNullable(patientIdResult).map(Result::getData).orElseThrow(() -> new BusinessException("未查询到患者信息"));

        // 创建问诊
        Date now = new Date();
        CureConsult cureConsult = new CureConsult();
        if (params.getPatientProfileId() == null || params.getPatientProfileId() <= 0) {
            params.setPatientProfileId(checkPatientProfileId(null, ucPatientId));
        }
        cureConsult.setPatientProfileId(params.getPatientProfileId());
        if (params.getConsultSource() != null) {
            cureConsult.setConsultSource(params.getConsultSource());
        }
        cureConsult.setCreatorType(params.getCreatorType());
        cureConsult.setDoctorId(ucDoctorId);
        cureConsult.setPatientId(ucPatientId);
        cureConsult.setConsultType(params.getConsultType());
        if (ObjectUtil.equals(params.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
            cureConsult.setRemainDuration(params.getDuration() * 60);
        }
        cureConsult.setPrice(params.getConsultPrice());
        cureConsult.setGroupId(params.getGroupId());
        cureConsult.setCreatedBy(ucPatientId);
        cureConsult.setChangedBy(ucPatientId);
        cureConsult.setCreatedAt(now);
        cureConsult.setChangedAt(now);

        cureConsult.setOriginalTimes(params.getTimes());
        cureConsult.setRemainTimes(params.getTimes());
        cureConsult.setDuration(params.getDuration());
        cureConsult.setFreeConfigId(params.getFreeConfigId());

        cureConsult.setOldPatientId(patientId);
        cureConsult.setAgencyId(doctorVO.getAgencyId());
        // 是否免费标识
        boolean flag = params.isFree();
        cureConsult.setFree(flag ? BusinessConstant.IsFree.FREE : BusinessConstant.IsFree.NO_FREE);

        switch (params.getCreatorType()) {
            case BusinessConstant.CreatorType.DOCTOR_ASSISTANT:
                cureConsult.setDoctorAssistantId(params.getUcDoctorAssistantId());
                // 医助发起问诊： 免费 待接诊   付费 待支付
                if (flag) {
                    cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
                    cureConsult.setStartTime(now);
                } else {
                    cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_CONSULTED);
                }
                break;
            case BusinessConstant.CreatorType.PATIENT:
                // 患者发起问诊： 免费 待接诊   付费 待支付
                if (flag) {
                    cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
                    cureConsult.setStartTime(now);
                } else {
                    cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_CONSULTED);
                }
                break;
            case BusinessConstant.CreatorType.DOCTOR:
                if (flag) {
                    // 医生发起问诊： 免费 进行中  免费问诊：开始时间就是问诊创建的时间；付费问诊(不使用服务包)：开始时间是支付成功后的时间
                    cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.CONSULTING);
                    cureConsult.setStartTime(now);
                } else {
                    // 付费 待支付
                    cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.TO_BE_CONSULTED);
                }
                break;
            default:
                break;
        }
        this.saveAndSendWorkOrder(cureConsult);

        // 设置redis
        Consult redisConsult = new Consult();
        Long consultId = cureConsult.getId();
        params.setConsultId(consultId);
        redisConsult.setConsultId(consultId);
        redisConsult.setConsultPrice(cureConsult.getPrice());
        redisConsult.setConsultType(cureConsult.getConsultType());
        redisConsult.setConsultStatus(cureConsult.getConsultStatus());
        redisConsult.setConsultTimeStamp(now.getTime());
        if (params.isDoctorAssistantStart()) {
            redisConsult.setCreatorType(BusinessConstant.CreatorType.DOCTOR_ASSISTANT);
        } else {
            redisConsult.setCreatorType(BusinessConstant.CreatorType.PATIENT);
        }
        log.info("保存问诊信息到redis, redisKey:{}, value:{}", params.getConsultRedisKey(), redisConsult);
        redisTemplate.opsForHash().putAll(params.getConsultRedisKey(), JacksonUtils.beanToMap(redisConsult));
        if (cureConsult.getConsultStatus() == BusinessConstant.ConsultStatus.CONSULTING) {
            // 问诊中 设置24小时过期时间
            redisTemplate.expire(params.getConsultRedisKey(), BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
        } else {
            // 其他情况，设置48小时，因为待接诊需要48小时
            redisTemplate.expire(params.getConsultRedisKey(), BusinessConstant.CONSULT_ACCEPT_EFFECTIVE_HOURS, TimeUnit.HOURS);
        }
        // 发送失效复诊提醒MQ
        doctorAssistantMqHandler.sendReminderInvalidEvent(cureConsult.getPatientId(), cureConsult.getDoctorId(), 1);
        return cureConsult;
    }

    private CommonResponse<SimpleCureConsultVO> handlePatientStartFree(ConsultParamDTO params) {
        Long ucPatientId = params.getUcPatientId();
        Long ucDoctorId = params.getUcDoctorId();
        String groupId = params.getGroupId();
        params.setCreatorType(BusinessConstant.CreatorType.PATIENT);
        //  创建问诊记录，状态为待接诊
        CureConsult cureConsult = saveConsultAndSetRedis(params);
        // 患者发起问诊埋点
        List<String> list = getRoleNameById(ucDoctorId, ucPatientId);
        //拼接语句，格式为某某患者向某某医生发起问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
        String eventDetail = String.format("%s患者向%s医生发起问诊", list.get(1), list.get(0));
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.PATIENT, EventTraceConstant.CONSULT_TRACE_TYPE_START);
        Long consultId = cureConsult.getId();
        params.setConsultId(consultId);

        // 创建支付订单，状态为支付完成
        saveConsultOrder(cureConsult);

        // 发送im消息提醒（患者免支付发起免费问诊）
        sendToAcceptMsg(params);

        // 发送导诊咨询接诊提示
        try {
            sendToGuideMsg(ucDoctorId, ucPatientId, consultId, groupId);
        } catch (Exception e) {
            log.error("发送导诊消息参数异常ucDoctorId:{}, ucPatientId:{}, consultId:{}, groupId:{} ", ucDoctorId, ucPatientId, consultId, groupId, e);
        }

        // 解除禁言
        log.info("startConsult调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", ucPatientId, groupId);
        CommonResponse<Void> response = imServiceApi.unblockUserSendMsgToGroup(ucPatientId, groupId);
        log.info("startConsult调用im服务解除禁言，返回值：[{}]", response);

        // 发送接诊倒计时提醒mq 47小时
        ConsultCureMqMsg remindMq = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendSelfDefineDelayMsg(_47hDoctorNotAcceptTopic, null, mqDelayLevelProperties.getDoctorNotAccept47h(), remindMq);

        // 发送未接诊自动关闭mq 48小时自动结束
        ConsultCureMqMsg autoCloseMq = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendSelfDefineDelayMsg(_48hDoctorAcceptTimeOutTopicNew, null, mqDelayLevelProperties.getDoctorNotAccept48h(), autoCloseMq);

        // 医生助手da工单：患者发起免费问诊后，医生1小时未接诊
        doctorAssistantMqHandler.doctor1hNotAcceptConsultWhenPatientStartFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);
        // 医生助手da工单：作废上次医生拒绝免费问诊的工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);

        // 医助代患者发起免费问诊后，生成医生【待接诊】待办
        doctorAssistantMqHandler.generateDoctorAcceptConsultBacklog(cureConsult);

        //待接诊工单15min分钟延迟MQ
        CureNoReceptionMqMsg cureNoReceptionMqMsg = CureNoReceptionMqMsg.builder().consultId(consultId).ucDoctorId(ucDoctorId).groupId(params.getGroupId()).build();
        mqMessageHandler.sendSelfDefineDelayMsg(cureNoReceptionMessageTopic, null,
                cureNoReceptionMessageSecondTestUcDoctorId.contains(ucDoctorId) ? cureNoReceptionMessageSecondTest : cureNoReceptionMessageSecond, cureNoReceptionMqMsg);

        CureNoReceptionMqMsg cureNoReceptionMqMsgNew = BeanUtil.toBean(cureNoReceptionMqMsg, CureNoReceptionMqMsg.class);
        cureNoReceptionMqMsgNew.setMessageId(UUID.randomUUID().toString());
        doctorAssistantMqHandler.sendCureNoReceptionToDa(cureNoReceptionMqMsgNew);

        SimpleCureConsultVO vo = new SimpleCureConsultVO();
        vo.setConsultId(consultId);

        if (consultMessageSwitch) {
            try {
                if (Objects.nonNull(params.getSendConsultMessage()) && params.getSendConsultMessage()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("toPatient", consultMessage);
                    map.put("toDoctor", consultMessage);
                    map.put("toBd", consultMessage);
                    map.put("toDa", consultMessage);
                    imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(String.valueOf(MsgTypeEnum.PATIENT_SCAN_DOCTOR_QR_CODE.getBusinessType())), map);
                }
            } catch (Exception e) {
                log.error("调用im发送防疫消息异常,patientId：[{}]，groupId：[{}]", ucPatientId, groupId, e);
            }
        }

        // 发生卡片消息 就诊人
        consultHandler.sendImCardPatientProfileMediaConsultation(cureConsult);

        return CommonResponse.success(vo);
    }

    private void sendToAcceptMsg(ConsultParamDTO params) {
        // 免费系统消息  50004   付费需要支付完成之后再发
        if (params.isFree()) {
            System50ConsultMsg system50Msg = new System50ConsultMsg();
            String toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-free-consult.doctor");
            String toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-free-consult.patient");
            String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-free-consult.bd");
            String toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-free-consult.da");
            system50Msg.setToPatient(toPatient);
            system50Msg.setToDoctor(toDoctor);
            system50Msg.setToBd(toBd);
            system50Msg.setToDa(toDa);
            system50Msg.setConsultId(params.getConsultId());
            String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(params.getUcDoctorId());
            system50Msg.setExt(ext);
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(params.getGroupId())
                    .msgType(String.valueOf(MsgTypeEnum.PATIENT_START_FREE_CONSULT.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        }
    }

    @Override
    public CommonResponse<List<ConsultFeesVO>> getPatientConsultFees(Long ucDoctorId, Long patientId) {
        log.info("getPatientConsultFees, ucDoctorId: [{}], patientId: [{}]", ucDoctorId, patientId);
        //接口加入白名单，存在请求头丢失，暂时去除角色校验逻辑
        Long ucPatientId = -99L;
        if (patientId != 0) {
            List<PatientIdVO> listResult = patientFacade.selectUcPatientIdsByPatientIds(ListUtil.list(true, patientId)).getData();
            if (CollectionUtils.isEmpty(listResult)) {
                return CommonResponse.fail("获取患者信息失败");
            }
            ucPatientId = listResult.get(0).getUcPatientId();
        }

        List<ConsultFeesVO> vos = Lists.newArrayList();

        // 获取图文咨询费用配置信息
        ConsultFeesVO graphicConsultFeesVO = buildConsultFeeByGraphic(ucDoctorId, ucPatientId);
        if (ObjectUtil.isNotNull(graphicConsultFeesVO)) {
            vos.add(graphicConsultFeesVO);
        }

        // 获取电话咨询费用配置信息
        ConsultFeesVO phoneConsultFeesVO = buildConsultFeeByPhone(ucDoctorId, ucPatientId);
        if (ObjectUtil.isNotNull(phoneConsultFeesVO)) {
            vos.add(phoneConsultFeesVO);
        }

        // 获取视频咨询费用配置信息
        ConsultFeesVO videoConsultFeesVO = buildConsultFeeByVideo(ucDoctorId, ucPatientId);
        if (ObjectUtil.isNotNull(videoConsultFeesVO)) {
            vos.add(videoConsultFeesVO);
        }


        // 查询是否被拉黑
        List<PatientPersonalDoctor> list = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getUcDoctorId, ucDoctorId).eq(PatientPersonalDoctor::getPatientId, patientId));
        if (!CollectionUtils.isEmpty(list)) {
            Integer relationFlag = list.get(0).getRelationFlag();
            // 赋值拉黑信息
            vos.forEach(vo -> vo.setBlockFlag(relationFlag == 1));
        }

        return CommonResponse.success(vos);
    }

    /**
     * 获取视频咨询费用配置信息
     */
    private ConsultFeesVO buildConsultFeeByVideo(Long ucDoctorId, Long ucPatientId) {
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue())
                .build();
        // 视频咨询没有兜底费用方案
        List<CureConsultFeeResponse> cureConsultFeeResponseList = consultFeeConfigFacade.queryVideoConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest);
        if (CollectionUtil.isEmpty(cureConsultFeeResponseList)) {
            return null;
        }
        CureConsultFeeResponse consultFeeResponse = cureConsultFeeResponseList.get(0);
        ConsultFeesVO vo = ConsultFeesVO.builder()
                .consultType(ConsultTypeEnum.AUDIO_VIDEO.getValue())
                .doctorId(ucDoctorId)
                .patientId(ucPatientId)
                .consultFeeConfigId(consultFeeResponse.getConsultFeeConfigId())
                .times(consultFeeResponse.getTimes())
                .duration(consultFeeResponse.getDuration())
                .charge(consultFeeResponse.getCharge().intValue())
                // 无首诊免费逻辑
                .firsCureFree(1)
                .build();
        // 查询医生的视频咨询文案
        String videoConsultGuideContent = doctorFeignPlus.queryDoctorVideoConsultGuideContent(null, ucDoctorId);
        vo.setConsultGuideContent(videoConsultGuideContent);
        return vo;
    }

    /**
     * 查询图文咨询费用配置信息
     */
    private ConsultFeesVO buildConsultFeeByGraphic(Long ucDoctorId, Long ucPatientId) {
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                .build();
        CureConsultFeeResponse consultFeeResponse = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest).get(0);
        ConsultFeesVO vo = ConsultFeesVO.builder()
                .doctorId(ucDoctorId)
                .patientId(ucPatientId)
                .consultFeeConfigId(consultFeeResponse.getConsultFeeConfigId())
                .times(consultFeeResponse.getTimes())
                .duration(consultFeeResponse.getDuration())
                .charge(consultFeeResponse.getCharge().intValue())
                .build();
        vo.setConsultType(ConsultTypeEnum.IMAGE_TEXT.getValue());
        if (drConsultChargeGlobalService.checkFirstConsult(ucDoctorId, ucPatientId, null)) {
            log.info("首诊免费 ucDoctorId:{} ucPatientId:{}", ucDoctorId, ucPatientId);
            vo.setFirsCureFree(0);
        } else {
            vo.setFirsCureFree(1);
        }
        // 查询医生的图文咨询文案
        String consultGuideContent = doctorFeignPlus.queryDoctorConsultGuideContent(null, ucDoctorId);
        vo.setConsultGuideContent(consultGuideContent);
        return vo;
    }

    /**
     * 获取电话咨询费用配置信息
     */
    private ConsultFeesVO buildConsultFeeByPhone(Long ucDoctorId, Long ucPatientId) {
        CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue())
                .build();
        // 电话咨询没有兜底费用方案
        List<CureConsultFeeResponse> cureConsultFeeResponseList = consultFeeConfigFacade.queryPhoneConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest);
        if (CollectionUtil.isEmpty(cureConsultFeeResponseList)) {
            return null;
        }
        CureConsultFeeResponse consultFeeResponse = cureConsultFeeResponseList.get(0);
        ConsultFeesVO vo = ConsultFeesVO.builder()
                .consultType(ConsultTypeEnum.PHONE_CONSULT.getValue())
                .doctorId(ucDoctorId)
                .patientId(ucPatientId)
                .consultFeeConfigId(consultFeeResponse.getConsultFeeConfigId())
                .times(consultFeeResponse.getTimes())
                .duration(consultFeeResponse.getDuration())
                .charge(consultFeeResponse.getCharge().intValue())
                // 无首诊免费逻辑
                .firsCureFree(1)
                .build();
        // 查询医生的电话咨询文案
        String phoneConsultGuideContent = doctorFeignPlus.queryDoctorPhoneConsultGuideContent(null, ucDoctorId);
        vo.setConsultGuideContent(phoneConsultGuideContent);
        return vo;
    }

    /**
     * 发送医生接诊系统消息
     *
     * @param doctorId
     * @param patientId
     * @param groupId
     * @return
     * @author lx
     * @date 2021/12/28 10:24
     */
    private void sendAcceptConsultSystemMsgToGroup(Long doctorId, Long patientId, String groupId) {
        //获取医生和患者姓名信息
        UserHandler.NameVO nameVO = userHandler.getNameInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);
        String doctorName = nameVO.getDoctorName();
        String patientName = nameVO.getPatientName();
        System50Msg system50Msg = new System50Msg();
        String toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.patient"), doctorName);
        String toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.doctor");
        String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.bd");
        String toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.da"), patientName, doctorName);

        // 4. 批量查询医生团队马甲信息
        try {
            log.info("发送系统消息医生接诊 50012 查询医生团队马甲信息, doctorId={}, patientId={}, groupId={}", doctorId, patientId, groupId);
            List<DoctorTeamVestResponse> result = doctorFacade.batchDoctorTeamVest(Arrays.asList(new DoctorTeamVestRequest(doctorId, patientId, groupId))).getData();
            if (CollectionUtil.isNotEmpty(result)) {
                if (result.get(0).isHasVest() && StrUtil.isNotEmpty(result.get(0).getDoctorTeamName())) {
                    String doctorTeamName = result.get(0).getDoctorTeamName();
                    toPatient = doctorTeamName + "的" + toPatient;
                }
            }
            log.info("发送系统消息医生接诊 50012 查询医生团队马甲信息成功, toPatient={}", toPatient);
        } catch (Exception e) {
            log.error("发送系统消息医生接诊 50012 查询医生团队马甲信息异常, doctorId={}, patientId={}, groupId={}", doctorId, patientId, groupId, e);
        }


        system50Msg.setToPatient(toPatient);
        system50Msg.setToDoctor(toDoctor);
        system50Msg.setToBd(toBd);
        system50Msg.setToDa(toDa);
        String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
        system50Msg.setExt(ext);
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.START_CONSULT));
        CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                .groupId(groupId)
                .msgType(String.valueOf(MsgTypeEnum.DOCTOR_ACCEPT_CONSULT.getBusinessType()))
                .bodyMap(bodyMap)
                .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.START_CONSULT))
                .build();
        imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
    }

    /**
     * 发送拒诊系统消息
     *
     * @param groupId   群组id
     * @param patientId 患者用户中心id
     * @param doctorId  医生用户中心id
     * @param free      付费还是免费
     * @return
     * @author lx
     * @date 2021/12/24 9:53
     */
    private void sendRejectConsultSystemMsgToGroup(Long doctorId, Long patientId, String groupId, Integer free, Date remindTime, String rejectReason, Integer consultType) {
        rejectReason = StringUtils.isEmpty(rejectReason) ? "无" : rejectReason;
        //获取医生和患者姓名信息
        UserHandler.NameVO nameVO = userHandler.getNameInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);
        String doctorName = nameVO.getDoctorName();
        String patientName = nameVO.getPatientName();
        System50Msg system50Msg = new System50Msg();
        String toPatient = "";
        String toDoctor = "";
        String toBd = "";
        String toDa = "";
        Map<String, Object> extMap = new HashMap<>();
        // 扩展字段放入医生信息
        extMap.putAll(userHandler.getDoctorInfoMapByUcDoctorId(doctorId));
        if (ObjectUtil.equals(consultType, ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            if (BusinessConstant.IsFree.FREE == free) {
                if (remindTime == null) {
                    toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.patient");
                    toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.doctor"), patientName);
                    toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.bd"), rejectReason);
                    toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.da"), rejectReason);

                } else {
                    String remindTimeStr = DateUtil.format(remindTime, BusinessConstant.CHINESE_MD_FORMAT);
                    toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.remind-time.patient"), remindTimeStr);
                    toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.remind-time.doctor"), patientName, remindTimeStr);
                    toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.remind-time.bd"), remindTimeStr);
                    toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-free-consult.remind-time.da"), remindTimeStr);
                    // 扩展字段放入要处理的时间内容的客户端样式
                    extMap.putAll(ClientStyleUtil.getBoldBlackClientStyleMap(remindTimeStr));
                }
                system50Msg.setExt(JacksonUtils.toJsonString(extMap));
                system50Msg.setToPatient(toPatient);
                system50Msg.setToDoctor(toDoctor);
                system50Msg.setToBd(toBd);
                system50Msg.setToDa(toDa);
                Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
                bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
                CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                        .groupId(groupId)
                        .msgType(String.valueOf(MsgTypeEnum.DOCTOR_REJECT_FREE_CONSULT.getBusinessType()))
                        .bodyMap(bodyMap)
                        .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                        .build();
                imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
            } else {
                if (remindTime == null) {
                    toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.patient"), doctorName);
                    toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.doctor"), patientName);
                    toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.bd"), rejectReason);
                    toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.da"), rejectReason);
                } else {
                    String remindTimeStr = DateUtil.format(remindTime, BusinessConstant.CHINESE_MD_FORMAT);
                    toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.remind-time.patient"), doctorName, remindTimeStr);
                    toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.remind-time.doctor"), patientName, remindTimeStr);
                    toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.remind-time.bd"), remindTimeStr);
                    toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-consult.remind-time.da"), remindTimeStr);
                    // 扩展字段放入要处理的时间内容的客户端样式
                    extMap.putAll(ClientStyleUtil.getBoldBlackClientStyleMap(remindTimeStr));
                }
                system50Msg.setExt(JacksonUtils.toJsonString(extMap));
                system50Msg.setToPatient(toPatient);
                system50Msg.setToDoctor(toDoctor);
                system50Msg.setToBd(toBd);
                system50Msg.setToDa(toDa);
                Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
                bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
                CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                        .groupId(groupId)
                        .msgType(String.valueOf(MsgTypeEnum.DOCTOR_REJECT_CONSULT.getBusinessType()))
                        .bodyMap(bodyMap)
                        .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                        .build();
                imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
            }
        } else if (ObjectUtil.equals(consultType, ConsultTypeEnum.PHONE_CONSULT.getValue()) || ObjectUtil.equals(consultType, ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            String consultTypeStr = ObjectUtil.equals(consultType, ConsultTypeEnum.PHONE_CONSULT.getValue()) ? ConsultCommonConstant.PHONE_CONSULT_TYPE_STR : ConsultCommonConstant.VIDEO_CONSULT_TYPE_STR;
            if (remindTime == null) {
                toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-video-consult.patient"), consultTypeStr);
                toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-video-consult.doctor"), patientName, consultTypeStr);
                toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-consult.bd"), rejectReason);
                toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-consult.da"), rejectReason);
            } else {
                String remindTimeStr = DateUtil.format(remindTime, BusinessConstant.CHINESE_MD_FORMAT);
                toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-video-consult.remind-time.patient"), consultTypeStr, remindTimeStr);
                toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-video-consult.remind-time.doctor"), patientName, consultTypeStr, remindTimeStr);
                toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-consult.remind-time.bd"), remindTimeStr);
                toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-reject-phone-consult.remind-time.da"), remindTimeStr);
                // 扩展字段放入要处理的时间内容的客户端样式
                extMap.putAll(ClientStyleUtil.getBoldBlackClientStyleMap(remindTimeStr));
            }
            system50Msg.setExt(JacksonUtils.toJsonString(extMap));
            system50Msg.setToPatient(toPatient);
            system50Msg.setToDoctor(toDoctor);
            system50Msg.setToBd(toBd);
            system50Msg.setToDa(toDa);
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.DOCTOR_REJECT_CONSULT.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        }
    }

    @Override
    public CommonResponse<PageResult<ConsultEvaluationVO>> pageConsultWithEval(Integer current, Integer size, Long ucDoctorId, Long ucPatientId) {

        List<ConsultEvaluationVO> resultList = new ArrayList<>();
        Page<CureConsult> page = new Page<>(current, size);
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(Objects.nonNull(ucDoctorId), CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .orderByDesc(CureConsult::getId);
        IPage<CureConsult> consultPage = this.page(page, queryWrapper);
        List<CureConsult> records = consultPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(resultList, (int) consultPage.getTotal(), current, size));
        }

        // 处理医生和患者姓名
        Set<Long> doctorIds = records.stream().map(CureConsult::getDoctorId).collect(Collectors.toSet());
        Set<Long> patientIds = records.stream().map(CureConsult::getPatientId).collect(Collectors.toSet());
        Map<Long, CureDoctorVO> doctorVOMap = userHandler.selectDoctorVOMapByUcDoctorIds(new ArrayList<>(doctorIds));
        Map<Long, CurePatientVO> patientVOMap = userHandler.selectPatientVOMapByUcPatientIds(new ArrayList<>(patientIds));

        // 处理支付状态
        List<Long> consultIds = records.stream().map(CureConsult::getId).collect(Collectors.toList());
        Map<Long, ConsultPayInfoDTO> consultPayInfoMap = cureConsultOrderService.getConsultPayInfoMap(consultIds);

        // 处理评价
        Map<Long, ConsultEvaluationDTO> consultEvaluationMap = efEvaluationService.getConsultEvaluationMapByConsultIds(consultIds);

        // 查询就诊人信息
        List<PatientProfileCommonVO> profileCommonVOS = patientFeignPlus.listPatientProfileCommonBatch(new PatientProfileListCommonDTO()
                .setUcPatientIds(records.stream().map(CureConsult::getPatientId).distinct().collect(Collectors.toList())));

        for (CureConsult record : records) {
            Long consultId = record.getId();

            ConsultEvaluationVO evaluationVO = new ConsultEvaluationVO();
            BeanUtils.copyProperties(record, evaluationVO);
            String doctorName = Optional.ofNullable(doctorVOMap)
                    .map(map -> map.get(record.getDoctorId()))
                    .map(CureDoctorVO::getName)
                    .orElse("");
            evaluationVO.setDoctorName(doctorName);
            String patientName = Optional.ofNullable(patientVOMap)
                    .map(map -> map.get(record.getPatientId()))
                    .map(CurePatientVO::getName)
                    .orElse("");
            evaluationVO.setPatientName(patientName);

            String consultStatusStr = String.valueOf(record.getConsultStatus());
            if (consultStatusStr.startsWith("2")) {
                evaluationVO.setConsultStatus(2);
            }

            ConsultEvaluationDTO consultEvaluationDTO = consultEvaluationMap.get(consultId);
            evaluationVO.setEvaluationId(Optional.ofNullable(consultEvaluationDTO).map(ConsultEvaluationDTO::getEvaluationId).orElse(0L));
            evaluationVO.setEvaluateStatus(Optional.ofNullable(consultEvaluationDTO).map(ConsultEvaluationDTO::getEvaluateStatus).orElse(0));
            evaluationVO.setScore(Optional.ofNullable(consultEvaluationDTO).map(ConsultEvaluationDTO::getScore).orElse(BigDecimal.ZERO));
            //设置评价状态、评价时间、
            evaluationVO.setAllStatusByEfEvaluationDTO(consultEvaluationDTO);

            //设置互联网医院
            evaluationVO.setHospital(AgencyNewContant.getNameByCode(record.getAgencyId(), record.getCreatedAt()));

            evaluationVO.setPayStatus(Optional.ofNullable(consultPayInfoMap.get(consultId)).map(ConsultPayInfoDTO::getPayStatus).orElse(0));

            // 设置就诊人信息
            evaluationVO.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(record.getPatientId(), record.getPatientProfileId(), profileCommonVOS));


            // 处理价格，拼接字符串
            StringBuilder builder = new StringBuilder();
            BigDecimal bigDecimal = new BigDecimal((float) record.getPrice() / 100);
            Double realPay = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            String realPayString = Objects.equals(0.00d, realPay) || Objects.equals(0, record.getFree()) ? "免费/" : String.format("%.2f", realPay) + "元/";
            if (ConsultTypeEnum.PHONE_CONSULT.getValue().equals(record.getConsultType()) || ConsultTypeEnum.AUDIO_VIDEO.getValue().equals(record.getConsultType())) {
                builder.append(realPayString)
                        .append(record.getDuration() + "分钟");
            } else {
                builder.append(realPayString)
                        .append(record.getOriginalTimes() == -1L ? "不限次数/" : record.getOriginalTimes() + "次/")
                        .append(record.getDuration() / 60 + "小时");
            }
            evaluationVO.setPriceString(builder.toString());

            resultList.add(evaluationVO);
        }

        setConsultCallRecordFlags(resultList);

        PageResult<ConsultEvaluationVO> pageResult = new PageResult<>(resultList, (int) consultPage.getTotal(), size, current);
        return CommonResponse.success(pageResult);

    }

    private void setConsultCallRecordFlags(List<ConsultEvaluationVO> resultList) {
        // 查询是否有电话咨询记录
        // 1.1获取问诊业务ID
        List<Long> conPhoneIds = resultList.stream().filter(result -> ConsultTypeEnum.PHONE_CONSULT.getValue().equals(result.getConsultType())).map(ConsultEvaluationVO::getId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(conPhoneIds)) {
            TcccInspectionRequest request = TcccInspectionRequest.builder()
                    .businessIdList(conPhoneIds)
                    .businessType(ConsultTypeEnum.PHONE_CONSULT.getValue())
                    .build();
            List<CallDetailRecordVO> consultCallRecords = tcccServiceFeignPlus.findConsultCallRecordListByBusinessIdList(request);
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
            resultList.stream().filter(result -> ConsultTypeEnum.PHONE_CONSULT.getValue().equals(result.getConsultType()))
                    .forEach(evaluationVO -> {
                        if (CollectionUtils.isEmpty(callRecordsByConsultId)) {
                            evaluationVO.setIsCallRecord(0);
                        } else {
                            evaluationVO.setIsCallRecord(callRecordsByConsultId.containsKey(evaluationVO.getId()) ? 1 : 0);
                        }
                    });
        }
        // 查询视频咨询是否有视频记录
        List<ConsultEvaluationVO> videoList = resultList.stream().filter(result -> ConsultTypeEnum.AUDIO_VIDEO.getValue().equals(result.getConsultType())).collect(Collectors.toList());
        List<Long> conVideoIds = videoList.stream().map(ConsultEvaluationVO::getId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(conVideoIds)) {
            // 查询记录
            Map<Long, ConsultReservationInfo> infoMap = consultReservationInfoService.getByConsultIds(conVideoIds)
                    .stream().collect(Collectors.toMap(ConsultReservationInfo::getConsultId, info -> info));
            videoList.stream().forEach(evaluationVO -> {
                ConsultReservationInfo info = infoMap.get(evaluationVO.getId());
                evaluationVO.setIsCallRecord(info == null ? 0 : info.getCommunicationStatus());
            });
        }
        // 对图文咨询的图文记录进行操作（没有图文记录）
        resultList.stream().filter(result -> ConsultTypeEnum.IMAGE_TEXT.getValue().equals(result.getConsultType())).forEach(evaluationVO -> {
            evaluationVO.setIsCallRecord(0);
        });
    }

    @Override
    public CommonResponse<SimpleCureConsultVO> doctorAssistantStartConsult(DoctorAssistantStartConsultDTO dto) {
        Long ucPatientId = dto.getUcPatientId();
        Long ucDoctorAssistantId = dto.getUcDoctorAssistantId();
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genConsultStartKey(dto.getUcDoctorId(), ucPatientId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的请求，请稍后再试");
            return CommonResponse.fail("当前存在正在处理的请求，请稍后再试");
        }

        try {
            Long ucDoctorId = dto.getUcDoctorId();
            // 查询未关闭的问诊，存在则返回对应错误提示语
            List<CureConsult> list = this.getUnclosedConsult(ucDoctorId, ucPatientId, ObjectUtil.isNotNull(dto.getConsultType()) ? dto.getConsultType() : ConsultTypeEnum.IMAGE_TEXT.getValue());
            CureConsult consult = consultDataHandler.repairErrorConsultData(list);
            if (ObjectUtil.isNotNull(consult)) {
                return CommonResponse.fail(getDoctorAssistantStartFailMsg(consult));
            }

            // 查询诊费
            String redisKey = ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                    RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId) : RedisKeyGenerator.genNewConsultKey(consult.getDoctorId(), consult.getPatientId(), consult.getConsultType());
            ConsultParamDTO params = new ConsultParamDTO().setConsultRedisKey(redisKey)
                    .setUcDoctorId(ucDoctorId)
                    .setUcPatientId(ucPatientId)
                    .setUcDoctorAssistantId(ucDoctorAssistantId)
                    .setConsultPrice(0)
                    .setGroupId(dto.getGroupId())
                    .setConsultType(dto.getConsultType())
                    .setDoctorAssistantStart(true);
            SimpleConsultChargeVO doctorFee = chargeService.getDoctorFeeByUcId(ucDoctorId, ucPatientId);
            if (doctorFee != null) {
                params.setConsultPrice(doctorFee.getCharge()).setFree(doctorFee.getCharge() == 0);
            }
            if (!Objects.equals(dto.getPatientDiseaseId(), "0")) {
                params.setPatientDiseaseId(dto.getPatientDiseaseId());
            }
            CommonResponse<SimpleCureConsultVO> vo;
            try {
                if (params.isFree()) {
                    // 处理免费问诊
                    vo = handleDoctorAssistantStartFree(params);
                } else {
                    // 处理收费问诊
                    vo = handleDoctorAssistantStartNotFree(params);
                }
                return vo;
            } catch (Exception e) {
                log.error("处理患者发起问诊异常", e);
                // 发生异常要回滚时需要将redis清空
                if (redisTemplate.hasKey(redisKey)) {
                    log.info("清空redisKey:{}", redisKey);
                    redisTemplate.delete(redisKey);
                }
                throw new BusinessException("处理患者发起问诊异常，开始回滚并清空redis");
            }
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse<CureConsultInfoVO> getCureConsultInfo(Long consultId) {
        Ensure.that(consultId).isNotNull().orThrowBusinessException("问诊ID不能为空！");
        CureConsult cureConsult = this.getById(consultId);
        CureConsultInfoVO returnVo = new CureConsultInfoVO();
        if (cureConsult != null) {
            returnVo.setConsultStatus(cureConsult.getConsultStatus());
            returnVo.setGroupId(cureConsult.getGroupId());
            returnVo.setPrice(cureConsult.getPrice());
            returnVo.setStartDate(cureConsult.getStartTime().getTime());
            returnVo.setEndDate(cureConsult.getEndTime().getTime());
            returnVo.setDoctorId(cureConsult.getDoctorId());
            returnVo.setPatientId(cureConsult.getPatientId());
            Long oldPatientId = cureConsult.getOldPatientId();
            returnVo.setOldPatientId(oldPatientId);
            Result<PatientVO> patientVOResult = patientFacade.selectById(oldPatientId);
            if (Objects.nonNull(patientVOResult) && patientVOResult.isSuccess()) {
                PatientVO patientVO = patientVOResult.getData();
                returnVo.setPatientName(StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
                returnVo.setPatientHeadUrl(patientVO.getHeadUrl());
            }
        }
        return CommonResponse.success(returnVo);
    }

    @Override
    public CommonResponse<List<ReserveDateCountVO>> getFutureVisitAndNumInfo(Long doctorId, Integer queryType) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException("医生ID不能为空！");
        Ensure.that(queryType).isNotNull().orThrowBusinessException("请求端类型不能为空！");
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getId, doctorId);
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);
        List<Date> timeList = CureDateUtils.getAvailableDates(queryType, doctor.getConsultationTime());
        List<ReserveDateCountVO> returnList = new ArrayList<>();
        if (!timeList.isEmpty()) {
            List<ReserveDateCountVO> countList = cureReserveOrderService.getReserveCountInfoByDoctorId(doctorId);
            Integer registerLimit = doctor.getRegisterLimit();
            if (CollectionUtils.isEmpty(countList)) {
                timeList.forEach(l -> {
                    ReserveDateCountVO vo = new ReserveDateCountVO();
                    vo.setReserveDate(l);
                    vo.setCount(0);
                    vo.setRegisterLimit(registerLimit);
                    vo.setReserveDateStr(DateStrUtil.dateDeal(l));
                    vo.setIsFull(Boolean.FALSE);
                    returnList.add(vo);
                });
            } else {
                Map<Date, ReserveDateCountVO> map = countList.stream().collect(Collectors.toMap(ReserveDateCountVO::getReserveDate, t -> t, (t1, t2) -> t1));
                timeList.forEach(l -> {
                    ReserveDateCountVO vo = new ReserveDateCountVO();
                    if (map.containsKey(l)) {
                        BeanUtils.copyProperties(map.get(l), vo);
                    } else {
                        vo.setReserveDate(l);
                        vo.setCount(0);
                    }
                    vo.setRegisterLimit(registerLimit);
                    vo.setReserveDateStr(DateStrUtil.dateDeal(l));
                    //不限号表里存0
                    vo.setIsFull((registerLimit != 0 && vo.getCount() >= registerLimit) ? Boolean.TRUE : Boolean.FALSE);
                    returnList.add(vo);
                });
            }
        }
        return CommonResponse.success(returnList);
    }

    @Override
    public CommonResponse<List<ReserveDateCountVO>> getFutureVisitAndNumInfoV2(Long doctorId, Integer queryType, Long hospitalId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException("医生ID不能为空！");
        Ensure.that(queryType).isNotNull().orThrowBusinessException("请求端类型不能为空！");
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getId, doctorId);
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);

        // 获取出诊时间
        String consultationTime = getConsultationTime(hospitalId, doctor);
        if (StrUtil.isEmpty(consultationTime)) {
            return CommonResponse.success(new ArrayList<>());
        }

        List<Date> timeList = CureDateUtils.getAvailableDates(queryType, consultationTime);
        List<ReserveDateCountVO> returnList = new ArrayList<>();
        if (!timeList.isEmpty()) {
            timeList.forEach(l -> {
                ReserveDateCountVO vo = new ReserveDateCountVO();
                vo.setReserveDate(l);
                vo.setCount(0);
                vo.setRegisterLimit(0);
                vo.setReserveDateStr(DateStrUtil.dateDeal(l));
                vo.setIsFull(Boolean.FALSE);
                returnList.add(vo);
            });
        }
        return CommonResponse.success(returnList);
    }

    private String getConsultationTime(Long hospitalId, Doctor doctor) {
        String consultationTime = doctor.getConsultationTime();
        if (hospitalId != null) {
            // 查询出诊时间
            DrOutpatientInfoListDTO dto = new DrOutpatientInfoListDTO().setUcDoctorId(doctor.getUcUserId()).setHospitalId(hospitalId);
            List<DrOutpatientInfoVO> drOutpatientInfoVOS = doctorFeignPlus.commonListOutpatientInfo(dto);
            if (CollectionUtil.isNotEmpty(drOutpatientInfoVOS)) {
                return drOutpatientInfoVOS.get(0).getConsultationTime();
            }
            if (hospitalId.intValue() != doctor.getHospitalId()) {
                consultationTime = null;
            }
        }
        return consultationTime;
    }

    private CommonResponse<SimpleCureConsultVO> handleDoctorAssistantStartFree(ConsultParamDTO params) {
        Long ucPatientId = params.getUcPatientId();
        Long ucDoctorId = params.getUcDoctorId();
        String groupId = params.getGroupId();
        params.setCreatorType(BusinessConstant.CreatorType.DOCTOR_ASSISTANT);
        //  创建问诊记录，状态为待接诊
        CureConsult cureConsult = saveConsultAndSetRedis(params);
        // 医助发起问诊埋点

        List<String> list = getRoleNameById(ucDoctorId, ucPatientId);
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(cureConsult.getDoctorAssistantId());
        AssertUtils.notTrue(((!daDoctorAssistantVOResult.isSuccess()) || Objects.isNull(daDoctorAssistantVOResult.getData())), "找不到该医助");
        //拼接语句，格式为某某医助向某某患者某某医生发起问诊，医生名和医助，医生 取doctorVOResult和daDoctorAssistantVOResult里面的name字段
        String eventDetailDA = String.format("%s医助向%s患者-%s医生发起问诊", daDoctorAssistantVOResult.getData().getRealName(), list.get(1), list.get(0));
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetailDA, BusinessConstant.CreatorType.DOCTOR_ASSISTANT, EventTraceConstant.CONSULT_TRACE_TYPE_START);
        //患者接受医助发起的免费问诊埋点
        String eventDetailPatient = String.format("%s患者接受%s医助发起问诊", list.get(1), daDoctorAssistantVOResult.getData().getRealName());
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetailPatient, BusinessConstant.CreatorType.PATIENT, EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT);
        Long consultId = cureConsult.getId();
        params.setConsultId(consultId);

        // 创建支付订单，状态为支付完成
        saveConsultOrder(cureConsult);

        // todo 发送im消息提醒（患者免支付发起免费问诊）
        sendToAcceptMsg(params);

        // 解除禁言
        log.info("startConsult调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", ucPatientId, groupId);
        CommonResponse<Void> response = imServiceApi.unblockUserSendMsgToGroup(ucPatientId, groupId);
        log.info("startConsult调用im服务解除禁言，返回值：[{}]", response);

        // 发送接诊倒计时提醒mq 47小时
        ConsultCureMqMsg remindMq = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendSelfDefineDelayMsg(_47hDoctorNotAcceptTopic, null, mqDelayLevelProperties.getDoctorNotAccept47h(), remindMq);

        // 发送未接诊自动关闭mq 48小时自动结束
        ConsultCureMqMsg autoCloseMq = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendSelfDefineDelayMsg(_48hDoctorAcceptTimeOutTopicNew, null, mqDelayLevelProperties.getDoctorNotAccept48h(), autoCloseMq);

        // 医生助手da工单：患者发起免费问诊后，医生1小时未接诊
        doctorAssistantMqHandler.doctor1hNotAcceptConsultWhenPatientStartFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);
        // 医生助手da工单：作废上次医生拒绝免费问诊的工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);

        // 患者支付成功后，生成医生【待接诊】待办
        doctorAssistantMqHandler.generateDoctorAcceptConsultBacklog(cureConsult);

        SimpleCureConsultVO vo = new SimpleCureConsultVO();
        vo.setConsultId(consultId);
        return CommonResponse.success(vo);
    }

    private CommonResponse<SimpleCureConsultVO> handleDoctorAssistantStartNotFree(ConsultParamDTO params) {
        Long ucDoctorId = params.getUcDoctorId();
        Long ucPatientId = params.getUcPatientId();
        String groupId = params.getGroupId();
        params.setCreatorType(BusinessConstant.CreatorType.DOCTOR_ASSISTANT);
        // 创建问诊记录 状态为待支付 并存redis
        CureConsult cureConsult = saveConsultAndSetRedis(params);
        // 医助发起问诊埋点

        List<String> list = getRoleNameById(ucDoctorId, ucPatientId);
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(cureConsult.getDoctorAssistantId());
        AssertUtils.notTrue(((!daDoctorAssistantVOResult.isSuccess()) || Objects.isNull(daDoctorAssistantVOResult.getData())), "找不到该医助");
        //拼接语句，格式为某某医助向某某医生发起问诊，医生名和医助取doctorVOResult和daDoctorAssistantVOResult里面的name字段
        String eventDetail = String.format("%s医助向%s患者-%s医生发起问诊", daDoctorAssistantVOResult.getData().getRealName(), list.get(1), list.get(0));
        consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.DOCTOR_ASSISTANT, EventTraceConstant.CONSULT_TRACE_TYPE_START);
        Long consultId = cureConsult.getId();

        // 创建问诊订单，状态为待支付（免费暂时不生成订单）
        Long consultOrderId = saveConsultOrder(cureConsult);

        if (params.getPatientDiseaseId() != null && !Objects.equals(params.getPatientDiseaseId(), "0")) {
            //选择了发送病历则待发送就医记录保存至表中
            NotFreeConsultSendPatientDisease entity = new NotFreeConsultSendPatientDisease();
            entity.setConsultId(consultId);
            entity.setGroupId(params.getGroupId());
            entity.setPatientDiseaseId(params.getPatientDiseaseId());
            entity.setDoctorAssistantId(params.getUcDoctorAssistantId());
            iNotFreeConsultSendPatientDiseaseService.save(entity);
        }

        // 发送24h延时消息：如果患者24小时未支付，则更新问诊状态为【自动取消】；如果已经生成问诊订单，同时更新问诊订单状态为【已取消】
        ConsultCureMqMsg consultCureMqMsg = ConsultCureMqMsg.builder().consultId(cureConsult.getId()).build();
        mqMessageHandler.sendDelayMsg(_24hPatientNoPaidTopic, null, mqDelayLevelProperties.getPatientNotPay24h(), consultCureMqMsg);

        // 发送1小时延时mq，（提交支付问诊订单）
        ConsultCureMqMsg mqMsg = ConsultCureMqMsg.builder().consultId(consultId).build();
        mqMessageHandler.sendDelayMsg(_1hPatientNoPaidTopic, null, mqDelayLevelProperties.getPatientNotPay1h(), mqMsg);

        // 医生助手da工单：作废上次医生拒绝付费问诊的工单
        doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartNotFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);

        sendSystemMessage(groupId);
        sendPayCardMessage(params, consultId, groupId);

        SimpleCureConsultVO vo = new SimpleCureConsultVO();
        vo.setConsultId(consultId);
        vo.setConsultOrderId(consultOrderId);
        return CommonResponse.success(vo);
    }

    private void sendSystemMessage(String groupId) {
        //给bd，医生助手发送患者未支付消息
        System50Msg system50Msg = new System50Msg();
        String toAll = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-assistant-start-consult");
        system50Msg.setToPatient("");
        system50Msg.setToDoctor(toAll);
        system50Msg.setToBd(toAll);
        system50Msg.setToDa(toAll);
        imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.DOCTOR_ASSISTANT_START_PAY_CONSULT.getBusinessType(), system50Msg);
    }

    private void sendPayCardMessage(ConsultParamDTO params, Long consultId, String groupId) {
        String doctorName = "";
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(params.getUcDoctorId());
        if (result != null && result.getData() != null) {
            doctorName = result.getData().getName();
            Long doctorId = result.getData().getId();
            // 向患者发送支付卡片消息
            String payInfo = PropertiesHolderUtils.getPropertyFromImMsg("msg.pay-info");
            PayInfoMessage payInfoMessage = PayInfoMessage.builder()
                    .consultId(String.valueOf(consultId))
                    .consultType(params.getConsultType())
                    .doctorId(doctorId)
                    .doctorName(doctorName)
                    .price(params.getConsultPrice())
                    .canceled(BusinessConstant.ConsultPayInfoCanceled.CAN_CANCELED)
                    .remark(payInfo)
                    .build();
            imMessageHandler.sendMessageWithGroupId(UserTypeEnum.DOCTOR_ASSISTANT,
                    String.valueOf(doctorId),
                    groupId,
                    MsgTypeEnum.PAYMENT_NOTICE_BY_DOCTOR_ASSISTANT.getBusinessType(),
                    payInfoMessage);
        }
    }

    /**
     * 击开具处方，1已在问诊中，将该预约单和已存在的问诊进行关联，2不在问诊中，生成一个问诊单，将该问诊与预约单关联，
     * 3待接诊状态自动接诊，4待支付状态关闭待支付订单，生成新问诊，5问诊异常时Toast提示系统异常，请重试
     * 234需要做埋点记录，在运营后台问诊记录中可查。
     */
    @Override
    public Long forceGetConsultId(CureReserveOrder reserve) {
        log.info("forceGetConsultId reserve={}", reserve);
        // 先获取当前是否存在问诊  存在则直接返回
        List<CureConsult> list = getUnclosedConsult(reserve.getUcDoctorId(), reserve.getUcPatientId(), ConsultTypeEnum.IMAGE_TEXT.getValue());
        log.info("forceGetConsultId get consulting list={}", list);
        if (CollectionUtils.isEmpty(list)) {
            // 没有问诊中  直接新生成一个预约挂号入口的问诊单
            return this.startReserveConsult(reserve);
        }
        // 直接取最新的一条数据即可
        CureConsult consult = list.get(0);
        // 如果问诊中，直接返回问诊中的id即可
        if (consult.getConsultStatus() == ConsultStatusEnum.CONSULTING.getValue()) {
            return consult.getId();
        }
        // 待接诊时  自动接诊即可
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_ACCEPT.getValue()) {
            // 调用医生自动接诊接口  更新入口为
            CommonResponse<Void> response = this.doctorAcceptConsult(consult.getId());
            AssertUtils.notTrue(!response.isSuccess(), "自动接诊失败，请稍后重试");
            return consult.getId();
        }
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_BE_CONSULTED.getValue()) {
            // 关闭待支付订单
            CommonResponse<Void> response = this.doctorCancelConsult(consult.getId());
            AssertUtils.notTrue(!response.isSuccess(), "关闭待支付订单，请稍后重试");

            // 新生成一个预约挂号入口的问诊单
            return this.startReserveConsult(reserve);
        }
        return null;
    }

    @Override
    public Long startReserveConsult(CureReserveOrder reserve) {
        Long ucPatientId = reserve.getUcPatientId();
        Long ucDoctorId = reserve.getUcDoctorId();
        if (reserve.getPatientProfileId() == null || reserve.getPatientProfileId() <= 0) {
            reserve.setPatientProfileId(checkPatientProfileId(null, ucPatientId));
            log.info("startReserveConsult checkPatientProfileId patientProfileId 为空, 取默认值 patientProfileId={}", reserve.getPatientProfileId());
        }

        String key = RedisKeyGenerator.genConsultStartKey(ucDoctorId, ucPatientId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        AssertUtils.notTrue(absent == null || !absent, "并发创建问诊中，请勿频繁操作");
        try {
            log.info("startReserveConsult reserve={}", reserve);

            // 查询数据库  如果有进行中的则直接返回
            List<CureConsult> list = this.getUnclosedConsult(ucDoctorId, ucPatientId, ConsultTypeEnum.IMAGE_TEXT.getValue());
            CureConsult consult = consultDataHandler.repairErrorConsultData(list);
            if (ObjectUtil.isNotNull(consult)) {
                // 不为空时直接返回
                log.info("存在问诊中的记录，startReserveConsult list={}", list);
                return consult.getId();
            }

            // 如果没有进行中的 则直接创建
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            String groupId = response.getData();
            AssertUtils.notTrue(StringUtils.isEmpty(groupId), "获取群组信息失败");

            // 预约挂号  诊费为0  创建免费问诊
            DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
            Ensure.that(doctorVO).isNotNull().orThrowBusinessException("未查询到医生信息");
            Integer price = 0;
            CureConsult cureConsult = new CureConsult();
            cureConsult.setPatientProfileId(reserve.getPatientProfileId());
            cureConsult.setCreatorType(BusinessConstant.CreatorType.DOCTOR);
            cureConsult.setDoctorId(ucDoctorId);
            cureConsult.setPatientId(ucPatientId);
            cureConsult.setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT);
            cureConsult.setPrice(price);
            cureConsult.setCreatedBy(ucDoctorId);
            cureConsult.setChangedBy(ucDoctorId);
            cureConsult.setGroupId(groupId);
            cureConsult.setConsultSource(ConsultSourceEnum.OFFLINE_RESERVE.getValue());
            cureConsult.setConsultStatus(BusinessConstant.ConsultStatus.CONSULTING);
            cureConsult.setFree(BusinessConstant.IsFree.FREE);
            Date now = new Date();
            cureConsult.setStartTime(now);
            cureConsult.setOldPatientId(reserve.getPatientId());
            cureConsult.setAgencyId(doctorVO.getAgencyId());
            this.saveAndSendWorkOrder(cureConsult);
            Long consultId = cureConsult.getId();

            //24h自动关闭问诊mq消息
            ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
            consultCureMqMsg.setConsultId(consultId);
            mqMessageHandler.sendDelayMsg(_24hAutoCloseConsultTopic, null, mqDelayLevelProperties.getConsultAutoFinished(), consultCureMqMsg);

            // 医生助手da工单：问诊开始后，医生1h内未开处方
            doctorAssistantMqHandler.consultHaveStartedBut1hNotKaifang(ucDoctorId, ucPatientId, consultId, groupId);

            // 解除患者禁言
            log.info("startConsult调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", ucPatientId, groupId);
            CommonResponse<Void> commonResponse = imServiceApi.unblockUserSendMsgToGroup(ucPatientId, groupId);
            log.info("startConsult调用im服务解除禁言，返回值：[{}]", commonResponse);

            //问诊次数+1
            increaseConsultTimes(ucDoctorId, ucPatientId);

            // 发送问诊开始消息
            String content = PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-start");
            SystemMessage systemMessage = SystemMessage.builder().content(content).build();
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.CONSULT_START.getBusinessType(), systemMessage);

            // 医生助手da工单：作废上次免费拒诊工单
            doctorAssistantMqHandler.invalidDoctorRejectConsultWhenStartFreeConsult(ucDoctorId, ucPatientId, consultId, groupId);

            // 设置问诊信息到redis中
            String existKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
            if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue()) || ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                existKey = RedisKeyGenerator.genNewConsultKey(consult.getDoctorId(), consult.getPatientId(), consult.getConsultType());
            }
            Consult redisConsult = new Consult();
            redisConsult.setCreatorType(BusinessConstant.CreatorType.DOCTOR);
            redisConsult.setConsultPrice(price);
            redisConsult.setConsultId(consultId);
            redisConsult.setConsultStatus(BusinessConstant.ConsultStatus.CONSULTING);
            redisConsult.setConsultTimeStamp(now.getTime());
            redisConsult.setConsultType(ConsultTypeEnum.IMAGE_TEXT.getValue());
            redisTemplate.opsForHash().putAll(existKey, JacksonUtils.beanToMap(redisConsult));
            redisTemplate.expire(existKey, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
            // 发送失效复诊提醒MQ
            doctorAssistantMqHandler.sendReminderInvalidEvent(cureConsult.getPatientId(), cureConsult.getDoctorId(), 1);

//            try {
//                ConsultCureWriteOffMqMsg request = new ConsultCureWriteOffMqMsg();
//                request.setUcPatientId(cureConsult.getPatientId());
//                request.setUcDoctorId(cureConsult.getDoctorId());
//                request.setSourceBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_CONSULT);
//                request.setSourceBusinessId(consultId.toString());
//                consultHandler.sendReserveCheckingMq(request);
//            } catch (Exception e) {
//                log.error("发送核销单mq失败", e);
//            }

            effectiveScanCodeWorkOrderCheck(cureConsult.getPatientId(), cureConsult.getDoctorId(), AccountTypeEnum.DOCTOR.getValue());
            return consultId;
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public List<CureConsult> getUnclosedConsult(Long ucDoctorId, Long ucPatientId, Integer consultType) {
        // 获取未关闭的状态集合
        List<Integer> unCloseStatus = Arrays.asList(ConsultStatusEnum.CONSULTING.getValue(),
                ConsultStatusEnum.TO_BE_CONSULTED.getValue(), ConsultStatusEnum.TO_ACCEPT.getValue());
        List<CureConsult> list = getCureConsultsByStatus(ucDoctorId, ucPatientId, unCloseStatus, consultType);
        return CollectionUtil.isEmpty(list) ? new ArrayList<>() : list;
    }

    @Override
    public List<CureConsult> getOnGoingConsult(Long ucDoctorId, Long ucPatientId, Integer consultType) {
        // 获取问诊中的状态集合
        List<Integer> onGoingStatus = Arrays.asList(ConsultStatusEnum.CONSULTING.getValue());
        List<CureConsult> list = getCureConsultsByStatus(ucDoctorId, ucPatientId, onGoingStatus, consultType);
        return CollectionUtil.isEmpty(list) ? new ArrayList<>() : list;
    }

    @Override
    public List<CureConsultPatientDateVO> getYesterdayCureConsults(Set<Long> ucPatientIds) {
        return cureConsultMapper.getYesterdayCureConsults(ucPatientIds);
    }

    private List<CureConsult> getCureConsultsByStatus(Long ucDoctorId, Long ucPatientId, List<Integer> status, Integer consultType) {
        return this.list(Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(ObjectUtil.isNotNull(consultType), CureConsult::getConsultType, consultType)
                .in(CureConsult::getConsultStatus, status)
                .orderByDesc(CureConsult::getId));
    }

    private String getPatientStartFailMsg(CureConsult consult) {
        String msg = "当前存在问诊";
        // 发起人类型：0患者发起、1医生发起、2医助发起
        Integer creatorType = consult.getCreatorType();
        // 是否免费：0是、1否
        Integer free = consult.getFree();
        // 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
        Integer consultStatus = consult.getConsultStatus();
        // 处理进行中的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.CONSULTING.getValue()) {
            if (BusinessConstant.CreatorType.DOCTOR == creatorType) {
                msg = free > 0 ? "当前已存在医生发起的付费问诊" : "医生已发起免费问诊";
            } else {
                msg = BusinessConstant.CreatorType.PATIENT == creatorType ? "已存在您发起的问诊" : "已存在问诊";
            }
        }
        // 处理待支付的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_BE_CONSULTED.getValue()) {
            msg = BusinessConstant.CreatorType.DOCTOR == creatorType ? "医生已发起付费问诊，请先支付"
                    : (BusinessConstant.CreatorType.PATIENT == creatorType ? "已存在您发起的付费问诊，请先支付"
                    : "已存在付费问诊，请先支付");
        }
        // 处理待接诊的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_ACCEPT.getValue()) {
            msg = "当前存在问诊，请耐心等待医生接诊";
        }
        return msg;
    }

    private String getDoctorAssistantStartFailMsg(CureConsult consult) {
        String msg = "当前存在问诊";
        // 发起人类型：0患者发起、1医生发起、2医助发起
        Integer creatorType = consult.getCreatorType();
        // 是否免费：0是、1否
        Integer free = consult.getFree();
        // 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
        Integer consultStatus = consult.getConsultStatus();
        // 处理进行中的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.CONSULTING.getValue()) {
            if (BusinessConstant.CreatorType.DOCTOR == creatorType) {
                msg = free > 0 ? "当前已存在医生发起的付费问诊" : "医生已发起免费问诊";
            } else {
                msg = BusinessConstant.CreatorType.PATIENT == creatorType ? "已存在患者发起的问诊" : "已存在问诊";
            }
        }
        // 处理待支付的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_BE_CONSULTED.getValue()) {
            msg = BusinessConstant.CreatorType.DOCTOR == creatorType ? "医生已发起付费问诊，请患者先支付"
                    : (BusinessConstant.CreatorType.PATIENT == creatorType ? "已存在患者发起的付费问诊，请先支付"
                    : "已存在付费问诊，请先支付");
        }
        // 处理待接诊的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_ACCEPT.getValue()) {
            msg = "当前存在问诊，请耐心等待医生接诊";
        }
        return msg;
    }

    private String getDoctorStartFailMsg(CureConsult consult) {
        String msg = "当前存在咨询";
        // 发起人类型：0患者发起、1医生发起、2医助发起
        Integer creatorType = consult.getCreatorType();
        // 是否免费：0是、1否
        Integer free = consult.getFree();
        // 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊
        Integer consultStatus = consult.getConsultStatus();
        // 处理进行中的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.CONSULTING.getValue()) {
            if (BusinessConstant.CreatorType.DOCTOR == creatorType) {
                msg = free > 0 ? "当前已存在您发起的付费咨询" : "当前已存在您发起的免费咨询";
            } else {
                msg = BusinessConstant.CreatorType.PATIENT == creatorType ? "已存在患者发起的咨询" : "当前已存在咨询";
            }
        }
        // 处理待支付的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_BE_CONSULTED.getValue()) {
            msg = BusinessConstant.CreatorType.DOCTOR == creatorType ? "您已发起付费咨询，请等待患者支付"
                    : (BusinessConstant.CreatorType.PATIENT == creatorType ? "患者已发起付费咨询，请等待患者支付"
                    : "已存在付费咨询，请等待患者支付");
        }
        // 处理待接诊的提示语
        if (consult.getConsultStatus() == ConsultStatusEnum.TO_ACCEPT.getValue()) {
            msg = "患者已发起咨询，请及时接诊";
        }
        return msg;
    }

    @Override
    public CommonResponse<PageResult<ConsultDoctorStatisticsVO>> getConsultDoctorStatistics(ConsultDoctorStatisticsRequest request) {
        buildDoctorStatisticsQueryRequest(request);
        Long ucDoctorId = request.getUcDoctorId();
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Long doctorId = Optional.ofNullable(doctorVO).map(DoctorVO::getId).orElseThrow(() -> new BusinessException("获取医生信息失败"));

        Integer pageNo = request.getPageNo();
        Integer pageSize = request.getPageSize();
        Page<CureConsult> page = new Page<>(pageNo, pageSize);
        IPage<ConsultDoctorStatisticsDetailVO> iPage = cureConsultMapper.pageDoctorConsult(page, request);
        List<ConsultDoctorStatisticsDetailVO> records = iPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(Lists.newArrayList(), (int) iPage.getTotal(), pageSize, pageNo));
        }
        List<ConsultDoctorStatisticsVO> resultList = new ArrayList<>();
        Map<String, List<ConsultDoctorStatisticsDetailVO>> yearMonthConsultMap = records.stream()
                .map(this::getConsultDoctorStatisticsDetailVO)
                .collect(Collectors.groupingBy(ConsultDoctorStatisticsDetailVO::getCreatedAtStr));
        yearMonthConsultMap.keySet().forEach(yearMonth -> {
            ConsultDoctorStatisticsVO consultDoctorStatisticsVO = new ConsultDoctorStatisticsVO();
            consultDoctorStatisticsVO.setDate(yearMonth);
            consultDoctorStatisticsVO.setConsultList(yearMonthConsultMap.get(yearMonth));
            consultDoctorStatisticsVO.setConsultCnt(getDoctorMonthConsultCnt(ucDoctorId, yearMonth));

            if (StringUtils.isEmpty(request.getSearchName()) && (request.getConsultStatus() == 0 || request.getConsultStatus() == 2)) {
                // 无查询条件，统计医助服务次数和积分
                setDaStatisticsInfoWithDoctor(ucDoctorId, doctorId, yearMonth, consultDoctorStatisticsVO);
            }
            resultList.add(consultDoctorStatisticsVO);
        });
        List<ConsultDoctorStatisticsVO> resultSortList = resultList.stream().sorted(Comparator.comparing(ConsultDoctorStatisticsVO::getDate).reversed()).collect(Collectors.toList());

        return CommonResponse.success(new PageResult<>(resultSortList, (int) iPage.getTotal(), pageSize, pageNo));
    }

    private ConsultDoctorStatisticsDetailVO getConsultDoctorStatisticsDetailVO(ConsultDoctorStatisticsDetailVO vo) {
        Integer consultStatus = vo.getConsultStatus();
        if (consultStatus.toString().startsWith("2")) {
            vo.setConsultStatus(2);
        }
        if (BusinessConstant.ConsultStatus.AUTO_CANCELED == consultStatus || BusinessConstant.ConsultStatus.DOCTOR_CANCELED == consultStatus) {
            vo.setConsultStatus(34);
        }
        return vo;
    }

    /**
     * 查询医生的医助服务统计信息，并设置到问诊统计中
     *
     * @param ucDoctorId
     * @param doctorId
     * @param yearMonth
     * @param consultDoctorStatisticsVO
     */
    private void setDaStatisticsInfoWithDoctor(Long ucDoctorId, Long doctorId, String yearMonth, ConsultDoctorStatisticsVO consultDoctorStatisticsVO) {
        try {
            Result<Integer> resultServiceInfo = cmsFeign.getDoctorAssistantServiceCnt(ucDoctorId, yearMonth);
            consultDoctorStatisticsVO.setDoctorAssistantServiceCnt(Optional.ofNullable(resultServiceInfo).map(Result::getData).orElse(0));
            Result<Long> resultSaleInfo = cmsFeign.getDoctorMonthSaleScore(doctorId, yearMonth);
            consultDoctorStatisticsVO.setScore(Optional.ofNullable(resultSaleInfo).map(Result::getData).orElse(0L));
        } catch (Exception e) {
            log.error("调用cms服务统计医助服务次数和积分异常，ucDoctorId={},yearMonth={}", ucDoctorId, yearMonth, e);
            consultDoctorStatisticsVO.setDoctorAssistantServiceCnt(0);
            consultDoctorStatisticsVO.setScore(0L);
        }
    }

    /**
     * 获取医生指定月份的问诊个数
     * 问诊状态：2,21,22,3,4
     *
     * @param ucDoctorId 医生用户中心id
     * @param yearMonth  年月
     * @return {@link Integer}
     */
    private Integer getDoctorMonthConsultCnt(Long ucDoctorId, String yearMonth) {
        List<Integer> consultStatusList = Arrays.asList(BusinessConstant.ConsultStatus.AUTO_CANCELED, BusinessConstant.ConsultStatus.DOCTOR_CANCELED,
                BusinessConstant.ConsultStatus.FINISHED, BusinessConstant.ConsultStatus.DOCTOR_FINISHED, BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED);
        Map<String, String> dateMap = CureDateUtils.getYearMonthFirstAndEndDay(yearMonth);
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .in(CureConsult::getConsultStatus, consultStatusList)
                .between(CureConsult::getCreatedAt, dateMap.get("start"), dateMap.get("end"));
        return this.count(queryWrapper);
    }

    private void buildDoctorStatisticsQueryRequest(ConsultDoctorStatisticsRequest request) {
        if (!StringUtils.isEmpty(request.getSearchDate())) {
            Map<String, String> dateMap = CureDateUtils.getYearMonthFirstAndEndDay(request.getSearchDate());
            request.setSearchDateStart(dateMap.get("start"));
            request.setSearchDateEnd(dateMap.get("end"));
        }
        if (Objects.isNull(request.getConsultStatus())) {
            request.setConsultStatus(0);
        }
        Long userId = UserUtil.getUserId();
        request.setUcDoctorId(userId);
    }

    @Override
    public Long getConsultIdForXuFang(Long ucDoctorId, Long ucPatientId, Integer source) {
        return getConsultIdForXuFangV2(ucDoctorId, ucPatientId, source, null);
    }

    @Override
    public Long getConsultIdForXuFangV2(Long ucDoctorId, Long ucPatientId, Integer source, Long patientProfileId) {
        if (ucPatientId == null || ucPatientId <= 0L || ucDoctorId == null || ucDoctorId <= 0L) {
            log.error("参数错误，ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
            return 0L;
        }

        // 查询最近一次问诊
        LambdaQueryWrapper<CureConsult> lastConsultWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                .orderByDesc(CureConsult::getId)
                .last("limit 1");
        List<CureConsult> cureConsults = this.list(lastConsultWrapper);
        if (CollectionUtils.isEmpty(cureConsults)) {
            return startNewFreeConsultByDoctor(ucDoctorId, ucPatientId, source, patientProfileId);
        }
        CureConsult consult = cureConsults.get(0);
        Integer consultStatus = consult.getConsultStatus();
        if (Objects.equals(consultStatus, ConsultStatusEnum.TO_BE_CONSULTED.getValue())) {
            // 关闭待支付订单
            CommonResponse<Void> response = this.doctorCancelConsult(consult.getId());
            AssertUtils.notTrue(!response.isSuccess(), "关闭待支付订单，请稍后重试");
            return startNewFreeConsultByDoctor(ucDoctorId, ucPatientId, source, patientProfileId);
        } else if (Objects.equals(consultStatus, ConsultStatusEnum.CONSULTING.getValue())) {
            // 如果问诊中，直接返回问诊中的id即可
            return consult.getId();
        } else if (Objects.equals(consultStatus, ConsultStatusEnum.TO_ACCEPT.getValue())) {
            // 调用医生自动接诊接口  更新入口为
            CommonResponse<Void> response = this.doctorAcceptConsult(consult.getId());
            AssertUtils.notTrue(!response.isSuccess(), "续方自动接诊失败，请稍后重试");
            return consult.getId();
        } else {
            return startNewFreeConsultByDoctor(ucDoctorId, ucPatientId, source, patientProfileId);
        }
    }

    @Override
    public Date getNewCureDateByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId) {
        List<Integer> consultStatusList = Arrays.asList(BusinessConstant.ConsultStatus.FINISHED, BusinessConstant.ConsultStatus.DOCTOR_FINISHED);
        // 查询最近一次问诊
        LambdaQueryWrapper<CureConsult> lastConsultWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .in(CureConsult::getConsultStatus, consultStatusList)
                .orderByDesc(CureConsult::getId)
                .last("limit 1");
        CureConsult consult = this.getOne(lastConsultWrapper);
        if (null == consult) {
            return null;
        } else {
            return consult.getStartTime();
        }
    }

    @Override
    public List<CureConsultPatientDateVO> getCureTimeByDateAndId(SimpleIdTimeRequest request) {
        List<SimpleIdRequest> idList = request.getIdList();
        List<Long> ucPatientIdList = idList.stream().map(SimpleIdRequest::getUcPatientId).collect(Collectors.toList());
        List<Integer> consultStatusList = Arrays.asList(BusinessConstant.ConsultStatus.FINISHED, BusinessConstant.ConsultStatus.DOCTOR_FINISHED);
        Date startDate = request.getStartDate();
        Date endDate = request.getEndDate();
        List<CureConsultPatientDateVO> cureConsultList = cureConsultMapper.selectCureTimeByDateAndId(ucPatientIdList, consultStatusList, startDate, endDate);
        List<String> keyList = idList.stream().map(l -> generateKey(l.getUcDoctorId(), l.getUcPatientId())).collect(Collectors.toList());
        cureConsultList = cureConsultList.stream().filter(item -> keyList.contains(generateKey(item.getUcDoctorId(), item.getUcPatientId()))).collect(Collectors.toList());
        return cureConsultList;
    }

    @Override
    public Integer selectCountByDateAndIdAndCreatTime(Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        return cureConsultMapper.selectCountByDateAndIdAndCreatTime(ucPatientId, timeFrom, timeTo);
    }

    @Override
    public Result<List<InCureConsultVO>> getListDoctorConsults(List<Long> ucDoctorIdList) {
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .in(CureConsult::getDoctorId, ucDoctorIdList)
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED)
                .orderByDesc(CureConsult::getStartTime);
        List<CureConsult> consults = this.list(queryWrapper);
        List<InCureConsultVO> resultList = new ArrayList<>();
        if (!consults.isEmpty()) {
            consults.forEach(l -> {
                InCureConsultVO vo = new InCureConsultVO();
                vo.setConsultId(l.getId());
                vo.setUcDoctorId(l.getDoctorId());
                vo.setUcPatientId(l.getPatientId());
                vo.setConsultStartTimeStr(generateConsultStartTimeStr(l.getStartTime()));
                vo.setConsultTypeAndPriceStr(generateConsultTypeAndPriceStr(l.getConsultType(), l.getPrice()));
                vo.setConsultCreatedAtStr(generateConsultCreatedAtStr(l.getCreatedAt()));
                resultList.add(vo);
            });
        }
        return Result.success(resultList);
    }

    @Override
    public List<InCureConsultVO> getCureConsultList(List<Long> ucDoctorIdList) {
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .in(CureConsult::getDoctorId, ucDoctorIdList)
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
        List<CureConsult> consults = this.list(queryWrapper);
        List<InCureConsultVO> resultList = new ArrayList<>();
        if (!consults.isEmpty()) {
            consults.forEach(l -> {
                InCureConsultVO vo = new InCureConsultVO();
                vo.setConsultId(l.getId());
                resultList.add(vo);
            });
        }
        return resultList;
    }

    @Override
    public List<PatientDoctorCureVO> getCureByDateAndStatus(LocalDate startDate, Integer consultStatus) {
        log.info("待接诊问诊查询，startDate:{},consultStatus:{}", startDate, consultStatus);
        List<PatientDoctorCureVO> cureVOS = new ArrayList<>();
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getCreatorType, BusinessConstant.CreatorType.PATIENT)
                .between(CureConsult::getStartTime, startDate, LocalDateTime.of(startDate, LocalTime.MAX).withNano(0))
                .eq(CureConsult::getConsultStatus, consultStatus);
        List<CureConsult> consults = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(consults)) {
            consults.forEach(s -> {
                PatientDoctorCureVO cureVO = new PatientDoctorCureVO();
                cureVO.setId(s.getId());
                cureVO.setPatientId(s.getOldPatientId());
                cureVO.setUcDoctorId(s.getDoctorId());
                cureVO.setUcPatientId(s.getPatientId());
                cureVO.setStartTime(s.getStartTime());
                cureVO.setEndTime(s.getEndTime());
                cureVO.setConsultStatus(s.getConsultStatus());
                cureVO.setFreeType(s.getFree());
                cureVOS.add(cureVO);
            });
        }
        return cureVOS;
    }

    /**
     * 咨询时间（进入待接诊状态具体时间）
     *
     * @param createdAt
     * @return
     */
    private String generateConsultCreatedAtStr(Date createdAt) {
        return DateStrUtil.dateFormatter(createdAt);
    }

    /**
     * 咨询方式（图文/视频，诊费）
     *
     * @param consultType
     * @param price
     * @return
     */
    private String generateConsultTypeAndPriceStr(Integer consultType, Integer price) {
        String consultTypeAndPriceStr;
        if (Objects.equals(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultType)) {
            consultTypeAndPriceStr = String.format("%s，¥%.2f元", ConsultTypeEnum.AUDIO_VIDEO.getDesc(), (double) price / 100);
        } else {
            consultTypeAndPriceStr = String.format("%s，¥%.2f元", ConsultTypeEnum.IMAGE_TEXT.getDesc(), (double) price / 100);
        }
        return consultTypeAndPriceStr;
    }

    /**
     * 已进入待接诊状态时间（支付完成距今的时间，精确到小时）
     *
     * @param startTime
     * @return
     */
    private String generateConsultStartTimeStr(Date startTime) {
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime startDateTime = startTime.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        Duration duration = Duration.between(startDateTime, localDateTime);
        DateStrUtil.minChangeFormat(duration.toMinutes());
        return DateStrUtil.minChangeFormat(duration.toMinutes());
    }

    private String generateKey(Long ucDoctorId, Long ucPatientId) {
        String key = "%s-%s";
        return String.format(key, ucDoctorId, ucPatientId);
    }

    private Long startNewFreeConsultByDoctor(Long ucDoctorId, Long ucPatientId, Integer source, Long patientProfileId) {

        if (patientProfileId == null || patientProfileId <= 0) {
            log.info("patientProfileId为空, 根据患者id查询默认就诊人数据 ucPatientId={}", ucPatientId);
            patientProfileId = checkPatientProfileId(null, ucPatientId);
        }

        CommonResponse<String> groupIdResult = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        String groupId = Optional.ofNullable(groupIdResult).map(CommonResponse::getData).orElseThrow(() -> new BusinessException("获取群id失败"));
        ConsultFeeConfigEntity feeConfigEntity = consultFeeConfigService.getById(freeConsultConfigId);
        DoctorStartConsultDTO doctorStartConsultDTO = DoctorStartConsultDTO.builder()
                .groupId(groupId)
                .consultType(BusinessConstant.ConsultType.IMAGE_TEXT)
                .creatorType(BusinessConstant.CreatorType.DOCTOR)
                .doctorId(ucDoctorId)
                .patientId(ucPatientId)
                .price(feeConfigEntity.getCharge().intValue())
                .times(feeConfigEntity.getTimes())
                .duration(feeConfigEntity.getDuration())
                .consultSource(source)
                .patientProfileId(patientProfileId)
                .build();
        return handleDoctorStartFree(doctorStartConsultDTO);
    }

    @Override
    public Result getGroupIdByConsult(Long ucDoctorId) {
        Long ucPatientId = UserUtil.getUserId();
        //查询问诊表 获取群组id
        CureConsult consult = this.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .orderByDesc(CureConsult::getCreatedAt)
                .last("limit 1"));
        if (Objects.nonNull(consult)) {
            return Result.success().data(consult.getGroupId());
        }
        //不存在则校验是否存在医患、是否存在群组
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = patientFacade.selectDoctorAndPatientRelation(ucPatientId, ucDoctorId);
        if (Objects.nonNull(patientPersonalDoctorDTO)) {
            //存在医患关系，但是不存在问诊
            //此时调用IM获取群组ID
            CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
            if (response.isSuccess()) {
                return Result.success().data(response.getData());
            }
            return Result.failed(response.getMsg()).code(String.valueOf(response.getCode()));
        }
        //均不存在则重试，绑定医患、创建群聊
        //校验临时表支付状态
        CureConsultOrderRelation relation = cureConsultOrderRelationService.getOne(Wrappers.<CureConsultOrderRelation>lambdaQuery().eq(CureConsultOrderRelation::getPatientId, ucPatientId)
                .eq(CureConsultOrderRelation::getDoctorId, ucDoctorId)
                .eq(CureConsultOrderRelation::getPayStatus, BusinessConstant.PayStatus.SUCCEED)
                .orderByDesc(CureConsultOrderRelation::getCreatedAt)
                .last("limit 1"));
        if (Objects.nonNull(relation)) {
            String groupId = patientFeign.bindDoctor(ucPatientId, ucDoctorId);
            return Result.success().data(groupId);
        }
        log.error("获取医患群聊id失败,ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
        //返回空，前端处理跳转页面
        return Result.success();
    }

    @Override
    public Result<LatestDoctorVO> getLatestDoctor(Long ucPatientId) {
        LatestPrescriptionDoctorDTO latestPrescriptionDoctor = null;
        try {
            latestPrescriptionDoctor = recomFeign.getLatestPrescriptionDoctor(ucPatientId).getData().get(0);
        } catch (Exception e) {
            log.error("【获取最近一次开方医生】调用处方服务异常ucPatientId：{}", ucPatientId, e);
        }
        Long ucDoctorId = null;
        Long doctorId = null;
        if (Objects.isNull(latestPrescriptionDoctor)) {
            LatestPrescriptionDoctorDTO latestDoctor = null;
            try {
                latestDoctor = patientFeign.getLatestDoctor(ucPatientId);
            } catch (Exception e) {
                log.error("【获取最近一次开方医生】调用patient服务异常ucPatientId：{}", ucPatientId, e);
            }

            log.info("【获取最近一次开方医生】医生为空，获取最近绑定医生：{}", latestDoctor);
            if (Objects.isNull(latestDoctor)) {
                //返回空，前端处理异常
                return Result.success();
            }
            doctorId = latestDoctor.getDoctorId();
            ucDoctorId = latestDoctor.getUcDoctorId();

        } else {
            doctorId = latestPrescriptionDoctor.getDoctorId();
            ucDoctorId = latestPrescriptionDoctor.getUcDoctorId();
        }

        //获取医生名称、归属地
        //获取agencyId
        DoctorVO doctorVO = null;
        try {
            doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        } catch (Exception e) {
            log.error("【获取最近一次开方医生】调用用户服务异常ucPatientId：{}", ucPatientId, e);
        }

        if (Objects.isNull(doctorVO)) {
            //返回空，前端处理异常
            return Result.success();
        }

        Integer agencyId = doctorVO.getAgencyId();
        String doctorName = doctorVO.getName();
        log.info("【获取最近一次开方医生】患者id：{} 医生id：{} 医生用户中心id：{} 医生归属：{}", ucPatientId, doctorId, ucDoctorId, agencyId);

        //获取医患群组id
        String groupId = null;
        CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
        if (!response.isSuccess()) {
            //返回空，前端处理异常
            return Result.success();
        }
        groupId = response.getData();
        log.info("【获取最近一次开方医生】群组：{}", groupId);

        //获取问诊信息
        ConsultInfoAndTimeLeftVO consultInfo = getConsultStatusInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId).getData();
        log.info("【获取最近一次开方医生】问诊信息：{}", consultInfo);

        return Result.success(LatestDoctorVO.builder().doctorId(doctorId)
                .ucDoctorId(ucDoctorId)
                .doctorName(doctorName)
                .agencyId(agencyId)
                .groupId(groupId)
                .charge(consultInfo.getPrice())
                .consultStatus(consultInfo.getConsultStatus()).build());
    }

    @Override
    public Result<ConsultGroupInfoVO> patientMedicalGuide(MedicalGuideDTO medicalGuideDTO) {
        Long patientId = medicalGuideDTO.getPatientId();
        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        if (patientVOResult == null || !patientVOResult.isSuccess()) {
            return Result.failed("获取患者信息失败");
        }
        PatientVO patientVO = patientVOResult.getData();
        if (patientVO == null) {
            return Result.failed("患者不存在");
        }

        // 查询患者最近一次咨询的医生
        Result<LatestDoctorVO> latestDoctor = getLatestDoctor(patientVO.getUcUserId());
        String doctorPatientGroupId = Optional.ofNullable(latestDoctor).map(Result::getData).map(LatestDoctorVO::getGroupId).orElse("");
        Long ucDoctorId = Optional.ofNullable(latestDoctor).map(Result::getData).map(LatestDoctorVO::getUcDoctorId).orElse(null);
        String doctorName = Optional.ofNullable(latestDoctor).map(Result::getData).map(LatestDoctorVO::getDoctorName).orElse("");
        if (!StringUtils.isEmpty(doctorPatientGroupId)) {
            log.info("患者导诊导医，患者已绑定医生无需再创建导诊群，医生信息={}", latestDoctor);
            ConsultGroupInfoVO consultGroupInfoVO = ConsultGroupInfoVO.builder()
                    .groupId(doctorPatientGroupId)
                    .groupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())
                    .doctorName(doctorName)
                    .ucDoctorId(ucDoctorId)
                    .build();
            return Result.success(consultGroupInfoVO);
        }

        // 未绑定医生，创建患者导诊群，发送欢迎语
        ConsultGroupInfoVO groupInfoVO = createGuideGroupAndSayHelloWhenPatientMedicalGuide(patientVO);

        return groupInfoVO != null ? Result.success(groupInfoVO) : Result.failed("创建群失败");
    }

    @Override
    public ConsultGroupInfoVO createGuideGroupAndSayHelloWhenPatientMedicalGuide(PatientVO patientVO) {
        // 创建导诊群前，先查询此患者是否存在此类群，如果存在直接返回
        GroupBaseInfoVO group = imGroupCommonApi.getGroupBaseInfoByBusinessInfo(patientVO.getUcUserId(),
                BusinessConstant.MEDICAL_GUIDE_GROUP_BUSINESS_ID,
                ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        if (group != null) {
            log.info("患者导诊导医，已存在导诊群无需再创建，群信息={}", group);
            return ConsultGroupInfoVO.builder().groupId(group.getGroupId()).groupType(group.getGroupType()).build();
        }

        // 创建患者的导诊群
        CommonCreateGroupDTO commonCreateGroupDTO = buildCommonCreateGroupDTO(patientVO);
        log.info("患者导诊导医，创建导诊群，参数={}", commonCreateGroupDTO);
        GroupVO groupVO = imGroupCommonApi.commonCreateGroup(commonCreateGroupDTO);
        log.info("患者导诊导医，创建导诊群，结果={}", groupVO);
        if (groupVO == null) {
            log.error("患者导诊导医，创建导诊群失败，commonCreateGroupDTO={}", commonCreateGroupDTO);
            return null;
        }
        Integer userSource = ucUserSourceFacade.getUserSource(patientVO.getUcUserId(), AccountTypeEnum.PATIENT.getValue()).getData();
        // 发送问候语
        String groupId = groupVO.getGroupId();
        Map<String, Object> map = Maps.newHashMap();
        if (UcUserSourceEnum.PRODUCT_LOGISTICS_QR_CODE.getValue().equals(userSource)) {
            map.put("msg", notBindDoctorHelpMsgContent);
        } else {
            map.put("msg", cooperativeDepartmentHelpMsgContent);
        }
        map.put("phoneNumber", patientFeignPlus.getCustomerPhone());
        CommonResponse<MsgVO> msgResponse = imServiceApi.sendCustomMessageToGroupByDoctorAssistant(groupId, MsgTypeEnum.TEXT_CONTAIN_PHONE.getBusinessType().toString(), map);
        log.info("患者导诊导医,发送问候语到导诊群，result={}", msgResponse);
        //生成患者导诊记录
        SaveMedicalGuideRecordDTO saveMedicalGuideRecordDTO = SaveMedicalGuideRecordDTO.builder()
                .groupId(groupId)
                .ucPatientId(patientVO.getUcUserId())
                .userSource(userSource)
                .build();
        doctorAssistantFeignPlus.saveMedicalGuideRecord(saveMedicalGuideRecordDTO);
        //发送五分钟延迟MQ -> 延迟校验患者有无说话 -> 未说话生成导诊工单
        PatientGuideDelayCheckIMMqMsg guideDelayCheckIMMqMsg = PatientGuideDelayCheckIMMqMsg.builder()
                .groupId(groupId)
                .patientUcId(patientVO.getUcUserId())
                .build();
        mqMessageHandler.sendSelfDefineDelayMsg(patientGuideDelayCheckIMMqMsgTopic, patientGuideDelayCheckIMMqMsgTag, patientGuideDelayCheckIMMqMsgSeconds, guideDelayCheckIMMqMsg);
        return ConsultGroupInfoVO.builder()
                .groupId(groupId)
                .groupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue())
                .build();
    }

    private CommonCreateGroupDTO buildCommonCreateGroupDTO(PatientVO patientVO) {
        Long ucPatientId = patientVO.getUcUserId();
        String patientName = StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName();

        // 设置群信息
        CommonCreateGroupDTO result = new CommonCreateGroupDTO();
        result.setOwner(ucPatientId);
        result.setGroupBusinessId(BusinessConstant.MEDICAL_GUIDE_GROUP_BUSINESS_ID);
        result.setGroupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        result.setGroupName(patientName + "的导诊群");
        result.setDescription("");
        result.setGroupMembers(new ArrayList<>());

        // 设置群主信息
        GroupMemberDTO ownerInfo = new GroupMemberDTO();
        ownerInfo.setUserId(ucPatientId);
        ownerInfo.setOldUserId(patientVO.getId());
        ownerInfo.setUsername(patientName);
        ownerInfo.setIdentityType(UserTypeEnum.PATIENT.getValue());
        ownerInfo.setHeadUrl(patientVO.getHeadUrl());
        result.setOwnerInfo(ownerInfo);

        return result;
    }

    @Override
    public void sendToGuideMsg(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(consultId) || Objects.isNull(ucDoctorId) || Objects.isNull(groupId)) {
            log.error("发送导诊消息参数异常ucDoctorId:{}, ucPatientId:{}, consultId:{}, groupId:{} ", ucDoctorId, ucPatientId, consultId, groupId);
            return;
        }

        //校验首次问诊
        if (checkConsult(ucDoctorId, ucPatientId, consultId)) {
            log.info("ucDoctorId:{}, ucPatientId:{} 非首次问诊，不再发送导诊消息", ucDoctorId, ucPatientId);
            return;
        }
        //校验医患来源
        List<PatientPersonalDoctor> list = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getUcDoctorId, ucDoctorId).eq(PatientPersonalDoctor::getUcPatientId, ucPatientId).orderByDesc(PatientPersonalDoctor::getCreateAt));
        if (CollectionUtil.isEmpty(list)) {
            log.error("ucDoctorId:{}, ucPatientId:{} 未查询到医患关系！！！", ucDoctorId, ucPatientId);
            return;
        }
        Integer source = list.get(0).getSource();

        //桐庐区域码及抗疫专线推荐发送导诊消息
        if (Objects.equals(source, UcUserSourceEnum.TONGLU_SOURCE.getValue()) || Objects.equals(source, UcUserSourceEnum.COVID_19_SOURCE.getValue())) {
            // 系统消息  50004   付费需要支付完成之后再发
            System50ConsultMsg system50Msg = new System50ConsultMsg();
            String str = "平台医助为您推荐的患者";
            system50Msg.setToDoctor(str);
            system50Msg.setToBd(str);
            system50Msg.setToDa(str);
            system50Msg.setConsultId(consultId);
            String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(ucDoctorId);
            system50Msg.setExt(ext);
            DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
            directedMessageDTO.setMsgType(MsgTypeEnum.PATIENT_START_FREE_CONSULT.getBusinessType());
            directedMessageDTO.setFromType(UserTypeEnum.PATIENT);
            directedMessageDTO.setUcUserId(null);
            directedMessageDTO.setTo(groupId);
            directedMessageDTO.setFrom(ImAdminEnum.EM_ADMIN_BIGCASE.getValue());
            directedMessageDTO.setUsers(getGroupMember(groupId));
            directedMessageDTO.setData(JacksonUtils.beanToMap(system50Msg));
            imMessageHandler.sendDirectedMessage(directedMessageDTO);
        }
    }

    public List<String> getGroupMember(String groupId) {
        GroupMemberVO groupMembers = imMessageHandler.getGroupMembers(groupId);
        if (Objects.isNull(groupMembers)) {
            throw new BusinessException("获取群成员异常");
        }
        List<String> users = new ArrayList<>();
        GroupMemberInfoVO doctorInfo = groupMembers.getOwnerInfo();
        GroupMemberInfoVO assistantInfo = groupMembers.getAssistantInfo();
        List<GroupMemberInfoVO> doctorAssistantInfos = groupMembers.getDoctorAssistantInfos();
        if (Objects.nonNull(doctorInfo)) {
            users.add(doctorInfo.getUserId());
        }
        if (Objects.nonNull(assistantInfo)) {
            users.add(assistantInfo.getUserId());
        }
        if (CollectionUtil.isNotEmpty(doctorAssistantInfos)) {
            doctorAssistantInfos.forEach(doctorAssistant -> {
                users.add(doctorAssistant.getUserId());
            });
        }
        return users;
    }

    /**
     * 校验是否发起问诊
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @Override
    public Boolean checkConsult(Long ucDoctorId, Long ucPatientId, Long consultId) {
        Wrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .ne(CureConsult::getId, consultId)
                .orderByDesc(CureConsult::getId);
        List<CureConsult> consults = this.list(wrapper);
        return CollectionUtil.isNotEmpty(consults) ? Boolean.TRUE : Boolean.FALSE;
    }

    @Override
    @Transactional
    public void generateConsultRecord(SyncCureOrderRequest syncCureOrderRequest) {
        if (null == syncCureOrderRequest || null == syncCureOrderRequest.getConsultId()) {
            log.warn("同步问诊订单参数为空,或者问诊ID为空");
            return;
        }

        // 1. 同步问诊记录
        if (checkOldVersion(consultFeeMergeLimitVersion)) {
            syncCureConsult(syncCureOrderRequest);
        }

        // 2. 生成订单记录
        syncCureConsultOrder(syncCureOrderRequest);

        // 3. 生成ServicePayInfo
        syncServicePayInfo(syncCureOrderRequest);
    }

    private Boolean checkOldVersion(String limitVersion) {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (org.apache.commons.lang3.StringUtils.isBlank(v)) {
            return Boolean.FALSE;
        }
        String replace = v.replace(".", "");
        int version = Integer.parseInt(replace);
        return version < Integer.parseInt(limitVersion);
    }

    @Override
    public CureConsult getByConsultId(Long consultId) {
        return this.getById(consultId);
    }

    @Override
    public List<CureConsult> listByConsultIdList(List<Long> consultIdList) {
        if (CollectionUtil.isEmpty(consultIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .in(CureConsult::getId, consultIdList)
                .eq(CureConsult::getDeleteFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public void syncConsultRecord(Date startTime, Date endTime) {
        if (null == startTime) {
            log.warn("问诊ServicePayInfo同步筛选时间为空， startTime：{}", startTime);
            startTime = DateUtil.beginOfDay(DateUtil.offsetDay(DateUtil.date(), -1));

        }

        if (null == endTime) {
            log.warn("问诊ServicePayInfo同步筛选时间为空， endTime：{}", endTime);
            endTime = DateUtil.endOfDay(DateUtil.offsetDay(DateUtil.date(), -1));
        }

        // 查询问诊订单
        List<CureConsultOrder> cureConsultOrders = cureConsultOrderService.selectByCreateTimeAndType(startTime, endTime, OrderTypeEnum.VIRTUAL_ORDER.getCode());
        if (CollUtil.isEmpty(cureConsultOrders)) {
            log.info("未查询到符合条件问诊订单,不进行补偿处理");
            return;
        }

        List<String> orderSns = cureConsultOrders.stream().map(CureConsultOrder::getOrderNo).collect(Collectors.toList());

        List<ServicePayInfo> servicePayInfos = servicePayInfoService.queryByOrderSn(orderSns);
        List<String> servicePayInfoSns = servicePayInfos.stream().map(ServicePayInfo::getOrderSn).collect(Collectors.toList());
        List<String> needSyncList = CollUtil.subtractToList(orderSns, servicePayInfoSns);
        if (CollUtil.isEmpty(needSyncList)) {
            log.info("未查询到符合条件问诊同步订单,不进行补偿处理");
            return;
        }

        Map<String, CureConsultOrder> cureConsultOrderMap = cureConsultOrders.stream().collect(Collectors.toMap(CureConsultOrder::getOrderNo, value -> value, (v1, v2) -> v1));

        // 查询支付记录
        needSyncList.forEach(needSync -> {
            String combineOrderSnSnByOrderSn = orderRemoteApi.getCombineOrderSnSnByOrderSn(needSync);
            if (CharSequenceUtil.isNotEmpty(combineOrderSnSnByOrderSn)) {
                PayRecordInfoResponse payRecordInfoResponse = paymentPlus.queryByOrderSn(combineOrderSnSnByOrderSn);
                syncServicePayInfo(payRecordInfoResponse, cureConsultOrderMap.get(needSync));
            }
        });


    }

    @Override
    public List<CureConsult> selectListByDateAndId(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .between(CureConsult::getCreatedAt, timeFrom, timeTo)
                .eq(CureConsult::getDeleteFlag, Boolean.FALSE);
        return this.list(queryWrapper);
    }

    @Override
    public CureConsultRecentlyVO getConsultRecently(Long ucPatientId, Long ucDoctorId) {
        log.info("查询最近一次支付成功的问诊信息ucPatientId:{} ucDoctorId:{}", ucPatientId, ucDoctorId);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }
        //根据问诊及订单表连表查询
        return cureConsultMapper.getConsultRecently(ucPatientId, ucDoctorId);
    }

    /**
     * 根据医患id查询最近一次图文或电话支付成功的问诊信息
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return {@link List }<{@link CureConsultRecentlyVO }>
     */
    @Override
    public CureConsultRecentlyVO getGraphicsOrPhoneConsultRecently(Long ucPatientId, Long ucDoctorId) {
        log.info("查询最近一次图文或电话问诊信息ucPatientId:{} ucDoctorId:{}", ucPatientId, ucDoctorId);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }
        //根据问诊及订单表连表查询
        CureConsultRecentlyVO vo = cureConsultMapper.getConsultRecentlyAndType(ucPatientId, ucDoctorId, null);
        return vo;
    }

    /**
     * 根据医生ucId和患者ucId查询医生电话咨询配置
     *
     * @param ucPatientId
     * @param ucDoctorIds
     * @param configStatus
     * @return {@link List }<{@link DoctorConsultationFeeConfigVo }>
     */
    @Override
    public List<DoctorConsultationFeeConfigVo> getDoctorPhoneConfiguration(Long ucPatientId, Set<Long> ucDoctorIds, Integer configStatus) {
        log.info("根据医生ucId和患者ucId查询医生电话咨询配置ucPatientId:{} ucDoctorIds:{}", ucPatientId, ucDoctorIds);
        if (Objects.isNull(ucDoctorIds)) {
            return Collections.emptyList();
        }
        // 根据医生ucid进行查询
        List<ConsultFeeConfigEntity> doctorPhoneConfiguration = consultFeeConfigService.listByUcIdAndStatus(ucDoctorIds, ucPatientId == null ? 0L : ucPatientId
                , configStatus == null ? ConsultFeeConfigStatusEnum.ENABLED.getCode() : configStatus, ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
        List<DoctorConsultationFeeConfigVo> doctorConsultationFeeConfigVos = new ArrayList<>();
        for (ConsultFeeConfigEntity config : doctorPhoneConfiguration) {
            DoctorConsultationFeeConfigVo configVo = BeanUtil.copyProperties(config, DoctorConsultationFeeConfigVo.class);
            // 设置价格
            if (config.getUcPatientId() == 0L) {
                configVo.setDefaultConsultationFee(config.getCharge());
            } else {
                configVo.setPatientConsultationFee(config.getCharge());
            }
            doctorConsultationFeeConfigVos.add(configVo);
        }
        return doctorConsultationFeeConfigVos;
    }

    @Override
    public CureConsultPatientDateVO getOnlyConsultRecently(Long ucPatientId, Long ucDoctorId) {
        log.info("查询最近一次的问诊信息ucPatientId:{} ucDoctorId:{}", ucPatientId, ucDoctorId);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }
        return cureConsultMapper.getOnlyConsultRecently(ucPatientId, ucDoctorId);
    }


    private void syncServicePayInfo(PayRecordInfoResponse payRecordInfoResponse, CureConsultOrder consultOrder) {
        if (null == payRecordInfoResponse || null == consultOrder) {
            return;
        }
        OrderPayInfo orderPayInfo = new OrderPayInfo();
        orderPayInfo.setOrderSn(consultOrder.getOrderNo());
        orderPayInfo.setTradeSn(Optional.of(payRecordInfoResponse).map(PayRecordInfoResponse::getTradeSn).orElse(CharSequenceUtil.EMPTY));
        orderPayInfo.setTransactionId(payRecordInfoResponse.getTransactionId());
        orderPayInfo.setChannelSn(Optional.of(payRecordInfoResponse).map(PayRecordInfoResponse::getChannelSn).orElse(CharSequenceUtil.EMPTY));
        orderPayInfo.setOrderType(2);
        orderPayInfo.setChannelType(Optional.of(payRecordInfoResponse).map(PayRecordInfoResponse::getChannelType).orElse(0));
        orderPayInfo.setNotifyBusinessWay("SYNC_CONSULT");
        orderPayInfo.setNotifyType(3);
        orderPayInfo.setPayerOpenId(Optional.of(payRecordInfoResponse).map(PayRecordInfoResponse::getPayerOpenId).orElse(CharSequenceUtil.EMPTY));
        orderPayInfo.setPayerUcUserId(payRecordInfoResponse.getPayerUcUserId());
        orderPayInfo.setTotalFee(consultOrder.getShouldPayAmount());
        orderPayInfo.setPayStatus(Optional.of(payRecordInfoResponse).map(PayRecordInfoResponse::getPayStatus).orElse(0));
        orderPayInfo.setPayTime(DateUtil.format(DateUtil.date(payRecordInfoResponse.getSuccessTime()), "yyyy-MM-dd HH:mm:ss"));
        orderPayInfo.setCreatedAt(DateUtil.format(DateUtil.date(), "yyyy-MM-dd HH:mm:ss"));
        orderPayInfo.setChangedAt(DateUtil.format(DateUtil.date(), "yyyy-MM-dd HH:mm:ss"));
        payFeign.addPayInfo(orderPayInfo);

    }


    private void syncServicePayInfo(SyncCureOrderRequest syncCureOrderRequest) {
        if (null == syncCureOrderRequest || null == syncCureOrderRequest.getPayNotifyBusinessMsg()) {
            return;
        }

        PayNotifyBusinessMsg payNotifyBusinessMsg = syncCureOrderRequest.getPayNotifyBusinessMsg();
        PayRecordInfoResponse payRecordInfoResponse = paymentPlus.queryByTransactionId(syncCureOrderRequest.getPayNotifyBusinessMsg().getTransactionId());

        OrderPayInfo orderPayInfo = new OrderPayInfo();
        orderPayInfo.setOrderSn(syncCureOrderRequest.getOrderNo());
        orderPayInfo.setTradeSn(Optional.ofNullable(payRecordInfoResponse).map(PayRecordInfoResponse::getTradeSn).orElse(CharSequenceUtil.EMPTY));
        orderPayInfo.setTransactionId(payNotifyBusinessMsg.getTransactionId());
        orderPayInfo.setChannelSn(Optional.ofNullable(payRecordInfoResponse).map(PayRecordInfoResponse::getChannelSn).orElse(CharSequenceUtil.EMPTY));
        orderPayInfo.setOrderType(2);
        orderPayInfo.setChannelType(Optional.ofNullable(payRecordInfoResponse).map(PayRecordInfoResponse::getChannelType).orElse(0));
        orderPayInfo.setNotifyBusinessWay("SYNC_CONSULT");
        orderPayInfo.setNotifyType(3);
        orderPayInfo.setPayerOpenId(Optional.ofNullable(payRecordInfoResponse).map(PayRecordInfoResponse::getPayerOpenId).orElse(CharSequenceUtil.EMPTY));
        orderPayInfo.setPayerUcUserId(payNotifyBusinessMsg.getPayerUserId());
        orderPayInfo.setTotalFee(syncCureOrderRequest.getShouldPayAmount());
        orderPayInfo.setPayStatus(Optional.ofNullable(payRecordInfoResponse).map(PayRecordInfoResponse::getPayStatus).orElse(0));
        orderPayInfo.setPayTime(DateUtil.format(DateUtil.date(payNotifyBusinessMsg.getPayTime()), "yyyy-MM-dd HH:mm:ss"));
        orderPayInfo.setCreatedAt(DateUtil.format(DateUtil.date(), "yyyy-MM-dd HH:mm:ss"));
        orderPayInfo.setChangedAt(DateUtil.format(DateUtil.date(), "yyyy-MM-dd HH:mm:ss"));
        payFeign.addPayInfo(orderPayInfo);
    }

    private void syncCureConsultOrder(SyncCureOrderRequest syncCureOrderRequest) {
        CureConsultOrder cureConsultOrder = new CureConsultOrder();
/*        CureConsultOrder cureConsultOrderInDb = cureConsultOrderService.selectByConsultId(syncCureOrderRequest.getConsultId());
        if (null != cureConsultOrderInDb) {
            log.warn("问诊订单已存在 cureConsultOrderInDb：{}", cureConsultOrderInDb);
            return;
        }*/
        cureConsultOrder.setConsultId(syncCureOrderRequest.getConsultId());
        cureConsultOrder.setOrderNo(syncCureOrderRequest.getOrderNo());
        cureConsultOrder.setShouldPayAmount(syncCureOrderRequest.getShouldPayAmount());
        cureConsultOrder.setDiscountAmount(syncCureOrderRequest.getDiscountAmount());
        cureConsultOrder.setPayStatus(syncCureOrderRequest.getPayStatus());
        cureConsultOrder.setPayWay(syncCureOrderRequest.getPayWay());
        cureConsultOrder.setPayTime(syncCureOrderRequest.getSettlementTime());
        cureConsultOrder.setCreatedBy(GlobalConstant.ADMIN);
        cureConsultOrder.setChangedBy(GlobalConstant.ADMIN);
        cureConsultOrder.setOrderType(syncCureOrderRequest.getOrderType());
        cureConsultOrder.setCreatedBy(syncCureOrderRequest.getUcUserId());
        cureConsultOrder.setChangedBy(syncCureOrderRequest.getUcUserId());
        cureConsultOrderService.save(cureConsultOrder);
    }

    public void syncCureConsult(SyncCureOrderRequest syncCureOrderRequest) {
        CureConsult cureConsult = getById(syncCureOrderRequest.getConsultId());
        cureConsult.setFree(syncCureOrderRequest.getFree());
        cureConsult.setPrice(syncCureOrderRequest.getShouldPayAmount());
        updateById(cureConsult);
    }

    /**
     * 判断是否生成有效扫码工单
     */
    public void effectiveScanCodeWorkOrderCheck(Long ucPatientId, Long ucDoctorId, Integer accountType) {
        EffectiveScanCodeCreateCheckMqMsg msg = new EffectiveScanCodeCreateCheckMqMsg();
        msg.setBusinessSource(WorkOrderConstant.BUSINESS_SOURCE_CURE_CONSULT);
        msg.setBusinessCreateAccountType(accountType);
        msg.setUcDoctorId(ucDoctorId);
        msg.setUcPatientId(ucPatientId);
        mqMessageHandler.sendMsg(effectiveScanCodeTopic, null, msg);
    }

    public List<String> getRoleNameById(Long doctorId, Long patientId) {
        if (ObjectUtil.isNull(doctorId) || ObjectUtil.isNull(patientId)) {
            return CollectionUtil.newArrayList();
        }
        Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(doctorId);
        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(patientId);
        AssertUtils.notTrue(((!doctorVOResult.isSuccess()) || Objects.isNull(doctorVOResult.getData())), "找不到该医生");
        AssertUtils.notTrue(((!patientVOResult.isSuccess()) || Objects.isNull(patientVOResult.getData())), "找不到该患者");
        return Arrays.asList(doctorVOResult.getData().getName(), patientVOResult.getData().getName());
    }

    @Override
    public Integer getNoFollowUpReconsultCnt(NoFollowUpReconsultCntRequest request) {
        return cureConsultMapper.getNoFollowUpReconsultCnt(request);
    }

    @Override
    public List<NoFollowUpReconsultCntResponse> getNoFollowUpReconsultCntGroupByDoctor(NoFollowUpReconsultCntRequest request) {
        return cureConsultMapper.getNoFollowUpReconsultCntGroupByDoctor(request);
    }

    @Override
    public List<ReconsultPatientInfoVO> getNoFollowUpReconsultPatients(NoFollowUpReconsultCntRequest request) {
        Integer currPage = request.getPageNo();
        Integer pageSize = request.getPageSize();
        Page<ReconsultPatientInfoVO> entityPage = new Page<>(currPage, pageSize);
        IPage<ReconsultPatientInfoVO> patientsPage = cureConsultMapper.getNoFollowUpReconsultPatients(entityPage, request);
        return patientsPage.getRecords();
    }

    @Override
    public CommonResponse cancelPaymentAndSendCard(Long consultId) {
        if (!patientCancelSendCardSwitch) {
            return CommonResponse.success();
        }
        CureConsult consult = baseMapper.selectById(consultId);
        if (consult == null) {
            log.error("问诊不存在 不推送待支付卡片 consultId:{}", consultId);
            return CommonResponse.success();
        }

        //查询问诊订单
        CureConsultOrder consultOrder = cureConsultOrderService.getOne(Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.TO_BE_PAID));
        if (consultOrder == null || YesNoEnum.isYes(consultOrder.getRemindFlag())) {
            log.error("待支付问诊订单不存在 或 已经推送卡片 不推送待支付卡片 consultId:{}", consultId);
            return CommonResponse.success();
        }

        Result<DoctorVO> result = doctorFacade.selectByUcUserId(consult.getDoctorId());
        if (result == null || result.getData() == null) {
            log.error("医生信息查询错误 不推送待支付卡片 consultId:{}, doctorId:{}", consultId, consult.getDoctorId());
            return CommonResponse.success();
        }

        CommonResponse<String> response = imServicePlus.getGroupId(result.getData().getUcUserId(), UserUtil.getUserId());
        if (!response.isSuccess()) {
            log.error("群聊信息查询错误 不推送待支付卡片 consultId:{}, ucDoctorId:{}, ucPatientId:{}", consultId, result.getData().getUcUserId(), UserUtil.getUserId());
            return CommonResponse.success();
        }

        // 向患者发送支付卡片消息
        String payInfo = PropertiesHolderUtils.getPropertyFromImMsg("msg.pay-info");
        PayInfoMessage payInfoMessage = PayInfoMessage.builder()
                .consultId(String.valueOf(consultId))
                .orderSn(consultOrder.getOrderNo())
                .consultType(consult.getConsultType())
                .doctorId(result.getData().getId())
                .doctorName(result.getData().getName())
                .price(consultOrder.getShouldPayAmount())
                .canceled(BusinessConstant.ConsultPayInfoCanceled.CAN_CANCELED)
                .remark(payInfo)
                .build();

        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setMsgType(MsgTypeEnum.PAYMENT_NOTICE_BY_PATIENT.getBusinessType());
        directedMessageDTO.setFromType(UserTypeEnum.PATIENT);
        directedMessageDTO.setTo(response.getData());
        directedMessageDTO.setFrom("strongHealthAdmin");
        List<String> users = new ArrayList<>();
        users.add(UserUtil.getEmUserId(UserUtil.getUserId(), UserTypeEnum.PATIENT));
        directedMessageDTO.setUsers(users);
        directedMessageDTO.setData(new ObjectMapper().convertValue(payInfoMessage, Map.class));
        log.info("向患者发送支付卡片消息，doctorPatientGroupId={} ", response.getData());
        imMessageHandler.sendDirectedMessage(directedMessageDTO);

        consultOrder.setRemindFlag(YesNoEnum.YES.getValue());
        consultOrder.setChangedBy(UserUtil.getUserId());
        consultOrder.setChangedAt(new Date());
        cureConsultOrderService.updateById(consultOrder);

        return CommonResponse.success();
    }

    @Override
    public List<PatientCountDTO> listCureByDate(LocalDate date) {
        Date startDate = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        LambdaQueryWrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .between(CureConsult::getStartTime, startDate, endDate)
                .eq(CureConsult::getDeleteFlag, Boolean.FALSE);
        List<CureConsult> list = this.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(i -> {
            PatientCountDTO patientCountDTO = new PatientCountDTO();
            patientCountDTO.setUcDoctorId(i.getDoctorId());
            patientCountDTO.setUcPatientId(i.getPatientId());
            patientCountDTO.setType(2);
            patientCountDTO.setServiceTime(i.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
            return patientCountDTO;
        }).collect(Collectors.toList());
    }

    /**
     * 发起首次问诊，推送量表
     *
     * @param consultationPushScaleRequest
     */
    @Override
    public void firstConsultationPushScale(ConsultationPushScaleRequest consultationPushScaleRequest) {
        if (ObjectUtil.isNull(consultationPushScaleRequest)) {
            return;
        }
        log.info("发起首次问诊，推送量表，入参 request:{}", consultationPushScaleRequest);
        String doctorPatientGroupId = consultationPushScaleRequest.getDoctorPatientGroupId();
        Long consultId = consultationPushScaleRequest.getConsultId();
        if (StrUtil.isEmpty(doctorPatientGroupId) || ObjectUtil.isNull(consultId)) {
            log.error("发起首次问诊，推送量表。入参异常doctorPatientGroupId:{}, consultId:{}", doctorPatientGroupId, consultId);
            return;
        }
        // 根据群组查询医患关系
        GroupBaseInfoVO doctorPatientGroup = imServicePlus.getGroupBaseInfoByGroupId(doctorPatientGroupId);
        if (ObjectUtil.isNull(doctorPatientGroup)) {
            log.error("发起首次问诊，推送量表。查询三方群组失败doctorPatientGroupId:{}, consultId:{}", doctorPatientGroupId, consultId);
            return;
        }
        Long ucDoctorId = doctorPatientGroup.getOwner();
        Long ucPatientId = Long.valueOf(doctorPatientGroup.getGroupBusinessId());
        // 判断是否是首次问诊
        if (checkConsult(ucDoctorId, ucPatientId, consultId)) {
            log.info("当前问诊不是首次问诊，不推送量表信息，ucDoctorId:{}, ucPatient:{}, consultId:{}", ucDoctorId, ucPatientId, consultId);
            return;
        }
        // 判断一下来源是不是找医生 / 推荐医生（即可判断该医生是否是推荐医生池子里的）
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = userFeignPlus.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
        if (!checkRecommendDoctor(patientPersonalDoctorDTO)) {
            log.info("该医生与患者的关系来源不是推荐医生/找医生，ucDoctorId:{}, ucPatient:{}, consultId:{}", ucDoctorId, ucPatientId, consultId);
            return;
        }
        // 查询填写量表记录
        List<ActivityRecordResponse> scaleRecordInfoList = userFeignPlus.getScaleRecordInfoList(ActivityRecordListRequest.builder()
                .projectId(ActivityEnum.WORK_WOMEN.getId())
                .userType(AccountTypeEnum.PATIENT.getValue())
                .ucUserId(ucPatientId)
                .scaleStatus(ActivityScaleStatusEnum.FILLED.getValue())
                .build());
        if (CollectionUtil.isEmpty(scaleRecordInfoList)) {
            log.info("该患者没有已填写完成的量表信息，ucPatientId:{}", ucPatientId);
            return;
        }
        // 最近的一次填写完成的量表记录
        ActivityRecordResponse activityRecordResponse = scaleRecordInfoList.get(0);
        Long scaleResultId = activityRecordResponse.getScaleResultId();
        // 判断是否是非健康的患者，非健康进行推送，健康不推送
        Boolean healthByScaleFlag = userFeignPlus.checkPatientHealthByScale(scaleResultId);
        if (healthByScaleFlag) {
            log.info("该患者是健康患者，不需要推送量表信息，ucPatientId:{}, scaleResultId:{}", ucPatientId, scaleResultId);
            return;
        }
        //医生是否绑定BD
        Long bdUcUserId = 0L;
        BsUserInfoVO bsUserInfoVO = userFeignPlus.selectBDByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNotNull(bsUserInfoVO)) {
            bdUcUserId = bsUserInfoVO.getUcUserId();
        }
        if (BooleanUtil.isTrue(sendScaleResultCardMsgSwitch)) {
            // 推送三方群量表结果
            userFeignPlus.sendScaleResultMsgToGroup(doctorPatientGroupId, ucDoctorId, ucPatientId, bdUcUserId, activityRecordResponse);
        }
    }

    /**
     * 医患关系来源得是找医生 / 推荐医生
     */
    private static boolean checkRecommendDoctor(PatientPersonalDoctorDTO patientPersonalDoctorDTO) {
        return ObjectUtil.isNotNull(patientPersonalDoctorDTO) &&
                (ObjectUtil.equals(UcUserSourceEnum.FIND_DOCTOR.getValue(), patientPersonalDoctorDTO.getSource())
                        || ObjectUtil.equals(UcUserSourceEnum.RECOMMEND_DOCTOR.getValue(), patientPersonalDoctorDTO.getSource()));
    }

    @Override
    public CureConsultPatientDateVO getLastInfo(Long ucPatientId) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException("患者用户中心ID 不能为空");
        log.info("查询最近一次的问诊信息ucPatientId:{}", ucPatientId);
        return cureConsultMapper.getLastInfo(ucPatientId);
    }

    @Override
    public CureConsultVO doctorTeamStartConsult(Long ucDoctorId, Long ucPatientId) {
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genConsultStartKey(ucDoctorId, ucPatientId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 2, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的请求，请稍后再试");
            return null;
        }
        CureConsultVO cureConsultVO = new CureConsultVO();
        try {
            Integer source = ConsultSourceEnum.DOCTOR_TEAM_CONSULT.getValue();
            // 查询最近一次问诊
            LambdaQueryWrapper<CureConsult> lastConsultWrapper = Wrappers.<CureConsult>lambdaQuery()
                    .eq(CureConsult::getDoctorId, ucDoctorId)
                    .eq(CureConsult::getPatientId, ucPatientId)
                    .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                    .orderByDesc(CureConsult::getId)
                    .last("limit 1");
            List<CureConsult> cureConsults = this.list(lastConsultWrapper);
            // 查询不到直接发起问诊
            if (CollectionUtils.isEmpty(cureConsults)) {
                cureConsultVO.setConsultId(startNewFreeConsultByDoctor(ucDoctorId, ucPatientId, source, null));
                return cureConsultVO;
            }
            CureConsult consult = cureConsults.get(0);
            Integer consultStatus = consult.getConsultStatus();
            if (Objects.equals(consultStatus, ConsultStatusEnum.CONSULTING.getValue())) {
                // 如果问诊中，直接返回问诊中的id即可
                cureConsultVO.setConsultId(consult.getId());
                return cureConsultVO;
            } else {
                cureConsultVO.setConsultId(startNewFreeConsultByDoctor(ucDoctorId, ucPatientId, source, null));
                return cureConsultVO;
            }
        } finally {
            // 删除锁
            redisTemplate.delete(key);
        }
    }

    @Override
    public CureConsultVO patientStartFreeConsultProjectAutoStart(Long ucDoctorId, Long ucPatientId, String groupId, Integer consultSource) {
        if (StrUtil.isEmpty(groupId)) {
            CommonResponse<String> groupIdResult = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            groupId = Optional.ofNullable(groupIdResult).map(CommonResponse::getData).orElseThrow(() -> new BusinessException("获取群id失败"));
        }
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genConsultStartKey(ucDoctorId, ucPatientId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 2, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的请求，请稍后再试");
            return null;
        }
        CureConsultVO cureConsultVO = new CureConsultVO();
        try {
            // 查询最近一次问诊
            LambdaQueryWrapper<CureConsult> lastConsultWrapper = Wrappers.<CureConsult>lambdaQuery()
                    .eq(CureConsult::getDoctorId, ucDoctorId)
                    .eq(CureConsult::getPatientId, ucPatientId)
                    .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                    .orderByDesc(CureConsult::getId)
                    .last("limit 1");
            List<CureConsult> cureConsults = this.list(lastConsultWrapper);
            // 查询不到直接发起问诊
            if (CollectionUtils.isEmpty(cureConsults)) {
                Long consultId = startPatientStartFreeParam(ucDoctorId, ucPatientId, groupId, consultSource);
                cureConsultVO.setConsultId(consultId);
                return cureConsultVO;
            }
            CureConsult consult = cureConsults.get(0);
            Integer consultStatus = consult.getConsultStatus();
            if (Objects.equals(consultStatus, ConsultStatusEnum.CONSULTING.getValue())) {
                // 如果问诊中，直接返回问诊中的id即可
                cureConsultVO.setConsultId(consult.getId());
                return cureConsultVO;
            } else {
                Long consultId = startPatientStartFreeParam(ucDoctorId, ucPatientId, groupId, consultSource);
                cureConsultVO.setConsultId(consultId);
                return cureConsultVO;
            }
        } finally {
            // 删除锁
            redisTemplate.delete(key);
        }
    }

    @Override
    public CureConsult getLatestConsultBefore(Long beforeTime, Long ucPatientId, Long ucDoctorId) {
        if (beforeTime == null || beforeTime <= 0L || ucPatientId == null || ucPatientId <= 0L || ucDoctorId == null || ucDoctorId <= 0L) {
            return null;
        }

        return this.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getDoctorId, ucDoctorId).le(CureConsult::getStartTime, new Date(beforeTime))
                .orderByDesc(CureConsult::getStartTime).last("limit 1"));
    }

    private Long startPatientStartFreeParam(Long ucDoctorId, Long ucPatientId, String groupId, Integer consultSource) {
        String redisKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        ConsultParamDTO params = new ConsultParamDTO().setConsultRedisKey(redisKey)
                .setUcDoctorId(ucDoctorId)
                .setUcPatientId(ucPatientId)
                .setConsultPrice(0)
                .setGroupId(groupId)
                .setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT)
                .setDoctorAssistantStart(false)
                .setSendConsultMessage(false)
                .setConsultSource(consultSource)
                .setFree(true);

        CommonResponse<SimpleCureConsultVO> response = handlePatientStartFree(params);
        Long consultId = null;
        if (response.getData() != null && response.getData().getConsultId() != null) {
            consultId = response.getData().getConsultId();
        }
        return consultId;
    }

    @Override
    public DoctorCureRecordQuantityVO getDoctorCureRecordQuantity(DoctorCureRecordReq doctorCureRecordReq) throws ParseException {
        log.info("start invoke getDoctorCureRecordQuantity,doctorCureRecordReq:{}", JSONObject.toJSONString(doctorCureRecordReq));
        DoctorCureRecordQueryReq req = buildCureRecordQueryReq(doctorCureRecordReq);
        Integer alreadyConsultQuantity = 0;
        Integer waitConsultQuantity = 0;
        if (StrUtil.isNotEmpty(doctorCureRecordReq.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(req.getPatientProfileIds())) {
            alreadyConsultQuantity = 0;
            waitConsultQuantity = 0;
        } else {
            req.setStatus(1);
            alreadyConsultQuantity = this.baseMapper.getDoctorCureRecordQuantity(req);
            req.setStatus(2);
            waitConsultQuantity = this.baseMapper.getDoctorCureRecordQuantity(req);
        }

        return DoctorCureRecordQuantityVO.builder()
                .cureRecordQuantityDetailVOList(Lists.newArrayList(
                        DoctorCureRecordQuantityVO.CureRecordQuantityDetailVO.builder().status(0).statusStr("全部").quantity(alreadyConsultQuantity + waitConsultQuantity).build(),
                        DoctorCureRecordQuantityVO.CureRecordQuantityDetailVO.builder().status(1).statusStr("已接诊").quantity(alreadyConsultQuantity).build(),
                        DoctorCureRecordQuantityVO.CureRecordQuantityDetailVO.builder().status(2).statusStr("未接诊").quantity(waitConsultQuantity).build()))
                .build();
    }

    @Override
    public PageResult<DoctorCureRecordInfoVO> pageQueryDoctorCureRecord(DoctorCureRecordReq doctorCureRecordReq) throws ParseException {
        log.info("start invoke pageQueryDoctorCureRecord,doctorCureRecordReq:{}", JSONObject.toJSONString(doctorCureRecordReq));
        DoctorCureRecordQueryReq req = buildCureRecordQueryReq(doctorCureRecordReq);

        req.setStatus(doctorCureRecordReq.getStatus());
        Page<DoctorCureRecordInfoVO> page = new Page<>(doctorCureRecordReq.getPageNo(), doctorCureRecordReq.getPageSize());
        IPage<DoctorCureRecordInfoVO> pageResult = null;
        if (!StringUtils.isEmpty(doctorCureRecordReq.getPatientProfileSearchKey()) && StringUtils.isEmpty(doctorCureRecordReq.getSearchKey())) {
            pageResult = this.baseMapper.pageDoctorCureRecordPatientProfile(page, req);
        } else {
            pageResult = this.baseMapper.pageDoctorCureRecord(page, req);
        }
        List<DoctorCureRecordInfoVO> records = pageResult.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return new PageResult<>(Lists.newArrayList(), 0, doctorCureRecordReq.getPageNo(), doctorCureRecordReq.getPageSize());
        }
        for (DoctorCureRecordInfoVO record : records) {
            if (record.getStatus() == 5) {
                //未接诊
                record.setStatus(1);
            } else if (Lists.newArrayList(1, 2, 21).contains(record.getStatus())) {
                if (record.getRefundStatus() == 1 && record.getPrice().longValue() > 0) {
                    //退款
                    record.setStatus(4);
                } else if (record.getStatus() == 1) {
                    //进行中
                    record.setStatus(2);
                } else if (record.getStatus() == 2 || record.getStatus() == 21) {
                    //已完成
                    record.setStatus(3);
                }
            } else if (record.getStatus() == 22 || record.getStatus() == 23) {
                //已拒诊
                record.setStatus(5);
            }
            record.setPrice(BigDecimalUtil.F2Y(record.getPrice().longValue()));
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = records.stream().map(DoctorCureRecordInfoVO::getPatientUcId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);
        records.forEach(s -> s.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(s.getPatientUcId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<>(records, (int) pageResult.getTotal(), doctorCureRecordReq.getPageNo(), doctorCureRecordReq.getPageSize());
    }

    private DoctorCureRecordQueryReq buildCureRecordQueryReq(DoctorCureRecordReq doctorCureRecordReq) throws ParseException {
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        if (StrUtil.isNotEmpty(doctorCureRecordReq.getStartTime()) && StrUtil.isNotEmpty(doctorCureRecordReq.getEndTime())) {
            startTime = DateUtil.beginOfDay(new SimpleDateFormat(DateUtils.YYYY_MM_DD).parse(doctorCureRecordReq.getStartTime())).toLocalDateTime();
            endTime = DateUtil.endOfDay(new SimpleDateFormat(DateUtils.YYYY_MM_DD).parse(doctorCureRecordReq.getEndTime())).toLocalDateTime();
        }
        DoctorVO doctorVO = doctorFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        if (Objects.nonNull(doctorCureRecordReq.getDateType())) {
            Pair<LocalDateTime, LocalDateTime> dateTimeScopePair = DateStrUtil.getDateTimeScope(doctorCureRecordReq.getDateType());
            startTime = dateTimeScopePair.getLeft();
            endTime = dateTimeScopePair.getRight();
        }

        // 处理就诊人 搜索
        List<Long> patientProfileIds = patientProfileHandler.getSearchPatientProfileIds(doctorCureRecordReq.getPatientProfileSearchKey(), doctorVO.getUcUserId(), null, null);

        return DoctorCureRecordQueryReq.builder()
                .patientProfileIds(patientProfileIds)
                .doctorId(doctorVO.getId())
                .doctorUcId(UserUtil.getUserId())
                .startTime(startTime)
                .endTime(endTime)
                .searchKey(doctorCureRecordReq.getSearchKey())
                .patientProfileSearchKey(doctorCureRecordReq.getPatientProfileSearchKey())
                .build();
    }

    private void handleDiseaseDescription(CureConsultDetailVO vo) {
        try {
            vo.setDiseaseDescriptionEntrance(Boolean.FALSE);
            vo.setDiseaseDescriptionRemind(Boolean.FALSE);
            MedicalConditionDescriptionEntity conditionDescription = medicalConditionDescriptionService.getByConsultId(vo.getConsultId());
            if (ObjectUtil.isNull(conditionDescription)) {
                log.info("病情描述记录不存在");
                return;
            }
            if (ObjectUtil.equals(conditionDescription.getAddState(), 1)) {
                return;
            }
            // 显示入口
            vo.setDiseaseDescriptionEntrance(Boolean.TRUE);
            // reminderCount <= 0 则提醒
            if (conditionDescription.getReminderCount() <= 0) {
                vo.setDiseaseDescriptionRemind(Boolean.TRUE);
            }
        } catch (Exception e) {
            log.error("获取病情描述异常", e);
        }
    }

    @Override
    public List<CureConsultOrderVO> getConsultOrderInfoList(List<Long> consultIdList) {
        List<CureConsultOrderVO> result = Lists.newArrayList();
        if (CollUtil.isEmpty(consultIdList)) {
            return result;
        }
        List<CureConsultOrder> cureConsultOrderList = cureConsultOrderService.getBaseMapper().selectList(new LambdaQueryWrapper<CureConsultOrder>()
                .in(CureConsultOrder::getConsultId, consultIdList)
                .eq(CureConsultOrder::getOrderType, 0));
        cureConsultOrderList.stream().collect(Collectors.groupingBy(CureConsultOrder::getConsultId)).forEach((k, v) -> {
            List<CureConsultOrder> cureConsultOrders = v.stream().sorted(Comparator.comparing(CureConsultOrder::getId)).collect(Collectors.toList());
            CureConsultOrder cureConsultOrder = cureConsultOrders.iterator().next();
            /**
             * 存在多笔订单的话,首笔订单状态必然支付成功
             * 手笔订单支付成功的话,总金额取订单实付成功的价格累计
             */
            Long shouldPayAmount = 0L;
            if (cureConsultOrder.getPayStatus().equals(BusinessConstant.PayStatus.SUCCEED)) {
                shouldPayAmount = cureConsultOrders.stream().filter(s -> s.getPayStatus().equals(BusinessConstant.PayStatus.SUCCEED)).mapToLong(CureConsultOrder::getShouldPayAmount).sum();
            } else {
                shouldPayAmount = cureConsultOrders.stream().mapToLong(CureConsultOrder::getShouldPayAmount).sum();
            }
            CureConsultOrderVO cureConsultOrderVO = CureConsultOrderVO.builder()
                    .consultId(k)
                    .orderNo(cureConsultOrder.getOrderNo())
                    .payStatus(cureConsultOrder.getPayStatus())
                    .shouldPayAmount(shouldPayAmount)
                    .createdAt(cureConsultOrder.getCreatedAt())
                    .build();
            result.add(cureConsultOrderVO);
        });
        return result;
    }

    @Override
    public ConsultOrderCheckInfo getConsultOrderInfo(String ordrSn) {
        CureConsultOrder consultOrder = cureConsultOrderService.getBaseMapper().selectOne(new LambdaQueryWrapper<CureConsultOrder>().eq(CureConsultOrder::getOrderNo, ordrSn));
        CureConsult cureConsult = cureConsultMapper.selectById(consultOrder.getConsultId());
        ConsultFeeConfigDetail consultFeeConfigDetail = consultFeeConfigDetailMapper.selectOne(new LambdaQueryWrapper<ConsultFeeConfigDetail>()
                .eq(ConsultFeeConfigDetail::getConsultId, consultOrder.getConsultId())
                .eq(ConsultFeeConfigDetail::getOrderNo, ordrSn));
        Boolean priceChangeFlag = Boolean.FALSE;
        if (Objects.nonNull(consultFeeConfigDetail)) {
            List<ConsultFeeConfigEntity> feeConfigEntities = consultFeeConfigService.getBaseMapper().selectList(new LambdaQueryWrapper<ConsultFeeConfigEntity>().eq(ConsultFeeConfigEntity::getUcDoctorId, cureConsult.getDoctorId())
                    .eq(ConsultFeeConfigEntity::getConfigStatus, ConsultFeeConfigStatusEnum.ENABLED.getCode())
                    .in(ConsultFeeConfigEntity::getUcPatientId, Lists.newArrayList(0, cureConsult.getPatientId())));
            if (CollectionUtil.isNotEmpty(feeConfigEntities)) {
                //判断价格是否变更(医患是否存在相同价格的咨询配置)
                ConsultFeeConfigDetail finalConsultFeeConfigDetail = consultFeeConfigDetail;
                priceChangeFlag = CollUtil.isEmpty(feeConfigEntities.stream().filter(s -> s.getCharge().equals(finalConsultFeeConfigDetail.getCharge())).collect(Collectors.toList()));
            } else {
                priceChangeFlag = Boolean.TRUE;
            }
        } else {
            //兼容历史数据
            ConsultFeeConfigEntity feeConfigEntity = consultFeeConfigService.getById(freeConsultConfigId);
            consultFeeConfigDetail = ConsultFeeConfigDetail.builder()
                    .freeConfigId(feeConfigEntity.getId())
                    .charge(feeConfigEntity.getCharge())
                    .times(feeConfigEntity.getTimes())
                    .duration(feeConfigEntity.getDuration())
                    .build();
        }
        DoctorVO doctorVO = doctorFacade.selectByUcUserId(cureConsult.getDoctorId()).getData();
        Long leftMillisecond = 0L;
        if (consultOrder.getPayStatus().equals(BusinessConstant.PayStatus.TO_BE_PAID)) {
            leftMillisecond = consultOrder.getCreatedAt().getTime() + 24 * 60 * 60 * 1000 - System.currentTimeMillis();
        }
/*        Long leftMillisecond = null;
        if (consultOrder.getPayStatus().equals(BusinessConstant.PayStatus.TO_BE_PAID)) {
            // 根据问诊状态设置结束时间
            if (cureConsult.getConsultStatus() == BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
                Date createdAt = cureConsult.getCreatedAt();
                Long h24 = getTimestamp(createdAt, BusinessConstant.CONSULT_PAY_TIMEOUT_HOURS);
                leftMillisecond = h24 - System.currentTimeMillis();
            }
            if (cureConsult.getConsultStatus() == BusinessConstant.ConsultStatus.CONSULTING) {
                long afterTimeStamp = cureConsult.getStartTime().getTime() + (cureConsult.getDuration() * 60 * 1000);
                leftMillisecond = afterTimeStamp - System.currentTimeMillis();
            }
            if (cureConsult.getConsultStatus() == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
                Date startTime = cureConsult.getStartTime();
                Long h48 = getTimestamp(startTime, BusinessConstant.CONSULT_ACCEPT_EFFECTIVE_HOURS);
                leftMillisecond = h48 - System.currentTimeMillis();
            }
        }*/
        ConsultOrderCheckInfo consultOrderCheckInfo = ConsultOrderCheckInfo.builder()
                .payStatus(consultOrder.getPayStatus())
                .orderSn(consultOrder.getOrderNo())
                .consultId(cureConsult.getId().toString())
                .consultType(cureConsult.getConsultType())
                .groupId(cureConsult.getGroupId())
                .leftMillisecond(leftMillisecond)
                .ucDoctorId(cureConsult.getDoctorId())
                .ucPatientId(cureConsult.getPatientId())
                .doctorName(doctorVO.getName())
                .doctorHeadUrl(doctorUrl + doctorVO.getHeadUrl())
                .freeConfigId(consultFeeConfigDetail.getFreeConfigId())
                .priceChangeFlag(priceChangeFlag)
                .configCharge(consultFeeConfigDetail.getCharge())
                .configTimes(consultFeeConfigDetail.getTimes())
                .configDuration(consultFeeConfigDetail.getDuration())
                .build();
        if (priceChangeFlag) {
            // 查询图文咨询费信息
            CureChargeFeeRequest cureChargeFeeRequest = CureChargeFeeRequest.builder().ucDoctorId(cureConsult.getDoctorId())
                    .ucPatientId(cureConsult.getPatientId())
                    .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                    .serviceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                    .build();
            CureConsultFeeResponse consultFeeResponse = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest).get(0);
            consultOrderCheckInfo.setNewConfigCharge(consultFeeResponse.getCharge());
            consultOrderCheckInfo.setNewConfigTimes(consultFeeResponse.getTimes());
            consultOrderCheckInfo.setNewConfigDuration(consultFeeResponse.getDuration());
        }
        return consultOrderCheckInfo;
    }


    @Override
    public InitConsultReservationInfoVO getInitConsultReservationInfo(Long ucDoctorId, Long ucPatientId, Integer consultType) {
        // 1.解析默认时间段配置
        List<ReservationTimeVO.TimeRange> defaultTimeRanges = consultReservationProperties.getDefaultTimeRanges();


        // 2.生成 today & tomorrow 对象
        ReservationTimeVO today = buildDayReservation(LocalDate.now(), defaultTimeRanges, true);
        ReservationTimeVO tomorrow = buildDayReservation(LocalDate.now().plusDays(1), defaultTimeRanges, false);

        // 3.咨询配置
        CureChargeFeeRequest request = CureChargeFeeRequest.builder().ucDoctorId(ucDoctorId)
                .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .serviceType(consultType == null ? ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue() : consultType)
                .build();
        List<CureConsultFeeResponse> cureConsultFeeResponses = consultFeeConfigFacade.queryConsultFeeConfigByUcDoctorIdPublic(request);
        return InitConsultReservationInfoVO.builder()
                .today(today)
                .tomorrow(tomorrow)
                .cureConsultFee(cureConsultFeeResponses)
                .consultType(consultType)
                .build();
    }

    @Override
    public Long phoneConsultTimer(PhoneConsultTimerDTO phoneConsultTimerDTO) {
        CureConsult cureConsult = this.getByConsultId(phoneConsultTimerDTO.getCureConsultId());
        // 如果未接通，只做通话记录session绑定
        if (YesNoEnum.NO.getValue().equals(phoneConsultTimerDTO.getAcceptFlag())) {
            //更新通话记录
            tcccServiceFeignPlus.updateCdr(new CdrUpdateRequest().setCdrId(phoneConsultTimerDTO.getCdrId()).setTcccSessionId(phoneConsultTimerDTO.getSessionId()));
        } else {
            //查询问诊记录，计算时间
            // sessionId要重置，app端无法获取
            phoneConsultTimerDTO.setSessionId(Optional.ofNullable(tcccServiceFeignPlus.getCdrById(phoneConsultTimerDTO.getCdrId())).map(CdrVO::getTcccSessionId)
                    .orElse(phoneConsultTimerDTO.getSessionId()));
            //发送延时消息
            DoctorPhoneConsultTimerMsg doctorPhoneConsultTimerMsg = new DoctorPhoneConsultTimerMsg()
                    .setCureConsultId(cureConsult.getId())
                    .setCdrId(phoneConsultTimerDTO.getCdrId())
                    .setSessionId(phoneConsultTimerDTO.getSessionId())
                    .setCallTime(cureConsult.getRemainDuration());
            mqMessageHandler.sendSelfDefineDelayMsg(doctorPhoneConsultTimerTopic, null, cureConsult.getRemainDuration(), doctorPhoneConsultTimerMsg);
        }
        return cureConsult.getRemainDuration();
    }

    @Override
    public Boolean phoneConsultCallback(PhoneConsultCallBackDTO phoneConsultCallbackDTO) {
        CureConsult cureConsult = this.getByConsultId(phoneConsultCallbackDTO.getCureConsultId());
        if (cureConsult.getRemainDuration() == 0) {
            //剩余时间已经为0,表示计时器已经触发处理，此处不再处理
            return Boolean.TRUE;
        }
        CureConsult updateCureConsult = CureConsult.builder()
                .id(cureConsult.getId())
                .remainDuration(Longs.max(cureConsult.getRemainDuration() - phoneConsultCallbackDTO.getCallDuration(), 0))
                .build();
        this.updateById(updateCureConsult);
        return Boolean.TRUE;
    }

    @Override
    public Boolean phoneConsultCheck(Long consultId) {
        CureConsult cureConsult = this.getByConsultId(consultId);

        Integer consultType = cureConsult.getConsultType();

        if (ObjectUtil.equals(consultType, ConsultTypeEnum.PHONE_CONSULT.getValue())) {
            // 电话咨询
            checkPhoneRemainDuration(cureConsult);
            return Boolean.TRUE;
        } else if (ObjectUtil.equals(consultType, ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            if (ObjectUtil.notEqual(cureConsult.getConsultStatus(), BusinessConstant.ConsultStatus.CONSULTING)) {
                throw new BusinessException("视频咨询已结束");
            }
            checkVideoConsultPermission(cureConsult, UserUtil.getRole(), UserUtil.getUserId());
            return Boolean.TRUE;
        }
        return Boolean.TRUE;
    }

    /**
     * 构建某一天的预约时间段
     *
     * @param date          日期
     * @param configRanges  默认配置的所有时间段
     * @param filterExpired 是否过滤已过期（当天 true，明天 false）
     */
    private ReservationTimeVO buildDayReservation(LocalDate date, List<ReservationTimeVO.TimeRange> configRanges, boolean filterExpired) {
        List<ReservationTimeVO.TimeRange> ranges = new ArrayList<>();
        LocalTime now = LocalTime.now();
        for (ReservationTimeVO.TimeRange range : configRanges) {
            // 拷贝对象（避免修改原配置）
            ReservationTimeVO.TimeRange item = new ReservationTimeVO.TimeRange();
            item.setStart(range.getStart());
            item.setEnd(range.getEnd());
            if (filterExpired) {
                // 当天：如果 end < 当前时间，则标记过期
                LocalTime endTime = consultReservationProperties.parseTime(range.getEnd());
                if (endTime.isBefore(now)) {
                    item.setStatus(0); // 已失效
                } else {
                    item.setStatus(1); // 可预约
                }
            } else {
                // 明天全部有效
                item.setStatus(1);
            }
            ranges.add(item);
        }
        return ReservationTimeVO.builder()
                .localDate(date)
                .timeRanges(ranges)
                .build();
    }

    private void checkStartConsult(PatientStartConsultDTO dto) {
        String phone = dto.getPhone();
        Long consultConfigId = dto.getConsultConfigId();
        if (StrUtil.isEmpty(phone)) {
            throw new BusinessException("接听电话不能为空");
        }
        if (ObjectUtil.isNull(consultConfigId)) {
            throw new BusinessException("电话咨询服务不能为空");
        }
        Date expectedEndTime = dto.getExpectedEndTime();
        if (expectedEndTime.before(DateUtil.date())) {
            throw new BusinessException("期望时间已过，可不预约");
        }
    }

    private ConsultFeeConfigEntity validateAndGetConsultConfig(Long consultConfigId) {
        ConsultFeeConfigEntity config = consultFeeConfigService.getById(consultConfigId);
        if (config == null) {
            throw new BusinessException("咨询服务不存在");
        }
        if (!Objects.equals(config.getConfigStatus(), ConsultFeeConfigStatusEnum.ENABLED.getCode())) {
            throw new BusinessException("咨询服务未启用");
        }
        return config;
    }

    /**
     * 构建咨询参数
     */
    private ConsultParamDTO buildConsultParam(PatientStartConsultDTO dto, ConsultFeeConfigEntity config, Integer consultSource) {
        Integer consultType = dto.getConsultType();
        String redisKey = ObjectUtil.equals(consultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                ? RedisKeyGenerator.genConsultKey(dto.getUcDoctorId(), dto.getUcPatientId())
                : RedisKeyGenerator.genNewConsultKey(dto.getUcDoctorId(), dto.getUcPatientId(), consultType);
        return new ConsultParamDTO()
                .setConsultRedisKey(redisKey)
                .setUcDoctorId(dto.getUcDoctorId())
                .setUcPatientId(dto.getUcPatientId())
                .setConsultPrice(config.getCharge().intValue())
                .setFree(config.getCharge() == 0L)
                .setTimes(config.getTimes())
                .setDuration(config.getDuration())
                .setFreeConfigId(config.getId())
                .setGroupId(dto.getGroupId())
                .setConsultType(dto.getConsultType())
                .setDoctorAssistantStart(false)
                .setConsultSource(consultSource)
                .setPatientProfileId(dto.getPatientProfileId());
    }

    /**
     * 保存病情描述（包含图片检查单上传逻辑）
     */
    private MedicalConditionDescriptionEntity saveConditionDescription(PatientStartConsultDTO dto, SimpleCureConsultVO consultVO) {
        try {
            MedicalConditionDescriptionDTO condition = dto.getConditionDescription();
            if (condition == null) {
                return null;
            }
            boolean hasDescription = StrUtil.isNotEmpty(condition.getDescription());
            boolean hasUrlList = CollUtil.isNotEmpty(condition.getUrlList());
            if (!hasDescription && !hasUrlList) {
                return null;
            }
            Long ucPatientId = dto.getUcPatientId();
            Long ucDoctorId = dto.getUcDoctorId();
            MedicalConditionDescriptionDTO descriptionDTO = MedicalConditionDescriptionDTO.builder()
                    .addState(1)
                    .consultId(consultVO.getConsultId())
                    .addTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate())
                    .ucPatientId(ucPatientId)
                    .ucDoctorId(ucDoctorId)
                    .businessId(consultVO.getConsultId())
                    .businessType(dto.getConsultType())
                    .description(condition.getDescription())
                    .build();

            if (hasUrlList) {
                Long checklistId = medicalConditionDescriptionService.uploadConsultChecklist(ucPatientId, dto.getPatientProfileId(), ucDoctorId, condition.getUrlList());
                descriptionDTO.setChecklistId(checklistId);
            }
            return medicalConditionDescriptionService.saveRecord(descriptionDTO);
        } catch (Exception e) {
            log.error("发起电话咨询保存病情描述异常", e);
        }
        return null;
    }

    private ConsultReservationInfo buildConsultReservationInfo(PatientStartConsultDTO patientStartConsultDTO, SimpleCureConsultVO cureConsultVO) {
        ConsultReservationInfo consultReservationInfo = new ConsultReservationInfo();
        CureConsult cureConsult = this.getByConsultId(cureConsultVO.getConsultId());
        List<PatientProfileCommonVO> patientProfileCommonVOS = patientProfileUtil.listPatientProfileInfo(Collections.singletonList(patientStartConsultDTO.getPatientProfileId()));
        if (CollUtil.isEmpty(patientProfileCommonVOS)) {
            throw new BusinessException("就诊人不能为空");
        }
        PatientProfileCommonVO patientProfileCommonVO = patientProfileCommonVOS.get(0);
        consultReservationInfo.setUcDoctorId(cureConsult.getDoctorId());
        consultReservationInfo.setUcPatientId(cureConsult.getPatientId());
        consultReservationInfo.setConsultId(cureConsult.getId());
        consultReservationInfo.setPatientProfileId(patientProfileCommonVO.getPatientProfileId());
        consultReservationInfo.setPatientName(patientProfileCommonVO.getPatientProfileName());
        consultReservationInfo.setPatientGender(patientProfileCommonVO.getGender());
        consultReservationInfo.setPatientAge(patientProfileCommonVO.getAge());
        consultReservationInfo.setPatientPhone(patientStartConsultDTO.getPhone());
        consultReservationInfo.setTalkTimeRemark(patientStartConsultDTO.getTalkTimeRemark());
        consultReservationInfo.setExpectedStartTime(LocalDateTimeUtil.of(patientStartConsultDTO.getExpectedStartTime()));
        consultReservationInfo.setExpectedEndTime(LocalDateTimeUtil.of(patientStartConsultDTO.getExpectedEndTime()));
        consultReservationInfo.setPatientFullNamePinyin(patientProfileCommonVO.getFullNamePinyin());
        consultReservationInfo.setPatientFirstNamePinyin(patientProfileCommonVO.getFirstNamePinyin());
        return consultReservationInfo;
    }

    @Override
    public List<com.drstrong.health.common.vo.cure.CureConsultVO> queryCureConsultInfoList(List<Long> cureConsultIdList) {
        if (CollectionUtil.isEmpty(cureConsultIdList)) {
            return Lists.newArrayList();
        }
        List<CureConsult> cureConsults = this.listByConsultIdList(cureConsultIdList);
        if (CollectionUtil.isEmpty(cureConsults)) {
            return Lists.newArrayList();
        }
        return cureConsults.stream().map(cureConsult -> {
            com.drstrong.health.common.vo.cure.CureConsultVO vo = new com.drstrong.health.common.vo.cure.CureConsultVO();
            vo.setConsultId(cureConsult.getId());
            vo.setConsultType(cureConsult.getConsultType());
            vo.setConsultStatus(cureConsult.getConsultStatus());
            return vo;
        }).collect(Collectors.toList());

    }

    @Override
    public List<DoctorConsultationFeeConfigVo> getDoctorVideoConfiguration(Long ucPatientId, Set<Long> ucDoctorIds, Integer configStatus) {
        log.info("根据医生ucId和患者ucId查询医生视频咨询配置ucPatientId:{} ucDoctorIds:{}", ucPatientId, ucDoctorIds);
        if (Objects.isNull(ucDoctorIds)) {
            return Collections.emptyList();
        }
        // 根据医生ucid进行查询
        List<ConsultFeeConfigEntity> doctorPhoneConfiguration = consultFeeConfigService.listByUcIdAndStatus(ucDoctorIds, ucPatientId == null ? 0L : ucPatientId
                , configStatus == null ? ConsultFeeConfigStatusEnum.ENABLED.getCode() : configStatus, ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue());
        List<DoctorConsultationFeeConfigVo> doctorConsultationFeeConfigVos = new ArrayList<>();
        for (ConsultFeeConfigEntity config : doctorPhoneConfiguration) {
            DoctorConsultationFeeConfigVo configVo = BeanUtil.copyProperties(config, DoctorConsultationFeeConfigVo.class);
            // 设置价格
            if (config.getUcPatientId() == 0L) {
                configVo.setDefaultConsultationFee(config.getCharge());
            } else {
                configVo.setPatientConsultationFee(config.getCharge());
            }
            doctorConsultationFeeConfigVos.add(configVo);
        }
        return doctorConsultationFeeConfigVos;

    }

    @Override
    public void inviteVideoConference(Long consultId, Integer inviterRole) {
        CureConsult consult = this.getByConsultId(consultId);
        if (ObjectUtil.isNull(consult)) {
            throw new BusinessException("视频咨询不存在");
        }
        if (ObjectUtil.notEqual(consult.getConsultStatus(), CommonConsultStatusEnum.CONSULTING.getValue())) {
            throw new BusinessException("当前视频咨询非进行中");
        }
        VideoMeetingRoom room = videoMeetingRoomService.getByBizIdAndBizType(StrUtil.toString(consultId), MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType());
        if (ObjectUtil.isNull(room)) {
            throw new BusinessException("会议不存在");
        }
        boolean isPatient = AccountTypeEnum.isPatient(inviterRole);
        if (BooleanUtil.isTrue(isPatient)) {
            List<MeetingInvitationRecord> invitationRecords = invitationRecordService.getByRoomIdAndInviterId(room.getRoomId(), consult.getPatientId(), AccountTypeEnum.PATIENT.getValue());
            if (CollUtil.isNotEmpty(invitationRecords)) {
                if (invitationRecords.size() >= consultReservationProperties.getPatientVideoConsultMaxInvitationCount()) {
                    throw new BusinessException("邀请次数超过限制");
                }
                MeetingInvitationRecord invitationRecord = invitationRecords.get(0);
                long remainSeconds = consultReservationProperties.getPatientVideoConsultInvitationIntervalSeconds() - ChronoUnit.SECONDS.between(
                        invitationRecord.getCreatedAt(),
                        LocalDateTime.now()
                );
                if (remainSeconds > 0) {
                    String msg = remainSeconds >= 60
                            ? String.format("请%d分钟后重试", (long) Math.ceil(remainSeconds / 60.0))
                            : String.format("请%d秒后重试", remainSeconds);
                    throw new BusinessException(msg);
                }
            }
        }
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(consult.getDoctorId());
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(consult.getPatientId());
        //发送透传、个推
        sendMeetingInvitation(inviterRole, doctorVO, patientVO, room);
    }

    @Override
    public ConsultDurationInfoResponse getConsultDurationInfoById(Long consultId) {
        ConsultDurationInfoResponse response = ConsultDurationInfoResponse.builder().totalDuration(0L)
                .remainingDuration(0L).consultId(StrUtil.toString(consultId)).build();
        Long totalConfigDurationInSeconds = Optional
                .ofNullable(consultFeeConfigDetailService.listByConsultIdList(
                        Collections.singletonList(Long.valueOf(response.getConsultId()))))
                .orElse(Collections.emptyList())
                .stream()
                .mapToLong(cfg -> cfg.getDuration().intValue() * 60)
                .sum();
        response.setTotalDuration(totalConfigDurationInSeconds);
        response.setRemainingDuration(totalConfigDurationInSeconds);
        ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consultId);
        if (ObjectUtil.isNotNull(reservationInfo) && ObjectUtil.equals(reservationInfo.getCommunicationStatus(), 1)) {
            LocalDateTime realStartTime = reservationInfo.getRealStartTime();
            LocalDateTime realEndTime = reservationInfo.getRealEndTime();
            boolean isDefaultEndTime = ObjectUtil.isNotNull(realEndTime) && LocalDate.of(1970, 1, 1).equals(realEndTime.toLocalDate());
            long remainingDuration;
            if (ObjectUtil.isNotNull(realEndTime) && !isDefaultEndTime) {
                remainingDuration = 0L;
            } else {
                long usedSeconds = 0L;
                if (ObjectUtil.isNotNull(realStartTime)) {
                    usedSeconds = Duration.between(realStartTime, LocalDateTime.now()).getSeconds();
                }
                remainingDuration = Math.max(0, totalConfigDurationInSeconds - usedSeconds);
            }
            response.setRemainingDuration(remainingDuration);
        }
        return response;
    }

    private void checkPhoneRemainDuration(CureConsult cureConsult) {
        if (ObjectUtil.equals(
                CureConsultTypeEnum.PHONE_CONSULTATION.getValue(),
                cureConsult.getConsultType()
        ) && cureConsult.getRemainDuration() <= 0) {
            throw new BusinessException("通话时长已用完，无法呼叫");
        }
    }

    private void checkVideoConsultPermission(CureConsult cureConsult, Integer role, Long ucUserId) {
        if (ObjectUtil.equal(AccountTypeEnum.DOCTOR.getValue(), role)) {
            if (ObjectUtil.notEqual(cureConsult.getDoctorId(), ucUserId)) {
                throw new BusinessException("该用户无法进入会议");
            }
            return;
        }
        if (ObjectUtil.equal(AccountTypeEnum.PATIENT.getValue(), role)) {
            if (ObjectUtil.notEqual(cureConsult.getPatientId(), ucUserId)) {
                throw new BusinessException("该用户无法进入会议");
            }
        }
    }

    private void checkMeetingRoom(Long consultId) {
        VideoMeetingRoom meetingRoom = videoMeetingRoomService.getByBizIdAndBizType(
                String.valueOf(consultId),
                MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType()
        );
        if (meetingRoom == null || !StrUtil.equals(meetingRoom.getRoomStatus(), TencentRoomStatusEnum.RUNNING.getValue())) {
            throw new BusinessException("会议无法进入");
        }
    }


    private void sendMeetingInvitation(Integer inviterRole, DoctorVO doctorVO, PatientVO patientVO, VideoMeetingRoom room) {
        boolean inviterIsDoctor = AccountTypeEnum.isDoctor(inviterRole);

        MeetingInviteUserBO inviter = inviterIsDoctor
                ? meetingInviteContextBO.buildFromDoctor(doctorVO)
                : meetingInviteContextBO.buildFromPatient(patientVO);

        MeetingInviteUserBO invitee = inviterIsDoctor
                ? meetingInviteContextBO.buildFromPatient(patientVO)
                : meetingInviteContextBO.buildFromDoctor(doctorVO);
        MeetingInvitationMessage msg = buildInvitationMessage(inviter, invitee, room);
        if (inviterIsDoctor) {
            sendImCmd(invitee, msg);
        } else {
            ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(Long.valueOf(room.getBizId()));
            VideoInvitationGeTuiPayloadInfo.VideoInvitationPayloadExtra extra = BeanUtil.copyProperties(msg, VideoInvitationGeTuiPayloadInfo.VideoInvitationPayloadExtra.class);
            extra.setInviterName(reservationInfo.getPatientName());
            VideoInvitationGeTuiPayloadInfo payloadInfo = VideoInvitationGeTuiPayloadInfo.builder()
                    .type(GeTuiConstant.MEETING_INVITATION_PUSH_TYPE).extra(extra).build();
            sendGetuiPush(doctorVO, payloadInfo);
        }
        //保存邀请记录
        MeetingInvitationRecord invitationRecord = new MeetingInvitationRecord();
        invitationRecord.setRoomId(room.getRoomId());
        invitationRecord.setInviterId(inviter.getUcUserId());
        invitationRecord.setInviterRole(inviterRole);
        invitationRecord.setInviteeId(invitee.getUcUserId());
        invitationRecord.setInviteeRole(inviterIsDoctor ? AccountTypeEnum.PATIENT.getValue() : AccountTypeEnum.DOCTOR.getValue());
        invitationRecord.setInviteTime(LocalDateTime.now());
        invitationRecordService.save(invitationRecord);
    }

    private MeetingInvitationMessage buildInvitationMessage(MeetingInviteUserBO inviter,
                                                            MeetingInviteUserBO invitee,
                                                            VideoMeetingRoom room) {
        MeetingInvitationMessage msg = new MeetingInvitationMessage();
        msg.setInviterAccount(inviter.getEmUserId());
        msg.setInviterName(inviter.getName());
        msg.setInviterImg(inviter.getAvatar());

        msg.setInviteeAccount(invitee.getEmUserId());
        msg.setInviteeName(invitee.getName());
        msg.setInviteeImg(invitee.getAvatar());

        msg.setInvitationText(consultReservationProperties.getConsultMeetingInvitationText());
        msg.setRoomId(room.getRoomId());
        msg.setConsultId(room.getBizId());

        ConsultReservationInfo reservationInfo = Optional.of(consultReservationInfoService.getByConsultId(Long.valueOf(room.getBizId()))).orElse(new ConsultReservationInfo());
        msg.setUcDoctorId(reservationInfo.getUcDoctorId());
        msg.setUcPatientId(reservationInfo.getUcPatientId());
        LocalDateTime confirmTime = reservationInfo.getConfirmTime();
        msg.setConfirmTime(DateUtils.dateToStr(reservationInfo.getConfirmTime(), DateUtils.YY_MM_DD_HH_MM_SS));
        return msg;
    }

    private void sendImCmd(MeetingInviteUserBO invitee, MeetingInvitationMessage msg) {
        CmdMessageDTO cmd = new CmdMessageDTO();
        cmd.setChatType(ChartTypeEnum.USERS.getValue());
        cmd.setAction(MsgTypeEnum.MEETING_INVITATION.getBusinessType());
        cmd.setTo(invitee.getUcUserId().toString());
        cmd.setToType(invitee.getUserType());
        cmd.setData(BeanUtil.beanToMap(msg));

        imServicePlus.sendCmdMessage(cmd);
    }

    private void sendGetuiPush(DoctorVO doctor, VideoInvitationGeTuiPayloadInfo payloadInfo) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm"));
            SingleCidRequest request = SingleCidRequest.builder()
                    .title(ConsultMsgConstant.VIDEO_CONSULT_INVITATION_TITLE)
                    .body(String.format(ConsultMsgConstant.PATIENT_INITIATE_VIDEO_INVITATION_MSG,
                            Optional.ofNullable(payloadInfo).map(VideoInvitationGeTuiPayloadInfo::getExtra)
                                    .map(VideoInvitationGeTuiPayloadInfo.VideoInvitationPayloadExtra::getInviterName).orElse(StrUtil.EMPTY)))
                    .appTerminalCode(GeTuiConstant.BACKLOG_APP_TERMINAL_CODE)
                    .ucUserId(doctor.getUcUserId())
                    .ucUserRole(AccountTypeEnum.DOCTOR.getValue())
                    .pushType(GeTuiConstant.PUSHTYPE_NORMAL)
                    .payload(objectMapper.writeValueAsString(payloadInfo))
                    .build();
            thirdPartyFeignPlus.singleCid(request);
        } catch (Exception e) {
            log.error("invoke CureConsultServiceImpl.sendGetuiPush error", e);
        }
    }

}
