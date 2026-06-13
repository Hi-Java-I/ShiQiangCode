package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.enums.ReserveStateEnum;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.EffectiveScanConstant;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.constant.UserConstant;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.dto.survey.DoctorRelationSurveyIllInfoDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.followup.PatientFollowUpPlanCardVO;
import com.drstrong.health.common.im.DoctorRelationSurveyMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.wechat.TextDetailMessageDTO;
import com.drstrong.health.common.mq.wechat.TextMessageDTO;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
import com.drstrong.health.common.request.SendWorkOrderRequest;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorBaseInfoResponse;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.common.vo.EfficacyFollowupBacklogVO;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.PatientPrescriptionVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.finance.model.enums.DoctorSunshineScanConditionEnum;
import com.drstrong.health.finance.model.request.EffectiveScanSaveRequest;
import com.drstrong.health.finance.model.request.SunshineScanEffectiveRequest;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.constants.UcUserSourceCacheConstants;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UcWeixinOpenidDTO;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mysql.jdbc.exceptions.jdbc4.MySQLIntegrityConstraintViolationException;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bp.support.context.ResourceHolder;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.utils.JwtHelper;
import com.naiterui.ehp.bp.support.utils.JwtUser;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.biz.IdcardUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.encypt.DESPlus;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.IPUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.patient.api.HuaweiCloudApi;
import com.naiterui.ehp.bs.patient.bo.notice.DoctorAdviceReminderCase;
import com.naiterui.ehp.bs.patient.bo.notice.OfflineCase;
import com.naiterui.ehp.bs.patient.bo.notice.RegisterParamBO;
import com.naiterui.ehp.bs.patient.bo.notice.RequireReplyMsg;
import com.naiterui.ehp.bs.patient.config.BindDoctorHelpMsgConfig;
import com.naiterui.ehp.bs.patient.config.FiveMsg;
import com.naiterui.ehp.bs.patient.config.HelpMsg;
import com.naiterui.ehp.bs.patient.constants.BusinessConstant;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.constants.RegisterConstant;
import com.naiterui.ehp.bs.patient.dao.*;
import com.naiterui.ehp.bs.patient.domain.InvitationRecordEntity;
import com.naiterui.ehp.bs.patient.domain.PatientDoctorBaseInfoVo;
import com.naiterui.ehp.bs.patient.dto.bind.ConsultDoctorTeamDTO;
import com.naiterui.ehp.bs.patient.dto.bind.DrPatientBindDTO;
import com.naiterui.ehp.bs.patient.dto.cure.SimpleConsultChargeDTO;
import com.naiterui.ehp.bs.patient.dto.emr.HealthInfoDTO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.*;
import com.naiterui.ehp.bs.patient.handler.IMGroupHandler;
import com.naiterui.ehp.bs.patient.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.patient.handler.PatientBindDoctorMQHandler;
import com.naiterui.ehp.bs.patient.handler.PatientProfileHandler;
import com.naiterui.ehp.bs.patient.mapper.InnerMapper;
import com.naiterui.ehp.bs.patient.mapper.InvitationRecordMapper;
import com.naiterui.ehp.bs.patient.mapper.PatientDoctorMapper;
import com.naiterui.ehp.bs.patient.mapper.PatientMapper;
import com.naiterui.ehp.bs.patient.mq.handler.DoctorAssistantMqHandler;
import com.naiterui.ehp.bs.patient.mq.handler.MqMessageHandler;
import com.naiterui.ehp.bs.patient.mq.handler.PatientNoticeRecordHandler;
import com.naiterui.ehp.bs.patient.mq.handler.RecordBindSourceMqHandler;
import com.naiterui.ehp.bs.patient.plus.*;
import com.naiterui.ehp.bs.patient.service.*;
import com.naiterui.ehp.bs.patient.service.cache.DrTeamPatientCacheManager;
import com.naiterui.ehp.bs.patient.service.eventTrace.factory.ScanBindingDoctorEvent;
import com.naiterui.ehp.bs.patient.service.eventTrace.factory.ScanBindingDoctorRecordFactory;
import com.naiterui.ehp.bs.patient.service.message.wechat.properties.WeChatMessageProperties;
import com.naiterui.ehp.bs.patient.service.remote.UcUserFacadePlus;
import com.naiterui.ehp.bs.patient.utils.*;
import com.naiterui.ehp.bs.patient.utils.cache.BaseParamCacheUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.utils.ip.IPSeeker;
import com.naiterui.ehp.bs.patient.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.patient.vo.DeviceVO;
import com.naiterui.ehp.bs.patient.vo.DeviceVerifyVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.inner.InnerPatientVO;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorVO;
import com.naiterui.ehp.bs.patient.vo.parameters.ChangeBindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.parameters.DepartmentVO;
import com.naiterui.ehp.bs.patient.vo.patient.*;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientBaseParam;
import com.naiterui.ehp.bs.patient.vo.requestparam.WXParam;
import com.naiterui.ehp.bs.patient.vo.responseparam.AccessTokenParam;
import com.naiterui.ehp.bs.patient.vo.responseparam.WxUserParam;
import com.naiterui.ehp.bs.patient.vo.scale.DoctorSurveyVO;
import com.naiterui.ehp.bs.wechat.constants.WeChatCache;
import com.naiterui.ehp.bs.wechat.param.custom.ImageMsgParam;
import com.naiterui.ehp.bs.wechat.protocol.result.UserInfo;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.IWebAuthorizeApiService;
import com.naiterui.ehp.bs.wechat.service.impl.WebAuthorizeApiServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigInteger;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 患者基础业务逻辑实现
 *
 * @version 2015年6月18日 下午5:07:56 by Amber
 * @Description <详细描述>
 * @see IPatientService
 */
