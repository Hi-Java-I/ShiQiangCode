package com.drstrong.health.user.service.activity.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.*;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.form.FormComponentResponse;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.common.config.ScaleWhitelistConfig;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.dto.activity.ActivityBindFollowPhaseDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.common.followup.UpdateFollowupResultDTO;
import com.drstrong.health.common.im.ScaleResultMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.ScaleReminderMqMsg;
import com.drstrong.health.common.mq.ThirdPartyScaleReminderMqMsg;
import com.drstrong.health.common.mq.UpdatePatientScaleResultMqMsg;
import com.drstrong.health.common.mq.UserSendGnqScaleResultMqMsg;
import com.drstrong.health.common.mq.WomenReachRequestMqMsg;
import com.drstrong.health.common.mq.WomenReachSendMessageMqMsg;
import com.drstrong.health.common.mq.WomenReachSendPartitionMqMsg;
import com.drstrong.health.common.request.ClimactericScaleBannerRequest;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.RecommendDoctorResponse;
import com.drstrong.health.common.response.ScaleWhitelistResponse;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.utils.*;
import com.drstrong.health.common.vo.DoctorDetailVO;
import com.drstrong.health.common.vo.ScaleEvaluationBacklogVO;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.doctor.RecommendDoctorInfoVO;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.scale.CommonScaleResult;
import com.drstrong.health.common.vo.scale.ProfessionalWomenScaleResult;
import com.drstrong.health.common.vo.scale.ScaleLastResultVO;
import com.drstrong.health.common.vo.scale.ScaleResultBaseInfo;
import com.drstrong.health.common.vo.scale.ScaleResultVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followupengine.remote.api.FollowupEngineServiceApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.GroupLastLimitChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.config.ApolloConfig;
import com.drstrong.health.user.config.CustomFormConfig;
import com.drstrong.health.user.config.ImMsgSettingConfig;
import com.drstrong.health.user.constants.ScaleConstant;
import com.drstrong.health.user.dao.ActivityProjectPatientGroupDao;
import com.drstrong.health.user.dao.ActivityProjectRecordDao;
import com.drstrong.health.user.dao.RecommendDoctorConfigDao;
import com.drstrong.health.user.dto.ActivityOrgDTO;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordFillRequest;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.request.ActivityScaleQueryRequest;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityRecordDetailResponse;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.dto.response.activity.ActivityWomenReachMsgResponse;
import com.drstrong.health.user.dto.response.activity.SurveyDetailResponse;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.entity.scale.ScaleCenterResultEntity;
import com.drstrong.health.user.enums.*;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.handler.PatientBacklogHandler;
import com.drstrong.health.user.properties.activity.ActivityProperties;
import com.drstrong.health.user.remote.*;
import com.drstrong.health.user.service.activity.*;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.survey.ISurveyService;
import com.drstrong.health.user.service.ucenter.IUcScanRecordService;
import com.drstrong.health.user.utils.PatientProfileUtil;
import com.drstrong.health.user.utils.TitleUtil;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.survey.SurveyResultSendBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ActivityProjectRecordServiceImpl extends ServiceImpl<ActivityProjectRecordDao, ActivityProjectScaleRecordEntity> implements IActivityProjectRecordService {

    @Resource
    private ISurveyService surveyService;
    @Autowired
    ImServiceApi imServiceApi;

    @Value("${scale.whitelist}")
    private String whiteListConfig;

    @Value("${scale.whitelist.new}")
    private String whiteListConfigNew;

    @Resource
    private IProjectPatientInfoService projectPatientInfoService;
    @Resource
    private PatientRemotePlus patientRemotePlus;

    @Resource
    private IBsUserInfoService bsUserInfoService;

    @Resource
    private IRecommendDoctorConfigService recommendDoctorConfigService;

    @Resource
    private RecommendDoctorConfigDao recommendDoctorConfigDao;

    @Resource
    private ITagMappingScaleConfigService tagMappingScaleConfigService;

    @Resource
    private IDoctorService doctorService;

    @Resource
    private IPatientService patientService;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Resource
    private ActivityRecordFactory activityRecordFactory;

    @Resource
    private CustomFormRemoteApiPlus customFormRemoteApiPlus;

    @Resource
    private SmsInfoRemotePlus smsInfoRemotePlus;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private ActivityProperties activityProperties;

    @Resource
    private FileRemotePlus fileRemotePlus;

    @Resource
    private AiRemotePlus aiRemotePlus;

    @Resource
    private IActivityProjectScaleExtService activityProjectScaleExtService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private Redisson redisson;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private IActivityProjectPatientGroupService activityProjectPatientGroupService;

    @Resource
    private ActivityProjectPatientGroupDao activityProjectPatientGroupDao;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private EventActionProcessPlus eventActionProcessPlus;

    @Resource
    IActivityProjectOrgService activityProjectOrgService;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private CureRemotePlus cureRemotePlus;

    @Resource
    private IPatientFollowupPhaseService patientFollowupPhaseService;

    @Resource
    private BdRemotePlus bdRemotePlus;

    @Autowired
    private IUcScanRecordService ucScanRecordService;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private ApolloConfig apolloConfig;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Value("${img.url}")
    private String imgUrl;

    @Value("${doctor.licence.prefix}")
    private String prefix;

    @Value("${activity.scale.ai.prompt:现在基于阿里巴巴开源的Formily框架创建了一份表单，表单内容为：%s,现在患者填写了一份新表单,需要从中提取表单填写的内容填充入这个示例json:%s}")
    private String prompt;

    @Value("${user.project.scale.record.finish:35}")
    private Long finishScaleId;

    @Value("#{'${user.follow.up.phase.project.code.List:ACT_GNQ}'.split(',')}")
    private List<String> followupPhaseProjectCodeList;

    @Value("${user.project.24.redis.finish:86400}")
    private Long finishRedisTime;

    @Value("${user.send.gnq.scale.result.msg.topic:topId_send_gnq_result_msg}")
    private String sendGnqScaleResultTopic;

    @Value("${scale.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%s}")
    private String scalUrl;

    @Value("${user.send.scale.reminder.today.switch:true}")
    private Boolean secondsLeftTodaySwitch;

    @Value("#{${scale.final.result.map}}")
    private HashMap<Long, String> scaleFinalResultMap;

    @Value("${user.project.scale.record.init.wait.time:5}")
    private Integer initWaitTime;

    @Value("${user.project.scale.init.forceCache:false}")
    private Boolean forceCache;

    @Value("#{'${user.project.not.show.may.be.issues.code.list:ACT_GNQ,ACT_XSLG}'.split(',')}")
    private List<String> notShowMayBeIssuesCodeList;

    @Value("${user.woman.may.be.issues.health:心理和生殖方面均很健康，建议继续保证充足睡眠，规律作息、均衡饮食、坚持运动。有任何需求，可寻求专业人员的咨询和帮助。}")
    private String womanMayBeIssuesHealth;

    @Value("${user.woman.may.be.issues.not.health:建议保证充足睡眠，规律作息、均衡饮食、坚持运动。有必要时寻求专业人员的咨询和帮助，在医生指导下采用中西医结合方法治疗。}")
    private String womanMayBeIssuesNotHealth;

    @Resource
    private RedisUtils redisUtils;

    @Value(value = "${protocol.syndrome.redis.key.time:60}")
    private Integer protocolSyndromeRedisKeyTime;

    @Value("${user.women.reach.msg.send.key.minute:5}")
    private Integer sendMsgLimitTime;

    @Value("${user.women.reach.msg.send.limit.num:100}")
    private Integer sendMsgLimitNum;

    @Value("${user.women.reach.msg.content:一次免费测评 + 专属调节建议}")
    private String womanMsgContent;

    @Value("${user.women.reach.msg.url:https://wx.drstrong.cn/test4/link.html?p=7&source=%d&act=7&org=%d}")
    private String womanMsgUrl;

    @Value("${user.sms.send.topic:top_message_sms}")
    private String smsSendTopic;

    @Value("${user.sms.send.tag:tag_message_sms}")
    private String smsSendTag;

    /**
     * 手机号:模板ID:参数1团队名称，参数2内容名称:参数3跳转链接
     */
    @Value("${user.women.reach.link:%s:%s:%s:%s:?p=7&source=126&act=7&org=%d}")
    private String patientMedicationAdviceLink;


    @Value("${user.women.not.set.org.tag.switch:true}")
    private Boolean notSetOrgTagSwitch;

    @Value("${user.women.set.org.tag.name:青岛职业女性健康调查团队}")
    private String setOrgTagName;

    @Value("${user.women.if.send.msg.tag.switch:true}")
    private Boolean sendTagSwitch;

    @Value("${user.women.send.msg.require.limit.minutes.size:100}")
    private Integer createGenerateLimitSize;

    @Value("${user.women.send.msg.require.send.seconds:60}")
    private Integer createGenerateSendSeconds;

    @Value("${user.women.send.msg.require.send.topic:topId_send_women_reach}")
    private String womenReachMsgTopic;

    @Value("${user.women.send.msg.org.id:160}")
    private Long womenReachOrgId;

    @Value("${user.women.reach.send.cache.expire:30}")
    private Integer womenReachSendCacheMinute;

    /**
     * 项目-来源关系
     */
    @Value(value = "#{${uc.user.source.relation}}")
    private Map<String, Integer> ucUserSourceRelation;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Dlock(
            prefix = RedisKeyGenerator.ACTIVITY_PROJECT_INIT_SCALE_LOCK,
            name = "#ucUserId",
            waitTime = 1,
            leaseTime = 2
    )
    public ActivityRecordResponse initScaleRecord(ActivityRecordInfoRequest activityRecordInfoRequest, Long ucUserId) {
        log.info("初始化量表记录 initScaleRecord:{}", JSONObject.toJSONString(activityRecordInfoRequest));
        Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(ucUserId);
        PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElse(null);
        if (Objects.isNull(patientVO)) {
            throw new BusinessException("患者信息不存在");
        }
        List<ActivityProjectScaleRecordEntity> list = new ArrayList<>();
        Boolean checkIfProtocolBoolean = checkIfProtocolSyndromeSpecial(activityRecordInfoRequest.getScaleId().toString());
        String lockKey = RedisKeyGenerator.genInitScaleRecordEntityLock(activityRecordInfoRequest.getScaleId(), patientVO.getId());
        String cacheKey = RedisKeyGenerator.genJoinProjectInitScaleRecordEntityLock(activityRecordInfoRequest.getScaleId(), patientVO.getId());

        if (Boolean.TRUE.equals(checkIfProtocolBoolean)) {
            if (Boolean.TRUE.equals(forceCache)){
                log.info("强制走缓存开关已开启，直接从缓存中获取数据: {}", cacheKey);
                ActivityRecordResponse cacheResp = waitForCache(cacheKey, initWaitTime);
                if (cacheResp != null) {
                    log.info("缓存命中，直接存入数据: {}", cacheResp);
                    list.add(BeanUtil.copyProperties(cacheResp, ActivityProjectScaleRecordEntity.class));
                }
            }else {
                boolean gotLock = RedissLockUtil.tryLock(lockKey, TimeUnit.SECONDS, 0, protocolSyndromeRedisKeyTime);
                if (!gotLock) {
                    //加锁失败，说明已有其他渠道进行了初始化，查询缓存（com.drstrong.health.eventactionprocessor.action.SendScaleActionStrategy#buildInitRecordRedis）
                    log.info("量表正在初始化，从缓存中获取数据：{}", cacheKey);
                    ActivityRecordResponse cacheResp = waitForCache(cacheKey, initWaitTime);
                    if (cacheResp != null) {
                        log.info("缓存命中，直接存入数据: {}", cacheResp);
                        list.add(BeanUtil.copyProperties(cacheResp, ActivityProjectScaleRecordEntity.class));
                    }
                }
            }

            if (CollectionUtils.isEmpty(list)) {
                //兜底查询，如果没有数据的情况下（缓存中未存在或加锁成功）
                LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
                // 初始化特殊情况量表
                queryWrapper.eq(ActivityProjectScaleRecordEntity::getScaleId, activityRecordInfoRequest.getScaleId())
                        .eq(ActivityProjectScaleRecordEntity::getPatientId, patientVO.getId())
                        .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                        .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt);
                List<ActivityProjectScaleRecordEntity> selectList = this.baseMapper.selectList(queryWrapper);
                if (CollectionUtils.isNotEmpty(selectList)) {
                    list.addAll(selectList);
                }
            }
        } else {
            LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ActivityProjectScaleRecordEntity::getProjectId, activityRecordInfoRequest.getProjectId())
                    .eq(ActivityProjectScaleRecordEntity::getUcUserId, ucUserId)
                    .eq(ActivityProjectScaleRecordEntity::getOrgId, activityRecordInfoRequest.getOrgId())
                    .eq(ActivityProjectScaleRecordEntity::getScaleId, activityRecordInfoRequest.getScaleId())
                    .eq(ActivityProjectScaleRecordEntity::getUserType, AccountTypeEnum.PATIENT.getValue())
                    .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                    .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt);
            List<ActivityProjectScaleRecordEntity> selectList = this.baseMapper.selectList(queryWrapper);
            if (CollectionUtils.isNotEmpty(selectList)) {
                list.addAll(selectList);
            }
        }


        //查到直接返回
        if (CollUtil.isNotEmpty(list) ) {
            if (Boolean.FALSE.equals(checkIfProtocolBoolean)){
                return BeanUtil.copyProperties(list.get(0), ActivityRecordResponse.class);
            } else {
                //特殊情况量表
                //如果量表结果为0，则先初始化结果
                if (Objects.equals(list.get(0).getScaleResultId(), 0L)) {
                    //初始化一份空的表单内容
                    FormFillAddRequest formFillAddRequest = new FormFillAddRequest()
                            .setFormId(activityRecordInfoRequest.getScaleId());
                    formFillAddRequest.setFillJson(JSON.toJSONString(buildBaseInfoToFromFillData(patientVO)));
                    FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
                    ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = list.get(0);
                    activityProjectScaleRecordEntity.setScaleResultId(response.getId());
                    //更新量表初始结果
                    log.info("特殊情况量表，返回量表初始化结果信息:{}", activityProjectScaleRecordEntity);
                    this.updateById(activityProjectScaleRecordEntity);
                }
                return BeanUtil.copyProperties(list.get(0), ActivityRecordResponse.class);
            }
        }

        //未查到结果
        ActivityProjectScaleRecordEntity activityProjectRecordEntity = new ActivityProjectScaleRecordEntity();
        activityProjectRecordEntity.setUcUserId(ucUserId)
                .setProjectId(activityRecordInfoRequest.getProjectId())
                .setOrgId(activityRecordInfoRequest.getOrgId())
                .setPatientId(patientVO.getId())
                .setScaleId(activityRecordInfoRequest.getScaleId())
                .setUserType(AccountTypeEnum.PATIENT.getValue())
                .setScaleResultId(0L)
                .setScaleStatus(0).setCreatedBy(ucUserId).setChangedBy(ucUserId);
        if (Boolean.TRUE.equals(checkIfProtocolBoolean)){
            //未查到结果，且为特殊情况量表，初始化量表结果
            //初始化一份空的表单内容
            FormFillAddRequest formFillAddRequest = new FormFillAddRequest()
                    .setFormId(activityRecordInfoRequest.getScaleId());
            formFillAddRequest.setFillJson(JSON.toJSONString(buildBaseInfoToFromFillData(patientVO)));
            FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
            activityProjectRecordEntity.setScaleResultId(response.getId());
        }


        // 设置就诊人ID
        PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfo(ucUserId, 0L, PatientProfileBusinessDTO.SORT_TYPE_SELF, activityRecordInfoRequest.getPatientId());
        activityProjectRecordEntity.setPatientProfileId(info.getPatientProfileId());

        save(activityProjectRecordEntity);

        //职业女性量表，职业女性触达量表24小时未填提醒mq
        if (activityRecordInfoRequest.getProjectId().equals(ActivityEnum.WORK_WOMEN.getId()) || activityRecordInfoRequest.getProjectId().equals(ActivityEnum.WORKING_WOMEN_REACH.getId())) {
            sendScaleNotFillReminderMqMsg(ucUserId);
        }
        //更年期量表24小时未填提醒mq
        if(activityRecordInfoRequest.getProjectId().equals(ActivityEnum.CLIMACTERIC.getId())) {
            log.info("初始化触发未填提醒 mq: ucUserId: {}, scaleId: {}", ucUserId, activityRecordInfoRequest.getScaleId());
            sendScaleNotFillReminderMqMsgForClimacteric(ucUserId,activityRecordInfoRequest.getScaleId(),1);
        }
        // 发送【量表测评】患者待办(添加白名单校验)
        List<Long> scaleEvaluationBacklogProjectIdList = apolloConfig.getScaleEvaluationBacklogProjectIdList();
        if (scaleEvaluationBacklogProjectIdList.contains(activityRecordInfoRequest.getProjectId())) {
            patientBacklogHandler.sendCreateScaleEvaluationBacklogMq(ucUserId, String.valueOf(activityProjectRecordEntity.getId()));
        }
        return BeanUtil.copyProperties(activityProjectRecordEntity, ActivityRecordResponse.class);
    }

    @Override
    public ActivityRecordResponse getUserScaleRecordInfo(ActivityRecordInfoRequest request) {
        log.info("获取用户量表记录 getUserScaleRecordInfo:{}", JSONObject.toJSONString(request));
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(request.getUcUserId()), ActivityProjectScaleRecordEntity::getUcUserId, request.getUcUserId())
                .eq(ObjectUtil.isNotNull(request.getProjectId()), ActivityProjectScaleRecordEntity::getProjectId, request.getProjectId())
                .eq(ObjectUtil.isNotNull(request.getUserType()), ActivityProjectScaleRecordEntity::getUserType, request.getUserType())
                .eq(ObjectUtil.isNotNull(request.getScaleId()), ActivityProjectScaleRecordEntity::getScaleId, request.getScaleId())
                .eq(ObjectUtil.isNotNull(request.getOrgId()), ActivityProjectScaleRecordEntity::getOrgId, request.getOrgId())
                .eq(ObjectUtil.isNotNull(request.getScaleResultId()), ActivityProjectScaleRecordEntity::getScaleResultId, request.getScaleResultId())
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt)
                .last("limit 1");
        ActivityProjectScaleRecordEntity recordEntity = this.baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(recordEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(recordEntity, ActivityRecordResponse.class);
    }
    @Override
    public ActivityRecordResponse getUserScaleRecordInfoClimacteric(ActivityRecordInfoRequest request) {
        log.info("更年期获取用户量表记录 ActivityRecordInfoRequest:{}", JSONObject.toJSONString(request));

        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(ObjectUtil.isNotNull(request.getPatientId()), ActivityProjectScaleRecordEntity::getPatientId, request.getPatientId())
                .eq(ObjectUtil.isNotNull(request.getScaleId()), ActivityProjectScaleRecordEntity::getScaleId, request.getScaleId())
                //填写用户类型：1患者
                .eq(ActivityProjectScaleRecordEntity::getUserType, 1)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt)
                .last("limit 1");

        ActivityProjectScaleRecordEntity recordEntity = this.baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(recordEntity)) {
            return null;
        }

        // 判断状态是否为 0，不是就返回 null
        if (!Objects.equals(recordEntity.getScaleStatus(), 0)) {
            return null;
        }

        return BeanUtil.copyProperties(recordEntity, ActivityRecordResponse.class);
    }


    @Override
    public List<ActivityRecordResponse> getScaleIdList(ClimactericScaleBannerRequest request) {
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(request.getProjectId()), ActivityProjectScaleRecordEntity::getProjectId, request.getProjectId())
                .eq(ObjectUtil.isNotNull(request.getOrgId()), ActivityProjectScaleRecordEntity::getOrgId, request.getOrgId())
                .eq(ObjectUtil.isNotNull(request.getPatientId()), ActivityProjectScaleRecordEntity::getPatientId, request.getPatientId())
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt);
        List<ActivityProjectScaleRecordEntity> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return BeanUtil.copyToList(list, ActivityRecordResponse.class);
    }

    @Override
    public List<ActivityRecordResponse> getScaleRecordInfoList(ActivityRecordListRequest request) {
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(request.getProjectId()), ActivityProjectScaleRecordEntity::getProjectId, request.getProjectId())
                .eq(ObjectUtil.isNotNull(request.getOrgId()), ActivityProjectScaleRecordEntity::getOrgId, request.getOrgId())
                .eq(ObjectUtil.isNotNull(request.getScaleId()), ActivityProjectScaleRecordEntity::getScaleId, request.getScaleId())
                .eq(ObjectUtil.isNotNull(request.getScaleResultId()), ActivityProjectScaleRecordEntity::getScaleResultId, request.getScaleResultId())
                .eq(ObjectUtil.isNotNull(request.getUserType()), ActivityProjectScaleRecordEntity::getUserType, request.getUserType())
                .eq(ObjectUtil.isNotNull(request.getUcUserId()), ActivityProjectScaleRecordEntity::getUcUserId, request.getUcUserId())
                .eq(ObjectUtil.isNotNull(request.getScaleStatus()), ActivityProjectScaleRecordEntity::getScaleStatus, request.getScaleStatus())
                .eq(ObjectUtil.isNotNull(request.getPatientId()), ActivityProjectScaleRecordEntity::getPatientId, request.getPatientId())
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt);
        List<ActivityProjectScaleRecordEntity> list = this.list(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return BeanUtil.copyToList(list, ActivityRecordResponse.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityRecordResponse saveScaleResult(ActivityRecordSaveOrUpdateRequest activityRecordSaveOrUpdateRequest) {
        log.info("保存用户量表记录 saveScaleResult:{}", JSONObject.toJSONString(activityRecordSaveOrUpdateRequest));
        Long ucUserId = UserUtil.getUserId();
        Long cityId = null;
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectScaleRecordEntity::getUcUserId, ucUserId)
                .eq(ActivityProjectScaleRecordEntity::getProjectId, activityRecordSaveOrUpdateRequest.getProjectId())
                .eq(ActivityProjectScaleRecordEntity::getScaleId, activityRecordSaveOrUpdateRequest.getScaleId())
                .eq(ActivityProjectScaleRecordEntity::getOrgId, activityRecordSaveOrUpdateRequest.getOrgId())
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectScaleRecordEntity::getId).last("limit 1");
        ActivityProjectScaleRecordEntity activityProjectRecordEntity = this.baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(activityProjectRecordEntity)) {
            throw new BusinessException("数据异常未查询到用户量表记录");
        }
        Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(ucUserId);
        PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElse(null);
        if (ObjectUtil.isNotNull(activityProjectRecordEntity.getRecommendUcDoctorId()) || ObjectUtil.equals(activityProjectRecordEntity.getRecommendUcDoctorId(), 0L)) {
            RecommendDoctorConfigEntity recommendDoctor = getRecommendDoctor(activityRecordSaveOrUpdateRequest.getScaleResultId());
            ActivityEnum activityEnum = ActivityEnum.getById(activityRecordSaveOrUpdateRequest.getProjectId());

            if (ObjectUtil.isNotNull(activityEnum) && activityEnum == ActivityEnum.CLIMACTERIC) {
                cityId = getCityIdFromScaleResult(activityRecordSaveOrUpdateRequest.getScaleResultId());
                log.info("当前为更年期项目，提取到城市ID: {}", cityId);
            }

            if (ObjectUtil.isNotNull(recommendDoctor)) {
                activityProjectRecordEntity.setRecommendUcDoctorId(recommendDoctor.getUcDoctorId());
            }
        }
        String recommendKey = cityId != null ? cityId.toString() : null;
        activityProjectRecordEntity.setRecommendKey(recommendKey)
                .setChangedAt(new Date())
                .setChangedBy(ucUserId)
                .setScaleResultId(activityRecordSaveOrUpdateRequest.getScaleResultId())
                .setPatientId(Objects.isNull(patientVO) ? 0L : patientVO.getId())
                .setWritingAt(new Date());

        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.queryActivityManageInfoByProjectId(activityRecordSaveOrUpdateRequest.getProjectId());
        if (Objects.nonNull(activityManageInfoResponse)){
            // 根据项目配置Code，走更新随访
            if (CollectionUtils.isNotEmpty(followupPhaseProjectCodeList)&&followupPhaseProjectCodeList.contains(activityManageInfoResponse.getProjectCode())) {

                FormFillDetailResponse formFillById = customFormFillRemotePlus.getFormFillById(activityRecordSaveOrUpdateRequest.getScaleResultId());
                if (Objects.nonNull(formFillById)){
                    ActivityProjectScaleRecordFillRequest activityProjectScaleRecordFillRequest = new ActivityProjectScaleRecordFillRequest();
                    activityProjectScaleRecordFillRequest.setProjectCode(activityManageInfoResponse.getProjectCode());
                    activityProjectScaleRecordFillRequest.setScaleJson(formFillById.getFillJson());
                    activityProjectScaleRecordFillRequest.setScaleResultId(activityRecordSaveOrUpdateRequest.getScaleResultId());
                    activityProjectScaleRecordFillRequest.setUcDoctorId(activityRecordSaveOrUpdateRequest.getUcDoctorId());
                    fillScaleRecord(activityProjectScaleRecordFillRequest);
                }
            }else {
                activityProjectRecordEntity.setScaleStatus(1);
                updateById(activityProjectRecordEntity);
            }
        }

        // 完成【量表测评】患者待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getValue(),
                PatientBacklogOperationEnum.COMPLETE_SCALE_EVALUATION.getValue(), String.valueOf(activityProjectRecordEntity.getId()));

        return BeanUtil.copyProperties(activityProjectRecordEntity, ActivityRecordResponse.class);
    }
    //根据量表结果Id获取城市Id公共方法
    private Long getCityIdFromScaleResult(Long scaleResultId) {
        // 获取表单填写结果
        FormFillDetailResponse formFillDetailResponse = customFormRemoteApiPlus.getFormFillById(scaleResultId);
        String fillJson = Optional.ofNullable(formFillDetailResponse).map(FormFillDetailResponse::getFillJson).orElse(StrUtil.EMPTY);

        if (StrUtil.isEmpty(fillJson)) {
            log.error("未获取到表单填写结果, scaleResultId: {}", scaleResultId);
            return null;
        }

        // 解析 JSON
        cn.hutool.json.JSONObject fillJsonObj = JSONUtil.parseObj(fillJson);
        cn.hutool.json.JSONObject basicInfoObj = fillJsonObj.getJSONObject("basicInformation");
        if (basicInfoObj == null) {
            log.warn("表单中未包含 basicInformation 字段, scaleResultId: {}", scaleResultId);
            return null;
        }

        // 提取地址列表
        cn.hutool.json.JSONArray addressArray = basicInfoObj.getJSONArray("address");
        if (addressArray == null || addressArray.isEmpty()) {
            log.warn("地址信息为空，无法提取城市ID, scaleResultId: {}", scaleResultId);
            return null;
        }

        List<Integer> addressList = addressArray.toList(Integer.class);
        if (CollUtil.isNotEmpty(addressList) && addressList.size() >= 2) {
            Long cityId = Long.valueOf(addressList.get(1)); // 第二项是城市ID
            log.info("成功提取城市ID: {}", cityId);
            return cityId;
        } else {
            log.warn("地址信息不完整，无法提取城市ID, scaleResultId: {}", scaleResultId);
            return null;
        }
    }

    @Override
    public Map<Long, Map<Long, ActivityOrgDTO>> mapOrgAndPatientScale(ActivityScaleQueryRequest request) {
        log.info("获取用户量表记录 mapOrgAndPatientScale:{}", JSONObject.toJSONString(request));
        if (CollUtil.isEmpty(request.getOrgIds()) || CollUtil.isEmpty(request.getProjectIds())) {
            return Maps.newHashMap();
        }
        List<ActivityOrgDTO> orgDTOList = this.baseMapper.selectOrgSacaleCount(request);
        if (CollUtil.isEmpty(orgDTOList)) {
            return Maps.newHashMap();
        }
        return orgDTOList.stream()
                .collect(Collectors.groupingBy(
                        ActivityOrgDTO::getProjectId,
                        Collectors.toMap(
                                ActivityOrgDTO::getOrgId,
                                e -> e
                        )
                ));
    }

    @Override
    public List<ActivityProjectScaleRecordEntity> queryScaleRecordByScaleIdAndPatientId(Long patientId, Long doctorId, Long scaleId, Integer userType, Integer beforeDay, Integer status, Long projectId) {
        if (Objects.isNull(patientId) || Objects.isNull(scaleId) || Objects.isNull(beforeDay)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = Wrappers.<ActivityProjectScaleRecordEntity>lambdaQuery()
                .eq(ActivityProjectScaleRecordEntity::getScaleId, scaleId)
                .eq(ActivityProjectScaleRecordEntity::getPatientId, patientId)
                .eq(Objects.nonNull(doctorId), ActivityProjectScaleRecordEntity::getDoctorId, doctorId)
                .eq(Objects.nonNull(userType), ActivityProjectScaleRecordEntity::getUserType, userType)
                .eq(Objects.nonNull(status), ActivityProjectScaleRecordEntity::getScaleStatus, status)
                .eq(Objects.nonNull(projectId), ActivityProjectScaleRecordEntity::getProjectId, projectId)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .between(ActivityProjectScaleRecordEntity::getCreatedAt, cn.hutool.core.date.DateUtil.offsetDay(new Date(), -beforeDay), new Date())
                .orderByDesc(ActivityProjectScaleRecordEntity::getChangedAt);
        return this.list(queryWrapper);
    }

    @Override
    public ScaleWhitelistResponse getScaleInfo(Long scaleId, Long phase) {
        ScaleWhitelistResponse response = new ScaleWhitelistResponse();
        try {
            // 解析为 Map
            Map<String, ScaleWhitelistConfig> configs = JSON.parseObject(
                    whiteListConfigNew, new TypeReference<Map<String, ScaleWhitelistConfig>>() {}
            );

            String key = scaleId + "_" + (phase == null ? 0 : phase);
            ScaleWhitelistConfig config = configs.get(key);

            if (config != null) {
                BeanUtils.copyProperties(config,response);
                response.setInWhitelist(true);
                return response;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.setInWhitelist(false);
        return response;
    }


    @Override
    public List<ActivityRecordDetailResponse> queryPatientWriteScaleByScaleId(ActivityRecordQueryRequest activityRecordQueryRequest) {
        //新模板
        if (ScaleTypeEnum.isNew(activityRecordQueryRequest.getScaleType())) {
            List<ActivityProjectScaleRecordEntity> activityProjectScaleRecordEntities = this.queryScaleRecordByScaleIdAndPatientId(activityRecordQueryRequest.getPatientId(), activityRecordQueryRequest.getDoctorId(),
                    activityRecordQueryRequest.getScaleId(), activityRecordQueryRequest.getUserType(), activityRecordQueryRequest.getBeforeDay(), activityRecordQueryRequest.getStatus(), activityRecordQueryRequest.getProjectId());
            return BeanUtil.copyToList(activityProjectScaleRecordEntities, ActivityRecordDetailResponse.class);
        }
        //旧模板
        if (ScaleTypeEnum.isOld(activityRecordQueryRequest.getScaleType())) {
            List<SurveySendEntity> surveySendEntities = surveyService.querySurveyListByPatientIdAndScaleId(activityRecordQueryRequest.getPatientId(), activityRecordQueryRequest.getUserType(), activityRecordQueryRequest.getScaleId(), activityRecordQueryRequest.getBeforeDay(), activityRecordQueryRequest.getStatus());
            return getActivityRecordDetailResponses(surveySendEntities);
        }
        return Lists.newArrayList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityRecordResponse push(ActivityProjectScaleRecordPushRequest pushRequest) {
        String projectCode = pushRequest.getProjectCode();
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = activityRecordFactory.getRecordPushHandle(projectCode).push(pushRequest);

        //绑定发放数据
        ActivityBindFollowPhaseDTO activityBindFollowPhaseDTO = new ActivityBindFollowPhaseDTO();
        activityBindFollowPhaseDTO.setDoctorId(pushRequest.getDoctorId());
        activityBindFollowPhaseDTO.setPatientId(pushRequest.getPatientId());
        activityBindFollowPhaseDTO.setProjectCode(projectCode);
        eventActionProcessPlus.bindFollowupPhase(activityBindFollowPhaseDTO);
        return Optional.ofNullable(activityProjectScaleRecordEntity).map(item -> BeanUtil.copyProperties(item, ActivityRecordResponse.class)).orElse(null);
    }

    @Override
    public ActivityRecordResponse getRecordById(Long id) {
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = this.getById(id);
        return Optional.ofNullable(activityProjectScaleRecordEntity).map(item -> BeanUtil.copyProperties(item, ActivityRecordResponse.class)).orElse(null);
    }

    @Override
    public ActivityProjectScaleRecordEntity getLastRecord(Long patientId, Long doctorId, Long scaleId) {
        List<String> specialScaleIds = patientFollowupPhaseService.queryProtocolSyndromeSpecialList();
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = Wrappers.lambdaQuery(ActivityProjectScaleRecordEntity.class)
                .eq(ActivityProjectScaleRecordEntity::getPatientId, patientId)
                .eq(ActivityProjectScaleRecordEntity::getScaleId, scaleId)
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt)
                .last("limit 1");

        // 如果 scaleId 不在特殊列表中，才加上 doctorId 条件
        if (!specialScaleIds.contains(String.valueOf(scaleId))) {
            queryWrapper.eq(ActivityProjectScaleRecordEntity::getDoctorId, doctorId);
        }

        return this.getOne(queryWrapper);
    }


    @Override
    public List<ActivityProjectScaleRecordEntity> queryScaleRecordByIds(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        return this.listByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityRecordResponse fillScaleRecord(ActivityProjectScaleRecordFillRequest fillRequest) {
        ActivityRecordResponse activityRecordResponse = this.getRecordByScaleResultId(fillRequest.getScaleResultId());
        if (Objects.isNull(activityRecordResponse)) {
            log.error("ActivityProjectRecordServiceImpl.fillScaleRecord: 未查询到记录，scaleResultId:{}", fillRequest.getScaleResultId());
            throw new BusinessException("表单填写记录不存在");
        }

        RLock lock = redisson.getLock(String.format(ScaleConstant.SCALE_FILL_LOCK, activityRecordResponse.getScaleResultId()));
        boolean success = Boolean.FALSE;
        try {
            success = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!success) {
                throw new BusinessException("表单填写记录正在被其他用户填写，请稍后再试");
            }

            //调用动态表单接口保存记录
            FormFillUpdateRequest formFillUpdateRequest = new FormFillUpdateRequest().setId(fillRequest.getScaleResultId());
            formFillUpdateRequest.setFillJson(fillRequest.getScaleJson());
            // 版本为0，更新不启用乐观锁
            formFillUpdateRequest.setVersion(0);
            FormFillResponse response = customFormFillRemotePlus.updateFormFill(formFillUpdateRequest);
            //更新填写记录
            ActivityProjectScaleRecordEntity entity = new ActivityProjectScaleRecordEntity();
            entity.setId(activityRecordResponse.getId());
            entity.setScaleStatus(ScaleStatusEnum.WRITE.getValue());
            entity.setUserType(UserUtil.getRole());
            entity.setUcUserId(UserUtil.getUserId());
            entity.setWritingAt(new Date());
            entity.setChangedBy(UserUtil.getUserId());
            entity.setChangedAt(new Date());
            this.updateById(entity);
            ActivityProjectManageEntity activityProjectManageEntity = activityProjectManageService.getById(activityRecordResponse.getProjectId());
            // 根据不同的项目进行回调
            RecordCallbackHandle recordCallbackHandle = activityRecordFactory.getRecordCallbackHandle(Optional.ofNullable(activityProjectManageEntity).map(ActivityProjectManageEntity::getProjectCode).orElse(""));
            recordCallbackHandle.callback(fillRequest, entity);
            // 发送患者填写IM卡片消息
            if(activityRecordResponse.getProjectId().equals(ActivityEnum.CLIMACTERIC.getId())){
                sendGnqScaleMsgImCard(UserUtil.getRole(),UserUtil.getUserId(),activityRecordResponse,fillRequest);
            }else{
                sendActivityScaleRecordImCard(activityRecordResponse);
            }

            // 完成【量表测评】患者待办（心身）
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getValue(),
                    PatientBacklogOperationEnum.COMPLETE_SCALE_EVALUATION.getValue(), String.valueOf(activityRecordResponse.getId()));

            // 处理更新随访子表
            try {
                handleRelatedFollowupInfo(activityRecordResponse);
            } catch (Exception e) {
                log.error("处理更新随访子表异常, scaleResultId:{}", activityRecordResponse.getScaleResultId());
            }

            return BeanUtil.copyProperties(entity, ActivityRecordResponse.class);
        } catch (Exception e) {
            log.error("ActivityProjectRecordServiceImpl.fillScaleRecord: 表单填写失败，scaleResultId:{}", fillRequest.getScaleResultId(), e);
            throw new BusinessException("表单填写失败");
        } finally {
            if (success){
                lock.unlock();
            }
        }
    }

    private void sendGnqScaleMsgImCard(Integer ruleType, Long ucPatientId, ActivityRecordResponse activityRecordResponse, ActivityProjectScaleRecordFillRequest fillRequest) {
        log.info("更年期判断是否患者填写量表，并发放结果信息");
        if (Objects.isNull(activityRecordResponse) || Objects.isNull(activityRecordResponse.getScaleResultId()) || Objects.isNull(ucPatientId)) {
            log.error("更年期判断是否患者填写量表，并发放结果信息参数异常activityRecordResponse:{} ucPatientId:{}", activityRecordResponse, ucPatientId);
            return;
        }
        if (AccountTypeEnum.PATIENT.getValue().equals(ruleType)) {
            Long doctorId = null;
            Long ucDoctorIdInfo = null;
            if (Objects.nonNull(activityRecordResponse.getDoctorId()) && !Objects.equals(0L, activityRecordResponse.getDoctorId())) {
                doctorId = activityRecordResponse.getDoctorId();
            }
            if (Objects.nonNull(fillRequest.getUcDoctorId()) && !Objects.equals(0L, fillRequest.getUcDoctorId())) {
                DoctorEntity doctor = doctorService.getDoctorByUcUserId(fillRequest.getUcDoctorId());
                if (Objects.nonNull(doctor)) {
                    doctorId = doctor.getId();
                    ucDoctorIdInfo = doctor.getUcUserId();
                }
            }

            if (Objects.nonNull(doctorId)) {
                activityRecordResponse.setDoctorId(doctorId);
                if (Objects.isNull(ucDoctorIdInfo)) {
                    ucDoctorIdInfo = doctorService.getUcDoctorIdByDoctorId(doctorId);
                }
                String key = RedisKeyGenerator.genInitSendGnqMsgImCardEntityLock(activityRecordResponse.getScaleResultId(), ucPatientId, ucDoctorIdInfo);
                boolean redisBoolean = RedissLockUtil.tryLock(key, TimeUnit.SECONDS, 0, 5);
                log.info("初始化发放更年期量表结果，新增锁:{} redisBoolean:{}", key, redisBoolean);
                if (!redisBoolean) {
                    log.warn("初始化发放更年期量表结果已进行");
                    return;
                }
                sendActivityScaleRecordImCard(activityRecordResponse);
            } else {
                //未取到医生信息，查询最近绑定的项目里的医生信息
                log.info("ActivityProjectRecordServiceImpl.fillScaleRecord: 医生不存在，获取最近绑定医生，patientId:{}", activityRecordResponse.getPatientId());
                ActivityProjectPatientGroupQueryRequest queryRequest = new ActivityProjectPatientGroupQueryRequest();
                queryRequest.setUcPatientId(ucPatientId);
                queryRequest.setProjectCode(ActivityEnum.CLIMACTERIC.getCode());
                List<ActivityProjectPatientGroupSimpleVO> patientGroupPost = activityProjectPatientGroupService.getPatientGroupPost(queryRequest);
                if (CollectionUtils.isNotEmpty(patientGroupPost)) {
                    //存在绑定入组的医生
                    ActivityProjectPatientGroupSimpleVO activityProjectPatientGroupSimpleVO = patientGroupPost.get(0);
                    if (Objects.nonNull(activityProjectPatientGroupSimpleVO) && Objects.nonNull(activityProjectPatientGroupSimpleVO.getUcDoctorId())) {
                        Long ucDoctorId = activityProjectPatientGroupSimpleVO.getUcDoctorId();
                        DoctorEntity doctorEntity = doctorService.getDoctorByUcUserId(ucDoctorId);
                        log.info("推送最近绑定的入组医生activityProjectPatientGroupSimpleVO：{} scaleResultId:{}", activityProjectPatientGroupSimpleVO, activityRecordResponse.getScaleResultId());
                        if (Objects.nonNull(doctorEntity)) {
                            activityRecordResponse.setDoctorId(doctorEntity.getId());

                            String key = RedisKeyGenerator.genInitSendGnqMsgImCardEntityLock(activityRecordResponse.getScaleResultId(), ucPatientId, doctorEntity.getUcUserId());
                            boolean redisBoolean = RedissLockUtil.tryLock(key, TimeUnit.SECONDS, 0, 5);
                            log.info("初始化发放更年期量表结果，新增锁:{} redisBoolean:{}", key, redisBoolean);
                            if (!redisBoolean) {
                                log.warn("初始化发放更年期量表结果已进行");
                                return;
                            }
                            sendActivityScaleRecordImCard(activityRecordResponse);
                        }
                    }
                }
            }
        }
    }

    private void sendActivityScaleRecordImCard(ActivityRecordResponse activityRecordResponse) {
        log.info("填写量表，推送IM消息卡片");
        FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getById(activityRecordResponse.getScaleId());
        if (Objects.isNull(formDetailResponse)) {
            throw new BusinessException("表单不存在");
        }
        SurveyResultSendBO surveyResultSendBO = SurveyResultSendBO.builder()
                .doctorId(activityRecordResponse.getDoctorId())
                .patientId(activityRecordResponse.getPatientId())
                .formSendId(activityRecordResponse.getId())
                .formRecordId(activityRecordResponse.getScaleId())
                .formSendTime(activityRecordResponse.getCreatedAt())
                .formSubmitTime(activityRecordResponse.getWritingAt())
                .formTitle(formDetailResponse.getFormName())
                .formUrl(String.format(customFormConfig.getCustomFormFillDetailUrl(), activityRecordResponse.getScaleId(), activityRecordResponse.getScaleResultId()))
                .sendType(4)
                .formResult("见随访详情")
                .build();
        PatientVO patientVO = patientRemotePlus.selectById(activityRecordResponse.getPatientId());
        DoctorVO doctorVO = doctorRemotePlus.getDoctorInfoById(activityRecordResponse.getDoctorId());
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(patientVO.getUcUserId().toString());
        customMessageDTO.setDoctorId(doctorVO.getUcUserId());
        customMessageDTO.setPatientId(patientVO.getUcUserId());
        customMessageDTO.setMsgType(MsgTypeEnum.PATIENT_FILL_SURVEY.getBusinessType());
        customMessageDTO.setGroupId(activityRecordResponse.getImGroupId());
        //参数拼接
        String jsonString = JSONObject.toJSONString(surveyResultSendBO);
        Map<String, Object> map = JSONObject.parseObject(jsonString, Map.class);
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        map.putAll(settingBodyMap);
        customMessageDTO.setData(map);
        customMessageDTO.setExtension(buildSettingExtMap());
        imRemotePlus.sendCustomMessageAndExtWithPatientDoctor(customMessageDTO);
    }

    /**
     * 更新随访计划相关数据
     *
     * @param activityRecordResponse
     */
    private void handleRelatedFollowupInfo(ActivityRecordResponse activityRecordResponse) {
        ActivityRecordResponse.ExtraInfo extraInfo = activityRecordResponse.getExtraInfo();
        if (ObjectUtil.isNull(extraInfo)) {
            log.info("没有额外信息字段，没有关联到随访, 不需要处理关联随访关系");
            return;
        }
        Long adPlanId = extraInfo.getAdPlanId();
        if (ObjectUtil.isNull(adPlanId)) {
            log.info("没有随访计划ID字段，没有关联到随访, 不需要处理关联随访关系, extraInfo:{}", extraInfo);
            return;
        }
        ScaleSimpleVO scaleSimpleVO = scaleCenterBaseService.queryScaleSimpleByScaleTypeAndScaleId(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue(), activityRecordResponse.getScaleId());
        if (ObjectUtil.isNull(scaleSimpleVO)) {
            log.info("没有查询到新量表信息，没有关联到随访, 不需要处理关联随访关系, scaleSimpleVO:{}", scaleSimpleVO);
            return;
        }
        FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getById(activityRecordResponse.getScaleId());
        if (Objects.isNull(formDetailResponse)) {
            throw new BusinessException("表单不存在");
        }
        FollowupContentInfo contentInfo = new FollowupContentInfo()
                .setBusinessType(3)
                .setBusinessName("随访量表")
                .setExtra(formDetailResponse.getFormName())
                .setBusinessId(scaleSimpleVO.getScaleCenterId())
                // 根据url获取回答后的url
                .setResult(String.format(customFormConfig.getCustomFormFillDetailUrl(), activityRecordResponse.getScaleId(), activityRecordResponse.getScaleResultId()))
                .setBusinessUrl(String.format(customFormConfig.getCustomFormReadonlyUrl(), activityRecordResponse.getScaleId()))
                .setCommitFlag(YesNoEnum.YES.getValue())
                .setCommitTime(new Date())
                .setCommitAccountType(UserUtil.getRole())
                .setCommitUserId(UserUtil.getUserId())
                .setSubBusinessType(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue());
        UpdateFollowupResultDTO dto = new UpdateFollowupResultDTO()
                .setFollowupType(0)
                .setFuPlanRelationId(adPlanId)
                .setFollowupContentInfo(contentInfo);
        CommonResponse<Void> response = followupServiceApi.updateAllFollowUpResult(dto);
        log.info("处理量表关联随访结果, scaleResultId:{}, result:{}", activityRecordResponse.getScaleResultId(), response);
    }

    @Override
    public ActivityRecordResponse fillScaleRecordAi(Long scaleRecordId, String projectCode, MultipartFile[] files) {
        ActivityProjectScaleRecordEntity activityProjectScaleRecord = this.getById(scaleRecordId);
        if (Objects.nonNull(activityProjectScaleRecord) && ActivityScaleStatusEnum.FILLED.getValue().equals(activityProjectScaleRecord.getScaleStatus())) {
            log.info("该记录已填写或不存在，scaleResultId:{}", scaleRecordId);
            throw new BusinessException("该记录已填写或不存在");
        }
        //19 表示活动量表数据图片
        List<String> fileUrls = fileRemotePlus.uploadWithFiles(null, 19, files);
        activityProjectScaleRecord.setScaleImages(fileUrls);
        activityProjectScaleRecord.setScaleStatus(ActivityScaleStatusEnum.AI_FILLING.getValue());
        activityProjectScaleRecord.setChangedAt(new Date());
        activityProjectScaleRecord.setChangedBy(UserUtil.getUserId());
        this.updateById(activityProjectScaleRecord);
        CompletableFuture.supplyAsync(() -> {
            FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getById(activityProjectScaleRecord.getScaleId());
            String componentNames = formDetailResponse.getComponentList().stream()
                    .filter(item -> Boolean.FALSE.equals(item.getLayoutFlag()))
                    .map(FormComponentResponse::getComponentUnicode).collect(Collectors.joining(","));
            ActivityProjectScaleExtEntity activityProjectScaleExtEntity = activityProjectScaleExtService.getByScaleId(activityProjectScaleRecord.getScaleId());
            String sample = Optional.ofNullable(activityProjectScaleExtEntity).map(ActivityProjectScaleExtEntity::getFillJsonSample).orElse("{}");
            FormFillDetailResponse formFill = customFormFillRemotePlus.getFormFillById(activityProjectScaleRecord.getScaleResultId());
            String chat = aiRemotePlus.chat(String.format(prompt, formDetailResponse.getFormJson(), sample), Boolean.FALSE, "doubao", fileUrls);
            log.info("ai识别填写结果：{}", chat);
            RLock lock = redisson.getLock(String.format(ScaleConstant.SCALE_FILL_LOCK, activityProjectScaleRecord.getScaleResultId()));
            try {
                boolean success = lock.tryLock(3, 5, TimeUnit.SECONDS);
                if (!success) {
                    throw new BusinessException("表单填写记录正在被其他用户填写,不再进行AI填写");
                }
                //重新查询量表状态，保证ai修改前没有被修改过
                ActivityProjectScaleRecordEntity scaleRecord = this.getById(scaleRecordId);
                if (ActivityScaleStatusEnum.FILLED.getValue().equals(scaleRecord.getScaleStatus())) {
                    throw new BusinessException("该记录已填写");
                }
                chat = chat.replace("\\n", "").replace("\\\"", "\"");
                Map map = JSONObject.parseObject(chat.substring(chat.indexOf("{"), chat.lastIndexOf("}") + 1), Map.class);
                MindBodyRecordPushHandle.FormFillBO formFillBO = JSON.parseObject(formFill.getFillJson(), MindBodyRecordPushHandle.FormFillBO.class);
                if (Objects.nonNull(formFillBO.getBasicInformation())) {
                    map.put("basicInformation", formFillBO.getBasicInformation());
                    map.put("lastSurveyFilled", formFillBO.getLastSurveyFilled());
                    map.put("stage", formFillBO.getStage());
                }
                log.info("AI识别后实际填写数据,data:{}", map);
                FormFillUpdateRequest formFillUpdateRequest = new FormFillUpdateRequest();
                formFillUpdateRequest.setId(activityProjectScaleRecord.getScaleResultId());
                formFillUpdateRequest.setVersion(0);
                formFillUpdateRequest.setFillJson(JSON.toJSONString(map));
                customFormFillRemotePlus.updateFormFill(formFillUpdateRequest);
                activityProjectScaleRecord.setScaleStatus(ActivityScaleStatusEnum.AI_FILLED.getValue());
                this.updateById(activityProjectScaleRecord);
                return Boolean.TRUE;
            } catch (Exception e) {
                log.error("AI填写失败，scaleResultId:{}", scaleRecordId, e);
                activityProjectScaleRecord.setScaleStatus(ActivityScaleStatusEnum.NOT_FILLED.getValue());
                this.updateById(activityProjectScaleRecord);
                return Boolean.FALSE;
            } finally {
                lock.unlock();
            }
        });
        return BeanUtil.copyProperties(activityProjectScaleRecord, ActivityRecordResponse.class);
    }


    @Override
    public ActivityRecordResponse getRecordByScaleResultId(Long scaleResultId) {
        ActivityProjectScaleRecordEntity entity = this.getOne(Wrappers.lambdaQuery(ActivityProjectScaleRecordEntity.class)
                .eq(ActivityProjectScaleRecordEntity::getScaleResultId, scaleResultId)
                .orderByDesc(ActivityProjectScaleRecordEntity::getId)
                .last(" limit 1"));
        if (Objects.isNull(entity)) {
            return null;
        }
        ActivityProjectManageEntity projectManageEntity = activityProjectManageService.getById(entity.getProjectId());
        ActivityRecordResponse activityRecordResponse = BeanUtil.copyProperties(entity, ActivityRecordResponse.class);
        activityRecordResponse.setProjectCode(Optional.ofNullable(projectManageEntity).map(ActivityProjectManageEntity::getProjectCode).orElse(null));
        return activityRecordResponse;
    }

    private List<ActivityRecordDetailResponse> getActivityRecordDetailResponses(List<SurveySendEntity> surveySendEntities) {
        return Optional.ofNullable(surveySendEntities).orElse(Lists.newArrayList())
                .stream().map(surveySendEntity -> {
                    ActivityRecordDetailResponse activityRecordDetailResponse = new ActivityRecordDetailResponse();
                    activityRecordDetailResponse.setPatientId(surveySendEntity.getPatientId());
                    activityRecordDetailResponse.setScaleId(surveySendEntity.getSurveyId());
                    activityRecordDetailResponse.setId(surveySendEntity.getId());
                    activityRecordDetailResponse.setScaleStatus(ScaleStatusEnum.WRITE.getValue());
                    activityRecordDetailResponse.setScaleResultId(surveySendEntity.getPlanSendId());
                    return activityRecordDetailResponse;
                }).collect(Collectors.toList());
    }

    @Override
    public GroupBaseInfoVO consultRecommendDoctor(ConsultRecommendDoctorRequest request) {

        log.info("咨询推荐医生,param:{}", JSONUtil.toJsonStr(request));
        Long ucPatientId = UserUtil.getUserId();

        String key = RedisKeyGenerator.genPatientConsultRecommendDoctorLock(ucPatientId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        GroupBaseInfoVO vo = new GroupBaseInfoVO();
        if (absent == null || !absent) {
            return vo;
        }

        try {
            List<PatientEntity> patientEntities = patientService.selectByUcUserId(ucPatientId);
            if (CollUtil.isEmpty(patientEntities)) {
                throw new BusinessException("获取患者信息失败");
            }

            ActivityRecordInfoRequest recordInfoRequest = new ActivityRecordInfoRequest();
            recordInfoRequest.setScaleResultId(request.getScaleResultId());
            recordInfoRequest.setUcUserId(ucPatientId);
            ActivityRecordResponse userScaleRecordInfo = getUserScaleRecordInfo(recordInfoRequest);
            if (ObjectUtil.isNull(userScaleRecordInfo)) {
                log.warn("通过结果ID未查询到量表结果记录,scaleResultId:{}", request.getScaleResultId());
                throw new BusinessException("量表结果记录不存在");
            }
            Long recommendUcDoctorId = userScaleRecordInfo.getRecommendUcDoctorId();
            if (ObjectUtil.isNull(recommendUcDoctorId)) {
                log.warn("通过结果ID未查询到推荐医生,scaleResultId:{}", request.getScaleResultId());
                return vo;
            }
            BindDoctorRequest bindDoctorRequest = new BindDoctorRequest();
            bindDoctorRequest.setUcDoctorId(recommendUcDoctorId);
            bindDoctorRequest.setUcPatientId(ucPatientId);
            bindDoctorRequest.setBindSource(UcUserSourceEnum.RECOMMEND_DOCTOR.getValue());
            //创建医患绑定关系、三方群(返回医患群聊ID)
            String groupId = patientRemotePlus.bindDoctorWithSource(bindDoctorRequest);
            vo.setGroupId(groupId);
            vo.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            //医生是否绑定BD
            BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectBDByUcDoctorId(recommendUcDoctorId);
            if (ObjectUtil.isNull(bsUserInfoEntity)) {
                log.info("医生未绑定BD,返回医患三方群,recommendUcDoctorId:{}, groupId:{}", recommendUcDoctorId, groupId);
                return vo;
            }
            PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatIdByGroupType(ucPatientId, recommendUcDoctorId, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            if (ObjectUtil.isNotNull(patientGroupChatIdDTO) && ObjectUtil.isNotNull(patientGroupChatIdDTO.getPrivateGroupId())) {
                vo.setGroupType(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                vo.setGroupId(patientGroupChatIdDTO.getPrivateGroupId());
                //发送量表结果消息
                sendScaleResultMsg(patientGroupChatIdDTO.getPrivateGroupId(),
                        recommendUcDoctorId,
                        ucPatientId,
                        bsUserInfoEntity.getUcUserId(),
                        userScaleRecordInfo);
                return vo;
            }
        } finally {
            redisTemplate.delete(key);
        }
        return vo;
    }

    private PageResult<DoctorDetailVO> getDoctorPageList(Long scaleResultId, String projectCode, int pageNum, int pageSize) {
        Long cityId = getCityIdFromScaleResult(scaleResultId);
        QueryDoctorRequest queryDoctorRequest = new QueryDoctorRequest();
        queryDoctorRequest.setKey(Objects.toString(cityId));
        queryDoctorRequest.setPageNo(pageNum);
        queryDoctorRequest.setPageSize(pageSize);
        queryDoctorRequest.setProjectCode(projectCode);

        RecommendDoctorResponse response = patientRemotePlus.getMenopauseDoctorList(queryDoctorRequest);
        return response.getDoctorPage();
    }
    @Override
    public Result<ScaleResultVO> getScaleResult(ActivityRecordInfoRequest request) {

        if (ObjectUtil.isNull(request.getScaleResultId())) {
            log.info("量表结果ID为空,scaleResultId:{}", JSONUtil.toJsonStr(request));
            return Result.failed("量表结果ID为空");
        }

        ScaleResultVO vo = new ScaleResultVO();
        log.info("量表结果查询参数,param:{}", JSONUtil.toJsonStr(request));

        ActivityRecordResponse userScaleRecordInfo = getUserScaleRecordInfo(request);
        ActivityManageInfoResponse activityManageInfoResponse=activityProjectManageService.queryActivityManageInfoByProjectId(userScaleRecordInfo.getProjectId());
        vo.setProjectCode(activityManageInfoResponse.getProjectCode());
        if (ObjectUtil.isNull(userScaleRecordInfo)) {
            log.error("量表填写记录不存在,scaleResultId:{}", request.getScaleResultId());
            return Result.failed("量表结果记录不存在");
        }
        // 处理医生列表的四种情况（统一整理接口）
        processClimactericProject(request, userScaleRecordInfo, vo);

        FormFillDetailResponse fillDetailResponse = customFormRemoteApiPlus.getFormFillById(request.getScaleResultId());
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(fillDetailResponse.getFillJson());
        ProfessionalWomenScaleResult professionalWomenScaleResult = new ProfessionalWomenScaleResult();
        CommonScaleResult commonScaleResult = new CommonScaleResult();
        //兼容更年期
        Object diseaseListRaw = jsonObject.get("diseaseList");
        List<String> diseaseList = CollUtil.newArrayList(); // 默认空列表
        if (diseaseListRaw != null) {
            diseaseList = JSONUtil.parseArray(diseaseListRaw).toList(String.class);
        }
        professionalWomenScaleResult.setDiseaseList(diseaseList);

/*        List<String> diseaseList = JSONUtil.parseArray(jsonObject.get("diseaseList")).toList(String.class);
        professionalWomenScaleResult.setDiseaseList(diseaseList);*/
        List<ScaleResultBaseInfo.Item> resultList = JSONUtil.parseArray(jsonObject.get("resultList")).toList(ScaleResultBaseInfo.Item.class);
        professionalWomenScaleResult.setResultList(resultList);
        professionalWomenScaleResult.setScaleResultId(fillDetailResponse.getId());
        commonScaleResult.setResultList(resultList);
        commonScaleResult.setScaleResultId(fillDetailResponse.getId());

        //心理健康问题
        String hasAnxiety = jsonObject.getStr(ScaleConstant.HAS_ANXIETY);
        String hasSleepIssues = jsonObject.getStr(ScaleConstant.HAS_SLEEP_ISSUES);
        String hasDepression = jsonObject.getStr(ScaleConstant.HAS_DEPRESSION);
        String tempTips = StrUtil.EMPTY;
        if (StrUtil.equals(hasAnxiety, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasSleepIssues, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasDepression, ScaleConstant.ISSUES_RESULT)) {
            tempTips = "同时";
        }

        if (CollUtil.isNotEmpty(diseaseList)) {
            professionalWomenScaleResult.setThereMayBeIssues(String.format(ScaleConstant.THERE_MAY_BE_ISSUES_COPYWRITING, tempTips, String.join("、", diseaseList)));
        }
        //根据项目存储可能存在问题
        buildCommonScaleResultMayBeIssues(commonScaleResult, diseaseList, activityManageInfoResponse.getProjectCode(), tempTips, jsonObject);

        tagMappingScaleConfigService.getTagMappingScaleConfigList().stream()
                .filter(config -> StrUtil.equals(Optional.ofNullable(jsonObject.get(config.getResultField())).map(Object::toString).orElse(StrUtil.EMPTY), config.getResultVal()))
                .findFirst()
                .ifPresent(config -> {
                    professionalWomenScaleResult.setHealthy(Boolean.FALSE);
                    Optional.ofNullable(config.getCustomerQrCodeUrls())
                            .filter(CollUtil::isNotEmpty).map(RandomUtil::randomEle)
                            .ifPresent(vo::setCustomerQrCodeUrl);
                });
        String scaleResultUrl = String.format(activityProperties.getScaleResultUrlConfig(), fillDetailResponse.getFormId(), userScaleRecordInfo.getScaleResultId());
        professionalWomenScaleResult.setScaleResultUrl(scaleResultUrl);
        commonScaleResult.setScaleResultUrl(scaleResultUrl);

        professionalWomenScaleResult.setHealthy(Boolean.TRUE);

        vo.setProfessionalWomenScaleResult(professionalWomenScaleResult);
        vo.setCommonScaleResult(commonScaleResult);
        vo.setScaleResultId(request.getScaleResultId());
        Long ucDoctorId = userScaleRecordInfo.getRecommendUcDoctorId();
        if (ObjectUtil.isNotNull(ucDoctorId) && !NumberUtil.equals(ucDoctorId, 0)) {
            Map<Long, DoctorVO> doctorVOMap = doctorService.selectMapByUcUserIds(Collections.singletonList(ucDoctorId));
            DoctorVO doctorVO = doctorVOMap.get(ucDoctorId);
            Optional.ofNullable(doctorVO).ifPresent(doctor -> {
                vo.setRecommendDoctor(
                        RecommendDoctorInfoVO.builder()
                                .doctorName(doctor.getName()).department(doctor.getDepartmentName())
                                .expertise(doctor.getExpertise()).ucDoctorId(ucDoctorId)
                                .hospital(doctor.getHospitalName()).title(TitleUtil.getTitle(doctor.getTitleId()))
                                .headUrl(imgUrl + prefix + doctor.getHeadUrl()).build()
                );
            });
        }
        vo.setZhiLeCapsuleReceiveStr(ScaleConstant.NO_HEALTH_CROWD_COPYWRITING);
        if (ObjectUtil.equals(jsonObject.get(ScaleConstant.HAS_ANXIETY), ScaleConstant.ISSUES_RESULT) || ObjectUtil.equals(jsonObject.get(ScaleConstant.HAS_SLEEP_ISSUES), ScaleConstant.ISSUES_RESULT)
                || ObjectUtil.equals(jsonObject.get(ScaleConstant.HAS_DEPRESSION), ScaleConstant.ISSUES_RESULT)) {
            vo.setButtonStatus(ScaleConstant.BUTTON_STATUS_GET_IT_NOW);
            vo.setZhiLeCapsuleReceiveStr(ScaleConstant.HEALTH_CROWD_COPYWRITING);
        } else {
            vo.setButtonStatus(ScaleConstant.BUTTON_STATUS_LEARN_MORE);
        }

        if (StrUtil.isEmpty(vo.getCustomerQrCodeUrl())) {
            vo.setCustomerQrCodeUrl(activityProperties.getCustomerServiceQRCode());
        }
        vo.setZhiLeCapsuleImageUrl(activityProperties.getZhiLePosterUrl());
        calculateFinalResult(jsonObject, vo, userScaleRecordInfo.getScaleId());
        //女性协会-触达特性，上一个量表结果
        buildWomenLastResultUrl(activityManageInfoResponse.getProjectCode(), vo, userScaleRecordInfo.getPatientId());
        return Result.success(vo);
    }

    private void buildCommonScaleResultMayBeIssues(CommonScaleResult commonScaleResult, List<String> diseaseList, String projectCode, String tempTips, cn.hutool.json.JSONObject jsonObject) {
        //特殊情况处理，女性协会、女性协会-触达项目特性
        if (Objects.equals(projectCode, ActivityEnum.WORK_WOMEN.getCode()) || Objects.equals(projectCode, ActivityEnum.WORKING_WOMEN_REACH.getCode())) {
            buildWomenMayBeIssuesMsg(projectCode, jsonObject, commonScaleResult,diseaseList,tempTips);
            return;
        }

        if (CollectionUtils.isEmpty(diseaseList)) {
            return;
        }
        //根据配置类，默认展示
        if (notShowMayBeIssuesCodeList.contains(projectCode)) {
            return;
        }
        //设置默认值，正常情况
        commonScaleResult.setThereMayBeIssues(String.format(ScaleConstant.THERE_MAY_BE_ISSUES_COPYWRITING, tempTips, String.join("、", diseaseList)));

    }

    private void buildWomenMayBeIssuesMsg(String projectCode, cn.hutool.json.JSONObject jsonObject, CommonScaleResult commonScaleResult, List<String> diseaseList, String tempTips) {
        boolean unhealthy = false;

        // 判断老问卷 or 新问卷
        if (Objects.equals(projectCode, ActivityEnum.WORK_WOMEN.getCode())) {
            // 老问卷逻辑
            Integer hasDepression = jsonObject.getInt(ScaleConstant.HAS_DEPRESSION, 0);
            Integer hasAnxiety = jsonObject.getInt(ScaleConstant.HAS_ANXIETY, 0);
            Integer hasSleepIssues = jsonObject.getInt(ScaleConstant.HAS_SLEEP_ISSUES, 0);
            Integer hasMenstrualIssues = jsonObject.getInt(ScaleConstant.HAS_MENSTRUAL_ISSUES, 0);
            Integer hasGynecologicalIssues = jsonObject.getInt(ScaleConstant.HAS_GYNECOLOGICAL_ISSUES, 0);
            Integer hasMenopause = jsonObject.getInt(ScaleConstant.HAS_MENOPAUSE, 0);

            unhealthy = hasDepression == 1 || hasAnxiety == 1 || hasSleepIssues == 1
                    || hasMenstrualIssues == 1 || hasGynecologicalIssues == 1 || hasMenopause == 1;

        } else if (Objects.equals(projectCode, ActivityEnum.WORKING_WOMEN_REACH.getCode())) {
            // 新问卷（触达）
            Integer hasDepression = jsonObject.getInt(ScaleConstant.HAS_DEPRESSION, 0);
            unhealthy = hasDepression == 1;
        }

        if (Objects.equals(Boolean.FALSE, unhealthy)) {
            commonScaleResult.setThereMayBeIssues(womanMayBeIssuesHealth);
        } else {
            if (CollectionUtils.isEmpty(diseaseList)) {
                commonScaleResult.setThereMayBeIssues(womanMayBeIssuesNotHealth);
            } else {
                String format = String.format(ScaleConstant.WOMEN_THERE_MAY_BE_ISSUES_COPYWRITING, tempTips, String.join("、", diseaseList)) + womanMayBeIssuesNotHealth;
                commonScaleResult.setThereMayBeIssues(format);
            }
        }
    }


    private void buildWomenLastResultUrl(String projectCode, ScaleResultVO vo, Long patientId) {
        //职业女性触达，查询上一次职业女性量表结果
        if (!Objects.equals(projectCode, ActivityEnum.WORKING_WOMEN_REACH.getCode()) || Objects.isNull(patientId) || Objects.equals(0L, patientId)) {
            return;
        }
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ActivityProjectScaleRecordEntity::getProjectId, ActivityEnum.WORK_WOMEN.getId())
                .eq(ActivityProjectScaleRecordEntity::getPatientId, patientId)
                .eq(ActivityProjectScaleRecordEntity::getScaleStatus, ActivityScaleStatusEnum.FILLED.getValue())
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ActivityProjectScaleRecordEntity::getId);
        List<ActivityProjectScaleRecordEntity> list = this.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            log.info("职业女性触达通过患者查询职业女性量表，patientId:{}", patientId);
            return;
        }
        ActivityProjectScaleRecordEntity scaleRecordEntity = list.get(0);
        if (Objects.isNull(scaleRecordEntity.getScaleResultId()) || Objects.equals(0L, scaleRecordEntity.getScaleResultId())) {
            return;
        }
        String scaleResultUrl = String.format(activityProperties.getScaleResultUrlConfig(), scaleRecordEntity.getScaleId(), scaleRecordEntity.getScaleResultId());
        ScaleLastResultVO scaleLastResultVO = new ScaleLastResultVO();
        scaleLastResultVO.setLastScaleResultUrl(scaleResultUrl);
        scaleLastResultVO.setLastScaleId(scaleRecordEntity.getScaleId());
        scaleLastResultVO.setLastScaleResultId(scaleRecordEntity.getScaleResultId());
        vo.setScaleLastResultVO(scaleLastResultVO);
    }

    private void calculateFinalResult(cn.hutool.json.JSONObject jsonObject, ScaleResultVO vo, Long scaleId) {
        vo.setScaleFinalResult(YesNoEnum.NO.getValue());
        try {
            List<String> auditIndicatorList = Arrays.stream(scaleFinalResultMap.get(scaleId).split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(auditIndicatorList)) {
                for (String indicator : auditIndicatorList) {
                    String value = jsonObject.getStr(indicator);
                    if (value.equals(YesNoEnum.YES.getValue().toString())) {
                        vo.setScaleFinalResult(YesNoEnum.YES.getValue());
                    }
                    break;
                }
            }
        } catch (Exception e) {
            log.error("最终结果计算失败", e);
        }
    }

    /**
     * 处理更年期项目逻辑
     */
    private void processClimactericProject(ActivityRecordInfoRequest request, ActivityRecordResponse recordInfo, ScaleResultVO vo) {
            // 获取医生分页列表
            PageResult<DoctorDetailVO> doctorPage = getDoctorPageList(request.getScaleResultId(), vo.getProjectCode(), request.getPageNum(), request.getPageSize());
            ProjectPatientInfoEntity teamInfo = projectPatientInfoService.getLastInfo(recordInfo.getUcUserId(), recordInfo.getProjectId());
            // 根据绑定状态处理
            Integer bindStatus = Objects.isNull(teamInfo) ? ActivityBindStatusEnum.PENDING_BINDING.getValue() : teamInfo.getBindStatus();
            // 设置基础信息
            vo.setBindStatus(bindStatus);
            if (ScaleBindStatusEnum.WAIT_BIND.getValue().equals(bindStatus) || ScaleBindStatusEnum.NO_TREATMENT.getValue().equals(bindStatus)) {
                handleWaitBindOrNoTreatment(vo, recordInfo, doctorPage);
            } else if (ScaleBindStatusEnum.SUCCESS_BIND.getValue().equals(bindStatus)) {
                handleSuccessBind(vo, teamInfo, doctorPage);
            } else if (ScaleBindStatusEnum.BINDING.getValue().equals(bindStatus)) {
                filterDoctorsByTeam(vo, doctorPage, teamInfo.getBindDoctorTeamId());
            }

    }

    /**
     * 处理待绑定或未接诊状态
     */
    private void handleWaitBindOrNoTreatment(ScaleResultVO vo, ActivityRecordResponse recordInfo, PageResult<DoctorDetailVO> doctorPage) {
        vo.setDoctorList(doctorPage);
        // 查询最后一次入组医生
        ActivityProjectPatientGroupQueryRequest request = new ActivityProjectPatientGroupQueryRequest();
        request.setUcPatientId(recordInfo.getUcUserId());
        request.setProjectCode(vo.getProjectCode());
        List<ActivityProjectPatientGroupSimpleVO> patientGroup = activityProjectPatientGroupService.getPatientGroupPost(request);
        if (CollUtil.isEmpty(patientGroup)) {
            return;
        }
        Result<List<DoctorVO>> listResult = doctorService.selectByUcUserIds(Collections.singletonList(patientGroup.get(0).getUcDoctorId()));
        DoctorVO doctorVO = Optional.of(listResult).map(Result::getData).map(x -> x.get(0)).orElse(null);
        if (ObjectUtil.isNull(doctorVO)) {
            return;
        }
        DoctorDetailVO doctorDetailVO = buildDoctorDetailVO(doctorVO);
        String groupId = imRemotePlus.getGroupIdByOwnerAndPatientId(doctorVO.getUcUserId(), recordInfo.getUcUserId());
        vo.setGroupId(groupId);
        doctorPage.setList(Collections.singletonList(doctorDetailVO));
        vo.setDoctorList(doctorPage);
    }

    /**
     * 处理成功绑定状态
     */
    private void handleSuccessBind(ScaleResultVO vo, ProjectPatientInfoEntity teamInfo, PageResult<DoctorDetailVO> doctorPage) {
        // 绑定医生团队
        String groupId = imRemotePlus.getGroupIdByOwnerAndPatientId(teamInfo.getBindUcDoctorId(), teamInfo.getUcPatientId());
        vo.setGroupId(groupId);
        if (AccountTypeEnum.DOCTOR_TEAM.getValue().equals(teamInfo.getBindType())) {
            List<DoctorTeamDetailResponse> doctorTeamDetailResponses = doctorRemotePlus.listTeamInfos(Collections.singletonList(teamInfo.getBindDoctorTeamId()));
            if (CollUtil.isEmpty(doctorTeamDetailResponses)) {
                return;
            }
            DoctorTeamDetailResponse doctorTeamDetailResponse = doctorTeamDetailResponses.get(0);
            Result<List<DoctorVO>> listResult = doctorService.selectByUcUserIds(Arrays.asList(doctorTeamDetailResponse.getUcTeamLeaderId(), teamInfo.getBindUcDoctorId()));
            Map<Long, DoctorVO> collect = listResult.getData().stream().collect(Collectors.toMap(DoctorVO::getUcUserId, i -> i, (k1, k2) -> k1));
            DoctorDetailVO doctorDetailVO = buildDoctorDetailVO(collect.get(doctorTeamDetailResponse.getUcTeamLeaderId()));
            doctorDetailVO.setDoctorTeamId(teamInfo.getBindDoctorTeamId());
            doctorDetailVO.setDoctorTeamPhoto(doctorTeamDetailResponse.getHeadImage());
            doctorDetailVO.setType(AccountTypeEnum.DOCTOR_TEAM.getValue());
            doctorDetailVO.setTeamIntroduction(doctorTeamDetailResponse.getTeamIntroduction());
            doctorDetailVO.setGroupName(collect.get(teamInfo.getBindUcDoctorId()).getName());
            doctorPage.setList(Collections.singletonList(doctorDetailVO));
            vo.setDoctorList(doctorPage);
        }
        // 绑定医生个人
        if(AccountTypeEnum.DOCTOR.getValue().equals(teamInfo.getBindType())){
            Result<List<DoctorVO>> listResult = doctorService.selectByUcUserIds(Collections.singletonList(teamInfo.getBindUcDoctorId()));
            DoctorVO doctorVO = Optional.of(listResult).map(Result::getData).map(x -> x.get(0)).orElse(null);
            if (ObjectUtil.isNull(doctorVO)) {
                return;
            }
            DoctorDetailVO doctorDetailVO = buildDoctorDetailVO(doctorVO);
            doctorPage.setList(Collections.singletonList(doctorDetailVO));
            vo.setDoctorList(doctorPage);
        }
    }

    /**
     * 按团队ID过滤医生
     */
    private void filterDoctorsByTeam(ScaleResultVO vo, PageResult<DoctorDetailVO> doctorPage, Long teamId) {
        if (doctorPage == null || CollUtil.isEmpty(doctorPage.getList())) {
            vo.setDoctorList(createFilteredPageResult(doctorPage, Collections.emptyList()));
            return;
        }
        List<DoctorDetailVO> filtered = doctorPage.getList().stream()
                .filter(d -> teamId.equals(d.getDoctorTeamId()))
                .collect(Collectors.toList());
        vo.setDoctorList(createFilteredPageResult(doctorPage, filtered));
    }


    /**
     * 创建过滤后的分页结果
     */
    private PageResult<DoctorDetailVO> createFilteredPageResult(PageResult<DoctorDetailVO> originalPage, List<DoctorDetailVO> filteredList) {
        return new PageResult<>(filteredList, originalPage.getTotalPage(), originalPage.getCurrPage(), originalPage.getPageSize()
        );
    }

    private DoctorDetailVO buildDoctorDetailVO(DoctorVO doctorVO) {
        if (Objects.isNull(doctorVO)) {
            return null;
        }
        DoctorDetailVO doctorDetailVO = new DoctorDetailVO();
        doctorDetailVO.setDoctorUserId(doctorVO.getUcUserId());
        doctorDetailVO.setAgencyId(doctorVO.getAgencyId());
        doctorDetailVO.setDoctorId(doctorVO.getId());
        doctorDetailVO.setName(doctorVO.getName());
        doctorDetailVO.setPhoto(imgUrl + prefix + doctorVO.getHeadUrl());
        doctorDetailVO.setDepartment(doctorVO.getDepartmentName());
        doctorDetailVO.setHospital(doctorVO.getHospitalName());
        doctorDetailVO.setTitle(doctorVO.getAcademicTitle());
        doctorDetailVO.setExpertise(doctorVO.getExpertise());
        doctorDetailVO.setType(AccountTypeEnum.DOCTOR.getValue());
        doctorDetailVO.setGroupName(doctorVO.getName());
        doctorDetailVO.setButtonIdentifier(YesNoEnum.YES.getValue());
        return doctorDetailVO;
    }

    @Override
    public void professionalWomenScaleReminder(ScaleReminderMqMsg mqMsg) {
        if (ObjectUtil.isNull(mqMsg)) {
            return;
        }
        //未填写推送
        ActivityRecordInfoRequest request = new ActivityRecordInfoRequest();
        request.setUcUserId(mqMsg.getUcPatientId());
        request.setProjectId(mqMsg.getProjectId());
        request.setOrgId(mqMsg.getOrgId());
        ActivityRecordResponse scaleRecordInfo = getUserScaleRecordInfo(request);
        if (ObjectUtil.isNull(scaleRecordInfo) || ObjectUtil.equals(scaleRecordInfo.getScaleStatus(), 0)) {
            //推送公众号消息
            PatientVO patientVO = patientService.selectPatientById(mqMsg.getPatientId());
            if (ObjectUtil.isNull(patientVO)) {
                log.error("未查询到患者信息,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
                return;
            }
            pushScaleFillRemindWeChatMessage(mqMsg.getProjectId(), mqMsg.getOrgId(), mqMsg.getPatientId());
        }
    }

    @Override
    public void climactericScaleReminder(ScaleReminderMqMsg mqMsg) {
        if (ObjectUtil.isNull(mqMsg)) {
            return;
        }
        //未填写推送
        ActivityRecordInfoRequest request = new ActivityRecordInfoRequest();
        request.setPatientId(mqMsg.getPatientId());
        request.setScaleId(mqMsg.getScaleId());
        request.setPhase(mqMsg.getPhase());
        ActivityRecordResponse scaleRecordInfo = getUserScaleRecordInfoClimacteric(request);
        if (ObjectUtil.isNotNull(scaleRecordInfo)) {
            log.info("查询信息,scaleRecordInfo:{}", JSONUtil.toJsonStr(scaleRecordInfo));
            //推送公众号消息
            PatientVO patientVO = patientService.selectPatientById(mqMsg.getPatientId());
            if (ObjectUtil.isNull(patientVO)) {
                log.error("未查询到患者信息,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
                return;
            }
            pushScaleFillRemindWeChatMessageClimacteric(mqMsg.getProjectId(), mqMsg.getOrgId(), mqMsg.getPatientId(),mqMsg.getScaleId(),scaleRecordInfo.getScaleResultId(),request.getPhase());
        }
    }

    private RecommendDoctorConfigEntity getRecommendDoctor(Long scaleResultId) {
        //获取表单结果
        FormFillDetailResponse formFillDetailResponse = customFormRemoteApiPlus.getFormFillById(scaleResultId);
        String fillJson = Optional.ofNullable(formFillDetailResponse).map(FormFillDetailResponse::getFillJson).orElse(StrUtil.EMPTY);
        if (StrUtil.isEmpty(fillJson)) {
            log.error("未获取到表单填写结果,scaleResultId:{}", scaleResultId);
            return null;
        }
        List<Integer> addressList = new ArrayList<>();
        //更年期项目拿到城市ID
        cn.hutool.json.JSONObject fillJsonObj = JSONUtil.parseObj(fillJson);
        cn.hutool.json.JSONObject basicInfoObj = fillJsonObj.getJSONObject("basicInformation");
        if (basicInfoObj != null) {
            JSONArray addressArray = basicInfoObj.getJSONArray("address");
            if (addressArray != null && !addressArray.isEmpty()) {
                addressList = addressArray.toList(Integer.class);
            }
        }


        Long cityId = null;
        if (addressList != null && addressList.size() >= 2) {
            cityId = Long.valueOf(addressList.get(1));
            log.info("提取到城市ID: {}", cityId);
        } else {
            log.warn("地址信息不完整，无法提取城市ID");
        }

        List<TagMappingScaleConfigEntity> tagMappingScaleConfigList = tagMappingScaleConfigService.getTagMappingScaleConfigList();
        if (CollUtil.isEmpty(tagMappingScaleConfigList)) {
            log.error("量表结果映射标签数据为空");
        }
        List<Long> tagIds = new ArrayList<>();
        for (TagMappingScaleConfigEntity scaleConfigEntity : tagMappingScaleConfigList) {
            String resultField = scaleConfigEntity.getResultField();
            String resultVal = scaleConfigEntity.getResultVal();
            String val = Optional.ofNullable(fillJsonObj.get(resultField)).map(Object::toString).orElse(StrUtil.EMPTY);
            if (StrUtil.equals(val, resultVal)) {
                tagIds.add(scaleConfigEntity.getId());
            }
        }
        //获取推荐医生
        RecommendDoctorConfigEntity recommendDoctorConfig = recommendDoctorConfigService.getRecommendDoctorConfig(tagIds);
        if (ObjectUtil.isNotNull(recommendDoctorConfig)) {
            recommendDoctorConfigDao.increaseCurrentQuotaById(recommendDoctorConfig.getId());
        }
        return recommendDoctorConfig;
    }

    @Override
    public Boolean checkPatientHealthByScale(Long scaleResultId) {
        //获取表单结果
        FormFillDetailResponse formFillDetailResponse = customFormRemoteApiPlus.getFormFillById(scaleResultId);
        String fillJson = Optional.ofNullable(formFillDetailResponse).map(FormFillDetailResponse::getFillJson).orElse(StrUtil.EMPTY);
        if (StrUtil.isEmpty(fillJson)) {
            log.error("未获取到表单填写结果,scaleResultId:{}", scaleResultId);
            return Boolean.FALSE;
        }
        cn.hutool.json.JSONObject fillJsonObj = JSONUtil.parseObj(fillJson);

        List<TagMappingScaleConfigEntity> tagMappingScaleConfigList = tagMappingScaleConfigService.getTagMappingScaleConfigList();
        if (CollUtil.isEmpty(tagMappingScaleConfigList)) {
            log.error("量表结果映射标签数据为空");
            return Boolean.FALSE;
        }
        for (TagMappingScaleConfigEntity scaleConfigEntity : tagMappingScaleConfigList) {
            String resultField = scaleConfigEntity.getResultField();
            String resultVal = scaleConfigEntity.getResultVal();
            String val = Optional.ofNullable(fillJsonObj.get(resultField)).map(Object::toString).orElse(StrUtil.EMPTY);
            if (StrUtil.equals(val, resultVal)) {
                // 不健康
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    private void sendScaleResultMsg(String groupId, Long ucDoctorId, Long ucPatientId, Long bdUcUserId, ActivityRecordResponse userScaleRecordInfo) {
        GroupLastLimitChatRecordDTO recordDTO = new GroupLastLimitChatRecordDTO();
        recordDTO.setGroupId(groupId);
        recordDTO.setMsgTypeList(Collections.singletonList(MsgTypeEnum.SCALE_RESULTS_CARD.getBusinessType()));
        recordDTO.setLimit(1);
        List<NormalMessageVO> groupLastLimitChatRecords = imRemotePlus.getGroupLastLimitChatRecords(recordDTO);
        if (CollUtil.isNotEmpty(groupLastLimitChatRecords)) {
            log.info("群聊已经发送过量表卡片消息,groupId:{},msgId:{}", groupId, groupLastLimitChatRecords.stream().findFirst().get().getMsgId());
            return;
        }

        ScaleResultMessage scaleResultMessage = new ScaleResultMessage();
        scaleResultMessage.setUcPatientId(StrUtil.toString(ucPatientId));
        scaleResultMessage.setProjectId(StrUtil.toString(userScaleRecordInfo.getProjectId()));
        scaleResultMessage.setOrgId(StrUtil.toString(userScaleRecordInfo.getOrgId()));
        Map<Long, DoctorVO> doctorVOMap = doctorService.selectMapByUcUserIds(Collections.singletonList(ucDoctorId));
        DoctorVO doctorVO = doctorVOMap.get(ucDoctorId);
        Optional.ofNullable(doctorVO).ifPresent(doctor -> {
            scaleResultMessage.setRecommendDoctorInfoVO(
                    RecommendDoctorInfoVO.builder()
                            .doctorName(doctor.getName()).department(doctor.getDepartmentName())
                            .expertise(doctor.getExpertise()).ucDoctorId(doctor.getUcUserId())
                            .headUrl(imgUrl + prefix + doctor.getHeadUrl()).hospital(doctor.getHospitalName())
                            .title(TitleUtil.getTitle(doctor.getTitleId())).build()
            );
        });
        FormFillDetailResponse detailResponse = customFormRemoteApiPlus.getFormFillById(userScaleRecordInfo.getScaleResultId());
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(detailResponse.getFillJson());

        ProfessionalWomenScaleResult professionalWomenScaleResult = new ProfessionalWomenScaleResult();
        professionalWomenScaleResult.setScaleResultId(userScaleRecordInfo.getScaleResultId());
        professionalWomenScaleResult.setScaleResultUrl(String.format(activityProperties.getScaleResultUrlConfig(), detailResponse.getFormId(), userScaleRecordInfo.getScaleResultId()));
        professionalWomenScaleResult.setResultList(JSONUtil.parseArray(jsonObject.get("resultList")).toList(ScaleResultBaseInfo.Item.class));
        List<String> diseaseList = JSONUtil.parseArray(jsonObject.get("diseaseList")).toList(String.class);
        professionalWomenScaleResult.setDiseaseList(diseaseList);

        //心理健康问题
        String hasAnxiety = jsonObject.getStr(ScaleConstant.HAS_ANXIETY);
        String hasSleepIssues = jsonObject.getStr(ScaleConstant.HAS_SLEEP_ISSUES);
        String hasDepression = jsonObject.getStr(ScaleConstant.HAS_DEPRESSION);
        String tempTips = StrUtil.EMPTY;
        if (StrUtil.equals(hasAnxiety, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasSleepIssues, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasDepression, ScaleConstant.ISSUES_RESULT)) {
            tempTips = "同时";
        }

        if (CollUtil.isNotEmpty(diseaseList)) {
            professionalWomenScaleResult.setThereMayBeIssues(String.format(ScaleConstant.THERE_MAY_BE_ISSUES_COPYWRITING, tempTips, String.join("、", diseaseList)));
        }
        FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getFormById(detailResponse.getFormId());
        professionalWomenScaleResult.setScaleResultTitle(Optional.ofNullable(formDetailResponse).map(FormDetailResponse::getFormName).orElse(StrUtil.EMPTY));
        scaleResultMessage.setProfessionalWomenScaleResult(professionalWomenScaleResult);
        String emUserId = UserUtil.getEmUserId(bdUcUserId, UserTypeEnum.ASSISTANT);

        if (BooleanUtil.isTrue(activityProperties.getSendScaleResultCardMsgSwitch())) {
            DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
            directedMessageDTO.setFrom(ImAdminEnum.EM_ADMIN.getValue());
            directedMessageDTO.setTo(groupId);
            directedMessageDTO.setMsgType(MsgTypeEnum.SCALE_RESULTS_CARD.getBusinessType());
            directedMessageDTO.setData(BeanUtil.beanToMap(scaleResultMessage));
            directedMessageDTO.setUsers(Collections.singletonList(emUserId));
            MsgVO msgVO = imRemotePlus.sendDirectedMessage(directedMessageDTO);
            log.info("发送量表卡片定向消息,msgId:{}", msgVO.getMsgId());
        }

        if (ObjectUtil.isNull(bdUcUserId)) {
            return;
        }
        String content = StrUtil.EMPTY;

        //生殖问题
        String hasMenopause = jsonObject.getStr(ScaleConstant.HAS_MENOPAUSE);
        String hasMenstrualIssues = jsonObject.getStr(ScaleConstant.HAS_MENSTRUAL_ISSUES);
        String hasGynecologicalIssues = jsonObject.getStr(ScaleConstant.HAS_GYNECOLOGICAL_ISSUES);
        if (StrUtil.equals(hasAnxiety, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasSleepIssues, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasDepression, ScaleConstant.ISSUES_RESULT)) {
            content = ScaleConstant.EMOTIONAL_PROBLEM_HEALTH_PROMPT;
        } else if (StrUtil.equals(hasMenopause, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasMenstrualIssues, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasGynecologicalIssues, ScaleConstant.ISSUES_RESULT)) {
            content = ScaleConstant.REPRODUCTIVE_HEALTH_PROMPT;
        }
        if (StrUtil.isNotEmpty(content)) {
            MsgVO textMsgVO = imRemotePlus.sendTextMessageToGroup(emUserId, groupId, content);
            log.info("发送量表文本消息,msgId:{}", textMsgVO.getMsgId());
        }
    }

    @Override
    public void sendScaleResultMsgToGroup(SendScaleResultMsgRequest request) {
        log.info("sendScaleResultMsgToGroup param:{}", JSONUtil.toJsonStr(request));
        String groupId = request.getGroupId();
        Long ucDoctorId = request.getUcDoctorId();
        Long ucPatientId = request.getUcPatientId();
        Long bdUcUserId = request.getBdUcUserId();
        ActivityRecordResponse userScaleRecordInfo = request.getUserScaleRecordInfo();
        ScaleResultMessage scaleResultMessage = new ScaleResultMessage();
        scaleResultMessage.setUcDoctorId(StrUtil.toString(ucDoctorId));
        scaleResultMessage.setUcPatientId(StrUtil.toString(ucPatientId));
        scaleResultMessage.setProjectId(StrUtil.toString(userScaleRecordInfo.getProjectId()));
        scaleResultMessage.setOrgId(StrUtil.toString(userScaleRecordInfo.getOrgId()));
        FormFillDetailResponse detailResponse = customFormRemoteApiPlus.getFormFillById(userScaleRecordInfo.getScaleResultId());
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(detailResponse.getFillJson());
        // 量表结果
        ProfessionalWomenScaleResult professionalWomenScaleResult = new ProfessionalWomenScaleResult();
        professionalWomenScaleResult.setScaleResultId(userScaleRecordInfo.getScaleResultId());
        String scaleResultUrl = String.format(activityProperties.getScaleResultUrlConfig(), detailResponse.getFormId(), userScaleRecordInfo.getScaleResultId());
        professionalWomenScaleResult.setScaleResultUrl(scaleResultUrl);
        professionalWomenScaleResult.setResultList(JSONUtil.parseArray(jsonObject.get("resultList")).toList(ScaleResultBaseInfo.Item.class));
        List<String> diseaseList = JSONUtil.parseArray(jsonObject.get("diseaseList")).toList(String.class);
        professionalWomenScaleResult.setDiseaseList(diseaseList);

        String hasAnxiety = jsonObject.getStr(ScaleConstant.HAS_ANXIETY);
        String hasSleepIssues = jsonObject.getStr(ScaleConstant.HAS_SLEEP_ISSUES);
        String hasDepression = jsonObject.getStr(ScaleConstant.HAS_DEPRESSION);
        String tempTips = StrUtil.EMPTY;
        if (StrUtil.equals(hasAnxiety, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasSleepIssues, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasDepression, ScaleConstant.ISSUES_RESULT)) {
            tempTips = "同时";
        }
        if (CollUtil.isNotEmpty(diseaseList)) {
            professionalWomenScaleResult.setThereMayBeIssues(String.format(ScaleConstant.THERE_MAY_BE_ISSUES_COPYWRITING, tempTips, String.join("、", diseaseList)));
        }
        FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getFormById(detailResponse.getFormId());
        professionalWomenScaleResult.setScaleResultTitle(Optional.ofNullable(formDetailResponse).map(FormDetailResponse::getFormName).orElse(StrUtil.EMPTY));
        scaleResultMessage.setProfessionalWomenScaleResult(professionalWomenScaleResult);

        //患者私聊群展示推荐医生
        setRecommendDoctorInfo(groupId, scaleResultMessage, userScaleRecordInfo);

        List<String> emUserIdList = new ArrayList<>();
        if (ObjectUtil.isNotNull(bdUcUserId) && ObjectUtil.notEqual(0L, bdUcUserId)) {
            emUserIdList.add(UserUtil.getEmUserId(bdUcUserId, UserTypeEnum.ASSISTANT));
        }
        if (ObjectUtil.isNotNull(ucDoctorId) && ObjectUtil.notEqual(0L, ucDoctorId)) {
            emUserIdList.add(UserUtil.getEmUserId(ucDoctorId, UserTypeEnum.DOCTOR));
        }
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setFrom(ImAdminEnum.EM_ADMIN.getValue());
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setMsgType(MsgTypeEnum.SCALE_RESULTS_CARD.getBusinessType());
        Map<String, Object> dataMap = BeanUtil.beanToMap(scaleResultMessage, false, false);
        log.info("发送量表消息体,dataMap:{}", dataMap);
        directedMessageDTO.setData(dataMap);
        directedMessageDTO.setUsers(emUserIdList);
        MsgVO msgVO = imRemotePlus.sendDirectedMessage(directedMessageDTO);
//        MsgVO msgVO = imRemotePlus.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.SCALE_RESULTS_CARD.getBusinessType(), BeanUtil.beanToMap(scaleResultMessage));
        log.info("发送量表卡片定向消息,msgId:{}", msgVO.getMsgId());
    }

    @Override
    public void activityScaleRecordRemind(ActivityScaleRecordRemindMqMsg msg) {
        // 查询量表填写状态
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = this.getById(msg.getId());
        if (activityProjectScaleRecordEntity == null) {
            log.error("【{}】---【事件中心回调】---【量表未填提醒】---未查询到量表记录,id:{}", msg.getMessageId(), msg.getId());
            return;
        }
        //已填写直接返回
        if (ActivityScaleStatusEnum.FILLED.getValue().equals(activityProjectScaleRecordEntity.getScaleStatus())) {
            return;
        }
        // 查看今天同一对医患是否已经发送过提醒消息，如果发送过，则不再发送
        PatientVO patientVO = patientRemotePlus.selectById(activityProjectScaleRecordEntity.getPatientId());
        DoctorVO doctorVO = null;
        if (activityProjectScaleRecordEntity.getDoctorId() != null) {
            doctorVO = doctorRemotePlus.getDoctorInfoById(activityProjectScaleRecordEntity.getDoctorId());
        }
        Date beginOfDay = cn.hutool.core.date.DateUtil.beginOfDay(new Date()).toJdkDate();
        Date endOfDay = cn.hutool.core.date.DateUtil.endOfDay(new Date()).toJdkDate();
        List<SmsInfoResponse> smsInfo = smsInfoRemotePlus.getSmsInfoByDp(null, doctorVO == null ? 0L : doctorVO.getUcUserId(), patientVO.getUcUserId(), beginOfDay, endOfDay, SmsTemplateEnum.PATIENT_FIVE.getTemplateId());
        if (CollUtil.isNotEmpty(smsInfo)) {
            return;
        }
        SendSmsRequest sendSmsRequest = SendSmsRequest.builder()
                .sendType(AccountTypeEnum.SYSTEM.getValue())
                .sendTypeSnapshot("通用-提醒类")
                .templateId(SmsTemplateEnum.PATIENT_FIVE.getTemplateId())
                .templateName(SmsTemplateEnum.PATIENT_FIVE.getTemplateContent())
                .receivePersonId(patientVO.getUcUserId())
                .receivePersonRole(AccountTypeEnum.PATIENT.getValue())
                .sendPersonId(0L)
                .sendPersonRole(AccountTypeEnum.SYSTEM.getValue())
                .sendPerson("系统")
                .doctorUcId(doctorVO == null ? 0L : doctorVO.getUcUserId())
                .patientUcId(patientVO.getUcUserId())
                .build();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("doctorName", doctorVO == null ? "您" : doctorVO.getName());
        jsonObject.put("scaleId", activityProjectScaleRecordEntity.getScaleId());
        jsonObject.put("scaleResultId", activityProjectScaleRecordEntity.getScaleResultId());
        sendSmsRequest.setTemplateParas(jsonObject);
        smsInfoRemotePlus.sendSms(sendSmsRequest);
    }

    @Override
    public PageResult<ActivityRecordResponse> getActivityRecordPage(ActivityRecordPageRequest pageRequest) {

        // 搜索字段判断逻辑
        List<Long> patientProfileIds = pageRequest.getPatientProfileIds();
        // 判断随访量表列表搜索字段
        if (!StringUtils.isEmpty(pageRequest.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
            // 根据医生ID获取uc医生id
            Long ucDoctorId = doctorService.getUcDoctorIdByDoctorId(pageRequest.getDoctorId());
            Long ucPatientId = patientService.getUcPatientIdByPatientId(pageRequest.getPatientId());
            patientProfileIds = patientProfileUtil.searchPatientProfileIds(Collections.singletonList(ucPatientId),
                    Collections.singletonList(ucDoctorId), pageRequest.getPatientProfileSearchKey());
            log.info("搜索患者patientProfileIds:{}", patientProfileIds);
            if (CollectionUtils.isEmpty(patientProfileIds)) {
                return new PageResult<>(Collections.emptyList(), 0, pageRequest.getPageSize(), pageRequest.getPageNo());
            }
        }

        // 特殊需求  不查询医生填写类型的量表
        pageRequest.setNotEqualsUserType(AccountTypeEnum.DOCTOR.getValue());
        Page<ActivityProjectScaleRecordEntity> page = new Page<>(pageRequest.getPageNo(), pageRequest.getPageSize());
        this.page(page, buildQueryWrapper(pageRequest, patientProfileIds));
        List<ActivityRecordResponse> record = page.getRecords().stream()
                .map(item -> BeanUtil.copyProperties(item, ActivityRecordResponse.class))
                .collect(Collectors.toList());
        return new PageResult<>(record, (int) page.getTotal(), pageRequest.getPageSize(), pageRequest.getPageNo());
    }

    @Override
    public List<ActivityRecordResponse> getRecordByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<ActivityProjectScaleRecordEntity> activityProjectScaleRecordEntities = this.listByIds(ids);
        return BeanUtil.copyToList(activityProjectScaleRecordEntities, ActivityRecordResponse.class);
    }

    private Wrapper<ActivityProjectScaleRecordEntity> buildQueryWrapper(ActivityRecordPageRequest pageRequest, List<Long> patientProfileIds) {
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> wrapper = Wrappers.lambdaQuery(ActivityProjectScaleRecordEntity.class);
        List<String> specialScaleIds = patientFollowupPhaseService.queryProtocolSyndromeSpecialList();
        wrapper.eq(Objects.nonNull(pageRequest.getProjectId()), ActivityProjectScaleRecordEntity::getProjectId, pageRequest.getProjectId())
                .in(CollectionUtil.isNotEmpty(patientProfileIds), ActivityProjectScaleRecordEntity::getPatientProfileId, patientProfileIds)
                .ne(Objects.nonNull(pageRequest.getNotEqualsUserType()), ActivityProjectScaleRecordEntity::getUserType, pageRequest.getNotEqualsUserType())
                .eq(Objects.nonNull(pageRequest.getOrgId()), ActivityProjectScaleRecordEntity::getOrgId, pageRequest.getOrgId())
                .eq(Objects.nonNull(pageRequest.getScaleId()), ActivityProjectScaleRecordEntity::getScaleId, pageRequest.getScaleId())
                .eq(Objects.nonNull(pageRequest.getScaleResultId()), ActivityProjectScaleRecordEntity::getScaleResultId, pageRequest.getScaleResultId())
                .eq(Objects.nonNull(pageRequest.getUserType()), ActivityProjectScaleRecordEntity::getUserType, pageRequest.getUserType())
                .eq(Objects.nonNull(pageRequest.getUcUserId()), ActivityProjectScaleRecordEntity::getUcUserId, pageRequest.getUcUserId())
                .eq(Objects.nonNull(pageRequest.getScaleStatus()), ActivityProjectScaleRecordEntity::getScaleStatus, pageRequest.getScaleStatus())
                .eq(Objects.nonNull(pageRequest.getPatientId()), ActivityProjectScaleRecordEntity::getPatientId, pageRequest.getPatientId());

        // 关键逻辑：doctorId 条件   查询出来的数据中只要 scaleId 属于特殊列表，就忽略 doctorId 条件的限制，即使传入了 doctorId
        if (pageRequest.getDoctorId() != null) {
            // 特殊量表ID列表，String -> Long（并去空）
            List<Long> specialScaleIdList = CollectionUtils.isEmpty(specialScaleIds)
                    ? Collections.emptyList()
                    : specialScaleIds.stream()
                    .filter(org.springframework.util.StringUtils::hasText)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(specialScaleIdList)) {
                wrapper.and(w ->
                        w.in(ActivityProjectScaleRecordEntity::getScaleId, specialScaleIdList)
                                .or()
                                .eq(ActivityProjectScaleRecordEntity::getDoctorId, pageRequest.getDoctorId())
                );
            } else {
                // 没有特殊量表，直接判断 doctorId
                wrapper.eq(ActivityProjectScaleRecordEntity::getDoctorId, pageRequest.getDoctorId());
            }
        }

        return wrapper;

    }

    @Override
    public void testScaleSendMsg(SendScaleResultMsgRequest request) {
        log.info("测试发送量表结果消息,param:{}", JSONUtil.toJsonStr(request));
        String groupId = request.getGroupId();
        Long scaleResultId = request.getUserScaleRecordInfo().getScaleResultId();
        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByGroupId(groupId);
        if (ObjectUtil.isNull(groupBaseInfoVO)) {
            log.error("群组不存在");
            return;
        }
        Integer groupType = groupBaseInfoVO.getGroupType();
        if (ObjectUtil.equals(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            request.setUcDoctorId(groupBaseInfoVO.getOwner());
            request.setUcPatientId(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()));
        } else if (ObjectUtil.equals(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            request.setUcPatientId(groupBaseInfoVO.getOwner());
            request.setUcDoctorId(Long.valueOf(groupBaseInfoVO.getGroupBusinessId()));
        } else {
            log.warn("群组类型不符,groupId:{}", groupId);
            return;
        }
        ActivityRecordInfoRequest recordInfoRequest = new ActivityRecordInfoRequest();
        recordInfoRequest.setScaleResultId(scaleResultId);
        ActivityRecordResponse userScaleRecordInfo = getUserScaleRecordInfo(recordInfoRequest);
        request.setUserScaleRecordInfo(userScaleRecordInfo);
        sendScaleResultMsgToGroup(request);
    }

    @Override
    public void scaleResultInit(List<Long> scaleResultIds) {
        if (CollUtil.isEmpty(scaleResultIds)) {
            return;
        }
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ActivityProjectScaleRecordEntity::getScaleResultId, scaleResultIds)
                .eq(ActivityProjectScaleRecordEntity::getScaleStatus, 1)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<ActivityProjectScaleRecordEntity> list = this.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            log.info("通过量表结果id查询已填量表记录数据为空，scaleResultIds:{}", scaleResultIds);
            return;
        }
        for (ActivityProjectScaleRecordEntity scaleRecord : list) {
            FormFillDetailResponse fillDetailResponse = customFormRemoteApiPlus.getFormFillById(scaleRecord.getScaleResultId());
            if (ObjectUtil.isNull(fillDetailResponse)) {
                continue;
            }
            String fillJson = fillDetailResponse.getFillJson();
//            String fillJson = "{\"GAD2\": 4, \"PHQ9\": 21, \"PSQI\": 15, \"phone\": \"15990165514\", \"formDTO\": {\"job\": \"5\", \"mood\": 1, \"goDie\": 3, \"asleep\": 1, \"career\": \"5\", \"salary\": \"m5nts9lunnj\", \"useAge\": 66, \"balance\": \"m5nts9lunnj\", \"nervous\": 1, \"appetite\": 3, \"interest\": 3, \"otherJob\": \"保密\", \"userName\": \"测试数据是什么样子\", \"exhausted\": 3, \"menopause\": [99], \"slowSpeed\": 3, \"difficulty\": 4, \"exhaustion\": \"4\", \"addressArea\": \"ilyae63xarx\", \"concentrate\": 3, \"otherCareer\": \"保密\", \"workingForm\": \"5\", \"hospitalType\": 2, \"workAutonomy\": \"m5nts9lunnj\", \"workingHours\": \"4\", \"feelingFailed\": 1, \"maritalStatus\": 2, \"otherDiseases\": [\"7\"], \"feelingWorried\": 3, \"otherSituation\": \"后视镜、\", \"sleepQuality_1\": 12, \"sleepQuality_2\": 12, \"sleepQuality_3\": 1, \"sleepQuality_4\": 2, \"sleepQuality_5\": {\"sleepQuality_5_1\": 2, \"sleepQuality_5_2\": 2, \"sleepQuality_5_3\": 2, \"sleepQuality_5_4\": 2, \"sleepQuality_5_5\": 1, \"sleepQuality_5_6\": 2, \"sleepQuality_5_7\": 2, \"sleepQuality_5_8\": 1, \"sleepQuality_5_9\": 2, \"sleepQuality_5_10\": 2}, \"sleepQuality_6\": 2, \"sleepQuality_7\": 2, \"sleepQuality_8\": 2, \"sleepQuality_9\": 2, \"officeConditions\": \"m5nts9lunnj\", \"otherWorkingForm\": \"保密\", \"regulatoryRegime\": \"m5nts9lunnj\", \"duringDysmenorrhea\": \"4\", \"exhaustionSymptoms\": [1, 2, \"om3v7mpa26k\", \"2rq5qilv2qw\", \"ej5o0fm9a7w\", \"ukyxpdr11s7\", \"emsxwl9htkr\", \"th3nu64vnkw\"], \"otherAbnormalities\": \"特别难受\", \"abnormalMenstruation\": 1, \"gynecologicalDiseases\": [\"om3v7mpa26k\", \"gr47n4v42v8\"], \"abnormalitiesManifested\": [1, 2, \"om3v7mpa26k\", \"2rq5qilv2qw\", \"ej5o0fm9a7w\", \"ukyxpdr11s7\", \"99\"], \"interpersonalRelationship\": \"m5nts9lunnj\"}, \"menopause_copy\": [99], \"otherDiseases_copy\": [\"7\"], \"gynecologicalDiseases_copy\": [\"om3v7mpa26k\", \"gr47n4v42v8\"]}";
            cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(fillJson);
            Object hasDepressionObj = jsonObject.get("hasDepression");
            cn.hutool.json.JSONObject formDTO = JSONUtil.parseObj(jsonObject.get("formDTO"));
            if (ObjectUtil.isNotNull(hasDepressionObj)) {
                log.info("表单结果数据为新表单填写,scaleResultId:{}", scaleRecord.getScaleResultId());
                continue;
            }
            Object PHQ9 = jsonObject.get("PHQ9");
            jsonObject.set("phqRes", PHQ9);
            Object GAD2 = jsonObject.get("GAD2");
            jsonObject.set("gadRes", GAD2);
            Object PSQI = jsonObject.get("PSQI");
            jsonObject.set("psqiRes", PSQI);


            setPhqMsg(jsonObject);
            setQadResMsg(jsonObject);
            setPsqiMsg(jsonObject);
            List<String> diseaseList = new ArrayList<>();

            //是否有月经问题
            Object abnormalMenstruation = formDTO.get("abnormalMenstruation");
            if (ObjectUtil.isNotNull(abnormalMenstruation)) {
                Integer abnormalMenstruationInt = Convert.toInt(abnormalMenstruation, null);
                boolean hasAm = ObjectUtil.equals(abnormalMenstruationInt, 1);
                if (hasAm) {
                    diseaseList.add("月经");
                }
                jsonObject.set("hasMenstrualIssues", hasAm ? 1 : 0);
            } else {
                jsonObject.set("hasMenstrualIssues", 0);
            }

            //是否有妇科疾病问题
            Object gdObj = formDTO.get("gynecologicalDiseases");
            if (ObjectUtil.isNotNull(gdObj)) {
                JSONArray gynecologicalDiseasesArray = (JSONArray) formDTO.get("gynecologicalDiseases");
                List<String> jdDiseasesList = gynecologicalDiseasesArray.toList(String.class);
                boolean hasGd = jdDiseasesList.contains("99");
                if (!hasGd) {
                    diseaseList.add("妇科疾病");
                    jsonObject.set("hasGynecologicalIssues", 1);
                } else {
                    jsonObject.set("hasGynecologicalIssues", 0);
                }
            } else {
                jsonObject.set("hasGynecologicalIssues", 0);
            }

            //是否有更年期症状
            Object menObj = formDTO.get("menopause");
            if (ObjectUtil.isNotNull(menObj)) {
                JSONArray menopauseArray = (JSONArray) formDTO.get("menopause");
                List<String> mDiseasesList = menopauseArray.toList(String.class);
                boolean hasMen = mDiseasesList.contains("99");
                if (!hasMen) {
                    diseaseList.add("更年期症状");
                    jsonObject.set("hasMenopause", 1);
                } else {
                    jsonObject.set("hasMenopause", 0);
                }
            } else {
                jsonObject.set("hasMenopause", 0);
            }

            setResultList(jsonObject);
            jsonObject.set("diseaseList", diseaseList);
            FormFillUpdateRequest request = new FormFillUpdateRequest();
            request.setId(scaleRecord.getScaleResultId());
            request.setFillJson(JSONUtil.toJsonStr(jsonObject));
            request.setVersion(fillDetailResponse.getVersion());
            request.setUserId(Long.valueOf(fillDetailResponse.getUserId()));
            FormFillResponse formFillResponse = customFormRemoteApiPlus.updateFormFill(request);
        }
    }

    @Override
    public void scaleResultRecommendDoctorInit(List<Long> scaleResultIds) {
        if (CollUtil.isEmpty(scaleResultIds)) {
            return;
        }
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ActivityProjectScaleRecordEntity::getScaleResultId, scaleResultIds)
                .eq(ActivityProjectScaleRecordEntity::getScaleStatus, 1)
                .eq(ActivityProjectScaleRecordEntity::getRecommendUcDoctorId, 0)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<ActivityProjectScaleRecordEntity> list = this.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            log.info("通过量表结果id查询已填量表记录数据为空，scaleResultIds:{}", scaleResultIds);
            return;
        }
        for (ActivityProjectScaleRecordEntity scaleRecord : list) {
            RecommendDoctorConfigEntity recommendDoctor = getRecommendDoctor(scaleRecord.getScaleResultId());
            if (ObjectUtil.isNotNull(recommendDoctor)) {
                scaleRecord.setRecommendUcDoctorId(recommendDoctor.getUcDoctorId());
                scaleRecord.setChangedAt(DateUtil.getCurrentDate());
                this.updateById(scaleRecord);
            }
        }
    }

    private void setRecommendDoctorInfo(String groupId, ScaleResultMessage scaleResultMessage, ActivityRecordResponse userScaleRecordInfo) {
        if (ObjectUtil.isNull(userScaleRecordInfo.getRecommendUcDoctorId())) {
            return;
        }
        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByGroupId(groupId);
        if (ObjectUtil.isNull(groupBaseInfoVO)) {
            return;
        }
        if (ObjectUtil.notEqual(groupBaseInfoVO.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            return;
        }
        Map<Long, DoctorVO> doctorVOMap = doctorService.selectMapByUcUserIds(Collections.singletonList(userScaleRecordInfo.getRecommendUcDoctorId()));
        DoctorVO doctorVO = doctorVOMap.get(userScaleRecordInfo.getRecommendUcDoctorId());
        Optional.ofNullable(doctorVO).ifPresent(doctor -> {
            scaleResultMessage.setRecommendDoctorInfoVO(
                    RecommendDoctorInfoVO.builder()
                            .doctorName(doctor.getName()).department(doctor.getDepartmentName())
                            .expertise(doctor.getExpertise()).ucDoctorId(doctor.getUcUserId())
                            .headUrl(imgUrl + prefix + doctor.getHeadUrl()).hospital(doctor.getHospitalName())
                            .title(TitleUtil.getTitle(doctor.getTitleId())).build()
            );
        });
    }

    public void pushScaleFillRemindWeChatMessage(Long projectId, Long orgId, Long patientId) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("doctorName", "健康管家");
        paramMap.put("patientId", patientId);
        paramMap.put("projectId", projectId);
        paramMap.put("orgId", orgId);
        paramMap.put("content", String.format(activityProperties.getScaleRemindJoinMsg(), "职业女性健康调查"));
        paramMap.put("targetPage", String.format(activityProperties.getActivityScaleFillPage(), projectId, orgId));
        patientRemotePlus.sendMessageNew(new TemplateMessageVO(activityProperties.getPlatformId(), activityProperties.getScaleFillRemindMsgTemplateId(), JSON.toJSONString(paramMap)));
    }

    public void pushScaleFillRemindWeChatMessageClimacteric(Long projectId, Long orgId, Long patientId,Long scaleId,Long scaleResultId,Integer phase) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("doctorName", "健康管家");
        paramMap.put("patientId", patientId);
        paramMap.put("projectId", projectId);
        paramMap.put("orgId", orgId);
        paramMap.put("content", String.format(activityProperties.getScaleRemindJoinMsg(), "更年期健康调查"));
        if (ObjectUtil.isNotNull(phase) && phase!=1) {
            paramMap.put("targetPage", String.format(activityProperties.getActivityScaleFillClimactericPage(), scaleId, scaleResultId));
        }else{
            paramMap.put("targetPage", String.format(activityProperties.getActivityScaleFillPage(), projectId, orgId));
        }
        log.info("准备发送微信模板消息，参数内容：paramMap={}", JSON.toJSONString(paramMap));
        patientRemotePlus.sendMessageNew(new TemplateMessageVO(activityProperties.getPlatformId(), activityProperties.getScaleFillRemindMsgTemplateId(), JSON.toJSONString(paramMap)));
    }

    public void pushScaleFillRemindWeChatMessageThirdParty(Long patientId, Long scaleId, Long scaleResultId) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("doctorName", "医生助手");
        paramMap.put("patientId", patientId);
        paramMap.put("content", activityProperties.getThirdPartyScaleRemindJoinMsg());
        paramMap.put("targetPage", String.format(activityProperties.getActivityScaleFillClimactericPage(), scaleId, scaleResultId));
        log.info("准备发送三方量表微信模板消息，参数内容：paramMap={}", JSON.toJSONString(paramMap));
        patientRemotePlus.sendMessageNew(new TemplateMessageVO(activityProperties.getPlatformId(), activityProperties.getScaleFillRemindMsgTemplateId(), JSON.toJSONString(paramMap)));
    }

    private void sendScaleNotFillReminderMqMsg(Long ucUserId) {
        try {
            Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(ucUserId);
            PatientVO patientVO = patientVOResult.getData();
            if (ObjectUtil.isNull(patientVO)) {
                log.error("推送量表未填提醒,患者不存在");
                return;
            }
            List<ActivityProjectPatientEntity> bindList = activityProjectPatientService.getBindList(AccountTypeEnum.PATIENT.getValue(), patientVO.getUcUserId());
            if (CollUtil.isEmpty(bindList)) {
                log.info("活动用户患者不存在,ucPatientId:{}", patientVO.getUcUserId());
                return;
            }
            List<ActivityProjectPatientEntity> projectPatientEntities = bindList.stream().filter(a -> (ObjectUtil.equals(a.getProjectId(), ActivityEnum.WORK_WOMEN.getId()) || Objects.equals(a.getProjectId(), ActivityEnum.WORKING_WOMEN_REACH.getId()))).collect(Collectors.toList());
            if (CollUtil.isEmpty(projectPatientEntities)) {
                log.info("患者非职业女性活动用户,ucPatientId:{}", patientVO.getUcUserId());
                return;
            }
            ActivityProjectPatientEntity activityProjectPatientEntity = projectPatientEntities.stream().findFirst().get();
            ScaleReminderMqMsg scaleReminderMqMsg = ScaleReminderMqMsg.builder()
                    .ucPatientId(patientVO.getUcUserId()).patientId(patientVO.getId())
                    .projectId(activityProjectPatientEntity.getProjectId())
                    .orgId(activityProjectPatientEntity.getOrgId()).build();
            log.info("发送职业女性患者未填量表提醒mq,mqParam:{}", JSONUtil.toJsonStr(scaleReminderMqMsg));
            mqMessageHandler.sendSelfDefineDelayMsg(activityProperties.getProWomenScaleNotFilledRemindTopic(), null, activityProperties.getProWomenScaleNotFilledRemindDelaySeconds(), scaleReminderMqMsg);
        } catch (Exception e) {
            log.error("发送量表未填提醒mq异常", e);
        }
    }
    @Override
    public void sendScaleNotFillReminderMqMsgForClimacteric(Long ucUserId,Long scaleId,Integer phase) {
        String topic = activityProperties.getClimactericScaleNotFilledRemindTopic();
        String redisKey = String.format("mq:scale:reminder:lock:%s:%d", topic, ucUserId);

        // 加锁：一天内相同 topic + ucUserId 不重复发送
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", finishRedisTime, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            log.info("MQ 已发送过（患者:{}，topic:{}），今日不重复发送", ucUserId, topic);
            return;
        }
        try {
            Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(ucUserId);
            PatientVO patientVO = patientVOResult.getData();
            if (ObjectUtil.isNull(patientVO)) {
                log.error("推送量表未填提醒,患者不存在");
                return;
            }
 /*           List<ActivityProjectPatientEntity> bindList = activityProjectPatientService.getBindList(AccountTypeEnum.PATIENT.getValue(), patientVO.getUcUserId());
            if (CollUtil.isEmpty(bindList)) {
                log.info("活动用户患者不存在,ucPatientId:{}", patientVO.getUcUserId());
                return;
            }
            List<ActivityProjectPatientEntity> projectPatientEntities = bindList.stream().filter(a -> ObjectUtil.equals(a.getProjectId(), activityProperties.getClimactericProjectId())).collect(Collectors.toList());
            if (CollUtil.isEmpty(projectPatientEntities)) {
                log.info("患者非更年期用户,ucPatientId:{}", patientVO.getUcUserId());
                return;
            }
            ActivityProjectPatientEntity activityProjectPatientEntity = projectPatientEntities.stream().findFirst().get();*/
            ScaleReminderMqMsg scaleReminderMqMsg = ScaleReminderMqMsg.builder()
                    .ucPatientId(patientVO.getUcUserId()).patientId(patientVO.getId())
                    .projectId(activityProperties.getClimactericProjectId())
                    .scaleId(scaleId)
                    .phase(phase)
                    .orgId(activityProperties.getClimactericOrgId()).build();
            log.info("发送更年期患者未填量表提醒mq,mqParam:{}", JSONUtil.toJsonStr(scaleReminderMqMsg));
            mqMessageHandler.sendSelfDefineDelayMsg(activityProperties.getClimactericScaleNotFilledRemindTopic(), null, activityProperties.getClimactericScaleNotFilledRemindDelaySeconds(), scaleReminderMqMsg);
        } catch (Exception e) {
            log.error("发送量表未填提醒mq异常", e);
        }
    }

    private void setPhqMsg(cn.hutool.json.JSONObject fillJsonObj) {
        Object phqResObj = fillJsonObj.get("phqRes");
        Integer phqRes = Convert.toInt(phqResObj, null);
        cn.hutool.json.JSONObject formDTO = JSONUtil.parseObj(fillJsonObj.get("formDTO"));
        Integer difficulty = (Integer) formDTO.get("difficulty");
        String phqMsg = StrUtil.EMPTY;
        //根据phqRes和formDTO.difficulty判断：
        if (phqRes < 5) {
            phqMsg = "显示没有抑郁问题。";
        } else if (phqRes >= 5 && phqRes < 10) {
            phqMsg = "显示可能有轻微抑郁倾向。";
        } else if (phqRes >= 10 && phqRes < 15) {
            if (difficulty == 3 || difficulty == 4) {
                phqMsg =
                        "显示有中度抑郁倾向，请及时寻求专业人员的咨询和帮助，并且对你的工作和生活带来了较为严重的影响，请及时去专业机构检查治疗。";
            } else {
                phqMsg = "显示有中度抑郁倾向，请及时寻求专业人员的咨询和帮助。";
            }
        } else if (phqRes >= 15) {
            if (difficulty == 3 || difficulty == 4) {
                phqMsg += "显示有较为严重的抑郁情绪，并且对你的工作和生活带来了较为严重的影响，请及时去专业机构检查治疗。";
            } else {
                phqMsg = "显示有较为严重的抑郁情绪，请及时到专业机构进行综合治疗。";
            }
        }
        fillJsonObj.set("phqMsg", phqMsg);
        fillJsonObj.set("hasDepression", phqRes > 4 ? 1 : 0);
    }

    private void setQadResMsg(cn.hutool.json.JSONObject fillJsonObj) {
        Object gadResObj = fillJsonObj.get("gadRes");
        Integer gadRes = Convert.toInt(gadResObj, null);
        String gadMsg = StrUtil.EMPTY;
        //根据gadRes 判断
        if (gadRes < 3) {
            gadMsg = "显示没有焦虑问题。";
        } else if (gadRes >= 3 && gadRes < 5) {
            gadMsg = "显示存在焦虑问题。";
        } else if (gadRes >= 5) {
            gadMsg = "显示存在中重度焦虑问题。";
        }
        fillJsonObj.set("gadMsg", gadMsg);
        fillJsonObj.set("hasAnxiety", gadRes > 2 ? 1 : 0);
    }

    private void setPsqiMsg(cn.hutool.json.JSONObject fillJsonObj) {
        Object psqiResObj = fillJsonObj.get("psqiRes");
        Integer psqiRes = Convert.toInt(psqiResObj, null);
        String psqiMsg = StrUtil.EMPTY;
        if (psqiRes <= 5) {
            psqiMsg = "显示睡眠质量很好。";
        } else if (psqiRes <= 10) {
            psqiMsg = "显示睡眠质量还行。";
        } else if (psqiRes <= 15) {
            psqiMsg = "显示睡眠质量一般。";
        } else {
            psqiMsg = "显示睡眠质量很差。";
        }
        fillJsonObj.set("psqiMsg", psqiMsg);
        fillJsonObj.set("hasSleepIssues", psqiRes > 10 ? 1 : 0);
    }

    private void setResultList(cn.hutool.json.JSONObject fillJsonObj) {
        List<cn.hutool.json.JSONObject> objects = new ArrayList<>();
        cn.hutool.json.JSONObject a = new cn.hutool.json.JSONObject();
        a.set("label", "PHQ-9");
        a.set("value", fillJsonObj.get("phqRes"));
        a.set("tips", fillJsonObj.get("phqMsg"));
        cn.hutool.json.JSONObject b = new cn.hutool.json.JSONObject();
        b.set("label", "GAD2");
        b.set("value", fillJsonObj.get("gadRes"));
        b.set("tips", fillJsonObj.get("gadMsg"));
        cn.hutool.json.JSONObject c = new cn.hutool.json.JSONObject();
        c.set("label", "PSQI");
        c.set("value", fillJsonObj.get("psqiRes"));
        c.set("tips", fillJsonObj.get("psqiMsg"));
        objects.add(a);
        objects.add(b);
        objects.add(c);
        fillJsonObj.set("resultList", objects);
    }

    @Override
    public Integer getQueryTaskScaleCount(ActivityOrgQueryRequest request) {
        log.info("getQueryTaskScaleCount request:{}", JSONObject.toJSONString(request));
        Ensure.that(request).isNotNull().orThrowBusinessException("参数不能为空");
        if (request.getStartTime() == null || request.getEndTime() == null) {
            request.setStartTime(cn.hutool.core.date.DateUtil.beginOfDay(new Date()));
            request.setEndTime(cn.hutool.core.date.DateUtil.endOfDay(new Date()));
        }
        // 1.查询当前账号的数据权限
        Set<Long> hasAuthOrgIds = activityProjectOrgService.checkAndGetUserOrgIds(request.getOperatorId(), request.getOrgId());
        if (CollectionUtil.isEmpty(hasAuthOrgIds)) {
            return 0;
        }
        // 2.查询数据
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectScaleRecordEntity::getProjectId, ActivityEnum.WORK_WOMEN.getId())
                .in(ActivityProjectScaleRecordEntity::getOrgId, hasAuthOrgIds)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .eq(ActivityProjectScaleRecordEntity::getScaleStatus, 1)
                .between(ActivityProjectScaleRecordEntity::getWritingAt, request.getStartTime(), request.getEndTime());
        return this.baseMapper.selectCount(queryWrapper);
    }

    /**
     * 分页查询机构的问卷填写情况详情
     *
     * @param surveyDetailRequest
     * @author liuqiuyi
     * @date 2025/4/23 15:12
     */
    @Override
    public PageResult<SurveyDetailResponse> pageQuerySurveyDetail(SurveyDetailRequest surveyDetailRequest) {
        log.info("分页查询机构的问卷填写情况详情,参数为:{}", JSONUtil.toJsonStr(surveyDetailRequest));
        // 1.权限校验
        Set<Long> hasAuthOrgIds = activityProjectOrgService.checkAndGetUserOrgIds(surveyDetailRequest.getOperateId(), surveyDetailRequest.getOrgId());
        surveyDetailRequest.setOrgIds(hasAuthOrgIds);
        // 2.根据条件查询填写情况
        Page<SurveyDetailResponse> entityPage = new Page<>(surveyDetailRequest.getPageNo(), surveyDetailRequest.getPageSize());
        Page<SurveyDetailResponse> surveyDetailResponsePage = baseMapper.pageQuerySurveyDetail(entityPage, surveyDetailRequest);
        List<SurveyDetailResponse> surveyDetailResponsePageRecords = surveyDetailResponsePage.getRecords();
        if (CollUtil.isEmpty(surveyDetailResponsePageRecords)) {
            log.info("未查询到机构的问卷填写情况详情,参数为:{}", JSONUtil.toJsonStr(surveyDetailRequest));
            return new PageResult<>(Lists.newArrayList(), 0, surveyDetailRequest.getPageSize(), surveyDetailRequest.getPageNo());
        }
        // 3.设置填写状态名称
        surveyDetailResponsePageRecords.forEach(surveyDetailResponse -> {
            if (Objects.nonNull(surveyDetailResponse.getScaleStatus())) {
                surveyDetailResponse.setScaleStatusName(ScaleStatusV2Enum.getByValue(surveyDetailResponse.getScaleStatus()).getDescription());
            } else {
                surveyDetailResponse.setScaleStatusName(ScaleStatusV2Enum.NOT_FILLED.getDescription());
            }
            if (ObjectUtil.notEqual(ScaleStatusV2Enum.WRITE_FINISH.getValue(), surveyDetailResponse.getScaleStatus())) {
                surveyDetailResponse.setCompleteSurveyTime(null);
            }
        });
        return new PageResult<>(surveyDetailResponsePageRecords, (int) surveyDetailResponsePage.getTotal(), surveyDetailRequest.getPageSize(), surveyDetailRequest.getPageNo());
    }

    @Override
    public GroupBaseInfoVO menopauseConsultDoctor(BindDoctorRequest request) {
        Ensure.that(request.getUcDoctorId()).isNotNull().orThrowBusinessException("医生id不能为空");
        log.info("项目咨询推荐医生,param:{}", JSONUtil.toJsonStr(request));
        String key = RedisKeyGenerator.genPatientConsultRecommendDoctorLock(request.getUcPatientId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.MINUTES);
        GroupBaseInfoVO vo = new GroupBaseInfoVO();
        if (absent == null || !absent) {
            return vo;
        }
        try {
            PatientVO patientVO = patientService.selectOneByUcUserId(request.getUcPatientId()).getData();
            if (Objects.isNull(patientVO)) {
                throw new BusinessException("获取患者信息失败");
            }
            DoctorEntity doctorEntity = doctorService.getDoctorByUcUserId(request.getUcDoctorId());
            if (Objects.isNull(doctorEntity)) {
                throw new BusinessException("获取医生信息失败");
            }
            Integer source = ucUserSourceRelation.get(request.getProjectCode());
            if (Objects.isNull(source)){
                //默认更年期
                throw new BusinessException("项目来源不存在");
            }
            request.setBindSource(source);
            if (Objects.equals(request.getProjectCode(),ActivityEnum.WORKING_WOMEN_REACH.getCode())){
                request.setBindBusinessType(ActivityUserBindSourceEnum.NOTE_REACH.getCode());
            }else {
                request.setBindBusinessType(ActivityUserBindSourceEnum.SCAN_BINDING_DOCTOR.getCode());
            }

            //创建医患绑定关系、三方群(返回医患群聊ID)
            String groupId = patientRemotePlus.bindDoctorWithSource(request);
            vo.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            vo.setGroupId(groupId);
//            PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatIdByGroupType(request.getUcPatientId(), request.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());

            // 初始化项目医患绑定关系表
            this.updateBindStatus(patientVO, doctorEntity, groupId, request.getProjectCode());

            // 发送量表结果
            UserSendGnqScaleResultMqMsg userSendGnqScaleResultMqMsg = new UserSendGnqScaleResultMqMsg();
            userSendGnqScaleResultMqMsg.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            userSendGnqScaleResultMqMsg.setUcPatientId(request.getUcPatientId());
            userSendGnqScaleResultMqMsg.setUcDoctorId(request.getUcDoctorId());
            userSendGnqScaleResultMqMsg.setProjectCode(request.getProjectCode());
            mqMessageHandler.sendMsg(sendGnqScaleResultTopic, null, userSendGnqScaleResultMqMsg);

            return vo;
        } finally {
            redisTemplate.delete(key);
        }
    }

    private void updateBindStatus(PatientVO patientVO, DoctorEntity doctorEntity, String groupId, String Code) {
        // 初始化project_patient_info 医生团队绑定患者记录表
        DoctorTeamPatientInfoDTO dto = new DoctorTeamPatientInfoDTO();
        dto.setUcPatientId(patientVO.getUcUserId());
        ActivityManageInfoResponse project = activityProjectManageService.getByCode(Code);
        dto.setProjectId(project.getProjectId());
        dto.setBindType(AccountTypeEnum.DOCTOR.getValue());
        dto.setBindDoctorId(doctorEntity.getId());

        List<Integer> bindStatus = Arrays.asList(ActivityBindStatusEnum.PENDING_BINDING.getValue(), ActivityBindStatusEnum.BINDING_IN_PROGRESS.getValue(), ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue());
        LambdaQueryWrapper<ProjectPatientInfoEntity> queryWrapper = Wrappers.<ProjectPatientInfoEntity>lambdaQuery()
                .eq(ProjectPatientInfoEntity::getUcPatientId, dto.getUcPatientId())
                .eq(ProjectPatientInfoEntity::getProjectId, dto.getProjectId())
                .in(ProjectPatientInfoEntity::getBindStatus, bindStatus)
                .orderByDesc(ProjectPatientInfoEntity::getId);
        List<ProjectPatientInfoEntity> list = projectPatientInfoService.list(queryWrapper);
        if (CollUtil.isNotEmpty(list)) {
            log.info("该患者已经绑定成功，list:{}", JSONObject.toJSONString(list));
            try {
                // 判断是否需要发起免费的患者发起的问诊
                ProjectPatientInfoEntity projectPatientInfoEntity = list.get(0);
                CureConsultResponse cureConsult = cureRemotePlus.getCureConsultById(projectPatientInfoEntity.getConsultId());
                if (cureConsult == null || Objects.equals(cureConsult.getConsultStatus(), CommonConsultStatusEnum.DOCTOR_ACCEPT_TIMEOUT_FINISHED.getValue())
                        || Objects.equals(cureConsult.getConsultStatus(), CommonConsultStatusEnum.DOCTOR_REJECT_FINISHED.getValue())) {
                    // 当没有问诊id  或者查询到的问诊未接诊时 才继续发起免费问诊  并更新项目患者信息表
                    CureConsultVO patientStartFreeConsult = cureRemotePlus.createPatientStartFreeConsult(doctorEntity.getUcUserId(), patientVO.getUcUserId(), groupId);
                    log.info("发起免费问诊成功，开始更新问诊id到 projectPatientInfo  projectPatientInfoId={}, patientStartFreeConsult:{}",projectPatientInfoEntity.getId(), JSONObject.toJSONString(patientStartFreeConsult));
                    if (patientStartFreeConsult != null) {
                        projectPatientInfoEntity.setConsultId(patientStartFreeConsult.getConsultId());
                        projectPatientInfoService.updateById(projectPatientInfoEntity);
                    }
                }
            } catch (Exception e) {
                log.error("扫码处理更新发起免费问诊异常", e);
            }
            return;
        }

        // 发起免费问诊 患者发起
        Long consultId = 0L;
        try {
            CureConsultVO patientStartFreeConsult = cureRemotePlus.createPatientStartFreeConsult(doctorEntity.getUcUserId(), patientVO.getUcUserId(), groupId);
            consultId = patientStartFreeConsult == null ? 0L : patientStartFreeConsult.getConsultId();
        } catch (Exception e) {
            log.error("扫码处理保存发起免费问诊异常", e);
        }
        DoctorEntity doctor = doctorService.getById(dto.getBindDoctorId());
        ProjectPatientInfoEntity entity = ProjectPatientInfoEntity.builder()
                .ucPatientId(dto.getUcPatientId())
                .projectId(dto.getProjectId())
                .bindStatus(ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue())
                .bindType(dto.getBindType())
                .pickTime(new Date())
                .bindDoctorId(dto.getBindDoctorId())
                .bindUcDoctorId(doctor.getUcUserId())
                .consultId(consultId)
                .bindTime(new Date()).build();

        log.info("患者绑定医生个人，projectPatientInfo entity:{}", JSONObject.toJSONString(entity));
        projectPatientInfoService.save(entity);
    }

    @Override
    public Long getCityIdByUserAndProject(ActivityRecordPageRequest request) {
        log.info("查询量表结果填写城市id，req:{}", JSONObject.toJSONString(request));
        if (StringUtils.isBlank(request.getProjectCode()) || Objects.isNull(request.getUcUserId())) {
            log.error("获取城市id失败,参数不能为空");
            return null;
        }
        ActivityManageInfoResponse project = activityProjectManageService.getByCode(request.getProjectCode());
        if (Objects.isNull(project)) {
            return null;
        }
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectScaleRecordEntity::getProjectId, project.getProjectId())
                .eq(ActivityProjectScaleRecordEntity::getUcUserId, request.getUcUserId())
                .eq(Objects.nonNull(request.getUserType()), ActivityProjectScaleRecordEntity::getUserType, request.getUserType())
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt)
                .last("limit 1");
        ActivityProjectScaleRecordEntity entity = this.baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(entity) || entity.getScaleResultId().equals(0L)) {
            return null;
        }
        return this.getCityIdFromScaleResult(entity.getScaleResultId());
    }

    @Override
    public List<ActivityProjectScaleRecordEntity> queryScaleRecordByPatientDoctorStatus(Long patientId, Long doctorId, Long scaleId, Integer userType, Integer status, Long projectId, Long orgId) {
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = Wrappers.<ActivityProjectScaleRecordEntity>lambdaQuery()
                .eq(Objects.nonNull(scaleId), ActivityProjectScaleRecordEntity::getScaleId, scaleId)
                .eq(Objects.nonNull(patientId), ActivityProjectScaleRecordEntity::getPatientId, patientId)
                .eq(Objects.nonNull(doctorId), ActivityProjectScaleRecordEntity::getDoctorId, doctorId)
                .eq(Objects.nonNull(userType), ActivityProjectScaleRecordEntity::getUserType, userType)
                .eq(Objects.nonNull(status), ActivityProjectScaleRecordEntity::getScaleStatus, status)
                .eq(Objects.nonNull(projectId), ActivityProjectScaleRecordEntity::getProjectId, projectId)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ActivityProjectScaleRecordEntity::getChangedAt);
        return this.list(queryWrapper);
    }

    @Override
    public void sendGnqScaleResultToMsg(Integer groupType, Long ucPatientId, Long ucDoctorId, Long scaleRecordId, String projectCode) {
        if (Objects.isNull(groupType) || Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            log.info("发送更年期结果消息参数异常groupType：{} ucPatientId：{} ucDoctorId：{} scaleRecordId：{}", groupType, ucPatientId, ucDoctorId, scaleRecordId);
            return;
        }

        String key = RedisKeyGenerator.genSendGnqScaleResultMsgLock(groupType, ucPatientId, ucDoctorId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 5, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("发送更年期结果消息正在发放中");
            return ;
        }

        PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, groupType);
        if (Objects.isNull(patientGroupChatIdDTO)) {
            log.error("患者群聊不存在groupType：{} ucPatientId:{} ucDoctorId:{}", groupType, ucPatientId, ucPatientId);
            return;
        }
        String groupId = null;
        if (Objects.equals(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()) && Objects.nonNull(patientGroupChatIdDTO.getPrivateGroupId())) {
            //团队渠道发送患者私聊群
            groupId = patientGroupChatIdDTO.getPrivateGroupId();
        } else if (Objects.equals(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()) && Objects.nonNull(patientGroupChatIdDTO.getGroupId())) {
            // 个人渠道发送三方群
            groupId = patientGroupChatIdDTO.getGroupId();
        }
        if (StringUtils.isBlank(groupId)) {
            log.error("发放对应群聊不存在groupType：{} ucPatientId:{} ucDoctorId:{}", groupType, ucPatientId, ucPatientId);
            return;
        }
        // 是否发放过消息
        GroupLastLimitChatRecordDTO recordDTO = new GroupLastLimitChatRecordDTO();
        recordDTO.setGroupId(groupId);
        recordDTO.setMsgTypeList(Collections.singletonList(MsgTypeEnum.SCALE_RESULTS_CARD.getBusinessType()));
        recordDTO.setLimit(1);
        List<NormalMessageVO> groupLastLimitChatRecords = imRemotePlus.getGroupLastLimitChatRecords(recordDTO);
        if (CollUtil.isNotEmpty(groupLastLimitChatRecords)) {
            log.info("群聊已经发送过量表卡片消息,groupId:{},msgId:{}", groupId, groupLastLimitChatRecords.stream().findFirst().get().getMsgId());
            return;
        }
        //查询项目信息
        if (StringUtils.isBlank(projectCode)){
            projectCode = ActivityEnum.CLIMACTERIC.getCode();
        }
        ActivityManageInfoResponse manageActivity = activityProjectManageService.getByCode(projectCode);
        if (Objects.isNull(manageActivity)) {
            log.info("项目不存在:{}", projectCode);
            return;
        }
        ActivityProjectOrgEntity activityProjectOrgEntity = activityProjectOrgService.queryOneOrgByProjectId(manageActivity.getId());
        if (Objects.isNull(activityProjectOrgEntity)) {
            log.info("项目机构不存在:{}", manageActivity.getId());
            return;
        }

        ScaleResultMessage scaleResultMessage = new ScaleResultMessage();
        scaleResultMessage.setUcPatientId(StrUtil.toString(ucPatientId));
        scaleResultMessage.setProjectId(StrUtil.toString(manageActivity.getId()));
        scaleResultMessage.setOrgId(StrUtil.toString(activityProjectOrgEntity.getId()));
        Map<Long, DoctorVO> doctorVOMap = doctorService.selectMapByUcUserIds(Collections.singletonList(ucDoctorId));
        DoctorVO doctorVO = doctorVOMap.get(ucDoctorId);
        Optional.ofNullable(doctorVO).ifPresent(doctor -> {
            scaleResultMessage.setRecommendDoctorInfoVO(
                    RecommendDoctorInfoVO.builder()
                            .doctorName(doctor.getName()).department(doctor.getDepartmentName())
                            .expertise(doctor.getExpertise()).ucDoctorId(doctor.getUcUserId())
                            .headUrl(imgUrl + prefix + doctor.getHeadUrl()).hospital(doctor.getHospitalName())
                            .title(TitleUtil.getTitle(doctor.getTitleId())).build()
            );
        });
        Long scaleResultId = scaleRecordId;
        if (Objects.isNull(scaleResultId)){
            Long doctorId = doctorVO.getId();
            List<PatientEntity> patientEntities = patientService.selectByUcUserId(ucPatientId);
            if (CollectionUtils.isEmpty(patientEntities)||Objects.isNull(patientEntities.get(0))){
                return;
            }
            PatientEntity patientEntity = patientEntities.get(0);
            Long patientId = patientEntity.getId();
            Long scaleId = finishScaleId;
            if (CollectionUtils.isNotEmpty(manageActivity.getScaleIds())){
                scaleId = manageActivity.getScaleIds().get(0);
            }
            List<ActivityProjectScaleRecordEntity> activityProjectScaleRecordEntities = queryScaleRecordByPatientDoctorStatus(patientId, null, scaleId, 1, ScaleStatusEnum.WRITE.getValue(), manageActivity.getId(), activityProjectOrgEntity.getId());
            if (CollectionUtils.isEmpty(activityProjectScaleRecordEntities)){
                return;
            }
            ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = activityProjectScaleRecordEntities.get(0);
            if (Objects.isNull(activityProjectScaleRecordEntity)){
                return;
            }
            scaleResultId = activityProjectScaleRecordEntity.getScaleResultId();
        }
        log.info("查询量表结果:{}",scaleResultId);
        if (Objects.isNull(scaleResultId)){
            log.info("量表未填写");
            return;
        }
        FormFillDetailResponse detailResponse = customFormRemoteApiPlus.getFormFillById(scaleResultId);
        cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(detailResponse.getFillJson());

        ProfessionalWomenScaleResult professionalWomenScaleResult = new ProfessionalWomenScaleResult();
        professionalWomenScaleResult.setScaleResultId(scaleResultId);
        professionalWomenScaleResult.setScaleResultUrl(String.format(activityProperties.getScaleResultUrlConfig(), detailResponse.getFormId(), scaleResultId));
        professionalWomenScaleResult.setResultList(JSONUtil.parseArray(jsonObject.get("resultList")).toList(ScaleResultBaseInfo.Item.class));
        Object diseaseListRaw = jsonObject.get("diseaseList");
        // 默认空列表
        List<String> diseaseList = CollUtil.newArrayList();
        if (diseaseListRaw != null) {
            diseaseList = JSONUtil.parseArray(diseaseListRaw).toList(String.class);
        }
        professionalWomenScaleResult.setDiseaseList(diseaseList);


        //心理健康问题
        String hasAnxiety = jsonObject.getStr(ScaleConstant.HAS_ANXIETY);
        String hasSleepIssues = jsonObject.getStr(ScaleConstant.HAS_SLEEP_ISSUES);
        String hasDepression = jsonObject.getStr(ScaleConstant.HAS_DEPRESSION);
        String tempTips = StrUtil.EMPTY;
        if (StrUtil.equals(hasAnxiety, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasSleepIssues, ScaleConstant.ISSUES_RESULT)
                || StrUtil.equals(hasDepression, ScaleConstant.ISSUES_RESULT)) {
            tempTips = "同时";
        }

        if (CollUtil.isNotEmpty(diseaseList)) {
            professionalWomenScaleResult.setThereMayBeIssues(String.format(ScaleConstant.THERE_MAY_BE_ISSUES_COPYWRITING, tempTips, String.join("、", diseaseList)));
        }
        FormDetailResponse formDetailResponse = customFormRemoteApiPlus.getFormById(detailResponse.getFormId());
        professionalWomenScaleResult.setScaleResultTitle(Optional.ofNullable(formDetailResponse).map(FormDetailResponse::getFormName).orElse(StrUtil.EMPTY));
        scaleResultMessage.setProfessionalWomenScaleResult(professionalWomenScaleResult);

        if (BooleanUtil.isTrue(activityProperties.getSendGnqScaleResultCardMsgSwitch())) {
            DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
            Long bdUcUserIdByDoctorId = bdRemotePlus.getBdUcUserIdByDoctorId(ucDoctorId);
            if (Objects.equals(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())){
                // 患者私聊群，患者不可见
                if (Objects.isNull(bdUcUserIdByDoctorId)){
                    //患者私聊群没有bd，不推送
                    return;
                }
                String emUserId = UserUtil.getEmUserId(bdUcUserIdByDoctorId, UserTypeEnum.ASSISTANT);
                directedMessageDTO.setUsers(Collections.singletonList(emUserId));
            }else if (Objects.equals(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())){
                // 三方群
                String emDoctorUserId = UserUtil.getEmUserId(ucDoctorId, UserTypeEnum.DOCTOR);
                String emPatientUserId = UserUtil.getEmUserId(ucPatientId, UserTypeEnum.PATIENT);
                List<String> emUserIds = new ArrayList<>();
                emUserIds.add(emDoctorUserId);
                emUserIds.add(emPatientUserId);
                directedMessageDTO.setUsers(emUserIds);
            }
            directedMessageDTO.setFrom(ImAdminEnum.EM_ADMIN.getValue());
            directedMessageDTO.setTo(groupId);
            directedMessageDTO.setMsgType(MsgTypeEnum.SCALE_RESULTS_CARD.getBusinessType());
            directedMessageDTO.setData(BeanUtil.beanToMap(scaleResultMessage));
//            String sendKey = RedisKeyGenerator.genInitSendGnqMsgImCardEntityLock(scaleResultId, ucPatientId, ucDoctorId);
//            boolean redisBoolean = RedissLockUtil.tryLock(sendKey, TimeUnit.SECONDS, 0, 5);
//            log.info("初始化发放更年期量表结果，新增锁:{} redisBoolean:{}", sendKey, redisBoolean);
//            if (!redisBoolean) {
//                log.warn("初始化发放更年期量表结果已进行");
//                return;
//            }

            MsgVO msgVO = imRemotePlus.sendDirectedMessage(directedMessageDTO);
            log.info("更年期发送量表卡片定向消息,msgId:{}", msgVO.getMsgId());
        }
    }

    @Override
    public ActivityRecordResponse saveDoctorScaleRecord(ActivityProjectScaleRecordPushRequest request) {
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.getByCode(request.getProjectCode());
        //初始化一份空的表单内容
        FormFillAddRequest formFillAddRequest = new FormFillAddRequest()
                .setFormId(request.getScaleId())
                .setFormVersion(request.getScaleVersion());
        formFillAddRequest.setFillJson("{}");
        FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = new ActivityProjectScaleRecordEntity()
                .setProjectId(Optional.ofNullable(activityManageInfoResponse).map(ActivityManageInfoResponse::getProjectId).orElse(null))
                .setDoctorId(request.getDoctorId())
                .setPatientId(request.getPatientId())
                .setPushUcUserId(request.getPushUcUserId())
                .setPushUserType(request.getPushUserType())
                .setScaleId(request.getScaleId())
                .setScaleResultId(response.getId())
                .setImGroupId(request.getGroupId())
                .setCreatedBy(request.getPushUcUserId())
                .setCreatedAt(new Date())
                .setChangedBy(request.getPushUcUserId())
                .setChangedAt(new Date())
                .setOrgId(activityManageInfoResponse.getOrgId())
                .setUserType(AccountTypeEnum.DOCTOR.getValue());


        // 设置就诊人ID
        Long ucDoctorId = doctorService.getUcDoctorIdByDoctorId(request.getDoctorId());
        Long ucPatientId = patientService.getUcPatientIdByPatientId(request.getPatientId());
        PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfo(ucPatientId, ucDoctorId, PatientProfileBusinessDTO.SORT_TYPE_SELF, request.getPatientId());
        activityProjectScaleRecordEntity.setPatientProfileId(info.getPatientProfileId());

        activityProjectRecordService.save(activityProjectScaleRecordEntity);
        log.info("保存医生量表成功，activityProjectScaleRecordEntity：{}",activityProjectScaleRecordEntity);
        return Optional.ofNullable(activityProjectScaleRecordEntity).map(item -> BeanUtil.copyProperties(item, ActivityRecordResponse.class)).orElse(null);
    }

    @Override
    public Long getProjectScaleRecordResultId(Long scaleId, Long projectId, Long patientId) {
        try {
            LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = Wrappers.<ActivityProjectScaleRecordEntity>lambdaQuery()
                    .eq(ActivityProjectScaleRecordEntity::getScaleId, scaleId)
                    .eq(ActivityProjectScaleRecordEntity::getPatientId, patientId)
                    .eq(Objects.nonNull(projectId), ActivityProjectScaleRecordEntity::getProjectId, projectId)
                    .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                    .orderByDesc(ActivityProjectScaleRecordEntity::getId);
            List<ActivityProjectScaleRecordEntity> list = this.list(queryWrapper);
            if (CollectionUtils.isEmpty(list)){
                return null;
            }
            ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = list.get(0);
            return activityProjectScaleRecordEntity.getScaleResultId();
        } catch (Exception e) {
            log.error("查询量表结果id失败scaleId：{} projectId：{}", scaleId, projectId);
            return null;
        }
    }

    @Override
    public ActivityRecordResponse getUserScaleRecordInfoForPatient(ActivityRecordInfoRequest request) {
        Long ucPatientId = UserUtil.getUserId();
        log.info("患者端获取用户量表记录 ucPatientId:{} getUserScaleRecordInfo:{}", ucPatientId, JSONObject.toJSONString(request));
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();

        //如果是特殊模板，直接根据患者信息进行查询
        Boolean checkIfProtocolBoolean = checkIfProtocolSyndromeSpecial(request.getScaleId().toString());
        if (Boolean.TRUE.equals(checkIfProtocolBoolean)){
            //根据ucUserId获取患者信息
            PatientVO patientVO = patientRemotePlus.selectByUcUserId(request.getUcUserId());
            if (Objects.isNull(patientVO)){
                return null;
            }
            queryWrapper.eq(ActivityProjectScaleRecordEntity::getScaleId, request.getScaleId())
                    .eq(ActivityProjectScaleRecordEntity::getPatientId, patientVO.getId())
                    .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                    .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt)
                    .last("limit 1");
        }else {
            queryWrapper.eq(ObjectUtil.isNotNull(request.getUcUserId()), ActivityProjectScaleRecordEntity::getUcUserId, request.getUcUserId())
                    .eq(ObjectUtil.isNotNull(request.getProjectId()), ActivityProjectScaleRecordEntity::getProjectId, request.getProjectId())
                    .eq(ObjectUtil.isNotNull(request.getScaleId()), ActivityProjectScaleRecordEntity::getScaleId, request.getScaleId())
                    .eq(ObjectUtil.isNotNull(request.getOrgId()), ActivityProjectScaleRecordEntity::getOrgId, request.getOrgId())
                    .eq(ObjectUtil.isNotNull(request.getScaleResultId()), ActivityProjectScaleRecordEntity::getScaleResultId, request.getScaleResultId())
                    .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                    .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt)
                    .last("limit 1");
        }

        ActivityProjectScaleRecordEntity recordEntity = this.baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(recordEntity)) {
            return null;
        }
        // 处理 新增逻辑   项目码进来已填写的状态处理
        ActivityRecordResponse activityRecordResponse = BeanUtil.copyProperties(recordEntity, ActivityRecordResponse.class);
        if (ActivityScaleStatusEnum.isFilled(activityRecordResponse.getScaleStatus())) {
            SkipFlagInfoVO skipFlagInfoVO = this.commonHandleSkipByBindInfo(activityRecordResponse.getProjectId(), ucPatientId);
            activityRecordResponse.setSkipFlagInfoVO(skipFlagInfoVO);
        }
        if (Objects.nonNull(activityRecordResponse.getProjectId())) {
            ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.queryActivityManageInfoByProjectId(activityRecordResponse.getProjectId());
            if (Objects.nonNull(activityManageInfoResponse)){
                activityRecordResponse.setProjectCode(activityManageInfoResponse.getProjectCode());
            }
        }

        return activityRecordResponse;
    }

    /**
     * 1、查询最近一次扫码记录 根据医生个人码和团队码不同处理 如果是医生个人码  跳转到医生云工作室
     * 2、如果最新扫码记录是项目码或者无记录：查询是否有入组该项目的医患 如果有 则跳转到最新入组的医生的云工作室
     * 3、如果无  则查询是否有绑定中的医生  有绑定中跳转首页  无绑定中跳转推荐医生列表找医生
     */
    @Override
    public SkipFlagInfoVO commonHandleSkipByBindInfo(Long projectId, Long ucPatientId) {
        // 初始化默认跳转标识  跳找医生推荐列表
        log.info("commonHandleSkipByBindInfo 处理跳转标识 ucPatientId:{} projectId:{}", ucPatientId, projectId);
        SkipFlagInfoVO  skipFlagInfoVO = new SkipFlagInfoVO().setSkipFlag(SkipFlagInfoVO.SKIP_RECOMMEND_DOCTOR).setProjectId(projectId);
        /**
         * 1、查询最近一次扫码记录 根据医生个人码和团队码不同处理 如果是医生个人码  跳转到医生云工作室
         */
        List<PatientEntity> patientEntities = patientService.selectByUcUserId(ucPatientId);
        List<String> unionIds = patientEntities.stream().map(PatientEntity::getUnionId).filter(CharSequenceUtil::isNotEmpty).distinct().collect(Collectors.toList());
        AssertUtils.notTrue(CollectionUtil.isEmpty(unionIds), "查询用户信息unionId失败");
        // 查询条件：source来源为个人二维码 或者 传入的项目码
        List<Integer> allSource = Lists.newArrayList(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(), UcUserSourceEnum.getProjectIdSourceMap(projectId));
        List<UcScanRecordEntity> ucScanRecordEntityList = ucScanRecordService.getUcScanRecordEntityList(allSource, unionIds.get(0), 1);
        if (CollectionUtils.isNotEmpty(ucScanRecordEntityList) && ucScanRecordEntityList.get(0).getUserSource().equals(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue())) {
            log.info("commonHandleSkipByBindInfo 最新扫码来源为医生个人码 projectId={}, ucPatientId={}, ucScanRecordEntityList={}", projectId, ucPatientId, ucScanRecordEntityList);
            skipFlagInfoVO.setSkipFlag(SkipFlagInfoVO.SKIP_GROUP);
            fillDoctorInfoAndGroup(skipFlagInfoVO, ucPatientId, ucScanRecordEntityList.get(0).getInviterId());
            return skipFlagInfoVO;
        }

        /**
         * 2、如果最新扫码记录是项目码或者无记录：查询是否有入组该项目的医患 如果有 则跳转到最新入组的医生的云工作室
         */
        ActivityProjectPatientGroupQueryRequest queryInGroup = new ActivityProjectPatientGroupQueryRequest().setUcPatientId(ucPatientId).setProjectId(projectId);
        List<ActivityProjectPatientGroupSimpleVO> patientGroupPost = activityProjectPatientGroupService.getPatientGroupPost(queryInGroup);
        if (CollectionUtils.isNotEmpty(patientGroupPost)) {
            log.info("commonHandleSkipByBindInfo 最新扫码来源为项目码或无扫码记录 查询到最新入组的医生 projectId={}, ucPatientId={}, ucDoctorId={}", projectId, ucPatientId, patientGroupPost.get(0).getUcDoctorId());
            skipFlagInfoVO.setSkipFlag(SkipFlagInfoVO.SKIP_GROUP);
            fillDoctorInfoAndGroup(skipFlagInfoVO, ucPatientId, patientGroupPost.get(0).getUcDoctorId());
            return skipFlagInfoVO;
        }

        /**
         * 3、如果无  则查询是否有绑定中的医生  有绑定中跳转首页  无绑定中跳转推荐医生列表找医生
         */
        List<ProjectPatientInfoEntity> bindingInfo = projectPatientInfoService.listBindingInfo(ucPatientId, projectId);
        log.info("commonHandleSkipByBindInfo 最新扫码来源为项目码或无扫码记录 且未查询到入组医患 继续查询绑定中数据 projectId={}, ucPatientId={}, bindingInfo={}", projectId, ucPatientId, bindingInfo);
        if (CollectionUtils.isNotEmpty(bindingInfo)) {
            log.info("commonHandleSkipByBindInfo 最新扫码来源为项目码或无扫码记录 且未查询到入组医患 查询到绑定中医生 projectId={}, ucPatientId={}, ucDoctorId={}", projectId, ucPatientId, bindingInfo.get(0).getBindUcDoctorId());
            skipFlagInfoVO.setSkipFlag(SkipFlagInfoVO.SKIP_HOME_PAGE);
        }
        log.info("commonHandleSkipByBindInfo 处理跳转标识 ucPatientId:{} projectId:{}, skipFlagInfoVO={}", ucPatientId, projectId, skipFlagInfoVO);
        return skipFlagInfoVO;
    }

    @Override
    public void thirdPartyScaleReminder(ThirdPartyScaleReminderMqMsg mqMsg) {
        if (ObjectUtil.isNull(mqMsg) || Objects.isNull(mqMsg.getId()) || Objects.isNull(mqMsg.getUcPatientId())) {
            return;
        }
        Result<PatientVO> patientVOResult = patientService.selectOneByUcUserId(mqMsg.getUcPatientId());
        PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElse(null);
        if (Objects.isNull(patientVO)) {
            return;
        }

        // 一天推送一次，新增缓存（当天剩余时间）
        String key = RedisKeyGenerator.getHospitalFollowupScaleReminderLockKey(patientVO.getId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", getSecondsLeftToday(), TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("当天已发放过随访微信公众号消息：{}", JSONObject.toJSONString(mqMsg));
            return;
        }

        try{
            //根据量表id查询
            LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ActivityProjectScaleRecordEntity::getId, mqMsg.getId())
                    .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0);
            ActivityProjectScaleRecordEntity recordEntity = this.baseMapper.selectOne(queryWrapper);
            if (Objects.isNull(recordEntity) || !Objects.equals(recordEntity.getScaleStatus(), ActivityScaleStatusEnum.NOT_FILLED.getValue())) {
                return;
            }

            pushScaleFillRemindWeChatMessageThirdParty(patientVO.getId(), recordEntity.getScaleId(), recordEntity.getScaleResultId());
        }catch (Exception e){
            log.error("三方外部调用量表未填提醒失败:{}",JSONObject.toJSONString(mqMsg));
            redisTemplate.delete(key);
        }
    }

    @Override
    public void dealSendWomenReachMsg(ActivityInnerWomenReachMsgRequest msgRequest) {
        log.info("女性协会-触达项目短信，入参：{}", msgRequest);
        String redisKey = RedisKeyGenerator.getDealSendWomenReachMsgLockKey(msgRequest.getScaleId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "dealSendWomenReachMsg", sendMsgLimitTime, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("女性协会-触达项目短信正在发送中:{}", msgRequest.getScaleId());
            return;
        }
        try {
            //1.根据患者、量表查询已填写的量表
            List<ActivityProjectScaleRecordEntity> scaleList = getScaleRecordListByReachMsg(msgRequest);
            if (CollectionUtils.isEmpty(scaleList)) {
                log.info("女性协会-触达项目短信执行，需处理数据为空");
                return;
            }

            dealSendWomenReachMsgPartition(scaleList,msgRequest);

        } catch (Exception e) {
            log.error("女性协会-触达项目短信执行的操作定时任务失败scale：{} patientIds:{}", msgRequest.getScaleId(), msgRequest.getPatientIds(), e);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    @Override
    public void womenReachSendMsg(WomenReachSendPartitionMqMsg mqMsg) {
        if (Objects.isNull(mqMsg) || CollectionUtils.isEmpty(mqMsg.getSendMessageMqMsgList())) {
            return;
        }
        try {
            List<ActivityProjectScaleRecordEntity> scaleList = BeanUtil.copyToList(mqMsg.getSendMessageMqMsgList(), ActivityProjectScaleRecordEntity.class);
            ActivityInnerWomenReachMsgRequest msgRequest = BeanUtil.copyProperties(mqMsg.getReachRequestMqMsg(), ActivityInnerWomenReachMsgRequest.class);
            //2.收集填写结果，查询填写记录
            List<FormFillResponse> fillList = getFillResponseListByReachMsg(scaleList);
            if (CollectionUtils.isEmpty(fillList)) {
                log.info("女性协会-触达项目短信执行，填写结果为空");
                return;
            }

            //3.数据整理，根据入参筛选符合的数据
            List<ActivityWomenReachMsgResponse> sendMsgList = buildSendMsgRequest(msgRequest, fillList, scaleList);
            if (CollectionUtils.isEmpty(sendMsgList)) {
                log.info("女性协会-触达项目短信执行，筛选后结果为空");
                return;
            }

            //4.更新为已发放
            List<Long> scaleRecordIdList = sendMsgList.stream().map(ActivityWomenReachMsgResponse::getScaleRecordId).distinct().collect(Collectors.toList());
            ActivityProjectScaleReachStatusRequest statusRequest = new ActivityProjectScaleReachStatusRequest();
            statusRequest.setScaleRecordIdList(scaleRecordIdList);

            if (sendTagSwitch) {
                updateScaleRecordReachStatusById(statusRequest,scaleList);

                //5.调用远程接口，发送验证码
                try {
                    for (ActivityWomenReachMsgResponse msg : sendMsgList) {
                        String cacheKey = RedisKeyGenerator.genActivityWomenReachMsgSendKey(womenReachOrgId.toString(), msg.getPhoneNum().toString());
                        // 如果已发过短信，只更新状态，不再发
                        if (Boolean.TRUE.equals(redisTemplate.hasKey(cacheKey))) {
                            log.info("手机号 {} 已经发送过，不再重复发送", msg.getPhoneNum());
                            continue;
                        }

                        String smsLink = String.format(patientMedicationAdviceLink, msg.getPhoneNum().toString(), SmsConstant.WOMEN_REACH_SMS, msg.getOrgName(), womanMsgContent, womenReachOrgId);
                        BaseMessage baseMessage = new BaseMessage();
                        baseMessage.setContent(smsLink);
                        baseMessage.setMessageId(IdWorker.get32UUID());
                        mqMessageHandler.sendMsg(smsSendTopic, smsSendTag, baseMessage);
                        log.info("发送验证码：phone：{}", msg.getPhoneNum());
                        redisTemplate.opsForValue().set(cacheKey, "send", womenReachSendCacheMinute, TimeUnit.MINUTES);
                    }

                } catch (Exception e) {
                    log.error("发送验证码失败");
                    throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
                }
            } else {
                log.info("测试流程，女性协会-触达项目短信执行条数：{}", sendMsgList.size());
            }
        }catch (Exception e){
            log.error("发送验证码定时任务失败");
        }

    }

    @Override
    public void sendWomenReachMsgRight(ActivityInnerWomenReachMsgRequest msgRequest) {
        if (Objects.isNull(msgRequest) || CollectionUtils.isEmpty(msgRequest.getPatientIds())) {
            log.info("发送女性协会-触达项目短信立刻发放,参数异常");
            return;
        }
        List<PatientVO> patientVOS = patientRemotePlus.selectPatientByPatientIds(msgRequest.getPatientIds());
        if (CollectionUtils.isEmpty(patientVOS)){
            log.info("发送女性协会-触达项目短信立刻发放,患者不存在");
            return;
        }
        try {
            for (PatientVO msg : patientVOS) {
                if (Objects.isNull(msg.getPhone())){
                    continue;
                }
                String smsLink = String.format(patientMedicationAdviceLink, msg.getPhone(), SmsConstant.WOMEN_REACH_SMS, setOrgTagName, womanMsgContent, womenReachOrgId);
                BaseMessage baseMessage = new BaseMessage();
                baseMessage.setContent(smsLink);
                baseMessage.setMessageId(IdWorker.get32UUID());
                mqMessageHandler.sendMsg(smsSendTopic, smsSendTag, baseMessage);
                log.info("发送验证码：phone：{}", msg.getPhone());
            }

        } catch (Exception e) {
            log.error("发送验证码失败");
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    private void dealSendWomenReachMsgPartition(List<ActivityProjectScaleRecordEntity> scaleList, ActivityInnerWomenReachMsgRequest msgRequest) {
        int totalSize = scaleList.size();
        int partitionCount = (int) Math.ceil((double) totalSize / createGenerateLimitSize);

        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * createGenerateLimitSize;
            int toIndex = Math.min(fromIndex + createGenerateLimitSize, totalSize);
            List<ActivityProjectScaleRecordEntity> partition = scaleList.subList(fromIndex, toIndex);

            processWomenReachPartition(partition, i * createGenerateSendSeconds, i, msgRequest);
        }
    }

    private void processWomenReachPartition(List<ActivityProjectScaleRecordEntity> partition, Integer delaySeconds, Integer sendPartitionNum, ActivityInnerWomenReachMsgRequest msgRequest) {
        log.info("女性协会短信-处理一份拆分数据，共 {} 条", partition.size());
        WomenReachSendPartitionMqMsg sendPartitionMqMsg = new WomenReachSendPartitionMqMsg();
        sendPartitionMqMsg.setSendMessageMqMsgList(BeanUtil.copyToList(partition, WomenReachSendMessageMqMsg.class));
        sendPartitionMqMsg.setReachRequestMqMsg(BeanUtil.copyProperties(msgRequest, WomenReachRequestMqMsg.class));
        sendPartitionMqMsg.setSendPartitionNum(sendPartitionNum);
        mqMessageHandler.sendSelfDefineDelayMsg(womenReachMsgTopic, null, delaySeconds, sendPartitionMqMsg);
    }


    private List<ActivityProjectScaleRecordEntity> getScaleRecordListByReachMsg(ActivityInnerWomenReachMsgRequest msgRequest) {
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(msgRequest.getScaleId()),
                ActivityProjectScaleRecordEntity::getScaleId, msgRequest.getScaleId())
                .eq(ActivityProjectScaleRecordEntity::getScaleStatus, ActivityScaleStatusEnum.FILLED.getValue())
                .in(CollectionUtils.isNotEmpty(msgRequest.getPatientIds()),
                        ActivityProjectScaleRecordEntity::getPatientId, msgRequest.getPatientIds())
                .eq(ActivityProjectScaleRecordEntity::getReachStatus, 0)
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectScaleRecordEntity::getCreatedAt);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (StringUtils.isNotBlank(msgRequest.getStartTime()) && StringUtils.isNotBlank(msgRequest.getEndTime())) {
            queryWrapper.between(ActivityProjectScaleRecordEntity::getCreatedAt,
                    LocalDateTime.parse(msgRequest.getStartTime(), formatter),
                    LocalDateTime.parse(msgRequest.getEndTime(), formatter));
        } else if (StringUtils.isNotBlank(msgRequest.getStartTime())) {
            queryWrapper.ge(ActivityProjectScaleRecordEntity::getCreatedAt,
                    LocalDateTime.parse(msgRequest.getStartTime(), formatter));
        } else if (StringUtils.isNotBlank(msgRequest.getEndTime())) {
            queryWrapper.le(ActivityProjectScaleRecordEntity::getCreatedAt,
                    LocalDateTime.parse(msgRequest.getEndTime(), formatter));
        }
        
        return this.baseMapper.selectList(queryWrapper);
    }

    private void updateScaleRecordReachStatusById(ActivityProjectScaleReachStatusRequest reachStatusRequest,
                                                  List<ActivityProjectScaleRecordEntity> scaleList) {
        if (Objects.isNull(reachStatusRequest) || CollectionUtils.isEmpty(reachStatusRequest.getScaleRecordIdList())) {
            return;
        }

        // id -> changedBy 映射
        Map<Long, Long> idChangedByMap = scaleList.stream()
                .collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getId, ActivityProjectScaleRecordEntity::getChangedBy));

        // 逐条更新（因为 changedBy 可能不同）
        for (Long scaleRecordId : reachStatusRequest.getScaleRecordIdList()) {
            Long changedBy = idChangedByMap.getOrDefault(scaleRecordId, 0L);

            ActivityProjectScaleRecordEntity entity = new ActivityProjectScaleRecordEntity();
            entity.setReachStatus(1);
            entity.setChangedBy(changedBy);

            this.update(
                    entity,
                    new LambdaUpdateWrapper<ActivityProjectScaleRecordEntity>()
                            .eq(ActivityProjectScaleRecordEntity::getId, scaleRecordId)
            );
        }
    }


    private List<FormFillResponse> getFillResponseListByReachMsg(List<ActivityProjectScaleRecordEntity> scaleList) {
        // 过滤 null 和 0
        List<Long> scaleResultList = scaleList.stream()
                .map(ActivityProjectScaleRecordEntity::getScaleResultId)
                .filter(id -> id != null && id != 0L)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(scaleResultList)) {
            return new ArrayList<>();
        }

        Integer batchSize = sendMsgLimitNum;
        List<FormFillResponse> resultList = new ArrayList<>();
        for (int i = 0; i < scaleResultList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, scaleResultList.size());
            List<Long> subList = scaleResultList.subList(i, end);
            List<FormFillResponse> batchResult = customFormFillRemotePlus.queryFormFillList(subList, null);
            if (!CollectionUtils.isEmpty(batchResult)) {
                resultList.addAll(batchResult);
            }
        }
        return resultList;
    }

    private List<ActivityWomenReachMsgResponse> buildSendMsgRequest(ActivityInnerWomenReachMsgRequest msgRequest,
                                                                    List<FormFillResponse> fillList,
                                                                    List<ActivityProjectScaleRecordEntity> scaleList) {
        // 1. 构建 scaleRecord 映射
        Map<Long, ActivityProjectScaleRecordEntity> scaleMap = buildScaleMap(scaleList);

        // 2. 根据填报数据构建初始响应
        List<ActivityWomenReachMsgResponse> responses = buildBaseResponses(msgRequest, fillList, scaleMap);

        if (CollectionUtils.isEmpty(responses)) {
            return responses;
        }

        // 3. 填充组织机构、患者手机号
        enrichWithOrgAndPatient(responses);

        // 4. 删除机构或手机号缺失的数据
        responses.removeIf(msg -> StringUtils.isBlank(msg.getOrgName()) || Objects.isNull(msg.getPhoneNum()));

        // 5. 过滤近7天数据
        return filterRecentRecords(responses, scaleMap);
    }

    /**
     * 构建 scaleMap，避免 NPE
     */
    private Map<Long, ActivityProjectScaleRecordEntity> buildScaleMap(List<ActivityProjectScaleRecordEntity> scaleList) {
        return scaleList.stream()
                .filter(e -> e.getScaleResultId() != null && e.getScaleResultId() != 0L)
                .collect(Collectors.toMap(ActivityProjectScaleRecordEntity::getScaleResultId, e -> e, (oldVal, newVal) -> newVal));
    }

    /**
     * 遍历填报数据，构建初始响应
     */
    private List<ActivityWomenReachMsgResponse> buildBaseResponses(ActivityInnerWomenReachMsgRequest msgRequest,
                                                                   List<FormFillResponse> fillList,
                                                                   Map<Long, ActivityProjectScaleRecordEntity> scaleMap) {
        List<ActivityWomenReachMsgResponse> result = new ArrayList<>();
        for (FormFillResponse response : fillList) {
            ActivityProjectScaleRecordEntity scaleRecord = scaleMap.get(response.getId());
            if (scaleRecord == null || StringUtils.isBlank(response.getFillJson())) {
                continue;
            }

            cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(response.getFillJson());
            Integer sex = jsonObject.getInt("sex", 0);
            if (!Objects.equals(sex, 0)) {
                continue;
            }
            cn.hutool.json.JSONObject formDTO = JSONUtil.parseObj(jsonObject.get("formDTO"));

            Integer addressArea = formDTO.getInt("addressArea", 0);
            if (Objects.nonNull(msgRequest.getAddressArea()) && !Objects.equals(addressArea, msgRequest.getAddressArea())) {
                continue;
            }
            
            if (checkCondition(msgRequest.getPhqRes(), jsonObject.getInt("phqRes", 0))
                    && checkCondition(msgRequest.getGadRes(), jsonObject.getInt("gadRes", 0))
                    && checkCondition(msgRequest.getPsqiRes(), jsonObject.getInt("psqiRes", 0))) {

                ActivityWomenReachMsgResponse msgResponse = new ActivityWomenReachMsgResponse();
                msgResponse.setPatientId(scaleRecord.getPatientId());
                msgResponse.setOrgId(scaleRecord.getOrgId());
                msgResponse.setScaleRecordId(scaleRecord.getId());
                msgResponse.setScaleResultId(scaleRecord.getScaleResultId());
                result.add(msgResponse);
            }
        }
        return result;
    }

    /**
     * 填充机构和患者手机号
     */
    private void enrichWithOrgAndPatient(List<ActivityWomenReachMsgResponse> responses) {
        // 组织机构
        List<Long> orgIds = responses.stream()
                .map(ActivityWomenReachMsgResponse::getOrgId)
                .filter(id -> id != null && id != 0L)
                .distinct().collect(Collectors.toList());

        Map<Long, String> orgMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(orgIds)) {
            List<ActivityProjectOrgEntity> orgEntities = activityProjectOrgService.listOrgByIds(new HashSet<>(orgIds));
            if (CollectionUtils.isNotEmpty(orgEntities)) {
                if (notSetOrgTagSwitch){
                    // 每个机构都用默认值
                    orgMap = orgEntities.stream()
                            .collect(Collectors.toMap(ActivityProjectOrgEntity::getId, e -> setOrgTagName));
                }else {
                    orgMap = orgEntities.stream()
                            .collect(Collectors.toMap(ActivityProjectOrgEntity::getId, ActivityProjectOrgEntity::getOrgName));
                }
            }
        }

        // 患者
        List<Long> patientIds = responses.stream()
                .map(ActivityWomenReachMsgResponse::getPatientId)
                .filter(id -> id != null && id != 0L)
                .distinct().collect(Collectors.toList());

        Map<Long, String> patientMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(patientIds)) {
            List<PatientVO> patientVOS = patientRemotePlus.selectPatientByPatientIds(patientIds);
            if (CollectionUtils.isNotEmpty(patientVOS)) {
                patientMap = patientVOS.stream()
                        .collect(Collectors.toMap(PatientVO::getId, PatientVO::getPhone));
            }
        }

        // 填充数据
        for (ActivityWomenReachMsgResponse msg : responses) {
            msg.setOrgName(orgMap.get(msg.getOrgId()));
            String phone = patientMap.get(msg.getPatientId());
            if (StringUtils.isNotBlank(phone)) {
                msg.setPhoneNum(Long.valueOf(phone));
            }
        }
    }

    /**
     * 过滤近7天的数据
     */
    private List<ActivityWomenReachMsgResponse> filterRecentRecords(List<ActivityWomenReachMsgResponse> responses,
                                                                    Map<Long, ActivityProjectScaleRecordEntity> scaleMap) {
        Date now = new Date();
        return responses.stream()
                .filter(msg -> {
                    ActivityProjectScaleRecordEntity record = scaleMap.get(msg.getScaleResultId());
                    if (record == null || record.getCreatedAt() == null) {
                        return true; // 没有 createdAt 的保留
                    }
                    long days = Duration.between(record.getCreatedAt().toInstant(), now.toInstant()).toDays();
                    return days >= 7;
                })
                .collect(Collectors.toList());
    }


    /**
     * 校验逻辑：
     * - requestVal == null  -> 不做限制，返回 true
     * - 否则必须 dbVal >= requestVal
     */
    private boolean checkCondition(Integer requestVal, Integer dbVal) {
        if (requestVal == null) {
            return true;
        }
        return dbVal != null && dbVal >= requestVal;
    }

    private Long getSecondsLeftToday(){
        long secondsLeftToday = 10;
        if (secondsLeftTodaySwitch){
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime endOfDay = now.toLocalDate().atTime(LocalTime.MAX);
            Duration duration = Duration.between(now, endOfDay);
            secondsLeftToday = duration.getSeconds();
        }
        return secondsLeftToday;
    }

    private void fillDoctorInfoAndGroup(SkipFlagInfoVO skipFlagInfoVO, Long ucPatientId, Long ucDoctorId) {
        if (ucDoctorId != null && ucDoctorId > 0) {
            DoctorEntity doctor = doctorService.getDoctorByUcUserId(ucDoctorId);
            skipFlagInfoVO.setUcDoctorId(ucDoctorId);
            skipFlagInfoVO.setDoctorId(doctor.getId());
            skipFlagInfoVO.setDoctorName(doctor.getName());

            CommonResponse<String> groupIdResult = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            String groupId = Optional.ofNullable(groupIdResult).map(CommonResponse::getData).orElse(null);
            skipFlagInfoVO.setGroupId(groupId);
            if (StrUtil.isEmpty(groupId)) {
                log.error("commonHandleSkipByBindInfo 应该跳医生云工作室, 但查询groupId失败  设置跳推荐列表找医生 ucPatientId={}, ucDoctorId={}, groupIdResult={}", ucPatientId, ucDoctorId, groupIdResult);
                skipFlagInfoVO.setSkipFlag(SkipFlagInfoVO.SKIP_RECOMMEND_DOCTOR);
            }
        }
    }

    @Override
    public void updateScaleGnqResult(UpdatePatientScaleResultMqMsg msg) {
        if (Objects.isNull(msg) || Objects.isNull(msg.getUcPatientId())) {
            log.error("更新更年期量表入参异常：{}", msg);
            return;
        }
        PatientVO patientVO = patientRemotePlus.selectByUcUserId(msg.getUcPatientId());
        if (Objects.isNull(patientVO)) {
            log.error("更新更年期量表患者不存在：{}", msg.getUcPatientId());
            return;
        }
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.queryActivityManageInfoByProjectId(ActivityEnum.CLIMACTERIC.getId());
        if (Objects.isNull(activityManageInfoResponse)) {
            log.info("更年期项目不存在");
            return;
        }
        List<Long> scaleIds = activityManageInfoResponse.getScaleIds();
        if (CollectionUtils.isEmpty(scaleIds)) {
            log.info("更年期项目量表数据异常：{}", activityManageInfoResponse);
            return;
        }
        //更新更年期量表
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityProjectScaleRecordEntity::getPatientId, patientVO.getId())
                .eq(ActivityProjectScaleRecordEntity::getProjectId, ActivityEnum.CLIMACTERIC.getId())
                .eq(ActivityProjectScaleRecordEntity::getScaleStatus, ActivityScaleStatusEnum.NOT_FILLED.getValue())
                .eq(ActivityProjectScaleRecordEntity::getScaleId, scaleIds.get(0))
                .eq(ActivityProjectScaleRecordEntity::getDelFlag, 0)
                .orderByDesc(ActivityProjectScaleRecordEntity::getId)
                .last("limit 1");
        ActivityProjectScaleRecordEntity recordEntity = this.baseMapper.selectOne(queryWrapper);
        if (Objects.isNull(recordEntity)) {
            log.info("更年期当前患者无量表，不进行更新:{}", msg);
            return;
        }
        if (Objects.isNull(recordEntity.getScaleResultId()) || Objects.equals(recordEntity.getScaleResultId(), 0L)) {
            log.info("更年期当前患者无结果量表，不进行更新:{} recordEntity：{}", msg, recordEntity);
            return;
        }
        FormFillDetailResponse formFillById = customFormFillRemotePlus.getFormFillById(recordEntity.getScaleResultId());
        if (Objects.isNull(formFillById) || Objects.isNull(formFillById.getFillJson()) || StringUtils.isBlank(formFillById.getFillJson())) {
            log.info("更年期当前患者量表异常，不进行更新:{} recordEntity：{}", msg, recordEntity);
            return;
        }
        MindBodyRecordPushHandle.FormFillBO formFillBO = JSON.parseObject(formFillById.getFillJson(), MindBodyRecordPushHandle.FormFillBO.class);
        MindBodyRecordPushHandle.BasicInformation basicInformation = formFillBO.getBasicInformation();
        if (basicInformation == null) {
            basicInformation = new MindBodyRecordPushHandle.BasicInformation();
            formFillBO.setBasicInformation(basicInformation);
        }

        //更新姓名、性别、手机号、年龄
        basicInformation.setUserName(StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
        if (Objects.nonNull(patientVO.getGender())) {
            basicInformation.setSex(patientVO.getGender());
        }
        if (Objects.nonNull(patientVO.getPhone())) {
            basicInformation.setPhone(patientVO.getPhone());
        }
        if (Objects.nonNull(patientVO.getAge())) {
            basicInformation.setUserAge(patientVO.getAge());
        }
        FormFillUpdateRequest formFillUpdateRequest = new FormFillUpdateRequest();
        formFillUpdateRequest.setId(recordEntity.getScaleResultId());
        formFillUpdateRequest.setVersion(formFillById.getVersion() + 1);
        formFillUpdateRequest.setFillJson(JSON.toJSONString(formFillBO));
        customFormFillRemotePlus.updateFormFill(formFillUpdateRequest);
        log.info("更新更年期量表成功msg：{} basicInformation:{} scaleResultId:{}", msg, basicInformation, recordEntity.getScaleResultId());
    }

    private Boolean checkIfProtocolSyndromeSpecial(String scaleId){
        List<String> protocolSyndromeSpecialList = patientFollowupPhaseService.queryProtocolSyndromeSpecialList();
        if (CollectionUtils.isNotEmpty(protocolSyndromeSpecialList)
                && !Objects.equals(Long.valueOf(protocolSyndromeSpecialList.get(0)), 0L)
                && protocolSyndromeSpecialList.contains(scaleId)) {
            // 初始化特殊情况量表
            return Boolean.TRUE;
        }

        return Boolean.FALSE;
    }

    private MindBodyRecordPushHandle.FormFillBO buildBaseInfoToFromFillData(PatientVO patientVO){
        MindBodyRecordPushHandle.FormFillBO formFillBO = new MindBodyRecordPushHandle.FormFillBO();
        MindBodyRecordPushHandle.BasicInformation basicInformation = new MindBodyRecordPushHandle.BasicInformation();
        basicInformation.setUserAge(patientVO.getAge());
        basicInformation.setSex(patientVO.getGender());
        basicInformation.setUserName(StringUtils.isNotEmpty(patientVO.getRealName()) ? patientVO.getRealName() : patientVO.getNickName());
        basicInformation.setPhone(Objects.isNull(patientVO.getPhone()) ? null : patientVO.getPhone());
        formFillBO.setStage(1);
        formFillBO.setBasicInformation(basicInformation);
        formFillBO.setLastSurveyFilled(Boolean.FALSE);
        return formFillBO;
    }

    /**
     * 等待缓存可用（最多 retryCount 次，每次 1 秒）
     */
    private ActivityRecordResponse waitForCache(String key, int retryCount) {
        for (int i = 0; i <= retryCount; i++) {
            ActivityRecordResponse resp = getInitScaleRecordFromCache(key);
            if (resp != null) {
                return resp;
            }
            if (i < retryCount) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return null;
    }

    private ActivityRecordResponse getInitScaleRecordFromCache(String key) {
        try {
            Object value = redisUtils.get(key);
            if (value != null) {
                String json = value.toString();
                if (StringUtils.isNotBlank(json)) {
                    return JSON.parseObject(json, ActivityRecordResponse.class);
                }
            }
        } catch (Exception e) {
            log.error("读取初始化量表缓存失败: key={}", key, e);
        }
        return null;
    }


    /**
     * 为了客户端展示
     */
    private Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of(ImMsgConstant.BODY_VISIBLE_SETTING, imMsgSettingConfig.getUserAnswerSurveyVisibleSetting()),
                Pair.of(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getUserAnswerSurveyRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    private Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, imMsgSettingConfig.getUserAnswerSurveyVisibleSetting());
        extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getUserAnswerSurveyRedDotReminderSetting());
        return extMap;
    }

    @Override
    public List<ScaleEvaluationBacklogVO> getPatientScaleEvaluationInfo(List<Long> scaleIdList) {
        if (CollectionUtil.isEmpty(scaleIdList)) {
            return Lists.newArrayList();
        }
        List<ActivityProjectScaleRecordEntity> activityProjectScaleRecordEntities = this.baseMapper.selectBatchIds(scaleIdList);
        if (CollectionUtil.isEmpty(scaleIdList)) {
            return Lists.newArrayList();
        }
        List<ActivityProjectPatientGroupEntity> activityProjectPatientGroupEntities = activityProjectPatientGroupDao.selectList(new LambdaQueryWrapper<ActivityProjectPatientGroupEntity>().in(ActivityProjectPatientGroupEntity::getUcPatientId, activityProjectScaleRecordEntities.stream().map(ActivityProjectScaleRecordEntity::getUcUserId).collect(Collectors.toList())));
        Map<Long, ActivityProjectPatientGroupEntity> patientGroupEntityMap = activityProjectPatientGroupEntities
                .stream().collect(Collectors.toMap(s -> s.getUcPatientId() + StrUtil.C_COLON + s.getProjectId(), dto -> dto, (v1, v2) -> v1));
        Map<Long, DoctorVO> doctorVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(activityProjectPatientGroupEntities)) {
            doctorVOMap.putAll(doctorRemotePlus.selectDoctorInfoByUcDoctorIds(activityProjectPatientGroupEntities.stream().map(ActivityProjectPatientGroupEntity::getUcDoctorId).distinct().collect(Collectors.toList())).stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity())));
        }
        Map<Long, ActivityManageInfoResponse> activityManageInfoResponseMap = activityProjectManageService.getProjectList(activityProjectScaleRecordEntities.stream().map(ActivityProjectScaleRecordEntity::getProjectId).distinct().collect(Collectors.toList())).stream().collect(Collectors.toMap(ActivityManageInfoResponse::getId, Function.identity()));
        FormListRequest listRequest = new FormListRequest();
        listRequest.setIds(activityProjectScaleRecordEntities.stream().map(ActivityProjectScaleRecordEntity::getScaleId).collect(Collectors.toList()));
        List<FormResponse> formList = customFormRemoteApiPlus.getFormList(listRequest);
        Map<Long, String> formName = CollectionUtil.isNotEmpty(formList) ? formList.stream().collect(Collectors.toMap(FormResponse::getId, FormResponse::getFormName, (a, b) -> a)) : Maps.newHashMap();

        // 获得患者IDs
        List<Long> patientIds = activityProjectScaleRecordEntities.stream().map(ActivityProjectScaleRecordEntity::getPatientId).collect(Collectors.toList());
        log.info("获得患者IDs: {}", patientIds);
        List<PatientEntity> patientEntities = patientService.listByIds(patientIds);
        log.info("获得患者列表: {}", patientEntities);


        // 处理就诊人  列表
        List<Long> ucPatientIds = patientEntities.stream().map(PatientEntity::getUcUserId).distinct().collect(Collectors.toList());

        Map<Long, PatientEntity> patientEntityMap = patientEntities.stream().collect(Collectors.toMap(PatientEntity::getId, Function.identity()));

        List<PatientProfileCommonVO> commonVOS = patientProfileUtil.listPatientProfileCommonBatch(null, ucPatientIds);

        return activityProjectScaleRecordEntities.stream().filter(s -> ObjectUtil.equals(s.getScaleStatus(), 0)).sorted(Comparator.comparing(ActivityProjectScaleRecordEntity::getCreatedAt).reversed()).map(s -> {
            ActivityManageInfoResponse activityManageInfoResponse = activityManageInfoResponseMap.get(s.getProjectId());
            String scaleSource = CharSequenceUtil.EMPTY;
            ActivityProjectPatientGroupEntity activityProjectPatientGroupEntity = patientGroupEntityMap.get(s.getUcUserId() + StrUtil.C_COLON + s.getProjectId());
            if (Objects.nonNull(activityProjectPatientGroupEntity) && (ObjectUtil.equals(activityProjectPatientGroupEntity.getProjectCode(), ActivityEnum.MIND_BODY.getCode()) || ObjectUtil.equals(activityProjectPatientGroupEntity.getJoinBusinessType(), ActivityUserBindSourceEnum.SCAN_BINDING_DOCTOR.getCode()))) {
                DoctorVO doctorVO = doctorVOMap.get(activityProjectPatientGroupEntity.getUcDoctorId());
                if (Objects.nonNull(doctorVO)) {
                    scaleSource = doctorVO.getName() + "医生";
                }
            } else {
                scaleSource = activityManageInfoResponse.getProjectName() + "项目";
            }
            PatientEntity patientEntity = patientEntityMap.get(s.getPatientId());
            return ScaleEvaluationBacklogVO.builder()
                    .scaleRecordId(s.getId())
                    .patientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(patientEntity != null ? patientEntity.getUcUserId() : 0L, s.getPatientProfileId(), commonVOS))
                    .scaleName(formName.get(s.getScaleId()))
                    .scaleUrl(String.format(scalUrl, s.getScaleId()) + "&resultId=" + s.getScaleResultId())
                    .projectId(activityManageInfoResponse.getProjectId())
                    .projectCode(activityManageInfoResponse.getProjectCode())
                    .orgId(s.getOrgId())
                    .scaleSource(scaleSource)
                    .sendTime(s.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<ActivityProjectScaleRecordEntity> queryScaleRecordByProjectIdList(List<Long> projectIdList) {
        if (CollectionUtil.isEmpty(projectIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ActivityProjectScaleRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ActivityProjectScaleRecordEntity::getProjectId, projectIdList);
        wrapper.eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<ActivityProjectScaleRecordEntity> list = this.list(wrapper);
        if (CollectionUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list;
    }

    @Override
    public void repairScaleEvaluationBacklog(Long ucUserId) {
        log.info("开始处理最近一个月的量表记录 ucUserId:{}", ucUserId);

        // 获取当前时间
        Date now = new Date();
        // 计算一个月前的时间
        Date oneMonthAgo = cn.hutool.core.date.DateUtil.offsetMonth(now, -1);

        Long cursorId = null;
        int batchSize = 1000;

        // 查询所有【量表测评】患者待办
        List<String> businessIdList = Lists.newArrayList();
        QueryPatientBacklogReq req = QueryPatientBacklogReq.builder()
                .backlogBusinessType(PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getValue())
                .build();
        if (ObjectUtil.isNotNull(ucUserId)) {
            req.setPatientUcId(ucUserId);
        }
        List<PatientBacklogVO> patientBacklogVOList = patientRemotePlus.queryPatientBacklogList(req);
        if (CollectionUtil.isNotEmpty(patientBacklogVOList)) {
            businessIdList = patientBacklogVOList.stream().map(PatientBacklogVO::getBusinessId).distinct().collect(Collectors.toList());
        }

        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            // 构建查询条件
            LambdaQueryWrapper<ActivityProjectScaleRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ActivityProjectScaleRecordEntity::getUserType, AccountTypeEnum.PATIENT.getValue())
                    .eq(ActivityProjectScaleRecordEntity::getScaleStatus, ScaleStatusEnum.NO_WRITE.getValue())
                    .eq(ActivityProjectScaleRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                    .in(ActivityProjectScaleRecordEntity::getProjectId, Arrays.asList(ActivityEnum.WORK_WOMEN.getId(), ActivityEnum.MIND_BODY.getId(), ActivityEnum.CLIMACTERIC.getId()))
                    .notIn(ActivityProjectScaleRecordEntity::getUserType, Arrays.asList(AccountTypeEnum.DOCTOR.getValue(), AccountTypeEnum.ASSISTANT.getValue()))
                    .ge(ActivityProjectScaleRecordEntity::getWritingAt, oneMonthAgo)
                    .le(ActivityProjectScaleRecordEntity::getWritingAt, now);
            if (ObjectUtil.isNotNull(ucUserId)) {
                queryWrapper.eq(ActivityProjectScaleRecordEntity::getUcUserId, ucUserId);
            }

            // 添加游标条件（非第一批次）
            if (cursorId != null) {
                queryWrapper.gt(ActivityProjectScaleRecordEntity::getId, cursorId);
            }

            // 按ID排序以确保分批处理的一致性
            queryWrapper.orderByAsc(ActivityProjectScaleRecordEntity::getId);

            // 限制批次大小
            queryWrapper.last("limit " + batchSize);

            // 查询数据
            List<ActivityProjectScaleRecordEntity> recordList = this.list(queryWrapper);

            // 如果没有数据，退出循环
            if (CollectionUtil.isEmpty(recordList)) {
                break;
            }

            // 更新游标为当前批次的最后一条记录的ID
            cursorId = recordList.get(recordList.size() - 1).getId();

            log.info("处理第 {} 批数据，共 {} 条记录", i + 1, recordList.size());

            for (ActivityProjectScaleRecordEntity record : recordList) {
                if (businessIdList.contains(String.valueOf(record.getId()))) {
                    continue;
                }
                patientBacklogHandler.sendCreateScaleEvaluationBacklogMq(record.getUcUserId(), String.valueOf(record.getId()));
            }
        }

        log.info("最近一个月的量表记录处理完成");
    }
}
