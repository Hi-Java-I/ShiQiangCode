package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.GroupNoticeMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.NoticeMqMsg;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.vo.recom.RecommendCureListVO;
import com.drstrong.health.im.config.ConversationNumConfig;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.dto.ChatRecordCountDTO;
import com.drstrong.health.im.domain.dto.MassGroupDTO;
import com.drstrong.health.im.domain.dto.MassGroupNewDTO;
import com.drstrong.health.im.domain.dto.PrivateChatGroupBdDTO;
import com.drstrong.health.im.domain.entity.Doctor;
import com.drstrong.health.im.domain.entity.ImGroupNotice;
import com.drstrong.health.im.domain.entity.ImGroupOperateRecord;
import com.drstrong.health.im.domain.entity.Patient;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.domain.mongo.ImOperationRecord;
import com.drstrong.health.im.domain.vo.AssistantDoctorResponse;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.domain.vo.GroupInfoVO;
import com.drstrong.health.im.domain.vo.GroupSettingVO;
import com.drstrong.health.im.domain.vo.WaitForReplyInfoVO;
import com.drstrong.health.im.entity.DrTeam;
import com.drstrong.health.im.feign.plus.AdAssistantFeignClientPlus;
import com.drstrong.health.im.feign.plus.OrderFeignPlus;
import com.drstrong.health.im.feign.plus.RecommendFeignPlus;
import com.drstrong.health.im.manager.ImGroupManager;
import com.drstrong.health.im.mapper.DrRecordRelationMapper;
import com.drstrong.health.im.mapper.PatientMapper;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.remote.DoctorAssistantRemotePlus;
import com.drstrong.health.im.remote.DoctorFeignRemotePlus;
import com.drstrong.health.im.remote.UserRemoteApiPlus;
import com.drstrong.health.im.service.*;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.ISessionSnapshotMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.im.service.mongo.ImOperationMongoService;
import com.drstrong.health.im.util.JacksonUtils;
import com.drstrong.health.im.util.QiWeiMessageUtil;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.response.HospitalResponse;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorTeamPatientInfoVO;
import com.easemob.im.server.model.EMBlock;
import com.easemob.im.server.model.EMGroup;
import com.easemob.im.server.model.EMUser;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.RateLimiter;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.domain.DoctorCommonConfigItemDto;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.xxl.job.core.context.XxlJobHelper;
import com.drstrong.health.im.domain.entity.DrRecordRelation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.groovy.util.Maps;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * @description: 群组服务实现类
 * @author: xushaohua
 * @date: 2021-8-5
 */
@Slf4j
@Service
public class GroupServiceImpl implements IGroupService {

    @Autowired
    private ImGroupManager groupManager;

    @Autowired
    private ImGroupMongoService imGroupMongoService;

    @Autowired
    private IChatRecordMongoService chatRecordMongoService;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private DrRecordRelationMapper drRecordRelationMapper;

    @Autowired
    private ImUserGroupSettingService groupSettingService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${url.default.patientHeadUrl}")
    private String defaultPatientHeadUrl;

    @Autowired
    IImGroupOperateRecordService iImGroupOperateRecordService;

    @Autowired
    IImGroupNoticeService iImGroupNoticeService;

    @Autowired
    IMessageService iMessageService;

    @Autowired
    private ISessionSnapshotMongoService sessionSnapshotMongoService;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value(value = "${health.im.rocketmq.topic.admin-24h-no-handle-notice}")
    private String _24hAdminNotHandleTopic;

    /**
     * 管理员未处理群通知消息，过期时间（单位秒）。
     * 2022.6.29由原先的24小时改成10天
     */
    @Value(value = "${health.im.rocketmq.delay-seconds.admin-no-handle-notice}")
    private Long noHandleNoticeDelaySeconds;

    @Value(value = "${health.im.optimization.last.chat.record.switch:true}")
    private Boolean optimizationLastChatRecordSwitch;

    @Value(value = "${health.im.optimization.last.chat.record.minus.month:6}")
    private Long optimizationLastChatRecordMinusMonth;

    /**
     * 通过配置开关控制是否异步处理
     */
    @Value("${workOrderGroup.async.enable:true}")
    private boolean enableAsync;

    /**
     *  分割批次数量
     */
    @Value("${workOrderGroup.async.batchSize:3}")
    private int asyncBatchSize;

    @Autowired
    ImUserGroupSettingService imUserGroupSettingService;

    @Autowired
    private ImOperationMongoService operationMongoService;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IDrTeamService drTeamService;

    @Autowired
    private IUserService userService;

    @Resource
    private IGroupMemberSnapshotService groupMemberSnapshotService;

    @Resource
    private ConversationNumConfig conversationNumConfig;

    @Resource
    private DoctorFeignRemotePlus doctorFeignRemotePlus;

    @Resource
    AdAssistantFeignClientPlus adAssistantFeignClientPlus;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Resource
    private UserRemoteApiPlus userRemoteApiPlus;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    RecommendFeignPlus recommendFeignPlus;

    @Resource
    OrderFeignPlus orderFeignPlus;

    /**
     * 创建一个限速器，每1秒，产生10个令牌  考虑到其他
     */
    private static RateLimiter removeRateLimiter = RateLimiter.create(20, 1, TimeUnit.SECONDS);

    /**
     * 创建一个限速器，每1秒，产生30个令牌  考虑到其他
     */
    private static RateLimiter rateLimiter = RateLimiter.create(20, 1, TimeUnit.SECONDS);

    /**
     * 创建一个限速器，每1秒，产生30个令牌  考虑到其他
     */
    private static RateLimiter addRateLimiter = RateLimiter.create(20, 1, TimeUnit.SECONDS);

    /**
     * 15个线程  无界有序队列
     */
    private static ThreadPoolExecutor executor = new ThreadPoolExecutor(15, 15,
            30, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(),
            Executors.defaultThreadFactory(), new ThreadPoolExecutor.CallerRunsPolicy());

    /**
     * 具有BD的IM群类型
     */
    private static final Set<Integer> HAS_BD_GROUP_TYPE_LIST = Sets.newHashSet(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT, Constant.GROUP_TYPE.PATIENT_TO_DA);

    @Override
    @Transactional
    public CommonResponse<CreateGroupVO> createPublicGroup(CreateGroupDTO createGroupDTO) {
        // 群聊中必须包含患者
        List<GroupMemberDTO> patients = createGroupDTO.getGroupMembers().stream()
                .filter(i -> i.getIdentityType() == 0).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(patients) || patients.size() != 1) {
            log.error("createPublicGroup param error, patient number must be 1 ! param:{}", createGroupDTO);
            return CommonResponse.fail("参数错误，必须包含患者");
        }
        // 校验mongo是否存在该群聊
        Long patientId = patients.get(0).getUserId();
        String groupId = imGroupMongoService.getGroupIdByOwnerAndPatient(createGroupDTO.getOwner(), patientId);
        if (StringUtils.isNotEmpty(groupId)) {
            log.error("群组已存在，不需要重复创建,直接返回groupId={}", groupId);
            return CommonResponse.success(new CreateGroupVO(groupId));
        }

