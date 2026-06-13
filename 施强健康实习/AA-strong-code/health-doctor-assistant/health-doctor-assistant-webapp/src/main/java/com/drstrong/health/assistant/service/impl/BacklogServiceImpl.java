package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.BacklogDao;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.ThirdPartyClientPlus;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.dto.FollowupFeedbackPlanSendDTO;
import com.drstrong.health.assistant.model.request.BacklogDoctorTeamConsultRequest;
import com.drstrong.health.assistant.model.request.BacklogRequest;
import com.drstrong.health.assistant.model.request.InvalidHealthTaskBacklogRequest;
import com.drstrong.health.assistant.model.response.BacklogExtVO;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogCountStatisticsVO;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.model.response.backlog.BacklogDoctorConsultVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogDoctorTeamConsultVO;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.service.IBacklogService;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.OtherBacklogReq;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.common.response.doctorassistant.BacklogCategoryTypeVO;
import com.drstrong.health.common.response.doctorassistant.CallInfoVO;
import com.drstrong.health.common.response.doctorassistant.DoctorWorkbenchBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.OtherBacklogInfoVO;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.UserSendGnqScaleResultMqMsg;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.ConsultReservationInfoVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.BatchGroupIdsDTO;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.vo.GroupIdsVO;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectRewardInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import com.drstrong.health.user.dto.DoctorTeamPatientInfoDTO;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.dto.request.activity.DoctorTeamPatientInfoListRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ActivityBindStatusEnum;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorTeamPatientInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 待办日程表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2022-06-30
 */
@RefreshScope
@Service
@Slf4j
public class BacklogServiceImpl extends ServiceImpl<BacklogDao, BacklogEntity> implements IBacklogService {

    @Autowired
    private ICureFeignClient cureFeignClient;

    @Value("${backlog.limit.version:370}")
    private String limitVersion;

    @Value("${cure.backlog.limit.version:432}")
    private String cureBacklogLimitVersion;

    @Value("${prescription.audit.limit.version:462}")
    private String prescriptionAuditLimitVersion;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Value("${repair.business.type.remark.size:300}")
    private Long repairBusinessTypeRemarkSize;

    @Value("#{'${invalid.backlog.business.type:6}'.split(',')}")
    private List<Integer> invalidBacklogType;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ThirdPartyClientPlus thirdPartyClientPlus;

    @Value("#{'${huiyidao.reward.backlogTitle.list:项目任务奖励待领取}'.split(',')}")
    private List<String> huiYiDaoRewardBacklogTitleList;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Value("${doctor.assistant.rocketmq.topic.refresh.doctor.tasks}")
    private String refreshDoctorTasksTopic;

    private static final String FAILED_DOCTOR_TEAM_CONSULT_MSG = "待接诊已关闭";

    @Value("${doctor.assistant.send.gnq.scale.result.msg.topic:topId_send_gnq_result_msg}")
    private String sendGnqScaleResultTopic;

    @Value("#{'${important.backlog.appCode.list:FZXF_DOCTOR_PLATFORM,YBL_DOCTOR_PLATFORM,TWWZ_DOCTOR_PLATFORM}'.split(',')}")
    private List<String> importantBacklogAppCodeList;