@Service
@Slf4j
public class PatientServiceImpl implements IPatientService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);

    private static final String KEY_PREFIX = "idemp:helloFive:";
    @Autowired
    private IPatientDao patientDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private IWeixinInfoDao weixinInfoDao;
    @Autowired
    private ICityDao cityDao;
    @Autowired
    private IPatientSuggestionDao patientSuggestionDao;
    @Autowired
    private IDepartmentDao departmentDao;
    @Autowired
    private IPatientDoctorService patientDoctorService;
    @Autowired
    private IPatientRecordService patientRecordService;
    @Autowired
    private IPatientPartyUserDao patientPartyUserDao;
    @Autowired
    private IDrConsultReportDao cousultReportDao;
    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;
    @Autowired
    private IPatientFamilyService patientFamilyService;
    @Autowired
    private IPatientWeixinLogService weixinLogService;
    @Resource
    private EmrFeignClientPlus emrFeignClientPlus;

    @Autowired
    private ICustomMsgApiService customMsgApiService;
    @Autowired
    private IWebAuthorizeApiService webAuthorizeApiService;
    @Autowired
    private ITemplateNoticeService templateNoticeService;
    @Autowired
    private HuaweiCloudApi huaweiCloudApi;
    @Autowired
    private WebAuthorizeApiServiceImpl webAuthorizeApiServiceImpl;

    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IMGroupHandler impGroupHandler;

    @Autowired
    private InnerMapper innerMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Value("#{${wx.passive.reply.image.media.id}}")
    private Map<Integer, String> mediaIdMap;

    @Value("${wx.passive.reply.number.five}")
    private String replyNumberFive;

    @Value("${bd.reserve.workOrder.interval:1}")
    private Integer bdReserveWorkerOrderInterval;

    @Value("${bd.reserve.workOrder.partition:300}")
    private Integer bdReserveWorkerOrderPartition;

    @Autowired
    private InvitationRecordMapper invitationRecordMapper;

    @Autowired
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    EmrFeginClient emrFeginClient;

    @Autowired
    RecordBindSourceMqHandler recordBindSourceMqHandler;

    @Autowired
    private ImServicePlus imServicePlus;

    @Resource
    private DoctorFeignClientPlus doctorFeignClientPlus;

    @Resource
    private BindDoctorHelpMsgConfig bindDoctorHelpMsgConfig;

    @Resource
    private PatientBindDoctorMQHandler patientBindDoctorMQHandler;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private IFollowFeignClient followFeignClient;

    @Resource
    private ImMsgFeginClient imMsgFeginClient;

    @Resource
    private PatientFacade patientFacade;

    @Resource
    private PatientNoticeRecordHandler patientNoticeRecordHandler;

    /**
     * 3h延迟消息
     */
    @Value(value = "${bs.patient.rocketmq.delay-seconds.creat-fill-health-info-work-order}")
    private Long creatFillHealthInfoWorkOrderDelaySeconds;

    @Value(value = "${bs.patient.rocketmq.topic.create-fill-health-info-work-order}")
    private String createFillHealthInfoWorkOrderTopic;

    @Value(value = "${bs.patient.rocketmq.tag.tagId_fill_health_info_work_order}")
    private String fillHealthInfoWorkOrderTag;

    @Autowired
    private CureFeignClient cureFeignClient;

    @Value("${private.group.system.message:true}")
    private Boolean privateGroupSysMsg;

    @Value("${private.group.healthInfo.message:true}")
    private Boolean privateGroupHealthInfoMsg;

    @Value("${bind.hello.doctor-assistant-message}")
    private String doctorAssistantSayHelloMessage;

    @Value(value = "${bs.patient.rocketmq.topic.health-info-3h-check}")
    private String healthInfo3hCheckTopic;

    @Value(value = "${bs.patient.rocketmq.tag.health-info-3h-check}")
    private String healthInfo3hCheckTag;

    /**
     * 扫码后建档校验触发时间(3h)
     */
    @Value(value = "${bs.patient.rocketmq.delay-seconds.health-info-3h-check:10800}")
    private Long healthInfo3hCheckSeconds;


    @Value(value = "${bs.patient.rocketmq.topic.invite-pre-offline-3h}")
    private String invitePreOffline3hTopic;

    @Value(value = "${bs.patient.rocketmq.tag.invite-pre-offline-3h}")
    private String invitePreOffline3hTag;

    @Value(value = "${bs.patient.rocketmq.delay-seconds.invite-pre-offline:0}")
    private Long invitePreOfflineSeconds;

    /**
     * 有效扫码绩效开关-原逻辑
     */
    @Value(value = "${bs.patient.old.effective.scan.switch:false}")
    private Boolean oldEffectiveScanSwitch;

    /**
     * 有效扫码绩效开关-全病程优化一期新判断逻辑
     */
    @Value(value = "${bs.patient.new.effective.scan.switch:true}")
    private Boolean newEffectiveScanSwitch;

    @Value(value = "${bs.patient.rocketmq.topic.supplement.medical.record}")
    private String supplementMedicalRecordTopic;

    @Value(value = "${bs.patient.rocketmq.topic.scan.check.patient.disease.delay}")
    private String scanCheckPatientDiseaseDelayTopic;

    @Value(value = "${bs.patient.rocketmq.topic.scan.check.patient.disease.delay.3h:10800}")
    private Long scanCheckPatientDiseaseDelay3hSeconds;

    @Value(value = "${bs.patient.rocketmq.supplement.medical.record.3h:10800}")
    private Long supplementMedicalRecord3hSeconds;

    /**
     * 扫码发送补充诊疗记录卡片开关
     */
    @Value(value = "${bs.patient.send.invite.pre.offline.switch:true}")
    private Boolean sendInvitePreOfflineSwitch;

    /**
     * 扫码发送补充诊疗记录卡片开关时间（测试使用）
     */
    @Value(value = "${bs.patient.send.invite.pre.offline.second:300}")
    private Long sendInvitePreOfflineSecond;

    @Value("#{'${bs.patient.binding.second.push.type.list}'.split(',')}")
    private List<Integer> bindingSecondPushTypeList;

    @Value("#{'${bs.patient.scan.first.push.type.list}'.split(',')}")
    private List<Integer> scanFirstPushTypeList;

    @Value("#{'${bs.patient.scan.second.push.type.list}'.split(',')}")
    private List<Integer> scanSecondPushTypeList;

    @Value("#{'${bs.patient.push.supplement.right.now.type.list}'.split(',')}")
    private List<Integer> pushSupplementRightNow;

    @Resource
    private DrTeamPatientCacheManager drTeamPatientCacheManager;

    @Resource
    private WeChatMessageProperties weChatMessageProperties;


    @Autowired
    private PatientProfileHandler patientProfileHandler;

    @Resource
    private PatientDoctorMapper patientDoctorMapper;

    @Autowired
    private DhDoctorHelperFacade doctorHelperFacade;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Autowired
    private IPatientProfileService patientProfileService;


    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${medical.advice.content:需门诊预约复诊日为：%s}")
    private String medicalAdviceContent;

    @Value("${wechat.official.account.pendingMedicalPath:pages/hospital/registerDetail?reserveId=%s&fromWechat=1}")
    private String pendingMedicalPath;

    @Value(value = "${bs.patient.bind.delete.flag:1}")
    private Integer deleteDoctorPatientFlag;

    @Resource
    private EventTraceSDK eventTraceSDK;

    // 对应枚举 com.drstrong.health.common.enums.UserTypeEnum
    @Value("#{'${bs.patient.can.consult.account.type:1}'.split(',')}")
    private List<Integer> canConsultAccountType;

    // 对应枚举 com.drstrong.health.common.enums.DoctorTeamRoleEnum
    @Value("#{'${bs.patient.can.consult.group.role:0,1,2}'.split(',')}")
    private List<Integer> canConsultGroupRole;

    @Resource
    private UserFeignClientPlus userFeignClientPlus;

    @Value(value = "${bs.patient.rocketmq.topic.backlog.doctor.team.consult}")
    private String backlogDoctorTeamConsultTopic;

    @Value(value = "${bs.patient.rocketmq.tag.backlog.doctor.team.consult}")
    private String backlogDoctorTeamConsultTag;

    @Value(value = "${backlog.doctor.team.consult.expired.time.hours:48}")
    private Integer backlogExpiredTimeHours;

    private static final String[] WEEK = new String[]{"周日", "周一", "周二", "周三", "周四", "周五", "周六"};

    private static final List<Integer> SOURCE_LIST = Arrays.asList(
            UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.BD_PAYMENT_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue()
    );

    private static final List<Integer> ACCOMPANY_SOURCE_LIST = Arrays.asList(
            UcUserSourceEnum.WECHAT_BD_ACCOMPANY_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.BD_SMS_REGISTER_LINK.getValue(),
            UcUserSourceEnum.BD_PAYMENT_LINK.getValue(),
            UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.WECHAT_PATIENT_DOCTOR_CODE.getValue()
    );


    /**
     * B2C端根据患者unionId查询患者私人医生列表
     *
     * @param unionId
     * @return
     * @throws BusinessException
     * @Author linhf
     * @Date 2016年4月13日
     * @since 1.0.0
     */
    @Override
    public PageVO<DoctorVO> getMyPrivateDoctors(String unionId, int page, int num) throws BusinessException {
        // 读库-根据unionId查询患者信息
        Patient patient = this.patientDao.getPatientByUnionId(unionId);
        // 校验患者信息
        if (null == patient || patient.getId() == null) {// 用户状态
            LOGGER.error("patient private doctor ERROR ;check patient is null or patient accountStatus is 1(禁用) ; illegal param:unionId=", unionId);
            throw new BusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        if (patient.getAccountStatus() == 1) {// 用户状态 0：正常；1：禁用

            LOGGER.error("patient private doctor ERROR ;check patient is null or patient accountStatus is 1(禁用) ; illegal param:unionId=", unionId);
            throw new BusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 根据患者id查询患者的所有私人医生列表ids

        return this.patientDoctorService.getMyPrivateDoctor(patient.getId(), page, num, null);
    }

    @Override
    public PatientVO getPatientBaseInfo(Long id) throws PatientBusinessException {
        Patient patient = this.patientDao.get(id);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("getPatientBaseInfo Error ; patient not exist : patientId {}", id);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getPatientBaseInfo Error ; patient account status wrong : patientId {}", id);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        return this.buildBaseInfo(patient);
    }

    private WeixinInfo updateWeixinInfo(WXParam wxParam) {
        return this.updateWeixinInfo(wxParam, 0L);
    }

    private WeixinInfo updateWeixinInfo(WXParam wxParam, Long partyUserId) {
        // 按unionId进行匹配用户信息
        WeixinInfo weixinInfo = this.weixinInfoDao.getWeixinInfo(wxParam.getUnionId(), wxParam.getOpenid());
        if (weixinInfo == null) {// 新建纪录
            weixinInfo = this.updateWeiXinInfo(null, wxParam, partyUserId);
            this.weixinInfoDao.save(weixinInfo);
        } else {// 更新纪录
            weixinInfo = this.updateWeiXinInfo(weixinInfo, wxParam, partyUserId);
            this.weixinInfoDao.saveOrUpdate(weixinInfo);
        }
        return weixinInfo;
    }

    @Override
    public PatientVO regist(WXParam wxParam) throws BusinessException {
        // 写库查询是否已有患者用户
        Patient patient = this.patientDao.getPatientByUnionId(wxParam.getUnionId());

        boolean old = false;

        // 处理微信基础信息(存储备用) 新增或更新
        WeixinInfo weixinInfo = this.updateWeixinInfo(wxParam);

        if (patient == null) {// 新建用户
            patient = new Patient();
            patient.setOpenId(wxParam.getOpenid());
            patient.setUnionId(wxParam.getUnionId());
            patient.setHeadUrl(wxParam.getHeadimgurl());
            patient.setGender(wxParam.getSex());
            patient.setNickName(wxParam.getNickname());
            // 注册与绑定分开，注册时默认为自主注册来源，绑定时会修改为推荐注册。待注册绑定接口统一后，会解决此问题。
            patient.setRegistSource(PatientConstant.REGIST_SOURCE_SELF);
            try {
                this.patientDao.save(patient);
            } catch (Exception e) {
                // 异常处理
                Exception target = (Exception) e.getCause();
                // 最底层异常
                while (target.getCause() != null) {
                    target = (Exception) target.getCause();
                }
                // 主键外键冲突
                if (target instanceof MySQLIntegrityConstraintViolationException) {
                    throw new BusinessException(ExceptionCodes.SUCCESS);
                }
                throw new BusinessException(ExceptionCodes.SUCCESS);
            }

            // 初始化城市信息
            this.updateCityInfo(patient, weixinInfo.getCity(), weixinInfo.getProvince());
        } else {// 老用户
            // 基础信息可能会更新
            patient.setHeadUrl(wxParam.getHeadimgurl());
            patient.setGender(wxParam.getSex());
            patient.setNickName(wxParam.getNickname());
            if (patient.getAccountStatus() != 0) { // 账户异常，请联系客服
                LOGGER.error("regist Error ; patient account status wrong : openId {}", wxParam.getOpenid());
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
            }
            // 1.0数据测试环境openId统一，如果多公众号同时运行需调整
            if (!wxParam.getOpenid().equals(patient.getOpenId())) {
                patient.setOpenId(wxParam.getOpenid());
            }

            // 老用户
            old = true;
        }

        // 更新患者信息
        this.patientDao.update(patient);

        // 构造返回信息
        PatientVO patientVo = new PatientVO();
        patientVo.setPatientId(patient.getId());
        patientVo.setOld(old);
        // 是否有私人医生
        List<BigInteger> ids = this.patientDao.getPersonalIds(patient.getId());
        if (ids.size() > 0) {
            patientVo.setHavePersonal(true);
        } else {
            patientVo.setHavePersonal(false);
        }
        return patientVo;
    }

    @Override
    @Transactional
    public PatientVO login(String openId) throws BusinessException {
        // 写库查询患者信息
        Patient patient = this.patientDao.getPatientByOpenId(openId);

        PatientVO patientVo;
        // 患者不存在
        if (patient == null) {
            LOGGER.error("login Error ; patient not exist : openId {}", openId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("login Error ; patient account status wrong : openId {}", openId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        patientVo = new PatientVO();
        patientVo.setPatientId(patient.getId());
        patientVo.setToken(DESPlus.gengerateLoginToken(patient.getId(), patient.getUnionId()));
        patientVo.setUnionId(patient.getUnionId());
        return patientVo;
    }

    @Override
    public PatientVO saveBaseInfo(Long patientId, PatientBaseParam baseParam) throws BusinessException {
        //  写库获取基础信息，后续会更新
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("saveBaseInfo Error ;patient not exist : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("saveBaseInfo Error ;patient account status wrong : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }

        // 更新
        // 名字非空且不等于原名
        // 调整非空判断，增加非空字符串校验 Change By Gaoll - 2015-9-24 16:49:50
        // 表情过滤name = ""
        // baseParam.setName(NameUtils.handleUtf8mb4(baseParam.getName(), ""));
        if (null != baseParam.getName() && "".equals(baseParam.getName().trim())) {
            LOGGER.error("saveBaseInfo Error ; patient name is empty : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NAME_IS_NULL);
        }
        //校验姓名合法
        if (StringUtils.isNotBlank(baseParam.getName()) && !StringUtil.valRealName(baseParam.getName())) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NAME_NOT_RULE);
        }
        if (!StringUtils.isEmpty(baseParam.getName()) && !baseParam.getName().equals(patient.getName())) {
            String replaceName = baseParam.getName().trim().replace("•", "·");
            baseParam.setName(replaceName);
            patient.setName(replaceName);
            patient.setFullNamePinyin(PinyinUtil.getPinyin(patient.getName()).replaceAll(" ", ""));
            patient.setFirstNamePinyin(PinyinUtil.getFirstLetter(patient.getName(), "").toUpperCase());
        }
        // 年龄非空切不等于原值
        if (null != baseParam.getAge() && (null == patient.getAge() || baseParam.getAge().compareTo(patient.getAge()) != 0)) {
            patient.setAge(baseParam.getAge());
        }

        // 城市非空且不等于原城市id
        if (null != baseParam.getCityId() && (null == patient.getCityId() || baseParam.getCityId().compareTo(patient.getCityId()) != 0)) {
            patient.setCityId(baseParam.getCityId());
        }
        // 身份证非空
        if (StringUtils.isNotEmpty(baseParam.getIdCard())) {
            String idCard = baseParam.getIdCard();
            // 长度规则校验(这里只限制最长18位的限制，防止随意输入进行入库)
            if (idCard.length() > 18) {
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ID_CARD_NOT_RULE);
            }
            // 末尾为*的替换成X
            if (idCard.length() == 18 && idCard.toUpperCase().endsWith("*")) {
                idCard = idCard.substring(0, 17) + "X";
            }
            // 合法校验
            if (!IdcardUtils.validateCard(idCard)) {
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ID_CARD_NOT_RULE);
            }
            // 校验身份证号实名
//            TencentApi.idCardVerification(patientId, idCard, baseParam.getName());
            huaweiCloudApi.idCardVerification(patientId, idCard, baseParam.getName());
            patient.setIdCard(baseParam.getIdCard());
            //没有手机号也设置实名认证成功
            patient.setStatus(Patient.REAL_STATUS_SUCCESS);
            //根据证件号获取出生日期，性别
            this.getBirthAndGender(patient);
        }
        String birthday = null != patient.getBirthday() ? DateUtil.parseDateToString(patient.getBirthday(), DateUtil.DATE_TIME_FORMAT) : "";
        // 出生日期非空且不等于原有出生日期
        if (!StringUtils.isEmpty(baseParam.getBirthday()) && (null == patient.getBirthday() || !baseParam.getBirthday().equals(birthday))) {
            patient.setBirthday(DateUtil.parseStrToDateTime(baseParam.getBirthday()));
        }
        // 性别不为空且不等于原值
        if (null != baseParam.getGender() && (null == patient.getGender() || baseParam.getGender().compareTo(patient.getGender()) != 0)) {
            patient.setGender(baseParam.getGender());
        }
        // 更新患者信息
        this.patientDao.saveOrUpdate(patient);
        // 更新家庭成员本人信息
        this.patientFamilyService.insertOrUpdateSelf(patient);

        return this.buildBaseInfo(patient);
    }

    /**
     * @param patient 患者信息
     * @return
     * @throws
     * @method
     * @author chengqiang
     * @description 根据证件号获取出生日期，性别
     * @date 2018/11/26 15:04
     **/
    private void getBirthAndGender(Patient patient) {

        try {
            String birthStr = IdcardUtils.getBirthByIdCard(patient.getIdCard());
            patient.setBirthday(DateUtil.parseStrToCustomPatternDate(birthStr, DateUtil.DAY_TIME_FORMAT));
            String genderStr = IdcardUtils.getGenderByIdCard(patient.getIdCard());
            patient.setGender(PatientConstant.GENDER_MALE_M.equals(genderStr) ?
                    Patient.GENDER_MALE : Patient.GENDER_FEMALE);
        } catch (Exception e) {
            LOGGER.error("根据证件号获取出生日期，性别异常，证件号：{}", patient.getIdCard(), e);
        }
    }

    @Override
    public PatientVO savePhone(Long patientId, String phoneNum) throws PatientBusinessException {
        //  写库获取基础信息，后续会更新
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("savePhone Error ; patient not exist : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("savePhone Error ; patient account status wrong : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 如果手机号已经存在，不可以保存。手机号唯一
        Patient exist = this.patientDao.getByPhone(phoneNum, patient.getAgencyId());
        if (exist != null) {
            LOGGER.error("savePhone Error ; patient phoneNum in used : patientId {},phoneNum {}", patientId, phoneNum);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_PHONE_EXIST);
        }
        // 是否首次绑定手机号
        boolean first = StringUtils.isBlank(patient.getPhone());
        patient.setPhone(phoneNum);
        // 身份证号、手机号都有值则认证通过
        patient.setStatus(!StringUtils.isEmpty(patient.getIdCard()) ? Patient.REAL_STATUS_SUCCESS : patient.getStatus());
        this.patientDao.saveOrUpdate(patient);
        if (first) {
            // 首次激活处理推广医生积分
            this.addNewPatientPoint(patientId);
            // 清除新患者缓存，包括全部新患者集合中得key
            PatientCacheUtil.removeNewPatientInfoFromRedis(patientId);
            // 首次绑定 异步通知b2c更新
            //this.asynchronousService.synchronousPhoneToB2c(patient.getUnionId(), phoneNum);
        }

        // 异常情况不能影响手机号的绑定
        try {
            // 更新患者手机号相关手机联系人以及诊疗记录同步处理
            this.patientRecordService.updatePatientRecord(patient);
            // 更新家庭成员本人信息
            this.patientFamilyService.insertOrUpdateSelf(patient);
        } catch (Exception e) {
            // 手机联系人诊疗记录更新失败不影响绑定手机号，记录日志
            LOGGER.error("update patient record faild patientId {}, phone {}", patientId, phoneNum, e);
        }

        PatientVO patientVO = this.buildBaseInfo(patient);
        patientVO.setFirstBind(first);
        patientVO.setToken(patient.getToken());

        return patientVO;
    }

    @Override
    public void savePhone(String unionId, String phone) throws BusinessException {
        // 如果手机号已经存在，不可以保存。手机号唯一
        Patient patient = this.patientDao.getByPhone(phone);
        if (patient != null) {
            if (patient.getUnionId().equals(unionId)) {
                // 患者已绑定该手机号，记录日志，直接返回，没有任何异常。
                LOGGER.info("savePhone patient has binded this num : unionId {}, phone {}", unionId, phone);
                throw new BusinessException(ExceptionCodes.COMM_USER_HAS_BIND_PHONE);
            } else {
                // 手机号已被其他患者绑定，记录日志，直接返回，没有任何异常。
                LOGGER.info("savePhone phone num has been binded others: unionId {}, phone {}", unionId, phone);
                throw new BusinessException(ExceptionCodes.COMM_PHONE_NUM_HAS_BEAN_USED);
            }
        }
        //  获取患者实体信息
        patient = this.patientDao.getPatientByUnionId(unionId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("savePhone Error ; patient not exist: unionId {}, phone {}", unionId, phone);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 用户账号异常,被禁用的患者不同步手机号
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("savePhone Error ; patient account status wrong : unionId {}, phone {}", unionId, phone);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 是否首次绑定手机号
        boolean first = StringUtils.isBlank(patient.getPhone());
        // 没有手机号的患者，同步手机号，并处理用户激活相关逻辑，已有手机号的患者不做处理
        if (first) {
            patient.setPhone(phone);
            this.patientDao.saveOrUpdate(patient);
            this.handleFirstBind(patient.getId());
        }
    }

    /**
     * 构造患者基础信息返回
     *
     * @param patient 患者实体
     * @return PatientVo <基础信息返回>
     * @History 2015年6月24日 下午8:27:53 by Amber
     */
    private PatientVO buildBaseInfo(Patient patient) {
        PatientVO patientVo = new PatientVO();
        patientVo.setPatientId(patient.getId());
        patientVo.setPhoto(patient.getHeadUrl() == null ? "" : patient.getHeadUrl());
        patientVo.setName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName());
        patientVo.setAge(patient.getAge() == null ? "" : patient.getAge().toString());
        patientVo.setGender(patient.getGender());
        patientVo.setPhone(patient.getPhone());
        patientVo.setCityId(patient.getCityId());
        patientVo.setIdNo(patient.getIdCard());
        patientVo.setBirthday(null != patient.getBirthday() ? (DateUtil.addHours(patient.getBirthday(), 12)).getTime() : null);
        patientVo.setOpenId(patient.getOpenId());
        patientVo.setUnionId(patient.getUnionId());
        patientVo.setRealStatus(patient.getStatus());
        //0未填写，1已填写
        patientVo.setPhoneStatus(StringUtils.isBlank(patient.getPhone()) ? Patient.REAL_STATUS_UNAUDIT : Patient.REAL_STATUS_SUCCESS);
        patientVo.setStatus(patient.getStatus());
        patientVo.setAgencyId(patient.getAgencyId());
        return patientVo;
    }

    @Override
    public PatientVO getSimpleInfo(Long patientId, String unionKey) throws PatientBusinessException {
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("getSimpleInfo Error ; patient not exist : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getSimpleInfo Error ; patient account status wrong : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }

        PatientVO simple = new PatientVO();
        simple.setPatientId(patient.getId());
        simple.setCanTalk(patient.cantalk());
        simple.setName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName());
        simple.setOpenId(patient.getOpenId());
        simple.setPhoto(patient.getHeadUrl() == null ? "" : patient.getHeadUrl());
        // 缓存没有时取数据库数据
        List<BigInteger> ids = this.patientDao.getPersonalIds(patientId);
        Integer personalNum = ids.size();
        if (ids.size() == 1) {
            // 只有一个私人医生时，设置医生id
            simple.setDefautDr(ids.get(0).toString());
        }
        simple.setPersonalNum(personalNum.toString());
        simple.setRealStatus(patient.getStatus());
        return simple;
    }

    @Override
    public SimpleInfo getSimpleInfo(Long patientId) {
        Patient patient = this.patientDao.get(patientId);
        if (patient != null) {
            SimpleInfo simpleInfo = new SimpleInfo();
            simpleInfo.setId(patient.getId());// 患者ID
            simpleInfo.setName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName());// 姓名
            simpleInfo.setPhoto(patient.getHeadUrl());// 头像
            simpleInfo.setGender(patient.getGender());// 性别
            simpleInfo.setPhone(patient.getPhone());// 手机
            simpleInfo.setAge(patient.getAge());// 年龄
            // 获取积分余额
            Map<String, String> params = new HashMap<>();
            params.put("patientId", patientId.toString());
            String string = ConfigKeyUtil.getString("b2c.api.url") + "/patient/account";
            HttpClientUtil.HttpVO doMapParamPost = HttpClientUtil.doMapParamPost(string, params);
            if (doMapParamPost != null) {
                LOGGER.info("返回状态:{} 返回数据:{}", doMapParamPost.getStatus(), doMapParamPost.getData());
                ObjectMapper mapper = new ObjectMapper();
                try {
                    B2CResponse b2cResponse = mapper.readValue(doMapParamPost.getData(), B2CResponse.class);
                    if (b2cResponse.getCode() == 0) {
                        List<B2cInfo> data = b2cResponse.getData();
                        B2cInfo b2cInfo = data.get(0);
                        try {
                            Integer balance = Integer.parseInt(b2cInfo.getAcounts());
                            simpleInfo.setBalance(balance == null ? 0 : balance);// 余额
                        } catch (Exception e) {
                            LOGGER.error("余额转换失败。余额:{}", b2cInfo.getAcounts(), e);
                        }
                        simpleInfo.setPointNum(b2cInfo.getPoints());// 积分
                        simpleInfo.setCouponNum(b2cInfo.getCoupons());// 优惠券
                    } else {
                        LOGGER.error("调用CMS获取总积分和优惠券接口失败:{}", doMapParamPost.getData());
                        simpleInfo.setBalance(0);// 余额
                        simpleInfo.setPointNum(0);// 积分
                        simpleInfo.setCouponNum(0);// 优惠券
                    }
                } catch (Exception e) {
                    LOGGER.error("转换JSON异常:JSON：{}", doMapParamPost.getData(), e);
                }
            } else {
                LOGGER.error("没有查询到患者B2C信息，患者ID：{}", patientId);
            }
            return simpleInfo;
        } else {
            LOGGER.error("没有查询到该患者，患者ID：{}", patientId);
            return null;
        }
    }

    @Override
    public void saveSuggest(Long patientId, String suggestion, String phone) throws PatientBusinessException {
        Patient patient = this.patientDao.get(patientId);

        // 患者不存在
        if (patient == null) {
            LOGGER.error("saveSuggest Error ; patient not exist : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("saveSuggest Error ; patient account status wrong : patientId {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // TODO: 是否需要过滤
        PatientSuggestion patientSuggestion = new PatientSuggestion();
        patientSuggestion.setName(patient.getName() == null ? patient.getNickName() : patient.getName());
        patientSuggestion.setUserId(patientId);
        patientSuggestion.setType(0);
        patientSuggestion.setPhone(phone);// 手机号
        patientSuggestion.setContent(suggestion);
        this.patientSuggestionDao.save(patientSuggestion);
    }

    @Override
    public void addUser(String unionId, Long userId) throws PatientBusinessException {
        // 写库获取基础信息，与后续更新确保在同一个session
        Patient patient = this.patientDao.getPatientByUnionId(unionId);
        if (patient == null || patient.getAccountStatus() != 0) {
            // 用户数据不存在，或已被禁用
            LOGGER.error("add User Error ; patient not found or useless : unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        this.patientDao.saveOrUpdate(patient);
    }

    /**
     * 更新微信基础信息村存储
     *
     * @param weixinInfo  持久化实体，为null标识新建
     * @param wxParam     参数
     * @param partyUserId 合作用户id
     * @return WeixinInfo <返回值描述>
     * @History 2015年6月27日 下午4:29:02 by Amber
     */
    private WeixinInfo updateWeiXinInfo(WeixinInfo weixinInfo, WXParam wxParam, Long partyUserId) {
        if (weixinInfo == null) {
            weixinInfo = new WeixinInfo();
        }
        weixinInfo.setCity(wxParam.getCity());
        weixinInfo.setCountry(wxParam.getCountry());
        weixinInfo.setGroupId(wxParam.getGroupid());
        weixinInfo.setHeadImg(wxParam.getHeadimgurl());
        weixinInfo.setLanguage(wxParam.getLanguage());
        // 特殊字符过滤
        weixinInfo.setNickName(wxParam.getNickname());
        weixinInfo.setOpenId(wxParam.getOpenid());

        weixinInfo.setProvince(wxParam.getProvince());
        weixinInfo.setRemark(wxParam.getRemark());
        weixinInfo.setSex(wxParam.getSex());
        weixinInfo.setSubscribe(wxParam.getSubscribe());
        weixinInfo.setSubscribeTime(wxParam.getSubscribeTime());
        weixinInfo.setUnionId(wxParam.getUnionId());
        weixinInfo.setUserType(WeixinInfo.WX_USER_TYPE_PT);
        return weixinInfo;
    }

    @Override
    public void addNewPatientPoint(Long patientId) {

    }

    @Override
    public boolean unionValidate(String phoneNum) {
        Patient patient = this.patientDao.getByPhone(phoneNum);
        if (patient == null) {
            return true;
        }
        return false;
    }

    @Override
    public boolean unionValidate(String phoneNum, Long patientId) {
        Patient selfPatient = patientDao.getPatient(patientId);
        Patient patient = this.patientDao.getByPhone(phoneNum, selfPatient.getAgencyId());
        if (patient == null) {
            return true;
        }
        return false;
    }

    @Override
    public PatientVO getPersonalInfo(String openId) throws PatientBusinessException {
        // 读库查询患者基础信息
        Patient patient = this.patientDao.getPatientByOpenId(openId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("getPersonalInfo Error ; patient not exist : openId {}", openId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账户不存在或状态异常
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getPersonalInfo Error ; patient account status wrong : openId {}", openId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        PatientVO patientVo = new PatientVO();
        patientVo.setPatientId(patient.getId());
        // 查询患者有效私人医生数量，有绑定关系（含禁用状态医生），
        List<BigInteger> ids = this.patientDao.getPersonalIds(patient.getId(), true);
        if (ids.size() > 0) {
            patientVo.setHavePersonal(true);
        } else {
            patientVo.setHavePersonal(false);
        }
        return patientVo;
    }

    @Override
    public PatientVO getPatientInfoForB2c(String unionId) throws PatientBusinessException {
        // 用于买药回调，从读库读取患者信息
        Patient patient = this.patientDao.getPatientByUnionId(unionId);
        if (patient == null) {
            LOGGER.error("getPatientInfoForB2c Error ; patient not exist : unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getPatientInfoForB2c Error ; patient account status wrong : unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 初始化患者信息
        PatientVO patientVo = new PatientVO();
        patientVo.setPatientId(patient.getId());
        patientVo.setName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName());
        patientVo.setAge(patient.getAge() == null ? "" : patient.getAge().toString());
        patientVo.setGender(patient.getGender());
        patientVo.setPhone(patient.getPhone() == null ? "" : patient.getPhone());
        // 如果患者有推广医生
        if (patient.getRecomDoctor() != null) {
            // 读库查询医生信息
            Doctor doctor = this.doctorDao.get(patient.getRecomDoctor());
            if (doctor == null || doctor.getAccountStatus() != 0) {
                // 医生账户异常
                LOGGER.error("getPatientInfoForB2c Error ; doctor not exist or account error : patientId {} doctorId {}", patient.getId(),
                        patient.getRecomDoctor());
            } else if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
                // 医生有科室，先从缓存查询科室信息
                DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
                if (departmentVO != null) {
                    // 设置患者科室
                    patientVo.setDepartment(departmentVO.getName());
                } else {
                    // 缓存中没有则去读库查询
                    Department department = this.departmentDao.get(doctor.getDepartmentId());
                    if (department != null) {
                        // 设置患者科室
                        patientVo.setDepartment(department.getName());
                    }
                }
            } else {
                patientVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
            }
        }
        return patientVo;
    }

    @Override
    public PersonalRelation registAndBind(WXParam patientParam, Long doctorId, Long activityId, Integer source) throws Exception {
        return this.registAndBind4PC(patientParam, doctorId, null, activityId, source);
    }

    @Override
    public PersonalRelation registAndBind4PC(WXParam patientParam, Long doctorId, Long reportId, Long activityId, Integer qrcodeSource) throws Exception {

        // 返回信息
        PersonalRelation personalRelation = new PersonalRelation();
        // 注册用户，复用原有逻辑，注册过程中的异常信息照常提示
        Patient patient = this.registPatient(patientParam);
        PatientVO patientVo;
        // 根据提交咨询报告id，查询记录里是否已经扫描绑定患者
        boolean bindAndSendMsg = false;
        if (reportId != null) {
            DrConsultReport report = this.cousultReportDao.get(reportId);
            if (report != null && report.getPatientId() == null) {
                bindAndSendMsg = true;
            }
        }

        // 如果有医生id,推荐注册，处理绑定私人医生
        if (doctorId != null && (bindAndSendMsg || reportId == null)) {
            int source = PatientConstant.PERSONAL_SOURCE_WEIXIN;
            if (bindAndSendMsg) {
                source = PatientConstant.PERSONAL_SOURCE_PC;
            }

            // 如果是pc且已经关注了医生，则直接查询患者的私人医生信息即可
            if (bindAndSendMsg && this.patientDao.existPersonalRelation(patient.getId(), doctorId)) {
                personalRelation = this.patientDoctorService.findPersonalDoctorByIds(doctorId, patient.getId());
                patientVo = personalRelation.getPatient();
            } else {
                // 绑定医生--- 如果是首推，会设置注册来源为医生推荐。
                personalRelation = this.patientDoctorService.addPersonalDoctor(doctorId, patient.getId(), patient.getNewUser() ? 1 : 0, source);

                // 已绑定手机号的老用户扫描医生二维码，检测是否在医生的手机联系人内，在的话要迁移，包括诊疗记录
                if (patient.getPhone() != null) {
                    this.patientRecordService.removeContactsRecordByDoctor(patient, doctorId);
                }

                patientVo = personalRelation.getPatient();
                patientVo.setHavePersonal(true);
            }
        } else {
            patientVo = new PatientVO();
            patientVo.setPatientId(patient.getId());
            // 是否有私人医生
            List<BigInteger> ids = this.patientDao.getPersonalIds(patient.getId());
            if (ids != null && ids.size() > 0) {
                patientVo.setHavePersonal(true);
            } else {
                patientVo.setHavePersonal(false);
            }
            // 新注册的用户设置注册来源
            if (patient.getNewUser()) {
                // 咨询活动扫码过来的
                if (activityId != null) {
                    patient.setRegistSource(PatientConstant.REGIST_SOURCE_CONSULT_ACTIVITY);
                } else {
                    patient.setRegistSource(PatientConstant.REGIST_SOURCE_SELF);
                }
            }

        }

        // 扫描pc成功，启动异步进行pc码绑定,并进行
        if (bindAndSendMsg) {
            DrConsultReport report = this.cousultReportDao.get(reportId);
            // 当患者的真实姓名、性别或年龄为空时，将提交的咨询报告的真实姓名、性别或者年龄赋值给患者
            if (StringUtils.isEmpty(patient.getName())) {
                patient.setName(report.getName());
                patient.setFullNamePinyin(PinyinUtil.getPinyin(patient.getName()).replaceAll(" ", ""));
                patient.setFirstNamePinyin(PinyinUtil.getFirstLetter(patient.getName(), "").toUpperCase());
            }
            if (patient.getGender() == null) {
                patient.setGender(report.getGender());
            }
            if (patient.getAge() == null) {
                patient.setAge(report.getAge());
            }
            report.setPatientId(patient.getId());
            report.setChangedAt(new Date());
            this.cousultReportDao.saveOrUpdate(report);
            //this.asynchronousService.synSendImInfo2Dr(doctorId, reportId, patient.getId());
        }

        // 更新患者信息
        this.patientDao.saveOrUpdatePatient(patient);

        // 构造返回信息
        patientVo.setOld(!patient.getNewUser());
        patientVo.setCanTalk(patient.cantalk());
        patientVo.setRealStatus(patient.getStatus());
        personalRelation.setPatient(patientVo);

        return personalRelation;
    }


    @Override
    public void saveRegisterInfo(Integer agencyId, RegisterParamBO register) throws BusinessException {
        LOGGER.info("注册参数:{}", register);

        if (register == null || register.getOpenId() == null) {
            LOGGER.warn("注册参数异常 {}", register);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 写库查询是否已有患者用户
        String openId = register.getOpenId();
        Patient patient = this.patientDao.getPatientByOpenId(openId);

        if (patient != null) {
            // 账户异常，请联系客服
            if (patient.getAccountStatus() != 0) {
                LOGGER.error("register Error ; patient account status wrong : openId {}", openId);
                PatientBusinessException patientBusinessException = new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, patientBusinessException.getMessage());
                throw patientBusinessException;
            }

            patient.setHeadUrl(register.getHeadUrl());
            patient.setNickName(register.getNickName());
            patient.setNewUser(false);

            // 重新关注
            if (patient.getCancel() == PatientConstant.CANCEL_STATUS_YES) {
                patient.setCancel(PatientConstant.CANCEL_STATUS_NO);
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, ConfigKeyUtil.getString("wachat.follow.ehp.message"));

                // 患者未完善资料并且自主注册 发送通知
                if (patient.getStatus() == Patient.REAL_STATUS_UNAUDIT && RegisterParamBO.ME_REG_SOURCE == register.getRegisterSource()) {
                    String authUrl = webAuthorizeApiService.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigKeyUtil.getString("wechat.redirect.common.url"),
                            PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(),
                            ConfigKeyUtil.getString("wachat.redirect.info"));
                    customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, ConfigKeyUtil.getString("wachat.again.follow.message") + authUrl);
                }

            }

            this.patientDao.update(patient);
            return;
        }

        patient = new Patient();
        BeanUtils.copyProperties(register, patient);
        patient.setRegistSource(register.getRegisterSource());
        if (StringUtils.isBlank(patient.getUnionId())) {
            patient.setUnionId(patient.getOpenId());
        }

        patient.setNewUser(true);
        patient.setRegistSource(PatientConstant.REGIST_SOURCE_SELF);
        // 匹配城市信息
        this.updateCityInfo(patient, register.getCity(), register.getProvince());
        Date nowTime = new Date();
        patient.setCreateAt(nowTime);
        patient.setAgencyId(agencyId);
        this.patientDao.save(patient);
        // 新用户放入缓存
        this.setPatientInfoToCache(patient.getId(), openId, nowTime);
        // 发送通知
        customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, ConfigKeyUtil.getString("wachat.follow.ehp.message"));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateOpenId(Long ucUserId, String openId, Integer agencyId){
        List<SimplePatientVO> patientList = ucUserFacade.ucId2Patient(ucUserId).getData();
        if (CollectionUtils.isEmpty(patientList)){
            return ;
        }
        SimplePatientVO simplePatient = patientList.stream().filter(p -> agencyId.equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
        if (Objects.isNull(simplePatient)){
            return;
        }
        Patient patient = patientDao.getPatient(simplePatient.getPatientId());

        if (Objects.nonNull(patient.getOpenId()) && patient.getCancel() == 1){
            LOGGER.info("患者openId不为空,无需更新 ucUserId:{}, openId:{}, patient.getOpenId():{},agency:{}", ucUserId, openId, patient.getOpenId(),agencyId);
            return;
        }
        // 调用用户中心 记录openId
        UcWeixinOpenidDTO ucWeixinOpenidDTO = new UcWeixinOpenidDTO();
        ucWeixinOpenidDTO.setUserId(patient.getUcUserId());
        ucWeixinOpenidDTO.setOpenId(openId);
        ucWeixinOpenidDTO.setUnionId(patient.getUnionId());
        ucWeixinOpenidDTO.setAccountType(AccountTypeEnum.PATIENT.getValue());
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)){
            ucWeixinOpenidDTO.setPlatformType(PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_TONGLU.getValue());
        }else if (AgencyContant.HAINAN_AGENCY.equals(agencyId)){
            ucWeixinOpenidDTO.setPlatformType(PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_HAINAN.getValue());
        }
        ucUserFacade.saveOrUpdateWechatOpenId(ucWeixinOpenidDTO);

        //更新 agencyId、openId
        patient.setOpenId(openId);
        patient.setAgencyId(agencyId);
        patient.setRegistSource(PatientConstant.REGIST_SOURCE_SELF);
        patient.setCancel(PatientConstant.CANCEL_STATUS_NO);
        this.patientDao.update(patient);
    }

    @Override
    public void saveRegisterInfoByUserCenter(Patient patient) throws BusinessException {
        String unionId = patient.getUnionId();
        String openId = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_OPEN_ID + unionId);
        String agencyIdStr = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_AGENCY_ID + unionId);
        if(StringUtils.isEmpty(agencyIdStr)){
            LOGGER.info("非公众号注册： agencyIdStr为空！！！  ucPatientId:{}", patient.getUcUserId());
            return;
        }
        if(StringUtils.isEmpty(openId)){
            LOGGER.info("非公众号注册： openId为空！！！  ucPatientId:{}", patient.getUcUserId());
            return;
        }
         Integer agencyId = Integer.valueOf(agencyIdStr);
        LOGGER.info("用户中心注册参数： openId：{}, unionId:{}", openId, unionId);
        // 调用用户中心 记录openId
        UcWeixinOpenidDTO ucWeixinOpenidDTO = new UcWeixinOpenidDTO();
        ucWeixinOpenidDTO.setUserId(patient.getUcUserId());
        ucWeixinOpenidDTO.setOpenId(openId);
        ucWeixinOpenidDTO.setUnionId(patient.getUnionId());
        ucWeixinOpenidDTO.setAccountType(AccountTypeEnum.PATIENT.getValue());
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)){
            ucWeixinOpenidDTO.setPlatformType(PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_TONGLU.getValue());
        }else if (AgencyContant.HAINAN_AGENCY.equals(agencyId)){
            ucWeixinOpenidDTO.setPlatformType(PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_HAINAN.getValue());
        }
        ucUserFacade.saveOrUpdateWechatOpenId(ucWeixinOpenidDTO);

        //更新 agencyId、openId
        patient.setOpenId(openId);
        patient.setAgencyId(agencyId);
        patient.setRegistSource(PatientConstant.REGIST_SOURCE_SELF);
        patient.setCancel(PatientConstant.CANCEL_STATUS_NO);
        this.patientDao.update(patient);
        return;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void scanBind(BindDoctorVO bindDoctorVO) throws BusinessException{
        scanBindWithValue(bindDoctorVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DrPatientBindDTO scanBindWithValue(BindDoctorVO bindDoctorVO) throws BusinessException {
        Patient patient = patientDao.getPatientByUcUserIdAndAgencyId(bindDoctorVO.getUcUserId(), bindDoctorVO.getAgencyId());
        if (Objects.isNull(patient)){
            LOGGER.info("未查询到患者 ! 参数:{}", bindDoctorVO);
            //查询不到重新插入patient表
            Patient patientByUcUserId = patientDao.getPatientByUcUserId(bindDoctorVO.getUcUserId());
            if (Objects.isNull(patientByUcUserId)){
                LOGGER.info("患者未注册用户中心 ! 参数:{}", bindDoctorVO);
                //发消息
                sendMessageByUserCenter(bindDoctorVO.getUcUserId(), bindDoctorVO.getAgencyId(), bindDoctorVO.getOpenId(), StringUtils.EMPTY);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            patient = new Patient();
            BeanUtils.copyProperties(patientByUcUserId, patient);
            patient.setOpenId(bindDoctorVO.getOpenId());
            patient.setAgencyId(bindDoctorVO.getAgencyId());
            patient.setUnionId(bindDoctorVO.getUnionId());
            patient.setUcUserId(bindDoctorVO.getUcUserId());
            patient.setId(null);
            patient.setCreateAt(new Date());
            patient.setChangedAt(new Date());
            //新患者设置默认头像
            patient.setHeadUrl(UserConstant.PATIENT_DEFAULT_AVATAR);
            patientDao.save(patient);
            LOGGER.info("插入患者信息成功：patientId:{}", patient.getId());
            // 调用用户中心 记录openId
            UcWeixinOpenidDTO ucWeixinOpenidDTO = new UcWeixinOpenidDTO();
            ucWeixinOpenidDTO.setUserId(patient.getUcUserId());
            ucWeixinOpenidDTO.setOpenId(patient.getOpenId());
            ucWeixinOpenidDTO.setUnionId(patient.getUnionId());
            ucWeixinOpenidDTO.setAccountType(AccountTypeEnum.PATIENT.getValue());
            if (AgencyContant.TONGLU_AGENCY.equals(patient.getAgencyId())){
                ucWeixinOpenidDTO.setPlatformType(PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_TONGLU.getValue());
            }else if (AgencyContant.HAINAN_AGENCY.equals(patient.getAgencyId())){
                ucWeixinOpenidDTO.setPlatformType(PlatformTypeEnum.WECHAT_OFFICIAL_ACCOUNT_HAINAN.getValue());
            }
            LOGGER.info("调用用户中心 记录openId：参数:{}", ucWeixinOpenidDTO);
            Result<Void> result = ucUserFacade.saveOrUpdateWechatOpenId(ucWeixinOpenidDTO);
            LOGGER.info("调用用户中心 记录openId：resultCode:{}， resultMsg:{}", result.getCode(), result.getMsg());
        }

        bindDoctorVO.setPatient(patient);
        bindDoctorVO.setPatientId(patient.getId());
        LOGGER.info("saveBindInfoByUnionId 用户扫码医患关系绑定 bindDoctorVO:{}", bindDoctorVO);
        return bindPatientDoctorWithValue(bindDoctorVO);
    }


    @Override
    public String updateCode2token(String code) throws PatientBusinessException {
        String openId = RedisUtil.valueOps().getString(code);
        RedisUtil.keyOps().delete(code);

        Patient patient = patientDao.getPatientByOpenId(openId);
        if (patient == null || patient.getAccountStatus() != 0) {
            throw new PatientBusinessException(ExceptionCodes.TOLOGIN);
        }
        String token = JwtHelper.genToken(JwtUser
                .builder()
                .userId(patient.getId())
                .userType(JwtUser.USER_TYPE_PATIENT)
                .build());
        patient.setToken(token);
        patientDao.update(patient);

        String cacheKey = PatientCacheUtil.PATIENT_LOGIN_TOKEN_KEY + patient.getId();
        RedisUtil.valueOps().set(cacheKey, token);

        return token;
    }

    /**
     * 医患关系简单绑定
     * <p> 仅绑定医患关系和创建环信群聊 </>
     *
     * @param ucPatientId 账户中心的患者 id
     * @param ucDoctorId    医生 id (账户中心 id)
     * @return IM 群聊 id
     * @throws BusinessException 业务异常
     * @author liuqiuyi
     * @date 2022/4/14 19:32
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String simpleBindDoctor(Long ucPatientId, Long ucDoctorId) throws BusinessException {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            LOGGER.error("invoke simpleBindDoctor() param is null ,param:{},{}", ucPatientId, ucDoctorId);
            return null;
        }
        Patient patient = getAndCheckPatient(ucPatientId);
        Doctor doctor = getAndCheckDoctor(ucDoctorId);
        Long patientId = patient.getId();

        String assistantPatientGroupId = "";
        try {
            LOGGER.info("simpleBindDoctor创建患者私聊群并生成医助工单,patientId={},doctorId={}", patient.getId(), doctor.getId());
            assistantPatientGroupId = createPatientPrivateGroupAndGenerateDaWorkOrder(patient, doctor);
        } catch (Exception e) {
            LOGGER.error("simpleBindDoctor创建患者私聊群并生成医助工单异常", e);
        }

        // 创建绑定关系
        Boolean firstBindFlag = createBind(patientId, doctor.getId(), ucPatientId, doctor);
        // 生成 IM 群聊并获取 id
        String doctorPatientGroupId = createImGroupChat(doctor, patient, firstBindFlag, null,Boolean.TRUE);

        // 生成医助工单
        if (!StringUtils.isEmpty(assistantPatientGroupId) && !StringUtils.isEmpty(doctorPatientGroupId)) {
            doctorAssistantMqHandler.createPatientRegisterFillHealthInfoWorkOrder(doctor.getUcUserId(), doctor.getId(), patient.getUcUserId(), patient.getId(), doctorPatientGroupId, assistantPatientGroupId);
        }else {
            LOGGER.error("simpleBindDoctor创建患者私聊群并生成医助工单时，发现医患群id或私聊群id为空,doctorPatientGroupId={},assistantPatientGroupId={}",doctorPatientGroupId, assistantPatientGroupId);
        }
        if(firstBindFlag){
            //新绑定医生创建建档工单
            createFillHealthInfoWorkOrderMsg(doctor.getId(), patientId, patient.getUcUserId());
        }
        return doctorPatientGroupId;
    }


    /**
     * 患者首次注册绑定医生时：创建患者的医助群聊，并发送健康档案填写消息，和生成医助工单
     *
     * @param patient
     * @param doctor
     * @return 患者私聊群id
     * @author lx
     * @date 2022/5/11 16:10
     */
    private String createPatientPrivateGroupAndGenerateDaWorkOrder(Patient patient, Doctor doctor) {
        log.info("患者首次注册绑定医生时，创建患者的医助群聊patient：{} doctor：{}", patient, doctor);
        Long patientId = patient.getId();
        Long ucPatientId = patient.getUcUserId();
        Long ucDoctorId = doctor.getUcUserId();
        String doctorName = doctor.getName();

        // 校验
        if (!checkBeforeCreatePatientPrivateGroupAndGenerateDaWorkOrder(patientId, ucPatientId, ucDoctorId)) {
            return "";
        }
        // 创建患者的医助群聊
        String groupId = createPatientPrivateGroup(patient, doctor);
        if (StringUtils.isEmpty(groupId)) {
            return "";
        }
        return groupId;
    }

    /**
     * 医患绑定发送欢迎语到私聊群
     * @param patient
     * @param doctor
     */
    private void sendHelloToPrivateGroup(Patient patient, Doctor doctor){
        Long ucPatientId = patient.getUcUserId();
        Long ucDoctorId = doctor.getUcUserId();
        String doctorName = doctor.getName();

        //私聊群
        CommonResponse<PrivateGroupVO> privateGroup = imServiceApi.getPrivateGroup(ucPatientId, ucDoctorId);
        PrivateGroupVO data = privateGroup.getData();
        String groupId = null;
        if(Objects.isNull(data)){
            //没有私聊群则创建
            groupId = createPatientPrivateGroup(patient, doctor);
            LOGGER.info("【医患绑定】私聊群不存在，开始创建, groupId：{}", groupId);
        }else {
            groupId = data.getGroupId();
        }
        LOGGER.info("【医患绑定】发送欢迎语到私聊群groupId：{}", groupId);

        //发送系统消息
        if (privateGroupSysMsg){
            Map<String, Object> map = new HashMap<>();
            String msg = String.format(doctorAssistantSayHelloMessage, doctorName);
            map.put("toPatient", msg);
            map.put("toDoctor", msg);
            map.put("toBd", msg);
            map.put("toDa", msg);
            LOGGER.info("【医患绑定】发送系统欢迎语到私聊群, patientId：{},doctorId：{}", ucPatientId, ucDoctorId);
            imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(String.valueOf(MsgTypeEnum.PATIENT_SCAN_DOCTOR_QR_CODE.getBusinessType())), map);
        }

        //发送校验建档延时消息
        HealthInfoCheckMqMsg healthInfoCheckMqMsg = HealthInfoCheckMqMsg.builder().privateGroupId(groupId).ucPatientId(ucPatientId).ucDoctorId(ucDoctorId).doctorId(doctor.getId()).patientId(patient.getId()).doctorName(doctorName).build();
        mqMessageHandler.sendSelfDefineDelayMsg(healthInfo3hCheckTopic, healthInfo3hCheckTag, healthInfo3hCheckSeconds, healthInfoCheckMqMsg);

    }

    @Override
    public void sendHealthInfo(Long ucPatientId, Long ucDoctorId, String groupId){
        //发送健康信息消息
        if (privateGroupHealthInfoMsg){
            //校验是否填写过健康信息
            HealthInfoDTO patientHealthInfo = null;
            try {
                patientHealthInfo = emrFeginClient.getPatientHealthInfo(ucPatientId);
            } catch (Exception e) {
                LOGGER.error("调用EMR获取患者健康信息异常，ucPatientId：{}", ucPatientId, e);
            }
            if (Objects.isNull(patientHealthInfo)){
                Map<String, Object> msgContentMap = new HashMap<>();
                msgContentMap.put("ucPatientId", ucPatientId);
                msgContentMap.put("ucDoctorId", ucDoctorId);
                msgContentMap.put("caseMessage", YesNoEnum.YES.getValue());
                LOGGER.info("【医患绑定】发送健康信息消息到私聊群, patientId：{},doctorId：{}", ucPatientId, ucDoctorId);
                imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.FILL_HEALTH_INFO.getBusinessType()), msgContentMap);
            }else {
                Map<String, Object> msgContentMap = new HashMap<>();
                msgContentMap.put("ucPatientId", ucPatientId);
                msgContentMap.put("ucDoctorId", ucDoctorId);
                LOGGER.info("【医患绑定】发送病历信息消息到私聊群, patientId：{},doctorId：{}", ucPatientId, ucDoctorId);
                imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.OFFLINE_CASE.getBusinessType()), msgContentMap);
            }
        }
    }


    private boolean checkBeforeCreatePatientPrivateGroupAndGenerateDaWorkOrder(Long patientId, Long ucPatientId, Long ucDoctorId) {
        // 判断患者之前是否已经绑定医生，这里只处理第一次绑定医生的情况
        if (patientPersonDoctorDao.existPatientDoctorRelation(ucPatientId)) {
            LOGGER.warn("createPatientPrivateGroupAndGenerateDaWorkOrder该患者非首次绑定医生，此时不再创建患者的医助群聊，生成患者注册填写健康档案医助工单，patientId={},ucPatientId={}", patientId, ucPatientId);
            return false;
        }

        // 是否已经存在患者的医助群聊，虽然时医助群聊，但是群聊中有医生的信息，一个患者和医生只能有一个医助群
        CommonResponse<PrivateGroupVO> response = imServiceApi.getPrivateGroup(ucPatientId, ucDoctorId);
        if (response.isSuccess() && null != response.getData()) {
            // 已经存在患者的医助群，说明非首次注册绑定医生
            LOGGER.warn("createPatientPrivateGroupAndGenerateDaWorkOrder该患者已存在患者的医助群，此时不再创建患者的医助群聊，生成患者注册填写健康档案医助工单，patientId={}", patientId);
            return false;
        }
        return true;
    }
    private String createPatientPrivateGroup(Patient patient, Doctor doctor) {
        Long ucPatientId = patient.getUcUserId();
        Long ucDoctorId = doctor.getUcUserId();
        String doctorName = doctor.getName();
        String patientName = StringUtils.isNotEmpty(patient.getName()) ? patient.getName() : (StringUtils.isNotEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + patient.getUcUserId());
        String groupName = patientName + "-" + doctorName;
        String description = patientName + "-" + doctorName + "医生的私聊群";

        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        groupMemberDTO.setIdentityType(UserTypeEnum.PATIENT.getValue());
        groupMemberDTO.setUserId(ucPatientId);
        groupMemberDTO.setUsername(patientName);
        groupMemberDTO.setHeadUrl(patient.getHeadUrl());
        groupMemberDTO.setOldUserId(patient.getId());
//        群角色：1成员，2管理员，3群主
        groupMemberDTO.setGroupRole(3);

        CreatePrivateGroupDTO createPrivateGroupDTO = new CreatePrivateGroupDTO();
        createPrivateGroupDTO.setDoctorId(ucDoctorId);
        createPrivateGroupDTO.setDoctorName(doctorName);
        createPrivateGroupDTO.setOwner(ucPatientId);
        createPrivateGroupDTO.setGroupName(groupName);
        createPrivateGroupDTO.setDescription(description);
        createPrivateGroupDTO.setOwnerInfo(groupMemberDTO);
        createPrivateGroupDTO.setCreateTime(DateUtil.getCurrentDate());
        createPrivateGroupDTO.setGroupMembers(impGroupHandler.addGrouMemberBD(new ArrayList<>(), doctor.getId()));
        CommonResponse<CreatPrivateGroupVO> groupResponse = imServiceApi.createPrivateGroup(createPrivateGroupDTO);
        if(groupResponse.isSuccess()){
            return Optional.ofNullable(groupResponse.getData()).map(CreatPrivateGroupVO::getGroupId).orElse(null);
        }
        LOGGER.error("createPatientPrivateGroup创建私聊群失败，result={}", groupResponse);
        return null;
    }
    private void sendMsgToPatientPrivateGroup(Long patientId, Long ucPatientId, String doctorName, String groupId) {
        // 以”医助“身份给患者发送打招呼消息
        String content = String.format(BusinessConstant.DA_SAY_HELLO_MSG, doctorName, doctorName);
        CommonResponse<MsgVO> textMsg = imServiceApi.sendTextMessageToGroupWithGroupIdByAdmin(groupId, content);
        LOGGER.info("createPatientPrivateGroupAndGenerateDaWorkOrder发送文本消息结果：{}", textMsg);

        // 以”医助“身份给患者发送健康档案填写消息
        Map<String, Object> msgContentMap = new HashMap<>();
        msgContentMap.put("ucPatientId", ucPatientId);
        msgContentMap.put("patientId", patientId);
        CommonResponse<MsgVO> healthInfo = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.FILL_HEALTH_INFO.getBusinessType()), msgContentMap);
        LOGGER.info("createPatientPrivateGroupAndGenerateDaWorkOrder发送填写健康档案消息结果：{}", healthInfo);
    }

    private Boolean createBind(Long patientId, Long doctorId, Long ucPatientId, Doctor doctor) {
        // 是否已存在关联关系
        if (this.patientDao.existPersonalRelation(patientId, doctorId)) {
            LOGGER.info("patientId:{}, doctorId:{}, 已存在医患关系", patientId, doctorId);
            return Boolean.FALSE;
        }
        this.patientDao.addPersonalDoctorByUserCenter(doctorId, patientId, PatientConstant.PERSONAL_SOURCE_WEIXIN, doctor.getAuthorizeStatus(), ucPatientId, doctor.getUcUserId());
        patientBindDoctorMQHandler.sendPatientBindDoctorMQ(ucPatientId, doctor.getUcUserId(), PatientConstant.PERSONAL_SOURCE_WEIXIN);
        return Boolean.TRUE;
    }

    private Doctor getAndCheckDoctor(Long ucDoctorId) throws PatientBusinessException {
        Doctor doctor = doctorDao.getDoctorUserCenter(ucDoctorId);
        // 医生信息校验
        if (doctor == null || doctor.getId() == null) {
            LOGGER.error("该医生不存在 ucDoctorId {}", ucDoctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_ACCOUNT_ERROR);
        }
        // 医生账号被禁用
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("addPersonalDoctor Error ; doctor account status wrong : ucDoctorId {}", ucDoctorId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        return doctor;
    }

    private Patient getAndCheckPatient(Long ucPatientId) throws PatientBusinessException {
        // 1.获取老的患者 id
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(ucPatientId);
        if (Objects.isNull(latestPatient)) {
            LOGGER.error("获取老的患者 id 失败 ,param:{}", ucPatientId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        Patient patient = patientDao.get(latestPatient.getPatientId());
        // 账户异常，请联系客服
        if (Objects.isNull(patient) || patient.getAccountStatus() != 0) {
            LOGGER.error("register Error ; patient account status wrong : patientId {}", patient.getId());
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        return patient;
    }

    /**
     * 医患绑定
     *已弃用，使用bindPatientDoctor
     * @param openId   openId
     * @param doctorId 医生ID
     * @param patient  患者INFO
     * @throws BusinessException exception
     */
    @Deprecated
    @Override
    public void bindDoctor(String openId, Long doctorId, Patient patient) throws BusinessException {
        LOGGER.info("bindDoctor 患者绑定医生入参：openId:{}, doctorId:{}", openId, doctorId);
        // 账户异常，请联系客服
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("register Error ; patient account status wrong : openId {}", openId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }

        Long patientId = patient.getId();
        Doctor doctor = doctorDao.get(doctorId);

//        //医生、患者是同一个
//        if (patient.getUcUserId().equals(doctor.getUcUserId())){
//            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "医生账户与患者账户不能为同一个，暂时无法绑定");
//            return;
//        }

        // 医生信息校验
        if (doctor == null || doctor.getId() == null) {
            LOGGER.error("该医生不存在 patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        // 医生账号被禁用
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("addPersonalDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_ACCOUNT_ERROR);
        }

        if(patient.getStatus() == Patient.REAL_STATUS_UNAUDIT){
            sendAuthenticationMessage(doctor, patient.getAgencyId(), openId);
        }

        // 微信公众号消息
        this.sendMessageByUserCenter(patient.getUcUserId(), patient.getAgencyId(), openId, StringUtils.EMPTY);


        // 是否已存在关联关系
        if (this.patientDao.existPersonalRelation(patientId, doctorId)) {
            LOGGER.info("patientId:{}, doctorId:{}, 已存在医患关系", patientId, doctorId);
            return;
        }

        PatientPersonDoctor patientPersonDoctor = this.patientPersonDoctorDao.get(new PatientPersonDoctorPK(patientId, doctorId));
        if (patientPersonDoctor != null) {
            if (patientPersonDoctor.getRelationFlag() == PatientPersonDoctor.RELATION_FLAG_DELETE) {
                LOGGER.debug("医患关系已经删除 doctorId:{} patientId:{}", doctorId, patientId);
                throw new BusinessException(ExceptionCodes.DOCTOR_ACCOUNT_DISABLE);
            } else {
                // 使用ResourceHolder回传患者id
                ResourceHolder.bindResource("patientId", patientId);
                // 已经绑定，无需再绑定
                LOGGER.error("addPersonalDoctor Error ; have bound : patientId {}, doctorId {}", patientId, doctorId);
                // throw new PatientBusinessException(ExceptionCodes.HAVE_BOUND);
                return;
            }
        }

        //【小程序绑定私人医生关系，取医生授权医助状态】
        LOGGER.info("绑定医生：patient.getUcUserId:{},doctor.getUcUserId:{} ",patient.getUcUserId(),  doctor.getUcUserId());
        if (Objects.isNull(patient.getUcUserId()) || Objects.isNull(doctor.getUcUserId())){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生、患者用户中心id获取失败");
        }

        String assistantPatientGroupId = "";
        try {
            LOGGER.info("bindDoctor创建患者私聊群并生成医助工单,patientId={},doctorId={}", patient.getId(), doctor.getId());
            assistantPatientGroupId = createPatientPrivateGroupAndGenerateDaWorkOrder(patient, doctor);
        } catch (Exception e) {
            LOGGER.error("bindDoctor创建患者私聊群并生成医助工单异常", e);
        }

        this.patientDao.addPersonalDoctorByUserCenter(doctorId, patientId, PatientConstant.PERSONAL_SOURCE_WEIXIN, doctor.getAuthorizeStatus(), patient.getUcUserId(), doctor.getUcUserId());
        patientBindDoctorMQHandler.sendPatientBindDoctorMQ(patient.getUcUserId(), doctor.getUcUserId(), PatientConstant.PERSONAL_SOURCE_WEIXIN);
        //建立医生和患者群组
//            imFeginClient.createGroup(doctorId,patientId);

        //接入环信创建群聊  【小程序】
        CreateGroupDTO createGroupDTO = new CreateGroupDTO();

        List<GroupMemberDTO> groupMemberDTOS = new ArrayList<>();

        //Patient、doctor 实体中已包含 ucUserId
        GroupMemberDTO doctorGroupMemberDTO = new GroupMemberDTO();
        GroupMemberDTO patientGroupMemberDTO = new GroupMemberDTO();

        //获取医生头像
        String doctorHeadUrl;
        if (Doctor.AUTH_STATUS_SUCCESS == doctor.getStatus() ){
            doctorHeadUrl = ImgUtil.getDoctorPhoto(doctor.getHeadUrl());
        }else {
            doctorHeadUrl = ImgUtil.getDoctorPhoto("");
        }

        doctorGroupMemberDTO.setUserId(doctor.getUcUserId());
        doctorGroupMemberDTO.setHeadUrl(doctorHeadUrl);
        doctorGroupMemberDTO.setIdentityType(GroupMemberContant.DOCTOR);
        doctorGroupMemberDTO.setUsername(doctor.getName());

        patientGroupMemberDTO.setUserId(patient.getUcUserId());
        patientGroupMemberDTO.setHeadUrl(patient.getHeadUrl());
        patientGroupMemberDTO.setIdentityType(GroupMemberContant.PATIENT);
        //新扫码patient无真实姓名，取nickname，认证后更新环信名称
        String emPatientName = !StringUtils.isEmpty(patient.getName()) ? patient.getName()
                : (!StringUtils.isEmpty(patient.getNickName()) ? patient.getNickName() : "患者");
        patientGroupMemberDTO.setUsername(emPatientName);

        //医生信息不用加入groupMemberDTOS
//        groupMemberDTOS.add(doctorGroupMemberDTO);
        groupMemberDTOS.add(patientGroupMemberDTO);

        //医生是否授权医助
        Integer authorizeStatus = doctor.getAuthorizeStatus();
        //授权
        if ( authorizeStatus == 1){
            //获取医助信息
            BsUserInfoVO bsUserInfoVO = innerMapper.selectAuthorizeAssistantInfoByUserCenter(doctorId);
            //医助空值判断
            if (bsUserInfoVO != null && bsUserInfoVO.getUcUserId() != null){
                GroupMemberDTO businessGroupMemberDTO = new GroupMemberDTO();
                businessGroupMemberDTO.setUserId(bsUserInfoVO.getUcUserId());
                businessGroupMemberDTO.setIdentityType(GroupMemberContant.ASSISTANT);
                businessGroupMemberDTO.setUsername(bsUserInfoVO.getMName());
                groupMemberDTOS.add(businessGroupMemberDTO);
                LOGGER.info("医助信息：ucUserId：{}, userName：{}, id:{}", bsUserInfoVO.getUcUserId(), bsUserInfoVO.getMName(), bsUserInfoVO.getMId());
            }
        }
        String patientName = StringUtils.isNotEmpty(patient.getName()) ? patient.getName() : patient.getNickName();
        //群主为医生
        createGroupDTO.setOwnerInfo(doctorGroupMemberDTO);
        createGroupDTO.setOwner(doctor.getUcUserId());
        createGroupDTO.setGroupMembers(groupMemberDTOS);
        createGroupDTO.setGroupName(doctor.getName() + "-" + patientName);
        createGroupDTO.setDescription(doctor.getName() + "-" + patientName + "的医患群聊");

        LOGGER.info("调用IM创建群组:patientUcUserId:{}, doctorUcUserId:{}", patient.getUcUserId(), doctor.getUcUserId());
        CommonResponse<CreateGroupVO> commonResponse = null;
        try {
            commonResponse = imServiceApi.createPublicGroup(createGroupDTO);
        } catch (Exception e) {
            LOGGER.error("调用IM创建群组异常，异常信息：", e);
            throw new BusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR, "创建环信群聊失败");
        }
        LOGGER.info("调用IM创建群组返回结果:patientUcUserId:{}, doctorUcUserId:{}, im 返回结果code：{}, im 返回结果msg：{}", patient.getUcUserId(), doctor.getUcUserId(), commonResponse.getCode(), commonResponse.getMsg());
        if (!commonResponse.isSuccess()){
            throw new BusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR, "创建环信群聊失败");
        }

        // 医生端推送通知
        NoticeUtil.newPatientNotice(doctorId, patientId);


        String doctorPatientGroupId = Optional.ofNullable(commonResponse).map(CommonResponse::getData).map(CreateGroupVO::getGroupId).orElse("");
        // 生成医助工单
        if (!StringUtils.isEmpty(assistantPatientGroupId) && !StringUtils.isEmpty(doctorPatientGroupId)) {
            doctorAssistantMqHandler.createPatientRegisterFillHealthInfoWorkOrder(doctor.getUcUserId(), doctor.getId(), patient.getUcUserId(), patient.getId(), doctorPatientGroupId, assistantPatientGroupId);
        }else {
            LOGGER.error("bindDoctor创建患者私聊群并生成医助工单时，发现医患群id或私聊群id为空,doctorPatientGroupId={},assistantPatientGroupId={}",doctorPatientGroupId, assistantPatientGroupId);
        }
        //【小程序去除此消息】
        //邀请患者授权医助
        /*ThreadPoolUtil.execute(()->patientDoctorService.invitePatientAuthorizeAssistant(doctorId,patientId));*/

        //销售预约患者记录
        assistantInvitationRecord(patient, doctor);

        //新绑定医生建档工单
        createFillHealthInfoWorkOrderMsg(Long.valueOf(doctorId), patient.getId(), patient.getUcUserId());
    }


    /**
     * 已弃用，使用bindPatientDoctor
     * @param ucPatientId
     * @param doctorId
     * @throws BusinessException
     */
    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bindDoctor(Long ucPatientId, Long doctorId) throws BusinessException {
        LOGGER.info("MCN 老患者绑定医生入参：ucPatientId:{}, doctorId:{}", ucPatientId, doctorId);
        if (Objects.isNull(ucPatientId) || Objects.isNull(doctorId)){
            LOGGER.error("MCN 老患者绑定医生 参数异常：ucPatientId:{}, doctorId:{}", ucPatientId, doctorId);
            return;
        }
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(ucPatientId);
        if (Objects.isNull(latestPatient)){
            LOGGER.error("MCN 老患者绑定医生入参 根据ucUserId 获取 patientId为空！！！ ucPatientId:{}", ucPatientId);
            return;
        }
        Patient patient = patientDao.get(latestPatient.getPatientId());

        String openId = patient.getOpenId();

        // 账户异常，请联系客服
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("register Error ; patient account status wrong : patientId {}", patient.getId());
        }

        Long patientId = patient.getId();
        Doctor doctor = doctorDao.get(doctorId);


        // 医生信息校验
        if (doctor == null || doctor.getId() == null) {
            LOGGER.error("该医生不存在 patientId {}, doctorId {}", patientId, doctorId);
            return;
        }
        // 医生账号被禁用
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("addPersonalDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            return;
        }

        if(patient.getStatus() == Patient.REAL_STATUS_UNAUDIT){
            if (Objects.nonNull(openId)){
                //发送认证消息
                sendAuthenticationMessage(doctor, patient.getAgencyId(), openId);
            }
        }

        if (Objects.nonNull(openId)){
            // openId 非空推送 微信公众号消息
            this.sendMessageByUserCenter(patient.getUcUserId(), patient.getAgencyId(), openId, StringUtils.EMPTY);
        }

        // 是否已存在关联关系
        if (this.patientDao.existPersonalRelation(patientId, doctorId)) {
            LOGGER.info("patientId:{}, doctorId:{}, 已存在医患关系", patientId, doctorId);
            return;
        }

        PatientPersonDoctor patientPersonDoctor = this.patientPersonDoctorDao.get(new PatientPersonDoctorPK(patientId, doctorId));
        if (patientPersonDoctor != null) {
            if (patientPersonDoctor.getRelationFlag() == PatientPersonDoctor.RELATION_FLAG_DELETE) {
                LOGGER.debug("医患关系已经删除 doctorId:{} patientId:{}", doctorId, patientId);
                return;
//                throw new BusinessException(ExceptionCodes.DOCTOR_ACCOUNT_DISABLE);
            } else {
                // 使用ResourceHolder回传患者id
                ResourceHolder.bindResource("patientId", patientId);
                // 已经绑定，无需再绑定
                LOGGER.error("addPersonalDoctor Error ; have bound : patientId {}, doctorId {}", patientId, doctorId);
                // throw new PatientBusinessException(ExceptionCodes.HAVE_BOUND);
                return;
            }
        }

        //【小程序绑定私人医生关系，取医生授权医助状态】
        LOGGER.info("绑定医生：patient.getUcUserId:{},doctor.getUcUserId:{} ",patient.getUcUserId(),  doctor.getUcUserId());
        if (Objects.isNull(patient.getUcUserId()) || Objects.isNull(doctor.getUcUserId())){
            LOGGER.error("医生、患者用户中心id获取失败patient.getUcUserId:{},doctor.getUcUserId:{} ",patient.getUcUserId(),  doctor.getUcUserId());
            return;
        }


        String assistantPatientGroupId = "";
        try {
            LOGGER.info("mcnBindDoctor创建患者私聊群并生成医助工单,patientId={},doctorId={}", patient.getId(), doctor.getId());
            assistantPatientGroupId = createPatientPrivateGroupAndGenerateDaWorkOrder(patient, doctor);
        } catch (Exception e) {
            LOGGER.error("mcnBindDoctor创建患者私聊群并生成医助工单异常", e);
        }

        this.patientDao.addPersonalDoctorByUserCenter(doctorId, patientId, PatientConstant.PERSONAL_SOURCE_WEIXIN, doctor.getAuthorizeStatus(), patient.getUcUserId(), doctor.getUcUserId());
        patientBindDoctorMQHandler.sendPatientBindDoctorMQ(patient.getUcUserId(), doctor.getUcUserId(), PatientConstant.PERSONAL_SOURCE_WEIXIN);
        String doctorPatientGroupId =  createImGroupChat(doctor, patient, Boolean.TRUE, null, Boolean.TRUE);

        // 生成医助工单
        if (!StringUtils.isEmpty(assistantPatientGroupId) && !StringUtils.isEmpty(doctorPatientGroupId)) {
            doctorAssistantMqHandler.createPatientRegisterFillHealthInfoWorkOrder(doctor.getUcUserId(), doctor.getId(), patient.getUcUserId(), patient.getId(), doctorPatientGroupId, assistantPatientGroupId);
        }else {
            LOGGER.error("msnBindDoctor创建患者私聊群并生成医助工单时，发现医患群id或私聊群id为空,doctorPatientGroupId={},assistantPatientGroupId={}", doctorPatientGroupId, assistantPatientGroupId);
        }

        //销售预约患者记录
        assistantInvitationRecord(patient, doctor);

        //新绑定医生建档工单
        createFillHealthInfoWorkOrderMsg(doctor.getId(), patientId, patient.getUcUserId());
    }


    public static final int UNKNOWN = 0;
    public static final int SCAN_BIND = 1;
    public static final int THIRD_PARTY_BIND = 2;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String bindPatientDoctor(BindDoctorVO bindDoctorVO) throws BusinessException {
        DrPatientBindDTO drPatientBindDTO = bindPatientDoctorWithValue(bindDoctorVO);
        return Optional.ofNullable(drPatientBindDTO).map(DrPatientBindDTO::getGroupId).orElse("0");
    }

    @Override
    @Transactional
    public void changeBindDoctor(ChangeBindDoctorRequest changeBindDoctor) {
        LOGGER.info("医生的患者换绑到其他医生 ：changeBindDoctor：{}", changeBindDoctor);
        // 查询医生患者信息  以及 被换绑的医生的所有绑定患者关系
        Doctor toBindDoctorInfo = doctorDao.get(changeBindDoctor.getToBindDoctorId());

        List<PatientPersonDoctor> toBindPatientDoctorList = patientPersonDoctorDao.getDoctorBindPatients(changeBindDoctor.getToBindDoctorId(), 0);
        List<PatientPersonDoctor> changePatientDoctorList = patientPersonDoctorDao.getDoctorBindPatients(changeBindDoctor.getChangeDoctorId(), 0);
        // 过滤10月1号之后的绑定关系
        Long afterTimestamp = changeBindDoctor.getTimestamp() == null ? 1727712000000L : changeBindDoctor.getTimestamp();
        changePatientDoctorList = changePatientDoctorList.stream().filter(i -> i.getCreateAt().after(new Date(afterTimestamp))).collect(Collectors.toList());

        // 查出公共患者 无需处理
        Set<Long> changePatientIdSet = changePatientDoctorList.stream().map(i -> i.getPersonPK().getPatientId()).collect(Collectors.toSet());
        Set<Long> toBindPatientIdSet = toBindPatientDoctorList.stream().map(i -> i.getPersonPK().getPatientId()).collect(Collectors.toSet());

        // 求出 changePatientIdSet 和 toBindPatientIdSet 的公共部分
        Set<Long> commonPatientIdSet = changePatientIdSet.stream().filter(toBindPatientIdSet::contains).collect(Collectors.toSet());
        LOGGER.info("医生的患者换绑到其他医生 commonPatientIdSet={}" + commonPatientIdSet);
        List<PatientPersonDoctor> finalChangePatientDoctorList = changePatientDoctorList;
        if (commonPatientIdSet.size() > 0) {
            // changePatientIdSet 排除commonPatientIdSet
            finalChangePatientDoctorList = changePatientDoctorList.stream().filter(i -> !commonPatientIdSet.contains(i.getPersonPK().getPatientId())).collect(Collectors.toList());
        }

        // 批量查询患者信息
        Set<Long> patientIdSet = finalChangePatientDoctorList.stream().map(i -> i.getPersonPK().getPatientId()).collect(Collectors.toSet());
        Map<Long, Patient> patientMap = patientDao.getPatientMap(patientIdSet);

        // 查询医生绑定的BD信息
        BsUserInfoVO bsUserInfoVO = innerMapper.selectAuthorizeAssistantInfoByUserCenter(toBindDoctorInfo.getId());

        //获取医生头像
        String doctorHeadUrl;
        if (Doctor.AUTH_STATUS_SUCCESS == toBindDoctorInfo.getStatus()) {
            doctorHeadUrl = ImgUtil.getDoctorPhoto(toBindDoctorInfo.getHeadUrl());
        } else {
            doctorHeadUrl = ImgUtil.getDoctorPhoto("");
        }

        // 将doctorId和ucDoctorId全部替换后保存绑定关系
        int count = 0;
        int totalCount = finalChangePatientDoctorList.size();
        log.info("changeBindDoctor 医生患者换绑到其他医生，开始循环处理，totalCount={}, finalChangePatientDoctorList={}", totalCount, finalChangePatientDoctorList);
        for (PatientPersonDoctor patientPersonDoctor : finalChangePatientDoctorList) {
            // 删除原绑定关系
            if (deleteDoctorPatientFlag > 0) {
                doctorFeignClient.deletePatient(changeBindDoctor.getChangeDoctorId(), patientPersonDoctor.getPersonPK().getPatientId());
                log.info("医生患者换绑到其他医生 删除绑定关系, doctorId={}, patientId={},result={}", changeBindDoctor.getChangeDoctorId(), patientPersonDoctor.getPersonPK().getPatientId());
            } else {
                log.info("医生患者换绑到其他医生 不删除绑定关系, doctorId={}, patientId={},deleteDoctorPatientFlag={}", changeBindDoctor.getChangeDoctorId(), patientPersonDoctor.getPersonPK().getPatientId(), deleteDoctorPatientFlag);
            }

            Patient patient = patientMap.get(patientPersonDoctor.getPersonPK().getPatientId());
            // 开始循环处理  保存绑定关系
            this.patientDao.addPersonalDoctorByUserCenter(toBindDoctorInfo.getId(), patientPersonDoctor.getPersonPK().getPatientId(), 21,
                    toBindDoctorInfo.getAuthorizeStatus(), patientPersonDoctor.getUcPatientId(), toBindDoctorInfo.getUcUserId(), 1);

            // 创建医患群
            handleCreatDoctorPatientGroup(toBindDoctorInfo, bsUserInfoVO, doctorHeadUrl, patient);

            // 创建私聊群
            createPatientPrivateGroup(patient, toBindDoctorInfo);
            log.info("医生的患者换绑到其他医生 changeBindDoctor 医生患者换绑到其他医生，创建私聊群，patientId={},doctorId={}, count={}, totalCount={}", patient.getId(), toBindDoctorInfo.getId(), count, totalCount);
        }

    }

    @Override
    @Transactional
    public void deleteDoctorBind(ChangeBindDoctorRequest changeBindDoctor) {
        LOGGER.info("批量拉黑患者的医生 ：changeBindDoctor：{}", changeBindDoctor);
        // 查询医生患者信息  以及 被换绑的医生的所有绑定患者关系
        List<PatientPersonDoctor> changePatientDoctorList = patientPersonDoctorDao.getDoctorBindPatients(changeBindDoctor.getChangeDoctorId(), 0);
        // 过滤10月1号之后的绑定关系
        Long afterTimestamp = changeBindDoctor.getTimestamp() == null ? 1727712000000L : changeBindDoctor.getTimestamp();
        List<PatientPersonDoctor> finalChangePatientDoctorList = changePatientDoctorList.stream().filter(i -> i.getCreateAt().after(new Date(afterTimestamp))).collect(Collectors.toList());

        // 过滤patientId
        if (CollectionUtil.isNotEmpty(changeBindDoctor.getPatientIds())) {
            finalChangePatientDoctorList = finalChangePatientDoctorList.stream().filter(i -> changeBindDoctor.getPatientIds().contains(i.getPersonPK().getPatientId())).collect(Collectors.toList());
        }

        int totalCount = finalChangePatientDoctorList.size();
        log.info("deleteDoctorBind 批量拉黑患者的医生，开始循环处理，totalCount={}, finalChangePatientDoctorList={}", totalCount, finalChangePatientDoctorList);
        for (PatientPersonDoctor patientPersonDoctor : finalChangePatientDoctorList) {
            // 删除原绑定关系
            if (deleteDoctorPatientFlag > 0) {
                doctorFeignClient.deletePatient(changeBindDoctor.getChangeDoctorId(), patientPersonDoctor.getPersonPK().getPatientId());
                log.info("批量拉黑患者的医生 删除绑定关系, doctorId={}, patientId={}", changeBindDoctor.getChangeDoctorId(), patientPersonDoctor.getPersonPK().getPatientId());
            } else {
                log.info("批量拉黑患者的医生 不删除绑定关系, doctorId={}, patientId={},deleteDoctorPatientFlag={}", changeBindDoctor.getChangeDoctorId(), patientPersonDoctor.getPersonPK().getPatientId(), deleteDoctorPatientFlag);
            }
        }
    }

    @Override
    public void recoverDoctorBind(ChangeBindDoctorRequest changeBindDoctor) {
        LOGGER.info("批量恢复患者的医生 ：changeBindDoctor：{}", changeBindDoctor);
        // 查询医生患者信息  以及 被换绑的医生的所有绑定患者关系
        List<PatientPersonDoctor> changePatientDoctorList = patientPersonDoctorDao.getDoctorBindPatients(changeBindDoctor.getChangeDoctorId(), 1);
        // 过滤10月1号之后的绑定关系
        Long afterTimestamp = changeBindDoctor.getTimestamp() == null ? 1727712000000L : changeBindDoctor.getTimestamp();
        List<PatientPersonDoctor> finalChangePatientDoctorList = changePatientDoctorList.stream().filter(i -> i.getCreateAt().after(new Date(afterTimestamp))).collect(Collectors.toList());

        // 过滤patientId
        if (CollectionUtil.isNotEmpty(changeBindDoctor.getPatientIds())) {
            finalChangePatientDoctorList = finalChangePatientDoctorList.stream().filter(i -> changeBindDoctor.getPatientIds().contains(i.getPersonPK().getPatientId())).collect(Collectors.toList());
        }

        int totalCount = finalChangePatientDoctorList.size();
        log.info("deleteDoctorBind 批量恢复患者的医生，开始循环处理，totalCount={}, finalChangePatientDoctorList={}", totalCount, finalChangePatientDoctorList);
        // 获取patientIds 英文逗号分割
        String patientIds = finalChangePatientDoctorList.stream().map(i -> i.getPersonPK().getPatientId().toString()).collect(Collectors.joining(","));
        // 删除原绑定关系
        if (deleteDoctorPatientFlag > 0) {
            ResponseVO<Void> result = doctorFeignClient.recoverPatient(changeBindDoctor.getChangeDoctorId(), patientIds);
            log.info("批量恢复患者的医生 , doctorId={}, patientId={},result={}", changeBindDoctor.getChangeDoctorId(), patientIds, result);
        } else {
            log.info("批量恢复患者的医生 , doctorId={}, patientId={},deleteDoctorPatientFlag={}", changeBindDoctor.getChangeDoctorId(), patientIds, deleteDoctorPatientFlag);
        }
    }

    private void handleCreatDoctorPatientGroup(Doctor toBindDoctorInfo, BsUserInfoVO bsUserInfoVO, String doctorHeadUrl, Patient patient) {
        // 查询是否已绑定  若已绑定直接return 不处理
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(toBindDoctorInfo.getUcUserId(), patient.getUcUserId());
        if (Objects.nonNull(response) && response.isSuccess()) {
            log.info("医生的患者换绑到其他医生 【医患绑定】医患关系已经绑定,ucDoctorId={},ucPatientId={}, commonResponse={}", toBindDoctorInfo.getUcUserId(), patient.getUcUserId(), JSON.toJSONString(response));
            return;
        }

        List<GroupMemberDTO> groupMemberDTOS = new ArrayList<>();
        GroupMemberDTO doctorGroupMemberDTO = new GroupMemberDTO();
        doctorGroupMemberDTO.setUserId(toBindDoctorInfo.getUcUserId());
        doctorGroupMemberDTO.setHeadUrl(doctorHeadUrl);
        doctorGroupMemberDTO.setIdentityType(GroupMemberContant.DOCTOR);
        doctorGroupMemberDTO.setUsername(toBindDoctorInfo.getName());

        GroupMemberDTO patientGroupMemberDTO = new GroupMemberDTO();
        patientGroupMemberDTO.setUserId(patient.getUcUserId());
        patientGroupMemberDTO.setHeadUrl(patient.getHeadUrl());
        patientGroupMemberDTO.setIdentityType(GroupMemberContant.PATIENT);
        //新扫码patient无真实姓名，取nickname，认证后更新环信名称
        String emPatientName = !StringUtils.isEmpty(patient.getName()) ? patient.getName()
                : (!StringUtils.isEmpty(patient.getNickName()) ? patient.getNickName() : "患者");
        patientGroupMemberDTO.setUsername(emPatientName);

        //医生信息不用加入groupMemberDTOS
        groupMemberDTOS.add(patientGroupMemberDTO);
        //医助空值判断
        if (bsUserInfoVO != null && bsUserInfoVO.getUcUserId() != null) {
            GroupMemberDTO businessGroupMemberDTO = new GroupMemberDTO();
            businessGroupMemberDTO.setUserId(bsUserInfoVO.getUcUserId());
            businessGroupMemberDTO.setIdentityType(GroupMemberContant.ASSISTANT);
            businessGroupMemberDTO.setUsername(bsUserInfoVO.getMName());
            groupMemberDTOS.add(businessGroupMemberDTO);
        }

        //群主为医生
        String patientName = StringUtils.isNotEmpty(patient.getName()) ? patient.getName() : patient.getNickName();
        CreateGroupDTO createGroupDTO = new CreateGroupDTO();
        createGroupDTO.setOwnerInfo(doctorGroupMemberDTO);
        createGroupDTO.setOwner(toBindDoctorInfo.getUcUserId());
        createGroupDTO.setGroupMembers(groupMemberDTOS);
        createGroupDTO.setGroupName(toBindDoctorInfo.getName() + "-" + patientName);
        createGroupDTO.setDescription(toBindDoctorInfo.getName() + "-" + patientName + "的医患群聊");

        LOGGER.info("医生的患者换绑到其他医生 【医患绑定】调用IM创建群组:patientUcUserId:{}, doctorUcUserId:{}", patient.getUcUserId(), toBindDoctorInfo.getUcUserId());
        CommonResponse<CreateGroupVO> commonResponse = imServiceApi.createPublicGroup(createGroupDTO);
        LOGGER.info("医生的患者换绑到其他医生 【医患绑定】调用IM创建群组返回结果:patientUcUserId:{}, doctorUcUserId:{}, im 返回结果code：{}, im 返回结果msg：{}", patient.getUcUserId(), toBindDoctorInfo.getUcUserId(), commonResponse.getCode(), commonResponse.getMsg());
        if (!commonResponse.isSuccess()) {
            throw new BusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR, "创建环信群聊失败");
        }
    }

    @Override
    @Transactional
    public DrPatientBindDTO bindPatientDoctorWithValue(BindDoctorVO bindDoctorVO) throws BusinessException {
        DrPatientBindDTO drPatientBindDTO = new DrPatientBindDTO();
        LOGGER.info("【医患绑定】 入参：bindDoctorVO:{}", bindDoctorVO);
        Patient patient = bindDoctorVO.getPatient();
        Long doctorId = bindDoctorVO.getDoctorId();
        Long patientId = bindDoctorVO.getPatientId();
        String openId = bindDoctorVO.getOpenId();
        Long ucPatientId = bindDoctorVO.getUcUserId();
        Long ucDoctorId = bindDoctorVO.getUcDoctorId();

        if (Objects.isNull(patient) && Objects.nonNull(patientId)) {
            patient = patientDao.getPatient(patientId);
            ucPatientId = patient.getUcUserId();
        }

        if (Objects.isNull(patient) && Objects.nonNull(ucPatientId)) {
            SimplePatientVO latestPatient = PatientUtil.getLatestPatient(ucPatientId);
            if (Objects.isNull(latestPatient)) {
                LOGGER.error("【医患绑定】 根据ucUserId 获取 patientId为空！！！ ucPatientId:{}", ucPatientId);
                return null;
            }
            patient = patientDao.get(latestPatient.getPatientId());
            patientId = patient.getId();
        }

        Doctor doctor = null;
        if (Objects.nonNull(doctorId)) {
            doctor = doctorDao.get(doctorId);
            ucDoctorId = doctor.getUcUserId();
            bindDoctorVO.setUcDoctorId(ucDoctorId);
        }
        if (Objects.isNull(doctor) && Objects.nonNull(ucDoctorId)) {
            doctor = doctorDao.getDoctorUserCenter(ucDoctorId);
            doctorId = doctor.getId();
            bindDoctorVO.setDoctorId(doctorId);
        }

        drPatientBindDTO.setUcDoctorId(ucDoctorId);
        drPatientBindDTO.setDoctorName(doctor.getName());
        drPatientBindDTO.setDoctorId(doctor.getId());

        //医患账号校验
        if (!patientAndDoctorCheck(patient, doctor, doctorId)) {
            return null;
        }

        /**
         * 来源是图文问诊存在省立免费，首次问诊免费，其他收费
         * 校验三方合作，若医生为付费医生，且绑定渠道为三方合作，且入口传参不为true，则不绑定直接跳出
         *
         * 注意：问诊支付回调绑定医生 无需此校验，直接绑定
         */
        Boolean checkBindSource = checkBindSource(patientId,ucPatientId, doctorId, ucDoctorId, bindDoctorVO);
        //非回调收费
        if (!bindDoctorVO.getIsCallbackBind() && checkBindSource) {
            //判断是否控制了免费（为省立医院设计）。省立的直接跳过，非配置的继续判断
            log.info("【三方合作医患绑定】非收费回调ucPatientId：{} ucDoctorId:{} consultType:{}", ucPatientId, ucDoctorId, bindDoctorVO.getConsultType());
            if (!bindDoctorVO.getPriceFree()&&Objects.equals(bindDoctorVO.getConsultType(),CureConsultTypeEnum.GRAPHIC_CONSULTATION.getValue())){
                LOGGER.warn("【三方合作医患绑定】医生：{}为付费医生，不创建群聊，若已存在医患关系直接返回groupId:{}", doctorId, bindDoctorVO);
                if (needPushSupplementMedicalRecord(bindDoctorVO.getIsScanCallbackFlag(), bindDoctorVO.getBindSource(), patient.getUcUserId(), doctor.getUcUserId())) {
                    // 发送补充诊疗记录卡片消息
                    sendInvitePreOffline(doctor, patient, bindDoctorVO.getBindSource());
                }
                eventTraceSDK.preSaveBusinessEventRecord(new ScanBindingDoctorEvent(),new ScanBindingDoctorRecordFactory(doctor,patient,bindDoctorVO.getBindSource(),bindDoctorVO.getBindBusinessType()));

                //存在医患关系时直接查询 GroupId
                if (checkPatientAndDoctorExist(patientId, doctorId)){
                    LOGGER.warn("【三方合作医患绑定】医生：{}为付费医生，且已存在医患关系直接返回groupId:{}", doctorId, bindDoctorVO);
                    CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
                    drPatientBindDTO.setBind(false);
                    drPatientBindDTO.setGroupId(response.isSuccess() ? response.getData() : "0");
                    return drPatientBindDTO;
                }
                drPatientBindDTO.setBind(false);
                drPatientBindDTO.setGroupId("0");
                return drPatientBindDTO;
            }
        }

        //未实名患者发送提醒认证消息
        if (patient.getStatus() == Patient.REAL_STATUS_UNAUDIT && StringUtils.isNotBlank(openId)) {
            sendAuthenticationMessage(doctor, patient.getAgencyId(), openId);
        } else {
            //已认证发送医生主页消息
            sendDoctorPage(doctor, patient.getAgencyId(), openId);
        }

        // 微信公众号消息
        if(StringUtils.isNotBlank(openId)){
            this.sendMessageByUserCenter(patient.getUcUserId(), patient.getAgencyId(), openId, StringUtils.EMPTY);
        }

        try {
            if (Boolean.TRUE.equals(newEffectiveScanSwitch) && Boolean.TRUE.equals(bindDoctorVO.getIsScanCallbackFlag())) {
                newEffectiveScan(ucDoctorId, ucPatientId, doctorId, patientId, bindDoctorVO.getBindSource());
            }
        } catch (Exception e) {
            log.error("全病程优化一期初始化扫码失败，ucDoctorId：{}，ucPatientId：{}", ucDoctorId, ucPatientId, e);
        }

        // 来源是否为扫码
        if (Boolean.TRUE.equals(bindDoctorVO.getIsScanCallbackFlag())) {
            // 判断是否生成有效扫码工单
            effectiveScanCodeWorkOrderCheck(ucPatientId, ucDoctorId);
        }

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            Patient finalPatient = patient;
            Long finalUcDoctorId = ucDoctorId;
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    // 事务提交成功后执行
                    receiveDeal(finalPatient, bindDoctorVO.getBindSource());

                    //同步陪诊医患绑定状态
                    syncAccompanyBindStatus(bindDoctorVO, finalPatient, finalUcDoctorId);
                }

                @Override
                public void afterCompletion(int status) {

                }
            });
        }

        // 存在关联关系、医患删除 不可绑定
        if (checkPatientAndDoctorExist(patientId, doctorId)) {
            // 来源是否为扫码
            // 2024-08-01 判断是否需要推送补充诊疗记录卡片
            if (needPushSupplementMedicalRecord(bindDoctorVO.getIsScanCallbackFlag(), bindDoctorVO.getBindSource(), patient.getUcUserId(), doctor.getUcUserId())) {
                // 发送补充诊疗记录卡片消息
                sendInvitePreOffline(doctor, patient, bindDoctorVO.getBindSource());
            }
            eventTraceSDK.preSaveBusinessEventRecord(new ScanBindingDoctorEvent(),new ScanBindingDoctorRecordFactory(doctor,patient,bindDoctorVO.getBindSource(),bindDoctorVO.getBindBusinessType()));

            LOGGER.info("【医患绑定】patientId:{}, doctorId:{}, 已存在医患关系", patientId, doctorId);
            CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
            if (response.isSuccess()){
                drPatientBindDTO.setBind(false);
                drPatientBindDTO.setGroupId(response.getData());
                return drPatientBindDTO;
            }
            throw new BusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR, "获取环信群聊失败");
        }

        //【小程序绑定私人医生关系，取医生授权医助状态】
        LOGGER.info("【医患绑定】绑定医生：patient.getUcUserId:{},doctor.getUcUserId:{} ", patient.getUcUserId(), doctor.getUcUserId());
        if (Objects.isNull(patient.getUcUserId()) || Objects.isNull(doctor.getUcUserId())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生、患者用户中心id获取失败");
        }

        String assistantPatientGroupId = "";
        try {
            LOGGER.info("【医患绑定】bindDoctor创建患者私聊群并生成医助工单,patientId={},doctorId={}", patient.getId(), doctor.getId());
            assistantPatientGroupId = createPatientPrivateGroupAndGenerateDaWorkOrder(patient, doctor);
        } catch (Exception e) {
            LOGGER.error("【医患绑定】bindDoctor创建患者私聊群并生成医助工单异常", e);
        }

        LOGGER.info("【医患绑定】医患信息入库 bindDoctorVO:{}",bindDoctorVO);
        this.patientDao.addPersonalDoctorByUserCenter(doctorId, patientId, bindDoctorVO.getBindSource(), doctor.getAuthorizeStatus(), patient.getUcUserId(), doctor.getUcUserId(), getBindType(bindDoctorVO.getBindSource()));
        patientBindDoctorMQHandler.sendPatientBindDoctorMQ(patient.getUcUserId(), doctor.getUcUserId(), bindDoctorVO.getBindSource());

        //创建医患群聊
        String doctorPatientGroupId = createImGroupChat(doctor, patient, Boolean.TRUE, bindDoctorVO.getBindSource(),Boolean.FALSE);

        // 生成医助工单
        if (!StringUtils.isEmpty(assistantPatientGroupId) && !StringUtils.isEmpty(doctorPatientGroupId)) {
            doctorAssistantMqHandler.createPatientRegisterFillHealthInfoWorkOrder(doctor.getUcUserId(), doctor.getId(), patient.getUcUserId(), patient.getId(), doctorPatientGroupId, assistantPatientGroupId);
        } else {
            LOGGER.error("【医患绑定】bindDoctor创建患者私聊群并生成医助工单时，发现医患群id或私聊群id为空,doctorPatientGroupId={},assistantPatientGroupId={}", doctorPatientGroupId, assistantPatientGroupId);
        }

        //销售预约患者记录
        assistantInvitationRecord(patient, doctor);


        /**
         * 【全病程三期修改建档工单生成规则】
         */
        //新绑定医生建档工单
        //createFillHealthInfoWorkOrderMsg(Long.valueOf(doctorId), patient.getId(), patient.getUcUserId());

        //发送欢迎语到私聊群
        sendHelloToPrivateGroup(patient, doctor);

        //幂等判断+新五要素
        sendHelloOncePerDay(doctorPatientGroupId, patient, doctor);
        // 发送五要素，不发补充整料记录卡片
        setRedisForFiveElement(doctor, patient, bindDoctorVO, doctorPatientGroupId);


        //若医生配置了量表，患者初诊时推送量表 要晚于五要素
        checkDoctorSurveyAndPush(doctor, doctorPatientGroupId);

        eventTraceSDK.preSaveBusinessEventRecord(new ScanBindingDoctorEvent(),new ScanBindingDoctorRecordFactory(doctor,patient,bindDoctorVO.getBindSource(),bindDoctorVO.getBindBusinessType()));

        //发送MQ记录医患绑定来源
        String remark = StringUtils.isBlank(bindDoctorVO.getRemarks()) ? StringUtils.EMPTY : bindDoctorVO.getRemarks();
        recordBindSourceMqHandler.recordBindSourceTopic(RecordBindSourceMqMsg.builder()
                .bindTime(new Date())
                .ucPatientId(patient.getUcUserId())
                .ucDoctorId(doctor.getUcUserId())
                .unionId(bindDoctorVO.getUnionId())
                .source(bindDoctorVO.getBindSource())
                .bindType(getBindType(bindDoctorVO.getBindSource()))
                .remarks(remark)
                .build());
        // 医患绑定成功发送消息