        // 构建存mongo参数 未设置groupId
        ImGroup imGroup = BeanMapper.map(createGroupDTO, ImGroup.class);
        imGroup.setDescription(createGroupDTO.getOwnerInfo().getUsername() + "-" + patients.get(0).getUsername()
                + "的医患群聊").setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT).setGroupBusinessId(String.valueOf(patientId));

        // 此处保险点其实应该加锁 防止同一个请求的并发问题生成多个群组
        // 从环信获取是否有创建过医患群，有则返回群id, 没有则返回null (如果有多个医患群 则清除)
        // checkAndSaveRemoteGroup(imGroup);

        // 确认环信不存在该群聊后（即未设置groupId时）才真正开始创建群聊
        createAndSave(createGroupDTO, imGroup);

        return StringUtils.isEmpty(imGroup.getGroupId()) ? CommonResponse.fail("创建群聊失败")
                : CommonResponse.success(new CreateGroupVO(imGroup.getGroupId(), imGroup.getOwner().toString(), imGroup.getGroupBusinessId()));
    }

    @Override
    public CommonResponse<CreatPrivateGroupVO> createPrivateGroup(CreatePrivateGroupDTO createGroupDTO) {
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genCreatePrivateGroupKey(createGroupDTO.getOwner(), createGroupDTO.getDoctorId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 20, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", key);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        // 查询是否存在
        CommonResponse<EMUser> response = userService.getOne(String.valueOf(createGroupDTO.getDoctorId()), UserTypeEnum.DOCTOR);
        if (!response.isSuccess() || response.getData() == null) {
            return CommonResponse.fail("该用户不存在环信中，请重试");
        }
        ImGroup exitGroup = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(createGroupDTO.getOwner(), createGroupDTO.getDoctorId().toString(),Constant.GROUP_TYPE.PATIENT_TO_DA);
        if (exitGroup != null) {
            log.info("私聊群组已存在，不需要重复创建,直接返回groupId={}", exitGroup.getGroupId());
            redisTemplate.delete(key);
            return CommonResponse.success(CreatPrivateGroupVO.builder().groupId(exitGroup.getGroupId()).build());
        }
        try {
            // 构建存mongo参数 未设置groupId
            ImGroup imGroup = BeanMapper.map(createGroupDTO, ImGroup.class);
            imGroup.setDescription(createGroupDTO.getDescription()!=null ? createGroupDTO.getDescription(): createGroupDTO.getOwnerInfo().getUsername() + "(" + createGroupDTO.getDoctorName() + ")"+"的患者私聊群")
                    .setGroupType(Constant.GROUP_TYPE.PATIENT_TO_DA)
                    .setGroupBusinessId(String.valueOf(createGroupDTO.getDoctorId()))
                    .setDeleteFlag(Boolean.FALSE);
            // 群名称没有值时设置值
            if (StringUtils.isEmpty(imGroup.getGroupName())) {
                imGroup.setGroupName(createGroupDTO.getOwnerInfo().getUsername() + "-" + createGroupDTO.getDoctorName());
            }
            // 确认环信不存在该群聊后（即未设置groupId时）才真正开始创建群聊
            createAndSave(createGroupDTO, imGroup);
            return StringUtils.isEmpty(imGroup.getGroupId()) ? CommonResponse.fail("创建群聊失败")
                    : CommonResponse.success(new CreatPrivateGroupVO(imGroup.getGroupId(), imGroup.getOwner().toString(), imGroup.getGroupBusinessId()));
        }finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse<PrivateGroupVO> getPrivateGroup(Long patientId, Long doctorId) {
        ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(patientId, doctorId.toString(),Constant.GROUP_TYPE.PATIENT_TO_DA);
        if (group != null) {
            PrivateGroupVO privateGroupVO = new PrivateGroupVO();
            privateGroupVO.setGroupId(group.getGroupId());
            privateGroupVO.setGroupMembers(
                    group.getGroupMembers() != null ?
                            group.getGroupMembers().stream().filter(i -> !i.getDeleteFlag()).
                                    map(i -> {
                                        GroupMemberInfoVO groupMemberInfoVO = new GroupMemberInfoVO();
                                        groupMemberInfoVO.setUsername(i.getUsername());
                                        groupMemberInfoVO.setUcUserId(i.getUserId());
                                        groupMemberInfoVO.setIdentityType(i.getIdentityType());
                                        return groupMemberInfoVO;
                                    }).
                                    collect(Collectors.toList())
                            : new ArrayList<>());
            return CommonResponse.success(privateGroupVO);
        } else {
            return CommonResponse.success();
        }
    }

    @Override
    @Transactional
    public CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfo(JoinGetDaGroupDTO groupDTO) {
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genWorkOrderPatientDaKey(groupDTO.getPatientOwnerInfo().getUserId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 20, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", key);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }

        try {
            Long patientId = groupDTO.getPatientOwnerInfo().getUserId();
            Long daUserId = groupDTO.getDaInfo().getUserId();
            PatientDaGroupVO vo = new PatientDaGroupVO();
            // 查询是否已存在该患者和医助的群
            ImGroup group = imGroupMongoService.getPatientDaGroupInfo(patientId);
            if (group != null) {
                // 群聊已存在： 查询群成员是否包含该医助
                List<GroupMember> groupMembers = group.getGroupMembers();
                if (!CollectionUtils.isEmpty(groupMembers)) {
                    boolean match = groupMembers.stream().anyMatch(i -> GroupMemberContant.DOCTOR_ASSISTANT.equals(i.getIdentityType())
                            && i.getUserId().equals(daUserId)
                            && (i.getDeleteFlag() == null || !i.getDeleteFlag()));
                    if (match) {
                        // 包含该医助 则直接返回
                        vo.setVoType(PatientDaGroupVO.TYPE_EXIST).setGroupId(group.getGroupId());
                    } else {
                        // 不包含则加入群组
                        GroupMemberDTO daInfo = groupDTO.getDaInfo();
                        daInfo.setGroupId(group.getGroupId());
                        this.addGroupMember(daInfo);
                        vo.setVoType(PatientDaGroupVO.TYPE_JOIN).setGroupId(group.getGroupId());
                    }
                } else {
                    GroupMemberDTO daInfo = groupDTO.getDaInfo();
                    daInfo.setGroupId(group.getGroupId());
                    this.addGroupMember(daInfo);
                    vo.setVoType(PatientDaGroupVO.TYPE_JOIN).setGroupId(group.getGroupId());
                }
            } else {
                // 群聊不存在 则直接创建患者和医助的群聊
                CommonResponse<CreateGroupVO> response = createPatientDaGroup(groupDTO);
                if (!response.isSuccess()) {
                    log.error("创建患者医助群组失败，code:{}, msg：{}", response.getCode(), response.getMsg());
                    return CommonResponse.fail("创建群组失败，请稍后再试");
                }
                vo.setVoType(PatientDaGroupVO.TYPE_CREATE).setGroupId(response.getData().getGroupId());
            }

            /**
             * 查询并返回群成员及群主基本信息
             */
            ImGroup groupInfo = imGroupMongoService.getPatientDaGroupInfo(patientId);
            List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(groupInfo);

            // 设置患者信息
            GroupMemberInfoVO patientInfo = getPatientGroupMemberInfoVO(vos);
            vo.setPatientInfo(patientInfo);

            // 设置医生助手信息
            List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
            vo.setDoctorAssistantInfos(doctorAssistants);
            return CommonResponse.success(vo);
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse<PatientDaGroupVO> joinAndGetDaMemberInfoNew(JoinGetDaGroupDTO groupDTO) {
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genWorkOrderPatientDaKey(groupDTO.getPatientOwnerInfo().getUserId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 20, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", key);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        try {
            Long patientId = groupDTO.getPatientOwnerInfo().getUserId();
            Long daUserId = groupDTO.getDaInfo().getUserId();
            String groupBusinessId = String.valueOf(groupDTO.getDoctorInfo().getUserId());
            PatientDaGroupVO vo = new PatientDaGroupVO();
            // 查询是否已存在该患者和医助的群
            ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(patientId, groupBusinessId, Constant.GROUP_TYPE.PATIENT_TO_DA);
            if (group != null) {
                // 群聊已存在： 查询群成员是否包含该医助
                List<GroupMember> groupMembers = group.getGroupMembers();
                if (!CollectionUtils.isEmpty(groupMembers)) {
                    boolean match = groupMembers.stream().anyMatch(i -> GroupMemberContant.DOCTOR_ASSISTANT.equals(i.getIdentityType())
                            && i.getUserId().equals(daUserId)
                            && (i.getDeleteFlag() == null || !i.getDeleteFlag()));
                    if (match) {
                        // 包含该医助 则直接返回
                        vo.setVoType(PatientDaGroupVO.TYPE_EXIST).setGroupId(group.getGroupId());
                    } else {
                        // 不包含则加入群组
                        GroupMemberDTO daInfo = groupDTO.getDaInfo();
                        daInfo.setGroupId(group.getGroupId());
                        this.addGroupMember(daInfo);
                        vo.setVoType(PatientDaGroupVO.TYPE_JOIN).setGroupId(group.getGroupId());
                    }
                } else {
                    // 不包含则加入群组
                    GroupMemberDTO daInfo = groupDTO.getDaInfo();
                    daInfo.setGroupId(group.getGroupId());
                    this.addGroupMember(daInfo);
                    vo.setVoType(PatientDaGroupVO.TYPE_JOIN).setGroupId(group.getGroupId());
                }
            } else {
                // 群聊不存在 则直接创建患者和医助的群聊
                CommonResponse<CreateGroupVO> response = createPatientDaGroupNew(groupDTO);
                if (!response.isSuccess()) {
                    log.error("创建患者医助群组失败，code:{}, msg：{}", response.getCode(), response.getMsg());
                    return CommonResponse.fail("创建群组失败，请稍后再试");
                }
                vo.setVoType(PatientDaGroupVO.TYPE_CREATE).setGroupId(response.getData().getGroupId());
            }

            /**
             * 查询并返回群成员及群主基本信息
             */
            ImGroup groupInfo = imGroupMongoService.getPrivateGroupByGroupId(patientId, vo.getGroupId());
            List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(groupInfo);

            // 设置患者信息
            GroupMemberInfoVO patientInfo = getPatientGroupMemberInfoVO(vos);
            vo.setPatientInfo(patientInfo);

            // 设置医生助手信息
            List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
            vo.setDoctorAssistantInfos(doctorAssistants);
            return CommonResponse.success(vo);
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    @Transactional
    public CommonResponse<WorkOrderGroupInfoVO> joinAndGetMemberInfo(DaJoinGroupDTO joinGroupDTO) {
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genWorkOrderDoctorPatientKey(joinGroupDTO.getGroupId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 20, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", key);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }

        try {
            // 校验群组存在
            ImGroup group = imGroupMongoService.getGroupInfo(joinGroupDTO.getGroupId());
            if (group == null) {
                return CommonResponse.fail("群组不存在");
            }
            if (group.getGroupType() != Constant.GROUP_TYPE.DOCTOR_TO_PATIENT && group.getGroupType() != Constant.GROUP_TYPE.PATIENT_TO_DA
                    && group.getGroupType() != Constant.GROUP_TYPE.PATIENT_TO_PLATFORM && group.getGroupType() != Constant.GROUP_TYPE.DOCTOR_TO_DA) {
                return CommonResponse.fail("群组类型异常");
            }
            // 未加入则加入群组  已加入不处理
            daJoinGroup(joinGroupDTO, group);

            // 查询并返回信息
            WorkOrderGroupInfoVO vo = getWorkOrderGroupInfo(group);
            return CommonResponse.success(vo);
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse<Void> joinGroups(DaGroupsChangeDTO daGroupsChangeDTO) {
        processGroupsChange(daGroupsChangeDTO, this::joinGroup);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> removeGroups(DaGroupsChangeDTO daGroupsChangeDTO) {
        processGroupsChange(daGroupsChangeDTO, this::removeGroup);
        return CommonResponse.success();
    }

    private void processGroupsChange(DaGroupsChangeDTO daGroupsChangeDTO, BiConsumer<DaGroupsChangeDTO, String> action) {
        daGroupsChangeDTO.getGroupTypeList().forEach(groupType -> {
            if (CollectionUtil.isNotEmpty(daGroupsChangeDTO.getUcPatientId())) {
                daGroupsChangeDTO.getUcPatientId().forEach(patientId -> handleGroupChange(daGroupsChangeDTO, patientId, groupType, action));
            } else {
                handleGroupChange(daGroupsChangeDTO, null, groupType, action);
            }
        });
    }

    private void handleGroupChange(DaGroupsChangeDTO daGroupsChangeDTO, Long patientId, Integer groupType, BiConsumer<DaGroupsChangeDTO, String> action) {
        CommonResponse<PatientGroupChatIdDTO> result = getPatientGroupIdByUcPatientIdAndUcDoctorId(patientId, daGroupsChangeDTO.getUcDoctorId(), groupType);
        if (result.isSuccess()) {
            String groupId = result.getData().getFirstNonNullValue();
            if (StrUtil.isNotEmpty(groupId)) {
                action.accept(daGroupsChangeDTO, groupId);
            }
        }
    }

    private void joinGroup(DaGroupsChangeDTO daGroupsChangeDTO, String groupId) {
        DaJoinGroupDTO daJoinGroupDTO = BeanUtil.toBean(daGroupsChangeDTO, DaJoinGroupDTO.class);
        daJoinGroupDTO.setGroupId(groupId);
        joinAndGetMemberInfo(daJoinGroupDTO);
    }

    private void removeGroup(DaGroupsChangeDTO daGroupsChangeDTO, String groupId) {
        removeGroupMember(groupId, daGroupsChangeDTO.getUcUserId(), UserTypeEnum.DOCTOR_ASSISTANT);
    }

    private WorkOrderGroupInfoVO getWorkOrderGroupInfo(ImGroup group) {
        WorkOrderGroupInfoVO vo = new WorkOrderGroupInfoVO();
        vo.setGroupId(group.getGroupId()).setGroupType(group.getGroupType()).setGroupBusinessId(group.getGroupBusinessId());

        // 设置问诊信息  处理问诊聊天中是否有问诊状态    redis查询是否有问诊中的状态
        setConsultInfoVO(vo, group);

        // 设置成员信息
        setGroupMemberInfo(vo, group);
        return vo;
    }

    private void setGroupMemberInfo(WorkOrderGroupInfoVO vo, ImGroup group) {
        // 查询群成员及群主基本信息
        List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(group);

        // 设置患者信息
        GroupMemberInfoVO patientInfo = getPatientGroupMemberInfoVO(vos);
        vo.setPatientInfo(patientInfo);

        // 设置医生助手信息
        List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
        vo.setDoctorAssistantInfos(doctorAssistants);

        if (group.getGroupType() == Constant.GROUP_TYPE.DOCTOR_TO_PATIENT || group.getGroupType() == Constant.GROUP_TYPE.DOCTOR_TO_DA) {
            // 设置医生信息
            GroupMemberInfoVO doctorInfo = vos.stream().filter(i -> i.getIdentityType()
                    .equals(GroupMemberContant.DOCTOR)).findFirst().get();
            vo.setDoctorInfo(doctorInfo);
        }
        // 设置销售信息
        List<GroupMemberInfoVO> bdInfos = getDaGroupMemberInfoVOS(vos, GroupMemberContant.ASSISTANT);
        vo.setAssistantInfos(bdInfos);

        // 设置医生辅助账号信息
        List<GroupMemberInfoVO> dhInfos = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_HELPER);
        vo.setDoctorHelperInfos(dhInfos);
    }

    private List<GroupMemberInfoVO> getDhGroupMemberInfoVOS(List<GroupMemberInfoVO> vos, Integer doctorAssistant) {
        if(ArrayUtil.isEmpty(vos)){
            return null;
        }
        vos = vos.stream().filter(i -> doctorAssistant
                .equals(i.getIdentityType())).collect(Collectors.toList());
        //辅助号环信ID
        setEmUserId(vos);
        return vos;
    }

    private List<GroupMemberInfoVO> getDaGroupMemberInfoVOS(List<GroupMemberInfoVO> vos, Integer doctorAssistant) {
        if(CollUtil.isEmpty(vos)){
            return Collections.emptyList();
        }
        return vos.stream().filter(i -> doctorAssistant
                .equals(i.getIdentityType())).collect(Collectors.toList());
    }

    private GroupMemberInfoVO getPatientGroupMemberInfoVO(List<GroupMemberInfoVO> vos) {
        GroupMemberInfoVO patientInfo = null;
        if (CollUtil.isEmpty(vos)) {
            return patientInfo;
        }
        List<GroupMemberInfoVO> patientMemberInfoVos = vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.PATIENT)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(patientMemberInfoVos)) {
            patientInfo = patientMemberInfoVos.stream().findFirst().get();
            if (StringUtils.isEmpty(patientInfo.getHeadUrl())) {
                patientInfo.setHeadUrl(defaultPatientHeadUrl);
            }
        }
        return patientInfo;
    }

    private List<GroupMemberInfoVO> getGroupMemberInfoVOS(ImGroup group) {
        List<GroupMember> memberInfos = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(group.getGroupMembers())) {
            memberInfos.addAll(group.getGroupMembers());
        }
        // List<GroupMember> memberInfos = group.getGroupMembers();
        memberInfos.add(group.getOwnerInfo());
        List<GroupMemberInfoVO> vos = BeanMapper.mapList(memberInfos, GroupMember.class, GroupMemberInfoVO.class);
        vos.forEach(i-> {
            Long ucUserId = Long.valueOf(i.getUserId());
            String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(i.getIdentityType()));
            i.setUcUserId(ucUserId);
            i.setUserId(emUserId);
        });
        return vos;
    }

    private void setConsultInfoVO(WorkOrderGroupInfoVO vo, ImGroup group) {
        // 当且仅当为医患群的时候 需要设置问诊信息
        if (group.getGroupType() != Constant.GROUP_TYPE.DOCTOR_TO_PATIENT) {
            return;
        }
        ConsultInfoVO consultInfo = new ConsultInfoVO();
        String consultKey = RedisKeyGenerator.genConsultKey(group.getOwner(), Long.valueOf(group.getGroupBusinessId()));
        Map<Object, Object> map = redisTemplate.opsForHash().entries(consultKey);
        consultInfo.setConsultStatus("-1");
        if (!map.isEmpty()) {
            consultInfo.setConsultId(map.get(ConsultConstant.CONSULT_ID_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_ID_KEY).toString() : null);
            consultInfo.setConsultStatus(map.get(ConsultConstant.CONSULT_STATUS_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_STATUS_KEY).toString() : null);
            consultInfo.setConsultType(map.get(ConsultConstant.CONSULT_TYPE_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_TYPE_KEY).toString() : null);
            consultInfo.setConsultPrice(map.get(ConsultConstant.CONSULT_PRICE_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_PRICE_KEY).toString() : null);
            consultInfo.setCreatorType(map.get(ConsultConstant.CONSULT_CREATOR_TYPE_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_CREATOR_TYPE_KEY).toString() : null);
        }
        vo.setConsultInfo(consultInfo);
        // 价格不为空时设置问诊价格 单位分
        if (StringUtils.isNotEmpty(consultInfo.getConsultPrice())) {
            vo.setCharge(consultInfo.getConsultPrice());
        }
    }

    private void daJoinGroup(DaJoinGroupDTO joinGroupDTO, ImGroup group) {
        //辅助账号角色加入群聊
        boolean isDoctorHelper = ObjectUtil.isNotNull(joinGroupDTO.getRoleType()) && ObjectUtil.equals(UserTypeEnum.DOCTOR_HELPER.getValue(), joinGroupDTO.getRoleType());
        GroupMemberDTO daInfo = new GroupMemberDTO().setUserId(joinGroupDTO.getUcUserId())
                .setIdentityType(isDoctorHelper ? UserTypeEnum.DOCTOR_HELPER.getValue() : GroupMemberContant.DOCTOR_ASSISTANT)
                .setUsername(joinGroupDTO.getUsername())
                .setHeadUrl(joinGroupDTO.getHeadUrl()).setGroupId(group.getGroupId());
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (!CollectionUtils.isEmpty(groupMembers)) {
            boolean match = groupMembers.stream().anyMatch(i -> {
                boolean isDoctorAssistant = GroupMemberContant.DOCTOR_ASSISTANT.equals(i.getIdentityType());
                boolean isDaUserIdMatch = i.getUserId().equals(joinGroupDTO.getUcUserId());
                boolean isNotDeleted = i.getDeleteFlag() == null || !i.getDeleteFlag();
                if (isDoctorHelper) {
                    return UserTypeEnum.DOCTOR_HELPER.getValue().equals(i.getIdentityType()) && isDaUserIdMatch && isNotDeleted;
                } else {
                    return isDoctorAssistant && isDaUserIdMatch && isNotDeleted;
                }
            });
            if (!match) {
                this.addGroupMember(daInfo);
            }
        } else {
            this.addGroupMember(daInfo);
        }
    }

    private CommonResponse<CreateGroupVO> createPatientDaGroup(JoinGetDaGroupDTO groupDTO) {
        // 校验mongo是否存在该群聊
        GroupMemberDTO patientInfo = groupDTO.getPatientOwnerInfo();
        ImGroup group = imGroupMongoService.getPatientDaGroupInfo(patientInfo.getUserId());
        if (group != null) {
            log.error("群组已存在，不需要重复创建,直接返回groupId={}", group.getGroupId());
            return CommonResponse.success(new CreateGroupVO(group.getGroupId()));
        }

        // 构建存group的mongo参数 未设置groupId
        CreateGroupDTO createGroupDTO = new CreateGroupDTO();
        ImGroup imGroup = getPatientDaImGroup(groupDTO, createGroupDTO);

        // 确认环信不存在该群聊后（即未设置groupId时）才真正开始创建群聊
        createAndSave(createGroupDTO, imGroup);

        return StringUtils.isEmpty(imGroup.getGroupId()) ? CommonResponse.fail("创建群聊失败")
                : CommonResponse.success(new CreateGroupVO(imGroup.getGroupId()
                , imGroup.getOwner().toString(), imGroup.getGroupBusinessId()));
    }

    private CommonResponse<CreateGroupVO> createPatientDaGroupNew(JoinGetDaGroupDTO groupDTO) {
        // 校验mongo是否存在该群聊
        GroupMemberDTO patientInfo = groupDTO.getPatientOwnerInfo();
        ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(patientInfo.getUserId(),
                String.valueOf(groupDTO.getDoctorInfo().getUserId()), Constant.GROUP_TYPE.PATIENT_TO_DA);
        if (group != null) {
            log.error("群组已存在，不需要重复创建,直接返回groupId={}", group.getGroupId());
            return CommonResponse.success(new CreateGroupVO(group.getGroupId()));
        }

        // 构建存group的mongo参数 未设置groupId
        CreateGroupDTO createGroupDTO = new CreateGroupDTO();
        ImGroup imGroup = getPatientDaImGroup(groupDTO, createGroupDTO);

        // 确认环信不存在该群聊后（即未设置groupId时）才真正开始创建群聊
        createAndSave(createGroupDTO, imGroup);

        return StringUtils.isEmpty(imGroup.getGroupId()) ? CommonResponse.fail("创建群聊失败")
                : CommonResponse.success(new CreateGroupVO(imGroup.getGroupId()
                , imGroup.getOwner().toString(), imGroup.getGroupBusinessId()));
    }


    private CommonResponse<CreateGroupVO> createDoctorDaGroup(DoctorDaGroupDTO dto) {
        // 校验mongo是否存在该群聊
        GroupMemberDTO doctorOwnerInfo = dto.getDoctorOwnerInfo();
        ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(doctorOwnerInfo.getUserId(),
                String.valueOf(doctorOwnerInfo.getUserId()), Constant.GROUP_TYPE.DOCTOR_TO_DA);
        if (group != null) {
            log.error("群组已存在，不需要重复创建,直接返回groupId={}", group.getGroupId());
            return CommonResponse.success(new CreateGroupVO(group.getGroupId()));
        }

        // 构建存group的mongo参数 未设置groupId
        CreateGroupDTO createGroupDTO = new CreateGroupDTO();
        ImGroup imGroup = getDoctorDaImGroup(dto, createGroupDTO);

        // 确认环信不存在该群聊后（即未设置groupId时）才真正开始创建群聊
        createAndSave(createGroupDTO, imGroup);

        return StringUtils.isEmpty(imGroup.getGroupId()) ? CommonResponse.fail("创建群聊失败")
                : CommonResponse.success(new CreateGroupVO(imGroup.getGroupId()
                , imGroup.getOwner().toString(), imGroup.getGroupBusinessId()));
    }

    private ImGroup getPatientDaImGroup(JoinGetDaGroupDTO groupDTO, CreateGroupDTO createGroupDTO) {
        GroupMemberDTO patientInfo = groupDTO.getPatientOwnerInfo();
        GroupMemberDTO daInfo = groupDTO.getDaInfo();
        Date now = new Date();
        GroupMember ownerInfo = new GroupMember();
        GroupMember daMember = new GroupMember();
        List<GroupMember> groupMembers = new ArrayList<>();
        Long doctorUcUserId = groupDTO.getDoctorInfo().getUserId();
        String groupName = patientInfo.getUsername() + "-" + groupDTO.getDoctorInfo().getUsername();
        String description = patientInfo.getUsername() + "-" + groupDTO.getDoctorInfo().getUsername() + "医生的私聊群";
        // 设置群主（患者）信息
        ownerInfo.setUserId(patientInfo.getUserId()).setUsername(patientInfo.getUsername()).setDeleteFlag(false)
                .setHeadUrl(patientInfo.getHeadUrl()).setIdentityType(GroupMemberContant.PATIENT).setJoinTime(now);

        // 设置医助信息
        daMember.setUserId(daInfo.getUserId()).setUsername(daInfo.getUsername()).setDeleteFlag(false)
                .setHeadUrl(daInfo.getHeadUrl()).setIdentityType(ObjectUtil.isNotNull(daInfo.getIdentityType()) ? daInfo.getIdentityType() : GroupMemberContant.DOCTOR_ASSISTANT).setJoinTime(now);
        groupMembers.add(daMember);

        ImGroup group = new ImGroup().setGroupType(Constant.GROUP_TYPE.PATIENT_TO_DA).setOwner(patientInfo.getUserId())
                .setDescription(description).setGroupName(groupName).setCreateTime(now).setDeleteFlag(false)
                .setMaxMembers(200).setOwnerInfo(ownerInfo).setGroupMembers(groupMembers);
        if(null != doctorUcUserId){
            group.setGroupBusinessId(String.valueOf(doctorUcUserId));
        }
        // 设置创建群组的参数
        createGroupDTO.setOwner(group.getOwner()).setGroupName(group.getGroupName())
                .setCreateTime(group.getCreateTime()).setDescription(group.getDescription())
                .setMaxMembers(group.getMaxMembers()).setDeleteFlag(false)
                .setOwnerInfo(groupDTO.getPatientOwnerInfo())
                .setGroupMembers(Collections.singletonList(groupDTO.getDaInfo()));
        return group;
    }

    private ImGroup getDoctorDaImGroup(DoctorDaGroupDTO groupDTO, CreateGroupDTO createGroupDTO) {
        GroupMemberDTO doctorOwnerInfo = groupDTO.getDoctorOwnerInfo();
        GroupMemberDTO daInfo = groupDTO.getDaInfo();
        Date now = new Date();
        GroupMember ownerInfo = new GroupMember();
        GroupMember daMember = new GroupMember();
        List<GroupMember> groupMembers = new ArrayList<>();
        Long doctorUcUserId = doctorOwnerInfo.getUserId();
        String groupName = doctorOwnerInfo.getUsername() + "医生专属私聊群";
        String description = doctorOwnerInfo.getUsername() + "医生专属私聊群";
        // 设置群主（医生）信息
        ownerInfo.setUserId(doctorOwnerInfo.getUserId()).setUsername(doctorOwnerInfo.getUsername()).setDeleteFlag(false)
                .setHeadUrl(doctorOwnerInfo.getHeadUrl()).setIdentityType(GroupMemberContant.DOCTOR).setJoinTime(now);

        if(ObjectUtil.isNotNull(daInfo)){
            // 设置医助信息
            daMember.setUserId(daInfo.getUserId()).setUsername(daInfo.getUsername()).setDeleteFlag(false)
                    .setHeadUrl(daInfo.getHeadUrl()).setIdentityType(daInfo.getIdentityType()).setJoinTime(now);
            groupMembers.add(daMember);
        }

        ImGroup group = new ImGroup().setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_DA).setOwner(doctorOwnerInfo.getUserId())
                .setDescription(description).setGroupName(groupName).setCreateTime(now).setDeleteFlag(false)
                .setMaxMembers(200).setOwnerInfo(ownerInfo).setGroupMembers(groupMembers);
        if(null != doctorUcUserId){
            group.setGroupBusinessId(String.valueOf(doctorUcUserId));
        }
        // 设置创建群组的参数
        createGroupDTO.setOwner(group.getOwner()).setGroupName(group.getGroupName())
                .setCreateTime(group.getCreateTime()).setDescription(group.getDescription())
                .setMaxMembers(group.getMaxMembers()).setDeleteFlag(false)
                .setOwnerInfo(doctorOwnerInfo)
                .setGroupMembers(Collections.singletonList(groupDTO.getDaInfo()));
        return group;
    }

    private void createAndSave(CreateGroupDTO createGroupDTO, ImGroup imGroup) {
        if (StringUtils.isEmpty(imGroup.getGroupId())) {
            // 调环信创建群聊
            CommonResponse<CreateGroupVO> vo = groupManager.createPublicGroup(createGroupDTO);
            if (vo != null && vo.isSuccess()) {
                String groupId = vo.getData().getGroupId();
                imGroup.setGroupId(groupId);
                // 创建成功后保存数据库
                imGroupMongoService.saveGroupInfo(imGroup);
                //记录群快照
                groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            } else {
                log.error("创建群聊失败：" + vo == null ? "" : vo.getMsg());
            }
        }
    }

    private void privateChatGroupCreateAndSave(CreateGroupDTO createGroupDTO, ImGroup imGroup) {
        if (StringUtils.isEmpty(imGroup.getGroupId())) {
            // 调环信创建群聊
            CommonResponse<CreateGroupVO> vo = groupManager.createPrivateGroup(createGroupDTO);
            if (vo != null && vo.isSuccess()) {
                String groupId = vo.getData().getGroupId();
                imGroup.setGroupId(groupId);
                // 创建成功后保存数据库
                imGroupMongoService.saveGroupInfo(imGroup);
                //记录群快照
                groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            } else {
                log.error("创建群聊失败：" + vo == null ? "" : vo.getMsg());
            }
        }
    }

    private void checkAndSaveRemoteGroup(ImGroup imGroup) {
        // 通过医生和患者的公有群找出共同群组 共同群不为空时，继续查询环信通过群描述和群主确认是否是医患群
        Set<String> doctorPatientGroupIdSet = getDoctorPatientGroupIdSet(imGroup.getOwner(), imGroup.getGroupBusinessId());

        // 如果不为空，直接将第一个groupId当作群聊id设置到mongo存储即可，如果有多个，则清除多余数据
        if (!CollectionUtils.isEmpty(doctorPatientGroupIdSet)) {
            log.info("从环信获取到已创建的医患群ids：{}, 群组信息imGroup:{}", doctorPatientGroupIdSet, imGroup);
            List<String> commonGroupIds = new ArrayList<>(doctorPatientGroupIdSet);
            // 将第一个设置为最新群组
            String finalGroupId = commonGroupIds.get(0);
            imGroup.setGroupId(finalGroupId);
            imGroupMongoService.saveGroupInfo(imGroup);

            // 删除第一个群组后，如果有多余的就注销群
            commonGroupIds.remove(finalGroupId);
            if (commonGroupIds.size() > 0) {
                log.error("存在多个错误群组，删除这些群组：groupIds:{}", commonGroupIds);
                commonGroupIds.forEach(i -> groupManager.destroyGroup(i));
            }
        }
    }

    /**
     * 校验是否在环信中存在该群聊
     *
     * @param owner
     * @param patientId
     * @return
     */
    private Set<String> getDoctorPatientGroupIdSet(Long owner, String patientId) {

        // 获取医生和患者的公共群聊 遍历方式取其交集 得到commonGroupIds
        Set<String> doctorPatientGroupIdSet = new HashSet<>();
        // 单独处理医生和患者相同的情况 直接给她创建即可
        if (owner.toString().equals(patientId)) {
            return doctorPatientGroupIdSet;
        }
        CommonResponse<List<String>> doctors = getGroupList(owner, UserTypeEnum.DOCTOR);
        CommonResponse<List<String>> patients = getGroupList(Long.valueOf(patientId), UserTypeEnum.PATIENT);
        if (!CollectionUtils.isEmpty(doctors.getData()) && !CollectionUtils.isEmpty(patients.getData())) {
            Set<String> commonGroupIds = new HashSet<>();
            for (String patientGroupId : patients.getData()) {
                if (doctors.getData().contains(patientGroupId)) {
                    commonGroupIds.add(patientGroupId);
                }
            }
            // 公共群不为空时，继续判断是否是医患群， 筛选出医患群
            if (!CollectionUtils.isEmpty(commonGroupIds)) {
                for (String id : commonGroupIds) {
                    // 通过群描述进一步确认是医患群 （因为后续有医生和医生的群，并且需要删除多余群聊，所以还是需要区分群类型的）
                    CommonResponse<EMGroup> groupDetail = groupManager.getGroupDetail(id);
                    if (groupDetail == null) {
                        continue;
                    }
                    EMGroup data = groupDetail.getData();
                    // 医生id和环信id相同  不需要转化
                    if (data != null && data.getDescription() != null && data.getDescription().endsWith("的医患群聊")
                            && data.getOwner().equals(Long.toString(owner))) {
                        doctorPatientGroupIdSet.add(id);
                    }
                }
            }
        }
        return doctorPatientGroupIdSet;
    }

    @Override
    public CommonResponse<CreateGroupVO> initCreateGroup(CreateGroupDTO createGroupDTO) {
        // 群聊中必须包含患者
        List<Long> patients = createGroupDTO.getGroupMembers().stream()
                .filter(i -> i.getIdentityType() == 0).map(GroupMemberDTO::getUserId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(patients) || patients.size() != 1) {
            log.error("createPublicGroup param error, patient number must be 1 ! param:{}", createGroupDTO);
            return CommonResponse.fail("参数错误，必须包含患者");
        }
        // 校验是否存在该群聊  第一次执行不需要开启
        /*String groupId = imGroupMongoService.getGroupIdByOwnerAndPatient(createGroupDTO.getOwner(), patients.get(0));
        if (StringUtils.isNotEmpty(groupId)) {
            log.error("群组已存在，不需要重复创建,直接返回groupId={}", groupId);
            return CommonResponse.success(new CreateGroupVO(groupId));
        }*/

        // 创建
        CommonResponse<CreateGroupVO> vo = groupManager.initCreatePublicGroup(createGroupDTO);

        if (vo.isSuccess()) {
            // 存mongo
            ImGroup imGroup = BeanMapper.map(createGroupDTO, ImGroup.class);
            imGroup.setGroupId(vo.getData().getGroupId()).setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT)
                    // .setCreateTime(new Date())
                    .setGroupBusinessId(String.valueOf(patients.get(0)));
            imGroupMongoService.saveGroupInfo(imGroup);
            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(vo.getData().getGroupId());
        }
        return vo;
    }

    @Override
    public CommonResponse initDestroyGroup(String groupId) {
        return groupManager.initDestroyGroup(groupId);
    }

    @Override
    public CommonResponse destroyGroup(String groupId) {
        return groupManager.destroyGroup(groupId);
    }

    @Override
    public CommonResponse<GroupMemberVO> getGroupMembersInfo(String groupId, Long userId, Integer identityType) {
        // 查询群成员及群主基本信息
        List<GroupMember> memberInfos = imGroupMongoService.getGroupMembersInfo(groupId);
        List<GroupMemberInfoVO> vos = BeanMapper.mapList(memberInfos, GroupMember.class, GroupMemberInfoVO.class);
        // 获取医生 患者 和医助的信息
        GroupMemberInfoVO ownerInfo = vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.DOCTOR)
                && (i.getDeleteFlag() == null || !i.getDeleteFlag())).findFirst().get();
        GroupMemberInfoVO patientInfo = vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.PATIENT)
                // 暂时注释掉  因为报错影响面比较大  可通过其他方式监控异常数据
                // && (i.getDeleteFlag() == null || !i.getDeleteFlag())
        ).findFirst().get();
        patientInfo.setUserId(CommonConstant.PATIENT + patientInfo.getUserId());
        if (StringUtils.isEmpty(patientInfo.getHeadUrl())) {
            patientInfo.setHeadUrl(defaultPatientHeadUrl);
        }
        GroupMemberInfoVO assistantInfo = new GroupMemberInfoVO();
        Optional<GroupMemberInfoVO> first = vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.ASSISTANT)
                && (i.getDeleteFlag() == null || !i.getDeleteFlag())).findFirst();
        if (first.isPresent()) {
            assistantInfo = first.get();
            assistantInfo.setUserId(CommonConstant.ASSISTANT + assistantInfo.getUserId());
        }
        // 添加了医生助手角色
        List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);

        //医生辅助角色
        List<GroupMemberInfoVO> doctorHelpers = getDhGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_HELPER);

        // 处理问诊聊天中是否有问诊状态    redis查询是否有问诊中的状态
        ConsultInfoVO consultInfo = new ConsultInfoVO();
        String consultKey = String.format(RedisKeyGenerator.genConsultKey(Long.valueOf(ownerInfo.getUserId()),
                Long.valueOf(patientInfo.getUserId().substring(1))));
        Map<Object, Object> map = redisTemplate.opsForHash().entries(consultKey);
        consultInfo.setConsultStatus("-1");
        if (!map.isEmpty()) {
            consultInfo.setConsultId(map.get(ConsultConstant.CONSULT_ID_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_ID_KEY).toString() : null);
            consultInfo.setConsultStatus(map.get(ConsultConstant.CONSULT_STATUS_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_STATUS_KEY).toString() : null);
            consultInfo.setConsultType(map.get(ConsultConstant.CONSULT_TYPE_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_TYPE_KEY).toString() : null);
            consultInfo.setConsultPrice(map.get(ConsultConstant.CONSULT_PRICE_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_PRICE_KEY).toString() : null);
            consultInfo.setCreatorType(map.get(ConsultConstant.CONSULT_CREATOR_TYPE_KEY) != null
                    ? map.get(ConsultConstant.CONSULT_CREATOR_TYPE_KEY).toString() : null);
        }

        // 设置环信id
        setEmUserId(doctorAssistants);
        GroupMemberVO vo = new GroupMemberVO().setOwnerInfo(ownerInfo).setPatientInfo(patientInfo)
                .setAssistantInfo(assistantInfo).setDoctorAssistantInfos(doctorAssistants)
                .setDoctorHelperInfos(doctorHelpers).setConsultInfo(consultInfo);

        // 查询群设置
        CommonResponse<GroupSettingVO> response = groupSettingService.getUserChatGroupSetting(userId, identityType, groupId);
        if (response.isSuccess() && response.getData() != null) {
            vo.setTop(response.getData().getTop() ? 1 : 0)
                    .setNoDisturbing(response.getData().getNoDisturbing() ? 1 : 0);
        }
        return CommonResponse.success(vo);
    }

    private void setEmUserId(List<GroupMemberInfoVO> doctorAssistants) {
        if (!CollectionUtils.isEmpty(doctorAssistants)) {
            for (GroupMemberInfoVO da : doctorAssistants) {
                String emUserId = UserUtil.getEmUserId(da.getUserId(), UserTypeEnum.getByValue(da.getIdentityType()));
                da.setUcUserId(Long.valueOf(da.getUserId()));
                da.setUserId(emUserId);
            }
        }
    }

    private void setEmUserId(GroupMemberInfoVO doctorAssistants) {
        if (doctorAssistants != null) {
            String emUserId = UserUtil.getEmUserId(doctorAssistants.getUserId(), UserTypeEnum.getByValue(doctorAssistants.getIdentityType()));
            doctorAssistants.setUcUserId(Long.valueOf(doctorAssistants.getUserId()));
            doctorAssistants.setUserId(emUserId);
        }
    }

    @Override
    public CommonResponse<DoctorTeamMemberVO> getDoctorTeamGroupMembersInfo(String groupId, Long userId, Integer identityType) {
        DoctorTeamMemberVO vo = new DoctorTeamMemberVO();
        // 查询群成员及群主基本信息
        ImGroup info = imGroupMongoService.getGroupInfo(groupId);
        if (info == null) {
            return CommonResponse.success(vo);
        }
        DoctorTeamMemberInfoVO ownerInfo = BeanMapper.map(info.getOwnerInfo(), DoctorTeamMemberInfoVO.class);
        List<DoctorTeamMemberInfoVO> allMemberInfos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(info.getGroupMembers())) {
            allMemberInfos = BeanMapper.mapList(info.getGroupMembers(), GroupMember.class, DoctorTeamMemberInfoVO.class);
        }
        allMemberInfos.add(ownerInfo);
        vo.setOwnerInfo(ownerInfo);
        vo.setMemberInfos(allMemberInfos);
        long count = allMemberInfos.stream().filter(i -> !i.getDeleteFlag()).count();
        vo.setTotalNumber((int) count);

        // 处理医助返回id加前缀
        for (DoctorTeamMemberInfoVO memberInfoVO : allMemberInfos) {
            if (GroupMemberContant.ASSISTANT.equals(memberInfoVO.getIdentityType())) {
                memberInfoVO.setUserId(CommonConstant.ASSISTANT + memberInfoVO.getUserId());
            }
        }

        // 查询置顶状态 查询免打扰状态
        CommonResponse<GroupSettingVO> response = groupSettingService.getUserChatGroupSetting(userId, identityType, groupId);
        if (response.isSuccess() && response.getData() != null) {
            vo.setTop(response.getData().getTop() ? 1 : 0)
                    .setNoDisturbing(response.getData().getNoDisturbing() ? 1 : 0);
        }
        vo.setGroupId(groupId);
        vo.setGroupName(info.getGroupName());
        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<Long> getPatientIdByGroupId(String groupId) {
        String patientId = imGroupMongoService.getPatientIdByGroupId(groupId);
        return CommonResponse.success(patientId == null ? null : Long.valueOf(patientId));
    }

    @Override
    public CommonResponse<String> getPatientDaGroupId(Long ucPatientId) {
        ImGroup group = imGroupMongoService.getPatientDaGroupInfo(ucPatientId);
        String groupId = group == null ? null : group.getGroupId();
        return CommonResponse.success(groupId);
    }

    @Override
    public CommonResponse<List<GroupIdsVO>> batchGetGroupIds(List<BatchGroupIdsDTO> ucIds) {
        if (CollectionUtils.isEmpty(ucIds)) {
            return CommonResponse.success(new ArrayList<>());
        }
        List<GroupIdsVO> vos = new ArrayList<>();
        for (BatchGroupIdsDTO ucId : ucIds) {
            GroupIdsVO vo = new GroupIdsVO().setUcDoctorId(ucId.getUcDoctorId()).setUcPatientId(ucId.getUcPatientId());
            CommonResponse<String> response = getGroupIdByOwnerAndPatientId(ucId.getUcDoctorId(), ucId.getUcPatientId());
            if (response.isSuccess()) {
                vo.setGroupId(response.getData());
            }
            vos.add(vo);
        }
        return CommonResponse.success(vos);
    }

    @Override
    public CommonResponse<List<String>> getGroupList(Long userId, UserTypeEnum type) {
        return groupManager.listGroupsUserJoined(String.valueOf(userId), type);
    }

    @Override
    @Transactional
    public CommonResponse<Void> addGroupMember(GroupMemberDTO dto) {
        // 控制同一用户同一操作不能同时进行
        String redisKey = RedisKeyGenerator.genAddGroupMember(dto.getGroupId(), dto.getUserId(), dto.getIdentityType());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "ADD", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的添加群成员请求：param:{}", dto);
            return CommonResponse.fail("添加群成员处理中，请稍后再试");
        }
        try {
            // 先校验本地mongo  如果有直接返回失败
            CommonResponse<ImGroup> response = imGroupMongoService.checkAddGroupMember(dto.getGroupId(), dto.getUserId(), dto.getIdentityType());
            if (response == null || !response.isSuccess()) {
                return CommonResponse.fail(response.getMsg());
            }
            // 查询环信  查询全部群成员（限制20个）
            CommonResponse<List<String>> addResponse = groupManager.listAllGroupMembers(dto.getGroupId());
            if (addResponse == null || !addResponse.isSuccess()) {
                return CommonResponse.fail("查询群成员失败:" + addResponse == null ? "" : addResponse.getMsg());
            }
            UserTypeEnum userType = UserTypeEnum.getByValue(dto.getIdentityType());
            String emUserId = UserUtil.getEmUserId(dto.getUserId(), userType);
            if (addResponse.getData() == null || !addResponse.getData().contains(emUserId)) {
                // 如果不包含 则环信添加
                CommonResponse<Void> vo = groupManager.addGroupMember(dto.getGroupId(), String.valueOf(dto.getUserId()), userType);
                if (vo == null || !vo.isSuccess()) {
                    return CommonResponse.fail("添加成员失败:" + vo == null ? "" : vo.getMsg());
                }
            }
            // 确保环信添加成功后更新mongo
            imGroupMongoService.addGroupMember(dto, response.getData());
            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(dto.getGroupId());
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(redisKey);
        }
    }

    @Override
    @Transactional
    public CommonResponse<Void> removeGroupMember(String groupId, Long userId, UserTypeEnum type) {
        // 控制同一用户同一操作不能同时进行
        String redisKey = RedisKeyGenerator.genRemoveGroupMember(groupId, userId, type.getValue());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "REMOVE", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的删除群成员请求：groupId:{},userId:{}, type:{}", groupId, userId, type.getValue());
            return CommonResponse.fail("删除群成员处理中，请稍后再试");
        }

        try {
            // 查询环信  查询全部群成员（限制20个）
            String emUserId = UserUtil.getEmUserId(userId, type);
            CommonResponse<List<String>> listResponse = groupManager.listAllGroupMembers(groupId);
            if (listResponse == null || !listResponse.isSuccess()) {
                return CommonResponse.fail("查询群成员失败：" + listResponse == null ? "" : listResponse.getMsg());
            }
            if (listResponse.getData() != null && listResponse.getData().contains(emUserId)) {
                // 如果包含 则环信删除
                CommonResponse<Void> vo = groupManager.removeGroupMember(groupId, Long.toString(userId), type);
                if (vo == null || !vo.isSuccess()) {
                    return CommonResponse.fail("删除成员失败:" + vo == null ? "" : vo.getMsg());
                }
            }
            // 更新库
            imGroupMongoService.removeGroupMember(groupId, userId, type.getValue());
            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            return CommonResponse.success();
        } finally {
            redisTemplate.delete(redisKey);
        }
    }

    @Override
    public CommonResponse initBlockUserSendMsgToGroup(Long userId, UserTypeEnum type, String groupId, Duration duration) {
        // 环信多次禁言不会报错  所以不需要查询，直接禁言即可（因为禁言有禁言时间，重复禁言应该是时间叠加或者覆盖）
        CommonResponse vo = groupManager.initBlockUserSendMsgToGroup(String.valueOf(userId), type, groupId, duration);
        if (vo == null || !vo.isSuccess()) {
            return CommonResponse.fail("禁言失败:" + vo == null ? "" : vo.getMsg());
        }
        // 更新库  禁言群成员
        imGroupMongoService.initUpdateBlockSendFlag(groupId, userId, true);
        return CommonResponse.success();
    }

    @Override
    @Transactional
    public CommonResponse blockUserSendMsgToGroup(Long userId, UserTypeEnum type, String groupId, Duration duration) {
        // 环信多次禁言不会报错  所以不需要查询，直接禁言即可（因为禁言有禁言时间，重复禁言应该是时间叠加或者覆盖）
        // 注释掉环信禁言部分  减少环信依赖  since 2022-7-11  xsh
        /*CommonResponse vo = groupManager.blockUserSendMsgToGroup(String.valueOf(userId), type, groupId, duration);
        if (vo == null || !vo.isSuccess()) {
            return CommonResponse.fail("禁言失败:" + vo == null ? "" : vo.getMsg());
        }*/
        // 更新库  禁言群成员
        imGroupMongoService.updateBlockSendFlag(groupId, userId, true);
        return CommonResponse.success();
    }

    @Override
    @Transactional
    public CommonResponse unblockUserSendMsgToGroup(Long userId, UserTypeEnum type, String groupId) {
        // 多次解除不会报错，有幂等性，所以直接解除禁言
        CommonResponse vo = groupManager.unblockUserSendMsgToGroup(String.valueOf(userId), type, groupId);

        // 注释掉环信禁言解除异常时的报错返回部分  减少环信依赖  since 2022-7-11  xsh
        /*if (vo == null || !vo.isSuccess()) {
            return CommonResponse.fail("解除禁言失败:" + vo == null ? "" : vo.getMsg());
        }*/

        // 更新库 解除群成员禁言
        imGroupMongoService.updateBlockSendFlag(groupId, userId, false);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<List<BatchUnblockSendFailVO>> batchUnblockUserSendMsgToGroup(BatchUnblockSendDTO dto) {
        List<BatchUnblockSendFailVO> vos = new ArrayList<>();
        for (Long patientUserId : dto.getPatientUserIds()) {
            CommonResponse<String> groupIdVo = getGroupIdByOwnerAndPatientId(dto.getDoctorId(), patientUserId);
            if (!groupIdVo.isSuccess()) {
                // 记录失败信息并返回
                BatchUnblockSendFailVO vo = new BatchUnblockSendFailVO().setFailMsg("未查询到对应的群聊")
                        .setDoctorId(dto.getDoctorId()).setPatientUserId(patientUserId);
                vos.add(vo);
            } else {
                // 解禁  患者
                CommonResponse response = unblockUserSendMsgToGroup(patientUserId, UserTypeEnum.PATIENT, groupIdVo.getData());
                if (!response.isSuccess()) {
                    // 记录失败信息并返回
                    BatchUnblockSendFailVO vo = new BatchUnblockSendFailVO().setGroupId(groupIdVo.getData())
                            .setFailMsg("解除封禁失败").setDoctorId(dto.getDoctorId()).setPatientUserId(patientUserId);
                    vos.add(vo);
                }
            }
        }
        if (!CollectionUtils.isEmpty(vos)) {
            log.error("禁言失败列表：{}", vos.toString());
        }
        return CommonResponse.success(vos);
    }

    @Override
    public CommonResponse<String> uploadSessionSnapshot(SessionSnapshotsDTO groupInfoDTO, Long userId) {
        if (!groupInfoDTO.getUcUserId().equals(userId)) {
            return CommonResponse.fail("ucUserId错误");
        }
        sessionSnapshotMongoService.saveOrUpdateSessionSnapshots(groupInfoDTO);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Map<String, Object>> getJoinGroupTime(Long userId, String groupId, Integer identityType) {
        Map<String, Object> map = new HashMap<>();
        ImGroup info = imGroupMongoService.getGroupInfo(groupId);
        if (info == null) {
            return CommonResponse.fail("群聊不存在:groupId=" + groupId);
        }
        // 如果是群主  直接返回群聊创建时间
        Integer groupType = info.getGroupType();
        map.put("groupType", groupType);
        log.info("查询是否加入群组，identityType={}", identityType);
        // 目前只有医生创建的群 所以这个逻辑  加入了患者医助群后逻辑变更
        if (userId.equals(info.getOwner()) && isOwner(identityType, info.getGroupType())) {
            map.put("joinTime", info.getCreateTime());
            return CommonResponse.success(map);
        }
        // 如果不是 判断是否在群聊中
        List<GroupMember> user = new ArrayList<>();
        //医助存在过私聊群中但被移除也可查看消息记录
        if (Constant.GROUP_TYPE.PATIENT_TO_DA == info.getGroupType() && UserTypeEnum.DOCTOR_ASSISTANT.getValue().equals(identityType)) {
            user = info.getGroupMembers().stream()
                    .filter(i -> i.getUserId().equals(userId) && (identityType == null || identityType.equals(i.getIdentityType()))).collect(Collectors.toList());
        } else {
            user = info.getGroupMembers().stream()
                    .filter(i -> i.getUserId().equals(userId) && !i.getDeleteFlag()
                            && (identityType == null || identityType.equals(i.getIdentityType()))).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(user)) {
            return CommonResponse.fail("用户不在群聊中: groupId=" + groupId + ", userId=" + userId);
        }
        Date joinTime = user.get(0).getJoinTime();
        map.put("joinTime", joinTime);
        log.info("加入群聊时间：userId={}, groupId={}, joinTime={}", userId, groupId, joinTime);
        return CommonResponse.success(map);
    }

    /**
     * 查询用户加入群聊时间,兼容 BD 管理层查询的逻辑
     *
     * @param userId
     * @param groupId
     * @param identityType
     * @author liuqiuyi
     * @date 2025/9/18 15:17
     */
    @Override
    public CommonResponse<Map<String, Object>> getJoinGroupTimeWithBdManagement(Long userId, String groupId, Integer identityType) {
        log.info("查询是否加入群组，userId={},groupId={},identityType={}", userId, groupId, identityType);
        Map<String, Object> map = new HashMap<>();
        ImGroup info = imGroupMongoService.getGroupInfo(groupId);
        if (info == null) {
            return CommonResponse.fail("群聊不存在:groupId=" + groupId);
        }
        // 如果是群主  直接返回群聊创建时间
        Integer groupType = info.getGroupType();
        map.put("groupType", groupType);
        // 目前只有医生创建的群 所以这个逻辑  加入了患者医助群后逻辑变更
        if (userId.equals(info.getOwner()) && isOwner(identityType, info.getGroupType())) {
            map.put("joinTime", info.getCreateTime());
            return CommonResponse.success(map);
        }
        // 如果当前是 BD 角色，且属于BD管理层
        Boolean ignoreUserIdCheck = ignoreUserIdCheck(userId, identityType, info);
        if (ignoreUserIdCheck) {
            log.info("当前BD属于领导层,joinTime返回群聊创建时间,BD的id为:{}", userId);
            map.put("joinTime", info.getCreateTime());
            map.put("ignoreUserIdCheck", Boolean.TRUE);
            return CommonResponse.success(map);
        }
        // 如果不是 判断是否在群聊中
        List<GroupMember> user = new ArrayList<>();
        //医助存在过私聊群中但被移除也可查看消息记录
        if (Constant.GROUP_TYPE.PATIENT_TO_DA == info.getGroupType() && UserTypeEnum.DOCTOR_ASSISTANT.getValue().equals(identityType)) {
            user = info.getGroupMembers().stream()
                    .filter(i -> i.getUserId().equals(userId) && identityType.equals(i.getIdentityType())).collect(Collectors.toList());
        } else {
            user = info.getGroupMembers().stream()
                    .filter(i -> i.getUserId().equals(userId) && !i.getDeleteFlag()
                            && (identityType == null || identityType.equals(i.getIdentityType()))).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(user)) {
            return CommonResponse.fail("用户不在群聊中: groupId=" + groupId + ", userId=" + userId);
        }
        Date joinTime = user.get(0).getJoinTime();
        map.put("joinTime", joinTime);
        return CommonResponse.success(map);
    }

    /**
     * 如果是 bd 角色,且和当前登录人不是同一人，属于领导层级查看
     * <p/> 权限校验放在业务层级做
     *
     * @author liuqiuyi
     * @date 2025/9/18 15:04
     */
    private Boolean ignoreUserIdCheck(Long userId, Integer identityType, ImGroup info) {
        if (ObjectUtil.notEqual(UserTypeEnum.ASSISTANT.getValue(), identityType) || !HAS_BD_GROUP_TYPE_LIST.contains(info.getGroupType())) {
            return Boolean.FALSE;
        }
        // 根据群聊类型获取医生ID,调用远程接口获取BDID
        Long ucDoctorId = null;
        if (Objects.equals(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT, info.getGroupType())) {
            ucDoctorId = info.getOwner();
        } else if (Objects.equals(Constant.GROUP_TYPE.PATIENT_TO_DA, info.getGroupType())) {
            ucDoctorId = Long.valueOf(info.getGroupBusinessId());
        }
        AssistantDoctorResponse businessByUcDoctorId = adAssistantFeignClientPlus.findBusinessByUcDoctorId(ucDoctorId);
        if (businessByUcDoctorId == null) {
            return Boolean.FALSE;
        }
        log.info("查询bd信息,当前登录人ID={},医生绑定的BD信息={}", userId, businessByUcDoctorId);
        // 如果当前BD和医生绑定BD不是同一人，说明是领导层查看的场景
        return ObjectUtil.notEqual(businessByUcDoctorId.getUcAssistantId(), userId);
    }

    private boolean isOwner(Integer identityType, int groupType) {
        if (identityType == null) {
            return true;
        }
        switch (groupType) {
            case Constant.GROUP_TYPE.DOCTOR_TO_PATIENT:
                return GroupMemberContant.DOCTOR.equals(identityType);
            case Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR:
                return GroupMemberContant.DOCTOR.equals(identityType);
            case Constant.GROUP_TYPE.PATIENT_TO_DA:
                return GroupMemberContant.PATIENT.equals(identityType);
            case Constant.GROUP_TYPE.PATIENT_TO_PLATFORM:
                return GroupMemberContant.PATIENT.equals(identityType);
            default:
                return true;
        }
    }

    @Override
    // @Transactional
    public CommonResponse addAssistantOn(AssistantDTO dto) {
        // 查询群主为owner的所有医患群
        List<ImGroup> groups = imGroupMongoService.getAllOwnerGroups(dto.getDoctorId());
        if (CollectionUtils.isEmpty(groups)) {
            return CommonResponse.success();
        }
        log.info("查询出医生医生所有医患群总数：{}, addAssistantOn doctorId:{}", groups.size(), dto.getDoctorId());

        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genAssistantSwitchKey(true, dto.getDoctorId(), dto.getAssistantId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "OFF", 1, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前存在该医生正在处理的添加医助请求：param:{}", dto);
            return CommonResponse.fail("开启医助处理中，请稍后再试");
        }
        // 校验异常数据并修复。。。
        checkAndRepair(groups);
        // 过滤出包含医助信息的已被删除的群组  （未被删除的不用处理，一般也不会出现这种情况）
        Set<String> updateGroupIds = groups.stream().filter(i -> i.getGroupMembers().stream()
                        .anyMatch(j -> j.getUserId().equals(dto.getAssistantId())
                                // && j.getDeleteFlag()
                                && j.getIdentityType().equals(GroupMemberContant.ASSISTANT)))
                .map(ImGroup::getGroupId).collect(Collectors.toSet());

        // 过滤出不包含该医助信息的群组
        Set<String> addGroupIds = groups.stream().filter(i -> i.getGroupMembers().stream()
                        .noneMatch(j -> j.getUserId().equals(dto.getAssistantId())
                                && j.getIdentityType().equals(GroupMemberContant.ASSISTANT)))
                .map(ImGroup::getGroupId).collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(addGroupIds) && CollectionUtils.isEmpty(updateGroupIds)) {
            // 正常不会存在这种情况
            log.error("异常情况，addAssistantOn 过滤后为空，RedisKey={}", key);
            redisTemplate.delete(key);
            return CommonResponse.success();
        }

        log.info("开始处理开启医助，设置redisKey, 并设置过期时间, redisKey:{}", key);

        // 直接先更新mongo
        updateMongoMembers(addGroupIds, updateGroupIds, dto);

        // 合并所有groupIds 开始处理环信添加
        addGroupIds.addAll(updateGroupIds);

        // 环信处理  处理完删除key
        asynAddExecutor(dto, addGroupIds, key);

        //记录群快照
        groupMemberSnapshotService.batchSaveGroupMemberSnapshot(addGroupIds);

        return CommonResponse.success();
    }



    public CommonResponse addPrivateGroupsAssistantOn(AssistantDTO dto,Set<String> groupIdSet) {
        // 查询需要 拉BD进入的群
        List<ImGroup> groups = imGroupMongoService.getGroupByGroupIdList(groupIdSet);

        if (CollectionUtils.isEmpty(groups)) {
            return CommonResponse.success();
        }
        log.info("查询出医生医生所有医患群总数：{}, addAssistantOn doctorId:{}", groups.size(), dto.getDoctorId());

        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genAssistantSwitchPrivateGroupKey(true, dto.getDoctorId(), dto.getAssistantId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "OFF", 1, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前存在该医生正在处理的添加医助请求：param:{}", dto);
            return CommonResponse.fail("开启医助处理中，请稍后再试");
        }
        // 过滤出包含医助信息的已被删除的群组  （未被删除的不用处理，一般也不会出现这种情况）
        Set<String> updateGroupIds = groups.stream().filter(i -> i.getGroupMembers().stream()
                        .anyMatch(j -> j.getUserId().equals(dto.getAssistantId())
                                // && j.getDeleteFlag()
                                && j.getIdentityType().equals(GroupMemberContant.ASSISTANT)))
                .map(ImGroup::getGroupId).collect(Collectors.toSet());

        // 过滤出不包含该医助信息的群组
        Set<String> addGroupIds = groups.stream().filter(i -> i.getGroupMembers().stream()
                        .noneMatch(j -> j.getUserId().equals(dto.getAssistantId())
                                && j.getIdentityType().equals(GroupMemberContant.ASSISTANT)))
                .map(ImGroup::getGroupId).collect(Collectors.toSet());


        if (CollectionUtils.isEmpty(addGroupIds) && CollectionUtils.isEmpty(updateGroupIds)) {
            // 正常不会存在这种情况
            log.error("异常情况，addAssistantOn 过滤后为空，RedisKey={}", key);
            redisTemplate.delete(key);
            return CommonResponse.success();
        }

        log.info("开始处理开启医助，设置redisKey, 并设置过期时间, redisKey:{}", key);

        // 直接先更新mongo
        updateMongoMembers(addGroupIds, updateGroupIds, dto);

        // 合并所有groupIds 开始处理环信添加
        addGroupIds.addAll(updateGroupIds);

        // 环信处理  处理完删除key
        asynAddExecutor(dto, addGroupIds, key);

        groupMemberSnapshotService.batchSaveGroupMemberSnapshot(addGroupIds);

        return CommonResponse.success();
    }


    /**
     * 异常情况有2种  ①同一个人有多条记录  ②是有多个有效医生助理
     * 第一个问题需要解决
     * 第二个问题：无法解决 不能随便改值  需要和环信同步
     * @param groups
     * @return
     */
    public void checkAndRepair(List<ImGroup> groups) {
        List<String> errorGroupIds = new ArrayList<>();
        for (ImGroup group : groups) {
            List<GroupMember> groupMembers = group.getGroupMembers();
            if (!CollectionUtils.isEmpty(groupMembers)) {
                // 情况1：重复医助id
                Map<Long, List<GroupMember>> assistantIdToMemberMap = groupMembers.stream()
                        .filter(i -> GroupMemberContant.ASSISTANT.equals(i.getIdentityType()))
                        .collect(Collectors.groupingBy(GroupMember::getUserId));

                long assistantCount = groupMembers.stream()
                        .filter(i -> GroupMemberContant.ASSISTANT.equals(i.getIdentityType())).count();
                // map个数不相等时说明有重复的医助id
                if (assistantIdToMemberMap.size() != assistantCount) {
                    // 记录日志
                    errorGroupIds.add(group.getGroupId());
                    List<GroupMember> newMembers = new ArrayList<>();
                    // 筛选出患者并添加
                    List<GroupMember> patient = groupMembers.stream().filter(i -> !GroupMemberContant.ASSISTANT
                            .equals(i.getIdentityType())).collect(Collectors.toList());
                    if (!CollectionUtils.isEmpty(patient)) {
                        newMembers.addAll(patient);
                    }
                    // 处理添加医助
                    for (Map.Entry<Long, List<GroupMember>> entry : assistantIdToMemberMap.entrySet()) {
                        List<GroupMember> members = entry.getValue();
                        if (members.size() == 1) {
                            newMembers.addAll(members);
                        } else {
                            // 按加入时间排序 取最新的
                            members.sort(Comparator.comparing(GroupMember::getJoinTime).reversed());
                            GroupMember member = members.get(0);
                            newMembers.add(member);
                        }
                    }
                    log.error("异常数据修复，groupId={}, groupMember={}, newMembers={}"
                            , group.getGroupId(), groupMembers, newMembers);
                    // 赋新值
                    groupMembers.clear();
                    groupMembers.addAll(newMembers);
                    imGroupMongoService.updateGroupMembers(group.getGroupId(), newMembers);
                }
            }
        }
        if (!CollectionUtils.isEmpty(errorGroupIds)) {
            log.warn("修复了异常数据{}条, groupIds={}", errorGroupIds.size(), errorGroupIds);
        }
    }

    private void updateMongoMembers(Set<String> addGroupIds, Set<String> updateGroupIds, AssistantDTO dto) {
        log.info("开始更新mongos, doctorId={}, assistantId={}, addGroupIds.size={}, updateGroupIds.size={}"
                , dto.getDoctorId(), dto.getAssistantId(), addGroupIds.size(), updateGroupIds.size());
        if (!CollectionUtils.isEmpty(addGroupIds)) {
            // 移除后不为空的话，新增医生助理及其信息到群组
            GroupMember member = new GroupMember().setUserId(dto.getAssistantId())
                    .setUsername(dto.getUsername()).setHeadUrl(dto.getHeadUrl()).setIdentityType(Constant.IDENTITY_TYPE.BD);
            imGroupMongoService.addAssistantsOn(new ArrayList<>(addGroupIds), member);
        }
        if (!CollectionUtils.isEmpty(updateGroupIds)) {
            // 移除后不为空的话，逻辑新增医助 更新在群组状态为未删除
            imGroupMongoService.updateAssistantsStatusDelete(new ArrayList<>(updateGroupIds), dto.getAssistantId());
        }
        log.info("结束更新mongos, doctorId={}, assistantId={}, addGroupIds.size={}, updateGroupIds.size={}"
                , dto.getDoctorId(), dto.getAssistantId(), addGroupIds.size(), updateGroupIds.size());
    }

    @Override
    //@Transactional
    public CommonResponse removeAssistantOff(Long doctorId, Long assistantId) {

        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genAssistantSwitchKey(false, doctorId, assistantId);
        redisTemplate.delete(key);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "OFF", 1, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前存在该医生正在处理的删除医助请求：doctorId:{}, assistantId:{}", doctorId, assistantId);
            return CommonResponse.fail("关闭医助处理中，请稍后再试");
        }
        // 查询群主为owner的所有医患群
        List<ImGroup> groups = imGroupMongoService.getAllOwnerGroups(doctorId);
        // 校验异常数据并修复。。。
        checkAndRepair(groups);
        // 查询群主为owner的所有医患群
        Set<String> groupIds = groups.stream().map(ImGroup::getGroupId).collect(Collectors.toSet());
        // Set<String> groupIds = imGroupMongoService.getAllOwnerGroupIds(doctorId);
        if (CollectionUtils.isEmpty(groupIds)) {
            log.error("异常情况，removeAssistantOff 过滤后为空，RedisKey={}", key);
            redisTemplate.delete(key);
            return CommonResponse.success();
        }
        log.info("查询出医生医生所有医患群总数：{}, removeAssistantOff doctorId:{}", groupIds.size(), doctorId);
        log.info("开始处理关闭医助，设置redisKey, 并设置过期时间, redisKey:{}", key);

        // 先直接更新mongo
        imGroupMongoService.removeAssistantOff(groupIds, assistantId);

        // 异步处理环信 记得删除key
        asynRemoveExecutor(doctorId, assistantId, groupIds, key);

        //记录群快照
        groupMemberSnapshotService.batchSaveGroupMemberSnapshot(groupIds);

        return CommonResponse.success();
    }


    @Override
    public CommonResponse<Set<String>> removePrivateAssistantOff(Long doctorId, Long assistantId) {
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genAssistantSwitchPrivateGroupKey(false, doctorId, assistantId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "OFF", 1, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前存在该医生正在处理的删除医助请求：doctorId:{}, assistantId:{}", doctorId, assistantId);
            return CommonResponse.fail("关闭医助处理中，请稍后再试");
        }
        // 查询所有businessId 为此医生ID 的私聊群
        List<ImGroup> privateGroups = imGroupMongoService.getGroupsByBusinessIdAndBDid(doctorId, Constant.GROUP_TYPE.PATIENT_TO_DA, assistantId);
        Set<String> groupIds = privateGroups.stream().map(ImGroup::getGroupId).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(groupIds)) {
            log.error("异常情况，removeAssistantOff 过滤后为空，RedisKey={}", key);
            redisTemplate.delete(key);
            return CommonResponse.success();
        }
        log.info("查询出医生医生所有医患群总数：{}, removeAssistantOff doctorId:{}", groupIds.size(), doctorId);
        log.info("开始处理关闭医助，设置redisKey, 并设置过期时间, redisKey:{}", key);

        // 先直接更新mongo
        imGroupMongoService.removeAssistantOff(groupIds, assistantId);

        // 异步处理环信 记得删除key
        asynRemoveExecutor(doctorId, assistantId, groupIds, key);

        //记录群快照
        groupMemberSnapshotService.batchSaveGroupMemberSnapshot(groupIds);

        return CommonResponse.success(groupIds);
    }

    @Override
    @Transactional
    public CommonResponse<Void> changeAssistant(ChangeAssistantDTO dto) {
        // 先移除原医生助理
        CommonResponse removeResponse = removeAssistantOff(dto.getDoctorId(), dto.getOriginalAssistantId());
        if (!removeResponse.isSuccess()) {
            log.error("removeAssistantOff error ChangeAssistantDTO:{}",dto);
            throw new BusinessException("换绑失败,请稍后再试");
        }
        // 再添加新助理
        AssistantDTO addDTO = BeanMapper.map(dto, AssistantDTO.class);
        CommonResponse addResponse = addAssistantOn(addDTO);
        if (!addResponse.isSuccess()) {
            log.error("addAssistantOn error ChangeAssistantDTO:{}",dto);
            throw new BusinessException("换绑失败，请稍后再试");
        }
        // 换绑私聊群 ，  先移除原销售
        CommonResponse<Set<String>> removePrivateAssistantOff = removePrivateAssistantOff(dto.getDoctorId(), dto.getOriginalAssistantId());
        if (!removePrivateAssistantOff.isSuccess()) {
            log.error("removePrivateAssistantOff error ChangeAssistantDTO:{}",dto);
            throw new BusinessException("换绑失败,请稍后再试");
        }
        // 换绑私聊群 ，  添加新销售
        if (!CollectionUtils.isEmpty(removePrivateAssistantOff.getData())){
            CommonResponse addPrivateGroupsAssistantOn = addPrivateGroupsAssistantOn(addDTO,removePrivateAssistantOff.getData());
            if (!addPrivateGroupsAssistantOn.isSuccess()) {
                log.error("addPrivateGroupsAssistantOn error ChangeAssistantDTO:{}",dto);
                throw new BusinessException("换绑失败,请稍后再试");
            }
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<String> getGroupIdByOwnerAndPatientId(Long owner, Long userId) {
        String groupId = imGroupMongoService.getGroupId(owner, userId);
        if (!StringUtils.isEmpty(groupId)) {
            return CommonResponse.success(groupId);
        }
        return CommonResponse.fail("未查询到群聊信息:ownerId=" + owner + ",userId=" + userId);
    }

    @Override
    public CommonResponse<String> getPatientToPlatformGroupIdByOwner(Long owner) {
        String groupId = imGroupMongoService.getPatientToPlatformGroupId(owner);
        if (!StringUtils.isEmpty(groupId)) {
            return CommonResponse.success(groupId);
        }
        return CommonResponse.fail("未查询到群聊信息:ownerId=" + owner);
    }

    @Override
    public List<MassGroupDTO> getMassGroupByOwnerId(Long owner) {
        Ensure.that(owner).isNotNull().orThrowParameterException("查询群聊信息，医生ID不能为null");
        return imGroupMongoService.getMassGroupByOwnerId(owner);
    }

    private void asynAddExecutor(AssistantDTO dto, Set<String> groupIds, String key) {
        // 异步执行
        Thread thread = new Thread(() -> {
            long begin = System.currentTimeMillis();
            String dealingKey = RedisKeyGenerator.genAssistantDealingKey(dto.getDoctorId(), dto.getAssistantId());
            try {
                while (true) {
                    Boolean exist = redisTemplate.hasKey(dealingKey);
                    if (exist == null || !exist) {
                        // 设置每一个请求处理的超时时间为20分钟
                        Boolean absent = redisTemplate.opsForValue().setIfAbsent(dealingKey, "ON", 20, TimeUnit.MINUTES);
                        if (absent != null && absent) {
                            break;
                        }
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ignored) {

                    }
                }
                log.info("asynAddExecutor等待dealingKey处理时间：{}ms", System.currentTimeMillis() - begin);
                // 重新计时
                begin = System.currentTimeMillis();
                CountDownLatch latch = new CountDownLatch(groupIds.size());
                for (String groupId : groupIds) {
                    executor.execute(() -> {
                        try {
                            emRemoteAddGroupMember(dto, groupId);
                        } finally {
                            latch.countDown();
                        }
                    });
                }
                latch.await();
            } catch (InterruptedException e) {
                log.error("异步线程执行出错, dto:{}", dto, e);
            } finally {
                redisTemplate.delete(dealingKey);
                redisTemplate.delete(key);
                log.info("asynAddExecutor多线程任务执行结束：redisKey:{}, 多线程执行耗时:{}ms, groupIds.size={}"
                        , key, (System.currentTimeMillis() - begin), groupIds.size());
            }
        });
        // 设置线程名,并启动线程
        thread.setName("on:ucDoctorId=" + dto.getDoctorId() + "assistantId=" + dto.getAssistantId());
        thread.start();
    }


    private void asynRemoveExecutor(Long doctorId, Long assistantId, Set<String> groupIds, String key) {
        // 异步执行
        Thread thread = new Thread(() -> {
            long begin = System.currentTimeMillis();
            String dealingKey = RedisKeyGenerator.genAssistantDealingKey(doctorId, assistantId);
            try {
                while (true) {
                    Boolean exist = redisTemplate.hasKey(dealingKey);
                    if (exist == null || !exist) {
                        // 设置每一个请求处理的超时时间为20分钟
                        Boolean absent = redisTemplate.opsForValue().setIfAbsent(dealingKey, "OFF", 20, TimeUnit.MINUTES);
                        if (absent != null && absent) {
                            break;
                        }
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ignored) {

                    }
                }
                log.info("asynRemoveExecutor等待dealingKey处理时间：{}ms", System.currentTimeMillis() - begin);
                // 重新计时
                begin = System.currentTimeMillis();

                CountDownLatch latch = new CountDownLatch(groupIds.size());
                for (String groupId : groupIds) {
                    executor.execute(() -> {
                        try {
                            emRemoteRemoveGroupMember(doctorId, assistantId, groupId);
                        } finally {
                            latch.countDown();
                        }
                    });
                }
                latch.await();
            } catch (InterruptedException e) {
                log.error("异步线程执行出错, key:{}", key, e);
            } finally {
                redisTemplate.delete(dealingKey);
                redisTemplate.delete(key);
                log.info("asynRemoveExecutor多线程任务执行结束：redisKey:{}, 多线程执行耗时:{}ms, groupIds.size={}"
                        , key, (System.currentTimeMillis() - begin), groupIds.size());
            }
        });
        // 设置线程名,并启动线程
        thread.setName("off:ucDoctorId=" + doctorId + "assistantId=" + assistantId);
        thread.start();
    }

    private void emRemoteRemoveGroupMember(Long doctorId, Long assistantId, String groupId) {
        boolean flag = imGroupMongoService.getMemberJoinFlag(groupId, assistantId, GroupMemberContant.ASSISTANT);
        if (flag) {
            // 如果此时mongo中存在，说明后续又开启了医助，则直接不执行删除操作了
            return;
        }
        // 先移除 移除成功后直接结束，移除失败后查下用户是否还在群里，如果不在则结束，如果在则查询环信看是否需要重试一次删除 再失败则记录数据库错误日志中
        addRateLimiter.acquire();
        CommonResponse<Void> vo = groupManager.removeGroupMember(groupId, Long.toString(assistantId), UserTypeEnum.ASSISTANT);
        if (vo == null || !vo.isSuccess()) {
            rateLimiter.acquire();
            // 查询环信  查询全部群成员（限制20个）
            CommonResponse<List<String>> response = groupManager.listAllGroupMembers(groupId);
            String emUserId = UserUtil.getEmUserId(assistantId, UserTypeEnum.ASSISTANT);
            if (response != null && response.isSuccess() && response.getData().contains(emUserId)) {
                // 还存在  则再删除一次重试
                addRateLimiter.acquire();
                vo = groupManager.removeGroupMember(groupId, Long.toString(assistantId), UserTypeEnum.ASSISTANT);
                if (vo == null || !vo.isSuccess()) {
                    // 记录数据库错误日志中
                    ImOperationRecord record = new ImOperationRecord();
                    Map<String, Object> args = new HashMap<>();
                    args.put("groupId", groupId);
                    args.put("userId", assistantId);
                    args.put("type", UserTypeEnum.ASSISTANT);
                    args.put("doctorId", doctorId);
                    record.setCreateAt(new Date()).setChangeAt(new Date()).setOperationMethod("removeGroupMember")
                            .setOperationArgs(args).setDescription("移除医助失败").setStatus(0).setMsg(vo.getMsg());
                    operationMongoService.save(record);
                }
            }
        }
    }




    private void emRemoteAddGroupMember(AssistantDTO dto, String groupId) {
        boolean flag = imGroupMongoService.getMemberJoinFlag(groupId, dto.getAssistantId(), GroupMemberContant.ASSISTANT);
        if (!flag) {
            // 如果此时mongo中查不到，说明后续又关闭了医助理，则直接不执行添加操作了
            return;
        }
        // 先添加 添加成功后直接结束，添加失败后查下用户是否已经在群里，如果在则结束，如果不在则重试一次 再失败则记录数据库错误日志中
        addRateLimiter.acquire();
        CommonResponse<Void> vo = groupManager.addGroupMember(groupId, Long.toString(dto.getAssistantId()), UserTypeEnum.ASSISTANT);
        if (vo == null || !vo.isSuccess()) {
            rateLimiter.acquire();
            // 查询环信  查询全部群成员（限制20个）
            CommonResponse<List<String>> response = groupManager.listAllGroupMembers(groupId);
            String emUserId = UserUtil.getEmUserId(dto.getAssistantId(), UserTypeEnum.ASSISTANT);
            if (response == null || !response.isSuccess() || !response.getData().contains(emUserId)) {
                // 如果群组成员中没有医助，则环信添加该成员
                addRateLimiter.acquire();
                vo = groupManager.addGroupMember(groupId, Long.toString(dto.getAssistantId()), UserTypeEnum.ASSISTANT);
                if (vo == null || !vo.isSuccess()) {
                    // 记录数据库错误日志中
                    ImOperationRecord record = new ImOperationRecord();
                    Map<String, Object> args = new HashMap<>();
                    args.put("groupId", groupId);
                    args.put("userId", dto.getAssistantId());
                    args.put("type", UserTypeEnum.ASSISTANT);
                    args.put("doctorId", dto.getDoctorId());
                    record.setCreateAt(new Date()).setChangeAt(new Date()).setOperationMethod("addGroupMember")
                            .setOperationArgs(args).setDescription("添加医助失败").setStatus(0).setMsg(vo.getMsg());
                    operationMongoService.save(record);
                }
            }
        }
    }


    @Override
    @Transactional
    public CommonResponse blockUserJoinGroup(Long userId, UserTypeEnum type, String groupId) {
        // 查询环信是否被拉黑
        CommonResponse<List<EMBlock>> response = groupManager.getUsersBlockedJoinGroup(groupId);
        if (response == null || !response.isSuccess()) {
            return CommonResponse.fail("查询黑名单列表失败：{}" + response == null ? "" : response.getMsg());
        }
        // 如果不包含该成员，则直接拉黑
        if (response.getData().stream().noneMatch(i -> Long.toString(userId).equals(i.getUsername()))) {
            CommonResponse vo = groupManager.blockUserJoinGroup(String.valueOf(userId), type, groupId);
            if (vo == null || !vo.isSuccess()) {
                return CommonResponse.fail("加入黑名单失败:{}" + vo == null ? "" : vo.getMsg());
            }
        }
        // 更新库
        imGroupMongoService.updateBlockJoinFlag(groupId, userId, true);
        return CommonResponse.success();
    }

    @Override
    @Transactional
    public CommonResponse unblockUserJoinGroupAndReturnGroup(Long userId, String groupId, UserTypeEnum type) {
        // 查询环信是否被拉黑
        CommonResponse<List<EMBlock>> response = groupManager.getUsersBlockedJoinGroup(groupId);
        if (response == null || !response.isSuccess()) {
            return CommonResponse.fail("查询黑名单列表失败");
        }
        // 如果包含该成员，则直接取消拉黑
        if (response.getData().stream().anyMatch(i -> Long.toString(userId).equals(i.getUsername()))) {
            CommonResponse vo = groupManager.unblockUserJoinGroupAndReturnGroup(String.valueOf(userId), groupId, type);
            if (vo == null || !vo.isSuccess()) {
                return CommonResponse.fail("取消黑名单失败:{}" + vo == null ? "" : vo.getMsg());
            }
        }
        // 更新库
        imGroupMongoService.updateBlockJoinFlag(groupId, userId, false);
        //记录群快照
        groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
        return CommonResponse.success();
    }


    @Override
    public CommonResponse<List<GroupInfoVO>> getGroupInfos(List<String> groupIds, GroupInfoDTO dto, Long userId) {
        if (CollectionUtils.isEmpty(groupIds) && (dto == null || StringUtils.isEmpty(dto.getGroupIds()))) {
            log.info("/im/group/infos getGroupInfos userId={}, groupIds is empty!!", userId);
            return CommonResponse.success(new ArrayList<>());
        }
        if (dto != null && StringUtils.isNotEmpty(dto.getGroupIds())) {
            groupIds = Arrays.asList(dto.getGroupIds().split(CommonConstant.SEPARATOR));
        }
        // 去重处理
        Set<String> set = new HashSet<>(groupIds);
        Integer identityType = UserUtil.getIdentityType();
        log.info("/im/group/infos getGroupInfos userId={}, group size={}, identityType={}, final group size ={}"
                , userId, groupIds.size(), identityType, set.size());
        groupIds = new ArrayList<>(set);
        // 如果是医生和销售  则展示医患群  否则不过滤
        Integer groupType = null;
        if (GroupMemberContant.DOCTOR.equals(identityType) || GroupMemberContant.ASSISTANT.equals(identityType)) {
            groupType = CommonConstant.GROUP_DOCTOR_PATIENT;
        }
        // 查询成员信息并转为VO
        List<ImGroup> vos = imGroupMongoService.getGroupInfos(groupIds, groupType);
        // 过滤掉该患者 不在其中的群  只处理患者  健管端不处理
        if (identityType.equals(GroupMemberContant.PATIENT)) {
            vos = vos.stream().filter(i -> {
                List<GroupMember> groupMembers = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(i.getGroupMembers())) {
                    groupMembers.addAll(i.getGroupMembers());
                }
                groupMembers.add(i.getOwnerInfo());
                return groupMembers.stream().anyMatch(j -> userId.equals(j.getUserId())
                        && j.getIdentityType().equals(identityType)
                        && (j.getDeleteFlag() == null || !j.getDeleteFlag()));
            }).collect(Collectors.toList());
        }
        if (CollectionUtil.isEmpty(vos)) {
            return CommonResponse.success(new ArrayList<>());
        }

        // 查询置顶状态
        CommonResponse<List<String>> topGroupList = groupSettingService
                .getUserTopGroupList(userId, identityType);
        boolean topFlag = !CollectionUtils.isEmpty(topGroupList.getData());

        // 查询免打扰状态
        CommonResponse<List<String>> noDisturbGroupList = groupSettingService
                .getUserNoDisturbGroupList(userId, identityType);
        boolean noDisturbFlag = !CollectionUtils.isEmpty(noDisturbGroupList.getData());

        // 获取每个群组的最新一条聊天记录， 分组塞到vos中  注意排除撤回的消息
        List<ChatRecord> records = new ArrayList<>();
        Integer role = UserUtil.getRole();
        if (role == null || AccountTypeEnum.PATIENT.getValue().equals(role)) {
            // 当为患者的时候 才需要查询记录
            records = chatRecordMongoService.patientListLatestChatRecord(groupIds);
        }
        List<ChatRecordVO> chatRecordVOS = new ArrayList<>();
        for (ChatRecord record : records) {
            ChatRecordVO vo = new ChatRecordVO().setMsgId(record.getMsgId()).setMsgType(record.getMsgType())
                    .setMsgStatus(record.getMsgStatus()).setChatType(record.getChat_type()).setFrom(record.getFrom())
                    .setTo(record.getTo()).setTimestamp(record.getTimestamp())
                    .setExt(record.getPayload().getExt()).setBodies(record.getPayload().getBodies().get(0));
            chatRecordVOS.add(vo);
        }
        Map<String, ChatRecordVO> map = chatRecordVOS.stream().collect(Collectors.toMap(ChatRecordVO::getTo, i -> i));

        List<GroupInfoVO> infos = new ArrayList<>();
        List<String> redisKeys = new ArrayList<>();

        //私聊群增加医生姓名
        Set<Long> ucDoctorIds = vos.stream().filter(i -> Constant.GROUP_TYPE.PATIENT_TO_DA == i.getGroupType() && StringUtils.isNotEmpty(i.getGroupBusinessId())).map(imGroup -> Long.valueOf(imGroup.getGroupBusinessId())).collect(Collectors.toSet());
        Set<Long> ucDoctorIds2 = vos.stream().filter(i -> Constant.GROUP_TYPE.DOCTOR_TO_PATIENT == i.getGroupType()).map(ImGroup::getOwner).collect(Collectors.toSet());
        ucDoctorIds.addAll(ucDoctorIds2);
        Map<Long,Doctor> doctorMap = null;
        Set<Integer> hospitalIds = new HashSet<>();
        Map<Long, DrRecordRelation> drRecordRelationMap = new HashMap<>();
        if(!CollectionUtils.isEmpty(ucDoctorIds)){
            List<Doctor> doctorList = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                    .in(Doctor::getUcUserId, ucDoctorIds)
                    .select(Doctor::getAuthorizeStatus, Doctor::getId, Doctor::getUcUserId, Doctor::getName, Doctor::getHospitalId, Doctor::getCommonConfigItem));
            doctorMap = doctorList.stream().collect(Collectors.toMap(Doctor::getUcUserId, t -> t));
            hospitalIds = doctorList.stream().map(Doctor::getHospitalId).collect(Collectors.toSet());
            drRecordRelationMap.putAll(drRecordRelationMapper.selectList(new LambdaQueryWrapper<DrRecordRelation>().in(DrRecordRelation::getDoctorId, doctorList.stream().map(Doctor::getId).collect(Collectors.toList())))
                    .stream().collect(Collectors.toMap(DrRecordRelation::getDoctorId, Function.identity())));
        }
        List<HospitalResponse> hospitalResponses = userRemoteApiPlus.selectByIds(new ArrayList<>(hospitalIds));
        Map<Integer, HospitalResponse> hospitalMap = hospitalResponses.stream().collect(Collectors.toMap(HospitalResponse::getId, t -> t));

        for (ImGroup vo : vos) {
            GroupInfoVO info = new GroupInfoVO();
            infos.add(info);
            info.setGroupId(vo.getGroupId()).setOwner(vo.getOwner()).setCreateTime(vo.getCreateTime())
                    .setGroupType(vo.getGroupType()).setGroupName(vo.getGroupName())
                    .setDescription(vo.getDescription()).setGroupBusinessId(vo.getGroupBusinessId());

            if(Constant.GROUP_TYPE.PATIENT_TO_DA == vo.getGroupType() && StringUtils.isNotEmpty(vo.getGroupBusinessId()) && null != doctorMap){
                Doctor doctor = doctorMap.get(Long.valueOf(vo.getGroupBusinessId()));
                info.setDoctorName(doctor != null ? doctor.getName() : "");
                DrRecordRelation drRecordRelation = drRecordRelationMap.get(doctor.getId());
                if (Objects.nonNull(drRecordRelation)) {
                    info.setAgencyName(AgencyTypeEnum.getDescriptionByValue(drRecordRelation.getAgencyId()));
                }
                if (StrUtil.isNotEmpty(doctor.getCommonConfigItem())) {
                    DoctorCommonConfigItemDto doctorCommonConfigItemDto = com.alibaba.fastjson.JSON.parseObject(doctor.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
                    info.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
                }
            }
            // 设置群主头像信息
            info.setOwnerHeadUrl(vo.getOwnerInfo().getHeadUrl());
            info.setOwnerName(vo.getOwnerInfo().getUsername());
            // 设置医院信息
            if (Constant.GROUP_TYPE.DOCTOR_TO_PATIENT == vo.getGroupType() && Objects.nonNull(vo.getOwner()) && null != doctorMap) {
                info.setHospitalName(StrUtil.EMPTY);
                Doctor doctor = doctorMap.get(vo.getOwner());
                if (Objects.nonNull(doctor) && Objects.nonNull(hospitalMap.get(doctor.getHospitalId()))) {
                    info.setHospitalName(hospitalMap.get(doctor.getHospitalId()).getHospitalName());
                }
                DrRecordRelation drRecordRelation = drRecordRelationMap.get(doctor.getId());
                if (Objects.nonNull(drRecordRelation)) {
                    info.setAgencyName(AgencyTypeEnum.getDescriptionByValue(drRecordRelation.getAgencyId()));
                }
                if (StrUtil.isNotEmpty(doctor.getCommonConfigItem())) {
                    DoctorCommonConfigItemDto doctorCommonConfigItemDto = com.alibaba.fastjson.JSON.parseObject(doctor.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
                    info.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
                }
            }

            // 查询并返回患者相关信息
            setMembersInfo(vo, info);

            // 设置最新一条消息  最新一条消息作为第一排序， 创建时间作为第二排序 - 1000000000000L即可
            info.setSortTimeStamp(vo.getCreateTime().getTime() - CommonConstant.FINAL_CONSTANT);
            ChatRecordVO recordVO = map.get(info.getGroupId());
            if (recordVO != null) {
                info.setLatestChatRecord(recordVO);
                // 最新一条消息的时间戳作为第一排序， 倒序  前面已设置群组创建时间-100000000……作为第二排序
                info.setSortTimeStamp(recordVO.getTimestamp());
            }

            // 处理置顶信息 和 免打扰设置 包含groupId 则为免打扰
            setGroupSettingInfo(topGroupList, topFlag, noDisturbGroupList, noDisturbFlag, info);

            // 处理问诊聊天中是否有问诊状态    redis查询是否有问诊中的状态
            if (CommonConstant.GROUP_DOCTOR_PATIENT == info.getGroupType()) {
                // setConsultInfo(info);
                // 优化为批量查询
                String consultKey = String.format(RedisKeyGenerator.genConsultKey(info.getOwner(),
                        Long.valueOf(info.getGroupBusinessId())));
                redisKeys.add(consultKey);
            }

            if (role == null || AccountTypeEnum.PATIENT.getValue().equals(role)) {
                //当为患者的时候, 群聊详情时展示
                if (groupIds.size() == 1 && Constant.GROUP_TYPE.DOCTOR_TO_PATIENT == vo.getGroupType()) {
                    Map<Long, List<DoctorCooperationInfoResponse>> cooperationInfoMap = doctorFeignRemotePlus.getCooperationInfoByDoctorIds(new DoctorCooperationInfoRequest(new ArrayList<>(), Collections.singletonList(vo.getOwner())));
                    info.setCooperationInfoResponses(cooperationInfoMap.get(vo.getOwner()));
                }
            }
        }
        setConsultInfos(redisKeys, infos);
        // 排序
        infos.sort(Comparator.comparing(GroupInfoVO::getSortTimeStamp).reversed());

        // @Since 2025-05-21 处理马甲标签
        doHandleVest(infos);
        return CommonResponse.success(infos);
    }

    private void doHandleVest(List<GroupInfoVO> infos) {
        if (CollectionUtil.isEmpty(infos)) {
            return;
        }
        // 1. 过滤出医患群（groupType = 0） 和 患者私聊群
        List<GroupInfoVO> doctorPatientGroupInfos = infos.stream()
                .filter(i -> Constant.GROUP_TYPE.DOCTOR_TO_PATIENT == i.getGroupType() || Constant.GROUP_TYPE.PATIENT_TO_DA == i.getGroupType())
                .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(doctorPatientGroupInfos)) {
            return;
        }
        // 2. 初始化默认值
        doctorPatientGroupInfos.forEach(item -> item.setDoctorTeamVestResponse(new DoctorTeamVestResponse()));
        // 3. 构建批量查询请求
        List<DoctorTeamVestRequest> requests = doctorPatientGroupInfos.stream()
                .map(group -> {
                    DoctorTeamVestRequest request = new DoctorTeamVestRequest();
                    request.setGroupId(group.getGroupId());
                    request.setUcDoctorId(group.getOwner());
                    request.setUcPatientId(Long.valueOf(group.getGroupBusinessId()));
                    if (group.getGroupType() == Constant.GROUP_TYPE.PATIENT_TO_DA) {
                        request.setUcDoctorId(Long.valueOf(group.getGroupBusinessId()));
                        request.setUcPatientId(group.getOwner());
                    }
                    return request;
                })
                .collect(Collectors.toList());

        // 4. 批量查询医生团队马甲信息
        List<DoctorTeamVestResponse> responses = doctorFacade.batchDoctorTeamVest(requests).getData();
        log.info("doHandleVest: requests={}, responses={}", requests, responses);

        // 5. 更加普适的映射关系
        Map<String, DoctorTeamVestResponse> responseMap = responses.stream()
                .collect(Collectors.toMap(
                        this::buildCompositeKey, // 使用复合键
                        Function.identity(),
                        (oldResp, newResp) -> oldResp // 重复时保留先出现的
                ));

        doctorPatientGroupInfos.forEach(group -> {
            String key = buildCompositeKey(group);
            DoctorTeamVestResponse response = responseMap.get(key);
            if (response != null) {
                group.setDoctorTeamVestResponse(response);
            }
        });
        log.info("doHandleVest doctorPatientGroupInfos={}", doctorPatientGroupInfos);
    }

    private String buildCompositeKey(DoctorTeamVestResponse response) {
        return buildCompositeKey(
                response.getUcDoctorId(),
                response.getUcPatientId(),
                response.getGroupId()
        );
    }

    private String buildCompositeKey(GroupInfoVO groupInfoVO) {
        String groupId = groupInfoVO.getGroupId();
        Long doctorId = groupInfoVO.getOwner();
        Long patientId = Long.valueOf(groupInfoVO.getGroupBusinessId());
        if (groupInfoVO.getGroupType() == Constant.GROUP_TYPE.PATIENT_TO_DA) {
            doctorId = Long.valueOf(groupInfoVO.getGroupBusinessId());
            patientId = groupInfoVO.getOwner();
        }
        return buildCompositeKey(doctorId, patientId, groupId);
    }

    private String buildCompositeKey(Long doctorId, Long patientId, String groupId) {
        return String.format("%s|%s|%s",
                doctorId != null ? doctorId : "doctorId",
                patientId != null ? patientId : "patientId",
                groupId != null ? groupId : "groupId"
        );
    }

    @Override
    public CommonResponse<List<GroupInfoVO>> getGroupInfosNew(GroupInfoDTO dto, Long userId) {
        if (dto == null || (StringUtils.isEmpty(dto.getGroupIds()) && !dto.isEmpty())) {
            log.info("/im/group/infosNew getGroupInfosNew userId={}, getGroupInfosNew groupIds is empty!!", userId);
            return CommonResponse.success(new ArrayList<>());
        }
        List<String> groupIds = new ArrayList<>();
        Map<String, SessionSnapshotInfo> groupIdToInfoMap = new HashMap<>();
        if (dto.isEmpty()) {
            // 参数为true时，从mongo获取会话快照信息  并且合并groupIds
            if (StringUtils.isNotEmpty(dto.getGroupIds())) {
                String[] split = dto.getGroupIds().split(CommonConstant.SEPARATOR);
                for (String s : split) {
                    groupIds.add(s);
                }
            }
            List<SessionSnapshotInfo> snapshotInfo = sessionSnapshotMongoService
                    .getSessionSnapshotInfo(dto.getIdentityType(), userId);
            log.info("/im/group/infosNew 从上传的会话快照中获取,userId={}, identityType={}, sessionSnapshotInfo.size={}"
                    , userId, dto.getIdentityType(), snapshotInfo.size());
            if (!CollectionUtils.isEmpty(snapshotInfo)) {
                List<String> collect = snapshotInfo.stream().map(SessionSnapshotInfo::getGroupId).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(collect)) {
                    groupIds.addAll(collect);
                }
                groupIdToInfoMap = snapshotInfo.stream()
                        .collect(Collectors.toMap(SessionSnapshotInfo::getGroupId, i -> i));
            }

        } else {
            // 为false时 不用取快照信息
            groupIds = Arrays.asList(dto.getGroupIds().split(CommonConstant.SEPARATOR));
        }
        // 去重处理
        Set<String> set = new HashSet<>(groupIds);
        log.info("/im/group/infosNew getGroupInfosNew userId={}, identity={}, group size={}, final group size ={}"
                , userId, dto.getIdentityType(), groupIds.size(), set.size());
        groupIds = new ArrayList<>(set);

        // 查询成员信息并转为VO
        List<ImGroup> vos = imGroupMongoService.getGroupInfos(groupIds, dto.getIdentityType()
                .equals(GroupMemberContant.ASSISTANT) ? null : CommonConstant.GROUP_DOCTOR_PATIENT);

        // 查询置顶状态
        CommonResponse<List<String>> topGroupList = groupSettingService.getUserTopGroupList(userId, dto.getIdentityType());
        boolean topFlag = !CollectionUtils.isEmpty(topGroupList.getData());

        // 查询免打扰状态
        CommonResponse<List<String>> noDisturbGroupList = groupSettingService.getUserNoDisturbGroupList(userId, dto.getIdentityType());
        boolean noDisturbFlag = !CollectionUtils.isEmpty(noDisturbGroupList.getData());

        // 查询医生名
        Set<Long> ucDoctorIds = vos.stream().filter(i -> Constant.GROUP_TYPE.PATIENT_TO_DA == i.getGroupType() && StringUtils.isNotEmpty(i.getGroupBusinessId())).map(imGroup -> Long.valueOf(imGroup.getGroupBusinessId())).collect(Collectors.toSet());
        Map<Long,Doctor> doctorMap = null;
        if(!CollectionUtils.isEmpty(ucDoctorIds)){
            List<Doctor> doctorList = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                    .in(Doctor::getUcUserId, ucDoctorIds)
                    .select(Doctor::getAuthorizeStatus, Doctor::getId, Doctor::getUcUserId, Doctor::getName));
            doctorMap = doctorList.stream().collect(Collectors.toMap(Doctor::getUcUserId, t -> t));
        }
        List<GroupInfoVO> infos = new ArrayList<>();
        List<String> redisKeys = new ArrayList<>();
        for (ImGroup vo : vos) {
            GroupInfoVO info = new GroupInfoVO();
            infos.add(info);
            info.setGroupId(vo.getGroupId()).setOwner(vo.getOwner()).setCreateTime(vo.getCreateTime())
                    .setGroupType(vo.getGroupType()).setGroupName(vo.getGroupName())
                    .setGroupBusinessId(vo.getGroupBusinessId());
            // 设置群主头像信息
            info.setOwnerHeadUrl(vo.getOwnerInfo().getHeadUrl());
            info.setOwnerName(vo.getOwnerInfo().getUsername());

            // 处理置顶信息 和 免打扰设置 包含groupId 则为免打扰
            setGroupSettingInfo(topGroupList, topFlag, noDisturbGroupList, noDisturbFlag, info);

            if (info.getGroupType() == CommonConstant.GROUP_DOCTOR_PATIENT) {
                // 查询并返回患者相关信息
                setMembersInfo(vo, info);
                // 处理问诊聊天中是否有问诊状态    redis查询是否有问诊中的状态
                // setConsultInfo(info);
                // 优化为批量查询
                String consultKey = String.format(RedisKeyGenerator.genConsultKey(info.getOwner(),
                        Long.valueOf(info.getGroupBusinessId())));
                redisKeys.add(consultKey);
            }
            // 私聊群设置医生名
            if(Constant.GROUP_TYPE.PATIENT_TO_DA == vo.getGroupType() && StringUtils.isNotEmpty(vo.getGroupBusinessId()) && null != doctorMap){
                Doctor doctor = doctorMap.get(Long.valueOf(vo.getGroupBusinessId()));
                info.setDoctorName(doctor != null ? doctor.getName() : "");
            }
            // 设置快照信息 不管是否为空都返回
            SessionSnapshotInfo sessionSnapshotInfo = groupIdToInfoMap.get(info.getGroupId());
            if (sessionSnapshotInfo != null) {
                info.setUnreadNum(sessionSnapshotInfo.getUnreadNum());
                info.setSimpleLatestChatRecord(sessionSnapshotInfo.getSimpleLatestChatRecord());
                info.setLatestMessageTimestamp(sessionSnapshotInfo.getLatestMessageTimestamp());
            }
        }
        setConsultInfos(redisKeys, infos);
        return CommonResponse.success(infos);
    }

    private void setConsultInfos(List<String> redisKeys, List<GroupInfoVO> infos) {
        if (CollectionUtils.isEmpty(redisKeys)) {
            log.info("/im/group/infosNew setConsultInfos, redisKeys is empty!");
            return;
        }

        // 通过redis管道批量查询hashKeys
        List<Object> results = redisTemplate.executePipelined(new RedisCallback<Object>() {
            @Override
            public Object doInRedis(RedisConnection connection) throws DataAccessException {
                for (String redisKey : redisKeys) {
                    // 查询hash值需要指定要查询的fields  暂时未找到可以查询全部fields的api
                    connection.hMGet(redisKey.getBytes()
                            , ConsultConstant.CONSULT_ID_KEY.getBytes()
                            , ConsultConstant.CONSULT_STATUS_KEY.getBytes()
                            , ConsultConstant.CONSULT_TYPE_KEY.getBytes()
                            , ConsultConstant.CONSULT_PRICE_KEY.getBytes()
                            , ConsultConstant.CONSULT_CREATOR_TYPE_KEY.getBytes()
                            , ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY.getBytes());
                }
                return null;
            }
        });

        // 过滤出只有医患组
        List<GroupInfoVO> infoVOS = infos.stream()
                .filter(i -> CommonConstant.GROUP_DOCTOR_PATIENT == i.getGroupType()).collect(Collectors.toList());
        log.info("/im/group/infosNew setConsultInfos infoVOS.size={}, redisKey results.size={}"
                , infoVOS.size(), results.size());
        if (infoVOS.size() != results.size()) {
            log.error("/im/group/infosNew 查询redis设置问诊状态异常");
        }
        for (int i = 0; i < infoVOS.size(); i++) {
            GroupInfoVO info = infoVOS.get(i);
            List<Object> list = (List<Object>) results.get(i);

            info.setConsultStatus(list.get(1) == null ? "-1" : list.get(1).toString());
            info.setConsultId(list.get(0) == null ? null : list.get(0).toString());
            info.setConsultType(list.get(2) == null ? null : list.get(2).toString());
            info.setConsultPrice(list.get(3) == null ? null : list.get(3).toString());
            info.setCreatorType(list.get(4) == null ? null : list.get(4).toString());
            setGroupInfoConsultLeftMilliseconds(info, list);
        }
    }

    private void  setGroupInfoConsultLeftMilliseconds(GroupInfoVO info, List<Object> list){
        try {
            // 问诊状态
            Object consultStatusObj = list.get(1);
            // 问诊开始时间
            Object consultTimeStampObj = list.get(5);
            if (consultTimeStampObj == null) {
                return;
            }
            Long consultTimeStamp = (Long) consultTimeStampObj;
            if (consultTimeStamp == 0L) {
                return;
            }
            Date consultDate = new Date(consultTimeStamp);
            long afterTimeStamp;
            if (Objects.equals(consultStatusObj, CommonConsultStatusEnum.CONSULTING.getValue())) {
                afterTimeStamp = DateUtil.addDays(consultDate, 1).getTime();
            }else if(Objects.equals(consultStatusObj, CommonConsultStatusEnum.TO_BE_ACCEPTED.getValue())){
                afterTimeStamp = DateUtil.addDays(consultDate, 2).getTime();
            }else {
                return;
            }
            info.setLeftMilliseconds(afterTimeStamp - System.currentTimeMillis());
        } catch (Exception e) {
            log.error("设置问诊倒计时异常", e);
        }
    }
    private void setGroupSettingInfo(CommonResponse<List<String>> topGroupList, boolean topFlag,
                                     CommonResponse<List<String>> noDisturbGroupList, boolean noDisturbFlag, GroupInfoVO info) {
        // 处理置顶信息
        if (topFlag) {
            // 包含该groupId 则为置顶
            if (topGroupList.getData().contains(info.getGroupId())) {
                info.setTop(1);
            }
        }

        // 处理免打扰设置 包含groupId 则为免打扰
        if (noDisturbFlag) {
            if (noDisturbGroupList.getData().contains(info.getGroupId())) {
                info.setNoDisturbing(1);
            }
        }
    }

    private void setConsultInfo(GroupInfoVO info) {
        String consultKey = String.format(RedisKeyGenerator.genConsultKey(info.getOwner(),
                Long.valueOf(info.getGroupBusinessId())));
        Map<Object, Object> consultMap = redisTemplate.opsForHash().entries(consultKey);
        info.setConsultStatus("-1");
        if (!consultMap.isEmpty()) {
            info.setConsultId(consultMap.get(ConsultConstant.CONSULT_ID_KEY) != null
                    ? consultMap.get(ConsultConstant.CONSULT_ID_KEY).toString() : null);
            info.setConsultStatus(consultMap.get(ConsultConstant.CONSULT_STATUS_KEY) != null
                    ? consultMap.get(ConsultConstant.CONSULT_STATUS_KEY).toString() : null);
            info.setConsultType(consultMap.get(ConsultConstant.CONSULT_TYPE_KEY) != null
                    ? consultMap.get(ConsultConstant.CONSULT_TYPE_KEY).toString() : null);
            info.setConsultPrice(consultMap.get(ConsultConstant.CONSULT_PRICE_KEY) != null
                    ? consultMap.get(ConsultConstant.CONSULT_PRICE_KEY).toString() : null);
            info.setCreatorType(consultMap.get(ConsultConstant.CONSULT_CREATOR_TYPE_KEY) != null
                    ? consultMap.get(ConsultConstant.CONSULT_CREATOR_TYPE_KEY).toString() : null);
        }
    }

    private void setMembersInfo(ImGroup group, GroupInfoVO info) {
        GroupMember patient = null;
        if(!CollectionUtils.isEmpty(group.getGroupMembers())){
            Optional<GroupMember> patientOptional = group.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType().equals(UserTypeEnum.PATIENT.getValue())).findFirst();
            if (patientOptional.isPresent()) {
                patient = patientOptional.get();
            }
            Optional<GroupMember> assistant = group.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType().equals(UserTypeEnum.ASSISTANT.getValue())).findFirst();
            assistant.ifPresent(i -> info.setAssistantId(CommonConstant.ASSISTANT + i.getUserId()).setAssistantName(i.getUsername()));
            List<GroupMember> bdInfos = group.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType().equals(UserTypeEnum.ASSISTANT.getValue())).collect(Collectors.toList());
            List<GroupMember> daInfos = group.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType().equals( UserTypeEnum.DOCTOR_ASSISTANT.getValue())).collect(Collectors.toList());
            List<GroupMember> dhInfos = group.getGroupMembers().stream()
                    .filter(i -> i.getIdentityType().equals(UserTypeEnum.DOCTOR_HELPER.getValue())).collect(Collectors.toList());
            if (patient != null) {
                info.setPatientHeadUrl(patient.getHeadUrl());
                if (StringUtils.isEmpty(info.getPatientHeadUrl())) {
                    info.setPatientHeadUrl(defaultPatientHeadUrl);
                }
                info.setPatientName(patient.getUsername());
                info.setPatientUserId(CommonConstant.PATIENT + patient.getUserId());
                info.setPatientBlockSendFlag(patient.getBlockSendFlag());
            }
            if (!CollectionUtils.isEmpty(daInfos)) {
                List<MemberInfoVO> das = getMemberInfoVOS(daInfos);
                info.setDaInfos(das);
            }
            if (!CollectionUtils.isEmpty(bdInfos)) {
                List<MemberInfoVO> bds = getMemberInfoVOS(bdInfos);
                info.setBdInfos(bds);
            }
            if (!CollectionUtils.isEmpty(dhInfos)) {
                List<MemberInfoVO> dhs = getMemberInfoVOS(dhInfos);
                info.setDhInfos(dhs);
            }
        }
    }

    private List<MemberInfoVO> getMemberInfoVOS(List<GroupMember> members) {
        List<MemberInfoVO> vos = new ArrayList<>();
        for (GroupMember member : members) {
            MemberInfoVO vo = BeanMapper.map(member, MemberInfoVO.class);
            String emUserId = UserUtil.getEmUserId(member.getUserId(), UserTypeEnum.getByValue(member.getIdentityType()));
            vo.setEmUserId(emUserId);
            vos.add(vo);
        }
        return vos;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<GroupVO> createGroup(GroupOwnerDTO groupOwnerDTO) {
        log.info("创建医生团队群聊，入参:{}", groupOwnerDTO);
        String headUrl = groupOwnerDTO.getHeadUrl();
        String username = groupOwnerDTO.getUsername();
        Long ucUserId = groupOwnerDTO.getUcUserId();
        Long oldUserId = groupOwnerDTO.getOldUserId();
        Integer userType = groupOwnerDTO.getUserType();
        if (userType == null) {
            userType = UserTypeEnum.DOCTOR.getValue();
        }
        // 一个医生只有一个群主是自己的医生团队群
        String groupId = "";
        ImGroup group = imGroupMongoService.getGroupByOwnerAndGroupType(ucUserId, Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR);
        if (group != null) {
            log.info("创建医生团队群聊，mongo中已存在该医生的团队，不再创建，团队信息：{}",group);
            groupId = group.getGroupId();
        }else {
            // 群主信息
            Date now = new Date();
            GroupMember owner = new GroupMember();
            owner.setIdentityType(userType);
            owner.setOldUserId(oldUserId);
            owner.setUserId(ucUserId);
            owner.setUsername(username);
            owner.setHeadUrl(headUrl);
            owner.setJoinTime(now);
            owner.setGroupRole(Constant.GROUP_ROLE.OWNER);

            // 群信息
            ImGroup imGroup = new ImGroup();
            String groupName = groupOwnerDTO.getTeamName();
            imGroup.setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR);
            imGroup.setGroupName(groupName);
            imGroup.setOwner(ucUserId);
            imGroup.setDescription(groupName);
            //业务表已限制最大数为51，mongo中不再限制，使用最大值
            imGroup.setMaxMembers(CommonConstant.EM_GROUP_MEMBER_MAX_CNT);
            imGroup.setCreateTime(now);
            imGroup.setOwnerInfo(owner);
            imGroup.setDeleteFlag(false);
            // 该字段存医生团队的id
            imGroup.setGroupBusinessId(String.valueOf(groupOwnerDTO.getTeamId()));

            groupId = createEmGroup(imGroup);

        }
        if (StringUtils.isNotEmpty(groupId)) {
            // 生成操作记录
            GroupOperateRecordDTO dto = new GroupOperateRecordDTO();
            dto.setGroupId(groupId);
            dto.setCreatedUserId(oldUserId);
            dto.setCreatedBy(ucUserId);
            dto.setCreatedUsername(username);
            dto.setCreatedUserType(userType);
            dto.setEventType(Constant.GROUP_EVENT_TYPE.CREATE);
            iImGroupOperateRecordService.generateOperateRecord(dto);

            GroupVO groupVO = GroupVO.builder().groupId(groupId).build();
            log.info("创建医生团队群聊成功，返回值:{}", groupVO);
            return CommonResponse.success(groupVO);
        }else {
            log.info("创建医生团队群聊失败，未获取到groupId");
            return CommonResponse.fail();
        }
    }

    /**
     * 更新群名称
     * @param teamName
     * @param groupId
     */
    @Override
    public CommonResponse<Void> updateGroupName(String teamName, String groupId){
       imGroupMongoService.updateTeamName(new ImGroup().setGroupId(groupId).setGroupName(teamName));
       return CommonResponse.success();
    }


    /**
     * 创建环信群并保存到mongo
     *
     * @param imGroup
     * @return {@link String}
     * @author lx
     * @date 2021/11/6 17:21
     */
    private String createEmGroup(ImGroup imGroup) {
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        BeanUtils.copyProperties(imGroup.getOwnerInfo(), groupMemberDTO);

        CreateGroupDTO createGroupDTO = new CreateGroupDTO();
        //业务表已限制最大数为51，注册环信不再限制
        createGroupDTO.setMaxMembers(CommonConstant.EM_GROUP_MEMBER_MAX_CNT);
        createGroupDTO.setOwner(imGroup.getOwner());
        createGroupDTO.setOwnerInfo(groupMemberDTO);
        createGroupDTO.setGroupName(imGroup.getGroupName());
        createGroupDTO.setDescription(imGroup.getDescription());
        createGroupDTO.setGroupMembers(new ArrayList<>());
        CommonResponse<CreateGroupVO> commonResponse = groupManager.createPublicGroup(createGroupDTO);
        if (commonResponse != null && commonResponse.isSuccess()) {
            String groupId = commonResponse.getData().getGroupId();
            imGroup.setGroupId(groupId);
            log.info("创建医生团队群聊，注册医生团队em群成功，开始保存到mongo，群聊信息:{}", imGroup);
            // 创建成功后保存数据库
            imGroupMongoService.saveGroupInfo(imGroup);
            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            return groupId;
        }else{
            log.info("创建医生团队群聊，注册医生团队em群失败，结果:{}", commonResponse);
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<JoinGroupApplyRecordVO> applyJoinGroup(GroupOperateRecordDTO dto) {
        log.info("applyJoinGroup，入参:{}", dto);
        // 申请前的检查
        Integer flag = checkBeforeApply(dto);
        //医生团队三期 允许多个申请
//        if (flag > 0){
        if (flag == 1){
            JoinGroupApplyRecordVO recordVO = new JoinGroupApplyRecordVO(flag);
            log.info("applyJoinGroup，申请前的检验未通过，返回值：{}", recordVO);
            return CommonResponse.success(recordVO);
        }

        String groupId = dto.getGroupId();
        UserTypeEnum createType = UserTypeEnum.getByValue(dto.getCreatedUserType());

        // 查询审批人，群中的管理员和群主
        List<GroupMember> ownerOrAdminList = imGroupMongoService.getOwnerAndAdminByGroupId(groupId);

        if (CollectionUtils.isEmpty(ownerOrAdminList)) {
            log.error("要加入的群不存在管理员和群主");
            return CommonResponse.fail("要加入的群不存在管理员和群主");
        }

        // 生成操作记录
        if (dto.getEventType() == null) {
            dto.setEventType(Constant.GROUP_EVENT_TYPE.APPLY);
        }
        Long operateRecordId = iImGroupOperateRecordService.generateOperateRecord(dto);

        for (GroupMember ownerOrAdmin : ownerOrAdminList) {
            dto.setTargetUcUserId(ownerOrAdmin.getUserId());
            dto.setTargetUserId(ownerOrAdmin.getOldUserId());
            dto.setTargetUsername(ownerOrAdmin.getUsername());
            dto.setTargetUserType(ownerOrAdmin.getIdentityType());

            String noticeFormat =
                    Constant.GROUP_ROLE.OWNER == ownerOrAdmin.getGroupRole() ?
                    UserTypeEnum.DOCTOR.equals(createType) ? Constant.GROUP_NOTICE_CONTENT.APPLY_JOIN_GROUP_FOR_DOCTOR : Constant.GROUP_NOTICE_CONTENT.APPLY_JOIN_GROUP_FOR_ASSISTANT :
                    UserTypeEnum.DOCTOR.equals(createType) ? Constant.GROUP_NOTICE_CONTENT.APPLY_JOIN_GROUP_FOR_DOCTOR_ADMIN : Constant.GROUP_NOTICE_CONTENT.APPLY_JOIN_GROUP_FOR_ASSISTANT_ADMIN;

            String noticeContent = Constant.GROUP_ROLE.OWNER == ownerOrAdmin.getGroupRole() ?
                    String.format(noticeFormat, dto.getCreatedUsername()) :
                    String.format(noticeFormat, dto.getCreatedUsername(), ownerOrAdminList.stream()
                            .filter(groupMember -> Constant.GROUP_ROLE.OWNER == groupMember.getGroupRole() && groupMember.getDeleteFlag() == false)
                            .collect(Collectors.toList()).get(0).getUsername());

            iImGroupNoticeService.generateNotice(dto, operateRecordId, noticeContent);

            UserTypeEnum targetType = UserTypeEnum.getByValue(ownerOrAdmin.getIdentityType());

            try {
                // 发送透传消息
                CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
                cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
                cmdMessageDTO.setAction(MsgTypeEnum.CMD_APPLY_JOIN_GROUP.getBusinessType());
                cmdMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
                cmdMessageDTO.setFromType(createType);
                cmdMessageDTO.setTo(String.valueOf(ownerOrAdmin.getUserId()));
                cmdMessageDTO.setToType(targetType);

                log.info("applyJoinGroup，向群组或管理员发送透传消息，参数:[{}]",cmdMessageDTO);
                CommonResponse<MsgVO> cmdResponse = iMessageService.sendCmdMessage(cmdMessageDTO);
                log.info("applyJoinGroup，向群组或管理员发送透传消息，结果:[{}]",cmdResponse);
            } catch (Exception e) {
                log.error("applyJoinGroup，向群组或管理员发送透传消息失败",e);
            }
        }

        NoticeMqMsg noticeMqMsg = new NoticeMqMsg();
        noticeMqMsg.setOperateRecordId(operateRecordId);
//        mqMessageHandler.sendDelayMsg(_24hAdminNotHandleTopic,null, MqDelayLevelEnum._24_HOUR.getDelayLevel(), noticeMqMsg);
        // 过期审批时间由24小时改成10天
        mqMessageHandler.sendSelfDefineDelayMsg(_24hAdminNotHandleTopic, null, noHandleNoticeDelaySeconds, noticeMqMsg);

        JoinGroupApplyRecordVO data = new JoinGroupApplyRecordVO(0);
        log.info("applyJoinGroup，成功，返回值：{}", data);
        return CommonResponse.success(data);
    }

    @Override
    public CommonResponse<String> simpleJoinDoctorTeam(SimpleJoinDoctorTeamDTO request) {
        // 循环处理 先入群组
        request.getGroupIds().forEach(groupId -> handleSingleJoinDoctorTeam(groupId, request));

        // 循环处理发消息
        request.getGroupIds().forEach(groupId -> doHandleJoinDoctorTeamMessage(groupId, request));
        return CommonResponse.success("ok");
    }

    public void handleSingleJoinDoctorTeam(String groupId, SimpleJoinDoctorTeamDTO request) {
        // 处理 先加入群组  再处理发消息
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        groupMemberDTO.setIdentityType(UserTypeEnum.DOCTOR.getValue());
        groupMemberDTO.setUserId(request.getUcDoctorId());
        groupMemberDTO.setOldUserId(request.getDoctorId());
        groupMemberDTO.setUsername(request.getDoctorName());
        groupMemberDTO.setHeadUrl(request.getHeadUrl());
        groupMemberDTO.setGroupId(groupId);
        groupMemberDTO.setGroupRole(Constant.GROUP_ROLE.MEMBER);
        log.info("handleSingleJoinDoctorTeam handleApply:添加群成员，参数：{}", groupMemberDTO);
        CommonResponse<Void> addResult = this.addGroupMember(groupMemberDTO);
        log.info("handleSingleJoinDoctorTeam handleApply:添加群成员，结果：{}", addResult);
    }

    public void doHandleJoinDoctorTeamMessage(String groupId, SimpleJoinDoctorTeamDTO request) {
        GroupNoticeMessage groupNoticeMessage = new GroupNoticeMessage();
        groupNoticeMessage.setEventType(Constant.GROUP_EVENT_TYPE.AGREE);
        groupNoticeMessage.setCreatorType(UserTypeEnum.DOCTOR.getValue());
        groupNoticeMessage.setCreator(request.getDoctorName());
        groupNoticeMessage.setTargetType(UserTypeEnum.DOCTOR.getValue());
        groupNoticeMessage.setTarget(request.getDoctorName());
        String msgContent = MsgTypeEnum.ADD_TEAM_INSTRUCTOR.getDesc().replace("xx", request.getDoctorName());
        groupNoticeMessage.setContent(msgContent);

        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        customMessageDTO.setChatType(Constant.EM_CHAT_TYPE.GROUP);
        customMessageDTO.setFromType(UserTypeEnum.DOCTOR);
        customMessageDTO.setFrom(String.valueOf(request.getUcDoctorId()));
        customMessageDTO.setTo(groupId);
        customMessageDTO.setMsgType(MsgTypeEnum.ADD_TEAM_INSTRUCTOR.getBusinessType());
        customMessageDTO.setData(JacksonUtils.beanToMap(groupNoticeMessage));
        log.info("doHandleJoinDoctorTeamMessage：设置指导员，向群中发送入群消息，参数:[{}]", customMessageDTO);
        CommonResponse<MsgVO> response = iMessageService.sendCustomMessage(customMessageDTO, null);
        log.info("doHandleJoinDoctorTeamMessage：设置指导员，向群中发送入群消息，结果:[{}]", response);

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<AgreeGroupMemberJoinVO> handleApply(Integer noticeId, Integer result, String noticeHeadUrl) {
        log.info("handleApply，通知id:{},处理结果：{},头像：{}", noticeId, result, noticeHeadUrl);
        if (!Constant.GROUP_NOTICE_STATUS.AGREED.equals(result) && !Constant.GROUP_NOTICE_STATUS.REFUSED.equals(result)) {
            log.error("handleApply:不合法的处理结果参数,参数:[{}]", result);
            return CommonResponse.fail("不合法的处理结果参数");
        }

        ImGroupNotice groupNotice = iImGroupNoticeService.getById(noticeId);
        if (groupNotice == null) {
            log.error("handleApply:该通知不存在,noticeId:[{}]", noticeId);
            return CommonResponse.fail("该通知不存在");
        }

        Integer noticeStatus = groupNotice.getNoticeStatus();
        if (Constant.GROUP_NOTICE_STATUS.AGREED.equals(noticeStatus) ||
                Constant.GROUP_NOTICE_STATUS.REFUSED.equals(noticeStatus) ||
                Constant.GROUP_NOTICE_STATUS.TIMEOUT.equals(noticeStatus)) {
            log.error("handleApply:该审批已被他人处理，不能再处理，通知状态：{}", noticeStatus);
            return CommonResponse.fail("入团申请已失效");
        }

        Long operateRecordId = groupNotice.getOperateRecordId();
        String groupId = groupNotice.getGroupId();
        Integer fromType = groupNotice.getFromType();
        Long fromId = groupNotice.getFromId();
        Long fromUcId = groupNotice.getFromUcId();
        String fromName = groupNotice.getFromName();
        String fromHeadUrl = groupNotice.getFromHeadUrl();
        Integer toType = groupNotice.getToType();
        Long toUcId = groupNotice.getToUcId();
        Long toId = groupNotice.getToId();
        String toName = groupNotice.getToName();

        UserTypeEnum fromUserTypeEnum = UserTypeEnum.getByValue(fromType);
        UserTypeEnum toUserTypeEnum = UserTypeEnum.getByValue(toType);

        CommonResponse<ImGroup> checkResponse = null;
        if (Constant.GROUP_NOTICE_STATUS.AGREED.equals(result)) {
            // 先校验本地mongo  如果有直接返回失败
            checkResponse = imGroupMongoService.checkAddGroupMember(groupId, fromUcId, fromType);
            if (!checkResponse.isSuccess()) {
                log.error("handleApply:查询mongo是否有该成员失败，结果：{}", checkResponse);
                return CommonResponse.fail(checkResponse.getMsg());
            }
        }

        //关闭该操作对应的其他通知的状态
        Wrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate()
                .set(ImGroupNotice::getNoticeStatus, result)
                .eq(ImGroupNotice::getOperateRecordId, operateRecordId);
        iImGroupNoticeService.update(updateWrapper);
        // 更新原操作记录的被处理人
        Wrapper<ImGroupOperateRecord> updateOldWrapper = Wrappers.<ImGroupOperateRecord>lambdaUpdate()
                .set(ImGroupOperateRecord::getTargetUserId, toId)
                .set(ImGroupOperateRecord::getTargetUcUserId, toUcId)
                .set(ImGroupOperateRecord::getTargetUserType, toType)
                .set(ImGroupOperateRecord::getTargetUsername, toName)
                .set(ImGroupOperateRecord::getChangedBy, toUcId)
                .eq(ImGroupOperateRecord::getId, operateRecordId);
        iImGroupOperateRecordService.update(updateOldWrapper);
        // 生成操作记录
        Long newOperateRecordId = iImGroupOperateRecordService.generateOperateRecordWhenHandleApply(groupNotice, result);
        // 生成新通知
        iImGroupNoticeService.generateNoticeWhenHandleApply(groupNotice, newOperateRecordId, result, noticeHeadUrl);

        AgreeGroupMemberJoinVO agreeGroupMemberJoinVO = new AgreeGroupMemberJoinVO();
        Integer action = MsgTypeEnum.CMD_REFUSED_JOIN_GROUP.getBusinessType();
        if (Constant.GROUP_NOTICE_STATUS.AGREED.equals(result)) {
            // 更新mongo
            GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
            groupMemberDTO.setIdentityType(fromType);
            groupMemberDTO.setUserId(fromUcId);
            groupMemberDTO.setOldUserId(fromId);
            groupMemberDTO.setUsername(fromName);
            groupMemberDTO.setHeadUrl(fromHeadUrl);
            groupMemberDTO.setGroupId(groupId);
            groupMemberDTO.setGroupRole(Constant.GROUP_ROLE.MEMBER);
            log.info("handleApply:添加mongo群成员，参数：{}", groupMemberDTO);
            imGroupMongoService.addGroupMember(groupMemberDTO, checkResponse.getData());
            log.info("handleApply:添加mongo群成员成功");

            // 环信添加
            CommonResponse<Void> vo = groupManager.addGroupMember(groupId, String.valueOf(fromUcId), fromUserTypeEnum);

            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            if (!vo.isSuccess()) {
                log.error("handleApply:添加环信成员失败，结果：{}", vo);
                throw new BusinessException("添加成员失败:" + vo == null ? "" : vo.getMsg());
            }
            log.info("handleApply:添加环信成员成功");

            //构造返回结果，返回加入人的信息
            agreeGroupMemberJoinVO.setGroupId(groupId);
            agreeGroupMemberJoinVO.setMemberId(fromId);
            agreeGroupMemberJoinVO.setMemberType(fromType);
            agreeGroupMemberJoinVO.setUcMemberId(fromUcId);
            agreeGroupMemberJoinVO.setMemberName(fromName);

            action = MsgTypeEnum.CMD_AGREED_JOIN_GROUP.getBusinessType();
        }
        try {
            // 向申请者发送透传消息
            CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
            cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
            cmdMessageDTO.setAction(action);
            cmdMessageDTO.setFrom(String.valueOf(toUcId));
            cmdMessageDTO.setFromType(toUserTypeEnum);
            cmdMessageDTO.setTo(String.valueOf(fromUcId));
            cmdMessageDTO.setToType(fromUserTypeEnum);
            log.info("handleApply:向申请者发送透传消息，参数:[{}]",cmdMessageDTO);
            CommonResponse<MsgVO> cmdResponse = iMessageService.sendCmdMessage(cmdMessageDTO);
            log.info("handleApply:向申请者发送透传消息，结果:[{}]",cmdResponse);

            String assistantContent = String.format(Constant.GROUP_NOTICE_CONTENT.REFUSE, toName);
            // 同意入群，向群中发送xx入群消息
            if (Constant.GROUP_NOTICE_STATUS.AGREED.equals(result)) {
                GroupNoticeMessage groupNoticeMessage = new GroupNoticeMessage();
                groupNoticeMessage.setEventType(Constant.GROUP_EVENT_TYPE.AGREE);
                groupNoticeMessage.setCreatorType(toType);
                groupNoticeMessage.setCreator(toName);
                groupNoticeMessage.setTargetType(fromType);
                groupNoticeMessage.setTarget(fromName);
                String format = UserTypeEnum.DOCTOR.equals(fromUserTypeEnum) ? Constant.GROUP_MSG_CONTENT.AGREED_DOCTOR : Constant.GROUP_MSG_CONTENT.AGREED_ASSISTANT;
                String msgContent = String.format(format, toName, fromName);
                groupNoticeMessage.setContent(msgContent);

                CustomMessageDTO customMessageDTO = new CustomMessageDTO();
                customMessageDTO.setChatType(Constant.EM_CHAT_TYPE.GROUP);
                customMessageDTO.setFromType(toUserTypeEnum);
                customMessageDTO.setFrom(String.valueOf(toUcId));
                customMessageDTO.setTo(groupId);
                customMessageDTO.setMsgType(MsgTypeEnum.AGREE_JOIN_TEAM.getBusinessType());
                customMessageDTO.setData(JacksonUtils.beanToMap(groupNoticeMessage));
                log.info("handleApply：同意入群，向群中发送入群消息，参数:[{}]", customMessageDTO);
                CommonResponse<MsgVO> response = iMessageService.sendCustomMessage(customMessageDTO, null);
                log.info("handleApply：同意入群，向群中发送入群消息，结果:[{}]", response);

                assistantContent = String.format(Constant.GROUP_NOTICE_CONTENT.AGREED, toName);
            }

            // 如果是医助，以系统管理员身份发送一条文本消息
            // 医生团队三期删除此消息
            /*if (UserTypeEnum.ASSISTANT.getValue().equals(fromType)) {
                log.info("handleApply:给医助发送文本消息，医助id：{}，内容：{}", fromUcId, assistantContent);
                CommonResponse<MsgVO> assistantResponse = iMessageService.sendTextMessageToAssistantByAdmin(fromUcId, assistantContent);
                log.info("handleApply:给医助发送文本消息，结果：{}", assistantResponse);
            }*/
        } catch (Exception e) {
            log.error("handleApply：发送失败",e);
        }
        log.info("handleApply：成功，结果：{}", agreeGroupMemberJoinVO);
        return CommonResponse.success(agreeGroupMemberJoinVO);
    }


    @Override
    public CommonResponse setAdmin(GroupAdminSetDTO groupAdminSetDTO){
        String groupId = groupAdminSetDTO.getGroupId();
        Integer eventType = groupAdminSetDTO.getEventType();
        Integer adminUserType = groupAdminSetDTO.getAdminUserType();
        String adminName = groupAdminSetDTO.getAdminName();
        Long leaderUcId = groupAdminSetDTO.getLeaderUcId();

        //设置、取消管理员
        imGroupMongoService.setAdminByGroupId(groupId, eventType, groupAdminSetDTO.getAdminUcUserId());

        //操作记录
        GroupOperateRecordDTO dto = GroupOperateRecordDTO.builder()
                .groupId(groupId)
                .createdUserType(UserTypeEnum.DOCTOR.getValue())
                .createdUserId(groupAdminSetDTO.getLeaderId())
                .createdBy(leaderUcId)
                .createdUsername(groupAdminSetDTO.getLeaderName())
                .targetUserType(adminUserType)
                .targetUcUserId(groupAdminSetDTO.getAdminUcUserId())
                .targetUserId(groupAdminSetDTO.getAdminUserId())
                .targetUsername(adminName)
                .eventType(eventType)
                .noticeHeadUrl(groupAdminSetDTO.getNoticeHeadUrl())
                .build();
        Long operateRecordId = iImGroupOperateRecordService.generateOperateRecord(dto);

        //发消息
        GroupNoticeMessage groupNoticeMessage = new GroupNoticeMessage();
        groupNoticeMessage.setEventType(eventType);
        groupNoticeMessage.setCreatorType(UserTypeEnum.DOCTOR.getValue());
        groupNoticeMessage.setCreator(groupAdminSetDTO.getLeaderName());
        groupNoticeMessage.setTargetType(groupAdminSetDTO.getAdminUserType());
        groupNoticeMessage.setTarget(adminName);
        String format;
        if (Objects.equals(eventType, Constant.GROUP_EVENT_TYPE.ADD_ADMIN)){
            format = UserTypeEnum.isAssistant(adminUserType) ? Constant.GROUP_MSG_CONTENT.ADD_MANAGER_ASSISTANT : Constant.GROUP_MSG_CONTENT.ADD_MANAGER_DOCTOR;
        }else{
            format = UserTypeEnum.isAssistant(adminUserType) ? Constant.GROUP_MSG_CONTENT.CANCEL_MANAGER_ASSISTANT : Constant.GROUP_MSG_CONTENT.CANCEL_MANAGER_DOCTOR;
        }

        String msgContent = String.format(format, adminName);
        groupNoticeMessage.setContent(msgContent);

        //发送全员通知
        iImGroupNoticeService.generateNoticeForEveryoneWhenSetAdmin(dto, operateRecordId, msgContent);

        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        customMessageDTO.setChatType(Constant.EM_CHAT_TYPE.GROUP);
        customMessageDTO.setFromType(UserTypeEnum.DOCTOR);
        customMessageDTO.setFrom(String.valueOf(leaderUcId));
        customMessageDTO.setTo(groupId);
        if (Objects.equals(eventType, Constant.GROUP_EVENT_TYPE.ADD_ADMIN)){
            customMessageDTO.setMsgType(MsgTypeEnum.ADD_TEAM_ADMIN.getBusinessType());
        } else {
            customMessageDTO.setMsgType(MsgTypeEnum.CANCEL_TEAM_ADMIN.getBusinessType());
        }
        customMessageDTO.setData(JacksonUtils.beanToMap(groupNoticeMessage));
        log.info("handleManager：设置管理员，向群中发送设置管理员消息，参数:[{}]", customMessageDTO);
        CommonResponse<MsgVO> response = iMessageService.sendCustomMessage(customMessageDTO, null);
        log.info("handleManager：设置管理员，向群中发送设置管理员消息，结果:[{}]", response);
        return response;
    }

    private void generateNoticeWhenSetAdmin(String groupId, Long operateRecordId, GroupOperateRecordDTO dto, String content){
        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        List<GroupMember> groupMembers = group.getGroupMembers();
        groupMembers.add(group.getOwnerInfo());
        for (GroupMember groupMember : groupMembers) {
            dto.setTargetUcUserId(groupMember.getUserId());
            dto.setTargetUserId(groupMember.getOldUserId());
            dto.setTargetUsername(groupMember.getUsername());
            dto.setTargetUserType(groupMember.getIdentityType());
            iImGroupNoticeService.generateNotice(dto, operateRecordId, content);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> exitGroup(GroupOperateRecordDTO dto) {
        log.info("exitGroup，入参:{}",dto);
        String groupId = dto.getGroupId();
        Long userId = dto.getCreatedBy();
        Integer createdUserType = dto.getCreatedUserType();

        UserTypeEnum createType = UserTypeEnum.getByValue(createdUserType);
        // 环信删除
        CommonResponse<Void> vo = groupManager.removeGroupMember(groupId, Long.toString(userId), createType);
        if (!vo.isSuccess()) {
            log.error("exitGroup：删除em群成员失败，结果：{}", vo);
            return CommonResponse.fail("删除成员失败:" + vo == null ? "" : vo.getMsg());
        }
        // 更新库mongo
        imGroupMongoService.removeGroupMember(groupId, userId, createdUserType);

        //记录群快照
        groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);

        //生成操作记录
        if (dto.getEventType() == null) {
            dto.setEventType(Constant.GROUP_EVENT_TYPE.EXIT_GROUP);
        }
        Long operateRecordId = iImGroupOperateRecordService.generateOperateRecord(dto);

        //重置在该群的设置信息
        imUserGroupSettingService.resetUserGroupSetting(userId, createdUserType, groupId);

        // 查询审批人，群中的管理员和群主
        List<GroupMember> ownerOrAdminList = imGroupMongoService.getOwnerAndAdminByGroupId(groupId);
        if (CollectionUtils.isEmpty(ownerOrAdminList)) {
            log.warn("exitGroup：要退出的群不存在管理员和群主,不再生成通知");
        }else{
            String noticeFormat = UserTypeEnum.DOCTOR.equals(createType) ? Constant.GROUP_NOTICE_CONTENT.EXIT_GROUP_FOR_DOCOTR : Constant.GROUP_NOTICE_CONTENT.EXIT_GROUP_FOR_ASSISTANT;
            String noticeContent = String.format(noticeFormat, dto.getCreatedUsername());
            for (GroupMember ownerOrAdmin : ownerOrAdminList) {
                // 生成通知
                dto.setTargetUcUserId(ownerOrAdmin.getUserId());
                dto.setTargetUserId(ownerOrAdmin.getOldUserId());
                dto.setTargetUsername(ownerOrAdmin.getUsername());
                dto.setTargetUserType(ownerOrAdmin.getIdentityType());
                iImGroupNoticeService.generateNotice(dto, operateRecordId, noticeContent);

                /*UserTypeEnum ownerOrAdminType = UserTypeEnum.getByValue(ownerOrAdmin.getIdentityType());
                try {
                    // 发送透传消息
                    CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
                    cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
                    cmdMessageDTO.setAction(MsgTypeEnum.CMD_EXIT_GROUP.getBusinessType());
                    cmdMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
                    cmdMessageDTO.setFromType(createType);
                    cmdMessageDTO.setTo(String.valueOf(ownerOrAdmin.getUserId()));
                    cmdMessageDTO.setToType(ownerOrAdminType);
                    log.info("exitGroup:向群主和管理员发送透传消息，参数:[{}]",cmdMessageDTO);
                    CommonResponse<MsgVO> cmdResponse = iMessageService.sendCmdMessage(cmdMessageDTO);
                    log.info("exitGroup:向群主和管理员发送透传消息，结果:[{}]",cmdResponse);
                } catch (Exception e) {
                    log.error("exitGroup:向群主和管理员发送透传消息失败", e);
                }*/
            }


            //医生团队三期 去除群系统消息  改为给所有群成员发送透传消息
            String format = UserTypeEnum.DOCTOR.equals(createType) ? Constant.GROUP_MSG_CONTENT.EXIT_GROUP_DOCTOR : Constant.GROUP_MSG_CONTENT.EXIT_GROUP_ASSISTANT;
            String msgContent = String.format(format, dto.getCreatedUsername());
            iImGroupNoticeService.sendCmdMessageToEveryone(groupId, dto, MsgTypeEnum.CMD_MEMBER_EXIT_GROUP.getBusinessType(), msgContent);
        }

        /*try {
            // 向群中发送退群信息
            GroupNoticeMessage groupNoticeMessage = new GroupNoticeMessage();
            groupNoticeMessage.setEventType(Constant.GROUP_EVENT_TYPE.EXIT_GROUP);
            groupNoticeMessage.setCreatorType(createdUserType);
            groupNoticeMessage.setCreator(dto.getCreatedUsername());
            String format = UserTypeEnum.DOCTOR.equals(createType) ? Constant.GROUP_MSG_CONTENT.EXIT_GROUP_DOCTOR : Constant.GROUP_MSG_CONTENT.EXIT_GROUP_ASSISTANT;
            String msgContent = String.format(format, dto.getCreatedUsername());
            groupNoticeMessage.setContent(msgContent);

            CustomMessageDTO customMessageDTO = new CustomMessageDTO();
            customMessageDTO.setChatType(Constant.EM_CHAT_TYPE.GROUP);
            customMessageDTO.setFromType(createType);
            customMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
            customMessageDTO.setTo(groupId);
            customMessageDTO.setMsgType(MsgTypeEnum.EXIT_TEAM.getBusinessType());
            customMessageDTO.setData(JacksonUtils.beanToMap(groupNoticeMessage));
            log.info("exitGroup：向群中发送退群消息，参数:[{}]", customMessageDTO);
            CommonResponse<MsgVO> response = iMessageService.sendCustomMessage(customMessageDTO);
            log.info("exitGroup：向群中发送退群消息，结果:[{}]", response);
        } catch (Exception e) {
            log.error("exitGroup：向群中发送退群消息失败",e);
        }*/
        log.info("exitGroup 成功 参数:{}", dto);
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> deleteGroupMember(GroupOperateRecordDTO dto) {
        log.info("deleteGroupMember，入参:{}",dto);
        String groupId = dto.getGroupId();
        Long targetUcUserId = dto.getTargetUcUserId();
        Integer typeValue = dto.getTargetUserType();
        Long targetUserId = dto.getTargetUserId();

        Ensure.that(targetUserId).isNotNull().orThrowBusinessException("被处理人id不能为空");
        Ensure.that(targetUcUserId).isNotNull().orThrowBusinessException("被处理人用户中心id不能为空");
        Ensure.that(typeValue).isNotNull().orThrowBusinessException("被处理人用户类型不能为空");
        Ensure.that(dto.getTargetUsername()).isNotNull().orThrowBusinessException("被处理人姓名不能为空");

        UserTypeEnum targetType = UserTypeEnum.getByValue(typeValue);
        // 如果包含 则环信删除
        CommonResponse<Void> vo = groupManager.removeGroupMember(groupId, Long.toString(targetUcUserId), targetType);
        if (vo == null || !vo.isSuccess()) {
            log.error("deleteGroupMember:删除em群成员失败，结果：{}", vo);
            return CommonResponse.fail("删除成员失败:" + vo == null ? "" : vo.getMsg());
        }
        // 更新库
        imGroupMongoService.removeGroupMember(groupId, targetUcUserId, typeValue);

        //记录群快照
        groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
        //获取群组信息
        ImGroup group = imGroupMongoService.getGroupByGroupId(groupId);

        //生成操作记录
        if (dto.getEventType() == null) {
            dto.setEventType(Constant.GROUP_EVENT_TYPE.REMOVE_MEMBER);
        }
        Long operateRecordId = iImGroupOperateRecordService.generateOperateRecord(dto);

        //生成被处理人通知
        String noticeContent = String.format(Constant.GROUP_NOTICE_CONTENT.REMOVE_MEMBER_NEW, dto.getCreatedUsername(), group.getOwnerInfo().getUsername());
        iImGroupNoticeService.generateNotice(dto, operateRecordId, noticeContent);

        //群主、管理员 发送通知
        String format = UserTypeEnum.isDoctor(typeValue) ? Constant.GROUP_NOTICE_CONTENT.DOCTOR_BE_REMOVED : Constant.GROUP_NOTICE_CONTENT.ASSISTANT_BE_REMOVED;
        String adminNoticeContent = String.format(format, dto.getTargetUsername(), dto.getCreatedUsername(), group.getOwnerInfo().getUsername());
        GroupOperateRecordDTO adminDto = new GroupOperateRecordDTO();
        BeanUtils.copyProperties(dto, adminDto);
        adminDto.setTargetUserType(adminDto.getCreatedUserType());
        adminDto.setTargetUserId(adminDto.getCreatedUserId());
        adminDto.setTargetUsername(adminDto.getCreatedUsername());
        adminDto.setTargetUcUserId(adminDto.getCreatedBy());
        //通知头像使用被移除人头像
        adminDto.setNoticeHeadUrl(adminDto.getMemberHeadUrl());
//        iImGroupNoticeService.generateNotice(adminDto, operateRecordId, adminNoticeContent);
        iImGroupNoticeService.generateNoticeToAdminAndOwnerWhenRemoveMember(adminDto, operateRecordId, adminNoticeContent, dto.getTargetUsername());

        //重置被移除人在当前群的设置信息
        imUserGroupSettingService.resetUserGroupSetting(targetUcUserId, typeValue, groupId);


        try {
            //给被处理人发送透传消息
            String cmdMsgContent = String.format(Constant.GROUP_CMD_MSG_CONTENT.CMD_REMOVE_MEMBER_NEW, dto.getCreatedUsername(),  group.getGroupName());

            //医生团队三期 去除群系统消息  改为给所有群成员发送透传消息
            iImGroupNoticeService.sendCmdMessageToEveryone(groupId, dto, MsgTypeEnum.CMD_MEMBER_BE_REMOVED_GROUP.getBusinessType(),cmdMsgContent);

            Map<String, Object> cmdMap = new HashMap<>(1);
            cmdMap.put("content", cmdMsgContent);
            cmdMap.put("teamId", dto.getTeamId());

            // 扩展内容中添加群组id信息，医助flutter客户端用来移除会话
            Map<String, Object> extensionMap = new HashMap<>(1);
            extensionMap.put("groupId", groupId);

            UserTypeEnum createType = UserTypeEnum.getByValue(dto.getCreatedUserType());
            CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
            cmdMessageDTO.setChatType(Constant.EM_CHAT_TYPE.USER);
            cmdMessageDTO.setAction(MsgTypeEnum.CMD_REMOVE_GROUP_NUMBER.getBusinessType());
            cmdMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
            cmdMessageDTO.setFromType(createType);
            cmdMessageDTO.setTo(String.valueOf(targetUcUserId));
            cmdMessageDTO.setToType(targetType);
            cmdMessageDTO.setData(cmdMap);
            cmdMessageDTO.setExtension(extensionMap);
            log.info("deleteGroupMember:向成员发送被移除透传消息，参数:[{}]",cmdMessageDTO);
            CommonResponse<MsgVO> cmdResponse = iMessageService.sendCmdMessage(cmdMessageDTO);
            log.info("deleteGroupMember:向成员发送被移除透传消息，结果:[{}]",cmdResponse);

            //构建消息内容
            /*GroupNoticeMessage groupNoticeMessage = new GroupNoticeMessage();
            groupNoticeMessage.setEventType(Constant.GROUP_EVENT_TYPE.REMOVE_MEMBER);
            groupNoticeMessage.setCreatorType(dto.getCreatedUserType());
            groupNoticeMessage.setCreator(dto.getCreatedUsername());
            groupNoticeMessage.setTargetType(typeValue);
            groupNoticeMessage.setTarget(dto.getTargetUsername());
            // 向群中发送移除信息
            String format = targetType.equals(UserTypeEnum.DOCTOR) ? Constant.GROUP_MSG_CONTENT.REMOVE_MEMBER_DOCTOR : Constant.GROUP_MSG_CONTENT.REMOVE_MEMBER_ASSISTANT;
            String msgContent = String.format(format, dto.getTargetUsername(), dto.getCreatedUsername());
            groupNoticeMessage.setContent(msgContent);
            CustomMessageDTO customMessageDTO = new CustomMessageDTO();
            customMessageDTO.setChatType(Constant.EM_CHAT_TYPE.GROUP);
            customMessageDTO.setFromType(createType);
            customMessageDTO.setFrom(String.valueOf(dto.getCreatedBy()));
            customMessageDTO.setTo(groupId);
            customMessageDTO.setMsgType(MsgTypeEnum.REMOVE_TEAM_MEMBER.getBusinessType());
            customMessageDTO.setData(JacksonUtils.beanToMap(groupNoticeMessage));
            log.info("deleteGroupMember：向群中发送{}被移除群消息，参数:[{}]", dto.getTargetUsername(), customMessageDTO);
            CommonResponse<MsgVO> response = iMessageService.sendCustomMessage(customMessageDTO);
            log.info("deleteGroupMember：向群中发送{}被移除群消息，结果:[{}]", dto.getTargetUsername(), response);
            log.info("deleteGroupMember 成功,被移除人用户中心id：{},姓名：{}", targetUcUserId, dto.getTargetUsername());*/

            // 如果是医助，以系统管理员身份发送一条文本消息
            // 医生团队三期删除此消息
            /*if (UserTypeEnum.ASSISTANT.getValue().equals(dto.getTargetUserType())) {
                log.info("deleteGroupMember:给医助发送文本消息，医助id：{}，内容：{}", targetUcUserId, noticeContent);
                CommonResponse<MsgVO> assistantResponse = iMessageService.sendTextMessageToAssistantByAdmin(targetUcUserId, noticeContent);
                log.info("deleteGroupMember:给医助发送文本消息，结果：{}", assistantResponse);
            }*/
        } catch (Exception e) {
            log.error("deleteGroupMember,发送消息失败",e);
        }
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> dismissGroup(GroupOperateRecordDTO dto) {
        log.info("dismissGroup，入参:{}",dto);
        String groupId = dto.getGroupId();
        ImGroup imGroup = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        if (imGroup == null) {
            log.error("dismissGroup：解散环信群失败，该群不存在");
            return CommonResponse.fail("解散群失败,该群不存在");
        }
        if (BooleanUtil.isTrue(imGroup.getDeleteFlag())) {
            log.error("dismissGroup：解散环信群失败，该群已被解散");
            return CommonResponse.fail("解散群失败,该群已被解散");
        }
        if (!dto.getCreatedBy().equals(imGroup.getOwner())) {
            log.error("dismissGroup：解散环信群失败，不能解散其他人的团队");
            return CommonResponse.fail("不能解散其他人的团队");
        }
        CommonResponse response = groupManager.destroyGroup(groupId);
        if (!response.isSuccess()) {
            log.error("dismissGroup：解散环信群失败，结果：{}",response);
            return CommonResponse.fail("解散群失败");
        }
        imGroupMongoService.logicDeleteGroup(groupId);
        // 生成操作记录
        if (dto.getEventType() == null) {
            dto.setEventType(Constant.GROUP_EVENT_TYPE.DISMISS);
        }
        Long operateRecordId = iImGroupOperateRecordService.generateOperateRecord(dto);

        // 给所有人生成通知，并发送透传消息
        iImGroupNoticeService.generateNoticeForEveryoneWhenDismiss(dto, operateRecordId);
        log.info("dismissGroup，成功");
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> joinGroupWithoutAgree(GroupMemberDTO dto) {
        log.info("joinGroupWithoutAgree,参数：{}", dto);
        // 先校验本地mongo  如果有直接返回失败
        CommonResponse<ImGroup> response = imGroupMongoService.checkAddGroupMember(dto.getGroupId(), dto.getUserId(), dto.getIdentityType());
        if (!response.isSuccess()) {
            log.error("joinGroupWithoutAgree:检查是否在mongo中失败，结果：{}", response);
            return CommonResponse.fail(response.getMsg());
        }
        UserTypeEnum userType = UserTypeEnum.getByValue(dto.getIdentityType());
        CommonResponse<Void> vo = groupManager.addGroupMember(dto.getGroupId(), String.valueOf(dto.getUserId()), userType);
        if (!vo.isSuccess()) {
            log.error("joinGroupWithoutAgree:添加环信群成员失败，结果：{}", vo);
            return CommonResponse.fail("添加成员失败:" + vo == null ? "" : vo.getMsg());
        }
        // 确保环信添加成功后更新mongo
        imGroupMongoService.addGroupMember(dto, response.getData());

        //记录群快照
        groupMemberSnapshotService.saveGroupMemberSnapshot(dto.getGroupId());
        return CommonResponse.success();
    }

    @Override
    public List<MassGroupDTO> getMassGroupByOwnerIdAndPatientIdList(List<MassGroupInfoDTO> massGroupInfoDTOList) {
        Ensure.that(CollUtil.isEmpty(massGroupInfoDTOList)).isFalse().orThrowParameterException("查询群发信息参数异常");
        // 排除群主ID为空的无效数据
        List<MassGroupInfoDTO> collect = massGroupInfoDTOList.stream().filter(x -> null != x.getUcDoctorId()).collect(Collectors.toList());
        return imGroupMongoService.getMassGroupByOwnerIdAndPatientIdList(collect);
    }


    @Override
    public CommonResponse<GroupMemberVO> getGroupMembers(String groupId) {
        // 查询群成员及群主基本信息
        List<GroupMember> memberInfos = imGroupMongoService.getGroupMembersInfo(groupId);
        List<GroupMemberInfoVO> vos = BeanMapper.mapList(memberInfos, GroupMember.class, GroupMemberInfoVO.class);
        // 获取医生 患者 和医助的信息
        GroupMemberInfoVO ownerInfo = vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.DOCTOR)
                && (i.getDeleteFlag() == null || !i.getDeleteFlag())).findFirst().orElse(null);
        GroupMemberInfoVO patientInfo = vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.PATIENT)
                && (i.getDeleteFlag() == null || !i.getDeleteFlag())).findFirst().orElse(null);
        patientInfo.setUserId(CommonConstant.PATIENT + patientInfo.getUserId());
        if (StringUtils.isEmpty(patientInfo.getHeadUrl())) {
            patientInfo.setHeadUrl(defaultPatientHeadUrl);
        }
        GroupMemberInfoVO assistantInfo = new GroupMemberInfoVO();
        Optional<GroupMemberInfoVO> first = vos.stream().filter(i -> i.getIdentityType()
                .equals(GroupMemberContant.ASSISTANT) && !i.getDeleteFlag()).findFirst();
        if (first.isPresent()) {
            assistantInfo = first.get();
            assistantInfo.setUserId(CommonConstant.ASSISTANT + assistantInfo.getUserId());
        }
        // 添加了医生助手角色
        List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);

        // List<GroupMemberInfoVO> bdInfos = getDaGroupMemberInfoVOS(vos, GroupMemberContant.ASSISTANT);
        // 设置环信id
        setEmUserId(doctorAssistants);
        // setEmUserId(bdInfos);
        GroupMemberVO vo = new GroupMemberVO().setOwnerInfo(ownerInfo).setPatientInfo(patientInfo)
                .setAssistantInfo(assistantInfo).setDoctorAssistantInfos(doctorAssistants)
                // .setAssistantInfos(bdInfos)
                ;

        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<GroupMemberVO> getGroupMembersByGroup(String groupId) {
        // 查询群成员及群主基本信息
        List<GroupMember> memberInfos = imGroupMongoService.getGroupMembersInfo(groupId);
        if (CollectionUtils.isEmpty(memberInfos)) {
            return CommonResponse.success(null);
        }
        List<GroupMember> memberInfoList = memberInfos.stream().filter(i -> i.getDeleteFlag() == null || !i.getDeleteFlag()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(memberInfoList)) {
            return CommonResponse.success(null);
        }
        Map<Integer, List<GroupMember>> memberMap = memberInfoList.stream().collect(Collectors.groupingBy(GroupMember::getIdentityType));
        GroupMemberVO groupMemberVO = new GroupMemberVO();
        for (Integer identityType : memberMap.keySet()) {
            if (GroupMemberContant.DOCTOR.equals(identityType)) {
                groupMemberVO.setOwnerInfo(getGroupMemberInfo(memberMap, groupMemberVO, identityType));
            }
            if (GroupMemberContant.PATIENT.equals(identityType)) {
                groupMemberVO.setPatientInfo(getGroupMemberInfo(memberMap, groupMemberVO, identityType));
            }
            if (GroupMemberContant.ASSISTANT.equals(identityType)) {
                groupMemberVO.setAssistantInfo(getGroupMemberInfo(memberMap, groupMemberVO, identityType));
            }
            if (GroupMemberContant.DOCTOR_ASSISTANT.equals(identityType)) {
                List<GroupMember> groupMembers = memberMap.get(identityType);
                List<GroupMemberInfoVO> doctorAssistantInfos = new ArrayList<>();
                for (GroupMember groupMember : groupMembers) {
                    GroupMemberInfoVO doctorAssistant = new GroupMemberInfoVO();
                    BeanUtils.copyProperties(groupMember,doctorAssistant);
                    doctorAssistant.setUserId(UserUtil.getEmUserId(groupMember.getUserId(), UserTypeEnum.DOCTOR_ASSISTANT));
                    doctorAssistant.setUcUserId(groupMember.getUserId());
                    doctorAssistantInfos.add(doctorAssistant);
                }
                groupMemberVO.setDoctorAssistantInfos(doctorAssistantInfos);
            }
        }
        return CommonResponse.success(groupMemberVO);
    }

    private GroupMemberInfoVO getGroupMemberInfo(Map<Integer, List<GroupMember>> memberMap, GroupMemberVO groupMemberVO, Integer identityType) {
        List<GroupMember> groupMembers = memberMap.get(identityType);
        GroupMember groupMember = groupMembers.get(0);
        GroupMemberInfoVO ownerInfo = new GroupMemberInfoVO();
        BeanUtils.copyProperties(groupMember,ownerInfo);
        ownerInfo.setUserId(UserUtil.getEmUserId(groupMember.getUserId(), UserTypeEnum.getByValue(identityType)));
        ownerInfo.setUcUserId(groupMember.getUserId());
        return ownerInfo;
    }

    /**
     * 申请入群前的校验
     *
     * @param dto
     * @return {@link Integer}
     * @author lx
     * @date 2021/11/3 20:47
     */
    private Integer checkBeforeApply(GroupOperateRecordDTO dto) {
        String groupId = dto.getGroupId();
        Long createdBy = dto.getCreatedBy();
        //查询当前人的所有申请记录
        Wrapper<ImGroupOperateRecord> recordQueryWrapper = Wrappers.<ImGroupOperateRecord>lambdaQuery()
                .eq(ImGroupOperateRecord::getCreatedBy, createdBy)
                .eq(ImGroupOperateRecord::getEventType, Constant.GROUP_EVENT_TYPE.APPLY);
        List<ImGroupOperateRecord> records = iImGroupOperateRecordService.list(recordQueryWrapper);
        if (CollectionUtils.isEmpty(records)) {
            log.info("入群申请前的校验通过，当前人用户中心id：{}，用户姓名：{}，用户类型：{}",dto.getCreatedUserId(),dto.getCreatedUsername(),dto.getCreatedUserType());
            return 0;
        }
        List<Long> operateRecordIds = records.stream().map(ImGroupOperateRecord::getId).collect(Collectors.toList());
        // 查询申请记录的【待处理】通知
        Wrapper<ImGroupNotice> noticeQueryWrapper = Wrappers.<ImGroupNotice>lambdaQuery()
                .in(ImGroupNotice::getOperateRecordId, operateRecordIds)
                .eq(ImGroupNotice::getNoticeStatus, Constant.GROUP_NOTICE_STATUS.TO_BE_HANDLED);
        List<ImGroupNotice> notices = iImGroupNoticeService.list(noticeQueryWrapper);
        if (CollectionUtils.isEmpty(notices)) {
            log.info("入群申请前的校验通过，当前人用户中心id：{}，用户姓名：{}，用户类型：{}",dto.getCreatedUserId(),dto.getCreatedUsername(),dto.getCreatedUserType());
            return 0;
        }
        Map<String, List<ImGroupNotice>> longListMap = notices.stream().collect(Collectors.groupingBy(ImGroupNotice::getGroupId));
        int size = longListMap.size();
        if (size == 1) {
            List<ImGroupNotice> groupNotices = longListMap.get(groupId);
            if (!CollectionUtils.isEmpty(groupNotices)) {
                // 说明已有该群的申请入群记录，更新创建时间，使这些数据排序靠前
                List<Long> ids = groupNotices.stream().map(ImGroupNotice::getId).collect(Collectors.toList());
                Wrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate().set(ImGroupNotice::getCreatedAt, new Date())
                        .in(ImGroupNotice::getId, ids);
                iImGroupNoticeService.update(updateWrapper);
                log.warn("入群申请前的校验未通过，已有该群的申请入群记录。当前人用户中心id：{}，用户姓名：{}，用户类型：{}",dto.getCreatedUserId(),dto.getCreatedUsername(),dto.getCreatedUserType());
                return 1;
            }else{
                if (UserTypeEnum.DOCTOR.getValue().equals(dto.getCreatedUserType())) {
                    // 说明该医生已有其他群的申请入群记录
                    log.warn("入群申请前的校验未通过，该医生已有其他群的申请入群记录。当前人用户中心id：{}，用户姓名：{}，用户类型：{}",dto.getCreatedUserId(),dto.getCreatedUsername(),dto.getCreatedUserType());
                    return 2;
                }
                // 医生只能申请加入一个群,医助没有限制
                return 0;
            }
        }else if (size > 1) {
            if (UserTypeEnum.DOCTOR.getValue().equals(dto.getCreatedUserType())) {
                //如果多条记录里有本次申请的群则更新创建时间，使这些数据排序靠前
                List<ImGroupNotice> groupNotices = longListMap.get(groupId);
                if (!CollectionUtils.isEmpty(groupNotices)) {
                    // 说明已有该群的申请入群记录，更新创建时间，使这些数据排序靠前
                    List<Long> ids = groupNotices.stream().map(ImGroupNotice::getId).collect(Collectors.toList());
                    Wrapper<ImGroupNotice> updateWrapper = Wrappers.<ImGroupNotice>lambdaUpdate().set(ImGroupNotice::getCreatedAt, new Date())
                            .in(ImGroupNotice::getId, ids);
                    iImGroupNoticeService.update(updateWrapper);
                    log.warn("入群申请前的校验未通过，已有该群的申请入群记录。当前人用户中心id：{}，用户姓名：{}，用户类型：{}",dto.getCreatedUserId(),dto.getCreatedUsername(),dto.getCreatedUserType());
                    return 1;
                }
                // 有多条待处理的申请不同群的入群记录
                log.error("入群申请前的校验未通过，有[{}]条待处理的申请入群记录，申请信息:{}", notices.size(), dto);
                return 3;
            }
            return 0;
        }
        return 0;
    }

    @Override
    public CommonResponse<PrivateChatGroupInfoVO> getPrivateChatGroupInfo(String groupId, Long patientId) {
        ImGroup imGroupInfo = imGroupMongoService.getPrivateGroupByGroupId(patientId, groupId);
        if (null == imGroupInfo) {
            return CommonResponse.fail(groupId + "私聊群不存在");
        }
        PrivateChatGroupInfoVO vo = new PrivateChatGroupInfoVO();
        vo.setGroupId(imGroupInfo.getGroupId());
        vo.setGroupBusinessId(imGroupInfo.getGroupBusinessId());
        vo.setOwner(imGroupInfo.getOwner());
        List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(imGroupInfo);
        vo.setDoctorAssistantInfos(vos);
        return CommonResponse.success(vo);
    }
    @Override
    public CommonResponse<PrivateChatGroupInfoVO> getPrivateGroupByGroupIdReal(String groupId) {
        ImGroup imGroupInfo = imGroupMongoService.getPrivateGroupByGroupIdReal(groupId);
        if (null == imGroupInfo) {
            return CommonResponse.fail(groupId + "私聊群不存在");
        }
        PrivateChatGroupInfoVO vo = new PrivateChatGroupInfoVO();
        vo.setGroupId(imGroupInfo.getGroupId());
        vo.setGroupBusinessId(imGroupInfo.getGroupBusinessId());
        vo.setOwner(imGroupInfo.getOwner());
        List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(imGroupInfo);
        vo.setDoctorAssistantInfos(vos);
        return CommonResponse.success(vo);
    }


    @Value("${health.im.private-group.remove-BD-time}")
    private Integer privateGroupRemoveLastMessagePlusDay;
    @Override
    public Integer privateGroupRemoveJob(Long param) {
        // BD 发送最后一条消息在此之前的
        Long limitTime;
        // 配置xxlJob参数方便测试
        if (param!=null){
            limitTime = param;
        }else {
            limitTime = LocalDateTime.now().plus(privateGroupRemoveLastMessagePlusDay, ChronoUnit.DAYS).toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
        }
        List<ImGroup> groupList = imGroupMongoService.getGroupByTypeAndCreateTime(Constant.GROUP_TYPE.PATIENT_TO_DA,new Date(limitTime));
        if (CollectionUtils.isEmpty(groupList)){
            XxlJobHelper.handleSuccess("未查询到私聊群 limitTime:"+limitTime);
            log.info("privateGroupRemoveJob 未查询到私聊群");
            return 0;
        }
        // 组装 BDid + groupId
        List<PrivateChatGroupBdDTO>  privateChatGroupBdDTOS = new ArrayList<>();
        Set<String> groupIdSet = new HashSet<>();
        for (ImGroup imGroup:groupList){
            PrivateChatGroupBdDTO privateChatGroupBdDTO = new PrivateChatGroupBdDTO();
            privateChatGroupBdDTO.setGroupId(imGroup.getGroupId());
            List<Long> bdIds = imGroup.getGroupMembers().stream().filter(i->i.getIdentityType() == Constant.IDENTITY_TYPE.BD
                    && !i.getDeleteFlag()).map(GroupMember::getUserId).collect(Collectors.toList());
            privateChatGroupBdDTO.setBdId(bdIds);
            privateChatGroupBdDTO.setGroupBusinessId(imGroup.getGroupBusinessId());
            List<Long> helperUcIds = imGroup.getGroupMembers().stream().filter(i->i.getIdentityType() == Constant.IDENTITY_TYPE.DH
                    && !i.getDeleteFlag()).map(GroupMember::getUserId).collect(Collectors.toList());
            privateChatGroupBdDTO.setHelperUcId(helperUcIds);
            privateChatGroupBdDTOS.add(privateChatGroupBdDTO);
            groupIdSet.add(imGroup.getGroupId());
        }
        // 根据 groupId 查询最后聊天记录在 limitTime 之后的记录
        List<ChatRecordCountDTO> chatRecords = chatRecordMongoService.listGroupByToGeTimestamp(groupIdSet, limitTime);
        if (!CollectionUtils.isEmpty(chatRecords)){
            Set<String> notNeedGroup = chatRecords.stream().map(ChatRecordCountDTO::get_id).collect(Collectors.toSet());
            // 过滤出 需要移除群
            privateChatGroupBdDTOS =  privateChatGroupBdDTOS.stream().filter(i->!notNeedGroup.contains(i.getGroupId())).collect(Collectors.toList());
        }

        Map<String, List<PrivateChatGroupBdDTO>> statisticsMap = initializeStatisticsMap();

        // 同步mongo
        for (PrivateChatGroupBdDTO dto : privateChatGroupBdDTOS){
            try {
                removeMemberFromGroup(dto, UserTypeEnum.ASSISTANT, statisticsMap);
                removeMemberFromGroup(dto, UserTypeEnum.DOCTOR_HELPER, statisticsMap);
            } catch (Exception e){
                log.error("remove member error PrivateChatGroupBdDTO:{} Exception:{}",dto,e.getMessage());
            }
        }

        QiWeiMessageUtil.send(Lists.newArrayList(statisticsMap.get(CommonConstant.BD_ERROR).size() > 0 ? "@all" : StringUtils.EMPTY),
                String.format("limitTime:%s \n 清除私聊群BD失败%s \n 清除私聊群成功BD数量%s", limitTime,JSONUtil.parseArray(statisticsMap.get(CommonConstant.BD_ERROR)), statisticsMap.get(CommonConstant.BD_SUCCESS).size()));
        QiWeiMessageUtil.send(Lists.newArrayList(statisticsMap.get(CommonConstant.DH_ERROR).size() > 0 ? "@all" : StringUtils.EMPTY),
                String.format("limitTime:%s \n 清除私聊群辅助账号失败%s \n 清除私聊群成功辅助账号数量%s", limitTime,JSONUtil.parseArray(statisticsMap.get(CommonConstant.DH_ERROR)), statisticsMap.get(CommonConstant.DH_SUCCESS).size()));
        XxlJobHelper.handleSuccess(String.format("limitTime:%s \n 清除私聊群BD失败%s \n 清除私聊群成功BD%s", limitTime,JSONUtil.parseArray(statisticsMap.get(CommonConstant.BD_ERROR)), JSONUtil.parseArray(statisticsMap.get(CommonConstant.BD_SUCCESS))));
        return statisticsMap.get(CommonConstant.BD_SUCCESS).size() + statisticsMap.get(CommonConstant.DH_SUCCESS).size();
    }

    private Map<String, List<PrivateChatGroupBdDTO>> initializeStatisticsMap() {
        return new HashMap<String, List<PrivateChatGroupBdDTO>>() {{
            put(CommonConstant.BD_SUCCESS, CollectionUtil.newArrayList());
            put(CommonConstant.BD_ERROR, CollectionUtil.newArrayList());
            put(CommonConstant.DH_SUCCESS, CollectionUtil.newArrayList());
            put(CommonConstant.DH_ERROR, CollectionUtil.newArrayList());
        }};
    }

    private void removeMemberFromGroup(PrivateChatGroupBdDTO dto, UserTypeEnum userType, Map<String, List<PrivateChatGroupBdDTO>> removeStatistics) {
        String successKey = (userType.equals(UserTypeEnum.ASSISTANT)) ? CommonConstant.BD_SUCCESS : CommonConstant.DH_SUCCESS;
        String errorKey = (userType.equals(UserTypeEnum.ASSISTANT)) ? CommonConstant.BD_ERROR : CommonConstant.DH_ERROR;
        List<Long> userIdList = userType.equals(UserTypeEnum.ASSISTANT) ? dto.getBdId() : dto.getHelperUcId();
        for (Long ucUserId : userIdList) {
            CommonResponse<Void> voidCommonResponse = groupService.removeGroupMember(dto.getGroupId(), ucUserId, userType);
            String statisticsKey = voidCommonResponse.isSuccess() ? successKey : errorKey;
            removeStatistics.computeIfAbsent(statisticsKey, k -> CollectionUtil.newArrayList()).add(dto);
        }
    }

    @Override
    public PrivateGroupMemberInfoVO getGroupInfo(String groupId) {
        ImGroup imGroup = imGroupMongoService.getGroupInfo( groupId);
        if (imGroup == null){
            return null;
        }else {
            // 拷贝所有参数
            PrivateGroupMemberInfoVO privateGroupMemberInfoVO = new PrivateGroupMemberInfoVO();
            BeanUtils.copyProperties(imGroup,privateGroupMemberInfoVO);

            // 赋值群主信息
            GroupMemberInfoVO ownerInfoVo = new GroupMemberInfoVO();
            if (imGroup.getOwner()!=null){
                BeanUtils.copyProperties(imGroup.getOwnerInfo(),ownerInfoVo);
                ownerInfoVo.setUserId(imGroup.getOwnerInfo().getUserId().toString());
                setEmUserId(ownerInfoVo);
            }
            privateGroupMemberInfoVO.setOwnerInfo(ownerInfoVo);

            // 赋值群成员信息
            List<GroupMemberInfoVO> groupMembers = new ArrayList<>();
            if (!CollectionUtils.isEmpty(imGroup.getGroupMembers())){
                for (GroupMember groupMember : imGroup.getGroupMembers()){
                    GroupMemberInfoVO  groupMemberInfoVO = new GroupMemberInfoVO();
                    BeanUtils.copyProperties(groupMember,groupMemberInfoVO);
                    groupMemberInfoVO.setUserId(groupMember.getUserId().toString());
                    setEmUserId(groupMemberInfoVO);
                    groupMembers.add(groupMemberInfoVO);
                }
            }
            privateGroupMemberInfoVO.setGroupMembers(groupMembers);

            return privateGroupMemberInfoVO;
        }
    }

    @Override
    public CommonResponse<GroupInfoVO> getChatGroupType(String groupId) {
        ImGroup imGroup = imGroupMongoService.getGroupInfo(groupId);
        if (imGroup == null) {
            return null;
        } else {
            // 拷贝所有参数
            GroupInfoVO groupInfoVO = new GroupInfoVO();
            BeanUtils.copyProperties(imGroup, groupInfoVO);
            return CommonResponse.success(groupInfoVO);
        }
    }

    @Override
    public CommonResponse<AllGroupMemberVO> getAllGroupMembers(String groupId) {
        // 查询群成员及群主基本信息
        ImGroup info = imGroupMongoService.getGroupInfo(groupId);
        List<GroupMember> memberInfos = info.getGroupMembers();
        memberInfos.add(info.getOwnerInfo());
        List<GroupMemberInfoVO> vos = BeanMapper.mapList(memberInfos, GroupMember.class, GroupMemberInfoVO.class);

        // 设置emUserId
        vos.forEach(i-> {
            Long ucUserId = Long.valueOf(i.getUserId());
            String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(i.getIdentityType()));
            i.setUcUserId(ucUserId);
            i.setUserId(emUserId);
        });

        AllGroupMemberVO vo = new AllGroupMemberVO();
        vo.setAllMemberInfos(vos);
        if (info.getGroupType() == CommonConstant.GROUP_DOCTOR_PATIENT) {
            vo.setUcPatientId(Long.valueOf(info.getGroupBusinessId()));
            vo.setUcDoctorId(info.getOwner());
        } else if (info.getGroupType() == CommonConstant.GROUP_PATIENT_DA) {
            vo.setUcPatientId(info.getOwner());
            vo.setUcDoctorId(Long.valueOf(info.getGroupBusinessId()));
        } else if (ObjectUtil.equals(info.getGroupType(), Constant.GROUP_TYPE.DOCTOR_TO_DA)) {
            vo.setUcDoctorId(info.getOwner());
        }
        return CommonResponse.success(vo);
    }

    @Override
    public List<MassGroupNewDTO> batchGetPrivateGroupByOwnerId(List<Long> ucUserIds) {
        Ensure.that(ucUserIds).isNotEmpty().orThrowParameterException("查询私聊信息，群主ID集合不能为空");
        return imGroupMongoService.batchGetPrivateGroupByOwnerId(ucUserIds);
    }

    @Override
    public List<MassGroupNewDTO> batchGetPrivateGroupByBusinessId(Long ucDoctorId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowParameterException("医生用户中心ID不能为空");
        return imGroupMongoService.batchGetPrivateGroupByBusinessId(ucDoctorId);
    }

    @Override
    public CommonResponse<List<GroupIdsVO>> getPatientInfoByGroupList(List<String> groupIdList) {
        if (CollectionUtils.isEmpty(groupIdList)) {
            return CommonResponse.success(new ArrayList<>());
        }
        List<ImGroup> groupByGroupIdList = imGroupMongoService.getGroupInfos(groupIdList, null);
        log.info("群Id集合查询结果：" + groupByGroupIdList);
        //转化为GroupIdsVOList
        List<GroupIdsVO> groupIdsVOList = new ArrayList<>();
        for (ImGroup imgroup: groupByGroupIdList) {
            if (imgroup.getGroupType() == 0) {
                GroupIdsVO groupIdsVO = new GroupIdsVO();
                groupIdsVO.setGroupId(imgroup.getGroupId());
                groupIdsVO.setUcPatientId(Long.parseLong(imgroup.getGroupBusinessId()))
                        .setUcDoctorId(imgroup.getOwner());
                groupIdsVOList.add(groupIdsVO);
            } else if (imgroup.getGroupType() == 2) {
                GroupIdsVO groupIdsVO = new GroupIdsVO();
                groupIdsVO.setGroupId(imgroup.getGroupId());
                groupIdsVO.setUcPatientId(imgroup.getOwner())
                        .setUcDoctorId(Long.parseLong(imgroup.getGroupBusinessId()));
                groupIdsVOList.add(groupIdsVO);
            }
        }
        return CommonResponse.success(groupIdsVOList);
    }

    @Override
    public MassGroupNewDTO getPrivateGroupByOwnerId(Long ucPatientId, Long ucDoctorId) {
        Ensure.that(ucPatientId).isNotNull().orThrowParameterException("患者用户中心ID不能为空");
        Ensure.that(ucDoctorId).isNotNull().orThrowParameterException("医生用户中心ID不能为空");
        List<MassGroupNewDTO> list = imGroupMongoService.getPrivateGroupByOwnerId(ucPatientId, ucDoctorId);
        if (list.isEmpty()) {
            return new MassGroupNewDTO();
        } else {
            return list.get(0);
        }
    }

    public CommonResponse<List<WorkOrderGroupInfoDTO>> getWorkOrderGroupInfoByUcUserIds(List<BatchQueryGroupDTO> queryGroupDTOS) {
        if (CollectionUtils.isEmpty(queryGroupDTOS)) {
            return CommonResponse.success(new ArrayList<>());
        }
        long begin = System.currentTimeMillis();
        log.info("根据医患用户中心id获取群聊信息 优化后版本，enableAsync={}, asyncBatchSize={}, queryGroupDTOS.size={}", enableAsync, asyncBatchSize, queryGroupDTOS.size());
        if (!enableAsync || queryGroupDTOS.size() <= asyncBatchSize) {
            // 原逻辑
            return processGroupInfo(queryGroupDTOS);
        }

        // 多线程处理
        List<List<BatchQueryGroupDTO>> partitioned = partitionList(queryGroupDTOS, asyncBatchSize);
        List<CompletableFuture<CommonResponse<List<WorkOrderGroupInfoDTO>>>> futures = new ArrayList<>();

        for (List<BatchQueryGroupDTO> batch : partitioned) {
            CompletableFuture<CommonResponse<List<WorkOrderGroupInfoDTO>>> future = CompletableFuture
                    .supplyAsync(() -> processGroupInfo(batch));
            futures.add(future);
        }

        // 等待所有任务完成
        List<WorkOrderGroupInfoDTO> allResults = futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .flatMap(f -> f.getData().stream())
                .collect(Collectors.toList());

        log.info("根据医患用户中心id获取群聊信息，耗时：{}ms, queryGroupDTOS.size={}", (System.currentTimeMillis() - begin), queryGroupDTOS.size());
        return CommonResponse.success(allResults);
    }

    private CommonResponse<List<WorkOrderGroupInfoDTO>> processGroupInfo(List<BatchQueryGroupDTO> queryGroupDTOS) {
        List<WorkOrderGroupInfoDTO> workOrderGroupInfoList = new ArrayList<>();
        Set<String> groupIds = new HashSet<>();
        queryGroupDTOS.forEach(queryGroupDTO -> {
            List<ImGroup> groups = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
            if (!CollectionUtils.isEmpty(groups)) {
                groupIds.addAll(groups.stream().map(ImGroup::getGroupId).collect(Collectors.toSet()));
                WorkOrderGroupInfoDTO workOrderGroupInfo = new WorkOrderGroupInfoDTO();
                workOrderGroupInfo.setGroupType(queryGroupDTO.getGroupType());
                workOrderGroupInfo.setUcPatientId(queryGroupDTO.getUcPatientId());
                workOrderGroupInfo.setUcDoctorId(queryGroupDTO.getUcDoctorId());
                WorkOrderGroupInfoVO vo = new WorkOrderGroupInfoVO();
                for (ImGroup group : groups) {
                    if (Objects.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), group.getGroupType())) {
                        if (StringUtils.isEmpty(workOrderGroupInfo.getGroupId())) {
                            workOrderGroupInfo.setGroupId(group.getGroupId());
                        }
                    } else if (Objects.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), group.getGroupType())) {
                        workOrderGroupInfo.setAssistantPatientGroupId(group.getGroupId());
                    } else if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), group.getGroupType())) {
                        workOrderGroupInfo.setGuideConsultGroupId(group.getGroupId());
                    } else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), group.getGroupType())) {
                        workOrderGroupInfo.setDoctorDaGroupId(group.getGroupId());
                    }
                    workOrderGroupInfo.setGroupName(group.getGroupName());
                    setGroupMemberInfo(vo, group);
                }
                workOrderGroupInfo.setDoctorInfo(vo.getDoctorInfo());
                workOrderGroupInfo.setPatientInfo(vo.getPatientInfo());
                workOrderGroupInfo.setDoctorAssistantInfos(vo.getDoctorAssistantInfos());
                workOrderGroupInfo.setAssistantInfos(vo.getAssistantInfos());
                workOrderGroupInfo.setDoctorHelperInfos(vo.getDoctorHelperInfos());
                workOrderGroupInfoList.add(workOrderGroupInfo);
            }
        });

        List<ChatRecord> chatRecords = buildChatRecordList(groupIds);

        List<ChatRecordDTO> chatRecordDTOS = chatRecordTurnDTO(chatRecords);
        Map<String, ChatRecordDTO> chatRecordMap = chatRecordDTOS.stream().collect(Collectors.toMap(ChatRecordDTO::getTo, c -> c));
        workOrderGroupInfoList.forEach(groupInfo -> {
            ChatRecordDTO dto = null;
            if (CommonConstant.GROUP_DOCTOR_PATIENT == groupInfo.getGroupType()) {
                dto = chatRecordMap.get(groupInfo.getGroupId());
            } else if (CommonConstant.GROUP_PATIENT_DA == groupInfo.getGroupType()) {
                dto = chatRecordMap.get(groupInfo.getAssistantPatientGroupId());
            } else if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupInfo.getGroupType())) {
                dto = chatRecordMap.get(groupInfo.getGuideConsultGroupId());
            } else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), groupInfo.getGroupType())) {
                dto = chatRecordMap.get(groupInfo.getDoctorDaGroupId());
            }
            if (null != dto) {
                groupInfo.setChatRecordDTO(dto);
            }
        });
        return CommonResponse.success(workOrderGroupInfoList);
    }

    private static <T> List<List<T>> partitionList(List<T> list, int batchSize) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            partitions.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return partitions;
    }

    public static void main(String[] args) {
        List<Integer> testList = new ArrayList<>();
        for (int i = 1; i <= 23; i++) {
            testList.add(i);
        }

        int batchSize = 5;
        List<List<Integer>> result = partitionList(testList, batchSize);

        System.out.println("原始列表大小: " + testList.size());
        System.out.println("分组大小: " + batchSize);
        System.out.println("分组结果：");
        for (int i = 0; i < result.size(); i++) {
            System.out.println("第 " + (i + 1) + " 组: " + result.get(i));
        }
    }


    private List<ChatRecord> buildChatRecordList(Set<String> groupIds) {
        log.info("查询群组最新一条消息，参数为：{}，开始时间：{}", groupIds, System.currentTimeMillis());
        List<ChatRecord> chatRecords;
        if (Boolean.FALSE.equals(optimizationLastChatRecordSwitch)) {
            chatRecords = chatRecordMongoService.listLatestChatRecord(new ArrayList<>(groupIds));
            log.info("查询群组最新一条消息调用原接口，结束时间：{}", System.currentTimeMillis());
            return chatRecords;
        }
        // 2024-07-12 优化
        Long timestamp = LocalDate.now().minusMonths(optimizationLastChatRecordMinusMonth).atStartOfDay().atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        List<ChatRecord> recordList = chatRecordMongoService.getEveryGroupRecentChatRecord(new ArrayList<>(groupIds), null, null, timestamp);
        if (CollUtil.isNotEmpty(recordList)) {
            List<Long> recordMsgIdList = recordList.stream().map(ChatRecord::getMsgId).collect(Collectors.toList());
            chatRecords = chatRecordMongoService.listByMsgIds(recordMsgIdList);
            log.info("查询群组最新一条消息调用新接口，结束时间：{}", System.currentTimeMillis());
            return chatRecords;
        }
        return new ArrayList<>();
    }

    /**
     * 转DTO
     * @param chatRecords
     * @return {@link List< ChatRecordDTO>}
     */
    private List<ChatRecordDTO> chatRecordTurnDTO(List<ChatRecord> chatRecords){
        List<ChatRecordDTO> recordVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(chatRecords)) {
            return recordVOS;
        }
        for (ChatRecord record : chatRecords) {
            ChatRecordDTO vo = BeanMapper.map(record, ChatRecordDTO.class);
            Map<String, Object> map = record.getPayload().getBodies().get(0);
            vo.setMsgId(record.getMsgId())
                    .setChatType(record.getChat_type())
                    .setExt(record.getPayload().getExt())
                    .setBodies(map);
            // 处理自定义的消息   将"customExts"中的字段往外面提一层（因为种种原因导致）
            if (map.keySet().contains("customExts")) {
                Map<String, Object> exts = (Map<String, Object>) map.get("customExts");
                map.putAll(exts);
                map.remove("customExts");
            }
            recordVOS.add(vo);
        }
        recordVOS.sort(Comparator.comparing(ChatRecordDTO::getMsgId));
        return recordVOS;
    }

    @Override
    public CommonResponse<PatientGroupChatIdDTO> getPatientGroupIdByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId, Integer groupType) {
        PatientGroupChatIdDTO dto = new PatientGroupChatIdDTO();
        BatchQueryGroupDTO queryGroupDTO = new BatchQueryGroupDTO();
        queryGroupDTO.setUcDoctorId(ucDoctorId);
        queryGroupDTO.setUcPatientId(ucPatientId);
        queryGroupDTO.setGroupType(groupType);
        List<ImGroup> imGroups = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
        if(!CollectionUtils.isEmpty(imGroups)){
            imGroups.forEach(i -> {
                if(Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), i.getGroupType())){
                    dto.setGuideConsultGroupId(i.getGroupId());
                }else if(Objects.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), i.getGroupType())){
                    dto.setPrivateGroupId(i.getGroupId());
                }else if(Objects.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), i.getGroupType())){
                    if(StringUtils.isEmpty(dto.getGroupId())){
                        dto.setGroupId(i.getGroupId());
                    }
                }else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(),i.getGroupType())){
                    dto.setDoctorGroupId(i.getGroupId());
                }
            });
        }
        return CommonResponse.success(dto);
    }

    @Override
    public CommonResponse<Long> getUcDoctorIdByPrivateGroupId(String groupId) {
        Ensure.that(groupId).isNotNull().orThrowParameterException("群组ID不能为空");
        ImGroup imGroup = imGroupMongoService.getUcDoctorIdByPrivateGroupId(groupId);
        Long ucDoctorId = 0L;
        if (imGroup != null) {
            ucDoctorId = Long.valueOf(imGroup.getGroupBusinessId());
        }
        return CommonResponse.success(ucDoctorId);
    }

    @Override
    public GroupBaseInfoVO getGroupBaseInfoByGroupId(String groupId) {
        ImGroup imGroup = imGroupMongoService.getGroupByGroupId(groupId);
        if (imGroup == null) {
            return null;
        }
        GroupBaseInfoVO groupBaseInfoVO = new GroupBaseInfoVO();
        BeanUtils.copyProperties(imGroup, groupBaseInfoVO);
        return groupBaseInfoVO;
    }

    @Override
    public GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(Long owner, String groupBusinessId, Integer groupType) {
        ImGroup imGroup = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(owner, groupBusinessId, groupType);
        if (imGroup == null) {
            return null;
        }
        GroupBaseInfoVO groupBaseInfoVO = new GroupBaseInfoVO();
        BeanUtils.copyProperties(imGroup, groupBaseInfoVO);
        return groupBaseInfoVO;
    }

    @Override
    public CommonResponse<Void> isInGroup(Long ucUserId, Integer userType, String groupId) {
        ImGroup group = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        if (group == null) {
            return CommonResponse.fail("抱歉，该团队不存在");
        }
        if (Boolean.TRUE.equals(group.getDeleteFlag())) {
            return CommonResponse.fail("抱歉，该团队已解散");
        }
        // 群主是自己，则在群中
        if (Objects.equals(group.getOwner(), ucUserId)) {
            return CommonResponse.success();
        }
        // 群主是其他人，判断群成员中是否有自己
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (CollectionUtils.isEmpty(groupMembers)) {
            return CommonResponse.fail("抱歉，您已不在该团队中");
        }
        boolean present = groupMembers.stream()
                .anyMatch(groupMember -> Objects.equals(groupMember.getIdentityType(), userType)
                        && Objects.equals(groupMember.getUserId(), ucUserId)
                        && Boolean.FALSE.equals(groupMember.getDeleteFlag())
                );
        if (present) {
            return CommonResponse.success();
        }
        return CommonResponse.fail("抱歉，您已不在该团队中");
    }

    @Override
    public CommonResponse<List<GroupInfoVO>> getGroupInfosNewForDoctor(GroupInfoDTO dto, Long userId,Integer role) {
        if (dto == null || (StringUtils.isEmpty(dto.getGroupIds()) && !dto.isEmpty())) {
            log.info("/im/group/infosNewForDoctor getGroupInfosNewForDoctor userId={}, getGroupInfosNew groupIds is empty!!", userId);
            return CommonResponse.success(new ArrayList<>());
        }
        List<String> groupIds = new ArrayList<>();
        Map<String, SessionSnapshotInfo> groupIdToInfoMap = new HashMap<>();
        if (dto.isEmpty()) {
            // 参数为true时，从mongo获取会话快照信息  并且合并groupIds
            if (StringUtils.isNotEmpty(dto.getGroupIds())) {
                String[] split = dto.getGroupIds().split(CommonConstant.SEPARATOR);
                for (String s : split) {
                    groupIds.add(s);
                }
            }
            List<SessionSnapshotInfo> snapshotInfo = sessionSnapshotMongoService
                    .getSessionSnapshotInfo(dto.getIdentityType(), userId);
            log.info("/im/group/infosNewForDoctor 从上传的会话快照中获取,userId={}, identityType={}, sessionSnapshotInfo.size={}"
                    , userId, dto.getIdentityType(), snapshotInfo.size());
            if (!CollectionUtils.isEmpty(snapshotInfo)) {
                List<String> collect = snapshotInfo.stream().map(SessionSnapshotInfo::getGroupId).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(collect)) {
                    groupIds.addAll(collect);
                }
                groupIdToInfoMap = snapshotInfo.stream()
                        .collect(Collectors.toMap(SessionSnapshotInfo::getGroupId, i -> i));
            }

        } else {
            // 为false时 不用取快照信息
            groupIds = Arrays.asList(dto.getGroupIds().split(CommonConstant.SEPARATOR));
        }
        // 去重处理
        groupIds = groupIds.stream().distinct().collect(Collectors.toList());

        // 查询成员信息并转为VO
        List<ImGroup> vos = imGroupMongoService.getGroupInfos(groupIds, null);

        // 过滤掉该医生/BD 不在其中的群
        vos = vos.stream().filter(i -> {
            List<GroupMember> groupMembers = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(i.getGroupMembers())) {
                groupMembers.addAll(i.getGroupMembers());
            }
            groupMembers.add(i.getOwnerInfo());

            // 如果当前不是BD领导层，则需要判断该医生/BD是否在该群中，否者群成员不过滤直接返回
            if (ignoreUserIdCheck(userId, role, i)) {
                return true;
            } else {
                return groupMembers.stream().anyMatch(j -> userId.equals(j.getUserId())
                        && j.getIdentityType().equals(dto.getIdentityType())
                        && (j.getDeleteFlag() == null || !j.getDeleteFlag()));
            }
        }).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(vos)) {
            return CommonResponse.success(new ArrayList<>());
        }

        // 查询置顶状态
        CommonResponse<List<String>> topGroupList = groupSettingService.getUserTopGroupList(userId, dto.getIdentityType());
        boolean topFlag = !CollectionUtils.isEmpty(topGroupList.getData());

        // 查询免打扰状态
        CommonResponse<List<String>> noDisturbGroupList = groupSettingService.getUserNoDisturbGroupList(userId, dto.getIdentityType());
        boolean noDisturbFlag = !CollectionUtils.isEmpty(noDisturbGroupList.getData());

        // 查询医生名
        Set<Long> ucDoctorIds = vos.stream().filter(i -> Constant.GROUP_TYPE.PATIENT_TO_DA == i.getGroupType() && StringUtils.isNotEmpty(i.getGroupBusinessId())).map(imGroup -> Long.valueOf(imGroup.getGroupBusinessId())).collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = null;
        if (!CollectionUtils.isEmpty(ucDoctorIds)) {
            List<Doctor> doctorList = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                    .in(Doctor::getUcUserId, ucDoctorIds)
                    .select(Doctor::getAuthorizeStatus, Doctor::getId, Doctor::getUcUserId, Doctor::getName));
            doctorMap = doctorList.stream().collect(Collectors.toMap(Doctor::getUcUserId, t -> t));
        }
        List<GroupInfoVO> infos = new ArrayList<>();
        List<String> redisKeys = new ArrayList<>();
        Map<String, String> doctorTeamMap = getDoctorTeamMap(vos);

        Map<Long, List<Long>> ucIdMap = com.google.common.collect.Maps.newHashMap();

        for (ImGroup vo : vos) {
            GroupInfoVO info = new GroupInfoVO();
            infos.add(info);
            info.setGroupId(vo.getGroupId()).setOwner(vo.getOwner()).setCreateTime(vo.getCreateTime())
                    .setGroupType(vo.getGroupType()).setGroupName(vo.getGroupName())
                    .setGroupBusinessId(vo.getGroupBusinessId());
            // 设置群主头像信息
            info.setOwnerHeadUrl(vo.getOwnerInfo().getHeadUrl());
            info.setOwnerName(vo.getOwnerInfo().getUsername());

            // 处理置顶信息 和 免打扰设置 包含groupId 则为免打扰
            setGroupSettingInfo(topGroupList, topFlag, noDisturbGroupList, noDisturbFlag, info);

            if (info.getGroupType() == CommonConstant.GROUP_DOCTOR_PATIENT) {
                // 查询并返回患者相关信息
                setMembersInfo(vo, info);
                // 处理问诊聊天中是否有问诊状态    redis查询是否有问诊中的状态
                // setConsultInfo(info);
                // 优化为批量查询
                String consultKey = String.format(RedisKeyGenerator.genConsultKey(info.getOwner(),
                        Long.valueOf(info.getGroupBusinessId())));
                redisKeys.add(consultKey);
            }
            // 私聊群设置医生名
            if (Constant.GROUP_TYPE.PATIENT_TO_DA == vo.getGroupType() && StringUtils.isNotEmpty(vo.getGroupBusinessId()) && null != doctorMap) {
                Doctor doctor = doctorMap.get(Long.valueOf(vo.getGroupBusinessId()));
                info.setDoctorName(doctor != null ? doctor.getName() : "");
            }
            if (vo.getGroupType() == CommonConstant.GROUP_DOCTOR_PATIENT && StrUtil.isNotEmpty(info.getPatientUserId())) {
                List<Long> ucIdList = ucIdMap.getOrDefault(vo.getOwner(), Lists.newArrayList());
                ucIdList.add(UserUtil.getUcUserIdByEmUserId(info.getPatientUserId()));
                ucIdMap.put(vo.getOwner(), ucIdList);
            }
            if (vo.getGroupType() == CommonConstant.GROUP_DOCTOR_TEAM) {
                info.setPatientHeadUrl(doctorTeamMap.get(vo.getGroupId()));
            }
            // 设置快照信息 不管是否为空都返回
            SessionSnapshotInfo sessionSnapshotInfo = groupIdToInfoMap.get(info.getGroupId());
            if (sessionSnapshotInfo != null) {
                info.setUnreadNum(sessionSnapshotInfo.getUnreadNum());
                info.setSimpleLatestChatRecord(sessionSnapshotInfo.getSimpleLatestChatRecord());
                info.setLatestMessageTimestamp(sessionSnapshotInfo.getLatestMessageTimestamp());
            }

        }
        // 获取群聊中的医患Id，查询处方订单等信息
        queryAndBuildRecommendInfo(infos, userId, UserUtil.getRole());

        setConsultInfos(redisKeys, infos);

        infos = filterPatientConversation(infos, dto);
        if (CollectionUtil.isNotEmpty(infos)) {
            List<Long> patientUcUserIds = infos.stream().filter(s -> StrUtil.isNotEmpty(s.getPatientUserId())).map(s -> UserUtil.getUcUserIdByEmUserId(s.getPatientUserId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(patientUcUserIds)) {
                Map<Long, Patient> patientMap = patientMapper.selectList(new LambdaQueryWrapper<Patient>().in(Patient::getUcUserId, patientUcUserIds)).stream()
                        .collect(Collectors.toMap(Patient::getUcUserId, dp -> dp, (v1, v2) -> v1));

                Map<Long, DrPatientRemarkname> drPatientRemarknameMap = patientMapper.getPatientRemarkname(userId, patientUcUserIds)
                        .stream().collect(Collectors.toMap(DrPatientRemarkname::getUcPatientId, do1 -> do1, (v1, v2) -> v1));

                for (GroupInfoVO info : infos) {
                    if (StrUtil.isEmpty(info.getPatientUserId())) {
                        continue;
                    }
                    Patient patient = patientMap.get(UserUtil.getUcUserIdByEmUserId(info.getPatientUserId()));
                    if (Objects.nonNull(patient)) {
                        info.setPatientAge(patient.getAge());
                        info.setPatientGender(patient.getGender());
                        info.setPatientRemark(Objects.nonNull(drPatientRemarknameMap.get(patient.getUcUserId())) ? drPatientRemarknameMap.get(patient.getUcUserId()).getRemarkName() : null);
                    }
                }
            }
            //医患项目标签
            if (CollUtil.isNotEmpty(ucIdMap)) {
                Map<Long, Map<Long, UserJoinProjectInfoVO>> doctorPatientProjectLabelInfoMap = userRemoteApiPlus.getDoctorPatientProjectLabelInfo(ucIdMap);
                for (GroupInfoVO info : infos) {
                    if (info.getGroupType() == CommonConstant.GROUP_DOCTOR_PATIENT && StrUtil.isNotEmpty(info.getPatientUserId())) {
                        Map<Long, UserJoinProjectInfoVO> userJoinProjectInfoVOMap = doctorPatientProjectLabelInfoMap.get(info.getOwner());
                        if (CollUtil.isNotEmpty(userJoinProjectInfoVOMap) && StrUtil.isNotEmpty(info.getPatientUserId())) {
                            info.setDoctorPatientProjectLabelInfoList(Optional.ofNullable(userJoinProjectInfoVOMap.get(UserUtil.getUcUserIdByEmUserId(info.getPatientUserId()))).map(UserJoinProjectInfoVO::getProjectInfoVOList).orElse(null));
                        }
                    }
                }
            }
        }
        //医生团队马甲标签
        doHandleVest(infos);
        if (conversationNumConfig.checkConversationNumVersion()) {
            //排序，返回配置数量(排序规则医生私聊群>置顶群>其他群)
            List<GroupInfoVO> groupInfoVOS = sortDoctorConversationGroups(infos, userId, groupIds);
            return CommonResponse.success(groupInfoVOS);
        }
        return CommonResponse.success(infos);
    }

    private void queryAndBuildRecommendInfo(List<GroupInfoVO> infos, Long ucUserId, Integer role) {
        if (CollUtil.isEmpty(infos) || ObjectUtil.notEqual(AccountTypeEnum.DOCTOR.getValue(), role)) {
            return;
        }
        // 1.获取患者Id
        Set<Long> ucPatientIds = infos.stream().filter(info -> Objects.equals(info.getGroupType(), CommonConstant.GROUP_DOCTOR_PATIENT))
                .map(info -> Long.valueOf(info.getGroupBusinessId())).collect(Collectors.toSet());
        // 2.查询处方接口
        ListRecommendByParamDTO listRecommendByParamDTO = ListRecommendByParamDTO.builder()
                .ucDoctorIds(Sets.newHashSet(ucUserId))
                .ucPatientIds(ucPatientIds)
                .queryType(10)
                .createAtStart(DateUtils.dateToStr(LocalDateTime.now().minusDays(3), DateUtils.YY_MM_DD_HH_MM_SS))
                .build();
        List<QueryEffectiveRecommendVO> queryEffectiveRecommendVOList = recommendFeignPlus.queryRecommendByIds(listRecommendByParamDTO);
        if (CollUtil.isEmpty(queryEffectiveRecommendVOList)) {
            return;
        }
        // 3.按用户分组，筛选出未购处方和已购处方，组装返回值
        Map<Long, RecommendCureListVO> ucPatientIdRecommendCureListVOMap = com.google.common.collect.Maps.newHashMapWithExpectedSize(ucPatientIds.size());
        Map<Long, List<QueryEffectiveRecommendVO>> ucPatientIdRecommendVoListMap = queryEffectiveRecommendVOList.stream().collect(Collectors.groupingBy(QueryEffectiveRecommendVO::getUcPatientId));
        List<String> payRecommendSnList = Lists.newArrayListWithCapacity(ucPatientIds.size());

        ucPatientIdRecommendVoListMap.forEach((ucPatientId, recommendVoList) -> {
            // 优先展示未购处方标签
            List<String> noPayRecommendSnList = recommendVoList.stream().filter(medicationRecomVO -> ObjectUtil.notEqual(medicationRecomVO.getStatus(), PrescriptionStatusEnum.ALL_BUY.getCode()))
                    .map(QueryEffectiveRecommendVO::getParentSn)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(noPayRecommendSnList)) {
                RecommendCureListVO recommendCureListVO = RecommendCureListVO.builder()
                        .labelType(RecommendCureListVO.LABEL_TYPE_NOT_BUY)
                        .recommendParentSnList(noPayRecommendSnList)
                        .build();
                ucPatientIdRecommendCureListVOMap.put(ucPatientId, recommendCureListVO);
            } else {
                List<String> collect = recommendVoList.stream().filter(medicationRecomVO -> ObjectUtil.equal(medicationRecomVO.getStatus(), PrescriptionStatusEnum.ALL_BUY.getCode()))
                        .map(QueryEffectiveRecommendVO::getParentSn)
                        .distinct()
                        .collect(Collectors.toList());
                payRecommendSnList.addAll(collect);
            }
        });
        if (CollectionUtil.isNotEmpty(payRecommendSnList)) {
            // 4.查询已购处方并设值
            Map<Long, OrderPrescriptionInstanceVO> ucPatientIdLastBuyOrderInfoListMap = orderFeignPlus.listLastBuyOrderByInstanceSnsToMap(payRecommendSnList);
            ucPatientIdLastBuyOrderInfoListMap.forEach((ucPatientId, orderPrescriptionInstanceVO) -> {
                if (ucPatientIdRecommendCureListVOMap.containsKey(ucPatientId)) {
                    return;
                }
                RecommendCureListVO recommendCureListVO = RecommendCureListVO.builder()
                        .labelType(RecommendCureListVO.LABEL_TYPE_BUY)
                        .lastBuyRecommendTime(orderPrescriptionInstanceVO.getPaymentTime())
                        .recommendParentSnList(Lists.newArrayList(orderPrescriptionInstanceVO.getInstanceSn()))
                        .build();
                ucPatientIdRecommendCureListVOMap.put(ucPatientId, recommendCureListVO);
            });
        }

        infos.forEach(groupInfoVO -> {
            if (ObjectUtil.notEqual(groupInfoVO.getGroupType(), CommonConstant.GROUP_DOCTOR_PATIENT)) {
                return;
            }
            Long ucPatientId = Long.valueOf(groupInfoVO.getGroupBusinessId());
            if (!ucPatientIdRecommendCureListVOMap.containsKey(ucPatientId)) {
                return;
            }
            groupInfoVO.setRecommendLabelInfo(ucPatientIdRecommendCureListVOMap.get(ucPatientId));
        });
    }

    /**
     * 医生工作台待回复会话列表
     *
     * @param groupInfoDTO
     * @param userId
     * @return
     */
    public CommonResponse<List<WaitForReplyInfoVO>> getWaitForReplyList(GroupInfoDTO groupInfoDTO, Long userId) {
        log.info("start invoke getWaitForReplyList,groupInfoDTO:{},userId:{}", JSON.toJSONString(groupInfoDTO), userId);
        List<WaitForReplyInfoVO> waitForReplyDetailInfoList = Lists.newArrayList();
        List<BacklogVO> backlogVOList = doctorAssistantRemotePlus.doctorBacklogList(BacklogConstant.BACKLOG_STATUS_TODO, UserUtil.getUserId(), Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue(), BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue()));
        if (CollectionUtil.isNotEmpty(backlogVOList) && StrUtil.isNotEmpty(groupInfoDTO.getGroupIds())) {
            List<String> groupIds = Lists.newArrayList(groupInfoDTO.getGroupIds().split(CommonConstant.SEPARATOR));
            groupIds.addAll(backlogVOList.stream().map(BacklogVO::getRemark).collect(Collectors.toSet()));
            groupInfoDTO.setGroupIds(String.join(CommonConstant.SEPARATOR, groupIds));
        }
        //1.获取普通会话列表集合
        groupInfoDTO.setSearchType(1);
        List<GroupInfoVO> groupInfoVOList = this.getGroupInfosNewForDoctor(groupInfoDTO, userId, null).getData();
        //2.医生团队待接诊待办列表
        if (ObjectUtil.equals(groupInfoDTO.getFilterTab(), 0) || ObjectUtil.equals(groupInfoDTO.getFilterTab(), 1)) {
            if (ObjectUtil.equals(groupInfoDTO.getFilterTab(), 1)) {
                //过滤团队马甲
                groupInfoVOList = groupInfoVOList.stream().filter(s -> Objects.nonNull(s.getDoctorTeamVestResponse()) && Objects.nonNull(s.getDoctorTeamVestResponse().getDoctorTeamId())).collect(Collectors.toList());
            }
            List<BacklogVO> doctorTeamConsultbacklogVOS = doctorAssistantRemotePlus.doctorBacklogList(BacklogConstant.BACKLOG_STATUS_TODO, UserUtil.getUserId(),
                    Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_TEAM_CONSULT.getValue()));
            List<Long> filterPatientUserIdList = Lists.newArrayList();
            if (StringUtils.isNotBlank(groupInfoDTO.getPatientSearchKey()) && CollectionUtil.isNotEmpty(doctorTeamConsultbacklogVOS)) {
                //根据 key 过滤患者信息
                List<Long> patientUserIdList = doctorTeamConsultbacklogVOS.stream().map(BacklogVO::getBacklogToUserId).distinct().collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(patientUserIdList)) {
                    filterPatientUserIdList.addAll(patientMapper.filterUcIds(UserUtil.getUserId(), patientUserIdList, groupInfoDTO.getPatientSearchKey()));
                    doctorTeamConsultbacklogVOS = doctorTeamConsultbacklogVOS.stream().filter(s -> filterPatientUserIdList.contains(s.getBacklogToUserId())).collect(Collectors.toList());
                }
            }
            if (CollectionUtil.isNotEmpty(doctorTeamConsultbacklogVOS)) {
                List<DoctorTeamPatientInfoVO> doctorTeamPatientInfoVOS = userRemoteApiPlus.queryDoctorTeamPatientInfoByIds(doctorTeamConsultbacklogVOS.stream().map(BacklogVO::getBusinessId).distinct().collect(Collectors.toList()));
                Map<Long, DoctorTeamPatientInfoVO> doctorTeamPatientInfoVOMap = doctorTeamPatientInfoVOS.stream().collect(Collectors.toMap(DoctorTeamPatientInfoVO::getId, Function.identity()));
                Map<Long, ActivityManageInfoResponse> activityManageInfoResponseMap = userRemoteApiPlus.getProjectList(doctorTeamPatientInfoVOS.stream().map(DoctorTeamPatientInfoVO::getProjectId).distinct().collect(Collectors.toList()))
                        .stream().collect(Collectors.toMap(ActivityManageInfoResponse::getId, Function.identity()));
                List<Long> patientUcIdList = doctorTeamConsultbacklogVOS.stream().map(BacklogVO::getBacklogToUserId).collect(Collectors.toList());
                Map<Long, Patient> patientMap = patientMapper.selectList(new LambdaQueryWrapper<Patient>().in(Patient::getUcUserId, patientUcIdList)).stream()
                        .collect(Collectors.toMap(Patient::getUcUserId, Function.identity()));
                Map<Long, List<Long>> ucIdList = Maps.of(UserUtil.getUserId(),patientUcIdList);
                Map<Long, UserJoinProjectInfoVO> joinProjectInfoVOMap = userRemoteApiPlus.getDoctorPatientProjectLabelInfo(ucIdList).getOrDefault(UserUtil.getUserId(), com.google.common.collect.Maps.newHashMap());
                for (BacklogVO doctorTeamConsultbacklogVO : doctorTeamConsultbacklogVOS) {
                    Patient patient = patientMap.get(doctorTeamConsultbacklogVO.getBacklogToUserId());
                    if (Objects.isNull(patient)) {
                        continue;
                    }
                    DoctorTeamPatientInfoVO doctorTeamPatientInfoVO = doctorTeamPatientInfoVOMap.get(doctorTeamConsultbacklogVO.getBusinessId());
                    ActivityManageInfoResponse activityManageInfoResponse = activityManageInfoResponseMap.get(doctorTeamPatientInfoVO.getProjectId());
                    UserJoinProjectInfoVO userJoinProjectInfoVO = joinProjectInfoVOMap.get(doctorTeamConsultbacklogVO.getBacklogToUserId());
                    WaitForReplyInfoVO.DoctorReplyConsultInfo doctorReplyConsultInfo = WaitForReplyInfoVO.DoctorReplyConsultInfo.builder()
                            .backlogId(doctorTeamConsultbacklogVO.getBacklogId())
                            .backlogContnet(doctorTeamConsultbacklogVO.getBacklogContent())
                            .patientName(StrUtil.isNotBlank(patient.getName()) ? patient.getName() : patient.getNickName())
                            .patientUcId(doctorTeamConsultbacklogVO.getBacklogToUserId())
                            .patientAge(patient.getAge())
                            .patientGender(patient.getGender())
                            .patientHeadUrl(patient.getHeadUrl())
                            .joinProjectName(activityManageInfoResponse.getProjectName())
                            .leftMilliseconds(getExpiredRemainSeconds(doctorTeamConsultbacklogVO.getExpiredTime()))
                            .createTime(doctorTeamConsultbacklogVO.getCreatedAt())
                            .doctorPatientProjectLabelInfoList(Optional.ofNullable(userJoinProjectInfoVO).map(UserJoinProjectInfoVO::getProjectInfoVOList).orElse(null))
                            .build();
                    waitForReplyDetailInfoList.add(WaitForReplyInfoVO.builder()
                            .conversationType(WaitForReplyInfoVO.CONVERSATION_TYPE_DOCTOR_TEAM)
                            .doctorReplyConsultInfo(doctorReplyConsultInfo)
                            .build());
                }
            }
        } else if (ObjectUtil.equals(groupInfoDTO.getFilterTab(), 2)) {
            //过滤团队马甲
            groupInfoVOList = groupInfoVOList.stream().filter(s -> Objects.isNull(s.getDoctorTeamVestResponse()) || Objects.isNull(s.getDoctorTeamVestResponse().getDoctorTeamId())).collect(Collectors.toList());
        }
        if (CollectionUtil.isNotEmpty(groupInfoVOList)) {
            for (GroupInfoVO groupInfoVO : groupInfoVOList) {
                waitForReplyDetailInfoList.add(WaitForReplyInfoVO.builder().groupInfoVO(groupInfoVO).build());
            }
        }
        //3.排序 按照创建时间倒序 + 团队优先于普通会话
        waitForReplyDetailInfoList = waitForReplyDetailInfoList.stream()
                .sorted(Comparator.comparing((WaitForReplyInfoVO vo) -> {
                    if (ObjectUtil.notEqual(vo.getConversationType(), WaitForReplyInfoVO.CONVERSATION_TYPE_DOCTOR_TEAM)) {
                        return Objects.nonNull(vo.getGroupInfoVO().getBacklogCreateTime()) ? vo.getGroupInfoVO().getBacklogCreateTime() : vo.getGroupInfoVO().getCreateTime();
                    } else {
                        return vo.getDoctorReplyConsultInfo().getCreateTime();
                    }
                }).reversed().thenComparing(vo -> {
                    return vo.getConversationType().equals(WaitForReplyInfoVO.CONVERSATION_TYPE_DOCTOR_TEAM) ? -1 : 1;
                }))
                .collect(Collectors.toList());
        log.info("end invoke getWaitForReplyList,waitForReplyDetailInfoList:{}", JSON.toJSONString(waitForReplyDetailInfoList));
        return CommonResponse.success(waitForReplyDetailInfoList);
    }

    /**
     * 根据过期时间返回剩余时间
     *
     * @param expiredTime 过期时间
     * @return 秒
     */
    public Long getExpiredRemainSeconds(Date expiredTime) {
        return (expiredTime.getTime() - new Date().getTime()) / 1000;
    }

    /**
     * 医生端问诊会话列表过滤
     *
     * @param infos
     * @param dto
     */
    private List<GroupInfoVO> filterPatientConversation(List<GroupInfoVO> infos, GroupInfoDTO dto) {
        if (CollectionUtil.isEmpty(infos) || !AccountTypeEnum.isDoctor(UserUtil.getRole())) {
            return infos;
        }
        List<Long> filterPatientUserIdList = Lists.newArrayList();
        if (StringUtils.isNotBlank(dto.getPatientSearchKey())) {
            //根据 key 过滤患者信息
            List<Long> patientUserIdList = infos.stream().filter(s -> StrUtil.isNotEmpty(s.getPatientUserId())).map(s -> UserUtil.getUcUserIdByEmUserId(s.getPatientUserId())).distinct().collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(patientUserIdList)) {
                filterPatientUserIdList.addAll(patientMapper.filterUcIds(UserUtil.getUserId(), patientUserIdList, dto.getPatientSearchKey()));
                infos = infos.stream().filter(s -> StrUtil.isNotEmpty(s.getPatientUserId()) && filterPatientUserIdList.contains(UserUtil.getUcUserIdByEmUserId(s.getPatientUserId()))).collect(Collectors.toList());
            } else {
                infos = Lists.newArrayList();
            }
        }
        if (Integer.valueOf(1).equals(dto.getSearchType()) && CollectionUtil.isNotEmpty(infos)) {
            //问诊中的群聊信息
            Set<GroupInfoVO> underConsultGroupInfoVOList = infos.stream().filter(s -> StrUtil.isNotEmpty(s.getConsultId()) && Objects.equals(s.getConsultStatus(), CommonConsultStatusEnum.CONSULTING.getValue().toString())).collect(Collectors.toSet());
            //1.获取当前医生 待接诊、接诊待回复 类型的待办信息 -> 获取问诊 ID
            List<BacklogVO> backlogVOList = doctorAssistantRemotePlus.doctorBacklogList(BacklogConstant.BACKLOG_STATUS_TODO, UserUtil.getUserId(), Lists.newArrayList(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue(), BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue()));
            if (CollectionUtil.isNotEmpty(backlogVOList)) {
                List<BacklogVO> doctorAcceptConsultbacklogVOS = backlogVOList.stream().filter(s -> s.getBusinessType().equals(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue())).collect(Collectors.toList());
                List<BacklogVO> underConsultationWaitForReplybacklogVOS = backlogVOList.stream().filter(s -> s.getBusinessType().equals(BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue())).collect(Collectors.toList());
                List<GroupInfoVO> groupInfoVOList = Lists.newArrayList(underConsultGroupInfoVOList);
                if (CollectionUtil.isNotEmpty(doctorAcceptConsultbacklogVOS)) {
                    Map<Long, BacklogVO> doctorAcceptConsultbacklogMap = doctorAcceptConsultbacklogVOS.stream().collect(Collectors.toMap(BacklogVO::getBusinessId, Function.identity()));
                    List<Long> consultIds = doctorAcceptConsultbacklogVOS.stream().map(BacklogVO::getBusinessId).collect(Collectors.toList());
                    List<GroupInfoVO> acceptConsultGroupInfoVOList = infos.stream().filter(s -> StrUtil.isNotEmpty(s.getConsultId()) && consultIds.contains(Long.valueOf(s.getConsultId()))).collect(Collectors.toList());
                    acceptConsultGroupInfoVOList.forEach(s -> s.setBacklogCreateTime(Optional.ofNullable(doctorAcceptConsultbacklogMap.get(Long.valueOf(s.getConsultId()))).map(BacklogVO::getCreatedAt).orElse(null)));
                    groupInfoVOList.addAll(acceptConsultGroupInfoVOList);
                }
                if (CollectionUtil.isNotEmpty(underConsultationWaitForReplybacklogVOS)) {
                    Map<String, BacklogVO> underConsultationWaitForReplybacklogMap = underConsultationWaitForReplybacklogVOS.stream().collect(Collectors.toMap(BacklogVO::getRemark, Function.identity()));
                    List<String> groupIds = underConsultationWaitForReplybacklogVOS.stream().map(BacklogVO::getRemark).collect(Collectors.toList());
                    List<GroupInfoVO> underConsultationWaitForReplyGroupInfoVOList = infos.stream().filter(s -> StrUtil.isNotEmpty(s.getGroupId()) && groupIds.contains(s.getGroupId())).collect(Collectors.toList());
                    underConsultationWaitForReplyGroupInfoVOList.forEach(s -> s.setBacklogCreateTime(Optional.ofNullable(underConsultationWaitForReplybacklogMap.get(s.getGroupId())).map(BacklogVO::getCreatedAt).orElse(null)));
                    groupInfoVOList.addAll(underConsultationWaitForReplyGroupInfoVOList);
                }
                //去重
                infos = Lists.newArrayList(groupInfoVOList.stream().collect(Collectors.toMap(GroupInfoVO::getGroupId, di -> di, (v1, v2) -> v2)).values());
                if (CollectionUtil.isNotEmpty(filterPatientUserIdList)) {
                    infos = infos.stream().filter(s -> filterPatientUserIdList.contains(UserUtil.getUcUserIdByEmUserId(s.getPatientUserId()))).collect(Collectors.toList());
                }
            } else {
                infos = Lists.newArrayList(underConsultGroupInfoVOList);
            }
        }
        return infos;
    }

    private Map<String, String> getDoctorTeamMap(List<ImGroup> vos){
        List<String> doctorTeamGroupIds = vos.stream()
                .filter(imGroup -> Objects.equals(imGroup.getGroupType(), Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR))
                .map(ImGroup::getGroupId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(doctorTeamGroupIds)) {
            return new HashMap<>();
        }
        List<DrTeam> teams = drTeamService.list(Wrappers.<DrTeam>lambdaQuery().in(DrTeam::getGroupId, doctorTeamGroupIds).select(DrTeam::getGroupId, DrTeam::getHeadImage));
        return teams.stream().collect(Collectors.toMap(DrTeam::getGroupId, DrTeam::getHeadImage));
    }
    @Override
    public GroupVO commonCreateGroup(CommonCreateGroupDTO commonCreateGroupDTO) {
        Long owner = commonCreateGroupDTO.getOwner();
        String groupBusinessId = commonCreateGroupDTO.getGroupBusinessId();
        Integer groupType = commonCreateGroupDTO.getGroupType();

        // 检查群主是否已经存在此类群
        ImGroup exitGroup = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(owner, groupBusinessId, groupType);
        if (exitGroup != null) {
            return GroupVO.builder().groupId(exitGroup.getGroupId()).build();
        }

        // 构建对象，创建群
        GroupMemberDTO ownerInfo = commonCreateGroupDTO.getOwnerInfo();
        if (ownerInfo != null) {
            ownerInfo.setGroupRole(Constant.GROUP_ROLE.OWNER);
        }
        commonCreateGroupDTO.setDeleteFlag(false);
        ImGroup imGroup = BeanMapper.map(commonCreateGroupDTO, ImGroup.class);
        createAndSave(commonCreateGroupDTO, imGroup);

        return GroupVO.builder().groupId(imGroup.getGroupId()).build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> forceRemove(String groupId) {
        // 1、将所有群成员T出，并逻辑删除（环信也删除）
        // 获取所有群成员信息
        ImGroup info = imGroupMongoService.getGroupInfo(groupId);
        if (info == null){
            log.error("查询群组失败 groupId:{}",groupId);
            return CommonResponse.success();
        }
        List<GroupMember> memberInfos = info.getGroupMembers();

        for (GroupMember groupMember:Optional.ofNullable(memberInfos).orElse(Collections.emptyList())){
            // mongo逻辑删除
            imGroupMongoService.removeGroupMember(groupId, groupMember.getUserId(), groupMember.getIdentityType());
            // 环信删除
            groupManager.removeGroupMember(groupId, Long.toString(groupMember.getUserId()), UserTypeEnum.getByValue(groupMember.getIdentityType()));
            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
        }

        // 2、owner加个负号确保无法搜查出来
        imGroupMongoService.updateOwner(info.getGroupId(),- info.getOwner());
        imGroupMongoService.updateGroupId(info.getGroupId(),"-"+info.getGroupId());
        return CommonResponse.success();
    }
    @Override
    public CommonResponse<List<GroupBaseInfoVO>> getPatientGroupByUcPatientIds(Set<Long> ucPatientIds) {
        List<GroupBaseInfoVO> groupBaseInfoVOS = new ArrayList<>();
        List<ImGroup> imGroups = imGroupMongoService.getPatientGroupByUcPatientIds(ucPatientIds);
        if(!CollectionUtils.isEmpty(imGroups)){
            imGroups.forEach(imGroup -> {
                GroupBaseInfoVO infoVO = new GroupBaseInfoVO();
                infoVO.setGroupId(imGroup.getGroupId());
                infoVO.setGroupType(imGroup.getGroupType());
                infoVO.setGroupBusinessId(imGroup.getGroupBusinessId());
                infoVO.setOwner(imGroup.getOwner());
                groupBaseInfoVOS.add(infoVO);
            });
        }
        return CommonResponse.success(groupBaseInfoVOS);
    }

    @Override
    public CommonResponse<Void> updateGroupMemberUserName(List<GroupMemberDTO> groupMemberDTOList) {
        for (GroupMemberDTO groupMemberDTO : groupMemberDTOList) {
            String groupId = groupMemberDTO.getGroupId();
            Long userId = groupMemberDTO.getUserId();
            String userName = groupMemberDTO.getUsername();
            Integer identityType = groupMemberDTO.getIdentityType();
            if(ObjectUtil.hasEmpty(groupId, userId, userName, identityType)){
                log.warn("修改群成员姓名异常,groupId:{},userName:{},role:{}",groupMemberDTO.getGroupId(), groupMemberDTO.getUsername(), groupMemberDTO.getIdentityType());
                continue;
            }
            imGroupMongoService.updateGroupMemberName(groupId, userId, userName, identityType);
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<DoctorDaGroupVO> joinAndGetDoctorDaGroup(DoctorDaGroupDTO dto) {
        log.info("调用IM获取医生私聊群param:{}", JSONUtil.toJsonStr(dto));
        GroupMemberDTO daInfo = dto.getDaInfo();
        // 控制同一用户同一操作不能同时进行
        String key = RedisKeyGenerator.genCreateDoctorDaGroupKey(dto.getDoctorOwnerInfo().getUserId(),
                Optional.ofNullable(daInfo).map(GroupMemberDTO::getUserId).orElse(0L),
                Optional.ofNullable(daInfo).map(GroupMemberDTO::getIdentityType).orElse(0));
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 20, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", key);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        try {
            Long ucDoctorId = dto.getDoctorOwnerInfo().getUserId();
            DoctorDaGroupVO vo = new DoctorDaGroupVO();
            // 查询是否已存在该医生和医助的群
            ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(ucDoctorId, String.valueOf(ucDoctorId), Constant.GROUP_TYPE.DOCTOR_TO_DA);
            if (group != null) {
                // 群聊已存在： 查询群成员是否包含该医助
                vo.setGroupId(group.getGroupId());
                List<GroupMember> groupMembers = group.getGroupMembers();
                if (ObjectUtil.isNotNull(daInfo)) {
                    daInfo.setGroupId(group.getGroupId());
                    if (!CollectionUtils.isEmpty(groupMembers)) {
                        boolean match = groupMembers.stream().anyMatch(i -> ObjectUtil.equals(i.getIdentityType(), daInfo.getIdentityType()) && i.getUserId().equals(daInfo.getUserId()) && (i.getDeleteFlag() == null || !i.getDeleteFlag()));
                        if (match) {
                            // 包含该医助 则直接返回
                            vo.setVoType(PatientDaGroupVO.TYPE_EXIST);
                        } else {
                            // 不包含则加入群组
                            this.addGroupMember(daInfo);
                            vo.setVoType(PatientDaGroupVO.TYPE_JOIN);
                        }
                    } else {
                        // 不包含则加入群组
                        this.addGroupMember(daInfo);
                        vo.setVoType(PatientDaGroupVO.TYPE_JOIN);
                    }
                }
            } else {
                // 群聊不存在 则直接创建医生和医助的群聊
                CommonResponse<CreateGroupVO> response = createDoctorDaGroup(dto);
                if (!response.isSuccess()) {
                    log.error("创建患者医助群组失败，code:{}, msg：{}", response.getCode(), response.getMsg());
                    return CommonResponse.fail("创建群组失败，请稍后再试");
                }
                vo.setVoType(PatientDaGroupVO.TYPE_CREATE).setGroupId(response.getData().getGroupId());
            }

            /**
             * 查询并返回群成员及群主基本信息
             */
            ImGroup imGroupInfo = imGroupMongoService.getPrivateGroupByGroupIdReal(vo.getGroupId());
            List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(imGroupInfo);
            vo.setDoctorInfo(vos.stream().filter(i -> i.getIdentityType().equals(GroupMemberContant.DOCTOR)).findFirst().get());

            // 设置医生助手信息
            List<GroupMemberInfoVO> daInfos = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
            vo.setDaInfos(daInfos);

            // 设置BD信息
            List<GroupMemberInfoVO> bdInfos = getDaGroupMemberInfoVOS(vos, GroupMemberContant.ASSISTANT);
            vo.setBdInfos(bdInfos);
            return CommonResponse.success(vo);
        } finally {
            redisTemplate.delete(key);
        }
    }

    @Override
    public CommonResponse<String> getDoctorDaGroupId(Long ucDoctorId) {
        String groupId = StrUtil.EMPTY;
        ImGroup imGroup = imGroupMongoService.getGroupByOwnerAndGroupType(ucDoctorId, Constant.GROUP_TYPE.DOCTOR_TO_DA);
        if (ObjectUtil.isNotNull(imGroup)) {
            groupId = imGroup.getGroupId();
        }
        return CommonResponse.success(groupId);
    }

    @Override
    public CommonResponse<DoctorDaGroupVO> getDoctorDaGroupInfoByUcDoctorId(Long ucDoctorId) {
        ImGroup imGroup = imGroupMongoService.getGroupByOwnerAndGroupType(ucDoctorId, Constant.GROUP_TYPE.DOCTOR_TO_DA);
        if (ObjectUtil.isNull(imGroup)) {
            return CommonResponse.success();
        }
        DoctorDaGroupVO vo = new DoctorDaGroupVO();
        vo.setGroupId(imGroup.getGroupId());
        vo.setGroupType(imGroup.getGroupType());
        List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(imGroup);
        GroupMemberInfoVO doctorInfo = vos.stream().filter(i -> i.getIdentityType()
                .equals(GroupMemberContant.DOCTOR)).findFirst().get();
        vo.setDoctorInfo(doctorInfo);
        vo.setDaInfos(getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT));
        vo.setBdInfos(getDaGroupMemberInfoVOS(vos, GroupMemberContant.ASSISTANT));
        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<Map<Long, String>> getBatchDoctorDaGroupId(List<Long> ucDoctorIds) {
        if (CollUtil.isEmpty(ucDoctorIds)) {
            return CommonResponse.success(MapUtil.empty());
        }
        Map<Long, String> result = MapUtil.newHashMap(ucDoctorIds.size());
        List<ImGroup> imGroups = imGroupMongoService.batchGetDoctorDaGroup(ucDoctorIds);
        if (CollUtil.isNotEmpty(imGroups)) {
            result = imGroups.stream().collect(Collectors.toMap(ImGroup::getOwner, ImGroup::getGroupId, (t1, t2) -> t2));
        }
        return CommonResponse.success(result);
    }

    @Override
    public CommonResponse<Map<Long, String>> batchGetDoctorDaGroupId(BatchDoctorDaGroupDTO dto) {
        log.info("批量获取医生私聊群param:{}", JSONUtil.toJsonStr(dto));
        List<GroupMemberDTO> ownerInfos = dto.getOwnerInfos();
        Map<Long, String> result = MapUtil.newHashMap(ownerInfos.size());

        // 准备医生的ucId以及群组信息
        List<Long> ucDoctorIds = ownerInfos.stream()
                .map(GroupMemberDTO::getUserId)
                .collect(Collectors.toList());
        Map<Long, GroupMemberDTO> ownerInfoMap = ownerInfos.stream().collect(Collectors.toMap(GroupMemberDTO::getUserId, g -> g, (k1, k2) -> k2));

        // 获取医生的现有 IM 群组
        List<ImGroup> imGroups = imGroupMongoService.batchGetDoctorDaGroup(ucDoctorIds);
        Map<Long, ImGroup> groupMap = imGroups.stream().collect(Collectors.toMap(ImGroup::getOwner, g -> g, (k1, k2) -> k2));

        //医助成员信息
        GroupMemberDTO daInfo = dto.getDaInfo();

        for (Long ucDoctorId : ucDoctorIds) {
            ImGroup imGroup = groupMap.get(ucDoctorId);
            GroupMemberDTO ownerDto = ownerInfoMap.get(ucDoctorId);
            // 如果医生没有群，则创建一个新的群组
            if (ObjectUtil.isNull(imGroup)) {
                result.put(ucDoctorId, createNewGroup(ucDoctorId, ownerDto, daInfo));
            } else {
                // 如果医生已经有群组，确保DA角色已添加到群组中
                log.info("存在群组,groupId:{},ucDoctorId:{}", imGroup.getGroupId(), ucDoctorId);
                daInfo.setGroupId(imGroup.getGroupId());
                ensureDAMemberAdd(imGroup, daInfo);
                result.put(ucDoctorId, imGroup.getGroupId());
            }
        }
        return CommonResponse.success(result);
    }

    @Override
    public CommonResponse<List<SimpleGroupVO>> batchGetPatientDaGroup(List<PatientDaGroupDTO> dtoList) {
        if(CollUtil.isEmpty(dtoList)){
            CommonResponse.fail("参数不能为空");
        }

        List<SimpleGroupVO> groupVOS = Lists.newArrayListWithCapacity(dtoList.size());
        Map<String, ImGroup> groupMap = new HashMap<>();

        List<BatchQueryGroupDTO> groupDTOS = dtoList.stream()
                .map(dto -> new BatchQueryGroupDTO(dto.getUcDoctorId(), dto.getOwnerInfo().getUserId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()))
                .collect(Collectors.toList());

        imGroupMongoService.batchQueryGroup(groupDTOS).forEach(group -> {
            String key = patientDaGroupKey(group);
            groupMap.put(key, group);
        });

        for (PatientDaGroupDTO patientDaGroupDTO : dtoList) {
            String groupKey = patientDaGroupKey(patientDaGroupDTO);
            ImGroup imGroup = groupMap.get(groupKey);

            if (ObjectUtil.isNotNull(imGroup)) {
                // 群聊已存在： 查询群成员是否包含该医助
                ensureDAMemberAdd(imGroup, patientDaGroupDTO.getDaInfo());
                groupVOS.add(SimpleGroupVO.builder()
                        .groupId(imGroup.getGroupId())
                        .groupType(imGroup.getGroupType())
                        .groupBusinessId(imGroup.getGroupBusinessId())
                        .owner(imGroup.getOwner())
                        .build());
            } else {
                log.info("获取患者私聊群,群聊不存在创建患者私聊群,dtoList:{}", JSONUtil.toJsonStr(dtoList));
                // 群聊不存在 则直接创建患者和医助的群聊
                JoinGetDaGroupDTO joinGetDaGroupDTO = new JoinGetDaGroupDTO()
                        .setDoctorInfo(new GroupMemberDTO().setUsername(patientDaGroupDTO.getDoctorName())
                                .setUserId(patientDaGroupDTO.getUcDoctorId())
                                .setIdentityType(Constant.IDENTITY_TYPE.DOCTOR))
                        .setDaInfo(patientDaGroupDTO.getDaInfo())
                        .setPatientOwnerInfo(patientDaGroupDTO.getOwnerInfo());
                CommonResponse<CreateGroupVO> response = createPatientDaGroupNew(joinGetDaGroupDTO);
                if (response.isSuccess()) {
                    groupVOS.add(SimpleGroupVO.builder()
                            .groupId(response.getData().getGroupId())
                            .groupType(Constant.GROUP_TYPE.PATIENT_TO_DA)
                            .groupBusinessId(String.valueOf(patientDaGroupDTO.getUcDoctorId()))
                            .owner(patientDaGroupDTO.getOwnerInfo().getUserId())
                            .build());
                } else {
                    log.error("创建患者医助群组失败，code:{}, msg：{}, param:{}", response.getCode(), response.getMsg(), JSONUtil.toJsonStr(patientDaGroupDTO));
                }
            }
        }
        return CommonResponse.success(groupVOS);
    }

    @Override
    public String getGroupId(String groupId) {
        return imGroupMongoService.getGroupId(groupId);
    }

    @Override
    public CommonResponse<FilterMemberInGroupsVO> filterMemberInGroups(FilterGroupMembersDTO filterGroupMembersDTO) {
        FilterMemberInGroupsVO vo = new FilterMemberInGroupsVO();
        Set<String> inGroupIds = new HashSet<>();
        Set<String> notInGroupIds = new HashSet<>();
        if (CollectionUtil.isEmpty(filterGroupMembersDTO.getGroupIds())) {
            return CommonResponse.success(vo);
        }
        List<ImGroup> groups = imGroupMongoService.getGroupByGroupIds(filterGroupMembersDTO.getGroupIds());
        for (ImGroup group : groups) {
            List<GroupMember> groupMembers = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(group.getGroupMembers())) {
                groupMembers.addAll(group.getGroupMembers());
            }
            // List<GroupMember> groupMembers = group.getGroupMembers();
            groupMembers.add(group.getOwnerInfo());
            boolean present = groupMembers.stream().anyMatch(i -> (i.getDeleteFlag() == null || !i.getDeleteFlag())
                    && filterGroupMembersDTO.getUcUserId().equals(i.getUserId())
                    && filterGroupMembersDTO.getIdentityType().equals(i.getIdentityType()));
            if (present) {
                inGroupIds.add(group.getGroupId());
                continue;
            }
            notInGroupIds.add(group.getGroupId());
        }
        vo.setInGroupIds(inGroupIds).setNotInGroupIds(notInGroupIds);
        return CommonResponse.success(vo);
    }

    // 创建新的群组
    private String createNewGroup(Long ucDoctorId, GroupMemberDTO ownerDto, GroupMemberDTO daInfo) {
        CommonCreateGroupDTO groupDTO = new CommonCreateGroupDTO();
        groupDTO.setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_DA);
        groupDTO.setGroupBusinessId(String.valueOf(ucDoctorId));
        groupDTO.setOwner(ucDoctorId);
        groupDTO.setGroupName(String.format(CommonConstant.DOCTOR_DA_GROUP_NAME, ownerDto.getUsername()));
        groupDTO.setOwnerInfo(ownerDto);
        groupDTO.setGroupMembers(Arrays.asList(daInfo));
        groupDTO.setMaxMembers(200);
        groupDTO.setCreateTime(DateUtil.getCurrentDate());
        groupDTO.setDeleteFlag(false);
        GroupVO groupVO = groupService.commonCreateGroup(groupDTO);
        return groupVO.getGroupId();
    }

    // 确保医助成员已添加到群组中
    private void ensureDAMemberAdd(ImGroup imGroup, GroupMemberDTO daInfo) {
        List<GroupMember> groupMembers = imGroup.getGroupMembers();
        if (groupMembers == null || groupMembers.isEmpty() || groupMembers.stream()
                .noneMatch(member -> isDAMember(member, daInfo))) {
            daInfo.setGroupId(imGroup.getGroupId());
            CommonResponse<Void> response = groupService.addGroupMember(daInfo);
            if (!response.isSuccess()) {
                log.error("da加入群聊异常，imGroup:{}, param:{}", JSONUtil.toJsonStr(imGroup), JSONUtil.toJsonStr(daInfo));
            }
        }
    }

    // 检查是否为医助成员
    private boolean isDAMember(GroupMember member, GroupMemberDTO daInfo) {
        return Objects.equals(member.getUserId(), daInfo.getUserId()) &&
                Objects.equals(member.getIdentityType(), daInfo.getIdentityType()) &&
                (member.getDeleteFlag() == null || !member.getDeleteFlag());
    }

    private String patientDaGroupKey(ImGroup group) {
        return StrUtil.toString(group.getOwner()) + StrUtil.C_UNDERLINE + group.getGroupBusinessId() + StrUtil.C_UNDERLINE + ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue();
    }

    private String patientDaGroupKey(PatientDaGroupDTO dto) {
        return StrUtil.toString(dto.getOwnerInfo().getUserId()) + StrUtil.C_UNDERLINE + dto.getUcDoctorId() + StrUtil.C_UNDERLINE + ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue();
    }

    @Override
    public CommonResponse<Void> customizeGroupWithdrawal(CustomizeGroupWithdrawalDTO customizeGroupWithdrawalDTO) {

        int num = 0;
        long begin = System.currentTimeMillis();
        log.info("start Withdrawal customizeGroupWithdrawalDTO:{} ", customizeGroupWithdrawalDTO);

        if (customizeGroupWithdrawalDTO.getDaGroups() != null) {
            for (Map.Entry<Long, List<String>> entry : customizeGroupWithdrawalDTO.getDaGroups().entrySet()) {
                removeRateLimiter.acquire();
                Long key = entry.getKey();
                List<String> value = entry.getValue();
                for (String groupId : value) {
                    removeGroupMember(groupId, key, UserTypeEnum.DOCTOR_ASSISTANT);
                    num++;
                    log.info("daGroups方式  groupId :{} , ucDoctorAssistantId :{} 已退出所有群", groupId, key);
                }
            }
        }

        if (CollectionUtil.isNotEmpty(customizeGroupWithdrawalDTO.getGroupIds())) {
            for (String groupId : customizeGroupWithdrawalDTO.getGroupIds()) {
                removeRateLimiter.acquire();
                CommonResponse<List<String>> listResponse = groupManager.listAllGroupMembers(groupId);
                if (listResponse.getData() != null) {

                    List<String> containsZList = listResponse.getData().stream().filter(s -> s.contains("z")).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(containsZList)) {
                        for (String emUserId : containsZList) {
                            removeGroupMember(groupId, UserUtil.getUcUserIdByEmUserId(emUserId), UserTypeEnum.DOCTOR_ASSISTANT);
                            log.info("groupIds方式  groupId :{} , ucDoctorAssistantId :{} 已退出所有群", groupId, UserUtil.getUcUserIdByEmUserId(emUserId));
                            num++;
                        }
                    }
                }
            }
        }

        if (CollectionUtil.isNotEmpty(customizeGroupWithdrawalDTO.getUcDoctorAssistantIds())) {
            for (Long ucDoctorAssistantId : customizeGroupWithdrawalDTO.getUcDoctorAssistantIds()) {
                removeRateLimiter.acquire();
                CommonResponse<List<String>> result = this.getGroupList(ucDoctorAssistantId, UserTypeEnum.DOCTOR_ASSISTANT);
                if (result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                    for (String groupId : result.getData()) {
                        removeGroupMember(groupId, ucDoctorAssistantId, UserTypeEnum.DOCTOR_ASSISTANT);
                        log.info("ucDoctorAssistantIds方式 groupId :{}, ucDoctorAssistantId :{} 已退出所有群", groupId, ucDoctorAssistantId);
                        num++;
                    }
                }
            }
        }

        log.info("finish Withdrawal num:{}, time:{} ", num, (System.currentTimeMillis() - begin));

        return CommonResponse.success();
    }

    @Override
    public Map<Long, String> getLatestGuideGroupList() {
        List<ImGroup> imGroupList = imGroupMongoService.getLatestGuideGroupList();
        return Optional.ofNullable(imGroupList).orElse(Lists.newArrayList()).stream().collect(Collectors.toMap(ImGroup::getOwner, ImGroup::getGroupId, (existingValue, newValue) -> newValue));
    }

    @Override
    public CommonResponse<List<GroupVO>> getGroupIdsByDoctorAndPatientIds(Long ucDoctorId, Long ucPatientId) {
        BatchQueryGroupDTO batchQueryGroupDTO = new BatchQueryGroupDTO();
        batchQueryGroupDTO.setUcDoctorId(ucDoctorId);
        batchQueryGroupDTO.setUcPatientId(ucPatientId);
        // 查询医患下所有群聊
        List<ImGroup> groupInfoByUcUserIds = imGroupMongoService.getGroupInfoByUcUserIds(batchQueryGroupDTO);
        if (CollectionUtil.isEmpty(groupInfoByUcUserIds)) {
            return CommonResponse.success(Lists.newArrayList());
        }
        // 过滤掉医生私聊群和医生团队群
        List<GroupVO> groupVOS = groupInfoByUcUserIds.stream()
                .filter(i -> !Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), i.getGroupType()) && !Objects.equals(ImGroupTypeEnum.DOCTOR_TEAM_GROUP.getValue(), i.getGroupType()))
                .map(i -> GroupVO.builder().groupId(i.getGroupId()).build()).collect(Collectors.toList());
        return CommonResponse.success(groupVOS);
    }

    @Override
    public CommonResponse<List<PatientDoctorGroupIdDTO>> batchGroupIds(List<BatchGroupIdsDTO> queryGroupDTOS) {
        if (CollUtil.isEmpty(queryGroupDTOS)) {
            return CommonResponse.success(new ArrayList<>());
        }
        List<BatchQueryGroupDTO> batchQueryGroupDTOS = queryGroupDTOS.stream().map(i -> new BatchQueryGroupDTO(i.getUcDoctorId(), i.getUcPatientId(), null)).collect(Collectors.toList());
        // 批量查询群组信息
        List<ImGroup> imGroups = imGroupMongoService.getGroupByBatchQueryGroupDTOs(batchQueryGroupDTOS);
        List<PatientDoctorGroupIdDTO> patientDoctorGroupIds = queryGroupDTOS.stream().map(i -> {
            PatientDoctorGroupIdDTO patientDoctorGroupIdDTO = new PatientDoctorGroupIdDTO();
            patientDoctorGroupIdDTO.setUcDoctorId(i.getUcDoctorId());
            patientDoctorGroupIdDTO.setUcPatientId(i.getUcPatientId());
            // 设置三方群id
            imGroups.stream()
                    .filter(imGroup -> Objects.equals(i.getUcDoctorId(), imGroup.getOwner())
                            && Objects.equals(i.getUcPatientId(), Long.valueOf(imGroup.getGroupBusinessId()))
                            && ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(imGroup.getGroupType()))
                    .findFirst().ifPresent(imGroup -> patientDoctorGroupIdDTO.setGroupId(imGroup.getGroupId()));
            // 设置患者私聊群id
            imGroups.stream()
                    .filter(imGroup -> Objects.equals(i.getUcPatientId(), imGroup.getOwner())
                            && Objects.equals(i.getUcDoctorId(), Long.valueOf(imGroup.getGroupBusinessId()))
                            && ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(imGroup.getGroupType()))
                    .findFirst().ifPresent(imGroup -> patientDoctorGroupIdDTO.setPrivateGroupId(imGroup.getGroupId()));
            return patientDoctorGroupIdDTO;
        }).collect(Collectors.toList());
        return CommonResponse.success(patientDoctorGroupIds);
    }

    private List<GroupInfoVO> sortDoctorConversationGroups(List<GroupInfoVO> infos, Long ucDoctorId, List<String> groupIds) {

        Map<String, Integer> groupIdOrderMap = groupIds == null ? Collections.emptyMap() :
                IntStream.range(0, groupIds.size())
                        .boxed()
                        .collect(Collectors.toMap(groupIds::get, i -> i));

        // 先按 groupType == 4 和置顶排序，添加空值判断防止空指针
        infos.sort(Comparator.comparing((GroupInfoVO group) ->
                        Objects.equals(group.getGroupType(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()) ? 0 : 1)
                .thenComparing(group -> group != null && group.getTop() != null && group.getTop() == 1 ? 0 : 1));

        Integer conversationNum = conversationNumConfig.getDoctorIndexConversationNum(ucDoctorId);

        // 按条件过滤并返回结果
        return Stream.concat(
                // 保留 groupType == 4 或置顶的群组
                infos.stream().filter(group -> group != null &&
                        (Objects.equals(group.getGroupType(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()) ||
                                (group.getTop() != null && group.getTop() == 1))),
                // 其余群组按 groupIds 的顺序排序，并按 conversationNum 限制
                infos.stream().filter(group -> group != null &&
                                !Objects.equals(group.getGroupType(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()) &&
                                (group.getTop() == null || group.getTop() != 1))
                        .sorted(Comparator.comparing(
                                group -> groupIdOrderMap.getOrDefault(group.getGroupId(), Integer.MAX_VALUE),
                                Comparator.naturalOrder())).limit(conversationNum)
        ).collect(Collectors.toList());
    }

    @Override
    public CommonResponse<List<WorkOrderGroupInfoDTO>> batchQueryWorkOrderGroupInfos(List<BatchQueryGroupDTO> queryGroupDTOS) {
        long start = System.currentTimeMillis();
        if (CollUtil.isEmpty(queryGroupDTOS)) {
            return CommonResponse.success(CollUtil.newArrayList());
        }
        List<WorkOrderGroupInfoDTO> workOrderGroupInfoList = Lists.newArrayListWithCapacity(queryGroupDTOS.size());

        List<ImGroup> allGroups = imGroupMongoService.getGroupByBatchQueryGroupDTOs(queryGroupDTOS);
        Set<String> groupIds = Sets.newHashSetWithExpectedSize(allGroups.size());
        Map<String, ImGroup> allGroupsMap = getAllGrpupMap(allGroups);

        queryGroupDTOS.forEach(queryGroupDTO -> {
            List<ImGroup> groups = getImGroupsByQueryGroupDto(queryGroupDTO, allGroupsMap);
            if (!CollectionUtils.isEmpty(groups)) {
                groupIds.addAll(groups.stream().map(ImGroup::getGroupId).collect(Collectors.toSet()));
                WorkOrderGroupInfoDTO workOrderGroupInfo = new WorkOrderGroupInfoDTO();
                workOrderGroupInfo.setGroupType(queryGroupDTO.getGroupType());
                workOrderGroupInfo.setUcPatientId(queryGroupDTO.getUcPatientId());
                workOrderGroupInfo.setUcDoctorId(queryGroupDTO.getUcDoctorId());
                WorkOrderGroupInfoVO vo = new WorkOrderGroupInfoVO();
                for (ImGroup group : groups) {
                    if (Objects.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), group.getGroupType())) {
                        if (StringUtils.isEmpty(workOrderGroupInfo.getGroupId())) {
                            workOrderGroupInfo.setGroupId(group.getGroupId());
                        }
                    } else if (Objects.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), group.getGroupType())) {
                        workOrderGroupInfo.setAssistantPatientGroupId(group.getGroupId());
                    } else if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), group.getGroupType())) {
                        workOrderGroupInfo.setGuideConsultGroupId(group.getGroupId());
                    } else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), group.getGroupType())) {
                        workOrderGroupInfo.setDoctorDaGroupId(group.getGroupId());
                    }
                    workOrderGroupInfo.setGroupName(group.getGroupName());
                    setGroupMemberInfo(vo, group);
                }
                workOrderGroupInfo.setDoctorInfo(vo.getDoctorInfo());
                workOrderGroupInfo.setPatientInfo(vo.getPatientInfo());
                workOrderGroupInfo.setDoctorAssistantInfos(vo.getDoctorAssistantInfos());
                workOrderGroupInfo.setAssistantInfos(vo.getAssistantInfos());
                workOrderGroupInfo.setDoctorHelperInfos(vo.getDoctorHelperInfos());
                workOrderGroupInfoList.add(workOrderGroupInfo);
            }
        });

        log.info("批量查询医患群聊以及群聊最新消息,groupIds:{}", groupIds);
        List<ChatRecord> chatRecords = buildChatRecordList(groupIds);

        List<ChatRecordDTO> chatRecordDTOS = chatRecordTurnDTO(chatRecords);
        Map<String, ChatRecordDTO> chatRecordMap = chatRecordDTOS.stream().collect(Collectors.toMap(ChatRecordDTO::getTo, c -> c));
        workOrderGroupInfoList.forEach(groupInfo -> {
            ChatRecordDTO dto = null;
            if (CommonConstant.GROUP_DOCTOR_PATIENT == groupInfo.getGroupType()) {
                dto = chatRecordMap.get(groupInfo.getGroupId());
            } else if (CommonConstant.GROUP_PATIENT_DA == groupInfo.getGroupType()) {
                dto = chatRecordMap.get(groupInfo.getAssistantPatientGroupId());
            } else if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupInfo.getGroupType())) {
                dto = chatRecordMap.get(groupInfo.getGuideConsultGroupId());
            } else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), groupInfo.getGroupType())) {
                dto = chatRecordMap.get(groupInfo.getDoctorDaGroupId());
            }
            if (null != dto) {
                groupInfo.setChatRecordDTO(dto);
            }
        });
        log.info("批量查询医患群聊以及群聊最新消息耗时,cost:{}ms", System.currentTimeMillis() - start);
        return CommonResponse.success(workOrderGroupInfoList);
    }

    private Map<String, ImGroup> getAllGrpupMap(List<ImGroup> allGroups) {
        if (CollUtil.isEmpty(allGroups)) {
            return MapUtil.empty();
        }
        return allGroups.stream().collect(Collectors.toMap(
                group -> getGroupMapKey(group.getGroupType(), group.getOwner(), group.getGroupBusinessId()),
                group -> group, (existing, replacement) -> existing
        ));
    }

    private List<ImGroup> getImGroupsByQueryGroupDto(BatchQueryGroupDTO queryGroupDTO, Map<String, ImGroup> groupMap) {
        Integer groupType = queryGroupDTO.getGroupType();
        Long ucDoctorId = Optional.ofNullable(queryGroupDTO.getUcDoctorId()).orElse(0L);
        Long ucPatientId = Optional.ofNullable(queryGroupDTO.getUcPatientId()).orElse(0L);
        String key = StrUtil.EMPTY;
        if (ObjectUtil.equal(groupType, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue())) {
            key = getGroupMapKey(groupType, ucPatientId, "-1");
        } else if (ObjectUtil.equal(groupType, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue())) {
            key = getGroupMapKey(groupType, ucDoctorId, StrUtil.toString(ucDoctorId));
        } else if (ObjectUtil.equal(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            key = getGroupMapKey(groupType, ucPatientId, StrUtil.toString(ucDoctorId));
        } else {
            key = getGroupMapKey(groupType, ucDoctorId, StrUtil.toString(ucPatientId));
        }
        ImGroup imGroup = groupMap.get(key);
        if (ObjectUtil.isNotNull(imGroup)) {
            return Collections.singletonList(imGroup);
        }
        return Collections.emptyList();
    }

    private String getGroupMapKey(Integer groupType, Long owner, String groupBusinessId) {
        return String.format("%d_%d_%s", groupType, owner, groupBusinessId);
    }
}