    /**
     * 医生工作台首页待办信息
     *
     * @param ucUserId 医生ucid
     * @return
     */
    @Override
    public DoctorWorkbenchBacklogInfoVO workbenchHomepage(Long ucUserId) {
        log.info("start invoke workbenchHomepage ucUserId:{}", ucUserId);
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(UserUtil.getRole()), "请登录医生账号");
        //问诊待办数量: 待接诊待办 + 问诊中待回复待办 + 团队待接诊待办
        List<BacklogEntity> consultbacklogEntityList = this.baseMapper.selectList(getDefaultQueryWrapper(ucUserId).in(BacklogEntity::getBusinessType, Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue(), BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue(), BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getValue())));
        //医生免打扰列表的群聊ID
        List<String> noDisturbGroupIdList = imRemotePlus.getUserNoDisturbGroupList();
        if (CollectionUtil.isNotEmpty(noDisturbGroupIdList)) {
            consultbacklogEntityList = consultbacklogEntityList.stream().filter(s -> !noDisturbGroupIdList.contains(s.getRemark())).collect(Collectors.toList());
        }
        Integer consultBacklogQuantity = consultbacklogEntityList.size();
        //预病例待办数量
        Integer prePrescriptionBacklogQuantity = this.baseMapper.selectCount(getDefaultQueryWrapper(ucUserId).in(BacklogEntity::getBusinessType, Lists.newArrayList(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue())));
        //续方待办数量
        Integer continuePrescriptionBacklogQuantity = this.baseMapper.selectCount(getDefaultQueryWrapper(ucUserId).in(BacklogEntity::getBusinessType, Lists.newArrayList(BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue())));
        // 电话咨询待办数量
        Integer phoneConsultationBacklogQuantity = queryCureConsultationBacklogQuantity(ucUserId, BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue());
        // 视频咨询待办数量
        Integer videoConsultationBacklogQuantity = queryCureConsultationBacklogQuantity(ucUserId, BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue());
        //其他待办信息
        List<BacklogEntity> otherBacklogEntityList = this.baseMapper.selectList(getDefaultQueryWrapper(ucUserId)
                .in(BacklogEntity::getBusinessType, Arrays.asList(OtherBacklogCategoryTypeEnum.values()).stream().flatMap(a -> a.getBacklogBusinessTypeList().stream()).collect(Collectors.toList()))
                .orderByDesc(BacklogEntity::getCreatedAt));
        List<DoctorWorkbenchBacklogInfoVO.OtherBcaklogInfoVO> otherBcaklogInfoVOS = otherBacklogEntityList.stream().limit(2).map(s -> {
            DoctorWorkbenchBacklogInfoVO.OtherBcaklogInfoVO otherBcaklogInfoVO = DoctorWorkbenchBacklogInfoVO.OtherBcaklogInfoVO.builder()
                    .backlogId(s.getId())
                    .businessType(s.getBusinessType())
                    .businessId(s.getBusinessId())
                    .backlogContent(s.getBacklogTitle())
                    .backlogUrl(s.getBacklogUrl())
                    .remark(s.getRemark())
                    .createTime(s.getCreatedAt())
                    .build();
            buildBacklogContent(otherBcaklogInfoVO, s);
            return otherBcaklogInfoVO;
        }).collect(Collectors.toList());
        DoctorWorkbenchBacklogInfoVO doctorWorkbenchBacklogInfoVO = DoctorWorkbenchBacklogInfoVO.builder()
                .appBacklogQuantityInfoList(Lists.newArrayList(DoctorWorkbenchBacklogInfoVO.AppBacklogQuantityInfo.builder()
                                .appCode(importantBacklogAppCodeList.get(0))
                                .quantity(continuePrescriptionBacklogQuantity).build(),
                        DoctorWorkbenchBacklogInfoVO.AppBacklogQuantityInfo.builder()
                                .appCode(importantBacklogAppCodeList.get(1))
                                .quantity(prePrescriptionBacklogQuantity).build(),
                        DoctorWorkbenchBacklogInfoVO.AppBacklogQuantityInfo.builder()
                                .appCode(importantBacklogAppCodeList.get(2))
                                .quantity(consultBacklogQuantity).build(),
                        DoctorWorkbenchBacklogInfoVO.AppBacklogQuantityInfo.builder()
                                .appCode(importantBacklogAppCodeList.get(3))
                                .quantity(phoneConsultationBacklogQuantity).build(),
                        DoctorWorkbenchBacklogInfoVO.AppBacklogQuantityInfo.builder()
                                .appCode(importantBacklogAppCodeList.get(4))
                                .quantity(videoConsultationBacklogQuantity).build()))
                .otherBacklogQuantity(otherBacklogEntityList.size())
                .otherBcaklogInfoVOList(otherBcaklogInfoVOS)
                .build();
        log.info("end invoke workbenchHomepage ucUserId:{},doctorWorkbenchBacklogInfoVO:{}", ucUserId, JSONObject.toJSONString(doctorWorkbenchBacklogInfoVO));
        return doctorWorkbenchBacklogInfoVO;
    }

    /**
     * 查询电话/视频咨询待办数量 = 待确认 + 待通话
     *
     * @param ucUserId
     * @return
     */
    private Integer queryCureConsultationBacklogQuantity(Long ucUserId, Integer backlogBusinessType) {
        Integer cureConsultationBacklogQuantity = 0;
        List<BacklogEntity> backlogEntityList = this.baseMapper.selectList(new LambdaQueryWrapper<BacklogEntity>()
                .eq(BacklogEntity::getUcOwnerId, ucUserId)
                .in(BacklogEntity::getBusinessType, Lists.newArrayList(backlogBusinessType))
                .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode()));
        if (CollectionUtil.isEmpty(backlogEntityList)) {
            return cureConsultationBacklogQuantity;
        }
        List<Long> consultIdList = backlogEntityList.stream().map(BacklogEntity::getBusinessId).distinct().collect(Collectors.toList());

        // 查询问诊数据
        List<CureConsultVO> cureConsultVOS = cureFeignPlus.queryCureConsultInfoList(consultIdList);
        if (CollectionUtil.isEmpty(cureConsultVOS)) {
            return cureConsultationBacklogQuantity;
        }
        Map<Long, Integer> cureConsultStatusMap = cureConsultVOS.stream().collect(Collectors.toMap(CureConsultVO::getConsultId, CureConsultVO::getConsultStatus));

        Map<Long, CallInfoVO> callInfoVOMap = Maps.newHashMap();
        Map<Long, ConsultReservationInfoVO> consultReservationInfoVOMap = Maps.newHashMap();
        if (ObjectUtil.equals(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)) {
            callInfoVOMap = cureFeignPlus.getCallInfoVOMap(consultIdList);
            if (MapUtil.isEmpty(callInfoVOMap)) {
                return cureConsultationBacklogQuantity;
            }
        } else if (ObjectUtil.equals(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)) {
            List<ConsultReservationInfoVO> consultReservationInfoVOList = cureFeignPlus.getByConsultIds(consultIdList);
            if (CollectionUtil.isEmpty(consultReservationInfoVOList)) {
                return cureConsultationBacklogQuantity;
            }
            consultReservationInfoVOMap = consultReservationInfoVOList.stream().collect(Collectors.toMap(ConsultReservationInfoVO::getConsultId, a -> a));
        }

        for (Long c : consultIdList) {
            Integer consultStatus = cureConsultStatusMap.get(c);

            if (ObjectUtil.equals(5, consultStatus) || ObjectUtil.equals(1, consultStatus)) {
                // 待确认 / 待通话
                if (ObjectUtil.equals(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)) {
                    // 电话咨询不能包含通话中的数量
                    CallInfoVO callInfoVO = callInfoVOMap.get(c);
                    if (ObjectUtil.isNull(callInfoVO)) {
                        continue;
                    }
                    if (ObjectUtil.equals(CommonConsultStatusEnum.CONSULTING.getValue(), callInfoVO.getTcccDuration() >= 6)) {
                        continue;
                    }
                } else if (ObjectUtil.equals(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue(), backlogBusinessType)) {
                    // 视频咨询不能包含视频中的数量
                    ConsultReservationInfoVO consultReservationInfoVO = consultReservationInfoVOMap.get(c);
                    if (ObjectUtil.isNull(consultReservationInfoVO)) {
                        continue;
                    }
                    if (ObjectUtil.equals(CommonConsultStatusEnum.CONSULTING.getValue(), consultReservationInfoVO.getCommunicationStatus())) {
                        continue;
                    }
                }
                cureConsultationBacklogQuantity++;
            }
        }
        return cureConsultationBacklogQuantity;
    }

    private void buildBacklogContent(DoctorWorkbenchBacklogInfoVO.OtherBcaklogInfoVO backlogInfoVO, BacklogEntity backlogVO) {
        if (ObjectUtil.equals(backlogVO.getBusinessType(), BacklogBusinessTypeEnum.DOCTOR_BIND_BANK_CARD.getValue())) {
            backlogInfoVO.setBacklogContent("银行卡待绑定");
        } else if (ObjectUtil.equals(backlogVO.getBusinessType(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue())) {
            backlogInfoVO.setBacklogContent("待签署亲属卡授权协议");
        } else if (ObjectUtil.equals(backlogVO.getBusinessType(), BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue())) {
            backlogInfoVO.setBacklogContent("协定方待审核");
        }
    }

    private LambdaQueryWrapper<BacklogEntity> getDefaultQueryWrapper(Long ucUserId) {
        return new LambdaQueryWrapper<BacklogEntity>()
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getUcOwnerId, ucUserId)
                .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode());
    }

    /**
     * 医生待办信息查询接口【内部】
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    @Override
    public List<BacklogVO> doctorBacklogInfo(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("start invoke doctorBacklogInfo,queryDoctorBacklogReq:{}", JSONObject.toJSON(queryDoctorBacklogReq));
        if (CollectionUtils.isEmpty(queryDoctorBacklogReq.getBacklogBusinessTypeList())) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<BacklogEntity> queryWrapper = new LambdaQueryWrapper<BacklogEntity>()
                .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(Objects.nonNull(queryDoctorBacklogReq.getDoctorUcId()), BacklogEntity::getUcOwnerId, queryDoctorBacklogReq.getDoctorUcId())
                .eq(Objects.nonNull(queryDoctorBacklogReq.getBacklogStatus()), BacklogEntity::getBacklogStatus, queryDoctorBacklogReq.getBacklogStatus())
                .in(CollectionUtil.isNotEmpty(queryDoctorBacklogReq.getBacklogStatusList()), BacklogEntity::getBacklogStatus, queryDoctorBacklogReq.getBacklogStatusList())
                .in(CollectionUtil.isNotEmpty(queryDoctorBacklogReq.getBacklogBusinessTypeList()), BacklogEntity::getBusinessType, queryDoctorBacklogReq.getBacklogBusinessTypeList())
                .gt(ObjectUtil.isNotNull(queryDoctorBacklogReq.getSearchStartTime()), BacklogEntity::getCreatedAt, queryDoctorBacklogReq.getSearchStartTime())
                .lt(ObjectUtil.isNotNull(queryDoctorBacklogReq.getSearchEndTime()), BacklogEntity::getCreatedAt, queryDoctorBacklogReq.getSearchEndTime())
                .orderByDesc(queryDoctorBacklogReq.getSortType().equals(queryDoctorBacklogReq.SORTBY_CREATETIME_DESC), BacklogEntity::getCreatedAt)
                .orderByAsc(queryDoctorBacklogReq.getSortType().equals(queryDoctorBacklogReq.SORTBY_CREATETIME_ASC), BacklogEntity::getCreatedAt)
                .orderByDesc(queryDoctorBacklogReq.getSortType().equals(queryDoctorBacklogReq.SORTBY_EXPIREDTIME_DESC), BacklogEntity::getExpiredTime)
                .orderByAsc(queryDoctorBacklogReq.getSortType().equals(queryDoctorBacklogReq.SORTBY_EXPIREDTIME_ASC), BacklogEntity::getExpiredTime);
        List<BacklogEntity> backlogEntityList = baseMapper.selectList(queryWrapper);
        return backlogEntityList.stream().map(s -> {
            BacklogVO backlogVO = BeanUtil.copyProperties(s, BacklogVO.class);
            backlogVO.setBacklogId(s.getId());
            return backlogVO;
        }).collect(Collectors.toList());
    }

    /**
     * 医生待办信息分页查询接口【内部】
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    @Override
    public PageResult<BacklogVO> pageQueryDoctorBacklogInfo(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("start invoke pageQueryDoctorBacklogInfo,queryDoctorBacklogReq:{}", JSONObject.toJSON(queryDoctorBacklogReq));
        if (CollectionUtils.isEmpty(queryDoctorBacklogReq.getBacklogBusinessTypeList())) {
            return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
        }
        Page<BacklogVO> page = new Page<>(queryDoctorBacklogReq.getPageNo(), queryDoctorBacklogReq.getPageSize());
        if (Objects.isNull(queryDoctorBacklogReq.getBacklogStatus())) {
            queryDoctorBacklogReq.setBacklogStatusList(Lists.newArrayList(BacklogConstant.BACKLOG_STATUS_DONE, BacklogConstant.BACKLOG_STATUS_EXPIRE));
        } else {
            queryDoctorBacklogReq.setBacklogStatusList(Lists.newArrayList(queryDoctorBacklogReq.getBacklogStatus()));
        }
        IPage<BacklogVO> backlogPage = this.baseMapper.pageQueryBacklog(page, queryDoctorBacklogReq);
        return new PageResult<>(backlogPage.getRecords(), (int) backlogPage.getTotal(), (int) backlogPage.getSize(), (int) backlogPage.getCurrent());
    }

    @Override
    public PageResult<BacklogVO> pageQueryDoctorBacklogInfoV2(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("start invoke pageQueryDoctorBacklogInfoV2,queryDoctorBacklogReq:{}", JSONObject.toJSON(queryDoctorBacklogReq));
        if (CollectionUtils.isEmpty(queryDoctorBacklogReq.getBacklogBusinessTypeList())) {
            return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
        }
        Page<BacklogVO> page = new Page<>(queryDoctorBacklogReq.getPageNo(), queryDoctorBacklogReq.getPageSize());
        IPage<BacklogVO> backlogPage = this.baseMapper.pageQueryBacklogV2(page, queryDoctorBacklogReq);
        return new PageResult<>(backlogPage.getRecords(), (int) backlogPage.getTotal(), (int) backlogPage.getSize(), (int) backlogPage.getCurrent());
    }

    /**
     * 医生其他待办信息分页查询接口
     *
     * @param otherBacklogReq
     * @return
     */
    @Override
    public PageResult<OtherBacklogInfoVO> workbenchOtherBacklogInfo(OtherBacklogReq otherBacklogReq) {
        log.info("start invoke workbenchOtherBacklogInfo,otherBacklogReq:{}", JSONObject.toJSON(otherBacklogReq));
        QueryDoctorBacklogReq queryDoctorBacklogReq = buildSearchParam(otherBacklogReq);
        Page<BacklogVO> page = new Page<>(otherBacklogReq.getPageNo(), otherBacklogReq.getPageSize());
        IPage<BacklogVO> backlogPage = this.baseMapper.pageQueryBacklog(page, queryDoctorBacklogReq);
        List<BacklogVO> records = backlogPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return new PageResult<>(Lists.newArrayList(), 0, otherBacklogReq.getPageSize(), otherBacklogReq.getPageNo());
        }
        List<Long> patientUcIds = records.stream()
                .filter(s -> ObjectUtil.equals(UserTypeEnum.PATIENT.getValue(), s.getBacklogToIdentity()))
                .map(BacklogVO::getBacklogToUserId)
                .collect(Collectors.toList());
        Map<Long, PatientVO> patientVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(patientUcIds)) {
            patientVOMap.putAll(Optional.ofNullable(patientFeignPlus.selectByUcUserIds(patientUcIds)).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity())));
        }
        List<OtherBacklogInfoVO> otherBacklogInfoVOS = records.stream().map(s -> {
            OtherBacklogInfoVO backlogInfoVO = OtherBacklogInfoVO.builder()
                    .backlogId(s.getBacklogId())
                    .businessType(s.getBusinessType())
                    .businessId(s.getBusinessId())
                    .backlogTitle(s.getBacklogTitle())
                    .backlogContent(s.getBacklogContent())
                    .backlogStatus(s.getBacklogStatus())
                    .backlogUrl(s.getBacklogUrl())
                    .createTime(s.getCreatedAt())
                    .expiredTime(s.getExpiredTime())
                    .completeTime(BacklogConstant.BACKLOG_STATUS_DONE.equals(s.getBacklogStatus()) ? s.getCompleteTime() : null)
                    .build();
            buildBacklogInfo(backlogInfoVO, s);
            if (ObjectUtil.equals(BacklogBusinessTypeEnum.DOCTOR_TOMORROW_CURE.getValue(), s.getBusinessType())) {
                Pattern pattern = Pattern.compile("\\d+");
                Matcher matcher = pattern.matcher(s.getBacklogContent());
                if (matcher.find()) {
                    backlogInfoVO.setBoldedContentList(Lists.newArrayList(matcher.group()));
                }
            }
            if (ObjectUtil.equals(UserTypeEnum.PATIENT.getValue(), s.getBacklogToIdentity())) {
                PatientVO patientVO = patientVOMap.get(s.getBacklogToUserId());
                if (Objects.nonNull(patientVO)) {
                    backlogInfoVO.setPatientUcId(patientVO.getUcUserId());
                    backlogInfoVO.setPatientAge(patientVO.getAge());
                    backlogInfoVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
                    backlogInfoVO.setPatientHeadUrl(patientVO.getHeadUrl());
                    backlogInfoVO.setPatientGender(patientVO.getGender());
                }
            }
            return backlogInfoVO;
        }).collect(Collectors.toList());
        return new PageResult<>(otherBacklogInfoVOS, (int) backlogPage.getTotal(), (int) backlogPage.getSize(), (int) backlogPage.getCurrent());
    }

    private void buildBacklogInfo(OtherBacklogInfoVO backlogInfoVO, BacklogVO backlogVO) {
        if (ObjectUtil.equals(backlogVO.getBusinessType(), BacklogBusinessTypeEnum.DOCTOR_BIND_BANK_CARD.getValue())) {
            //医生绑定银行卡
            backlogInfoVO.setBacklogTitle("银行卡待绑定");
            backlogInfoVO.setBacklogContent(backlogVO.getBacklogTitle());
        } else if (ObjectUtil.equals(backlogVO.getBusinessType(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue())) {
            //医生确认亲属卡协议
            backlogInfoVO.setBacklogTitle("待签署亲属卡授权协议");
            backlogInfoVO.setBacklogContent(backlogVO.getBacklogTitle());
        } else if (ObjectUtil.equals(backlogVO.getBusinessType(), BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue())) {
            //协定方审核
            backlogInfoVO.setBacklogTitle("协定方待审核");
            backlogInfoVO.setBacklogContent(backlogVO.getBacklogTitle());
        }
    }

    @Override
    public List<BacklogCategoryTypeVO> getBacklogCategoryTypeEnumList() {
        return Arrays.asList(OtherBacklogCategoryTypeEnum.values())
                .stream().map(s -> BacklogCategoryTypeVO.builder().typeId(s.getValue()).typeName(s.getName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getBackLogByDate(Integer businessType, Integer backlogStatus, String startDateStr, String endDateStr) throws ParseException {
        if (StrUtil.isEmpty(startDateStr) || StrUtil.isEmpty(endDateStr)) {
            return Lists.newArrayList();
        }
        Date searchStartTime = cn.hutool.core.date.DateUtil.beginOfMonth(new SimpleDateFormat(DateUtils.YYYY_MM).parse(startDateStr));
        Date searchEndTime = cn.hutool.core.date.DateUtil.endOfMonth(new SimpleDateFormat(DateUtils.YYYY_MM).parse(endDateStr));
        OtherBacklogReq otherBacklogReq = OtherBacklogReq.builder()
                .doctorUcId(UserUtil.getUserId())
                .backlogStatus(backlogStatus)
                .businessType(businessType)
                .searchStartTime(searchStartTime)
                .searchEndTime(searchEndTime)
                .build();
        QueryDoctorBacklogReq queryDoctorBacklogReq = buildSearchParam(otherBacklogReq);
        List<BacklogVO> backlogList = this.baseMapper.queryBacklogList(queryDoctorBacklogReq);
        if (CollectionUtil.isEmpty(backlogList)) {
            return Lists.newArrayList();
        }
        if (ObjectUtil.equals(BacklogConstant.BACKLOG_STATUS_TODO, backlogStatus)) {
            Map<String, List<BacklogVO>> groupedMap = backlogList.stream()
                    .filter(s -> s.getCreatedAt().after(searchStartTime))
                    .collect(Collectors.groupingBy(entity -> new SimpleDateFormat(DateUtils.YYYY_MM_DD).format(entity.getCreatedAt())));
            Set<String> dates = Sets.newHashSet(groupedMap.keySet());
            if (new Date().before(searchEndTime) && CollectionUtil.isNotEmpty(backlogList)) {
                dates.add(LocalDate.now().toString());
            }
            return Lists.newArrayList(dates);
        } else if (ObjectUtil.equals(BacklogConstant.BACKLOG_STATUS_DONE, backlogStatus)) {
            Map<String, List<BacklogVO>> groupedMap = backlogList.stream().collect(Collectors.groupingBy(entity -> new SimpleDateFormat(DateUtils.YYYY_MM_DD).format(entity.getCompleteTime())));
            return Lists.newArrayList(groupedMap.keySet());
        } else if (ObjectUtil.equals(BacklogConstant.BACKLOG_STATUS_EXPIRE, backlogStatus)) {
            Map<String, List<BacklogVO>> groupedMap = backlogList.stream().collect(Collectors.groupingBy(entity -> new SimpleDateFormat(DateUtils.YYYY_MM_DD).format(entity.getExpiredTime())));
            return Lists.newArrayList(groupedMap.keySet());
        }
        return Lists.newArrayList();
    }

    @Override
    public Long getNextBackLogBussinessId(Integer bussinessType, Long previousBussinessId) {
        BacklogVO nextBackLogInfo = getNextBackLogInfo(bussinessType, previousBussinessId);
        return Optional.ofNullable(nextBackLogInfo).map(BacklogVO::getBusinessId).orElse(null);
    }

    private QueryDoctorBacklogReq buildSearchParam(OtherBacklogReq otherBacklogReq) {
        QueryDoctorBacklogReq queryDoctorBacklogReq = QueryDoctorBacklogReq.builder()
                .doctorUcId(otherBacklogReq.getDoctorUcId())
                .backlogStatus(otherBacklogReq.getBacklogStatus())
                .backlogBusinessTypeList(Lists.newArrayList(otherBacklogReq.getBusinessType()))
                .sortType(QueryDoctorBacklogReq.SORTBY_CREATETIME_DESC)
                .build();
        if (Objects.nonNull(otherBacklogReq.getSearchStartTime())) {
            Calendar startCalendar = Calendar.getInstance();
            startCalendar.setTime(otherBacklogReq.getSearchStartTime());
            startCalendar.set(Calendar.HOUR_OF_DAY, 0);
            startCalendar.set(Calendar.MINUTE, 0);
            startCalendar.set(Calendar.SECOND, 0);
            queryDoctorBacklogReq.setSearchStartTime(startCalendar.getTime());
        }
        if (Objects.nonNull(otherBacklogReq.getSearchEndTime())) {
            Calendar endCalendar = Calendar.getInstance();
            endCalendar.setTime(otherBacklogReq.getSearchEndTime());
            endCalendar.set(Calendar.HOUR_OF_DAY, 23);
            endCalendar.set(Calendar.MINUTE, 59);
            endCalendar.set(Calendar.SECOND, 59);
            queryDoctorBacklogReq.setSearchEndTime(endCalendar.getTime());
        }
        if (Objects.isNull(otherBacklogReq.getBusinessType())) {
            queryDoctorBacklogReq.setBacklogBusinessTypeList(Arrays.asList(OtherBacklogCategoryTypeEnum.values())
                    .stream().flatMap(a -> a.getBacklogBusinessTypeList().stream())
                    .collect(Collectors.toList()));
        } else {
            OtherBacklogCategoryTypeEnum backlogCategoryTypeEnum = OtherBacklogCategoryTypeEnum.getBacklogCategoryTypeEnumByValue(otherBacklogReq.getBusinessType());
            queryDoctorBacklogReq.setBacklogBusinessTypeList(Optional.ofNullable(backlogCategoryTypeEnum).map(OtherBacklogCategoryTypeEnum::getBacklogBusinessTypeList).orElse(null));
        }
        if (Objects.isNull(otherBacklogReq.getBacklogStatus())) {
            queryDoctorBacklogReq.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO);
            //queryDoctorBacklogReq.setBacklogStatusList(Lists.newArrayList(BacklogConstant.BACKLOG_STATUS_DONE, BacklogConstant.BACKLOG_STATUS_EXPIRE));
        }
        return queryDoctorBacklogReq;
    }

    @Override
    public Result<PageResult<BacklogVO>> doctorBacklogList(BacklogRequest backlogRequest) {

        // 校验身份信息
        checkLoginInfo(backlogRequest.getUcDoctorId());

        // 查询列表
        Page<BacklogVO> page = new Page<>(backlogRequest.getPageNo(), backlogRequest.getPageSize());
        IPage<BacklogVO> backlogPage = this.baseMapper.doctorBacklogListByType(page, backlogRequest, getBusinessType(backlogRequest));
        backlogPage.getRecords().stream().forEach(i -> {
            i.setRemindTimestamp(i.getRemindTime().getTime());
        });
        List<BacklogVO> records = backlogPage.getRecords();
        //医生工作台版本兼容性处理
        records = records.stream().filter(s -> !Lists.newArrayList(BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue()
                , BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue()).contains(s.getBusinessType())).collect(Collectors.toList());

        //新版本
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StringUtils.isNotBlank(v)) {
            String replace = v.replace(".", "");
            int version = Integer.parseInt(replace);
            if (version >= Integer.parseInt(cureBacklogLimitVersion)) {
                List<BacklogVO> backlogVOS = Lists.newArrayList();
                if (Objects.isNull(backlogRequest.getBusinessType()) && backlogRequest.getPageNo() == 1) {
                    LambdaQueryWrapper<BacklogEntity> queryWrapper = new LambdaQueryWrapper<BacklogEntity>()
                            .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode())
                            .eq(BacklogEntity::getUcOwnerId, backlogRequest.getUcDoctorId())
                            .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                            .eq(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.DOCTOR_TOMORROW_CURE.getValue())
                            .orderByDesc(BacklogEntity::getCreatedAt);
                    List<BacklogEntity> backlogEntityList = baseMapper.selectList(queryWrapper);
                    if (CollectionUtil.isNotEmpty(backlogEntityList)) {
                        for (BacklogEntity backlogEntity : backlogEntityList) {
                            BacklogVO backlogVO = BeanUtil.copyProperties(backlogEntity, BacklogVO.class);
                            backlogVO.setBacklogId(backlogEntity.getId());
                            // 处理一下高亮字段集合
                            addHighlight(backlogVO, backlogEntity.getBacklogContent());
                            backlogVOS.add(backlogVO);
                        }
                        if (CollectionUtil.isNotEmpty(records)) {
                            records.addAll(0, backlogVOS);
                        } else {
                            records = backlogVOS;
                        }
                    }
                }
            }
        }
        convertThirdBacklog(records);
        // 组装结果
        PageResult<BacklogVO> pageResult = new PageResult<>(records, (int) backlogPage.getTotal(),
                (int) backlogPage.getSize(), (int) backlogPage.getCurrent());
        return Result.success(pageResult);
    }

    private void convertThirdBacklog(List<BacklogVO> backlogList) {
        // 三方待办的businessType最终返回客户端都是10，确保我们这边新增数字营销项目，有三方待办后，他们还是能走跳转逻辑
        List<Integer> thirdPartyPacklogTypeList = Lists.newArrayList(BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue(),
                BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue());
        backlogList.forEach(backlogVO -> {
            if (thirdPartyPacklogTypeList.contains(backlogVO.getBusinessType())) {
                backlogVO.setBusinessType(BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue());
            }
        });
    }

    private void addHighlight(BacklogVO backlogVO, String backlogContent) {
        List<String> highlights = new ArrayList<>();
        // 正则表达式匹配数字和“明天(XXXX年XX月XX日)”
        String regex = "(\\d+位?)|(明天\\(\\d{4}年\\d{2}月\\d{2}日\\))";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(backlogContent);
        // 遍历匹配结果
        while (matcher.find()) {
            // 添加高亮文本到列表
            highlights.add(matcher.group());
        }
        backlogVO.setHighlightList(highlights);
    }

    private List<Integer> getBusinessType(BacklogRequest backlogRequest) {
        List<Integer> typeList = Lists.newArrayList();
        if (Objects.nonNull(backlogRequest.getBusinessType())) {
            typeList.add(backlogRequest.getBusinessType());
            return typeList;
        }
        typeList = Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue(),
                BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue(),
                BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue(),
                BacklogBusinessTypeEnum.DOCTOR_BIND_BANK_CARD.getValue(),
                BacklogBusinessTypeEnum.DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT.getValue(),
                BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue(),
                BacklogBusinessTypeEnum.DOCTOR_TOMORROW_CURE.getValue());
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StringUtils.isBlank(v)) {
            return typeList;
        }
        String replace = v.replace(".", "");
        int version = Integer.parseInt(replace);
        if (version >= Integer.parseInt(prescriptionAuditLimitVersion)) {
            typeList.add(BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue());
            return typeList;
        }
        return typeList;
    }

    private Boolean checkOldVersion() {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StringUtils.isBlank(v)) {
            return Boolean.FALSE;
        }
        String replace = v.replace(".", "");
        int version = Integer.parseInt(replace);
        if (version >= Integer.parseInt(limitVersion)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }


    @Override
    public Result<Integer> doctorBacklogCount(Long ucDoctorId) {
        // 校验身份信息
        checkLoginInfo(ucDoctorId);

        // 查询数量
        LambdaQueryWrapper<BacklogEntity> query = Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getUcOwnerId, ucDoctorId)
                // 2022.08.12以前的旧版本客户端使用这个接口，这个时间以前的待办类型只有预约挂号
                .eq(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        int count = this.count(query);

        return Result.success(count);
    }

    @Override
    public Result<BacklogCountStatisticsVO> doctorBacklogCountStatistics(Long ucDoctorId) {
        // 校验身份信息
        checkLoginInfo(ucDoctorId);

        LambdaQueryWrapper<BacklogEntity> query = Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getUcOwnerId, ucDoctorId)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .notIn(BacklogEntity::getBusinessType, Lists.newArrayList(BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue(), BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue()))
                //.lt(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue())
                .select(BacklogEntity::getExpiredTime);
        if (checkOldVersion()) {
            //老版本 不查询新增的Type
            List<Integer> typeList = Arrays.asList(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue(), BacklogBusinessTypeEnum.PATIENT_APPLY_XUFANG.getValue(), BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue());
            query.in(BacklogEntity::getBusinessType, typeList);
        }
        List<BacklogEntity> backlogEntityList = this.list(query);
        BacklogCountStatisticsVO resultVO = new BacklogCountStatisticsVO();
        if (CollectionUtils.isEmpty(backlogEntityList)) {
            resultVO.setExpireCnt(0);
            resultVO.setPendingCnt(0);
            return Result.success(resultVO);
        }
        Long expireCnt = backlogEntityList.stream().filter(backlogEntity -> new Date().compareTo(backlogEntity.getExpiredTime()) > 0).count();
        resultVO.setExpireCnt(expireCnt.intValue());
        resultVO.setPendingCnt(backlogEntityList.size() - expireCnt.intValue());

        //ReserveStatisticsResponse response = cureFeignPlus.getLastDrReserveStatistics(ucDoctorId);
        //resultVO.setReserveUnReadCnt(response == null ? 0 : response.getUnReadCount());
        //通知变成待办、不展示红点
        resultVO.setReserveUnReadCnt(0);
        return Result.success(resultVO);
    }

    private void checkLoginInfo(Long ucDoctorId) {
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(UserUtil.getRole()), "请登录医生账号");
        AssertUtils.notTrue(!ucDoctorId.equals(UserUtil.getUserId()), "登录信息与参数不匹配，请传正确的医生用户中心id");
    }

    @Override
    public Result<Void> doctorBacklogRepair() {
        // 查询所有状态为待确认的历史数据进行校验
        LambdaQueryWrapper<BacklogEntity> query = Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM)
                .eq(BacklogEntity::getBacklogOwnerType, 0)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<BacklogEntity> list = this.list(query);
        log.error("doctorBacklogRepair 查询出list.size={}", list.size());
        if (CollectionUtil.isEmpty(list)) {
            log.info("doctorBacklogRepair select empty!");
            return Result.success();
        }
        List<Long> reserveIds = list.stream().map(BacklogEntity::getBusinessId).collect(Collectors.toList());
        Map<String, List<Long>> map = new HashMap<>();
        map.put("toConfirm", reserveIds);
        Result<List<Long>> result = cureFeignClient.getFilterReserveIds(map);
        if (!result.isSuccess()) {
            log.error("doctorBacklogRepair 筛选状态失败");
            return Result.failed("doctorBacklogRepair 筛选状态失败");
        }
        // 筛选出需要置为失效的数据： 即 待确认data里面不包含
        List<Long> data = result.getData();
        List<Long> updateIds = list.stream().filter(i -> !data.contains(i.getBusinessId())).map(BacklogEntity::getId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(updateIds)) {
            log.info("doctorBacklogRepair, 筛选后没有需要更新的数据");
            return Result.success();
        }
        boolean update = this.update(Wrappers.<BacklogEntity>lambdaUpdate().in(BacklogEntity::getId, updateIds)
                .set(BacklogEntity::getBacklogStatus, 1)
                .set(BacklogEntity::getChangedBy, 666));
        log.info("doctorBacklogRepair 已处理更新{}条待办状态,更新结果{}", updateIds.size(), update);
        return Result.success();
    }

    @Override
    public Result<Void> repairBusinessTypeRemark() {
        //查询所有businessType为0，remark为空的数据
        LambdaQueryWrapper<BacklogEntity> query = Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY)
                .eq(BacklogEntity::getBacklogOwnerType, 0)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(BacklogEntity::getRemark, "")
                .orderByDesc(BacklogEntity::getChangedAt);
        List<BacklogEntity> backlogEntityList = this.list(query);
        if (CollectionUtils.isEmpty(backlogEntityList)) {
            log.info("repairBusinessTypeRemark[]is empty");
            return Result.success();
        }

        int pageSize = repairBusinessTypeRemarkSize.intValue();
        int pageCount = backlogEntityList.size() / pageSize + 1;
        log.info("repairBusinessTypeRemark[]pageSize:{} pageCount:{}", pageSize, pageCount);
        for (int t = 0; t < pageCount; t++) {
            try {
                int start = t * pageSize;
                int end = Math.min(backlogEntityList.size(), (t + 1) * pageSize);
                List<BacklogEntity> list = backlogEntityList.subList(start, end);
                if (CollectionUtils.isEmpty(list)) {
                    log.info("repairBusinessTypeRemark[]list[]is empty");
                    return Result.success();
                }
                List<BatchGroupIdsDTO> ucIds = new ArrayList<>();
                list.forEach(i -> {
                    if (Objects.nonNull(i.getUcOwnerId()) && Objects.nonNull(i.getBacklogToUserId())) {
                        BatchGroupIdsDTO batchGroupIdsDTO = new BatchGroupIdsDTO();
                        batchGroupIdsDTO.setUcDoctorId(i.getUcOwnerId());
                        batchGroupIdsDTO.setUcPatientId(i.getBacklogToUserId());
                        ucIds.add(batchGroupIdsDTO);
                    }
                });
                log.info("repairBusinessTypeRemark[]ucIds:{}", ucIds);
                if (CollectionUtils.isEmpty(ucIds)) {
                    log.info("repairBusinessTypeRemark[]ucIds[]empty");
                    return Result.success();
                }
                //根据医生ucUserId查询三方群
                CommonResponse<List<GroupIdsVO>> listCommonResponse = imServiceApi.batchGetGroupIds(ucIds);
                log.info("repairBusinessTypeRemark[]listCommonResponse:{}", listCommonResponse);
                if (!listCommonResponse.isSuccess() || CollectionUtils.isEmpty(listCommonResponse.getData())) {
                    log.info("repairBusinessTypeRemark[]listCommonResponse[]empty");
                    return Result.success();
                }
                //存在空数据则删除
                Iterator<GroupIdsVO> iterator = listCommonResponse.getData().iterator();
                while (iterator.hasNext()) {
                    GroupIdsVO next = iterator.next();
                    if (Objects.isNull(next.getGroupId()) || Objects.isNull(next.getUcDoctorId()) || Objects.isNull(next.getUcPatientId())) {
                        log.info("repairBusinessTypeRemark[]listCommonResponse[]some is null:{}", next);
                        iterator.remove();
                    }
                }
                Map<String, String> mapCollect = listCommonResponse.getData().stream().collect(Collectors.toMap(item -> item.getUcDoctorId() + "_" + item.getUcPatientId(), GroupIdsVO::getGroupId, (key1, key2) -> key2));
                log.info("repairBusinessTypeRemark[]mapCollect:{}", mapCollect);
                list.forEach(i -> {
                    String key = i.getUcOwnerId() + "_" + i.getBacklogToUserId();
                    if (Objects.nonNull(mapCollect.get(key))) {
                        this.update(Wrappers.<BacklogEntity>lambdaUpdate().eq(BacklogEntity::getId, i.getId())
                                .set(BacklogEntity::getRemark, mapCollect.get(key)));
                        log.info("repairBusinessTypeRemark[]update[]groupId:{} key:{} remark:{} update:{}", i.getId(), key, mapCollect.get(key), Boolean.TRUE);
                    }
                });
            } catch (Exception e) {
                log.error("repairBusinessTypeRemark失败:{}", e);
            }
        }
        return Result.success();
    }

    @Override
    public void closeBacklog(Long backlogId) {
        if (this.update(Wrappers.<BacklogEntity>lambdaUpdate()
                .eq(BacklogEntity::getId, backlogId)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .set(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_DONE))) {
            log.info("关闭医生待办成功,backlogId:{}", JSONObject.toJSONString(backlogId));
        }
        BacklogEntity backlogEntity = getById(backlogId);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlogEntity.getId()), Boolean.TRUE);
    }

    @Override
    public void invalidBacklog(FollowupFeedbackPlanSendDTO dto) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT);
        LocalDate date = StringUtils.isNotBlank(dto.getParam()) ? LocalDate.parse(dto.getParam(), dtf) : LocalDate.now();
        List<BacklogEntity> backlogList = getBacklogList(date, dto.getUcDoctorIds());
        List<BacklogEntity> updateBacklog = backlogList.stream().map(i -> {
            BacklogEntity backlogEntity = new BacklogEntity();
            backlogEntity.setId(i.getId());
            backlogEntity.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_EXPIRE);
            return backlogEntity;
        }).collect(Collectors.toList());
        List<Long> ids = updateBacklog.stream().map(BacklogEntity::getId).collect(Collectors.toList());
        log.info("待办过期定时任务，更新数据:{}", JSONObject.toJSONString(ids));
        this.updateBatchById(updateBacklog);
    }

    private List<BacklogEntity> getBacklogList(LocalDate date, List<Long> ucDoctorIds) {
        LambdaQueryWrapper<BacklogEntity> query = Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .in(BacklogEntity::getBusinessType, invalidBacklogType)
                .in(CollUtil.isNotEmpty(ucDoctorIds), BacklogEntity::getUcOwnerId, ucDoctorIds)
                .eq(BacklogEntity::getBacklogOwnerType, BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .lt(BacklogEntity::getCreatedAt, date.atStartOfDay())
                .ge(BacklogEntity::getCreatedAt, date.minusDays(1).atStartOfDay());
        return this.list(query);
    }

    /**
     * 每天一点半去将过期的三方回调待办给失效掉
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidThirdPartyHealthTaskBacklogJob(String param) {
        log.info("定时任务——过期的三方回调待办进行失效 / 奖励已领取待办失效开始执行 入参 param:{}", param);
        // 捞出所有三方的待办（三方type、进行中、未删除）
        LambdaQueryWrapper<BacklogEntity> wrapper = Wrappers.<BacklogEntity>lambdaQuery()
                .in(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue(), BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<BacklogEntity> thirdPartyBacklogList = this.list(wrapper);
        Map<Long, List<BacklogEntity>> doctorThirdPartyBacklogMap = thirdPartyBacklogList.stream().collect(Collectors.groupingBy(BacklogEntity::getUcOwnerId));
        // 查找医生信息（获取电话号码）
        List<DoctorVO> doctorVOList = doctorFeignPlus.selectByUcUserId(new ArrayList<>(doctorThirdPartyBacklogMap.keySet()));
        Map<Long, DoctorVO> doctorMap = doctorVOList.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, d -> d, (v1, v2) -> v1));
        List<BacklogEntity> toBeInvalidated = new ArrayList<>();
        doctorThirdPartyBacklogMap.forEach((ucUserId, backlogs) -> {
            DoctorVO doctorVO = doctorMap.get(ucUserId);
            if (ObjectUtil.isNull(doctorVO) || StringUtils.isBlank(doctorVO.getPhone())) {
                // 可选：记录日志说明医生信息缺失
                log.info("查询不到当前医生信息：ucUserId:{}", ucUserId);
                return;
            }
            backlogs.forEach(backlog -> {
                try {
                    // 只有慧医道的奖励待办才需要进行失效   huiYiDaoRewardBacklogTitleList
                    if (ObjectUtil.notEqual(BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue(), backlog.getBusinessType())
                            || (CollectionUtil.isNotEmpty(huiYiDaoRewardBacklogTitleList) && !huiYiDaoRewardBacklogTitleList.contains(backlog.getBacklogTitle()))) {
                        // 不是慧医道 and 奖励待办
                        log.info("定时任务——奖励已领取待办失效，当前待办不是慧医道奖励待办，backlog:{}", backlog);
                        return;
                    }
                    String remark = backlog.getRemark();
                    if (StringUtils.isBlank(remark)) {
                        // 没有项目ID
                        log.info("定时任务——奖励已领取待办失效，当前待办没有关联慧医道的项目ID，backlog:{}", backlog);
                        return;
                    }
                    Long projectId = Long.parseLong(remark.trim());
                    // 调用三方接口（需实现第三方服务客户端）
                    ProjectRewardInfoRequest request = new ProjectRewardInfoRequest();
                    request.setProjectId(String.valueOf(projectId));
                    request.setMobile(doctorVO.getPhone());
                    HuiYiDaoModel huiYiDaoModel = thirdPartyClientPlus.projectRewardInfo(request);
                    if (ObjectUtil.isNull(huiYiDaoModel) || ObjectUtil.isNull(huiYiDaoModel.getReward())) {
                        return;
                    }
                    // 接口返回false时(不存在奖励)需要失效待办
                    if (!huiYiDaoModel.getReward()) {
                        toBeInvalidated.add(backlog);
                    }
                } catch (Exception e) {
                    // 处理第三方接口调用异常
                    log.error("获取该医生参与的项目奖励方法异常, projectId:{}, ucDoctorId:{}, e:", backlog.getRemark(), ucUserId, e);
                }
            });
        });
        // 时间到期失效(捞出所有的三方回调的医生待办)
        LocalDateTime currentDateTime = LocalDateTime.now();
        Date currentDate = Date.from(currentDateTime.atZone(ZoneId.systemDefault()).toInstant());
        LambdaQueryWrapper<BacklogEntity> query = wrapper
                // 过期时间 <= 当前时间
                .le(BacklogEntity::getExpiredTime, currentDate);
        // 时间过期的待办
        List<BacklogEntity> expiredBacklogList = this.list(query);
        // 失效待办
        List<BacklogEntity> resultBacklogList = new ArrayList<>(toBeInvalidated);
        resultBacklogList.addAll(expiredBacklogList);
        List<BacklogEntity> updateBacklog = resultBacklogList.stream().map(i -> {
            BacklogEntity backlogEntity = new BacklogEntity();
            backlogEntity.setId(i.getId());
            backlogEntity.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_EXPIRE);
            return backlogEntity;
        }).collect(Collectors.toList());
        List<Long> ids = updateBacklog.stream().map(BacklogEntity::getId).distinct().collect(Collectors.toList());
        log.info("定时任务——过期的三方回调待办进行失效 / 奖励已领取待办失效，更新数据:{}", JSONObject.toJSONString(ids));
        this.updateBatchById(updateBacklog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidThirdPartyHealthTaskBacklogForCms(InvalidHealthTaskBacklogRequest request) {
        if (ObjectUtil.isNull(request)) {
            return;
        }
        LambdaQueryWrapper<BacklogEntity> wrapper = Wrappers.<BacklogEntity>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(request.getUcDoctorIdList()), BacklogEntity::getUcOwnerId, request.getUcDoctorIdList())
                .eq(ObjectUtil.isNotNull(request.getBacklogBusinessType()), BacklogEntity::getBusinessType, request.getBacklogBusinessType())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<BacklogEntity> backlogEntityList = this.list(wrapper);
        List<BacklogEntity> updateBacklog = backlogEntityList.stream().map(i -> {
            BacklogEntity backlogEntity = new BacklogEntity();
            backlogEntity.setId(i.getId());
            backlogEntity.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_EXPIRE);
            return backlogEntity;
        }).collect(Collectors.toList());
        List<Long> ids = updateBacklog.stream().map(BacklogEntity::getId).collect(Collectors.toList());
        log.info("失效三方调用健康接口生成的医生待办（CMS端待办开关），更新数据:{}", JSONObject.toJSONString(ids));
        this.updateBatchById(updateBacklog);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(ids, Boolean.TRUE);
    }

    /**
     * 获取下一个待处理的待办 (按照时间倒序)
     *
     * @param bussinessType       待办类型
     * @param previousBussinessId 当前待办BussinessId
     * @return
     */
    public BacklogVO getNextBackLogInfo(Integer bussinessType, Long previousBussinessId) {
        BacklogEntity previousBacklogEntity = this.getOne(new LambdaQueryWrapper<BacklogEntity>().eq(BacklogEntity::getBusinessType, bussinessType)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(BacklogEntity::getBusinessId, previousBussinessId));
        if (Objects.isNull(previousBacklogEntity)) {
            return null;
        }
        BacklogEntity backlogEntity = this.getOne(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, bussinessType)
                .eq(BacklogEntity::getUcOwnerId, previousBacklogEntity.getUcOwnerId())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .lt(BacklogEntity::getCreatedAt, previousBacklogEntity.getCreatedAt())
                .orderByDesc(BacklogEntity::getId)
                .last("limit 1"));
        if (Objects.isNull(backlogEntity)) {
            backlogEntity = this.getOne(Wrappers.<BacklogEntity>lambdaQuery()
                    .eq(BacklogEntity::getBusinessType, Objects.nonNull(bussinessType) ? bussinessType : previousBacklogEntity.getBusinessType())
                    .eq(BacklogEntity::getUcOwnerId, previousBacklogEntity.getUcOwnerId())
                    .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                    .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                    .ne(BacklogEntity::getBusinessId, previousBussinessId)
                    .orderByDesc(BacklogEntity::getCreatedAt)
                    .last("limit 1"));
            if (Objects.isNull(backlogEntity)) {
                return null;
            }
        }
        BacklogVO backlogVO = BeanUtil.copyProperties(backlogEntity, BacklogVO.class);
        backlogVO.setBacklogId(backlogEntity.getId());
        return backlogVO;
    }

    @Override
    public BacklogExtVO getNextBackLogInfoExt(Integer bussinessType, Long previousBackLogId) {
        log.info("getNextBackLogInfoExt bussinessType:{},previousBackLogId:{}", bussinessType, previousBackLogId);
        BacklogVO nextBackLogInfo = getNextBackLogInfo(bussinessType, previousBackLogId);
        if (Objects.isNull(nextBackLogInfo)){
            return null;
        }
        BacklogExtVO backlogExtVO = BeanUtil.copyProperties(nextBackLogInfo, BacklogExtVO.class);
        List<MedicationRequireDTO> listRequires = recomFeignPlus.listRequireByIds(Lists.newArrayList(nextBackLogInfo.getBusinessId()));
        Optional.ofNullable(listRequires)
                .filter(CollUtil::isNotEmpty)
                .flatMap(ls -> ls.stream().findFirst())
                .ifPresent(r -> {
                    backlogExtVO.setPatientId(r.getPatientId());
                    backlogExtVO.setInstanceSn(r.getParentInstanceSn());
                    List<PrescriptionInstanceRelationResponse> list = recomFeignPlus.listByParentSn(Sets.newHashSet(r.getParentInstanceSn()));
                    AtomicReference<Integer> prescriptionType = new AtomicReference<>(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue());
                    list.forEach(pir -> {
                        if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(pir.getInstanceType()) && pir.getInstanceBusinessType().equals(0)) {
                            prescriptionType.set(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue());
                        }
                    });
                    backlogExtVO.setPrescriptionType(prescriptionType.get());
                });

        return backlogExtVO;
    }

    @Override
    public BacklogDoctorTeamConsultVO getBacklogDoctorTeamConsultById(Long backlogId) {
        BacklogEntity entity = this.getById(backlogId);
        if (Objects.isNull(entity)) {
            throw new BusinessException("代办不存在！");
        }
        Long ucPatientId = entity.getBacklogToUserId();
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
        if (Objects.isNull(patientVO)) {
            throw new BusinessException("患者不存在！");
        }
        // 获取团队患者池
        DoctorTeamPatientInfoVO infoVO = getDoctorTeamPatient(entity);
        String projectCode = ActivityEnum.CLIMACTERIC.getCode();
        if (StringUtils.isNotBlank(entity.getRemark())){
            projectCode = entity.getRemark();
        }
        ActivityManageInfoResponse project = userFeignPlus.getByCode(projectCode);
        return buildBacklogDoctorTeamConsultVO(patientVO, infoVO, entity, project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BacklogDoctorConsultVO processPendingConsult(BacklogDoctorTeamConsultRequest request) {
        Long userId = UserUtil.getUserId();
        Assert.isTrue(Objects.nonNull(request.getBacklogId()), () -> new BusinessException("待办id不能为空"));
        Assert.isTrue(Objects.nonNull(request.getHandType()), () -> new BusinessException("处理类型不能为空"));

        BacklogEntity entity = this.getById(request.getBacklogId());
        if (Objects.isNull(entity)) {
            throw new BusinessException("代办不存在，请刷新！");
        }
        BacklogDoctorConsultVO vo = new BacklogDoctorConsultVO();
        log.info("处理医生团队待接诊待办：request:{},ucDoctorId:{}", JSONObject.toJSONString(request), userId);
        //增加redis 锁
        String redisKey = RedisKeyGenerator.getBacklogDoctorConsultLock(entity.getBusinessId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            throw new BusinessException("系统正忙，请稍后再试！");
        }
        try {
            if (request.getHandType().equals(BacklogConstant.REJECT_CONSULT)) {
                // 拒绝接诊
                rejectConsult(entity);
            } else if (request.getHandType().equals(BacklogConstant.ACCEPT_CONSULT)) {
                // 接诊
                acceptConsult(entity, vo, userId);
            } else {
                throw new BusinessException("处理类型错误");
            }
        } finally {
            //清除缓存
            redisTemplate.delete(redisKey);
        }
        return vo;
    }

    @Override
    public void invalidDoctorTeamConsultBacklog(FollowupFeedbackPlanSendDTO dto) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<BacklogEntity> query = Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getValue())
                .in(CollUtil.isNotEmpty(dto.getUcDoctorIds()), BacklogEntity::getUcOwnerId, dto.getUcDoctorIds())
                .eq(BacklogEntity::getBacklogOwnerType, BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .lt(BacklogEntity::getExpiredTime, now);
        List<BacklogEntity> list = this.list(query);

        List<BacklogEntity> updateBacklog = list.stream().map(i -> {
            BacklogEntity backlogEntity = new BacklogEntity();
            backlogEntity.setId(i.getId());
            backlogEntity.setUcOwnerId(i.getUcOwnerId());
            backlogEntity.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_EXPIRE);
            return backlogEntity;
        }).collect(Collectors.toList());
        List<Long> ids = updateBacklog.stream().map(BacklogEntity::getId).collect(Collectors.toList());
        log.info("失效医生团队待接诊过期待办，更新数据:{}", JSONObject.toJSONString(ids));
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        List<Long> infoIds = list.stream().map(BacklogEntity::getBusinessId).collect(Collectors.toList());
        // 修改团队医生患者池失效标识
        DoctorTeamPatientInfoDTO doctorTeamPatientInfoDTO = new DoctorTeamPatientInfoDTO();
        doctorTeamPatientInfoDTO.setIds(infoIds);
        doctorTeamPatientInfoDTO.setBindStatus(ActivityBindStatusEnum.NOT_CONSULTED.getValue());
        doctorFeignPlus.updateBatchBindStatus(doctorTeamPatientInfoDTO);

        // 修改待办状态
        this.updateBatchById(updateBacklog);

        // 发送刷新医生待办消息
        List<Long> ucDoctorIds = updateBacklog.stream().map(BacklogEntity::getUcOwnerId).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(ucDoctorIds)) {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg();
            backlogMqMsg.setUcOwnerIds(ucDoctorIds);
            mqMessageHandler.sendMsg(refreshDoctorTasksTopic, null, backlogMqMsg);
        }
    }

    @Override
    public void refreshDoctorTasks(BacklogMqMsg message) {
        List<Long> ucOwnerIds = message.getUcOwnerIds();
        if (CollUtil.isEmpty(ucOwnerIds)) {
            return;
        }
        String ucDoctorIds = ucOwnerIds.stream().map(String::valueOf).collect(Collectors.joining(StrUtil.COMMA));
        log.info("刷新医生待办，ucDoctorIds:{}", ucDoctorIds);
        CmdMessageDTO dto = new CmdMessageDTO();
        dto.setChatType(ChartTypeEnum.USERS.getValue());
        dto.setAction(MsgTypeEnum.REFRESH_DOCTOR_BACKLOG.getBusinessType());
        dto.setTo(ucDoctorIds);
        dto.setToType(UserTypeEnum.DOCTOR);
        dto.setData(Collections.emptyMap());
        dto.setExtension(Collections.emptyMap());
        imRemotePlus.sendCmdMessageBatch(dto);
    }

    private void rejectConsult(BacklogEntity entity) {
        if (!entity.getBacklogStatus().equals(BacklogConstant.BACKLOG_STATUS_TODO)) {
            throw new BusinessException(String.valueOf(BaseExceptionCodes.FAILED_DOCTOR_TEAM_CONSULT), FAILED_DOCTOR_TEAM_CONSULT_MSG);
        }

        BacklogEntity backlogEntity = new BacklogEntity();
        backlogEntity.setId(entity.getId());
        backlogEntity.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_EXPIRE);
        backlogEntity.setBusinessStatus(BacklogConstant.BUSINESS_STATUS_ACCEPT_CONSULT);
        baseMapper.updateById(backlogEntity);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(entity.getId()), Boolean.TRUE);

        // 查询同一个患者咨询医生团队的所有待办
        List<BacklogEntity> backlogEntities = this.list(new LambdaQueryWrapper<BacklogEntity>()
                .eq(BacklogEntity::getBusinessType, entity.getBusinessType())
                .eq(BacklogEntity::getBusinessId, entity.getBusinessId())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO));

        // 还有待处理的待办直接返回
        if (CollUtil.isNotEmpty(backlogEntities)) {
            log.info("还有待处理的待办直接返回，businessType:{},businessId:{}", entity.getBusinessType(), entity.getBusinessId());
            return;
        }

        // 修改患者池绑定状态、时间和绑定医生id
        DoctorTeamPatientInfoDTO dto = new DoctorTeamPatientInfoDTO();
        dto.setId(entity.getBusinessId());
        dto.setBindStatus(ActivityBindStatusEnum.NOT_CONSULTED.getValue());
        doctorFeignPlus.updateBindStatus(dto);
    }

    private void acceptConsult(BacklogEntity entity, BacklogDoctorConsultVO vo, Long userId) {
        // 校验待办状态
        LambdaQueryWrapper<BacklogEntity> queryWrapper = new LambdaQueryWrapper<BacklogEntity>()
                .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(BacklogEntity::getBusinessId, entity.getBusinessId())
                .eq(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getValue());
        List<BacklogEntity> backlogEntityList = baseMapper.selectList(queryWrapper);

        List<BacklogEntity> dongList = backlogEntityList.stream().filter(i -> BacklogConstant.BACKLOG_STATUS_DONE.equals(i.getBacklogStatus())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(dongList)) {
            throw new BusinessException(String.valueOf(BaseExceptionCodes.FAILED_DOCTOR_TEAM_CONSULT), FAILED_DOCTOR_TEAM_CONSULT_MSG);
        }

        // 完成自己的待办
        BacklogEntity backlogEntity = new BacklogEntity();
        backlogEntity.setId(entity.getId());
        backlogEntity.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_DONE);
        baseMapper.updateById(backlogEntity);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(entity.getId()), Boolean.TRUE);

        // 失效团队其他人的待办
        List<BacklogEntity> updateList = backlogEntityList.stream()
                .filter(i -> BacklogConstant.BACKLOG_STATUS_TODO.equals(i.getBacklogStatus()))
                .filter(i -> !i.getId().equals(entity.getId()))
                .map(i -> {
                    BacklogEntity backlog = new BacklogEntity();
                    backlog.setId(i.getId());
                    backlog.setUcOwnerId(i.getUcOwnerId());
                    backlog.setBacklogStatus(BacklogConstant.BACKLOG_STATUS_EXPIRE);
                    return backlog;
                }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(updateList)) {
            this.updateBatchById(updateList);
            backlogGetuiPushHandler.sendPushBacklogNoticeMq(updateList.stream().map(BacklogEntity::getId).collect(Collectors.toList()), Boolean.TRUE);
        }

        // 建立医患绑定关系
        BindDoctorRequest bindDoctorRequest = new BindDoctorRequest();
        bindDoctorRequest.setUcDoctorId(userId);
        bindDoctorRequest.setUcPatientId(entity.getBacklogToUserId());
        // 跟年期项目来源
        if (StringUtils.isBlank(entity.getRemark())){
            bindDoctorRequest.setBindSource(UcUserSourceEnum.CLIMACTERIC.getValue());
        }else {
            Integer sourceByCode = userFeignPlus.getSourceByCode(entity.getRemark());
            bindDoctorRequest.setBindSource(sourceByCode);
        }

        bindDoctorRequest.setBindBusinessType(ActivityUserBindSourceEnum.SCAN_PROJECT_BINDING_DOCTOR.getCode());
        String string = patientFeignPlus.bindDoctorWithSource(bindDoctorRequest);
        vo.setGroupId(string);

        PatientVO patientVO = patientFeignPlus.selectByUcUserId(entity.getBacklogToUserId());
        // 发起免费问诊 cure服务
        CureConsultVO cureConsultVO = cureFeignPlus.doctorTeamStartConsult(userId, patientVO.getUcUserId());

        // 修改患者池绑定状态、时间和绑定医生id
        DoctorTeamPatientInfoDTO dto = new DoctorTeamPatientInfoDTO();
        dto.setId(entity.getBusinessId());
        DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(userId);
        dto.setBindDoctorId(doctorVO.getId());
        dto.setBindStatus(ActivityBindStatusEnum.BINDING_SUCCESSFUL.getValue());
        dto.setConsultId(cureConsultVO.getConsultId());
        doctorFeignPlus.updateBindStatus(dto);

        // 发送刷新医生待办消息
        List<Long> ucDoctorIds = updateList.stream().map(BacklogEntity::getUcOwnerId).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(ucDoctorIds)) {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg();
            backlogMqMsg.setUcOwnerIds(ucDoctorIds);
            mqMessageHandler.sendMsg(refreshDoctorTasksTopic, null, backlogMqMsg);
        }
        UserSendGnqScaleResultMqMsg userSendGnqScaleResultMqMsg = new UserSendGnqScaleResultMqMsg();
        userSendGnqScaleResultMqMsg.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        userSendGnqScaleResultMqMsg.setUcPatientId(patientVO.getUcUserId());
        userSendGnqScaleResultMqMsg.setUcDoctorId(userId);
        userSendGnqScaleResultMqMsg.setProjectCode(entity.getRemark());
        mqMessageHandler.sendMsg(sendGnqScaleResultTopic, null, userSendGnqScaleResultMqMsg);
    }

    private DoctorTeamPatientInfoVO getDoctorTeamPatient(BacklogEntity entity) {
        DoctorTeamPatientInfoListRequest request = new DoctorTeamPatientInfoListRequest();
        request.setId(entity.getBusinessId());
        List<DoctorTeamPatientInfoVO> teamList = doctorFeignPlus.queryDoctorTeamPatientInfo(request);
        if (CollUtil.isEmpty(teamList)) {
            throw new BusinessException("未查询到患者绑定医生团队！");
        }
        DoctorTeamPatientInfoVO infoVO;
        if (teamList.size() == 1) {
            infoVO = teamList.get(0);
        } else {
            infoVO = teamList.stream().max(Comparator.comparing(DoctorTeamPatientInfoVO::getPickTime)).orElse(new DoctorTeamPatientInfoVO());
        }
        return infoVO;
    }

    private BacklogDoctorTeamConsultVO buildBacklogDoctorTeamConsultVO(PatientVO patientVO, DoctorTeamPatientInfoVO infoVO, BacklogEntity entity, ActivityManageInfoResponse project) {
        BacklogDoctorTeamConsultVO vo = new BacklogDoctorTeamConsultVO();
        vo.setPatientId(patientVO.getId());
        vo.setUcPatientId(patientVO.getUcUserId());
        vo.setPatientName(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
        vo.setHeadUrl(patientVO.getHeadUrl());
        vo.setAge(patientVO.getAge());
        vo.setGender(patientVO.getGender());
        vo.setTeamLeaderName(infoVO.getDoctorTeamName());
        vo.setProjectName(project.getProjectName());
        long diffInMillis = entity.getExpiredTime().getTime() - new Date().getTime();
        // 将毫秒转换为秒
        vo.setExpiryCountdown(diffInMillis / 1000);
        return vo;
    }
}