/*        if (bindDoctorVO.getBindSource() == 10){
            medicalGuideRecordRemoteApi.savePatientBindDoctor(patient.getUcUserId(), doctor.getUcUserId());
            patientDoctorService.sendBindSuccessMessage(patient, doctor);
        }*/

        drPatientBindDTO.setBind(true);
        drPatientBindDTO.setGroupId(doctorPatientGroupId);

        try {
            if (oldEffectiveScanSwitch) {
                scanEffectiveInit(ucDoctorId, ucPatientId, doctorId, patientId);
            }
        } catch (Exception e) {
            log.error("初始化扫码绩效失败，ucDoctorId：{}，ucPatientId：{}", ucDoctorId, ucPatientId, e);
        }


        return drPatientBindDTO;
    }
    public void sendHelloOncePerDay(String doctorPatientGroupId, Patient patient, Doctor doctor) {
        // 1. 前缀+ doctorPatientGroupId 作为 Redis 键
        String key = KEY_PREFIX+doctorPatientGroupId;

        // 2. 计算到当天 24:00 前剩余秒数
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowMidnight = now.plusDays(1).toLocalDate().atStartOfDay();
        int secondsToMidnight = (int) Duration.between(now, tomorrowMidnight).getSeconds();

        // 3. 幂等判断：第一次返回 1L
        Long result = RedisUtil.valueOps().setNx(key, "1");
        if (result != null && result == 1L) {
            // 第一次创建，设置过期，发送五要素
            RedisUtil.keyOps().expire(key, secondsToMidnight);
            sendHelloToGroupFive(doctorPatientGroupId, patient, doctor);
        } else {
            log.info("Group [{}] 今日已发送过问候，跳过。", doctorPatientGroupId);
        }
    }
    private void syncAccompanyBindStatus(BindDoctorVO bindDoctorVO, Patient patient, Long ucDoctorId) {
        if (ACCOMPANY_SOURCE_LIST.contains(bindDoctorVO.getBindSource())) {
            // 更新陪诊列表患者扫码状态
            BdAccompanyUpdateReq bdAccompanyUpdateReq = new BdAccompanyUpdateReq();
            bdAccompanyUpdateReq.setPatientUcUserId(patient.getUcUserId());
            bdAccompanyUpdateReq.setUcDoctorId(ucDoctorId);
            bdAccompanyUpdateReq.setPhone(patient.getPhone());
            assistantFeignPlus.updateAccompanyPatientScanStatus(bdAccompanyUpdateReq);
        }
    }

    private void receiveDeal(Patient patient, Integer bindSource) {
        log.info("【扫码绑定】开始处理指定来源扫码认领处方逻辑,来源:{},patient:{},", bindSource, patient);
        if (!SOURCE_LIST.contains(bindSource)) {
            log.info("【扫码绑定】指定来源扫码认领处方逻辑结束，来源:{}", bindSource);
            return;
        }
        try {
            Result<UcUserResponse> ucUserResult = ucUserFacade.getById(patient.getUcUserId());
            UcUserResponse userResponse = Optional.ofNullable(ucUserResult).map(Result::getData).orElse(null);
            if (Objects.isNull(userResponse)) {
                log.error("患者uc信息不存在，ucUserId:{}", patient.getUcUserId());
                return;
            }
            log.info("查询患者接收的扫码来源的参数为unionid:{},sourceList:{}", userResponse.getUnionId(), SOURCE_LIST);
            List<UcScanRecordResponse> scanRecordResponses = ucUserFacadePlus.queryReceiveScanRecordList(userResponse.getUnionId(), SOURCE_LIST);
            if (CollUtil.isNotEmpty(scanRecordResponses)) {
                List<String> prescriptionSns = scanRecordResponses.stream()
                        .map(UcScanRecordResponse::getRemarks)
                        .filter(StrUtil::isNotEmpty)
                        .collect(Collectors.toList());
                List<AmrRelationPrescriptionVO> amrListByPrescriptionSns = recomFeignPlus.getAmrListByPrescriptionSns(prescriptionSns);
                //过滤掉已认领的
                List<String> noReceivePrescriptionSns = amrListByPrescriptionSns.stream()
                        .filter(i -> Objects.nonNull(i.getReceiveState()))
                        .filter(i -> Objects.equals(i.getReceiveState(), 0))
                        .map(AmrRelationPrescriptionVO::getPrescriptionSn)
                        .distinct()
                        .collect(Collectors.toList());
                //只处理未认领处方
                log.info("当前扫码来源处方未认领的处方sn为:{}", noReceivePrescriptionSns);
                noReceivePrescriptionSns.forEach(prescriptionSn -> {
                    scanRecordResponses.stream()
                            .filter(record -> Objects.equals(record.getRemarks(), prescriptionSn))
                            .findFirst()
                            .ifPresent(record -> {
                                PatientCommonHandleReq req = new PatientCommonHandleReq();
                                req.setPhone(patient.getPhone());
                                req.setPatientUcUserId(patient.getUcUserId());
                                req.setScanTime(record.getScanTime());
                                req.setSource(record.getUserSource());
                                req.setDoctorUcId(record.getDoctorUcId());
                                req.setPrescriptionSn(prescriptionSn);
                                ucUserFacadePlus.patientCommonHandle(req);
                            });
                });
            }
        } catch (Exception e) {
            log.error("指定来源处理认领处方异常:",e);
        }
    }

    private void setRedisForFiveElement(Doctor doctor, Patient patient, BindDoctorVO bindDoctorVO, String doctorPatientGroupId) {
        PatientGroupChatIdDTO patientGroup = imServicePlus.getPatientGroupChatIdByGroupType(patient.getUcUserId(), doctor.getUcUserId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (Objects.isNull(patientGroup) || StringUtils.isBlank(patientGroup.getPrivateGroupId())) {
            return;
        }
        //获取今日是否发放过该消息
        String key = PatientCacheUtil.OLD_PATIENT_SEND_INVITE_PRE + doctor.getUcUserId().toString() + patient.getUcUserId().toString() + patientGroup.getPrivateGroupId();
        String value = RedisUtil.valueOps().getString(key);
        if (Objects.nonNull(value)) {
            return;
        }
        if (needPushSupplementMedicalRecord(bindDoctorVO.getIsScanCallbackFlag(), bindDoctorVO.getBindSource(), patient.getUcUserId(), doctor.getUcUserId())) {
            //发送健康档案
            log.info("发送健康档案sendDealHealthInfoMsg[]doctor:{} patient:{} groupId:{}", doctor, patient, Long.valueOf(doctorPatientGroupId));
            sendDealHealthInfoMsg(doctor, patient, Long.valueOf(doctorPatientGroupId));
            //2025-11-14 ai复诊需求移除生成补充诊疗记录工单创建逻辑
            // 判断是否生成补充诊疗记录工单
            //log.info("判断是否生成补充诊疗记录工单doctorId:{} patientId:{} ucPatientId:{} ucDoctorId:{}", doctor.getId(), patient.getId(), patient.getUcUserId(), doctor.getUcUserId());
            //SupplementMedicalRecordWorkOrderCheck(doctor.getId(), patient.getId(), patient.getUcUserId(), doctor.getUcUserId());
        }
        //增加当天剩余时间的缓存
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay();
        long secondsLeft = Duration.between(now, endOfDay).getSeconds();
        RedisUtil.valueOps().set(key, key, (int) secondsLeft);
    }

    private void sendHelloToGroupFive(String doctorPatientGroupId, Patient patient, Doctor doctor) {
        List<FiveMsg> msgList =bindDoctorHelpMsgConfig.getFiveInformationContentList();
        List<FiveMsg> msgToBdList = bindDoctorHelpMsgConfig.getFiveInformationContentListToBD();
        List<FiveMsg> msgToDaList = bindDoctorHelpMsgConfig.getFiveInformationContentListToDa();
        List<FiveMsg> msgToDoctorList = bindDoctorHelpMsgConfig.getFiveInformationContentListToDoctor();
        String msg =bindDoctorHelpMsgConfig.getFiveInformationMsg();
        Map<String, Object> map = new HashMap<>();
        map.put("msg", msg);
        map.put("msgList", JSONUtil.toJsonStr(msgList));
        map.put("phoneNumber", bindDoctorHelpMsgConfig.getPhone());
        map.put("toBD",JSONUtil.toJsonStr(msgToBdList));
        map.put("toDoctor",JSONUtil.toJsonStr(msgToDoctorList));
        map.put("toDa",JSONUtil.toJsonStr(msgToDaList));
        map.put("doctorId",doctor.getUserId());
        map.put("ucDoctorId",doctor.getUcUserId());
        map.put("doctorName",doctor.getName());

        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setMsgType(MsgTypeEnum.CARD_MESSAGE.getBusinessType());
        directedMessageDTO.setFromType(UserTypeEnum.PATIENT);
        directedMessageDTO.setTo(doctorPatientGroupId);
        directedMessageDTO.setFrom(ImAdminEnum.EM_ADMIN.getValue());
        List<String> users = new ArrayList<>();
        //发送给患者
        users.add(UserUtil.getEmUserId(patient.getUcUserId(), UserTypeEnum.PATIENT));
        directedMessageDTO.setUsers(users);
        List<String> fakeDirectUsers = new ArrayList<>();
        fakeDirectUsers.add(UserUtil.getEmUserId(doctor.getUcUserId(), UserTypeEnum.DOCTOR));
        directedMessageDTO.setFakeDirectUsers(fakeDirectUsers);
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        map.putAll(settingBodyMap);
        directedMessageDTO.setData(map);
        directedMessageDTO.setImVisibleSetting(bindDoctorHelpMsgConfig.getFiveInformationMsgVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(bindDoctorHelpMsgConfig.getFiveInformationMsgRedDotReminderSetting());
        log.info("患者绑定医生,发送问候语到群聊，doctorPatientGroupId={} ", doctorPatientGroupId);
        imServicePlus.sendDirectedMessage(directedMessageDTO);
    }

    /**
     * 为了客户端展示
     */
    private Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of("VisibleSetting", bindDoctorHelpMsgConfig.getFiveInformationMsgVisibleSetting()),
                Pair.of("RedDotReminderSetting", bindDoctorHelpMsgConfig.getFiveInformationMsgRedDotReminderSetting())
        );
    }

    private void sendHelloToGroup(String doctorPatientGroupId, Patient patient, Doctor doctor) {
        List<HelpMsg> msgList = YesNoEnum.isYes(patient.getInformationStatus()) ? bindDoctorHelpMsgConfig.getInformationContentList() : bindDoctorHelpMsgConfig.getUnInformationContentList();
        String msg = YesNoEnum.isYes(patient.getInformationStatus()) ? bindDoctorHelpMsgConfig.getInformationMsg() : bindDoctorHelpMsgConfig.getUnInformationMsg();
        HelpMsg helpMsg = msgList.get(0);
        helpMsg.setText(String.format(helpMsg.getText(), doctor.getName()));
        msgList.set(0, helpMsg);
        // 发送问候语
        Map<String, Object> map = new HashMap<>();
        map.put("msg", String.format(msg, doctor.getName()));
        map.put("msgList", JSONUtil.toJsonStr(msgList));
        map.put("phoneNumber", bindDoctorHelpMsgConfig.getPhone());

        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setMsgType(MsgTypeEnum.TEXT_CONTAIN_PHONE.getBusinessType());
        directedMessageDTO.setFromType(UserTypeEnum.PATIENT);
        directedMessageDTO.setTo(doctorPatientGroupId);
        directedMessageDTO.setFrom("strongHealthAdmin");
        List<String> users = new ArrayList<>();
        users.add(UserUtil.getEmUserId(patient.getUcUserId(), UserTypeEnum.PATIENT));
        if (doctor.getAuthorizeStatus() == 1) {
            //获取医助信息
            BsUserInfoVO bsUserInfoVO = innerMapper.selectAuthorizeAssistantInfoByUserCenter(doctor.getId());
            if (Objects.nonNull(bsUserInfoVO)) {
                users.add(UserUtil.getEmUserId(bsUserInfoVO.getUcUserId(), UserTypeEnum.ASSISTANT));
            }
        }
        directedMessageDTO.setUsers(users);
        directedMessageDTO.setData(map);
        log.info("患者绑定医生,发送问候语到群聊，doctorPatientGroupId={} ", doctorPatientGroupId);
        imServicePlus.sendDirectedMessage(directedMessageDTO);
    }

    private boolean needPushSupplementMedicalRecord(Boolean scanFlag, Integer source, Long ucPatientId, Long ucDoctorId) {
        log.info("ucPatientId：{}，ucDoctorId：{}，source：{}，scanFlag：{}入口触发，判断是否推送补充诊疗记录卡片", ucPatientId, ucDoctorId, source, scanFlag);
        if(null == source || null == ucPatientId || null == ucDoctorId) {
            log.info("source，ucPatientId，ucDoctorId信息缺失，不推送补充诊疗记录卡片信息");
            return false;
        }

        Long times = getOpsTimes(ucPatientId, ucDoctorId, source);
        if (Boolean.FALSE.equals(scanFlag) && pushSupplementRightNow.contains(source) && (times == PatientCacheUtil.PUSH_SUPPLEMENT_MEDICAL_RECORD_FIRST_TIMES)) {
            return true;
        }

        if (bindingSecondPushTypeList.contains(source) && (times == PatientCacheUtil.PUSH_SUPPLEMENT_MEDICAL_RECORD_SECOND_TIMES)) {
            return true;
        }

        if (Boolean.TRUE.equals(scanFlag) && scanSecondPushTypeList.contains(source) && (times == PatientCacheUtil.PUSH_SUPPLEMENT_MEDICAL_RECORD_SECOND_TIMES)) {
            return true;
        }

        if (Boolean.TRUE.equals(scanFlag) && scanFirstPushTypeList.contains(source) && (times == PatientCacheUtil.PUSH_SUPPLEMENT_MEDICAL_RECORD_FIRST_TIMES)) {
            return true;
        }
        return false;
    }

    private Long getOpsTimes(Long ucPatientId, Long ucDoctorId, Integer source) {
        Long opsTimes;
        String supplymentMedicalRecordKey = String.format(PatientCacheUtil.PUSH_SUPPLEMENT_MEDICAL_RECORD, ucPatientId, ucDoctorId, source);
        if (RedisUtil.keyOps().existsKey(supplymentMedicalRecordKey)) {
            opsTimes = RedisUtil.keyOps().incr(supplymentMedicalRecordKey);
        } else {
            opsTimes = RedisUtil.keyOps().incr(supplymentMedicalRecordKey);
            RedisUtil.keyOps().expire(supplymentMedicalRecordKey, PatientCacheUtil.getEffectiveScanDurarion());
        }
        return opsTimes;
    }

    private void effectiveScanCodeWorkOrderCheck(Long ucPatientId, Long ucDoctorId) {
        ScanCheckPatientDiseaseMqMsg msg = new ScanCheckPatientDiseaseMqMsg();
        msg.setUcDoctorId(ucDoctorId);
        msg.setUcPatientId(ucPatientId);
        msg.setScanTime(new Date());
        msg.setBusinessCreateAccountType(AccountTypeEnum.PATIENT.getValue());
        mqMessageHandler.sendSelfDefineDelayMsg(scanCheckPatientDiseaseDelayTopic, null, scanCheckPatientDiseaseDelay3hSeconds, msg);
    }

    private void SupplementMedicalRecordWorkOrderCheck(Long doctorId, Long patientId, Long ucPatientId, Long ucDoctorId) {
        boolean flag = canSendSupplementMedicalRecordWorkOrderOrNot(ucPatientId, ucDoctorId, bdReserveWorkerOrderInterval);
        log.info("判断是否生成补充诊疗记录工单，ucPatientId:{}, ucDoctorId:{}, result：{}", ucPatientId, ucDoctorId, flag);
        if (Boolean.TRUE.equals(flag)) {
            SupplementMedicalRecordCreateMqMsg msg = new SupplementMedicalRecordCreateMqMsg();
            msg.setDoctorId(doctorId);
            msg.setUcDoctorId(ucDoctorId);
            msg.setPatientId(patientId);
            msg.setUcPatientId(ucPatientId);
            msg.setScanTime(new Date());
            mqMessageHandler.sendSelfDefineDelayMsg(supplementMedicalRecordTopic, null, supplementMedicalRecord3hSeconds, msg);
        }
    }

    private boolean existCureReserveOrder(Long ucDoctorId, Long ucPatientId, Integer dateInterval) {
        CureReserveOrderNewRequest request = new CureReserveOrderNewRequest();
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientId(ucPatientId);
        request.setReserveDateMin(cn.hutool.core.date.DateUtil.beginOfDay(cn.hutool.core.date.DateUtil.offsetDay(cn.hutool.core.date.DateUtil.date(), dateInterval)));
        request.setReserveStateList(Arrays.asList(ReserveStateEnum.TO_CONSULT.getValue(), ReserveStateEnum.MODIFY.getValue()));
        log.info("queryList param:{}", request);
        Result<List<CureReserveWorkOrderDTO>> result = cureFeignClient.queryList(request);
        log.info("queryList result:{}", result);
        if (!Objects.isNull(result) && result.isSuccess() && CollUtil.isNotEmpty(result.getData())) {
            return CollUtil.isNotEmpty(result.getData());
        }
        return false;
    }

    private boolean canSendSupplementMedicalRecordWorkOrderOrNot(Long ucPatientId, Long ucDoctorId, Integer dateInterval) {
        // 1. 查询是否有预约单，有则不生成
        if (Boolean.TRUE.equals(existCureReserveOrder(ucDoctorId, ucPatientId, dateInterval))) {
            return false;
        }

        // 2. 查询是否有无须复诊，有则不生成
        if (Boolean.TRUE.equals(judgeNotReserveOrNot(ucDoctorId, ucPatientId))) {
            return false;
        }
        return true;
    }

    @Override
    public boolean canSendSupplementMedicalRecordWorkOrderOrNot(Long ucDoctorId, Long ucPatientId) {
        return canSendSupplementMedicalRecordWorkOrderOrNot(ucPatientId, ucDoctorId, bdReserveWorkerOrderInterval);
    }

    private boolean judgeNotReserveOrNot(Long ucDoctorId, Long ucPatientId) {
        MedicationRecommendDTO medicationRecommendDTO = existNotNeedReserveRecom(ucDoctorId, ucPatientId);
        PatientDiseaseDTO patientDiseaseDTO = existNotNeedReservePatientDisease(ucDoctorId, ucPatientId);
        return null != medicationRecommendDTO || null != patientDiseaseDTO;
    }

    private MedicationRecommendDTO existNotNeedReserveRecom(Long ucDoctorId, Long ucPatientId) {
        MedicationRecommendDTO medicationRecommendDTO = recomFeignPlus.selectMedicationRecommendRecently(ucPatientId, ucDoctorId);
        if (null != medicationRecommendDTO && YesNoEnum.isYes(medicationRecommendDTO.getNotNeedReserve())) {
            return medicationRecommendDTO;
        }
        return null;
    }

    private PatientDiseaseDTO existNotNeedReservePatientDisease(Long ucDoctorId, Long ucPatientId) {
        PatientDiseaseDTO patientDiseaseDTO = emrFeignClientPlus.selectSupplementRecently(ucPatientId, ucDoctorId);
        if (null != patientDiseaseDTO && YesNoEnum.isYes(patientDiseaseDTO.getNotNeedReserve())) {
            return patientDiseaseDTO;
        }
        return null;
    }

    private void newEffectiveScan(Long ucDoctorId, Long ucPatientId, Long doctorId, Long patientId, Integer bindSource) {
        EffectiveScanSaveRequest request = new EffectiveScanSaveRequest();
        request.setUcDoctorId(ucDoctorId);
        request.setDoctorId(doctorId);
        request.setPatientId(patientId);
        if (null == ucPatientId) {
            Patient patient = getPatient(patientId);
            ucPatientId =  patient.getUcUserId();
        }
        request.setUcPatientId(ucPatientId);
        request.setScanTime(new Date());

        if (Objects.equals(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(), bindSource)) {
            request.setBindSource(EffectiveScanConstant.SCAN_SOURCE_TYPE_DOCTOR);
        } else if (Objects.equals(UcUserSourceEnum.WECHAT_BD_DOCTOR_CODE.getValue(), bindSource)) {
            request.setBindSource(EffectiveScanConstant.SCAN_SOURCE_TYPE_ASSISTANT);
        }

        // 远程调用存储扫码信息
        financeFeignPlus.effectiveScanInit(request);
    }

    public void scanEffectiveInit(Long ucDoctorId, Long ucPatientId, Long doctorId, Long patientId) {
        SunshineScanEffectiveRequest sunshineScanEffectiveRequest = new SunshineScanEffectiveRequest();
        sunshineScanEffectiveRequest.setUcDoctorId(ucDoctorId);
        if (null == ucPatientId) {
            Patient patient = getPatient(patientId);
            ucPatientId =  patient.getUcUserId();
        }

        sunshineScanEffectiveRequest.setUcPatientId(ucPatientId);
        sunshineScanEffectiveRequest.setDoctorSunshineScanCondition(DoctorSunshineScanConditionEnum.REAL_NAME_AUTHENTICATION.getValue());
        sunshineScanEffectiveRequest.setDoctorId(doctorId);
        financeFeignPlus.scanInit(sunshineScanEffectiveRequest);
    }

    /**
     * @param doctor
     * @param patient
     * @param groupId
     * @Description 发送健康档案
     * @Date 2024/5/22
     **/
    private void sendDealHealthInfoMsg(Doctor doctor, Patient patient, Long groupId) {
        log.info("sendDealHealthInfoMsg[]patient:{} doctor:{} groupId:{}", patient, doctor, groupId);
        if (Objects.isNull(doctor) || Objects.isNull(patient) || Objects.isNull(groupId)) {
            log.error("sendDealHealthInfoMsg[]isNull[]patient:{} doctor:{} groupId:{}", patient, doctor, groupId);
            return;
        }
        Long ucDoctorId = doctor.getUcUserId();
        Long ucPatientId = patient.getUcUserId();
        log.info("sendDealHealthInfoMsg[]ucPatientId:{} ucDoctorId:{} groupId:{}", ucPatientId, ucDoctorId, groupId);
        UserInfo user = new UserInfo();
        user.setOpenId(patient.getOpenId());
        DrPatientBindDTO drPatientBindDTO = new DrPatientBindDTO();
        drPatientBindDTO.setUcDoctorId(ucDoctorId);
        drPatientBindDTO.setDoctorName(doctor.getName());
        log.info("sendDealHealthInfoMsg[]dealHealthInfoMsg[]user:{} drPatientBindDTO:{} agencyId:{} ucPatientId:{} groupId:{}", user, drPatientBindDTO, patient.getAgencyId(), ucPatientId, groupId);
//        dealHealthInfoMsg(user, drPatientBindDTO, patient.getAgencyId(), ucPatientId, groupId);
        //补充诊疗记录AI场景注册
        createAiScene(ucDoctorId, ucPatientId);

    }

    private void createAiScene(Long ucDoctorId, Long ucPatientId) {
        if (null == ucPatientId || null == ucDoctorId) {
            return;
        }

        String key = PatientCacheUtil.getAiAgentSupplementMedicalRecordKey(AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getName(), ucPatientId.toString(), ucDoctorId.toString());
        Long result = RedisUtil.valueOps().setNx(key, "1");
        if (Objects.isNull(result)) {
            log.info("Ai补充诊疗记录-当日已创建:{}", JSONObject.toJSONString(key));
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowMidnight = now.plusDays(1).toLocalDate().atStartOfDay();
        int secondsToMidnight = (int) Duration.between(now, tomorrowMidnight).getSeconds();
        //设置缓存失效时间  当天
        RedisUtil.keyOps().expire(key, secondsToMidnight);
        try {
            PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
            preWaitBuyAiAgentServiceMqMsg.setUcPatientId(ucPatientId);
            preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(ucDoctorId);
            preWaitBuyAiAgentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getName());
            recomFeignPlus.saveAiAgentAndMsgSendCommonService(preWaitBuyAiAgentServiceMqMsg);

        } catch (Exception e) {
            log.error("Ai补充诊疗记录-创建失败：{}", JSONObject.toJSONString(e));
        }

    }

    @Override
    public void dealHealthInfoMsg(UserInfo user, DrPatientBindDTO drPatientBindDTO, Integer agencyId, Long ucUserId, Long groupId) {
        //扫码绑定医生3小时后，未补充诊疗记录或开方，推送卡片
        log.info("扫码绑定医生3小时后，未补充诊疗记录或开方，推送user:{} drPatientBindDTO:{} agencyId:{} ucUserId:{} groupId:{}", user, drPatientBindDTO, agencyId, ucUserId, groupId);
        if (null != drPatientBindDTO) {
            TextMessageDTO textMessageDTO = new TextMessageDTO();
            textMessageDTO.setTouser(user.getOpenId());
            TextDetailMessageDTO textDetailMessageDTO = new TextDetailMessageDTO();
            textDetailMessageDTO.setContent(weChatMessageProperties.getUploadOfflineEmrTextMsg());
            textMessageDTO.setText(textDetailMessageDTO);
            textMessageDTO.setLinkMsg(weChatMessageProperties.getUploadOfflineEmrLinkMsg());
            if (Objects.isNull(groupId) || groupId == 0L) {
                CommonResponse<PatientGroupChatIdDTO> patientGroupChatIdByGroupType = imServiceApi.getPatientGroupChatIdByGroupType(ucUserId, drPatientBindDTO.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                log.info("bs-patient[]dealHealthInfoMsg[]group:{}", patientGroupChatIdByGroupType);
                if (!patientGroupChatIdByGroupType.isSuccess() || Objects.isNull(patientGroupChatIdByGroupType.getData().getGroupId())) {
                    log.error("bs-patient[]dealHealthInfoMsg[]groupId is null");
                    return;
                }
                groupId = Long.valueOf(patientGroupChatIdByGroupType.getData().getGroupId());
            }
            String page = "/pages/home/groupChatRoom/groupChatRoom?myChatName=%s&chatTitle=%s&groupId=%s&fromWechat=1&addRecords=1";
            textMessageDTO.setPagePath(String.format(page, "p" + ucUserId, drPatientBindDTO.getDoctorName() + "医生的助手", groupId));
            log.info("发送上传门诊病历的卡片wechatTextMessage：{}", textMessageDTO);

            WechatTextMessage wechatTextMessage = new WechatTextMessage();
            wechatTextMessage.setMessage(textMessageDTO);
            wechatTextMessage.setAgencyId(agencyId);
            wechatTextMessage.setUcDoctorId(drPatientBindDTO.getUcDoctorId());
            wechatTextMessage.setUcPatientId(ucUserId);
            wechatTextMessage.setBusinessTime(new Date());
            mqMessageHandler.sendSelfDefineDelayMsg(weChatMessageProperties.getHealthInfoDelayTopic(), "", weChatMessageProperties.getHealthInfoDelaySeconds(), wechatTextMessage);
        }
    }

    @Override
    public void recordEffectiveScanCash(String unionId) {
        String effectiveScanKey = PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN + unionId;
        RedisUtil.valueOps().set(effectiveScanKey, PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN_VALUE, PatientCacheUtil.getEffectiveScanDurarion());
        log.info("新用户ucUserId设置扫码缓存:{}",unionId);
    }

    @Override
    public void sendPatientofficialAccountMessage(Long ucDoctorId, Long ucPatientId,String reserveDate,Long reserveId) {
        log.info("bs-patient[]sendPatientofficialAccountMessage[]ucDoctorId:{} ucPatientId:{} reserveDate{}", ucDoctorId, ucPatientId,reserveDate);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)  || StringUtils.isEmpty(reserveDate)) {
            return;
        }
        //获取患者信息
        Patient patient = this.patientDao.getPatientByUcUserId(ucPatientId);
        log.info("bs-patient[]sendPatientofficialAccountMessage[]获取患者信息:{}", patient);
        if (Objects.isNull(patient)) {
            return;
        }
        //获取医生信息
        Doctor doctor = doctorDao.getDoctorUserCenter(ucDoctorId);
        log.info("bs-patient[]sendPatientofficialAccountMessage[]获取医生信息:{}", doctor);
        if (Objects.isNull(doctor)) {
            return;
        }
        String doctorName = Optional.of(doctor).map(Doctor::getName).orElse(CharSequenceUtil.EMPTY);
        String reserveDateDay = cn.hutool.core.date.DateUtil.formatDate(cn.hutool.core.date.DateUtil.parse(reserveDate)) + " " + WEEK[cn.hutool.core.date.DateUtil.dayOfWeek(cn.hutool.core.date.DateUtil.parse(reserveDate)) -1];
        DoctorAdviceReminderCase doctorAdviceReminderCase = DoctorAdviceReminderCase.builder()
                .doctorName(doctorName).content(String.format(medicalAdviceContent,reserveDateDay)).build();
        doctorAdviceReminderCase.setOpenId(patient.getOpenId());
        String pagePath = String.format(pendingMedicalPath,reserveId);
        log.info("bs-patient[]sendPatientofficialAccountMessage[]doctorAdviceReminderCase:{},appID:{}", JSON.toJSONString(doctorAdviceReminderCase),weChatMessageProperties.getMiniProgramAppId());
        templateNoticeService.miniTemplate(patient.getAgencyId(), doctorAdviceReminderCase, weChatMessageProperties.getMiniProgramAppId(), pagePath);
    }

    @Override
    public PatientRealnameCheckVO realnameValidationCheck() {
        Patient patient = patientDao.getPatientByUcUserId(UserUtil.getUserId());
        if (Objects.isNull(patient)) {
            return new PatientRealnameCheckVO(Boolean.FALSE);
        }

        if (YesNoEnum.isYes(patient.getStatus())) {
            return new PatientRealnameCheckVO(Boolean.TRUE);
        }
        return new PatientRealnameCheckVO(Boolean.FALSE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consultDoctorTeam(ConsultDoctorTeamDTO request) {
        Assert.notNull(request.getDoctorTeamId(), "团队id不能为空");
        Long userId = UserUtil.getUserId();
        Patient patient = patientDao.getPatientByUcUserId(userId);

        String key = RedisKeyGenerator.genPatientConsultRecommendDoctorLock(userId);

        String value = RedisUtil.valueOps().getString(key);
        if (Objects.nonNull(value)) {
            log.info("同时咨询医生团队:{}", key);
            return;
        }
        try {
            RedisUtil.valueOps().set(key, "1", 2);
            // 查询团队信息
            DoctorTeamDetailResponse teamByTeamId = doctorFeignClientPlus.getTeamByTeamId(request.getDoctorTeamId());
            if (Objects.isNull(teamByTeamId) || YesNoEnum.YES.getValue().equals(teamByTeamId.getDismissFlag())) {
                throw new BusinessException(ExceptionCodes.FAILED, "团队成员不存在或已解散");
            }
            // 校验医生团队成员
            List<Long> ucDoctorIds = checkDoctorTeam(request.getDoctorTeamId(), teamByTeamId.getUcTeamLeaderId());
            ActivityManageInfoResponse project = userFeignClientPlus.getByCode(request.getProjectCode());
            // 初始化doctor_team_patient_info 医生团队绑定患者记录表
            Long infoId = initDoctorTeamPatientInfo(patient, teamByTeamId, ucDoctorIds, project.getProjectId());
            if (Objects.isNull(infoId)) {
                throw new BusinessException(ExceptionCodes.FAILED, "已有绑定，请勿重复绑定");
            }
            // 生成医生代办
            BacklogMqMsg backlogMqMsg = this.buildBacklogMqMsg(patient, infoId, teamByTeamId, ucDoctorIds);
            backlogMqMsg.setRemark(request.getProjectCode());
            mqMessageHandler.sendMsg(backlogDoctorTeamConsultTopic, backlogDoctorTeamConsultTag, backlogMqMsg);

            // 处理生成患者通知
            patientNoticeRecordHandler.patientNoticeRecordTeamToAccept(userId, infoId, teamByTeamId, project);
        } finally {
            RedisUtil.keyOps().delete(key);
        }
    }

    @Override
    public Map<String, Boolean> canSendSupplementMedicalRecordWorkOrderOrNot(List<SendWorkOrderRequest> sendWorkOrderRequest) {
        log.info("canSendSupplementMedicalRecordWorkOrderOrNot, param:{}", CharSequenceUtil.maxLength(JSON.toJSONString(sendWorkOrderRequest), 2000));
        List<List<SendWorkOrderRequest>> partition = ListUtil.partition(sendWorkOrderRequest, bdReserveWorkerOrderPartition);
        Map<String, Boolean> result = Maps.newHashMap();
        List<CompletableFuture<Map<String, Boolean>>> tasks = Lists.newArrayList();
        partition.forEach(brick -> {
            CompletableFuture<Map<String, Boolean>> sendWorkOrderFuture = CompletableFuture.supplyAsync(() -> {
                Map<String, Boolean> subResult = Maps.newHashMap();
                brick.forEach(y -> subResult.put(String.format("%s-%s", y.getUcPatientId(), y.getUcDoctorId()),  canSendSupplementMedicalRecordWorkOrderOrNot(y.getUcPatientId(), y.getUcDoctorId(), y.getDateInterval())));
                return subResult;
            });
            tasks.add(sendWorkOrderFuture);
        });

        tasks.forEach(task -> result.putAll(task.join()));
        log.info("canSendSupplementMedicalRecordWorkOrderOrNot, result:{}", CharSequenceUtil.maxLength(JSON.toJSONString(result), 2000));
        return result;
    }

    private List<Long> checkDoctorTeam(Long doctorTeamId, Long ucTeamLeaderId) {
        // 查询团队信息
        List<DoctorTeamMemberResponse> doctorTeamResponses = doctorFeignClientPlus.listTeamMemberByTeamId(doctorTeamId);
        if (CollUtil.isEmpty(doctorTeamResponses)) {
            throw new BusinessException(ExceptionCodes.FAILED, "团队内暂无团员");
        }
        // 将团员添加到团成员中
        DoctorTeamMemberResponse doctorTeamMemberResponse = new DoctorTeamMemberResponse();
        doctorTeamMemberResponse.setMemberType(UserTypeEnum.DOCTOR.getValue());
        doctorTeamMemberResponse.setGroupRole(DoctorTeamRoleEnum.LEADER.getCode());
        doctorTeamMemberResponse.setUcMemberId(ucTeamLeaderId);
        doctorTeamMemberResponse.setExitFlag(YesNoEnum.NO.getValue());
        doctorTeamResponses.add(doctorTeamMemberResponse);
        // 过滤不能接单的人（过滤：除医生以外的角色+配置的团队内不能接单的角色（目前是指导员 和 管理员））
        List<Long> ucDoctorIds = doctorTeamResponses.stream()
                .filter(i -> YesNoEnum.NO.getValue().equals(i.getExitFlag()))
                .filter(i -> canConsultAccountType.contains(i.getMemberType()))
                .filter(i -> canConsultGroupRole.contains(i.getGroupRole()))
                .map(DoctorTeamMemberResponse::getUcMemberId)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(ucDoctorIds)) {
            throw new BusinessException(ExceptionCodes.FAILED, "暂无可接单的医生");
        }
        return ucDoctorIds;
    }


    private Long initDoctorTeamPatientInfo(Patient patient, DoctorTeamDetailResponse teamByTeamId, List<Long> ucDoctorIds, Long projectId) {
        // 初始化doctor_team_patient_info 医生团队绑定患者记录表
        DoctorTeamPatientInfoDTO dto = new DoctorTeamPatientInfoDTO();
        dto.setUcPatientId(patient.getUcUserId());
        dto.setProjectId(projectId);
        dto.setBindDoctorTeamId(teamByTeamId.getId());
        dto.setDoctorTeamName(teamByTeamId.getTeamLeaderName());
        dto.setBindType(AccountTypeEnum.DOCTOR_TEAM.getValue());
        String ucDoctorIdsStr = ucDoctorIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        dto.setCompeteDoctorIds(ucDoctorIdsStr);
        return userFeignClientPlus.initDoctorTeamPatientInfo(dto);
    }

    private BacklogMqMsg buildBacklogMqMsg(Patient patient,Long infoId,DoctorTeamDetailResponse teamByTeamId,List<Long> ucDoctorIds) {
        String patientName = patient.getName() != null ? patient.getName() : (patient.getNickName() != null ? patient.getNickName() : "患者" + patient.getUcUserId());
        return new BacklogMqMsg()
                .setUcOwnerIds(ucDoctorIds)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.DOCTOR_TEAM_CONSULT.getValue())
                .setBacklogOperation(BacklogOperationEnum.DOCTOR_TEAM_CONSULT_GENERATE.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getValue())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getDesc())
                .setBacklogContent(String.format(BacklogConstant.BACKLOG_CONTENT_DOCTOR_TEAM_CONSULT, patientName, teamByTeamId.getTeamName()))
                .setBacklogContent(buildBacklogContent(teamByTeamId, patientName))
                .setBusinessId(infoId)
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(patient.getUcUserId())
                .setExpiredTime(DateUtils.addHours(new Date(), backlogExpiredTimeHours))
                .setRemindTime(new Date())
                .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                .setCreatedBy(patient.getUcUserId())
                .setChangedBy(patient.getUcUserId());
    }

    private String buildBacklogContent(DoctorTeamDetailResponse teamByTeamId, String patientName) {
        if (patientName.startsWith("患者")) {
            patientName = patientName.replace("患者", "");
        }
        return String.format(BacklogConstant.BACKLOG_CONTENT_DOCTOR_TEAM_CONSULT, patientName, teamByTeamId.getTeamName());
    }

    @Override
    public Boolean checkPatientBindDoctor(Long ucDoctorId) {
        return patientPersonDoctorDao.existPatientDoctorRelation(UserUtil.getUserId(), ucDoctorId);
    }

    private Integer getBindType(Integer bindSource){
        Integer bindType = SCAN_BIND;
        if(Objects.nonNull(bindSource)  && !Objects.equals(bindSource, UcUserSourceEnum.UNKNOWN.getValue())
            && UcUserSourceEnum.isCooperative(bindSource)){
            bindType = THIRD_PARTY_BIND;
        }
        return bindType;
    }


    private Boolean patientAndDoctorCheck(Patient patient, Doctor doctor, Long doctorId){

        //患者账号校验
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("【医患绑定】，患者账号被禁用 patientId:{}, doctorId:{}", patient.getId(), doctorId);
            return Boolean.FALSE;
        }
        // 医生信息校验
        if (doctor == null || doctor.getId() == null) {
            LOGGER.error("【医患绑定】该医生不存在 patientId {}, doctorId {}", patient.getId(), doctorId);
            return Boolean.FALSE;
        }
        // 医生账号被禁用
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("【医患绑定】医生账号被禁用 : patientId {}, doctorId {}", patient.getId(), doctor.getId());
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 存在返回 True
     * 不存在返回 False
     * @param patientId
     * @param doctorId
     * @return
     */
    public Boolean checkPatientAndDoctorExist(Long patientId, Long doctorId){
        PatientPersonDoctor patientPersonDoctor = this.patientPersonDoctorDao.get(new PatientPersonDoctorPK(patientId, doctorId));
        if (Objects.isNull(patientPersonDoctor)){
            return Boolean.FALSE;
        }
        if (patientPersonDoctor.getRelationFlag() == PatientPersonDoctor.RELATION_FLAG_DELETE) {
            LOGGER.debug("【医患绑定】医患关系已经删除，不可绑定 : patientId {}, doctorId {}", patientId, doctorId);
        } else {
            LOGGER.warn("【医患绑定】已存在医患关系: patientId {}, doctorId {}", patientId, doctorId);
        }
        return Boolean.TRUE;
    }


    /**
     * 注册绑定时获取缓存中的医患来源
     * @return
     */
    private void getBindSourceFromCacheByUnionId(BindDoctorVO bindDoctorVO){
        String userSourceBindKey = UcUserSourceCacheConstants.getUserSourceBindRegisterKey(bindDoctorVO.getUnionId(), bindDoctorVO.getDoctorId());
        BindDoctorVO cache = JSON.parseObject((String) RedisUtil.valueOps().getString(userSourceBindKey), BindDoctorVO.class);
        LOGGER.info("注册时缓存中获取绑定来源 ucPatientId={},doctorId={}, cache={}", bindDoctorVO.getUcUserId(), bindDoctorVO.getDoctorId(), cache);
        RedisUtil.keyOps().delete(userSourceBindKey);
        if (Objects.nonNull(cache)){
            //更新来源
            bindDoctorVO.setBindSource(Objects.nonNull(cache.getBindSource()) ? cache.getBindSource() : UcUserSourceEnum.UNKNOWN.getValue());
            bindDoctorVO.setRemarks(StringUtils.isBlank(cache.getRemarks()) ? StringUtils.EMPTY : cache.getRemarks());
        }

    }


    /**
     * 医患绑定存在中获取来源
     * @param bindDoctorVO
     */
    private void getBindSourceFromCache(BindDoctorVO bindDoctorVO){
        String userSourceBindKey = UcUserSourceCacheConstants.getUserSourceBindKey(bindDoctorVO.getUcUserId(), bindDoctorVO.getDoctorId());
        BindDoctorVO cache = JSON.parseObject((String) RedisUtil.valueOps().getString(userSourceBindKey), BindDoctorVO.class);
        LOGGER.info("缓存中获取绑定来源 ucPatientId={},doctorId={}, cache={}", bindDoctorVO.getUcUserId(), bindDoctorVO.getDoctorId(), cache);
        RedisUtil.keyOps().delete(userSourceBindKey);
        if (Objects.nonNull(cache)){
            //更新来源
            bindDoctorVO.setBindSource(Objects.nonNull(cache.getBindSource()) ? cache.getBindSource() : UcUserSourceEnum.UNKNOWN.getValue());
            bindDoctorVO.setRemarks(StringUtils.isBlank(cache.getRemarks()) ? StringUtils.EMPTY : cache.getRemarks());
        }
    }


    /**
     * 校验绑定来源
     * @param ucPatientId
     * @param doctorId
     * @param ucDoctorId
     * @return 付费且三方合作 返回TRUE，其它情况返回False
     */
    private Boolean checkBindSource(Long patientId,Long ucPatientId, Long doctorId, Long ucDoctorId, BindDoctorVO bindDoctorVO){
        Integer source = bindDoctorVO.getBindSource();
        String remarks = bindDoctorVO.getRemarks();
        if (Objects.isNull(source) || Objects.isNull(remarks)){
            //没有来源时 获取缓存的绑定来源
            getBindSourceFromCache(bindDoctorVO);
        }
        log.info("医患绑定来源的参数为:{}", JSONUtil.toJsonStr(bindDoctorVO));
        if (Objects.nonNull(source)){
            if (UcUserSourceEnum.isCooperative(source) && Objects.nonNull(bindDoctorVO.getConsultType())) {
                //因老的MCN二维码已生成，跳转的是小程序首页，患者无法先付费后绑定，故直接绑定
                if (Objects.equals(UcUserSourceEnum.JIE_LUO_XUAN.getValue(), source)) {
                    LOGGER.warn("【校验绑定来源】MCN扫码无法付费，直接触发绑定doctorId：{}，ucPatientId：{}， source：{}", doctorId, ucPatientId, source);
                    return Boolean.FALSE;
                }
                //查询医生诊费
                List<CureConsultFeeResponse> doctorFees = getDoctorFeeByConsultType(doctorId, ucDoctorId, patientId, ucPatientId, bindDoctorVO.getConsultType(), source);
                //收费情况
                if (CollectionUtils.isNotEmpty(doctorFees) && Objects.nonNull(doctorFees.get(0)) && Objects.nonNull(doctorFees.get(0).getCharge()) && doctorFees.get(0).getCharge() != 0) {
                    //非回调且三方付费情况记录缓存
                    if (!bindDoctorVO.getIsCallbackBind()) {
                        LOGGER.warn("【校验绑定来源】【三方合作医患绑定】医生：{}为付费医生，诊费:{}, 记录绑定来源缓存，待患者付费后处理，本次暂不绑定，patientId:{},source:{}", doctorId, doctorFees.get(0).getCharge(), ucPatientId, source);
                        //更新来源
                        bindDoctorVO.setBindSource(Objects.isNull(bindDoctorVO.getBindSource()) ? UcUserSourceEnum.UNKNOWN.getValue() : bindDoctorVO.getBindSource());
                        String userSourceBindKey = UcUserSourceCacheConstants.getUserSourceBindKey(ucPatientId, doctorId);
                        RedisUtil.valueOps().set(userSourceBindKey
                                , JSON.toJSONString(bindDoctorVO)
                                , WeChatCache.BIND_DOCTOR_CACHE_TIME);
                    }
                    LOGGER.warn("【校验绑定来源】【三方合作医患绑定】医生：{}为付费医生，诊费:{} patientId:{},source:{}", doctorId, doctorFees.get(0).getCharge(), ucPatientId, source);
                    return Boolean.TRUE;
                }
            }
        }
        //更新来源
        bindDoctorVO.setBindSource(Objects.isNull(bindDoctorVO.getBindSource()) ? UcUserSourceEnum.UNKNOWN.getValue() : bindDoctorVO.getBindSource());
        return Boolean.FALSE;
    }

    private List<CureConsultFeeResponse> getDoctorFeeByConsultType(Long doctorId,Long ucDoctorId, Long patientId, Long ucPatientId, Integer consultType,Integer source) {
        CureChargeFeeRequest cureChargeFeeRequest = new CureChargeFeeRequest();
        cureChargeFeeRequest.setUcDoctorId(ucDoctorId);
        cureChargeFeeRequest.setUcPatientId(ucPatientId);
        cureChargeFeeRequest.setConfigStatus(YesNoEnum.YES.getValue());
        //图文
        if (Objects.equals(CureConsultTypeEnum.GRAPHIC_CONSULTATION.getValue(), consultType)) {
            Boolean hasBind = checkPatientAndDoctorExist(patientId, doctorId);
            //查询是否首诊免费
            if (Objects.equals(Boolean.FALSE,hasBind)){
                Result<Boolean> consultChargeGlobalVOResult = cureFeignClient.selectConsultChargeBySource(ucDoctorId, null,source);
                if (Objects.isNull(consultChargeGlobalVOResult)||Objects.isNull(consultChargeGlobalVOResult.getData())||Objects.equals(Boolean.TRUE,consultChargeGlobalVOResult.getData())){
                    log.info("绑定医生首诊免费ucPatientId:{} ucDoctorId:{} consultType:{}", ucPatientId, ucDoctorId, consultType);
                    return new ArrayList<>();
                }
                cureChargeFeeRequest.setServiceType(consultType);
                Result<List<CureConsultFeeResponse>> listResult = cureFeignClient.queryConsultFeeConfigByConsultTypeFindOne(cureChargeFeeRequest);
                if (Objects.isNull(listResult) || CollectionUtils.isEmpty(listResult.getData())) {
                    return new ArrayList<>();
                }
                return listResult.getData();
            }
            //查询全部
            if (Objects.equals(Boolean.TRUE,hasBind)){
                cureChargeFeeRequest.setServiceType(consultType);
                Result<List<CureConsultFeeResponse>> listResult = cureFeignClient.queryConsultFeeConfigByConsultTypeFindOne(cureChargeFeeRequest);
                if (Objects.isNull(listResult) || CollectionUtils.isEmpty(listResult.getData())) {
                    return new ArrayList<>();
                }
                return listResult.getData();
            }
        }

        if (Objects.equals(CureConsultTypeEnum.PHONE_CONSULTATION.getValue(), consultType) || Objects.equals(CureConsultTypeEnum.VIDEO_CONSULTATION.getValue(), consultType)) {
            cureChargeFeeRequest.setServiceType(consultType);
            Result<List<CureConsultFeeResponse>> listResult = cureFeignClient.queryConsultFeeConfigByConsultTypeFindOne(cureChargeFeeRequest);
            if (Objects.isNull(listResult) || CollectionUtils.isEmpty(listResult.getData())) {
                return new ArrayList<>();
            }
            return listResult.getData();
        }
        //不存在情况，返回
        log.info("查询医生诊费情况不存在ucPatientId:{} ucDoctorId:{} consultType:{}", ucPatientId, ucDoctorId, consultType);
        return new ArrayList<>();
    }

    private void assistantInvitationRecord(Patient patient, Doctor doctor) {
        //查询是否存在邀约信息
        Wrapper<InvitationRecordEntity> eq = Wrappers.<InvitationRecordEntity>lambdaQuery()
                .eq(InvitationRecordEntity::getInviteePhone, patient.getPhone())
                .eq(InvitationRecordEntity::getInviteeDoctorId, doctor.getUcUserId())
                .eq(InvitationRecordEntity::getInvitationType, YesNoEnum.NO.getValue());
        List<InvitationRecordEntity> invitationRecordEntities = invitationRecordMapper.selectList(eq);
        if (CollectionUtil.isNotEmpty(invitationRecordEntities)) {
            //更新邀约表,取最近一次
            InvitationRecordEntity invitationRecordEntity = invitationRecordEntities.get(0);
            invitationRecordEntity.setInvitationType(YesNoEnum.YES.getValue());
            invitationRecordEntity.setInviteeId(patient.getUcUserId());
            invitationRecordEntity.setInvitationSuccessTime(new Date());
            invitationRecordEntity.setChangedAt(new Date());
            invitationRecordMapper.updateById(invitationRecordEntity);
        }
    }

    /**
     * 创建 IM 的群聊
     * <p> 抽取的之前的方法 </>
     *
     * @author liuqiuyi
     * @date 2022/4/15 09:30
     */
    private String createImGroupChat(Doctor doctor, Patient patient, Boolean firstBindFlag, Integer bindSource,boolean shouldPushSurvey) throws BusinessException {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();

        // 如果不是第一次绑定,获取之前的 IM 群聊 id
        if (Objects.equals(Boolean.FALSE, firstBindFlag)) {
            CommonResponse<String> commonResponse = imServiceApi.getGroupIdByOwnerAndPatientId(doctor.getUcUserId(), patient.getUcUserId());
            if (Objects.nonNull(commonResponse) && commonResponse.isSuccess()) {
                return commonResponse.getData();
            } else {
                LOGGER.error("【医患绑定】医患关系已经绑定,但是未找到之前的 IM 群聊 id,参数为:{},{},请求结果为:{}", doctor.getUcUserId(), patient.getUcUserId(), JSON.toJSONString(commonResponse));
                return null;
            }
        }

        //接入环信创建群聊  【小程序】
        CreateGroupDTO createGroupDTO = new CreateGroupDTO();

        List<GroupMemberDTO> groupMemberDTOS = new ArrayList<>();

        //Patient、doctor 实体中已包含 ucUserId
        GroupMemberDTO doctorGroupMemberDTO = new GroupMemberDTO();
        GroupMemberDTO patientGroupMemberDTO = new GroupMemberDTO();

        //获取医生头像
        String doctorHeadUrl;
        if (Doctor.AUTH_STATUS_SUCCESS == doctor.getStatus()) {
            doctorHeadUrl = ImgUtil.getDoctorPhoto(doctor.getHeadUrl());
        } else {
            doctorHeadUrl = ImgUtil.getDoctorPhoto("");
        }

        doctorGroupMemberDTO.setUserId(doctor.getUcUserId());
        doctorGroupMemberDTO.setHeadUrl(doctorHeadUrl);
        doctorGroupMemberDTO.setIdentityType(GroupMemberContant.DOCTOR);
        doctorGroupMemberDTO.setUsername(doctor.getName());

        patientGroupMemberDTO.setUserId(patient.getUcUserId());
        patientGroupMemberDTO.setHeadUrl(patient.getHeadUrl());
        patientGroupMemberDTO.setIdentityType(GroupMemberContant.PATIENT);
        //新扫码patient无真实姓名，取nickname，认证后更新环信名称
        String emPatientName = !StringUtils.isEmpty(patient.getName()) ? patient.getName()
                : (!StringUtils.isEmpty(patient.getNickName()) ? patient.getNickName() : "患者");
        patientGroupMemberDTO.setUsername(emPatientName);

        //医生信息不用加入groupMemberDTOS
//        groupMemberDTOS.add(doctorGroupMemberDTO);
        groupMemberDTOS.add(patientGroupMemberDTO);

        //医生是否授权医助
        Integer authorizeStatus = doctor.getAuthorizeStatus();
        //授权
        if (authorizeStatus == 1) {
            //获取医助信息
            BsUserInfoVO bsUserInfoVO = innerMapper.selectAuthorizeAssistantInfoByUserCenter(doctorId);
            //医助空值判断
            if (bsUserInfoVO != null && bsUserInfoVO.getUcUserId() != null) {
                GroupMemberDTO businessGroupMemberDTO = new GroupMemberDTO();
                businessGroupMemberDTO.setUserId(bsUserInfoVO.getUcUserId());
                businessGroupMemberDTO.setIdentityType(GroupMemberContant.ASSISTANT);
                businessGroupMemberDTO.setUsername(bsUserInfoVO.getMName());
                groupMemberDTOS.add(businessGroupMemberDTO);
                LOGGER.info("【医患绑定】医助信息：ucUserId：{}, userName：{}, id:{}", bsUserInfoVO.getUcUserId(), bsUserInfoVO.getMName(), bsUserInfoVO.getMId());
            }
        }
        String patientName = StringUtils.isNotEmpty(patient.getName()) ? patient.getName() : patient.getNickName();
        //群主为医生
        createGroupDTO.setOwnerInfo(doctorGroupMemberDTO);
        createGroupDTO.setOwner(doctor.getUcUserId());
        createGroupDTO.setGroupMembers(groupMemberDTOS);
        createGroupDTO.setGroupName(doctor.getName() + "-" + patientName);
        createGroupDTO.setDescription(doctor.getName() + "-" + patientName + "的医患群聊");

        if (ObjectUtil.isNotNull(bindSource) && (ObjectUtil.equals(bindSource, UcUserSourceEnum.RECOMMEND_DOCTOR.getValue())
                || ObjectUtil.equals(bindSource, UcUserSourceEnum.FIND_DOCTOR.getValue()))) {
            createGroupDTO.setSendMsgType(MsgTypeEnum.BIND_RECOMMEND_DOCTOR.getBusinessType());
        }
        LOGGER.info("【医患绑定】调用IM创建群组:patientUcUserId:{}, doctorUcUserId:{}", patient.getUcUserId(), doctor.getUcUserId());
        CommonResponse<CreateGroupVO> commonResponse = imServiceApi.createPublicGroup(createGroupDTO);
        LOGGER.info("【医患绑定】调用IM创建群组返回结果:patientUcUserId:{}, doctorUcUserId:{}, im 返回结果code：{}, im 返回结果msg：{}", patient.getUcUserId(), doctor.getUcUserId(), commonResponse.getCode(), commonResponse.getMsg());
        if (!commonResponse.isSuccess()) {
            throw new BusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR, "创建环信群聊失败");
        }
        // 医生端推送通知
        NoticeUtil.newPatientNotice(doctorId, patientId);

        // 若医生配置了量表，患者初诊时推送量表
        if (shouldPushSurvey) {
            checkDoctorSurveyAndPush(doctor, commonResponse.getData().getGroupId());
        }
        // 医生辅助加入多方群聊
        ThreadPoolUtil.execute(() -> doctorHelperJoinGroup(doctor.getUcUserId(), commonResponse.getData().getGroupId()));

        return Optional.ofNullable(commonResponse.getData()).map(CreateGroupVO::getGroupId).orElse(null);
    }

    private void doctorHelperJoinGroup(Long ucDoctorId, String groupId){
        log.info("患者绑定医生，辅助医生进入群聊,ucDoctorId:{},groupId:{}", ucDoctorId, groupId);
        if(ObjectUtil.hasEmpty(ucDoctorId, groupId)){
            return;
        }
        try {
            Result<List<DoctorHelperInfoVO>> result = doctorHelperFacade.queryHelperInfoByUcDoctorId(ucDoctorId);
            if(result.isSuccess() && ArrayUtil.isNotEmpty(result.getData())){
                List<DoctorHelperInfoVO> helperInfoList = result.getData();
                for (DoctorHelperInfoVO helperInfoVO : helperInfoList) {
                    DaJoinGroupDTO joinGroupDTO = new DaJoinGroupDTO();
                    joinGroupDTO.setGroupId(groupId);
                    joinGroupDTO.setUcUserId(helperInfoVO.getUcUserId());
                    joinGroupDTO.setUsername(helperInfoVO.getRealName());
                    joinGroupDTO.setHeadUrl("");
                    joinGroupDTO.setRoleType(UserTypeEnum.DOCTOR_HELPER.getValue());
                    // 辅助账号加入医患群聊
                    CommonResponse<WorkOrderGroupInfoVO> joinResponse = imServiceApi.joinAndGetMemberInfo(joinGroupDTO);
                    if (joinResponse.isSuccess()) {
                        log.info("患者绑定医生，辅助账号加入群聊成功, groupId: {}, helperUcId: {}", groupId, helperInfoVO.getUcUserId());
                    }
                }
            }
        } catch (Exception e){
            log.error("患者绑定医生，辅助加入群聊失败，msg:{}", e.getMessage());
        }
    }

    private void checkDoctorSurveyAndPush(Doctor doctor, String groupId) {
        try {
            List<DoctorSurveyVO> list = doctorFeignClientPlus.getDoctorSurveyListByDoctorId(doctor.getId());
            if (CollUtil.isNotEmpty(list)) {
                DoctorRelationSurveyMessage message = new DoctorRelationSurveyMessage();
                List<DoctorRelationSurveyIllInfoDTO> illInfoList = new ArrayList<>();
                list.forEach(vo -> {
                    DoctorRelationSurveyIllInfoDTO illInfo = new DoctorRelationSurveyIllInfoDTO();
                    BeanUtils.copyProperties(vo, illInfo);
                    illInfoList.add(illInfo);
                });
                String itemString = JSONArray.parseArray(JSON.toJSONString(illInfoList)).toString();
                message.setIllInfoListStr(itemString);
                CustomMessageDTO customMessageDTO = new CustomMessageDTO();
                //发送人员
                customMessageDTO.setFrom(String.valueOf(doctor.getUcUserId()));
                customMessageDTO.setFromType(UserTypeEnum.DOCTOR);
                customMessageDTO.setTo(groupId);
                //待发送数据
                Map map = JSON.parseObject(JSON.toJSONString(message), Map.class);
                customMessageDTO.setData(map);
                customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                customMessageDTO.setMsgType(MsgTypeEnum.DOCTOR_RELATION_SURVEY.getBusinessType());
                imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
            }
        } catch (Exception e) {
            log.error("患者初诊，医生发送配置量表失败，参数信息为：{}，群组id为{}", doctor, groupId, e);
        }
    }

    /**
     * 医患绑定消息发送
     */
    private void sendMessage(Doctor doctor, Patient patient, String openId) {
        // 设置医院名称
        String hospitalName;
        if ((doctor.getHospitalId() != null) && (0 != doctor.getHospitalId())) {
            hospitalName = this.doctorDao.getHospitalName(doctor.getHospitalId());
        } else {
            hospitalName = doctor.getHospitalName();
        }

        // 线上医院统一使用互联网医院通用名 施强健康
        hospitalName = ConfigUtil.getString("common.online.hospital.title");

        // 医生所在科室
        Integer departmentId = doctor.getDepartmentId();
        if (departmentId != null && departmentId != 0) {
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(departmentId);
            if (departmentVO != null) {
                // 设置患者科室
                hospitalName += departmentVO.getName();
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(departmentId);
                if (department != null) {
                    // 设置患者科室
                    hospitalName += department.getName();
                }
            }
        } else {
            hospitalName += doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment();
        }

        String format;

        if (Patient.REAL_STATUS_UNAUDIT == patient.getStatus()) {
            format = String.format(ConfigKeyUtil.getString("wachat.follow.info.message"), hospitalName, doctor.getName()) + webAuthorizeApiService
                    .getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigKeyUtil.getString("wechat.redirect.common.url"),
                            PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(), ConfigKeyUtil.getString("wachat.redirect.info"));
        } else {
            format = String.format(ConfigKeyUtil.getString("wachat.concerned.message"), hospitalName, doctor.getName());
        }

        // 发送
        customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, format);

        // 设置当前咨询医生
        patientDoctorService.startChat(patient, doctor, false);
    }


    @Override
    public void sendAuthenticationMessage(Doctor doctor, Integer agencyId, String openId){
    }

    public void sendDoctorPage(Doctor doctor, Integer agencyId, String openId){
    }


    /**
     * 新注册用户发送认证链接、小程序链接
     * @param doctorId
     * @param agencyId
     * @param openId
     */
    @Override
    public void sendNewMessageByUserCenter(Long doctorId, Integer agencyId, String openId){
        LOGGER.info("新注册用户发送链接doctorId：{}", doctorId);
        Doctor doctor = doctorDao.getDoctorById(doctorId);
        if (Objects.nonNull(doctorId) && doctorId != 0L){
            sendAuthenticationMessage(doctor, agencyId, openId);
        }
        String format = "在当前对话框发送消息医生无法收到！需要进入医生工作室咨询医生~ \n";
        String index = ConfigKeyUtil.getString("wachat.miniprogram.path.index");
        String doctorList = ConfigKeyUtil.getString("wachat.miniprogram.path.doctorList");
        String cart = ConfigKeyUtil.getString("wachat.miniprogram.path.cart");
        String order = ConfigKeyUtil.getString("wachat.miniprogram.path.order");
        String fivePoint = "";
        if (CharSequenceUtil.isNotBlank(replyNumberFive)) {
            fivePoint = "\n\n" + replyNumberFive;
        }
        String msg = "1. 医生诊室入口：\n" +
                "点击【"+ index +"】\n" +
                "\n" +
                "2.如何找到医生？\n" +
                "点击【"+ doctorList +"】找到您绑定的医生\n" +
                "\n" +
                "3.如何快速购药？\n" +
                "点击【"+ cart +"】医生为您开具的处方在购物车等待被购买\n" +
                "\n" +
                "4.如何快速查看订单？\n" +
                "点击底部个人中心找到【"+ order +"】快速查看" +
                fivePoint;
        // 发送
        LOGGER.info("发送微信消息：content：{}", format + msg);
        customMsgApiService.sendSystemMsg(agencyId, openId, format + msg);

        //增加图片推送
        String mediaId = mediaIdMap.get(agencyId);
        if (CharSequenceUtil.isNotBlank(mediaId)) {
            ImageMsgParam imageMsgParam = new ImageMsgParam(openId, mediaId);
            log.info("公众号被动消息回复图片：{}", imageMsgParam);
            customMsgApiService.sendCustomMsg(agencyId, imageMsgParam);
        } else {
            log.info("mediaId未配置，agencyId:{}", agencyId);
        }
    }

    /**
     * 医患绑定消息发送
     */
    @Override
    public void sendMessageByUserCenter(Long ucPatientId, Integer agencyId, String openId, String content) {
        customMsgApiService.sendSystemMsgByNavigationWords(ucPatientId, agencyId, openId, content);
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    @Override
    public void wechatRegisterHandler(Long ucUserId) throws BusinessException{
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(ucUserId);
        if (Objects.isNull(latestPatient)){
            LOGGER.error("用户中心患者注册 根据ucUserId 获取 patientId为空！！！ ucUserId:{}", ucUserId);
            return;
        }
        Patient patient = patientDao.getPatient(latestPatient.getPatientId());
        if (Objects.isNull(patient) || StringUtils.isEmpty(patient.getUnionId())){
            LOGGER.error("用户中心患者注册 patient 信息异常！！！ ucUserId:{}", ucUserId);
            return;
        }
        //更新openId信息、用户中心微信openId
        saveRegisterInfoByUserCenter(patient);
        // 生成【实名认证】患者待办
        patientBacklogHandler.sendCreateRealNameAuthenticationBacklogMq(patient.getUcUserId());
        String scene = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + patient.getUnionId());
        String openId = RedisUtil.valueOps().getString(PatientCacheUtil.PATIENT_REGISTER_OPEN_ID + patient.getUnionId());
        String effectiveScan = RedisUtil.valueOps().getString(PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN + patient.getUnionId());
        LOGGER.info("用户中心患者注册绑定，获取缓存信息 ucUserId:{}, scene:{}, openId:{}, effectiveScan:{}", ucUserId, scene, openId, effectiveScan);
        if (Objects.isNull(scene)){
            LOGGER.error("缓存获取医生id为空，退出绑定，ucUserId：{}", ucUserId);
            return;
        }

        if(Objects.isNull(openId)){
            LOGGER.warn("缓存获取openId为空，【此患者为 MCN 注册】，继续绑定，ucUserId：{}", ucUserId);
        }
        BindDoctorVO bindDoctorVO = parseScene(scene);

        if (Objects.equals(effectiveScan, PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN_VALUE)) {
            LOGGER.info("缓存获取初次扫码患者，继续绑定处理有效扫码信息，ucUserId：{}", ucUserId);
            bindDoctorVO.setIsScanCallbackFlag(Boolean.TRUE);
        }

        // 绑定医生
        if (Objects.nonNull(bindDoctorVO)) {
            //缓存获取来源
            bindDoctorVO.setOpenId(openId);
            bindDoctorVO.setPatient(patient);
            bindDoctorVO.setPatientId(patient.getId());
            bindDoctorVO.setUnionId(patient.getUnionId());
            getBindSourceFromCacheByUnionId(bindDoctorVO);
            this.bindPatientDoctor(bindDoctorVO);
        }
        RedisUtil.keyOps().delete(PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + patient.getUnionId());
        RedisUtil.keyOps().delete(PatientCacheUtil.PATIENT_REGISTER_OPEN_ID + patient.getUnionId());
        RedisUtil.keyOps().delete(PatientCacheUtil.PATIENT_REGISTER_AGENCY_ID + patient.getUnionId());
        RedisUtil.keyOps().delete(PatientCacheUtil.NEW_PATIENT_EFFECTIVE_SCAN + patient.getUnionId());

        newUserBindDrTeam(patient.getUnionId(), ucUserId);
    }

    public void newUserBindDrTeam(String unionId, Long ucPatientId) {
        try {
            Long teamId = drTeamPatientCacheManager.getDrTeamNewUserCache(unionId);
            if (null != teamId) {
                doctorFeignClientPlus.patientJoinDoctorTeam(ucPatientId, teamId);
            }
        } catch (Exception e) {
            log.error("患者绑定医生团队异常", e);
            return;
        }
        drTeamPatientCacheManager.delDrTeamNewUserCache(unionId);
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    @Override
    public void registerHandler(Long userId, int registerType) throws BusinessException {
        switch (registerType) {
            case RegisterConstant.REGISTER_TYPE_WECHAT:
                wechatRegisterHandler(userId);
                break;
            case RegisterConstant.REGISTER_TYPE_ALIPAY:
                aliPayRegisterHandler(userId);
                break;
            default:
                log.error("用户中心患者注册/inner/patient/register-patient-new 参数错误，当前暂不支持该类型 registerType={}", registerType);
                throw new BusinessException(ExceptionCodes.INVALID_REGISTER_TYPE, "参数异常，不支持该注册类型");
        }
    }

    private void aliPayRegisterHandler(Long ucUserId) throws BusinessException {
        log.info("aliPayRegisterHandler 支付宝注册流程开始，暂时不需要处理绑定关系, 只校验即可， ucUserId={}", ucUserId);
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(ucUserId);
        if (Objects.isNull(latestPatient)){
            LOGGER.error("aliPayRegisterHandler 用户中心患者注册 根据ucUserId 获取 patientId为空！！！ ucUserId:{}", ucUserId);
            throw new BusinessException(ExceptionCodes.REGISTER_ERROR, "注册异常, patient表数据异常");
        }
        Patient patient = patientDao.getPatient(latestPatient.getPatientId());
        if (Objects.isNull(patient)){
            LOGGER.error("aliPayRegisterHandler用户中心患者注册 patient 信息异常！！！ patientId={}", latestPatient.getPatientId());
            throw new BusinessException(ExceptionCodes.REGISTER_ERROR, "注册异常, patient表数据异常");
        }
    }


    private static final String SOURCE_REPLACE = "-";

    private BindDoctorVO parseScene(String scene){
        BindDoctorVO bindDoctorVO = new BindDoctorVO();
        LOGGER.info("解析二维码参数：{}", scene);
        if (StringUtils.isBlank(scene)){
            LOGGER.info("解析二维码参数为空无需处理");
            return null;
        }
        if (scene.startsWith("qrscene_")){
            scene = scene.replace("qrscene_", "");
        }
        if (scene.contains(PaQrCodeEnum.INVITE.getValue())){
            String doctorIdAndSource = scene.replace(PaQrCodeEnum.INVITE.getValue(), "");
            //无绑定来源
            if (!doctorIdAndSource.contains(SOURCE_REPLACE)){
                bindDoctorVO.setDoctorId(Long.valueOf(doctorIdAndSource));
                //取医生
                bindDoctorVO.setBindSource(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue());
                return bindDoctorVO;
            }
            //有绑定来源 解析 invite_1001099-3  invite_doctorId_bindSource
            int index = doctorIdAndSource.indexOf(SOURCE_REPLACE);
            bindDoctorVO.setDoctorId(Long.valueOf(doctorIdAndSource.substring(0, index)));
            bindDoctorVO.setBindSource(Integer.valueOf(doctorIdAndSource.substring(index + 1)));
            return bindDoctorVO;
        }
        LOGGER.error("二维码参数异常：{}", scene);
        return null;
    }


    @Override
    public String getPatientHeadUrlById(Long ucUserId) {
        String tongLuHeadUrlByUcUserId = patientDao.getTongLuHeadUrlByUcUserId(ucUserId);
        if (tongLuHeadUrlByUcUserId != null){
            return tongLuHeadUrlByUcUserId;
        }
        return patientDao.getHaiNanHeadUrlByUcUserId(ucUserId);
    }


    private Patient registPatient(WXParam wxParam) throws BusinessException {
        return this.registPatient(wxParam, 0L, false);
    }

    /**
     * 注册患者。 PatientService.registPatient() </p>
     * 新患者初始换，旧患者更新部分微信信息;</p>
     * 新注册患者设置新用户缓存，用于新用户完善信息提醒；</p>
     * 旧用户修改取消关注状态为未取消。
     *
     * @param wxParam
     * @return
     * @throws BusinessException
     * @Author Amber
     * @Date 2015年12月7日
     * @since 1.0.0
     */
    private Patient registPatient(WXParam wxParam, Long partyUserId, boolean appNewUser) throws BusinessException {
        // 写库查询是否已有患者用户
        Patient patient = this.patientDao.getPatientByUnionId(wxParam.getUnionId());

        // 处理微信基础信息(存储备用) 新增或更新
        // WeixinInfo weixinInfo =
        this.updateWeixinInfo(wxParam, partyUserId);

        if (patient == null) {// 新建用户
            patient = new Patient();
            if (partyUserId == 0) {
                patient.setOpenId(wxParam.getOpenid());
                patient.setAppOpenId("");
            } else {
                patient.setOpenId("");
                patient.setAppOpenId(wxParam.getOpenid());
            }
            patient.setUnionId(wxParam.getUnionId());
            patient.setHeadUrl(wxParam.getHeadimgurl());
            patient.setGender(wxParam.getSex());
            patient.setNickName(wxParam.getNickname());
            patient.setNewUser(true);
            // 匹配城市信息
            String cityName = wxParam.getCity();
            String provinceName = wxParam.getProvince();
            this.updateCityInfo(patient, cityName, provinceName);

            // 新用户注册，捕获处理数据库主键冲突异常，避免同一用户并发注册引起的异常，如果唯一建索引冲突，则认为用户已注册，重复请求不处理，返回患者信息。
            try {
                this.patientDao.save(patient);
            } catch (Exception e) {
                // 同一用户重复请求会引起唯一建索引冲突，此处对此类异常做处理，终止第二次请求
                Exception target = (Exception) e.getCause();
                // 最底层异常
                while (target.getCause() != null) {
                    target = (Exception) target.getCause();
                }
                // 主键外键冲突
                if (target instanceof MySQLIntegrityConstraintViolationException) {
                    LOGGER.error("--double save!! openId {}, unionId {}, nick_name {}", wxParam.getOpenid(), wxParam.getUnionId(),
                            wxParam.getNickname());
                    patient = this.patientDao.getPatientByUnionId(wxParam.getUnionId());
                }
                // 其他异常增加日志记录
                LOGGER.error("--save error!! openId {}, unionId {}, nick_name {}", wxParam.getOpenid(), wxParam.getUnionId(), wxParam.getNickname());
            }
            // 新用户放入缓存
            this.setPatientInfoToCache(patient.getId(), patient.getOpenId(), patient.getCreateAt());
        } else {// 老用户
            if (patient.getAccountStatus() != 0) { // 账户异常，请联系客服
                LOGGER.error("regist Error ; patient account status wrong : openId {}", wxParam.getOpenid());
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
            }
            // 基础信息可能会更新
            patient.setHeadUrl(wxParam.getHeadimgurl());
            // patient.setGender(wxParam.getSex());
            patient.setNickName(wxParam.getNickname());

            // 1.0数据测试环境openId统一，如果多公众号同时运行需调整
            if (!wxParam.getOpenid().equals(patient.getOpenId()) && partyUserId == 0) {
                patient.setOpenId(wxParam.getOpenid());
            }
            // 患者微信更新app的openId
            if (!wxParam.getOpenid().equals(patient.getOpenId()) && partyUserId != 0) {
                patient.setAppOpenId(wxParam.getOpenid());
            }
            patient.setNewUser(false);
        }

        if (partyUserId != 0) {
            patient.setPartyUserId(partyUserId);
            patient.setToken(DESPlus.gengerateLoginToken(patient.getId(), patient.getUnionId()));
        }
        // 更新患者信息
        this.patientDao.update(patient);
        return patient;
    }

    /**
     * 添加新患者信息到缓存 PatientController.setPatientInfoToCache()<BR> <P>Author :
     * Amber </P> <P>Date : 2015年9月16日 </P>
     *
     * @param patientId 患者id
     * @param openId    患者openId
     * @param registAt  注册时间
     */
    private void setPatientInfoToCache(Long patientId, String openId, Date registAt) {
        try {
            // 参数校验
            if (patientId == null || StringUtils.isBlank(openId)) {
                LOGGER.error("setPatientInfoToCache ERROR ; patientId or openId is null : patientId {},openId {}", patientId, openId);
                return;
            }
            Map<String, String> patientMap = new HashMap<>();
            patientMap.put("userid", patientId.toString());
            patientMap.put("openid", openId);
            patientMap.put("ctime", DateUtil.formatDate(registAt, DateUtil.DATE_FORMAT));
            // 缓存患者信息
            PatientCacheUtil.addNewPatientInfoToRedis(patientId, patientMap);
            // 追加新患者
            PatientCacheUtil.appendNewPatientsKeyToRedis(patientId);
        } catch (Exception e) {
            LOGGER.error("setPatientInfoToCache ERROR ; patientId {},openId {}", patientId, openId, e);
        }
    }

    /**
     * <根据省市名称处理患者城市信息>
     *
     * @param patient
     * @param cityName     市名
     * @param provinceName 省名
     * @return void <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月5日 下午10:11:42 by Amber
     */
    private void updateCityInfo(Patient patient, String cityName, String provinceName) {
        // 省
        City provinceCity = null;
        // 市
        City city = null;

        // 查找省
        if (StringUtils.isNotEmpty(provinceName)) {
            provinceCity = this.cityDao.getCityByName(provinceName, 1);
            // 省级为直辖市，查找下一级
            if (provinceCity != null && provinceCity.getMunicipality() == 1) {
                provinceCity = this.cityDao.getCityByName(provinceName, 2);
            }
        }
        // 根据省查找市
        if (StringUtils.isNotEmpty(cityName)) {
            city = this.cityDao.getCity(cityName, provinceCity == null ? null : provinceCity.getId());
        }

        // 如果有市
        if (city != null) {
            patient.setCityId(city.getId());
        } else
            // 设置省为患者城市信息
            if (provinceCity != null) {
                patient.setCityId(provinceCity.getId());
            }
    }

    @Override
    public Map<String, String> getPatientPhone(String unionId) throws BusinessException {
        //  获取患者实体信息
        Patient patient = this.patientDao.getPatientByUnionId(unionId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("get phone Error ; patient not exist : unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 用户账号异常,被禁用的患者不同步手机号
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("get phone Error ; patient account status wrong : unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        if (StringUtils.isEmpty(patient.getPhone())) {
            // 没有手机号，以异常形式返回
            LOGGER.error("get phone Error ; phone is null。 unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.USER_PHONE_IS_NULL);
        }
        Map<String, String> phoneMap = new HashMap<>();
        phoneMap.put("phone", patient.getPhone());
        return phoneMap;
    }

    /**
     * <首次绑定手机号积分以及清除新用户缓存>
     *
     * @param patientId void <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月13日 下午4:02:52 by Amber
     */
    private void handleFirstBind(Long patientId) {
        // 首次激活处理推广医生积分
        this.addNewPatientPoint(patientId);
        // 清除新患者缓存，包括全部新患者集合中得key
        PatientCacheUtil.removeNewPatientInfoFromRedis(patientId);
    }

    @Override
    @Transactional(readOnly = false)
    public void cancelAttend(String openId) throws BusinessException {
        // 获取患者信息
        Patient patient = this.patientDao.getPatientByOpenId(openId);
        // 患者存在，且是未取消状态。
        if (patient != null && patient.getCancel() != PatientConstant.CANCEL_STATUS_YES) {
            patient.setCancel(PatientConstant.CANCEL_STATUS_YES);
            patient.setCancelAt(new Date());
            this.patientDao.saveOrUpdatePatient(patient);

            // 添加取消公众号日志
            this.weixinLogService.addCancelLog(patient.getId());
        }
    }

    @Override
    public PatientVO getOpenId(String unionId) throws BusinessException {
        // 获取患者信息
        Patient patient = this.patientDao.getPatientByUnionId(unionId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("getOpenId Error ; patient not exist : unionId {}", unionId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者不存在或账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getOpenId Error ; patient account status wrong : unionId {}", unionId);
            throw new BusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 返回openId
        PatientVO patientVO = new PatientVO();
        patientVO.setPatientId(patient.getId());
        patientVO.setOpenId(patient.getOpenId());
        return patientVO;
    }

    @Override
    public Patient getPatient(Long patientId) {
        return this.patientDao.getPatient(patientId);
    }

    @Override
    public void updateNoCancel(String unionId) {
        this.patientDao.updateCancelStatus(unionId, PatientConstant.CANCEL_STATUS_NO);
    }

    /**
     * 是否存在私有医生
     * IPatientService.getPersonalIds()
     *
     * @param patientId
     * @return
     * @Author YongYang
     * @Date 2016年7月21日
     * @since 1.0.0
     */
    @Override
    public List<BigInteger> getPersonalIds(Long patientId) {
        return this.patientDao.getPersonalIds(patientId);
    }

    @Override
    public String getBalance(Long patientId, int page, int num) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId.toString());
        params.put("token", "患者端调用");
        params.put("page", page + "");
        params.put("num", num + "");
        String cmsUrl = ConfigKeyUtil.getString("b2c.api.url") + "/point/list";
        LOGGER.info("开始调用CMS获取积分。URL：{} 参数：{}", cmsUrl, params);
        HttpClientUtil.HttpVO doMapParamPost = HttpClientUtil.doMapParamPost(cmsUrl, params);
        if (doMapParamPost != null) {
            LOGGER.info("返回状态:{} 返回数据:{}", doMapParamPost.getStatus(), doMapParamPost.getData());
            ObjectMapper mapper = new ObjectMapper();
            B2CBalanceResponse b2cBalanceResponse = mapper.readValue(doMapParamPost.getData(), B2CBalanceResponse.class);
            if (b2cBalanceResponse.getCode() == 0) {
                List<B2cBalanceInfo> data = b2cBalanceResponse.getData();
                B2cBalanceInfo b2cBalanceInfo = data.get(0);
                B2cInfo accountVO = b2cBalanceInfo.getAccountVO();
                PageVO<PointList> pointList = b2cBalanceInfo.getPointList();
                PageVO<Balance> pageList = new PageVO<>();
                List<PointList> result = pointList.getResult();
                List<Balance> list = new ArrayList<>();
                for (PointList point : result) {
                    // TODO 如果以后增加积分消费类型，这里要变更
                    list.add(new Balance(accountVO.getPoints(), point.getCreateDate(), point.getPointType(), point.getFee(),
                            point.getIntegralExplain()));
                }
                pageList = CustomizedPageConvertor.buildPageVOWithCustom(pointList.getPageNo(), pointList.getPageSize(), list,
                        pointList.getTotalCount());
                return PublicService.returnValue(ExceptionCodes.SUCCESS, pageList);
            } else {
                return doMapParamPost.getData();
            }
        } else {
            LOGGER.error("调用CMS接口获取积分列表失败");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    @Override
    public Patient savePatientByAccessCode(String accessCode, String deviceSn, HttpServletRequest request) throws BusinessException {
        AccessTokenParam acParam = WeixinUtil.getAccessToken(accessCode);
        if (!acParam.selfValidate()) {
            // 授权码获取授权信息错误,直接返回给用户
            throw new BusinessException(ExceptionCodes.PATEITN_APP_WX_LOGIN_CODE_ERROR);
        }
        WxUserParam wxParam = WeixinUtil.getWeixinInfo(acParam.getAccessToken(), acParam.getOpenid());
        if (!wxParam.selfValidate()) {
            // 获取用户信息失败
            throw new BusinessException(ExceptionCodes.PATEITN_APP_WX_LOGIN_USER_ERROR);
        }

        // 更新合作用户表
        long partyUserId = 0;
        PatientPartyUser user = this.patientPartyUserDao.findByUnionId(wxParam.getUnionid());
        boolean appNewUser = false;
        if (user == null) {
            appNewUser = true;
            user = new PatientPartyUser();
            user.setPartyUserId(wxParam.getOpenid());
            user.setPartyUnionId(wxParam.getUnionid());
            user.setCreatedAt(new Date());
            try {
                partyUserId = (Long) this.patientPartyUserDao.save(user);
            } catch (Exception e) {
                // 同一用户重复请求会引起唯一建索引冲突，此处对此类异常做处理，终止第二次请求
                Exception target = (Exception) e.getCause();
                // 最底层异常
                while (target.getCause() != null) {
                    target = (Exception) target.getCause();
                }
                // 主键外键冲突
                if (target instanceof MySQLIntegrityConstraintViolationException) {
                    LOGGER.error("double savePartner!! openId {}, unionId {} ", wxParam.getOpenid(), wxParam.getUnionid());
                    partyUserId = this.patientPartyUserDao.findByUnionId(wxParam.getUnionid()).getId();
                }
                // 其他异常增加日志记录
                LOGGER.error("savePartner error!! openId {}, unionId {} ", wxParam.getOpenid(), wxParam.getUnionid());
            }

        } else {
            user.setPartyUserId(wxParam.getOpenid());
            user.setChangedAt(new Date());
            this.patientPartyUserDao.saveOrUpdate(user);
            partyUserId = user.getId();
        }
        // 更新用户信息
        Patient p;
        WXParam param = new WXParam();
        try {
            BeanUtils.copyProperties(wxParam, param);
        } catch (BeansException e) {
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        param.setUnionid(wxParam.getUnionid());
        try {
            p = this.registPatient(param, partyUserId, appNewUser);
            if (p == null) {
                LOGGER.error("登陆保存数据异常");
                throw new BusinessException(ExceptionCodes.FAILED);
            }
            RedisUtil.valueOps().set(CommonConstant.PT_APP_LOGIN_IN + p.getId(), "");
            String model = request.getHeader(HeaderConstant.HEADER_MODEL);
            String ip = IPUtil.getIp(request);
            String loginAddr = IPSeeker.getInstance().getCountry(ip);
            DeviceVO device = this.updateDeviceSN(model, deviceSn, p.getId(), loginAddr);
            if (device != null) {
                p.setIp(ip);
                p.setLoginAddr(loginAddr);
                p.setDeviceSN(deviceSn);
                p.setModel(model);
            }
            this.patientDao.saveOrUpdate(p);
            LOGGER.info("[userLogin]patientId=" + p.getId() + ",ip=" + ip + ",loginAddr=" + loginAddr + ",model=" + model + ",deviceSN=" + deviceSn);
        } catch (BusinessException e) {
            LOGGER.error("登录失败", e);
            throw new BusinessException(e.getCode(), e);
        } catch (Exception e) {
            LOGGER.error("登陆保存数据异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        return p;
    }

    private DeviceVO updateDeviceSN(String model, String deviceSN, Long patientId, String loginAddr) throws BusinessException {
        DeviceVO device;
        boolean verify = PublicService.paramsHasNull(deviceSN, model);
        if (!verify) {
            device = new DeviceVO(deviceSN, model, loginAddr);
            RedisUtil.valueOps().set(PatientCacheUtil.getPatientLoginDeviceSnKey(patientId), device);
        } else {
            LOGGER.info("设备号或机型为空，患者id:{},deviceSN:{},_model:{}", patientId, deviceSN, model);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return device;
    }

    @Override
    @Transactional
    public DeviceVerifyVO getVerifyInfo(Long patientId, String deviceSN) throws PatientBusinessException {
        DeviceVerifyVO verify;
        DeviceVO vo = (DeviceVO) RedisUtil.valueOps().getObject(PatientCacheUtil.getPatientLoginDeviceSnKey(patientId));
        if (vo == null) {
            Patient patient = this.patientDao.get(patientId);
            if (patient == null) {
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            vo = new DeviceVO(patient.getDeviceSN(), patient.getModel(), patient.getLoginAddr());
            RedisUtil.valueOps().set(PatientCacheUtil.getPatientLoginDeviceSnKey(patientId), vo);
        }
        if (deviceSN.equals(vo.getDeviceSN())) {
            verify = new DeviceVerifyVO(false, vo.getCreatedAt(), vo.getModel(), vo.getLoginAddr());
        } else {
            verify = new DeviceVerifyVO(true, vo.getCreatedAt(), vo.getModel(), vo.getLoginAddr());
        }
        return verify;
    }

    @Override
    @Transactional
    public Long getDoctorIdByReportId(Long reportId) {
        DrConsultReport report = this.cousultReportDao.get(reportId);
        if (report != null) {
            return report.getDoctorId();
        }
        return null;
    }

    @Override
    public InnerPatientVO getPatientById(String unionId, Long patientId) {

        Patient patient = null;
        if (patientId != null) {
            patient = this.patientDao.get(patientId);
        } else {
            patient = this.patientDao.getPatientByUnionId(unionId);
        }

        InnerPatientVO patientDTO = new InnerPatientVO();
        if (patient != null) {
            patientDTO.setId(patient.getId());
            patientDTO.setOpenId(patient.getOpenId());
            patientDTO.setRecomDoctor(patient.getRecomDoctor());
        }
        return patientDTO;
    }

    @Override
    public void isAllDoctorsDisable(Long patientId) throws PatientBusinessException {
        LOGGER.debug("判断患者的医生是否全部禁用 patientId:{}", patientId);
        List<PatientPersonDoctor> personPatientBindDoctor = this.patientPersonDoctorDao.getPersonPatientBindDoctor(patientId);
        // 如果没有私人医生，那么就是没有全禁用
        if (personPatientBindDoctor.isEmpty()) {
            LOGGER.debug("患者没有私人医生 patientId:{}", patientId);
            return;
        }
        List<Long> doctorIds = personPatientBindDoctor.stream().map(patientPersonDoctor -> patientPersonDoctor.getPersonPK().getDoctorId())
                .collect(Collectors.toList());
        List<Doctor> doctors = this.doctorDao.getDoctorByIds(doctorIds);

        if (doctors.isEmpty()) {
            LOGGER.debug("患者私人医生全部禁用 patientId:{}", patientId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_ACCOUNT_DISABLE);
        }

    }

    @Override
    public void isdDleteDoctorPatientRelation(Long doctorId, Long patientId) throws BusinessException {
        PatientPersonDoctor patientPersonDoctor = this.getPatientPersonDoctor(doctorId, patientId);
        if (patientPersonDoctor.getRelationFlag() == PatientPersonDoctor.RELATION_FLAG_DELETE) {
            LOGGER.debug("医患关系已经删除 doctorId:{} patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
        }
    }

    /**
     * <pre>
     * 通过医生id患者id获取医患关系
     * </pre>
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return 医患关系表
     * @throws BusinessException
     */
    private PatientPersonDoctor getPatientPersonDoctor(Long doctorId, Long patientId) throws BusinessException {
        PatientPersonDoctorPK personPK = new PatientPersonDoctorPK();
        personPK.setDoctorId(doctorId);
        personPK.setPatientId(patientId);
        PatientPersonDoctor patientPersonDoctor = this.patientPersonDoctorDao.get(personPK);
        if (patientPersonDoctor == null) {
            LOGGER.error("没有医患关系 doctorId:{} patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        return patientPersonDoctor;
    }

    @Override
    public void requireProcessNotice(RequireReplyTemplateMsgBO requireReplyTemplateMsgBO) {
        RequireReplyMsg msg = RequireReplyMsg.builder().build();
        BeanUtil.copyProperties(requireReplyTemplateMsgBO, msg);
        Patient patient = patientDao.get(requireReplyTemplateMsgBO.getPatientId());
        msg.setOpenId(patient.getOpenId());
        templateNoticeService.notice(patient.getAgencyId(), msg);
    }

    @Override
    public String getDoctorByOpenId(String openId) {
        Patient patient = patientDao.getPatientByOpenId(openId);
        Long doctorId = null;
        // 客服电话
        if (patient == null || patient.getAccountStatus() != 0) {
            // 客服消息——>很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务");
            return null;
        }

        String doctorStr = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM, patient.getId().toString());
        if (StringUtils.isNumeric(doctorStr)) {
            doctorId = Long.valueOf(doctorStr);
        } else {
            List<PatientPersonDoctor> patientDoctorList = patientPersonDoctorDao.getPersonPatientBindDoctor(patient.getId());
            if (patientDoctorList.size() <= 0) {
                // 无关联医生：客服消息——>抱歉，您的消息未能发送成功，请先扫描医生二维码吧。
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "抱歉，您的消息未能发送成功，请先扫描医生二维码吧。");
                return null;
            } else if (patientDoctorList.size() > 1) {
                // 多个关联医生：客服消息——>请先选择您要咨询的医生(医生列表链接)
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "请先选择您要咨询的医生。" +
                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                PatientJumperEnum.DOCTOR_LIST.encodeWxParamStr(), "医生列表"));
                return null;
            } else {
                // 一个关联医生：修改患者指向医生为该医生
                doctorId = patientDoctorList.get(0).getPersonPK().getDoctorId();
            }
        }

        // 医生账户状态
        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            // 客服消息——>无法获取医生信息，请联系客服
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "很抱歉，无法获取医生信息，请联系客服");
            return null;
        } else if (doctor.getAccountStatus() == 1) {
            // 客服消息——>你关注的XXX医生已关闭在线问诊服务，如想进一步了解病情，请移步线下咨询！
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "您关注的" + doctor.getName() + "医生已关闭在线问诊服务，如想进一步了解病情，请移步线下咨询!");
            return null;
        }

        return doctorId +"_" +patient.getId();
    }

    @Override
    public void toHealthSteward(Long doctorId, Long patientId) {
        Patient patient = patientDao.getPatient(patientId);
        Doctor doctor = doctorDao.get(doctorId);
        customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(),
                String.format(ConfigKeyUtil.getString("wachat.sysmsg.disclaimer"), doctor.getName(),
                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                PatientJumperEnum.PATIENT_MEDICAL_RECORD_LIST.encodeWxParamStr(doctorId.toString()), "点击跳转")));
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long deregister(String phone) throws BusinessException {
		Assert.hasText(phone, "患者手机号不能为空");

		Patient patient = patientDao.getByPhone(phone);
		if (patient == null) {
			throw new BusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
		}
		String openId = patient.getOpenId();

		patient.setOpenId(openId + "a");
		patient.setUnionId(patient.getOpenId());
		patient.setToken(patient.getToken() + "a");

		//最后一位数字 + 1
		patient.setPhone(increaseLastNumber(phone));
		patient.setIdCard(increaseLastNumber(patient.getIdCard()));
		patientDao.update(patient);
		return patient.getId();
	}

	private static String increaseLastNumber(String number) {
		if (StringUtils.isNotBlank(number)) {
			int lastNumberIndex = number.length() - 1;
			int lastNumber = (Integer.parseInt(number.substring(lastNumberIndex)) + 1) % 10;
			return number.substring(0, lastNumberIndex) + lastNumber;
		}
		return number;
	}

    @Override
    public void bindCache(String unionId, Long doctorId, Integer source){
        String key = PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + unionId;
        if (!RedisUtil.keyOps().existsKey(key)){
            //加缓存   key  unionId
            RedisUtil.valueOps().set(PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + unionId, "invite_"+doctorId, WeChatCache.BIND_DOCTOR_CACHE_TIME);
            String userSourceBindKey = UcUserSourceCacheConstants.getUserSourceBindRegisterKey(unionId, doctorId);
            RedisUtil.valueOps().set(userSourceBindKey, source.toString(), WeChatCache.BIND_DOCTOR_CACHE_TIME);
        }

    }


    @Override
    public void bindCache(String unionId, BindDoctorVO bindDoctorVO) {
        String key = PatientCacheUtil.PATIENT_REGISTER_DOCTOR_ID + unionId;
        if (!RedisUtil.keyOps().existsKey(key)){
            RedisUtil.valueOps().set(key, "invite_"+bindDoctorVO.getDoctorId(), WeChatCache.BIND_DOCTOR_CACHE_TIME);
            RedisUtil.valueOps().set(UcUserSourceCacheConstants.getUserSourceBindRegisterKey(unionId, bindDoctorVO.getDoctorId())
                    , JSON.toJSONString(bindDoctorVO)
                    , WeChatCache.BIND_DOCTOR_CACHE_TIME);
        }
    }



    @Override
    public void addBindSourceCache(Long ucUserId, Long doctorId, Integer source) {
        String userSourceBindKey = UcUserSourceCacheConstants.getUserSourceBindKey(ucUserId, doctorId);
        RedisUtil.valueOps().set(userSourceBindKey, source.toString(), WeChatCache.BIND_DOCTOR_SOURCE_CACHE_TIME);
    }


    @Override
    public void addBindSourceCache(Long ucUserId, BindDoctorVO bindDoctorVO) {
        RedisUtil.valueOps().set(UcUserSourceCacheConstants.getUserSourceBindKey(ucUserId, bindDoctorVO.getDoctorId())
                , JSON.toJSONString(bindDoctorVO)
                , WeChatCache.BIND_DOCTOR_CACHE_TIME);
    }

    @Override
    public Boolean checkImLimit(Long ucPatientId) {
        LOGGER.info("checkImLimit ucPatientId:{}", ucPatientId);
        Integer loginCount=patientMapper.getLoginCount(ucPatientId);
        Integer patientCount = patientMapper.getCountByUcUserId(ucPatientId);
        return loginCount>0  ||  patientCount>0 ;
    }

    @Override
    public Boolean existPatientDoctorRelation(String phone, Long ucDoctorId) {
        Patient patient = patientMapper.getByPhone(phone);
        if (patient == null) {
            return false;
        }
        return patientPersonDoctorDao.existPatientDoctorRelation(patient.getUcUserId(), ucDoctorId);
    }

    @Override
    public Map<String, Long> getUserIdsByPhoneNum(List<String> patientPhoneNums) {
        List<Patient> patientList = patientMapper.getByPhones(patientPhoneNums);
        Map<String, Long> collect = new HashMap<>();
        if (!CollectionUtil.isEmpty(patientList)) {
            collect = patientList.stream().collect(Collectors.toMap(Patient::getEncryptMobile, Patient::getUcUserId, (v1, v2) -> v1));
        }
        return collect;
    }

    public void createFillHealthInfoWorkOrderMsg(Long doctorId, Long patientId, Long ucPatientId){
        //患者首次注册（扫码、拉新、合作医院）3h未建档生成
        LOGGER.info("创建患者建档工单，ucPatientId:{}", ucPatientId);
        FillHealthInfoMqMsg fillHealthInfoMsg = FillHealthInfoMqMsg.builder().ucPatientId(ucPatientId).patientId(patientId).doctorId(doctorId).build();
        mqMessageHandler.sendSelfDefineDelayMsg(createFillHealthInfoWorkOrderTopic, fillHealthInfoWorkOrderTag, creatFillHealthInfoWorkOrderDelaySeconds, fillHealthInfoMsg);
    }

    @Override
    public void testCreateFillHealthInfoWorkOrder(FillHealthInfoMqMsg fillHealthInfoMqMsg) {
        FillHealthInfoMqMsg fillHealthInfoMsg = FillHealthInfoMqMsg.builder()
                .ucPatientId(fillHealthInfoMqMsg.getUcPatientId())
                .patientId(fillHealthInfoMqMsg.getPatientId())
                .doctorId(fillHealthInfoMqMsg.getDoctorId())
                .build();
        mqMessageHandler.sendSelfDefineDelayMsg(createFillHealthInfoWorkOrderTopic, fillHealthInfoWorkOrderTag, 5, fillHealthInfoMsg);
    }

    @Override
    public Doctor getDoctor(Long doctorId) {
        return doctorDao.getDoctorById(doctorId);
    }

    @Override
    @Transactional
    public String bindDoctorWithSource(BindDoctorRequest bindDoctorRequest) {
        if (null == bindDoctorRequest.getUcPatientId()) {
            bindDoctorRequest.setUcPatientId(UserUtil.getUserId());
        }

        // 1.先校验是否绑定
        if (Boolean.TRUE.equals(patientPersonDoctorDao.existPatientDoctorRelation(bindDoctorRequest.getUcPatientId(), bindDoctorRequest.getUcDoctorId()))) {
            Doctor doctor = doctorDao.getDoctorUserCenter(bindDoctorRequest.getUcDoctorId());
            Patient patient = patientDao.getPatientByUcUserId(bindDoctorRequest.getUcPatientId());
            if (needPushSupplementMedicalRecord(false, bindDoctorRequest.getBindSource(), bindDoctorRequest.getUcPatientId(), bindDoctorRequest.getUcDoctorId())) {
                // 发送补充诊疗记录卡片消息
                sendInvitePreOffline(doctor, patient, bindDoctorRequest.getBindSource());
            }

            eventTraceSDK.preSaveBusinessEventRecord(new ScanBindingDoctorEvent(),new ScanBindingDoctorRecordFactory(doctor,patient,bindDoctorRequest.getBindSource(),bindDoctorRequest.getBindBusinessType()));
            CommonResponse<String> groupId = imServicePlus.getGroupId(bindDoctorRequest.getUcDoctorId(), bindDoctorRequest.getUcPatientId());
            if (null != groupId && groupId.isSuccess() && CharSequenceUtil.isNotEmpty(groupId.getData())) {
                return groupId.getData();
            } else {
                throw new BusinessException(BaseExceptionCodes.FAILED, "未创建群聊");
            }
        }

        // 2.医患绑定
        return  bindPatientDoctor(BindDoctorVO.builder().ucUserId(bindDoctorRequest.getUcPatientId())
                .ucDoctorId(bindDoctorRequest.getUcDoctorId())
                .bindSource(bindDoctorRequest.getBindSource())
                .isCallbackBind(false)
                .bindBusinessType(bindDoctorRequest.getBindBusinessType())
                .priceFree(Objects.isNull(bindDoctorRequest.getPriceFree())?null:bindDoctorRequest.getPriceFree())
                .consultType(Objects.isNull(bindDoctorRequest.getConsultType())?null:bindDoctorRequest.getConsultType())
                .build());
    }

    @Override
    public PageResult<PatientPoolVO> getPatientPoolList(PatientPoolParam patientPoolParam) {
        Page<PatientPoolVO> page = new Page<>(patientPoolParam.getPageNo(), patientPoolParam.getPageSize());

        if (patientPoolParam.getBdId() != null) {
            patientPoolParam.setDoctorId(innerMapper.getBoundDoctorByBdId(patientPoolParam.getBdId()));
        }
        if (CollectionUtil.isNotEmpty(patientPoolParam.getDoctorId()) && CollectionUtil.isEmpty(patientPoolParam.getUcPatientId())) {
            List<Long> boundPatientByDoctorIds = patientDoctorMapper.getBoundPatientByDoctorIds(patientPoolParam.getDoctorId());
            if(CollUtil.isEmpty(boundPatientByDoctorIds)){
                return new PageResult<>(ListUtil.empty(), 0, patientPoolParam.getPageSize(), patientPoolParam.getPageNo());
            }
            patientPoolParam.setUcPatientId(boundPatientByDoctorIds);
        }

        IPage<PatientPoolVO> iPage = patientMapper.getPatientPoolList(page, patientPoolParam);

        List<Long> patientIds = iPage.getRecords().stream().map(PatientPoolVO::getPatientId).collect(Collectors.toList());
        Map<Long, Integer> map = patientIds.size() > 0 ? innerMapper.getBoundDoctorByPatientIds(patientIds).stream().collect(Collectors.toMap(PatientPoolVO::getPatientId, PatientPoolVO::getBoundDoctorNum, (t1, t2) -> t1)) : new HashMap<>();

        for (PatientPoolVO record : iPage.getRecords()) {
            record.setStatusStr(PatientStatusEnum.getDescriptionByValue(record.getStatus()));
            record.setCancelStr(PatientCancelEnum.getDescriptionByValue(Optional.ofNullable(record.getCancel()).orElse(0)));
            record.setBoundDoctorNum(Optional.ofNullable(map.get(record.getPatientId())).orElse(0));
        }

        return new PageResult<>(iPage.getRecords(), (int) iPage.getTotal(), patientPoolParam.getPageSize(), patientPoolParam.getPageNo());
    }

    @Override
    public PageResult<PatientPoolVO> getPatientPoolInfoList(PatientPoolParam patientPoolParam) {
        Page<PatientPoolVO> page = new Page<>(patientPoolParam.getPageNo(), patientPoolParam.getPageSize());

        if (CollectionUtil.isEmpty(patientPoolParam.getDoctorId())) {
            patientPoolParam.setDoctorId(patientDoctorMapper.getBoundDoctorByUcPatientIds(patientPoolParam.getUcPatientId()));
        }

        IPage<PatientPoolVO> iPage = patientMapper.getPatientPoolListByDoctorIds(page, patientPoolParam);
        return new PageResult<>(iPage.getRecords(), (int) iPage.getTotal(), patientPoolParam.getPageSize(), patientPoolParam.getPageNo());
    }

    /**
     * NewOrOld:1新患者 0老患者
     **/
    @Override
    public void sendInvitePreOffline(Doctor doctor, Patient patient, Integer source) {
        log.info("发送邀请患者上传病历卡片doctor:{} patient:{}", doctor, patient);
        Long ucDoctorId = doctor.getUcUserId();
        Long ucPatientId = patient.getUcUserId();

        // 3h后发送邀请患者上传病历卡片，三方群
//        CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
        //获取私聊群
        PatientGroupChatIdDTO patientGroup = imServicePlus.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (Objects.isNull(patientGroup) || StringUtils.isEmpty(patientGroup.getPrivateGroupId())) {
            log.error("私聊群不存在");
            String patientPrivateGroup = createPatientPrivateGroup(patient, doctor);
            if (StringUtils.isEmpty(patientPrivateGroup)) {
                log.error("私聊群创建失败");
                return;
            }
            patientGroup.setPrivateGroupId(patientPrivateGroup);
        }
        log.info("发送邀请患者上传病历卡片获取群聊信息response：{}，ucDoctorId:{}，ucPatientId:{}", JSON.toJSONString(patientGroup), ucDoctorId, ucPatientId);
        if (Objects.nonNull(patientGroup)) {
            String privateGroupId = patientGroup.getPrivateGroupId();
            // 缓存请求key
            String lockKey = PatientCacheUtil.PATIENT_SEND_INVITE_AVOID_MULTIPLE_DIS + privateGroupId;
            Long lockResult = RedisUtil.valueOps().setNx(lockKey, "1");
            //设置缓存失效时间  2s
            RedisUtil.keyOps().expire(lockKey, 2);
            if (lockResult == 0) {
                LOGGER.info("发送邀请患者上传病历卡片重复消息请求，不再处理，请求信息:{}", lockKey);
                return;
            }
            try {
                //2025-11-13 ai复诊-不发送补充诊疗记录卡片
//                InvitePreOffLineMqMsg msg = InvitePreOffLineMqMsg.builder().ucDoctorId(ucDoctorId).ucPatientId(ucPatientId).privateGroupId(privateGroupId).build();
//                //获取今日是否发放过该消息
//                String key = PatientCacheUtil.OLD_PATIENT_SEND_INVITE_PRE + ucDoctorId.toString() + ucPatientId.toString() + privateGroupId;
//                String value = RedisUtil.valueOps().getString(key);
//                if (Objects.nonNull(value)) {
//                    log.info("老患者当天已发送过补充诊疗记录卡片key:{}", key);
//                    return;
//                }
//
//                //合作医院情况，立马推送
//                log.info("患者正式发送补充诊疗记录卡片msg：{} ucDoctorId:{} ucPatientId:{} source:{}", msg, ucDoctorId, ucPatientId, source);
//                if (checkSendInvitePreOfflineRightNow(source, ucDoctorId, ucPatientId)) {
//                    //合作医院立马推送
//                    mqMessageHandler.sendMsg(invitePreOffline3hTopic, invitePreOffline3hTag, msg);
//                } else {
//                    mqMessageHandler.sendSelfDefineDelayMsg(invitePreOffline3hTopic, invitePreOffline3hTag, invitePreOfflineSeconds, msg);
//                }
//
//                if (sendInvitePreOfflineSwitch) {
//                    //增加当天剩余时间的缓存
//                    LocalDateTime now = LocalDateTime.now();
//                    LocalDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay();
//                    long secondsLeft = Duration.between(now, endOfDay).getSeconds();
//                    RedisUtil.valueOps().set(key, key, (int) secondsLeft);
//                    log.info("患者发送补充诊疗记录卡片正常环境缓存key：{} secondsLeft:{}", key, secondsLeft);
//                } else {
//                    RedisUtil.valueOps().set(key, key, (int) sendInvitePreOfflineSecond.longValue());
//                    log.info("患者发送补充诊疗记录卡片测试环境缓存key：{} secondsLeft:{}", key, (int) sendInvitePreOfflineSecond.longValue());
//                }

                //发送健康档案
                log.info("发送健康档案sendDealHealthInfoMsg[]doctor:{} patient:{} groupId:{}", doctor, patient, Long.valueOf(privateGroupId));
                sendDealHealthInfoMsg(doctor, patient, Long.valueOf(privateGroupId));

                //2025-11-14 ai复诊需求移除生成补充诊疗记录工单创建逻辑
                // 判断是否生成补充诊疗记录工单
                //log.info("判断是否生成补充诊疗记录工单doctorId:{} patientId:{} ucPatientId:{} ucDoctorId:{}", doctor.getId(), patient.getId(), ucPatientId, ucDoctorId);
                //SupplementMedicalRecordWorkOrderCheck(doctor.getId(), patient.getId(), ucPatientId, ucDoctorId);

            } catch (Exception e) {
                log.error("发送邀请患者上传病历卡片失败：{}", e);
            }finally {
                RedisUtil.keyOps().delete(lockKey);
            }
        }
    }

    /**
     * 患者确认复诊日期，发送公众号消息
     *
     * @return
     */
    @Override
    public void sendPatientCureMessage(Long ucDoctorId, Long ucPatientId, Integer createdAccountType) {
        log.info("bs-patient[]sendPatientCureMessage[]ucDoctorId:{} ucPatientId:{}", ucDoctorId, ucPatientId);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return;
        }
        //获取患者信息
        Patient patient = this.patientDao.getPatientByUcUserId(ucPatientId);
        log.info("bs-patient[]sendPatientCureMessage[]获取患者信息:{}", patient);
        if (Objects.isNull(patient)) {
            return;
        }
        //获取医生信息
        Doctor doctor = doctorDao.getDoctorUserCenter(ucDoctorId);
        log.info("bs-patient[]sendPatientCureMessage[]获取医生信息:{}", doctor);
        if (Objects.isNull(doctor)) {
            return;
        }
        String doctorName = Optional.of(doctor).map(Doctor::getName).orElse(CharSequenceUtil.EMPTY);

        //参数封装
        TextMessageDTO textMessageDTO = new TextMessageDTO();
        textMessageDTO.setTouser(patient.getOpenId());
        TextDetailMessageDTO textDetailMessageDTO = new TextDetailMessageDTO();
        textDetailMessageDTO.setContent(weChatMessageProperties.getSendPatientCureTextMsg());
        textMessageDTO.setText(textDetailMessageDTO);
        textMessageDTO.setLinkMsg(weChatMessageProperties.getReserveLinkMsg());
        CommonResponse<PatientGroupChatIdDTO> patientGroupChatIdByGroupType = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, null);
        log.info("bs-patient[]sendPatientCureMessage[]group:{}", patientGroupChatIdByGroupType);
        if (!patientGroupChatIdByGroupType.isSuccess() || Objects.isNull(patientGroupChatIdByGroupType.getData().getGroupId())) {
            log.error("bs-patient[]sendPatientCureMessage[]groupId is null");
            return;
        }
        if (AccountTypeEnum.ASSISTANT.getValue().equals(createdAccountType)) {
            textMessageDTO.setPagePath(String.format(weChatMessageProperties.getChatRoomPage(), "p" + ucPatientId, doctorName + "医生的助手", Optional.ofNullable(patientGroupChatIdByGroupType).map(CommonResponse::getData).map(PatientGroupChatIdDTO::getPrivateGroupId).orElse("")));
        } else {
            textMessageDTO.setPagePath(String.format(weChatMessageProperties.getChatRoomPage(), "p" + ucPatientId, doctor.getName() + "医生云工作室", Optional.ofNullable(patientGroupChatIdByGroupType).map(CommonResponse::getData).map(PatientGroupChatIdDTO::getGroupId).orElse("")));
        }
        WechatTextMessage wechatTextMessage = new WechatTextMessage();
        wechatTextMessage.setMessage(textMessageDTO);
        wechatTextMessage.setAgencyId(patient.getAgencyId());
        wechatTextMessage.setUcDoctorId(ucDoctorId);
        wechatTextMessage.setUcPatientId(ucPatientId);
        wechatTextMessage.setBusinessTime(new Date());
        log.info("患者确认复诊日期，发送公众号消息agencyId:{}, authPath:{}", wechatTextMessage.getAgencyId(), textMessageDTO.getPagePath());
        OfflineCase offlineCase = OfflineCase.builder()
                .doctorName(doctorName)
                .content(Optional.of(textMessageDTO).map(TextMessageDTO::getText).map(TextDetailMessageDTO::getContent).orElse(CharSequenceUtil.EMPTY))
                .build();
        offlineCase.setOpenId(patient.getOpenId());
        templateNoticeService.miniTemplate(wechatTextMessage.getAgencyId(), offlineCase, weChatMessageProperties.getMiniProgramAppId(), textMessageDTO.getPagePath());
    }

    private boolean checkSendInvitePreOfflineRightNow(Integer source, Long ucDoctorId, Long ucPatientId) {
        //source是否满足
        if (!pushSupplementRightNow.contains(source)) {
            return false;
        }
        //医生是否是合作医院医生
        DoctorCooperationInfoRequest doctorCooperationInfoRequest = new DoctorCooperationInfoRequest();
        doctorCooperationInfoRequest.setUcDoctorIds(Arrays.asList(ucDoctorId));
        List<CooperationHospitalDoctorInfoResponse> cooperationHospitalDoctorInfoByDoctorIds = doctorFeignClientPlus.getCooperationHospitalDoctorInfoByDoctorIds(doctorCooperationInfoRequest);
        if (CollectionUtils.isEmpty(cooperationHospitalDoctorInfoByDoctorIds)) {
            return false;
        }
        //患者是否绑定过同一个合作医院的医生
        List<PatientPersonalDoctorDTO> patientPersonalDoctorDTOS = ucUserFacadePlus.selectPatientBindingByUcPatientIds(Arrays.asList(ucPatientId));
        if (CollectionUtils.isEmpty(patientPersonalDoctorDTOS)) {
            return true;
        }
        List<PatientPersonalDoctorDTO> removeDoctorList = patientPersonalDoctorDTOS.stream().filter(i -> !Objects.equals(ucDoctorId, i.getUcDoctorId())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(removeDoctorList)) {
            return true;
        }
        //是否存在同一个合作医院，存在则不发放
        List<Long> doctorIdList = removeDoctorList.stream().map(PatientPersonalDoctorDTO::getDoctorId).collect(Collectors.toList());
        List<CooperationHospitalDoctorBaseInfoResponse> doctorBaseInfoResponses = new ArrayList<>();
        for (CooperationHospitalDoctorInfoResponse response : cooperationHospitalDoctorInfoByDoctorIds) {
            doctorBaseInfoResponses.addAll(JSONUtil.toList(response.getDoctorIdStr(), CooperationHospitalDoctorBaseInfoResponse.class));
        }
        List<Long> doctorBaseInfoList = doctorBaseInfoResponses.stream().map(CooperationHospitalDoctorBaseInfoResponse::getDoctorId).distinct().collect(Collectors.toList());
        log.info("是否存在同一个合作医院，存在则不发放doctorBaseInfoList:{} doctorIdList:{}",doctorBaseInfoList, doctorIdList);
        for (Long doctorId : doctorIdList) {
            if (doctorBaseInfoList.contains(doctorId)) {
                log.info("该患者在此合作医院已经发放过source:{} ucDoctorId:{} ucPatientId:{}", source, ucDoctorId, ucPatientId);
                return false;
            }
        }
        return true;
    }

    @Override
    public void repairPatientNamePY(List<Long> patientUcIds) {
        log.info("start invoke repairPatientNamePY,patientUcIds:{}", patientUcIds);
        if (CollectionUtil.isNotEmpty(patientUcIds)) {
            List<Patient> patients = patientMapper.selectList(new LambdaQueryWrapper<Patient>()
                    .in(Patient::getUcUserId, patientUcIds)
                    .ne(Patient::getName, "")
                    .isNotNull(Patient::getName)
                    .eq(Patient::getFirstNamePinyin, "")
                    .eq(Patient::getFullNamePinyin, ""));
            if (CollectionUtil.isNotEmpty(patients)) {
                for (Patient patient : patients) {
                    patient.setFullNamePinyin(PinyinUtil.getPinyin(patient.getName()).replaceAll(" ", ""));
                    patient.setFirstNamePinyin(PinyinUtil.getFirstLetter(patient.getName(), "").toUpperCase());
                    patientMapper.updateById(patient);
                }
            }
        } else {
            for (int i = 0; i < Integer.MAX_VALUE; i++) {
                List<Patient> patients = patientMapper.selectList(new LambdaQueryWrapper<Patient>()
                        .select(Patient::getName, Patient::getId)
                        .ne(Patient::getName, "")
                        .isNotNull(Patient::getName)
                        .eq(Patient::getFirstNamePinyin, "")
                        .eq(Patient::getFullNamePinyin, "")
                        //.orderByDesc(Patient::getId)
                        .last("limit 2000"));
                if (CollectionUtil.isEmpty(patients)) {
                    return;
                }
                for (Patient patient : patients) {
                    patientMapper.updatePatientNamePY(patient.getId(), PinyinUtil.getPinyin(patient.getName()).replaceAll(" ", ""), PinyinUtil.getFirstLetter(patient.getName(), "").toUpperCase());
                }
            }
        }
        log.info("end invoke repairPatientNamePY");
    }

    /**
     * 分页查询诊疗记录(疗效反馈)
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public PageResult<PatientFollowUpPlanCardVO> pageQueryFollowUpPlanCard(Integer pageNo, Integer pageSize, Long doctorUcId, String patientProfileSearchKey) {
        if (Objects.isNull(doctorUcId)) {
            return new PageResult<>(Lists.newArrayList(), 0, pageNo, pageSize);
        }
        log.info("pageQueryFollowUpPlanCard doctorUcId:{} pageNo:{} pageSize:{} patientProfileSearchKey:{}", doctorUcId, pageNo, pageSize, patientProfileSearchKey);
        PageResult<FollowUpPlanCardDetailVO> followUpPlanCardDetailVOPageResult = followFeignClient.pageQueryFollowUpPlanCardAndPatientProfileSearchKey(doctorUcId, pageNo, pageSize, patientProfileSearchKey,UserUtil.getUserId()).getData();
        List<FollowUpPlanCardDetailVO> followUpPlanCardDetailVOList = followUpPlanCardDetailVOPageResult.getList();
        if (CollectionUtil.isEmpty(followUpPlanCardDetailVOList)) {
            return new PageResult<>(Lists.newArrayList(), 0, followUpPlanCardDetailVOPageResult.getPageSize(), followUpPlanCardDetailVOPageResult.getCurrPage());
        }
        List<String> serialNumberList = followUpPlanCardDetailVOList.stream().map(FollowUpPlanCardDetailVO::getSerialNumber).distinct().collect(Collectors.toList());
        List<EfficacyFollowupBacklogVO> efficacyFollowupBacklogVOList = recomFeginClient.getEfficacyFollowupPrescriptionInfo(serialNumberList);
        Map<String, EfficacyFollowupBacklogVO> followupBacklogVOMap = Optional.ofNullable(efficacyFollowupBacklogVOList).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(EfficacyFollowupBacklogVO::getSerialNumbers, Function.identity()));
        Map<Long, ImMsgRecordVO> msgRecordVOMap = imMsgFeginClient.getChatRecordByMsgIds(followUpPlanCardDetailVOList.stream().map(s -> Long.valueOf(s.getCardMsgId())).collect(Collectors.toList())).getData()
                .stream().collect(Collectors.toMap(ImMsgRecordVO::getMsgId, Function.identity()));
        com.drstrong.health.user.vo.patient.PatientVO patientVO = patientFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        List<Long> doctorUcIds = followUpPlanCardDetailVOList.stream().map(FollowUpPlanCardDetailVO::getUcDoctorId).collect(Collectors.toList());
        Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(doctorUcIds)) {
            doctorVOMap.putAll(doctorFeignClientPlus.selectByUcUserIdsPost(doctorUcIds).stream().collect(Collectors.toMap(com.drstrong.health.user.vo.doctor.DoctorVO::getUcUserId, Function.identity())));
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = followUpPlanCardDetailVOList.stream().map(FollowUpPlanCardDetailVO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> commonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);

        List<PatientFollowUpPlanCardVO> patientFollowUpPlanCardVOS = followUpPlanCardDetailVOList.stream().map(followUpPlanCardDetailVO -> {
            ImMsgRecordVO imMsgRecordVO = msgRecordVOMap.get(Long.valueOf(followUpPlanCardDetailVO.getCardMsgId()));
            Map<String, Object> bodyMap = imMsgRecordVO.getBodies();
            EfficacyFollowupBacklogVO efficacyFollowupBacklogVO = followupBacklogVOMap.get(followUpPlanCardDetailVO.getSerialNumber());
            if (Objects.nonNull(efficacyFollowupBacklogVO)) {
                return PatientFollowUpPlanCardVO.builder()
                        .patientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(followUpPlanCardDetailVO.getUcPatientId(), followUpPlanCardDetailVO.getPatientProfileId(), commonVOS))
                        .cardType(followUpPlanCardDetailVO.getCardType())
                        .serialNumbers(followUpPlanCardDetailVO.getSerialNumber())
                        .followUpPlanCardId(followUpPlanCardDetailVO.getId())
                        .medicationScheduleId(followUpPlanCardDetailVO.getMedicationScheduleId())
                        .flowResultStatus(Integer.parseInt(bodyMap.get("flowResultStatus").toString()))
                        .ucDoctorId(followUpPlanCardDetailVO.getUcDoctorId())
                        .doctorName(bodyMap.getOrDefault("doctorName", "").toString())
                        .doctorName(doctorVOMap.getOrDefault(followUpPlanCardDetailVO.getUcDoctorId(), new com.drstrong.health.user.vo.doctor.DoctorVO()).getName())
                        .ucPatientId(followUpPlanCardDetailVO.getUcPatientId())
                        .patientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName())
                        .medicineDetailVOList(cn.hutool.core.bean.BeanUtil.copyToList(efficacyFollowupBacklogVO.getMedicineDetailVOList(), PatientFollowUpPlanCardVO.MedicineDetailVO.class))
                        .groupId(bodyMap.get("groupId").toString())
                        .privateGroupId(bodyMap.get("privateGroupId").toString())
                        .msgId(followUpPlanCardDetailVO.getCardMsgId())
                        .endTime(Objects.nonNull(bodyMap.get("endTime")) ? Instant.ofEpochMilli(Long.parseLong(bodyMap.get("endTime").toString())).atZone(ZoneId.systemDefault()).toLocalDateTime() : null)
                        .medicationEndDate(bodyMap.getOrDefault("medicationEndDate", "").toString())
                        .createTime(efficacyFollowupBacklogVO.getCreateTime())
                        .build();
            } else {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());
        return new PageResult<>(patientFollowUpPlanCardVOS, followUpPlanCardDetailVOPageResult.getTotalCount(), followUpPlanCardDetailVOPageResult.getPageSize(), followUpPlanCardDetailVOPageResult.getCurrPage());
    }

    /**
     * 分页查询诊疗记录(治疗方案)
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public PageResult<PatientPrescriptionVO> pageQueryPrescriptionInfo(Long doctorUcId, String patientProfileSearchKey, Integer pageNo, Integer pageSize) {
        if (Objects.isNull(doctorUcId)) {
            return new PageResult<>(Lists.newArrayList(), 0, pageNo, pageSize);
        }
        PageResult<PatientPrescriptionVO> patientPrescriptionVOPageResult = recomFeginClient.getPatientPrescriptionInfoV2(doctorUcId, patientProfileSearchKey, pageNo, pageSize, UserUtil.getUserId());
        List<PatientPrescriptionVO> prescriptionVOPageResultList = patientPrescriptionVOPageResult.getList();
        if (CollectionUtil.isEmpty(prescriptionVOPageResultList)) {
            return patientPrescriptionVOPageResult;
        }
        Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorVOMap = doctorFeignClientPlus.selectByUcUserIdsPost(prescriptionVOPageResultList.stream().map(PatientPrescriptionVO::getUcDoctorId).distinct().collect(Collectors.toList())).stream().collect(Collectors.toMap(com.drstrong.health.user.vo.doctor.DoctorVO::getUcUserId, Function.identity()));
        //com.drstrong.health.user.vo.patient.PatientVO patientVO = patientFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        for (PatientPrescriptionVO patientPrescriptionVO : prescriptionVOPageResultList) {
/*            patientPrescriptionVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            patientPrescriptionVO.setPatientAge(patientVO.getAge());
            patientPrescriptionVO.setPatientGender(patientVO.getGender());*/
            patientPrescriptionVO.setDoctorName(doctorVOMap.getOrDefault(patientPrescriptionVO.getUcDoctorId(), new com.drstrong.health.user.vo.doctor.DoctorVO()).getName());
        }
        return patientPrescriptionVOPageResult;
    }

    /**
     * 获取患者和医生关系创建时间,可用于判断是否绑定
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    @Override
    public PatientDoctorBaseInfoVo queryBaseInfoById(Long ucDoctorId, Long ucPatientId) {
        Assert.notNull(ucDoctorId, "ucDoctorId不能为空");
        Assert.notNull(ucPatientId, "ucPatientId不能为空");
        return patientDoctorMapper.queryBaseInfoById(ucDoctorId, ucPatientId);
    }
}
