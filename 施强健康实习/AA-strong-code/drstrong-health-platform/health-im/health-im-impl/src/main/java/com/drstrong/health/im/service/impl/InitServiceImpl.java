package com.drstrong.health.im.service.impl;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.im.entity.*;
import com.drstrong.health.im.mapper.DoctorMapper;
import com.drstrong.health.imapi.domain.vo.GroupRecoveryVO;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.google.common.collect.Lists;
import java.util.Date;
import com.google.common.collect.Sets;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.em.BatchRegisterResponse;
import com.drstrong.health.im.domain.em.RegisterDetailResponse;
import com.drstrong.health.im.domain.em.RegisterParam;
import com.drstrong.health.im.domain.entity.*;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.domain.mongo.PayLoad;
import com.drstrong.health.im.manager.ImGroupManager;
import com.drstrong.health.im.manager.ImMessageManager;
import com.drstrong.health.im.manager.ImUserManager;
import com.drstrong.health.im.mapper.UcUserRoleMapper;
import com.drstrong.health.im.service.*;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.im.util.EmUtils;
import com.drstrong.health.im.util.MD5Utils;
import com.drstrong.health.imapi.domain.dto.CreateGroupDTO;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.vo.CreateGroupVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.easemob.im.server.model.EMGroup;
import com.google.common.util.concurrent.RateLimiter;
import com.mongodb.bulk.BulkWriteResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 初始化实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-11
 */
@Service
@Slf4j
@PropertySource(value = "classpath:config/${spring.profiles.active}/config.properties", encoding = "UTF-8")
public class InitServiceImpl implements InitService {

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IBsUserInfoService bsUserInfoService;

    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IBsUserDoctorService bsUserDoctorService;

    @Autowired
    ImUserManager imUserManager;

    @Autowired
    EmUtils emUtils;

    @Autowired
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private ImMsgTemplateService msgTemplateService;

    @Autowired
    private IDrQuickReplyService quickReplyService;

    @Autowired
    private ICureConsultService cureConsultService;

    @Autowired
    private ICureConsultOrderService cureConsultOrderService;

    @Autowired
    private IDrMessageConsultOrderService messageConsultOrderService;

    @Autowired
    private IDrPlanService drPlanService;

    @Autowired
    private IConsultSessionService consultSessionService;

    @Autowired
    private IServicePayInfoService servicePayInfoService;

    @Autowired
    private ImMessageManager messageManager;

    @Autowired
    private DaGenerateOrderWhiteListService daGenerateOrderWhiteListService;

    @Value("${img.file.url}")
    private String doctorUrlPrefix;

    @Value("${file.url.prefix}")
    private String pathPrefix;

    @Autowired
    private MongoTemplate mongoTemplate;

    /*@Autowired
    @Qualifier("secondMongoTemplate")
    private MongoTemplate secondMongoTemplate;*/

    @Autowired
    private IUcUserService ucUserService;

    @Autowired
    private IUcUserRoleService ucUserRoleService;

    @Autowired
    private UcUserRoleMapper ucUserRoleMapper;

    @Autowired
    private IDaWorkOrderService daWorkOrderService;

    @Resource
    private ImGroupManager groupManager;


    /**
     * 创建一个限速器，每1秒，产生50个令牌
     */
    private static RateLimiter rateLimiter = RateLimiter.create(50, 1, TimeUnit.SECONDS);

    /**
     * 批处理次数
     */
    private static volatile int batchCount = 0;

    /**
     * 注册环信成功数量
     */
    private static volatile int registerSuccessCount = 0;

    /**
     * 注册环信失败数
     */
    private static volatile int registerFailCount = 0;

    /**
     * 删除成功数量
     */
    private static volatile int deleteSuccessCount = 0;

    /**
     * 删除失败数量
     */
    private static volatile int deleteFailCount = 0;

    /**
     * 一次批量注册得个数
     */
    private static final int batchNumber = 50;

    /**
     * 创建群组成功数
     */
    private static volatile int groupSuccessCount = 0;

    /**
     * 创建群组失败数
     */
    private static volatile int groupFailCount = 0;

    /**
     * 禁言成功数
     */
    private static volatile int blockSuccessCount = 0;

    /**
     * 禁言失败数
     */
    private static volatile int blockFailCount = 0;

    /**
     * 禁言自己的情况统计
     */
    private static volatile int blockSelfCount = 0;

    /**
     * 禁言成功标记
     */
    private static final Integer BLOCK_FINISH_FLAG = 2;

    /**
     * 自己禁言自己的情况标记
     */
    private static final Integer BLOCK_SELF_FLAG = 3;

    /**
     * 注册成功标记
     */
    private static final Integer REGISTER_FINISH_FLAG = 1;

    /**
     * 未赋值时的默认空值  或者未注册环信 未创建群组的初始标识
     */
    private static final Integer EMPTY_FLAG = 0;

    /**
     * 创建群组成功标记
     */
    private static final Integer CREATE_FINISH_FLAG = 1;

    /**
     * 医生删除患者标识
     */
    private static final Integer DOCTOR_DELETE_PATIENT_FLAG = 1;

    /**
     * 消息迁移  其中msgId需要赋值，从这个值开始赋值
     */
    private static long START_MSG_ID = 4000000000000000L;

    /**
     * 批量处理聊天记录个数
     */
    private static final int batchRecordNum = 10000;

    /**
     * 批量处理聊天记录个数
     */
    private static int existCount = 0;

    /**
     * 聊天记录表名
     */
    private static final String COLLECTION_IM_CHAT_RECORD = "im_chat_record";

    /**
     * 群组表 表名
     */
    private static final String COLLECTION_IM_GROUP = "im_group";

    /**
     * 原消息记录表
     */
    private static final String COLLECTION_IM_MSG = "m_message";

    /**
     * 批量处理聊天记录个数
     */
    private static int emptyAssistantCount = 0;

    /**
     * 批量处理聊天记录个数
     */
    private static int assistantOnSuccess = 0;

    /**
     * 批量处理聊天记录个数
     */
    private static int assistantOnFail = 0;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    @Autowired
    IDrTeamService iDrTeamService;

    @Autowired
    IDrTeamMemberService iDrTeamMemberService;

//    @Autowired
//    private ImGroupManager groupManager;

    @Autowired
    private ImGroupMongoService imGroupMongoService;

    @Autowired
    private IChatRecordMongoService recordMongoService;

    @Resource
    private DhDoctorHelperFacade doctorHelperFacade;

    @Resource
    private IGroupMemberSnapshotService groupMemberSnapshotService;

    /** =======================初始化测试环境数据接口开始==========================================**/

    /**
     * 初始化用户信息到注册环信 传老id
     *
     * @param ucUserId
     * @param type
     * @return
     */
    public CommonResponse userRegister(Long ucUserId, String type) {
        if (StringUtils.isEmpty(type)) {
            return CommonResponse.fail("请传用户类型，doctor, patient, assistant or  da");
        }
        EmUserDTO dto = new EmUserDTO();
        dto.setUserId(ucUserId);
        AccountTypeEnum accountType = getAccountTypeByType(type);
        dto.setAccountType(accountType);
        CommonResponse response = userService.register(dto);
        if (!response.isSuccess()) {
            return response;
        }
        // 更新记录表  data有值说明是注册过的，不需要再注册   为空时才需要重新注册  才需要更新表
        if (response.isSuccess() && ObjectUtils.isEmpty(response.getData())) {
            if ("doctor".equals(type)) {
                doctorService.update(Wrappers.<Doctor>lambdaUpdate().eq(Doctor::getUcUserId, ucUserId).set(Doctor::getFlag, 1));
            }
            if ("patient".equals(type)) {
                patientService.update(Wrappers.<Patient>lambdaUpdate().eq(Patient::getUcUserId, ucUserId).set(Patient::getFlag, 1));
            }
            if ("assistant".equals(type)) {
                bsUserInfoService.update(Wrappers.<BsUserInfo>lambdaUpdate().eq(BsUserInfo::getUcUserId, ucUserId).set(BsUserInfo::getFlag, 1));
            }
        }
        return response;
    }

    private AccountTypeEnum getAccountTypeByType(String type) {
        AccountTypeEnum accountType = null;
        if ("doctor".equals(type)) {
            accountType = AccountTypeEnum.DOCTOR;
        }
        if ("patient".equals(type)) {
            accountType = AccountTypeEnum.PATIENT;
        }
        if ("assistant".equals(type)) {
            accountType = AccountTypeEnum.ASSISTANT;
        }
        if ("da".equals(type)) {
            accountType = AccountTypeEnum.DOCTOR_ASSISTANT;
        }
        return accountType;
    }

    private UserTypeEnum getUserTypeByType(String type) {
        UserTypeEnum userTypeEnum = null;
        type = type.trim();
        if ("doctor".equals(type)) {
            userTypeEnum = UserTypeEnum.DOCTOR;
        }
        if ("patient".equals(type)) {
            userTypeEnum = UserTypeEnum.PATIENT;
        }
        if ("assistant".equals(type)) {
            userTypeEnum = UserTypeEnum.ASSISTANT;
        }
        if ("da".equals(type)) {
            userTypeEnum = UserTypeEnum.DOCTOR_ASSISTANT;
        }
        return userTypeEnum;
    }

    @Override
    public CommonResponse pushChatRecord(Long ucDoctorId, Long timestamp) {
        if (ucDoctorId == null) {
            ucDoctorId = 7015627L;
        }
        if (timestamp == null) {
            timestamp = 1635292800000L;
        }
        Query query = new Query();
        query.addCriteria(Criteria.where("owner").is(ucDoctorId));
        query.fields().include("groupId").include("groupBusinessId");
        List<ImGroup> groups = mongoTemplate.find(query, ImGroup.class);
        if (CollectionUtils.isEmpty(groups)) {
            return CommonResponse.success("该医生没有群聊");
        }
        log.info("查询出{}条群组消息记录", groups.size());
        int count = 0;
        for (ImGroup group : groups) {
            Query query2 = Query.query(Criteria.where("to").is(group.getGroupId())
                    .and("msgStatus").is(0)
                    //.and("from").is("p" + group.getGroupBusinessId())
                    .and("timestamp").gte(timestamp))
                    .with(Sort.by(Sort.Order.desc("msg_id"))).limit(1);
            query2.fields().include("from");
            ChatRecord chatRecord = mongoTemplate.findOne(query2, ChatRecord.class, COLLECTION_IM_CHAT_RECORD);
            if (chatRecord != null && chatRecord.getFrom().startsWith("p")) {
                messageManager.sendTextMessageToGroup(chatRecord.getFrom(), group.getGroupId(), "你好");
                count++;
                if (count > 180) {
                    break;
                }
            }
        }
        log.info("共发送{}条数据, 医生ucId={}", count, ucDoctorId);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse pushChatRecordTest(Long ucDoctorId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("owner").is(ucDoctorId));
        query.fields().include("groupId").include("groupBusinessId").include("owner");
        List<ImGroup> groups = mongoTemplate.find(query, ImGroup.class);
        if (CollectionUtils.isEmpty(groups)) {
            return CommonResponse.success("该医生没有群聊");
        }
        log.info("查询出{}条群组消息记录", groups.size());
        for (ImGroup group : groups) {
            // messageManager.sendTextMessageToGroup("p" + group.getGroupBusinessId(), group.getGroupId(), "别慌，是服务端发的~");
            messageManager.sendTextMessageToGroup(group.getOwner().toString(), group.getGroupId(), "自动回复：收到收到 偶呜二~");
        }
        log.info("共发送{}条数据, 医生ucId={}", groups.size(), ucDoctorId);
        return CommonResponse.success();
    }

    @Override
    public List<BsUserDoctor> checkAssistant() {
        // 1 查询所有医生 bs_user_doctor
        List<BsUserDoctor> list = bsUserDoctorService.list(Wrappers.<BsUserDoctor>lambdaQuery()
                .eq(BsUserDoctor::getUdStatus, 0).select(BsUserDoctor::getDoctorId, BsUserDoctor::getBusinessId));
        // 查询医生ucId 和 销售ucId
        Set<Long> doctorIds = list.stream().map(BsUserDoctor::getDoctorId).collect(Collectors.toSet());
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                .in(Doctor::getId, doctorIds).gt(Doctor::getUcUserId, 0L)
                .select(Doctor::getId, Doctor::getUcUserId, Doctor::getAuthorizeStatus));
        Map<Long, Doctor> doctorIdToUcIdMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, i -> i));
        log.info("handleRepair doctorIdToUcIdMap.size={}", doctorIdToUcIdMap.size());

        // 查询销售ucId
        Set<Long> businessIds = list.stream().map(BsUserDoctor::getBusinessId).collect(Collectors.toSet());
        List<BsUserInfo> userInfoList = bsUserInfoService.list(Wrappers.<BsUserInfo>lambdaQuery()
                .in(BsUserInfo::getId, businessIds).gt(BsUserInfo::getUcUserId, 0L)
                .select(BsUserInfo::getId, BsUserInfo::getUcUserId));
        Map<Long, Long> bsUserIdToUcIdMap = userInfoList.stream().collect(Collectors.toMap(BsUserInfo::getId, BsUserInfo::getUcUserId));
        log.info("handleRepair bsUserIdToUcIdMap.size={}", bsUserIdToUcIdMap.size());

        // 2 遍历校验这些医生的绑定关系是否有问题
        List<BsUserDoctor> wrongDoctorIdList = new ArrayList<>();
        List<String> printInfos = new ArrayList<>();
        for (BsUserDoctor userDoctor : list) {
            Doctor doctor = doctorIdToUcIdMap.get(userDoctor.getDoctorId());
            Long ucAssistantId = bsUserIdToUcIdMap.get(userDoctor.getBusinessId());
            if (doctor == null || ucAssistantId == null) {
                continue;
            }

            // 医生开启了授权，  未开启的不验证了
            if (doctor.getAuthorizeStatus() == 1) {
                // 校验在群聊里面存在  过滤出不存在的
                List<ImGroup> groups = imGroupMongoService.getAllOwnerGroups(doctor.getUcUserId());
                for (ImGroup group : groups) {
                    // 查询是否有患者
                    long patientCount = group.getGroupMembers().stream()
                            .filter(i -> i.getIdentityType() == Constant.IDENTITY_TYPE.PATIENT && !i.getDeleteFlag()).count();
                    // 筛选正确的销售
                    Set<Long> collect = group.getGroupMembers().stream().filter(i -> i.getIdentityType() == Constant.IDENTITY_TYPE.BD
                            && !i.getDeleteFlag()).map(GroupMember::getUserId).collect(Collectors.toSet());

                    if (collect.size() != 1 || !collect.contains(ucAssistantId) || patientCount != 1) {
                        // 如果没有 说明有问题 直接跳出查询下一个
                        wrongDoctorIdList.add(userDoctor);
                        printInfos.add("group=" + group.getGroupId() + ",ucAssistantId=" + ucAssistantId + ",groupSize=" + groups.size());
                        break;
                    }
                }
            } else {
                // 未开启医助 不应该有医助在
                List<ImGroup> groups = imGroupMongoService.getAllOwnerGroups(doctor.getUcUserId());
                for (ImGroup group : groups) {
                    // 查询是否有患者
                    long patientCount = group.getGroupMembers().stream()
                            .filter(i -> i.getIdentityType() == Constant.IDENTITY_TYPE.PATIENT && !i.getDeleteFlag()).count();

                    // 查看是否有医生助手在  有则说明不对，有问题
                    long count = group.getGroupMembers().stream()
                            .filter(i -> i.getIdentityType() == Constant.IDENTITY_TYPE.BD && !i.getDeleteFlag()).count();

                    if (count > 0 || patientCount != 1) {
                        wrongDoctorIdList.add(userDoctor);
                        printInfos.add("group=" + group.getGroupId() + ",ucAssistantId=" + ucAssistantId + ",groupSize=" + groups.size());
                        break;
                    }
                }

            }
        }
        log.info("handleRepair 有问题的数据总数：{}, 具体信息：{}"
                , wrongDoctorIdList.size(), printInfos.size() > 100 ? printInfos.subList(0, 100) : printInfos);
        return wrongDoctorIdList;
    }

    @Override
    public void checkRepairRepeat() {
        // 1 查询所有医生 bs_user_doctor
        List<BsUserDoctor> list = bsUserDoctorService.list(Wrappers.<BsUserDoctor>lambdaQuery()
                .eq(BsUserDoctor::getUdStatus, 0).select(BsUserDoctor::getDoctorId, BsUserDoctor::getBusinessId));
        // 查询医生ucId 和 销售ucId
        Set<Long> doctorIds = list.stream().map(BsUserDoctor::getDoctorId).collect(Collectors.toSet());
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                .in(Doctor::getId, doctorIds).gt(Doctor::getUcUserId, 0L)
                .select(Doctor::getId, Doctor::getUcUserId, Doctor::getAuthorizeStatus));
        Map<Long, Doctor> doctorIdToUcIdMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, i -> i));
        log.info("checkRepairRepeat, list.size={},doctorIdToUcIdMap.size={}", list.size(), doctorIdToUcIdMap.size());

        // 2 遍历校验这些医生的绑定关系是否有问题
        int count = 0;
        for (BsUserDoctor userDoctor : list) {
            count++;
            if (count == list.size() || count % 50 == 0) {
                log.info("checkRepairRepeat 总共{}条，开始处理第{}条", list.size(), count);
            }
            Doctor doctor = doctorIdToUcIdMap.get(userDoctor.getDoctorId());
            // 校验在群聊里面存在  过滤出不存在的
            if (doctor != null) {
                List<ImGroup> groups = imGroupMongoService.getAllOwnerGroups(doctor.getUcUserId());
                groupService.checkAndRepair(groups);
            }
        }
        log.info("checkRepairRepeat 已处理完{}条数据", list.size());
    }

    private void handleRepair(List<BsUserDoctor> bsUserDoctors) {
        String redisKey = "handleRepair";
        int size = bsUserDoctors.size();
        Set<String> errorInfos = new HashSet<>();
        List<String> patientErrorInfos = new ArrayList<>();
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "ON", 29, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.info("handleRepair 设置redisKey失败, 直接结束");
            return;
        }
        long begin = System.currentTimeMillis();
        for (int j = 0; j < bsUserDoctors.size(); j++) {
            BsUserDoctor userDoctor = bsUserDoctors.get(j);
            Boolean hasKey = redisTemplate.hasKey(redisKey);
            if (hasKey == null || !hasKey) {
                log.info("handleRepair key 过期, 提前结束，下次再执行");
                break;
            }

            // 先校验一次  如果确定有问题 则继续执行  先校验绑定关系是否还是这个人
            int count = bsUserDoctorService.count(Wrappers.<BsUserDoctor>lambdaQuery()
                    .eq(BsUserDoctor::getDoctorId, userDoctor.getDoctorId())
                    .eq(BsUserDoctor::getBusinessId, userDoctor.getBusinessId())
                    .eq(BsUserDoctor::getUdStatus, 0));
            if (count > 0) {
                Doctor doctor = doctorService.getOne(Wrappers.<Doctor>lambdaQuery()
                        .eq(Doctor::getId, userDoctor.getDoctorId())
                        .select(Doctor::getAuthorizeStatus, Doctor::getId, Doctor::getUcUserId));
                // 再校验是否授权医助
                if (doctor == null) {
                    continue;
                }

                BsUserInfo info = bsUserInfoService.getOne(Wrappers.<BsUserInfo>lambdaQuery()
                        .eq(BsUserInfo::getId, userDoctor.getBusinessId())
                        .select(BsUserInfo::getId, BsUserInfo::getUcUserId, BsUserInfo::getUserName));
                if (info == null) {
                    continue;
                }

                // 校验在群聊里面存在  过滤出不存在的
                List<ImGroup> groups = imGroupMongoService.getAllOwnerGroups(doctor.getUcUserId());
                log.info("handleRepair总待处理数{}, 开始处理第{}条, groups.size={}, 已处理时间：{}s"
                        , size, j, groups.size(), (System.currentTimeMillis() - begin) / 1000);
                for (ImGroup group : groups) {
                    try {
                        // 处理误删了患者的
                        List<GroupMember> patients = group.getGroupMembers().stream()
                                .filter(i -> i.getIdentityType() == 0).collect(Collectors.toList());
                        if (patients.size() != 1) {
                            log.error("handleRepair 患者数据异常，groupId={}", group.getGroupId());
                            patientErrorInfos.add(group.getGroupId());
                            continue;
                        }
                        if (patients.get(0).getDeleteFlag()) {
                            // 如果为删除标记，则添加回来
                            GroupMember member = patients.get(0);
                            GroupMemberDTO patient = new GroupMemberDTO();
                            patient.setIdentityType(Constant.IDENTITY_TYPE.PATIENT).setUserId(member.getUserId()).setUsername(member.getUsername())
                                    .setGroupId(group.getGroupId());
                            groupService.addGroupMember(patient);
                        }

                        // 找出每个群聊中的有效医助
                        Set<Long> effectAssistants = group.getGroupMembers().stream()
                                .filter(i -> i.getIdentityType() == Constant.IDENTITY_TYPE.BD && !i.getDeleteFlag())
                                .map(GroupMember::getUserId).collect(Collectors.toSet());

                        if (doctor.getAuthorizeStatus() == 1) {
                            // 授权了医助，里面必须有且只有一个有效的医助
                            if (!effectAssistants.contains(info.getUcUserId())) {
                                GroupMemberDTO dto = new GroupMemberDTO();
                                dto.setIdentityType(Constant.IDENTITY_TYPE.BD).setUserId(info.getUcUserId()).setUsername(info.getUserName())
                                        .setGroupId(group.getGroupId());
                                groupService.addGroupMember(dto);
                                errorInfos.add(group.getGroupId());
                            }
                            for (Long assistant : effectAssistants) {
                                // 移除所有其他医助
                                if (!assistant.equals(info.getUcUserId())) {
                                    groupService.removeGroupMember(group.getGroupId(), assistant, UserTypeEnum.ASSISTANT);
                                    errorInfos.add(group.getGroupId());
                                }
                            }

                        } else {
                            // 未授权医助，里面不能有任何有效的医助, 有的话需要移除
                            if (!CollectionUtils.isEmpty(effectAssistants)) {
                                for (Long assistant : effectAssistants) {
                                    groupService.removeGroupMember(group.getGroupId(), assistant, UserTypeEnum.ASSISTANT);
                                    errorInfos.add(group.getGroupId());
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.error("handleRepair执行异常，继续执行");
                    }
                }
            }
        }
        redisTemplate.delete(redisKey);
        List<String> errorGroupIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(errorInfos)) {
            errorGroupIds = new ArrayList<>(errorInfos);
        }
        log.error("handleRepair结束, patientErrorInfos={}", patientErrorInfos);
        log.error("handleRepair结束, 已处理异常groups总数{}, 已处理时间：{}s, 具体如下：{}", errorGroupIds.size()
                , (System.currentTimeMillis() - begin) / 1000, errorGroupIds.size() > 200 ? errorGroupIds.subList(0, 200) : errorGroupIds);
    }

    @Override
    public CommonResponse repairAssistant() {
        List<BsUserDoctor> bsUserDoctors = checkAssistant();
        // 开始处理
        handleRepair(bsUserDoctors);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse batchDeleteEmUser(String ucUserIds, String type) {
        if (StringUtils.isEmpty(type)) {
            return CommonResponse.fail("请传用户类型，doctor, patient, assistant or  da");
        }
        UserTypeEnum userType = getUserTypeByType(type);
        String[] split = ucUserIds.split(",");

        List<String> ucUserList = new ArrayList<>();
        for (String ucUserId : split) {
            userService.delete(ucUserId.trim(), userType);
        }

        return CommonResponse.success("已成功删除" + split.length + "个环信账号");
    }

    @Override
    public CommonResponse userRegisterByPhone(String phone, String type) {
        if (StringUtils.isEmpty(phone)) {
            return CommonResponse.fail("请传手机号  phone 字段");
        }
        if (StringUtils.isEmpty(type)) {
            return CommonResponse.fail("请传用户类型，doctor, patient  或者 assistant");
        }

        if ("doctor".equals(type)) {
            EmUserDTO dto = new EmUserDTO();
            dto.setAccountType(AccountTypeEnum.DOCTOR);
            Doctor one = doctorService.getOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getPhone, phone)
                    .select(Doctor::getId, Doctor::getUcUserId));
            if (one == null) {
                return CommonResponse.fail("该医生不存在");
            }
            if (one.getUcUserId() == null && one.getUcUserId() > 0) {
                return CommonResponse.fail("该医生没有ucUserId");
            }
            dto.setUserId(one.getUcUserId());
            CommonResponse response = userService.register(dto);
            if (response.isSuccess()) {
                doctorService.update(Wrappers.<Doctor>lambdaUpdate().eq(Doctor::getId, one.getId()).set(Doctor::getFlag, 1));
            } else {
                return response;
            }

            // 如果是医生，直接把医生助理也注册了  不成功也把医助注册了
            response = registerBindAssistant(one.getId());
            return response;
        }

        if ("assistant".equals(type)) {
            EmUserDTO dto = new EmUserDTO();
            dto.setAccountType(AccountTypeEnum.ASSISTANT);
            BsUserInfo one = bsUserInfoService.getOne(Wrappers.<BsUserInfo>lambdaQuery().eq(BsUserInfo::getPhone, phone)
                    .select(BsUserInfo::getId, BsUserInfo::getUcUserId));
            if (one == null && one.getUcUserId() > 0) {
                return CommonResponse.fail("该医助不存在");
            }
            if (one.getUcUserId() == null) {
                return CommonResponse.fail("该医助没有ucUserId");
            }
            dto.setUserId(one.getUcUserId());
            CommonResponse response = userService.register(dto);
            if (response.isSuccess()) {
                bsUserInfoService.update(Wrappers.<BsUserInfo>lambdaUpdate().eq(BsUserInfo::getId, one.getId()).set(BsUserInfo::getFlag, 1));
            }
            return response;
        }

        if ("patient".equals(type)) {
            int count = 0;
            List<Patient> list = patientService.list(Wrappers.<Patient>lambdaQuery().eq(Patient::getPhone, phone)
                    .select(Patient::getId, Patient::getUcUserId));
            if (CollectionUtils.isEmpty(list)) {
                return CommonResponse.fail("该患者不存在");
            }
            Set<Long> set = list.stream().filter(i -> i.getUcUserId() != null && i.getUcUserId() > 0)
                    .map(Patient::getUcUserId).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(set)) {
                return CommonResponse.fail("该患者没有ucUserId");
            }
            CommonResponse result = CommonResponse.fail("注册失败");
            for (Long ucPatientId : set) {
                EmUserDTO dto = new EmUserDTO();
                dto.setAccountType(AccountTypeEnum.PATIENT);
                dto.setUserId(ucPatientId);
                CommonResponse response = userService.register(dto);
                if (response.isSuccess()) {
                    count++;
                    patientService.update(Wrappers.<Patient>lambdaUpdate().eq(Patient::getUcUserId, ucPatientId).set(Patient::getFlag, 1));
                } else {
                    result = response;
                }
            }
            if (count > 0) {
                return CommonResponse.success("已成功注册" + count + "个环信患者用户");
            }
            return result;
        }

        return CommonResponse.fail("用户类型不对，请传：doctor, patient  或者 assistant");
    }

    private CommonResponse registerBindAssistant(Long doctorId) {
        List<BsUserDoctor> list = bsUserDoctorService.list(Wrappers.<BsUserDoctor>lambdaQuery().eq(BsUserDoctor::getDoctorId, doctorId)
                .eq(BsUserDoctor::getUdStatus, 0).select(BsUserDoctor::getId, BsUserDoctor::getBusinessId));
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("医生环信账号已注册，未查询到医生对应的bd信息");
        }
        if (list.size() > 1) {
            return CommonResponse.success("医生环信账号已注册，该医生存在2个bd，数据异常，请先处理异常数据");
        }
        Long assistantId = list.get(0).getBusinessId();
        BsUserInfo info = bsUserInfoService.getOne(Wrappers.<BsUserInfo>lambdaQuery().eq(BsUserInfo::getId, assistantId)
                .select(BsUserInfo::getId, BsUserInfo::getUserName, BsUserInfo::getUcUserId));
        if (info == null) {
            return CommonResponse.success("医生环信账号已注册，未查询到医生对应的bd信息");
        }
        CommonResponse response = userRegister(info.getUcUserId(), "assistant");
        if (response.isSuccess()) {
            return CommonResponse.success("医生环信账号已注册，医生对应的bd账号也注册成功");
        } else {
            return CommonResponse.success("医生环信账号已注册，医生对应的bd账号注册失败");
        }
    }


    /**
     * =======================初始化测试环境数据接口结束==========================================
     **/
    public CommonResponse batchInitUcUsersPre() {
        log.info("开始预处理初始化环信注册");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery()
                .eq(UcUserRole::getFlag, EMPTY_FLAG).in(UcUserRole::getRoleId, Arrays.asList(1L, 2L, 3L))
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());
        List<RegisterParam> requestParams = getRegisterParams(list, userMap);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        int maxLength = 0;
        for (RegisterParam requestParam : requestParams) {
            maxLength = Math.max(maxLength, requestParam.getParam().length());
        }
        System.out.println(maxLength);
        return CommonResponse.success("总共需要注册环信数量：" + list.size() + ",需要批量处理总次数:" + requestParams.size());
    }

    public CommonResponse batchInitUcUserRoles() {
        long begin = System.currentTimeMillis();
        log.info("开始处理初始化环信注册");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery()
                .eq(UcUserRole::getFlag, EMPTY_FLAG).in(UcUserRole::getRoleId, Arrays.asList(1L, 2L, 3L))
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());

        List<RegisterParam> requestParams = getRegisterParams(list, userMap);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        log.info("参数构建完成：总共需要注册数量：{}，需要批量注册环信数量：{}, 开始批量注册", list.size(), requestParams.size());

        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (RegisterParam param : requestParams) {
            executor.execute(() -> {
                executeRegister(begin, param);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化环信注册,所有注册环信线程执行结束,注册成功数:" + registerSuccessCount
                + ",注册失败数:" + registerFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

    private List<RegisterParam> getRegisterParams(List<UcUserRole> list, Map<Long, UcUser> userMap) {
        List<RegisterParam> requestParams = new ArrayList<>();
        JSONArray array = new JSONArray();
        for (int i = 0; i < list.size(); i++) {
            UcUserRole ucUserRole = list.get(i);
            UcUser ucUser = userMap.get(ucUserRole.getUserId());
            JSONObject json = new JSONObject();
            if (ucUser == null) {
                continue;
            }

            String emUserId = getEmUserId(ucUserRole);
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(ucUser.getRealName()) ? ucUser.getRealName() : ucUser.getNickname());
            array.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (array.size() >= batchNumber || i == list.size() - 1) {
                String param = JSONArray.toJSONString(array);
                requestParams.add(new RegisterParam().setParam(param).setNumber(array.size()));
                array.clear();
            }
        }
        return requestParams;
    }

    private void executeRegister(long begin, RegisterParam param) {
        // 令牌桶限速
        rateLimiter.acquire();
        CommonResponse<String> response = emUtils.synSendPost("users", param.getParam());
        if (response.isSuccess()) {
            BatchRegisterResponse result = JSONObject.parseObject(response.getData(), BatchRegisterResponse.class);
            List<RegisterDetailResponse> details = result.getEntities().stream()
                    .filter(RegisterDetailResponse::getActivated).collect(Collectors.toList());
            // 添加到成功列表
            List<Long> successIds = details.stream().map(i -> EmUtils.getUcUserIdByEmUserId(i.getUsername()))
                    .collect(Collectors.toList());
            // 更新ucUserRole表
            if (!CollectionUtils.isEmpty(successIds)) {
                ucUserRoleService.update(Wrappers.<UcUserRole>lambdaUpdate()
                        .in(UcUserRole::getUserId, successIds).set(UcUserRole::getFlag, REGISTER_FINISH_FLAG));
            }

            batchCount++;
            registerFailCount = registerFailCount + (param.getNumber() - details.size());
            registerSuccessCount = registerSuccessCount + details.size();
        } else {
            batchCount++;
            registerFailCount = registerFailCount + param.getNumber();
        }
        // 定时记录日志 随时了解当前进度
        if (batchCount == 1 || batchCount == 10 || batchCount % 2 == 0) {
            log.info("已注册成功：{}, 注册失败：{},耗时：{} s", registerSuccessCount, registerFailCount,
                    (System.currentTimeMillis() - begin) / 1000);
        }
    }

    private void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        for (; ; ) {
            if (executor.isTerminated()) {
                break;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
        }
    }

    private String getEmUserId(UcUserRole ucUser) {
        if (ucUser.getRoleId() == 1) {
            return "p" + ucUser.getUserId();
        }
        if (ucUser.getRoleId() == 2) {
            return "" + ucUser.getUserId();
        }
        if (ucUser.getRoleId() == 3) {
            return "a" + ucUser.getUserId();
        }
        log.error("数据异常，ucUser Role 异常：{}", ucUser);
        return null;
    }

    private Map<Long, Patient> getPatientMap(List<PatientPersonalDoctor> list) {
        Set<Long> patientIds = list.stream().map(PatientPersonalDoctor::getPatientId).collect(Collectors.toSet());
        List<Patient> patients = patientService.list(Wrappers.<Patient>lambdaQuery().in(Patient::getId, patientIds)
                .select(Patient::getId, Patient::getName, Patient::getHeadUrl,
                        Patient::getUcUserId, Patient::getNickName));
        Map<Long, Patient> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, i -> i));
        log.info("查询出{}条患者信息", patients.size());
        return patientMap;
    }

    public CommonResponse batchInitGroupPre() {
        log.info("开始预处理初始化创建群组");
        // 从医生患者关联表查询所有的关系 并创建群聊
        List<PatientPersonalDoctor> list = getToInitGroup();

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到符合条件的数据，结束初始化");
        }
        log.info("查询出{}条医患绑定关系数据，开始构建参数", list.size());

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);

        // 查询患者信息
        Map<Long, Patient> patientMap = getPatientMap(list);

        // 查询医生id与医助信息对应关系map
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 构建所有参数集合
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = buildCreateParams(list, doctorMap
                , patientMap, doctorIdToBsUserInfoMap);

        if (relations.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据, 没有需要创建的群组");
        }
        log.info("所有参数构造完成：总共需要创建群组数量：{}, 开始创建群组", relations.size());
        return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据。总共需要创建群组数量:" + relations.size());
    }

    private CreateGroupDTO buildCreateParam(Map<Long, BsUserInfo> doctorIdToBsUserInfoMap,
                                            PatientPersonalDoctor relation, Doctor doctor, Patient patient) {
        CreateGroupDTO dto = new CreateGroupDTO();
        // 群聊基本信息
        String patientName = !StringUtils.isEmpty(patient.getName()) ? patient.getName()
                : (!StringUtils.isEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + patient.getUcUserId());
        dto.setGroupName(doctor.getName() + "-" + patientName);
        dto.setDescription(dto.getGroupName() + "的医患群聊");
        dto.setCreateTime(relation.getCreateAt());

        // 设置群主信息
        GroupMemberDTO ownerInfo = new GroupMemberDTO().setUserId(doctor.getUcUserId())
                .setHeadUrl(doctorUrlPrefix + doctor.getHeadUrl()).setUsername(doctor.getName()).setIdentityType(1);
        dto.setOwnerInfo(ownerInfo).setOwner(doctor.getUcUserId());

        // 构建群成员list
        List<GroupMemberDTO> members = new ArrayList<>();
        dto.setGroupMembers(members);

        // 构建患者信息
        GroupMemberDTO patientMember = new GroupMemberDTO();
        patientMember.setIdentityType(0).setUserId(patient.getUcUserId())
                .setHeadUrl(patient.getHeadUrl()).setUsername(patientName);
        members.add(patientMember);

        // 如果授权了医助，需要将医助加入， 构建医生助理信息
        if (relation.getAuthorizeStatus() == 1) {
            BsUserInfo bsUserInfo = doctorIdToBsUserInfoMap.get(relation.getDoctorId());
            if (bsUserInfo != null) {
                GroupMemberDTO assistantMember = new GroupMemberDTO();
                assistantMember.setIdentityType(Constant.IDENTITY_TYPE.BD).setUsername(bsUserInfo.getUserName())
                        .setUserId(bsUserInfo.getUcUserId());
                members.add(assistantMember);
            } else {
                log.error("未查询到医生授权的医助, doctorId={}", relation.getDoctorId());
            }
        }
        return dto;
    }

    private Map<Long, BsUserInfo> getDoctorIdToBsUserInfoMap(Set<Long> doctorIds) {
        // 查询医生和医助关系
        List<BsUserDoctor> bsUserDoctors = bsUserDoctorService.list(Wrappers.<BsUserDoctor>lambdaQuery()
                .eq(BsUserDoctor::getUdStatus, 0).in(BsUserDoctor::getDoctorId, doctorIds)
                .select(BsUserDoctor::getBusinessId, BsUserDoctor::getDoctorId));
        log.info("查询出医生和医助对应关系数据{}条", bsUserDoctors.size());

        // 存在一个医生对应多个医助的脏数据，转成doctorIdToBsIdMap会报错，所以将脏数据处理掉
        List<Long> bsDoctorIds = bsUserDoctors.stream().map(BsUserDoctor::getDoctorId).collect(Collectors.toList());
        Set<Long> bsDoctorIdsSet = new HashSet<>(bsDoctorIds);

        if (bsDoctorIds.size() != bsDoctorIdsSet.size()) {
            // 如果size不同，说明有脏数据  找出脏数据(总数据 - 去重后的数据 = 脏数据 脏数据继续去重得到repeatDoctorsIds)，并记录错误日志
            bsDoctorIdsSet.forEach(i -> bsDoctorIds.remove(i));
            Set<Long> repeatDoctorsIds = new HashSet<>(bsDoctorIds);
            log.error("存在脏数据，一个医生对应多个医生助理，doctorIds：{}", repeatDoctorsIds);
            bsDoctorIdsSet.removeAll(bsDoctorIds);
        }
        log.info("过滤后共计{}条医生和医助对应关系数据", bsDoctorIdsSet.size());

        // 查询医生助理具体信息
        Map<Long, Long> doctorIdToBsIdMap = bsUserDoctors.stream().filter(i -> bsDoctorIdsSet.contains(i.getDoctorId()))
                .collect(Collectors.toMap(BsUserDoctor::getDoctorId, BsUserDoctor::getBusinessId));

        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = new HashMap<>();
        Map<Long, BsUserInfo> bsUserInfoMap = new HashMap<>();
        // 查询所有要用到的bsInfo信息
        Set<Long> bsUserIds = new HashSet<>(doctorIdToBsIdMap.values());
        if (!CollectionUtils.isEmpty(bsUserIds)) {
            List<BsUserInfo> bsUserInfos = bsUserInfoService.list(Wrappers.<BsUserInfo>lambdaQuery().in(BsUserInfo::getId, bsUserIds)
                    .select(BsUserInfo::getId, BsUserInfo::getUserName, BsUserInfo::getUcUserId));
            bsUserInfoMap = bsUserInfos.stream().collect(Collectors.toMap(BsUserInfo::getId, i -> i));
            log.info("查询出{}条医助具体信息", bsUserInfos.size());
        }
        for (Map.Entry<Long, Long> entry : doctorIdToBsIdMap.entrySet()) {
            BsUserInfo bsUserInfo = bsUserInfoMap.get(entry.getValue());
            doctorIdToBsUserInfoMap.put(entry.getKey(), bsUserInfo);
        }
        return doctorIdToBsUserInfoMap;
    }

    private Map<PatientPersonalDoctor, CreateGroupDTO> buildCreateParams(List<PatientPersonalDoctor> list,
                                                                         Map<Long, Doctor> doctorMap,
                                                                         Map<Long, Patient> patientMap,
                                                                         Map<Long, BsUserInfo> doctorIdToBsUserInfoMap) {
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = new HashMap<>();
        for (PatientPersonalDoctor relation : list) {
            Doctor doctor = doctorMap.get(relation.getDoctorId());
            Patient patient = patientMap.get(relation.getPatientId());
            if (doctor == null || patient == null || doctor.getUcUserId() == null || patient.getUcUserId() == null) {
                log.error("医生、患者或其对应的用户中心id为空,relation:{}", relation);
                continue;
            }
            // 构建群主信息
            CreateGroupDTO dto = buildCreateParam(doctorIdToBsUserInfoMap, relation, doctor, patient);
            relations.put(relation, dto);
        }
        return relations;
    }

    public CommonResponse batchInitGroup() {
        long begin = System.currentTimeMillis();
        log.info("开始处理初始化创建群组");
        // 从医生患者关联表查询所有的关系 并创建群聊
        List<PatientPersonalDoctor> list = getToInitGroup();

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到符合条件的数据，结束初始化");
        }
        log.info("查询出{}条医患绑定关系数据，开始构建参数", list.size());

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);

        // 查询患者信息
        Map<Long, Patient> patientMap = getPatientMap(list);

        // 查询医生id与医助信息对应关系map
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 构建所有参数集合
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = buildCreateParams(list, doctorMap
                , patientMap, doctorIdToBsUserInfoMap);

        if (relations.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据, 没有需要创建的群组");
        }
        log.info("所有参数构造完成：总共需要创建群组数量：{}, 开始创建群组", relations.size());

        // 初始化统计数量 以及创建线程池
        groupSuccessCount = 0;
        groupFailCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(20);
        for (Map.Entry<PatientPersonalDoctor, CreateGroupDTO> entry : relations.entrySet()) {
            executor.execute(() -> {
                executeCreateGroup(begin, entry);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化创建群组:所有创建群组线程执行结束，总共需要创建群组:" + relations.size()
                + ",成功创建群组:" + groupSuccessCount + ",失败:" + groupFailCount + ",耗时:"
                + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

    private List<PatientPersonalDoctor> getToInitGroup() {
        return patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                        .eq(PatientPersonalDoctor::getFlag, 61)
                        .gt(PatientPersonalDoctor::getUcPatientId, EMPTY_FLAG)
                        .gt(PatientPersonalDoctor::getUcDoctorId, EMPTY_FLAG)
                //.last("limit 100")     // 测试小数据量
        );
    }

    private Map<Long, Doctor> getDoctorMap(Set<Long> doctorIds) {
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery().in(Doctor::getId, doctorIds)
                .select(Doctor::getId, Doctor::getName, Doctor::getHeadUrl, Doctor::getUcUserId));
        Map<Long, Doctor> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, i -> i));
        log.info("查询出{}条医生信息", doctors.size());
        return doctorMap;
    }

    private void executeCreateGroup(long begin, Map.Entry<PatientPersonalDoctor, CreateGroupDTO> entry) {
        // 令牌桶限速
        rateLimiter.acquire();
        CommonResponse<CreateGroupVO> response = null;
        try {
            response = groupService.initCreateGroup(entry.getValue());
        } catch (Exception e) {
            log.error("创建群聊异常：入参:{}, msg:{}", entry.getValue(), e.getMessage());
        }
        if (response != null && response.isSuccess()) {
            patientPersonalDoctorService.update(Wrappers.<PatientPersonalDoctor>lambdaUpdate()
                    .eq(PatientPersonalDoctor::getPatientId, entry.getKey().getPatientId())
                    .eq(PatientPersonalDoctor::getDoctorId, entry.getKey().getDoctorId())
                    .set(PatientPersonalDoctor::getFlag, 32));
            groupSuccessCount++;
            if (groupSuccessCount % 10 == 0) {
                log.info("已成功创建群组：{}, 创建失败：{}, 耗时：{} s", groupSuccessCount, groupFailCount
                        , (System.currentTimeMillis() - begin) / 1000);
            }
        } else {
            groupFailCount++;
            if (groupFailCount == 1 || groupFailCount == 100 || groupFailCount == 500 || groupFailCount == 1000
                    || groupFailCount == 10000 || groupFailCount % 10 == 0) {
                log.info("已成功创建群组：{}, 创建失败：{}，耗时：{} s", groupSuccessCount, groupFailCount,
                        (System.currentTimeMillis() - begin) / 1000);
            }
        }
    }


    /**
     * =======================处理线上数据接口开始===============================================
     **/

    /*@Override
    public CommonResponse batchInitMsgTemplate() {
        // 查询所有数据
        List<DrQuickReply> list = quickReplyService.list();
        // 找到doctorId和ucId的关系map
        Set<Long> doctorIdSet = list.stream().map(DrQuickReply::getDoctorId).collect(Collectors.toSet());
        Map<Long, Long> map = getDoctorIdToUcDoctorIdMap(doctorIdSet);

        List<ImMsgTemplate> msgTemplates = new ArrayList<>();
        // 拼接成新的数据
        for (DrQuickReply reply : list) {
            Long ucDoctorId = map.get(reply.getDoctorId());
            if (ucDoctorId == null) {
                log.error("未查询到ucDoctorId, doctorId={}", reply.getDoctorId());
                continue;
                //return CommonResponse.fail("存在没有ucDoctorId的数据，doctorId=" + reply.getDoctorId());
            }
            ImMsgTemplate imMsgTemplate = new ImMsgTemplate();
            imMsgTemplate.setId(reply.getId());
            imMsgTemplate.setContent(reply.getContent());
            imMsgTemplate.setUserId(ucDoctorId);
            // 全都是医生
            imMsgTemplate.setTemplateType(1);
            imMsgTemplate.setSequence(10);
            imMsgTemplate.setCreatedAt(reply.getCreatedAt());
            // 修改时间貌似为空
            imMsgTemplate.setChangedAt(reply.getChangedAt() == null ? reply.getCreatedAt() : reply.getChangedAt());
            imMsgTemplate.setCreatedBy(1L);
            imMsgTemplate.setChangedBy(1L);
            imMsgTemplate.setDeleteFlag(false);
            msgTemplates.add(imMsgTemplate);
        }

        if (!CollectionUtils.isEmpty(msgTemplates)) {
            int count = 0;
            for (int i = 0; i < msgTemplates.size(); i += 500) {
                count += 500;
                int end = Math.min(count, msgTemplates.size());
                msgTemplateService.saveBatch(msgTemplates.subList(count - 500, end));
            }
            log.info("成功插入数据到imMsgTemplate {} 条", msgTemplates.size());
        }
        return CommonResponse.success();
    }

    private Map<Long, Long> getDoctorIdToUcDoctorIdMap(Set<Long> doctorIdSet) {
        if (CollectionUtils.isEmpty(doctorIdSet)) {
            return new HashMap<>();
        }
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                .in(Doctor::getId, doctorIdSet).select(Doctor::getId, Doctor::getUcUserId));
        doctors = doctors.stream().filter(i -> i.getUcUserId() != null).collect(Collectors.toList());

        return doctors.stream().collect(Collectors.toMap(Doctor::getId, Doctor::getUcUserId));
    }

    private Map<Long, Long> getPatientIdToUcPatientIdMap(Set<Long> patientIdSet) {
        if (CollectionUtils.isEmpty(patientIdSet)) {
            return new HashMap<>();
        }
        List<Patient> patients = patientService.list(Wrappers.<Patient>lambdaQuery()
                .in(Patient::getId, patientIdSet).select(Patient::getId, Patient::getUcUserId));
        patients = patients.stream().filter(i -> i.getUcUserId() != null).collect(Collectors.toList());

        return patients.stream().collect(Collectors.toMap(Patient::getId, Patient::getUcUserId));
    }

    @Override
    public CommonResponse batchInitCuring() {
        // 发送消息给医生 （问诊中）
        // 查询正在问诊中的数据
        List<CureConsult> list = cureConsultService.list(Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getConsultStatus, 1)
                .select(CureConsult::getGroupId, CureConsult::getDoctorId, CureConsult::getPatientId));
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("没有需要处理的数据");
        }
        log.info("查询到{}条需要正在问诊中的数据", list.size());
        int count = 0;
        for (CureConsult cureConsult : list) {
            // 查询患者的最后一条记录  to = groupId   from = patient
            Query query = new Query();
            query.fields().include("groupId").include("payload").include("msgType");
            query.addCriteria(Criteria.where("to").is(cureConsult.getGroupId()).and("from")
                    .is(String.valueOf(cureConsult.getPatientId())));
            query.with(Sort.by(Sort.Order.desc("_id"))).limit(1);
            ChatRecord record = mongoTemplate.findOne(query, ChatRecord.class);
            String sendTxt = "你好";
            if (record != null && record.getMsgType().equals(MsgTypeEnum.TXT.getBusinessType())) {
                // 如果最后一条消息是文本消息  则直接帮患者重新发送这条消息
                if (record.getPayload().getBodies().get(0).get("msg") != null) {
                    sendTxt = record.getPayload().getBodies().get(0).get("msg").toString();
                    count++;
                }
            }
            String emUserId = UserUtil.getEmUserId(cureConsult.getPatientId(), UserTypeEnum.PATIENT);
            messageManager.sendTextMessageToGroup(emUserId, cureConsult.getGroupId(), sendTxt);
        }

        return CommonResponse.success("处理完成，已发送" + list.size() + "条消息问诊消息，其中" + count + "条 患者有文本的消息");
    }

    @Override
    public CommonResponse batchInitCureConsult() {
        log.info("开始处理初始化问诊表");
        long begin = System.currentTimeMillis();
        // 查询已处理的id
        List<CureConsult> exists = cureConsultService.list(Wrappers.<CureConsult>lambdaQuery().select(CureConsult::getId));
        List<Long> existIds = exists.stream().map(CureConsult::getId).collect(Collectors.toList());
        // 查询所有数据
        LambdaQueryWrapper<ConsultSession> query = Wrappers.<ConsultSession>lambdaQuery();
        if (!CollectionUtils.isEmpty(existIds)) {
            query.notIn(ConsultSession::getId, existIds);
        }
        List<ConsultSession> list = consultSessionService.list(query);
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到需要处理的问诊数据");
        }
        log.info("查询到要出来的问诊表数据：{}", list.size());
        // 查询doctorId和ucId的关系map
        Set<Long> doctorIdSet = list.stream().map(ConsultSession::getDoctorId).collect(Collectors.toSet());
        Map<Long, Long> doctorMap = getDoctorIdToUcDoctorIdMap(doctorIdSet);

        // 查询patientId和ucId的关系map
        Set<Long> patientIdSet = list.stream().map(ConsultSession::getPatientId).collect(Collectors.toSet());
        Map<Long, Long> patientMap = getPatientIdToUcPatientIdMap(patientIdSet);

        // 查询所有的groupId和对应的医生及患者的对应关系  key: ucDoctorId + ucPatientId  value : groupId
        Map<String, String> ownerPatientToGroupIdMap = getOwnerPatientToGroupIdMap();

        List<DrMessageConsultOrder> orders = messageConsultOrderService.list(Wrappers.<DrMessageConsultOrder>lambdaQuery()
                .select(DrMessageConsultOrder::getConsultSessionId, DrMessageConsultOrder::getStatus)
                .isNotNull(DrMessageConsultOrder::getConsultSessionId));

        Map<Long, Integer> idToStatusMap = orders.stream()
                .collect(Collectors.toMap(DrMessageConsultOrder::getConsultSessionId, DrMessageConsultOrder::getStatus));

        List<CureConsult> params = new ArrayList<>();

        int total = 0;
        List<CureConsult> toPayCureConsults = new ArrayList<>();
        List<CureConsult> curingConsults = new ArrayList<>();
        for (ConsultSession consultSession : list) {
            Long ucDoctorId = doctorMap.get(consultSession.getDoctorId());
            Long ucPatientId = patientMap.get(consultSession.getPatientId());
            String groupId = ownerPatientToGroupIdMap.get("" + ucDoctorId + ucPatientId);
            if (ucDoctorId == null) {
                log.error("未 查询到");
            }
            // 问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除
            Integer status = idToStatusMap.get(consultSession.getId());
            if (status == 4) {
                status = 3;
            }
            // 此处处理异常数据，大于一天时，改为已结束  待支付改为已取消
            if (status == 0) {
                if (System.currentTimeMillis() - consultSession.getStartTime().getTime() > 1000 * 3600 * 24) {
                    status = 3;
                }
            }
            // 进行中改为已结束
            if (status == 1) {
                if (System.currentTimeMillis() - consultSession.getStartTime().getTime() > 1000 * 3600 * 24) {
                    status = 2;
                }
            }

            CureConsult cureConsult = new CureConsult();
            cureConsult.setId(consultSession.getId());
            cureConsult.setCreatedAt(consultSession.getStartTime());
            cureConsult.setChangedAt(consultSession.getEndTime());
            cureConsult.setDeleteFlag(false);
            cureConsult.setChangedBy(666L);
            cureConsult.setCreatedBy(consultSession.getRelation() == 0 ? ucPatientId : ucDoctorId);
            cureConsult.setDoctorId(ucDoctorId)
                    .setPatientId(ucPatientId)
                    .setGroupId(groupId)
                    .setStartTime(consultSession.getStartTime())
                    .setEndTime(consultSession.getEndTime())
                    .setPrice(consultSession.getCost())
                    .setCreatorType(consultSession.getRelation())
                    .setFree(consultSession.getCostType())
                    // 问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3已取消
                    .setConsultStatus(status)
                    .setConsultType(0);

            params.add(cureConsult);

            if (status == 0) {
                toPayCureConsults.add(cureConsult);
            }
            if (status == 1) {
                curingConsults.add(cureConsult);
            }
            if (params.size() >= 10000) {
                cureConsultService.saveBatch(params);
                total += params.size();
                log.info("问诊表:保存{}条数据，总共保存{}条数据，总耗时:{} s", params.size(), total,
                        (System.currentTimeMillis() - begin) / 1000);
                params.clear();
            }
        }
        if (!CollectionUtils.isEmpty(params)) {
            cureConsultService.saveBatch(params);
            total += params.size();
            log.info("问诊表:保存{}条数据，总共保存{}条数据，总耗时:{} s", params.size(), total,
                    (System.currentTimeMillis() - begin) / 1000);
            params.clear();
        }

        log.info("问诊表处理完成，总共迁移数据：{}，总耗时:{} s", total, (System.currentTimeMillis() - begin) / 1000);

        // 初始话问诊订单表
        initCureConsultOrder();

        // 处理待支付的，存redis, 发送支付链接  以及 预问诊mq
        initToPayConsults(toPayCureConsults);

        // 处理进行中的 存redis, 发问诊mq
        initCuringConsult(curingConsults);

        return CommonResponse.success();
    }

    private void initCureConsultOrder() {
        log.info("开始处理初始化问诊订单表，只处理支付金额大于0的部分");
        long begin = System.currentTimeMillis();
        // 查询已处理的id
        List<CureConsultOrder> exists = cureConsultOrderService.list(Wrappers.<CureConsultOrder>lambdaQuery()
                .select(CureConsultOrder::getId));
        List<Long> existIds = exists.stream().map(CureConsultOrder::getId).collect(Collectors.toList());
        // 查询所有数据
        LambdaQueryWrapper<DrMessageConsultOrder> query = Wrappers.<DrMessageConsultOrder>lambdaQuery()
                .ne(DrMessageConsultOrder::getPrice, 0);
        if (!CollectionUtils.isEmpty(existIds)) {
            query.notIn(DrMessageConsultOrder::getId, existIds);
        }
        List<DrMessageConsultOrder> list = messageConsultOrderService.list(query);
        if (CollectionUtils.isEmpty(list)) {
            log.info("未查询到需要处理的问诊订单表");
            return;
        }
        log.info("查询到需要出来的问诊订单表数量：{}", list.size());

        List<ServicePayInfo> payInfos = servicePayInfoService.list(Wrappers.<ServicePayInfo>lambdaQuery()
                .select(ServicePayInfo::getOrderSn, ServicePayInfo::getPayTime).isNotNull(ServicePayInfo::getPayTime));
        Map<String, Date> timeMap = payInfos.stream()
                .collect(Collectors.toMap(ServicePayInfo::getOrderSn, ServicePayInfo::getPayTime));

        List<CureConsultOrder> params = new ArrayList<>();
        int total = 0;
        for (DrMessageConsultOrder order : list) {
            CureConsultOrder cureConsultOrder = new CureConsultOrder();
            cureConsultOrder.setId(order.getId());
            cureConsultOrder.setConsultId(order.getConsultSessionId());
            cureConsultOrder.setOrderNo(order.getOrderSn());
            cureConsultOrder.setDiscountAmount(0);
            cureConsultOrder.setPayStatus(getPayStatus(order.getPayStatus()));
            cureConsultOrder.setPayTime(timeMap.get(order.getOrderSn()));
            cureConsultOrder.setPayWay(0);
            cureConsultOrder.setShouldPayAmount(order.getPrice());
            cureConsultOrder.setDeleteFlag(false);
            cureConsultOrder.setCreatedAt(order.getCreatedAt());
            cureConsultOrder.setChangedAt(order.getChangedAt());
            cureConsultOrder.setChangedBy(666L);
            cureConsultOrder.setCreatedBy(666L);

            params.add(cureConsultOrder);
            if (params.size() >= 10000) {
                cureConsultOrderService.saveBatch(params);
                total += params.size();
                log.info("问诊订单表:保存{}条数据，总共保存{}条数据，总耗时:{} s", params.size(), total,
                        (System.currentTimeMillis() - begin) / 1000);
                params.clear();
            }
        }
        if (!CollectionUtils.isEmpty(params)) {
            cureConsultOrderService.saveBatch(params);
            total += params.size();
            log.info("问诊订单表:保存{}条数据，总共保存{}条数据，总耗时:{} s", params.size(), total,
                    (System.currentTimeMillis() - begin) / 1000);
            params.clear();
        }
        log.info("问诊订单表处理完成，总共迁移数据：{}，总耗时:{} s", total, (System.currentTimeMillis() - begin) / 1000);
    }

    private Integer getPayStatus(Integer payStatus) {
        switch (payStatus) {
            // 原:支付状态:1:待支付;2支付成功;3:支付失败;4:支付中;5:关闭5;6退款
            // 现在：支付状态：0待支付、1支付失败、2支付成功、3取消支付
            case 1:
                return 0;
            case 2:
                return 2;
            case 3:
                return 1;
            case 4:
                return 0;
            case 5:
                return 3;
            case 6:
                return 6;
            case 8:
                return 3;
            default:
                log.error("异常数据：payStatus={}", payStatus);
                return null;
        }
    }

    private void initCuringConsult(List<CureConsult> curingConsults) {
        // 处理进行中的 存redis, 发问诊mq
    }

    private void initToPayConsults(List<CureConsult> toPayCureConsults) {
        // 处理待支付的，存redis, 发送支付链接  以及 预问诊mq

    }

    @Override
    public CommonResponse initMongo() {
        // 创建一条数据 imGroup
        GroupMember ownerInfo = new GroupMember().setUserId(1L).setUsername("帮主").setHeadUrl("http").setIdentityType(1);
        GroupMember member = new GroupMember().setUserId(2L).setUsername("长老").setHeadUrl("http:").setIdentityType(0);
        ImGroup group = new ImGroup();
        group.setGroupId("1").setDescription("描述").setGroupBusinessId("1").setGroupType(1).setCreateTime(new Date())
                .setOwner(1L).setMaxMembers(50).setGroupName("测试数据").setOwnerInfo(ownerInfo)
                .setGroupMembers(Arrays.asList(member));
        mongoTemplate.save(group, COLLECTION_IM_GROUP);

        // 创建chatRecord
        PayLoad payLoad = new PayLoad();
        payLoad.setFrom("admin");
        payLoad.setTo("admin");
        Map<String, Object> map = new HashMap<>();
        map.put("type", "txt");
        map.put("content", "测试一下拉");
        payLoad.setBodies(Arrays.asList(map));
        ChatRecord chatRecord = new ChatRecord().set_id("1").setFrom("admin").setMsgId(1L).setTo("admin")
                .setChat_type("chatgroup").setMsgType(1).setTimestamp(222L).setMsgStatus(0).setPayload(payLoad);
        mongoTemplate.save(chatRecord, COLLECTION_IM_CHAT_RECORD);

        return CommonResponse.success("成功创建2张表，每张表插入1条记录");
    }

    @Override
    public CommonResponse clearMongoData() {
        mongoTemplate.remove(Query.query(Criteria.where("groupId").is("1")), ImGroup.class);
        mongoTemplate.remove(Query.query(Criteria.where("_id").is("1")), ChatRecord.class);

        return CommonResponse.success("已删除数据");
    }

    @Override
    public CommonResponse updateUcUserFlag(Integer flag) {
        // 更新状态
        if (flag != 0 && flag != 1) {
            return CommonResponse.fail("参数错误");
        }
        int count = ucUserService.count(Wrappers.<UcUser>lambdaQuery().eq(UcUser::getFlag, flag == 0 ? 1 : 0));
        ucUserService.update(Wrappers.<UcUser>lambdaUpdate().set(UcUser::getFlag, flag));
        return CommonResponse.success("已将" + count + "条数据重置状态为" + (flag == 0 ? "未注册" : "完成注册"));
    }

    @Override
    public CommonResponse updatePatientPersonDoctorFlag(Integer flag) {
        // 更新状态
        if (flag != 0 && flag != 1) {
            return CommonResponse.fail("参数错误");
        }
        int count = patientPersonalDoctorService.count(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getFlag, flag == 0 ? 1 : 0));
        patientPersonalDoctorService.update(Wrappers.<PatientPersonalDoctor>lambdaUpdate()
                .set(PatientPersonalDoctor::getFlag, flag));
        return CommonResponse.success("已将" + count + "条数据重置状态为" + (flag == 0 ? "未创建群组" : "完成创建群组"));
    }

    @Override
    public CommonResponse updateUcUserRole(Integer flag) {
        ucUserRoleService.update(Wrappers.<UcUserRole>lambdaUpdate().set(UcUserRole::getFlag, flag));
        return CommonResponse.success("处理成功");
    }

    *//**
     * 初始化ucUser表的flag字段以及patient_personal_doctor的flag
     *
     * @return
     *//*
    public CommonResponse rollbackOrigin() {
        // 初始化ucUser表的flag字段以及patient_personal_doctor的flag 为0
        ucUserRoleService.update(Wrappers.<UcUserRole>lambdaUpdate().set(UcUserRole::getFlag, EMPTY_FLAG));

        patientPersonalDoctorService.update(Wrappers.<PatientPersonalDoctor>lambdaUpdate()
                .set(PatientPersonalDoctor::getFlag, EMPTY_FLAG));

        return CommonResponse.success("已将ucUserRole和patientPersonalDoctor表flag字段全部更新为0");
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    public CommonResponse batchInitUcUsersPre() {
        log.info("开始预处理初始化环信注册");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery().eq(UcUserRole::getFlag, EMPTY_FLAG)
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());
        List<RegisterParam> requestParams = getRegisterParams(list, userMap);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        int maxLength = 0;
        for (RegisterParam requestParam : requestParams) {
            maxLength = Math.max(maxLength, requestParam.getParam().length());
        }
        System.out.println(maxLength);
        return CommonResponse.success("总共需要注册环信数量：" + list.size() + ",需要批量处理总次数:" + requestParams.size());
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置30 限速配置50/s
     *
     * @return
     *//*
    public CommonResponse batchInitUcUserRoles() {
        long begin = System.currentTimeMillis();
        log.info("开始处理初始化环信注册");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery().eq(UcUserRole::getFlag, EMPTY_FLAG)
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());

        List<RegisterParam> requestParams = getRegisterParams(list, userMap);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        log.info("参数构建完成：总共需要注册数量：{}，需要批量注册环信数量：{}, 开始批量注册", list.size(), requestParams.size());

        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (RegisterParam param : requestParams) {
            executor.execute(() -> {
                executeRegister(begin, param);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化环信注册,所有注册环信线程执行结束,注册成功数:" + registerSuccessCount
                + ",注册失败数:" + registerFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

    @Override
    public CommonResponse initRepairRegister() {
        List<Patient> patientList = patientService.list(Wrappers.<Patient>lambdaQuery().eq(Patient::getFlag, 31)
                .select(Patient::getId, Patient::getUcUserId, Patient::getName, Patient::getNickName));
        log.info("查询出要处理的数量为{}", patientList.size());

        List<RegisterParam> patientParam = new ArrayList<>();
        JSONArray patientArray = new JSONArray();
        for (int i = 0; i < patientList.size(); i++) {
            Patient patient = patientList.get(i);
            JSONObject json = new JSONObject();
            if (patient.getUcUserId() == null || patient.getUcUserId() == 0) {
                log.error("ucId为空，异常，{}", patient);
                continue;
            }

            String emUserId = "p" + patient.getUcUserId();
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(patient.getName()) ? patient.getName() : patient.getNickName());
            patientArray.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (patientArray.size() >= batchNumber || i == patientList.size() - 1) {
                String param = JSONArray.toJSONString(patientArray);
                patientParam.add(new RegisterParam().setParam(param).setNumber(patientArray.size()));
                patientArray.clear();
            }
        }
        log.info("开始处理患者注册：{}条数据, 共{}批处理", patientList.size(), patientParam.size());
        dealResisterTemp(patientParam);
        log.info("结束处理患者注册：{}条数据, 共{}批处理", patientList.size(), patientParam.size());
        return CommonResponse.success("处理完成");
    }

    @Override
    public CommonResponse updateFlag() {
        int count = 0;
        List<Patient> patientList = patientService.list(Wrappers.<Patient>lambdaQuery().eq(Patient::getFlag, 31)
                .select(Patient::getId, Patient::getUcUserId, Patient::getName, Patient::getNickName));
        Set<Long> ucPatientIdSet = patientList.stream().map(Patient::getUcUserId).collect(Collectors.toSet());

        Set<Long> toRegisterIds = new HashSet<>();
        for (Long ucPatientId : ucPatientIdSet) {
            CommonResponse<EMUser> one = imUserManager.getOne(ucPatientId.toString(), UserTypeEnum.PATIENT);
            if (one.getData() != null) {
                count++;
                patientService.update(Wrappers.<Patient>lambdaUpdate().eq(Patient::getUcUserId, ucPatientId)
                        .eq(Patient::getFlag, 31).set(Patient::getFlag, 32));
            } else {
                toRegisterIds.add(ucPatientId);
            }
        }
        log.info("已更新{}条记录", count);

        if (!CollectionUtils.isEmpty(toRegisterIds)) {
            initRepairRegisterTemp(toRegisterIds);
        }
        return CommonResponse.success();
    }

    private void initRepairRegisterTemp(Set<Long> toRegisterIds) {
        log.info("带有待处理，继续处理，数量{}", toRegisterIds.size());
        List<Patient> patientList = patientService.list(Wrappers.<Patient>lambdaQuery().eq(Patient::getFlag, 31)
                .in(Patient::getUcUserId, toRegisterIds)
                .select(Patient::getId, Patient::getUcUserId, Patient::getName, Patient::getNickName));
        log.info("查询出要处理的数量为{}", patientList.size());

        List<RegisterParam> patientParam = new ArrayList<>();
        JSONArray patientArray = new JSONArray();
        for (int i = 0; i < patientList.size(); i++) {
            Patient patient = patientList.get(i);
            JSONObject json = new JSONObject();
            if (patient.getUcUserId() == null || patient.getUcUserId() == 0) {
                log.error("ucId为空，异常，{}", patient);
                continue;
            }

            String emUserId = "p" + patient.getUcUserId();
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(patient.getName()) ? patient.getName() : patient.getNickName());
            patientArray.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (patientArray.size() >= batchNumber || i == patientList.size() - 1) {
                String param = JSONArray.toJSONString(patientArray);
                patientParam.add(new RegisterParam().setParam(param).setNumber(patientArray.size()));
                patientArray.clear();
            }
        }
        log.info("开始处理患者注册：{}条数据, 共{}批处理", patientList.size(), patientParam.size());
        dealResisterTemp(patientParam);
        log.info("结束处理患者注册：{}条数据, 共{}批处理", patientList.size(), patientParam.size());
    }

    @Override
    public CommonResponse addRegister() {
        long begin = System.currentTimeMillis();
        log.info("开始处理初始化环信注册");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> listNoFilter = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery()
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));

        Query query = new Query();
        query.fields().include("owner").include("groupBusinessId");
        List<ImGroup> groups = mongoTemplate.find(query, ImGroup.class);
        Set<Long> ownerSet = groups.stream().map(ImGroup::getOwner).collect(Collectors.toSet());
        Set<String> patientSet = groups.stream().map(ImGroup::getGroupBusinessId).collect(Collectors.toSet());
        List<UcUserRole> list = listNoFilter.stream().filter(i -> {
            // 患者时
            if (i.getRoleId() == 1) {
                return !patientSet.contains("" + i.getUserId());
            }
            // 医生时
            if (i.getRoleId() == 2) {
                return !ownerSet.contains(i.getUserId());
            }
            // 医助返回true
            return true;
        }).collect(Collectors.toList());


        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());

        List<RegisterParam> requestParams = getRegisterParams(list, userMap);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        log.info("参数构建完成：总共需要注册数量：{}，需要批量注册环信数量：{}, 开始批量注册", list.size(), requestParams.size());

        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (RegisterParam param : requestParams) {
            executor.execute(() -> {
                executeRegister(begin, param);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化环信注册,所有注册环信线程执行结束,注册成功数:" + registerSuccessCount
                + ",注册失败数:" + registerFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

    @Override
    public CommonResponse repairRegister() {
        // List<Long> list2 = ucUserRoleMapper.getRepairUserId();
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));

        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery()
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));

        List<UcUserRole> toDealList = new ArrayList<>();
        Map<Long, List<UcUserRole>> map = list.stream().collect(Collectors.groupingBy(UcUserRole::getUserId));
        for (List<UcUserRole> value : map.values()) {
            if (value.size() > 1) {
                toDealList.addAll(value);
            }
        }
        log.info("查询出需要处理的数据{}条", toDealList.size());
        // 1    患者
        // 2	医生
        // 3	医助
        List<UcUserRole> patientList = toDealList.stream().filter(i -> i.getRoleId() == 1).collect(Collectors.toList());
        List<UcUserRole> doctorList = toDealList.stream().filter(i -> i.getRoleId() == 2).collect(Collectors.toList());
        List<UcUserRole> assistantList = toDealList.stream().filter(i -> i.getRoleId() == 3).collect(Collectors.toList());

        List<RegisterParam> patientParam = new ArrayList<>();
        JSONArray patientArray = new JSONArray();

        for (int i = 0; i < patientList.size(); i++) {
            UcUserRole ucUserRole = patientList.get(i);
            UcUser ucUser = userMap.get(ucUserRole.getUserId());
            JSONObject json = new JSONObject();

            String emUserId = "p" + ucUserRole.getUserId();
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(ucUser.getRealName()) ? ucUser.getRealName() : ucUser.getNickname());
            patientArray.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (patientArray.size() >= batchNumber || i == patientList.size() - 1) {
                String param = JSONArray.toJSONString(patientArray);
                patientParam.add(new RegisterParam().setParam(param).setNumber(patientArray.size()));
                patientArray.clear();
            }
        }
        log.info("开始处理患者注册：{}条数据, 共{}批处理", patientList.size(), patientParam.size());
        dealResister(patientParam, 1);
        log.info("结束处理患者注册：{}条数据, 共{}批处理", patientList.size(), patientParam.size());

        List<RegisterParam> assistantParam = new ArrayList<>();
        JSONArray assistantArray = new JSONArray();
        for (int i = 0; i < assistantList.size(); i++) {
            UcUserRole ucUserRole = assistantList.get(i);
            UcUser ucUser = userMap.get(ucUserRole.getUserId());
            JSONObject json = new JSONObject();

            String emUserId = "a" + ucUserRole.getUserId();
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(ucUser.getRealName()) ? ucUser.getRealName() : ucUser.getNickname());
            assistantArray.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (assistantArray.size() >= batchNumber || i == assistantList.size() - 1) {
                String param = JSONArray.toJSONString(assistantArray);
                assistantParam.add(new RegisterParam().setParam(param).setNumber(assistantArray.size()));
                assistantArray.clear();
            }
        }

        log.info("开始处理医助注册：{}条数据, 共{}批处理", assistantList.size(), assistantParam.size());
        dealResister(assistantParam, 3);
        log.info("结束处理医助注册：{}条数据, 共{}批处理", assistantList.size(), assistantParam.size());

        List<RegisterParam> doctorParam = new ArrayList<>();
        JSONArray doctorArray = new JSONArray();
        for (int i = 0; i < doctorList.size(); i++) {
            UcUserRole ucUserRole = doctorList.get(i);
            UcUser ucUser = userMap.get(ucUserRole.getUserId());
            JSONObject json = new JSONObject();

            String emUserId = "" + ucUserRole.getUserId();
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(ucUser.getRealName()) ? ucUser.getRealName() : ucUser.getNickname());
            doctorArray.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (doctorArray.size() >= batchNumber || i == doctorList.size() - 1) {
                String param = JSONArray.toJSONString(doctorArray);
                doctorParam.add(new RegisterParam().setParam(param).setNumber(doctorArray.size()));
                doctorArray.clear();
            }
        }

        log.info("开始处理医生注册：{}条数据, 共{}批处理", doctorList.size(), doctorParam.size());
        dealResister(doctorParam, 2);
        log.info("结束处理医生注册：{}条数据, 共{}批处理", doctorList.size(), doctorParam.size());


        return CommonResponse.success();
    }

    private void dealResisterTemp(List<RegisterParam> params) {
        long begin = System.currentTimeMillis();
        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(20);
        for (RegisterParam param : params) {
            executor.execute(() -> {
                executeRegisterTemp2(begin, param);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);
    }

    private void dealResister(List<RegisterParam> params, Integer type) {
        long begin = System.currentTimeMillis();
        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(20);
        for (RegisterParam param : params) {
            executor.execute(() -> {
                executeRegisterTemp(begin, param, type);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);
    }

    *//**
     * 线程池中处理环信注册
     *
     * @param begin
     * @param param
     *//*
    private void executeRegisterTemp(long begin, RegisterParam param, Integer type) {
        // 令牌桶限速
        rateLimiter.acquire();
        CommonResponse<String> response = emUtils.synSendPost("users", param.getParam());
        if (response.isSuccess()) {
            BatchRegisterResponse result = JSONObject.parseObject(response.getData(), BatchRegisterResponse.class);
            List<RegisterDetailResponse> details = result.getEntities().stream()
                    .filter(RegisterDetailResponse::getActivated).collect(Collectors.toList());
            // 添加到成功列表
            List<Long> successIds = details.stream().map(i -> EmUtils.getUcUserIdByEmUserId(i.getUsername()))
                    .collect(Collectors.toList());
            // 更新ucUserRole表
            if (!CollectionUtils.isEmpty(successIds)) {
                ucUserRoleService.update(Wrappers.<UcUserRole>lambdaUpdate().eq(UcUserRole::getRoleId, type)
                        .in(UcUserRole::getUserId, successIds).set(UcUserRole::getFlag, REGISTER_FINISH_FLAG));
            }

            batchCount++;
            registerFailCount = registerFailCount + (param.getNumber() - details.size());
            registerSuccessCount = registerSuccessCount + details.size();
        } else {
            batchCount++;
            registerFailCount = registerFailCount + param.getNumber();
        }
        log.info("注册成功：{}， 注册失败{}", registerSuccessCount, registerFailCount);
    }

    *//**
     * 线程池中处理环信注册
     *
     * @param begin
     * @param param
     *//*
    private void executeRegisterTemp2(long begin, RegisterParam param) {
        // 令牌桶限速
        rateLimiter.acquire();
        CommonResponse<String> response = emUtils.synSendPost("users", param.getParam());
        if (response.isSuccess()) {
            BatchRegisterResponse result = JSONObject.parseObject(response.getData(), BatchRegisterResponse.class);
            List<RegisterDetailResponse> details = result.getEntities().stream()
                    .filter(RegisterDetailResponse::getActivated).collect(Collectors.toList());
            // 添加到成功列表
            List<Long> successIds = details.stream().map(i -> EmUtils.getUcUserIdByEmUserId(i.getUsername()))
                    .collect(Collectors.toList());
            // 更新patient表
            if (!CollectionUtils.isEmpty(successIds)) {
                patientService.update(Wrappers.<Patient>lambdaUpdate().eq(Patient::getFlag, 31)
                        .in(Patient::getUcUserId, successIds).set(Patient::getFlag, 32));
            }

            batchCount++;
            registerFailCount = registerFailCount + (param.getNumber() - details.size());
            registerSuccessCount = registerSuccessCount + details.size();
        } else {
            batchCount++;
            registerFailCount = registerFailCount + param.getNumber();
        }
        log.info("注册成功：{}， 注册失败{}", registerSuccessCount, registerFailCount);
    }


    *//**
     * 线程池中删除环信用户
     *
     * @param begin
     * @param userRole
     * @param rateLimiter
     *//*
    private void executeDeleteTemp(long begin, UcUserRole userRole, RateLimiter rateLimiter) {
        rateLimiter.acquire();
        CommonResponse response = null;
        try {
            UserTypeEnum type = UserTypeEnum.ASSISTANT;
            response = userService.initDelete(String.valueOf(userRole.getUserId()), type);
        } catch (Exception e) {
        }
        if (response != null && response.isSuccess()) {
            deleteSuccessCount++;
            if (deleteSuccessCount == 1 || deleteSuccessCount == 100 || deleteSuccessCount == 500
                    || deleteSuccessCount == 1000 || deleteSuccessCount % 200 == 0) {
                log.info("已删除用户成功：{}，耗时：{} s", deleteSuccessCount, (System.currentTimeMillis() - begin) / 1000);
            }
        } else {
            deleteFailCount++;
            if (deleteFailCount == 1 || deleteFailCount == 100 || deleteFailCount == 500
                    || deleteFailCount == 1000 || deleteFailCount % 2000 == 0) {
                log.info("已删除用户失败：{}，耗时：{} s", deleteFailCount, (System.currentTimeMillis() - begin) / 1000);
            }
        }
    }



    *//**
     * 构建批量注册环信参数
     *
     * @param list
     * @param userMap
     * @return
     *//*
    private List<RegisterParam> getRegisterParamsTemp(List<UcUserRole> list, Map<Long, UcUser> userMap) {
        List<RegisterParam> requestParams = new ArrayList<>();
        JSONArray array = new JSONArray();
        for (int i = 0; i < list.size(); i++) {
            UcUserRole ucUserRole = list.get(i);
            UcUser ucUser = userMap.get(ucUserRole.getUserId());
            JSONObject json = new JSONObject();

            String emUserId = "a" + ucUserRole.getUserId();
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(ucUser.getRealName()) ? ucUser.getRealName() : ucUser.getNickname());
            array.add(json);

            // 限制最多一次批量注册60个
            if (array.size() >= batchNumber || i == list.size() - 1) {
                String param = JSONArray.toJSONString(array);
                requestParams.add(new RegisterParam().setParam(param).setNumber(array.size()));
                array.clear();
            }
        }
        return requestParams;
    }

    *//**
     * 线程池中处理环信注册
     *
     * @param begin
     * @param param
     *//*
    private void executeRegister(long begin, RegisterParam param) {
        // 令牌桶限速
        rateLimiter.acquire();
        CommonResponse<String> response = emUtils.synSendPost("users", param.getParam());
        if (response.isSuccess()) {
            BatchRegisterResponse result = JSONObject.parseObject(response.getData(), BatchRegisterResponse.class);
            List<RegisterDetailResponse> details = result.getEntities().stream()
                    .filter(RegisterDetailResponse::getActivated).collect(Collectors.toList());
            // 添加到成功列表
            List<Long> successIds = details.stream().map(i -> EmUtils.getUcUserIdByEmUserId(i.getUsername()))
                    .collect(Collectors.toList());
            // 更新ucUserRole表
            if (!CollectionUtils.isEmpty(successIds)) {
                ucUserRoleService.update(Wrappers.<UcUserRole>lambdaUpdate()
                        .in(UcUserRole::getUserId, successIds).set(UcUserRole::getFlag, REGISTER_FINISH_FLAG));
            }

            batchCount++;
            registerFailCount = registerFailCount + (param.getNumber() - details.size());
            registerSuccessCount = registerSuccessCount + details.size();
        } else {
            batchCount++;
            registerFailCount = registerFailCount + param.getNumber();
        }
        // 定时记录日志 随时了解当前进度
        if (batchCount == 1 || batchCount == 10 || batchCount % 50 == 0) {
            log.info("已注册成功：{}, 注册失败：{},耗时：{} s", registerSuccessCount, registerFailCount,
                    (System.currentTimeMillis() - begin) / 1000);
        }
    }

    *//**
     * 构建批量注册环信参数
     *
     * @param list
     * @param userMap
     * @return
     *//*
    private List<RegisterParam> getRegisterParams(List<UcUserRole> list, Map<Long, UcUser> userMap) {
        List<RegisterParam> requestParams = new ArrayList<>();
        JSONArray array = new JSONArray();
        for (int i = 0; i < list.size(); i++) {
            UcUserRole ucUserRole = list.get(i);
            UcUser ucUser = userMap.get(ucUserRole.getUserId());
            JSONObject json = new JSONObject();

            String emUserId = getEmUserId(ucUserRole);
            json.put("username", emUserId);
            json.put("password", MD5Utils.getMD5String(emUserId));
            json.put("nickname", !StringUtils.isEmpty(ucUser.getRealName()) ? ucUser.getRealName() : ucUser.getNickname());
            array.add(json);

            // 限制最多一次批量注册60个  加上姓名后只能批量50条  body大小不能超过4k or 5k
            if (array.size() >= batchNumber || i == list.size() - 1) {
                String param = JSONArray.toJSONString(array);
                requestParams.add(new RegisterParam().setParam(param).setNumber(array.size()));
                array.clear();
            }
        }
        return requestParams;
    }

    private String getEmUserId(UcUserRole ucUser) {
        if (ucUser.getRoleId() == 1) {
            return "p" + ucUser.getUserId();
        }
        if (ucUser.getRoleId() == 2) {
            return "" + ucUser.getUserId();
        }
        if (ucUser.getRoleId() == 3) {
            return "a" + ucUser.getUserId();
        }
        log.error("数据异常，ucUser Role 异常：{}", ucUser);
        return null;
    }

    *//**
     * 初始化群组信息
     *
     * @return
     *//*
    public CommonResponse batchInitGroupPre() {
        log.info("开始预处理初始化创建群组");
        // 从医生患者关联表查询所有的关系 并创建群聊
        List<PatientPersonalDoctor> list = getToInitGroup();

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到符合条件的数据，结束初始化");
        }
        log.info("查询出{}条医患绑定关系数据，开始构建参数", list.size());

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);

        // 查询患者信息
        Map<Long, Patient> patientMap = getPatientMap(list);

        // 查询医生id与医助信息对应关系map
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 构建所有参数集合
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = buildCreateParams(list, doctorMap
                , patientMap, doctorIdToBsUserInfoMap);

        if (relations.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据, 没有需要创建的群组");
        }
        log.info("所有参数构造完成：总共需要创建群组数量：{}, 开始创建群组", relations.size());
        return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据。总共需要创建群组数量:" + relations.size());
    }

    *//**
     * 初始化群组信息
     *
     * @return
     *//*
    public CommonResponse batchInitGroup() {
        long begin = System.currentTimeMillis();
        log.info("开始处理初始化创建群组");
        // 从医生患者关联表查询所有的关系 并创建群聊
        List<PatientPersonalDoctor> list = getToInitGroup();

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到符合条件的数据，结束初始化");
        }
        log.info("查询出{}条医患绑定关系数据，开始构建参数", list.size());

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);

        // 查询患者信息
        Map<Long, Patient> patientMap = getPatientMap(list);

        // 查询医生id与医助信息对应关系map
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 构建所有参数集合
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = buildCreateParams(list, doctorMap
                , patientMap, doctorIdToBsUserInfoMap);

        if (relations.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据, 没有需要创建的群组");
        }
        log.info("所有参数构造完成：总共需要创建群组数量：{}, 开始创建群组", relations.size());

        // 初始化统计数量 以及创建线程池
        groupSuccessCount = 0;
        groupFailCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(40);
        for (Map.Entry<PatientPersonalDoctor, CreateGroupDTO> entry : relations.entrySet()) {
            executor.execute(() -> {
                executeCreateGroup(begin, entry);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化创建群组:所有创建群组线程执行结束，总共需要创建群组:" + relations.size()
                + ",成功创建群组:" + groupSuccessCount + ",失败:" + groupFailCount + ",耗时:"
                + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

    @Override
    public CommonResponse initRepairCreate() {
        long begin = System.currentTimeMillis();
        log.info("开始处理初始化创建群组");
        // 从医生患者关联表查询所有的关系 并创建群聊
        List<PatientPersonalDoctor> list = getInitPhoneGroup();

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到符合条件的数据，结束初始化");
        }
        log.info("查询出{}条医患绑定关系数据，开始构建参数", list.size());

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);

        // 查询患者信息
        Map<Long, Patient> patientMap = getPatientMap(list);

        // 查询医生id与医助信息对应关系map
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 构建所有参数集合
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = buildCreateParams(list, doctorMap
                , patientMap, doctorIdToBsUserInfoMap);

        if (relations.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条医患绑定关系数据, 没有需要创建的群组");
        }
        log.info("所有参数构造完成：总共需要创建群组数量：{}, 开始创建群组", relations.size());

        // 初始化统计数量 以及创建线程池
        groupSuccessCount = 0;
        groupFailCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(25);
        for (Map.Entry<PatientPersonalDoctor, CreateGroupDTO> entry : relations.entrySet()) {
            executor.execute(() -> {
                executeCreateGroup(begin, entry);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化创建群组:所有创建群组线程执行结束，总共需要创建群组:" + relations.size()
                + ",成功创建群组:" + groupSuccessCount + ",失败:" + groupFailCount + ",耗时:"
                + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

    private List<PatientPersonalDoctor> getInitPhoneGroup() {
        List<Patient> patientList = patientService.list(Wrappers.<Patient>lambdaQuery().eq(Patient::getFlag, 32)
                .select(Patient::getId, Patient::getUcUserId));
        Set<Long> patientIdSet = patientList.stream().map(Patient::getId).collect(Collectors.toSet());
        log.info("查询出要处理的患者数量：{}, {}", patientList.size(), patientIdSet.size());

        List<PatientPersonalDoctor> list = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .in(PatientPersonalDoctor::getPatientId, patientIdSet).gt(PatientPersonalDoctor::getUcPatientId, 0));
        log.info("查询出要创建的群组数量：{}", list.size());
        return list;
    }

    *//**
     * 构建批量创建群组参数
     *
     * @param list
     * @param doctorMap
     * @param patientMap
     * @param doctorIdToBsUserInfoMap
     * @return
     *//*
    private Map<PatientPersonalDoctor, CreateGroupDTO> buildCreateParams(List<PatientPersonalDoctor> list,
                                                                         Map<Long, Doctor> doctorMap,
                                                                         Map<Long, Patient> patientMap,
                                                                         Map<Long, BsUserInfo> doctorIdToBsUserInfoMap) {
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = new HashMap<>();
        for (PatientPersonalDoctor relation : list) {
            Doctor doctor = doctorMap.get(relation.getDoctorId());
            Patient patient = patientMap.get(relation.getPatientId());
            if (doctor == null || patient == null || doctor.getUcUserId() == null || patient.getUcUserId() == null) {
                log.error("医生、患者或其对应的用户中心id为空,relation:{}", relation);
                continue;
            }
            // 构建群主信息
            CreateGroupDTO dto = buildCreateParam(doctorIdToBsUserInfoMap, relation, doctor, patient);
            relations.put(relation, dto);
        }
        return relations;
    }

    *//**
     * 线程池中创建群组
     *
     * @param begin
     * @param entry
     *//*
    private void executeCreateGroup(long begin, Map.Entry<PatientPersonalDoctor, CreateGroupDTO> entry) {
        // 令牌桶限速
        rateLimiter.acquire();
        CommonResponse<CreateGroupVO> response = null;
        try {
            response = groupService.initCreateGroup(entry.getValue());
        } catch (Exception e) {
            log.error("创建群聊异常：入参:{}, msg:{}", entry.getValue(), e.getMessage());
        }
        if (response != null && response.isSuccess()) {
            patientPersonalDoctorService.update(Wrappers.<PatientPersonalDoctor>lambdaUpdate()
                    .eq(PatientPersonalDoctor::getPatientId, entry.getKey().getPatientId())
                    .eq(PatientPersonalDoctor::getDoctorId, entry.getKey().getDoctorId())
                    .set(PatientPersonalDoctor::getFlag, 32));
            groupSuccessCount++;
            if (groupSuccessCount % 2000 == 0) {
                log.info("已成功创建群组：{}, 创建失败：{}, 耗时：{} s", groupSuccessCount, groupFailCount
                        , (System.currentTimeMillis() - begin) / 1000);
            }
        } else {
            groupFailCount++;
            if (groupFailCount == 1 || groupFailCount == 100 || groupFailCount == 500 || groupFailCount == 1000
                    || groupFailCount == 10000 || groupFailCount % 10000 == 0) {
                log.info("已成功创建群组：{}, 创建失败：{}，耗时：{} s", groupSuccessCount, groupFailCount,
                        (System.currentTimeMillis() - begin) / 1000);
            }
        }
    }

    *//**
     * 查询医生id与医助信息对应关系map  key:doctorId, value:bsInfo
     *
     * @param doctorIds
     * @return
     *//*
    private Map<Long, BsUserInfo> getDoctorIdToBsUserInfoMap(Set<Long> doctorIds) {
        // 查询医生和医助关系
        List<BsUserDoctor> bsUserDoctors = bsUserDoctorService.list(Wrappers.<BsUserDoctor>lambdaQuery()
                .eq(BsUserDoctor::getUdStatus, 0).in(BsUserDoctor::getDoctorId, doctorIds)
                .select(BsUserDoctor::getBusinessId, BsUserDoctor::getDoctorId));
        log.info("查询出医生和医助对应关系数据{}条", bsUserDoctors.size());

        // 存在一个医生对应多个医助的脏数据，转成doctorIdToBsIdMap会报错，所以将脏数据处理掉
        List<Long> bsDoctorIds = bsUserDoctors.stream().map(BsUserDoctor::getDoctorId).collect(Collectors.toList());
        Set<Long> bsDoctorIdsSet = new HashSet<>(bsDoctorIds);

        if (bsDoctorIds.size() != bsDoctorIdsSet.size()) {
            // 如果size不同，说明有脏数据  找出脏数据(总数据 - 去重后的数据 = 脏数据 脏数据继续去重得到repeatDoctorsIds)，并记录错误日志
            bsDoctorIdsSet.forEach(i -> bsDoctorIds.remove(i));
            Set<Long> repeatDoctorsIds = new HashSet<>(bsDoctorIds);
            log.error("存在脏数据，一个医生对应多个医生助理，doctorIds：{}", repeatDoctorsIds);
            bsDoctorIdsSet.removeAll(bsDoctorIds);
        }
        log.info("过滤后共计{}条医生和医助对应关系数据", bsDoctorIdsSet.size());

        // 查询医生助理具体信息
        Map<Long, Long> doctorIdToBsIdMap = bsUserDoctors.stream().filter(i -> bsDoctorIdsSet.contains(i.getDoctorId()))
                .collect(Collectors.toMap(BsUserDoctor::getDoctorId, BsUserDoctor::getBusinessId));

        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = new HashMap<>();
        Map<Long, BsUserInfo> bsUserInfoMap = new HashMap<>();
        // 查询所有要用到的bsInfo信息
        Set<Long> bsUserIds = new HashSet<>(doctorIdToBsIdMap.values());
        if (!CollectionUtils.isEmpty(bsUserIds)) {
            List<BsUserInfo> bsUserInfos = bsUserInfoService.list(Wrappers.<BsUserInfo>lambdaQuery().in(BsUserInfo::getId, bsUserIds)
                    .select(BsUserInfo::getId, BsUserInfo::getUserName, BsUserInfo::getUcUserId));
            bsUserInfoMap = bsUserInfos.stream().collect(Collectors.toMap(BsUserInfo::getId, i -> i));
            log.info("查询出{}条医助具体信息", bsUserInfos.size());
        }
        for (Map.Entry<Long, Long> entry : doctorIdToBsIdMap.entrySet()) {
            BsUserInfo bsUserInfo = bsUserInfoMap.get(entry.getValue());
            doctorIdToBsUserInfoMap.put(entry.getKey(), bsUserInfo);
        }
        return doctorIdToBsUserInfoMap;
    }

    *//**
     * 查询患者信息map
     *
     * @param list
     * @return
     *//*
    private Map<Long, Patient> getPatientMap(List<PatientPersonalDoctor> list) {
        Set<Long> patientIds = list.stream().map(PatientPersonalDoctor::getPatientId).collect(Collectors.toSet());
        List<Patient> patients = patientService.list(Wrappers.<Patient>lambdaQuery().in(Patient::getId, patientIds)
                .select(Patient::getId, Patient::getName, Patient::getHeadUrl,
                        Patient::getUcUserId, Patient::getNickName));
        Map<Long, Patient> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, i -> i));
        log.info("查询出{}条患者信息", patients.size());
        return patientMap;
    }

    *//**
     * 查询医生信息map
     *
     * @param doctorIds
     * @return
     *//*
    private Map<Long, Doctor> getDoctorMap(Set<Long> doctorIds) {
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery().in(Doctor::getId, doctorIds)
                .select(Doctor::getId, Doctor::getName, Doctor::getHeadUrl, Doctor::getUcUserId));
        Map<Long, Doctor> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, i -> i));
        log.info("查询出{}条医生信息", doctors.size());
        return doctorMap;
    }

    *//**
     * 获取要初始化群组的数据
     *
     * @return
     *//*
    private List<PatientPersonalDoctor> getToInitGroup() {
        return patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                        .eq(PatientPersonalDoctor::getFlag, EMPTY_FLAG)
                        .gt(PatientPersonalDoctor::getUcPatientId, EMPTY_FLAG)
                        .gt(PatientPersonalDoctor::getUcDoctorId, EMPTY_FLAG)
                //.last("limit 100")     // 测试小数据量
        );
    }

    *//**
     * 处理禁言功能问题
     *
     * @return
     *//*
    public CommonResponse batchBlockSendPre() {
        log.info("预查询需要禁言的数据");
        // 从医生患者关联表查询flag=1的(即已经创建群聊的数据) 且relationFlag=1即已被拉黑 的数据， 禁言
        List<PatientPersonalDoctor> list = getToBlockList();

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到需要禁言的数据 end~");
        }
        return CommonResponse.success("查询出" + list.size() + "条需要禁言的数据");
    }

    *//**
     * 处理禁言功能问题
     *
     * @return
     *//*
    public CommonResponse batchBlockSend() {
        log.info("开始处理需要禁言的数据");
        long begin = System.currentTimeMillis();

        // 从医生患者关联表查询flag=1的(即已经创建群聊的数据) 且relationFlag=1即已被拉黑 的数据， 禁言
        List<PatientPersonalDoctor> list = getToBlockList();
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到需要禁言的数据 end~");
        }

        log.info("查询出{}条需要禁言的数据，开始处理", list.size());
        // 初始化统计数据，创建定长线程池，用完后需要销毁
        blockFailCount = 0;
        blockSuccessCount = 0;
        blockSelfCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);

        for (PatientPersonalDoctor relation : list) {
            executor.execute(() -> {
                executeBlock(begin, relation);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        String result = "所有禁言线程执行结束, 处理禁言结束, 总耗时：" + (System.currentTimeMillis() - begin) / 1000
                + "s, 查询出" + list.size() + "条需要禁言数据，成功处理" + blockSuccessCount + "条,包含禁言自己无法处理的情况："
                + blockSelfCount + "条，失败" + blockFailCount + "条";
        return CommonResponse.success(result);
    }

    *//**
     * 从医生患者关联表查询flag=1的(即已经创建群聊的数据)
     * 且relationFlag=1即已被拉黑 的数据， 禁言
     *
     * @return
     *//*
    private List<PatientPersonalDoctor> getToBlockList() {
        return patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getFlag, CREATE_FINISH_FLAG)
                .eq(PatientPersonalDoctor::getRelationFlag, DOCTOR_DELETE_PATIENT_FLAG)
                .select(PatientPersonalDoctor::getUcDoctorId, PatientPersonalDoctor::getUcPatientId,
                        PatientPersonalDoctor::getDoctorId, PatientPersonalDoctor::getPatientId));
    }

    *//**
     * 线程池中处理禁言
     *
     * @param begin
     * @param relation
     *//*
    private void executeBlock(long begin, PatientPersonalDoctor relation) {
        // 查询groupId
        Long ucPatientId = relation.getUcPatientId();
        Long ucDoctorId = relation.getUcDoctorId();
        CommonResponse<String> response = groupService.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        if (StringUtils.isEmpty(response.getData())) {
            log.error("未查询到groupId, ucDoctorId={}, ucPatientId={}", ucDoctorId, ucPatientId);
            blockFailCount++;
        } else {
            // 处理自己删除自己的情况
            if (ucDoctorId.equals(ucPatientId)) {
                // 成功则添加到成功列表
                patientPersonalDoctorService.update(Wrappers.<PatientPersonalDoctor>lambdaUpdate()
                        .eq(PatientPersonalDoctor::getDoctorId, relation.getDoctorId())
                        .eq(PatientPersonalDoctor::getPatientId, relation.getPatientId())
                        .set(PatientPersonalDoctor::getFlag, BLOCK_SELF_FLAG));
                blockSuccessCount++;
                blockSelfCount++;
                if (blockSuccessCount % 200 == 0) {
                    log.info("已禁言成功：{}，失败：{}，耗时：{} s", blockSuccessCount, blockFailCount,
                            (System.currentTimeMillis() - begin) / 1000);
                }
                return;
            }

            // 令牌桶限速
            rateLimiter.acquire();
            // 执行禁言操作
            String groupId = response.getData();
            CommonResponse block = null;
            try {
                block = groupService.initBlockUserSendMsgToGroup(ucPatientId, UserTypeEnum.PATIENT, groupId, null);
            } catch (Exception e) {
                log.error("禁言患者异常：入参：ucPatientId={}, groupId={},msg={}", ucPatientId, groupId, e.getMessage(), e);
            }
            if (block != null && block.isSuccess()) {
                // 成功则添加到成功列表
                patientPersonalDoctorService.update(Wrappers.<PatientPersonalDoctor>lambdaUpdate()
                        .eq(PatientPersonalDoctor::getDoctorId, relation.getDoctorId())
                        .eq(PatientPersonalDoctor::getPatientId, relation.getPatientId())
                        .set(PatientPersonalDoctor::getFlag, BLOCK_FINISH_FLAG));
                blockSuccessCount++;
                if (blockSuccessCount % 200 == 0) {
                    log.info("已禁言成功：{}，失败：{}，耗时：{} s", blockSuccessCount, blockFailCount,
                            (System.currentTimeMillis() - begin) / 1000);
                }
            } else {
                blockFailCount++;
                if (blockFailCount == 1 || blockFailCount == 10 || blockFailCount == 100 || blockFailCount % 100 == 0) {
                    log.info("已禁言成功：{}，失败：{}，耗时：{} s", blockSuccessCount, blockFailCount,
                            (System.currentTimeMillis() - begin) / 1000);
                }
            }
        }
    }

    private void shutdownExecutor(ExecutorService executor) {
        executor.shutdown();
        for (; ; ) {
            if (executor.isTerminated()) {
                break;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
            }
        }
    }

    *//**
     * 创建群组参数构建
     *
     * @param doctorIdToBsUserInfoMap
     * @param relation
     * @param doctor
     * @param patient
     * @return
     *//*
    private CreateGroupDTO buildCreateParam(Map<Long, BsUserInfo> doctorIdToBsUserInfoMap,
                                            PatientPersonalDoctor relation, Doctor doctor, Patient patient) {
        CreateGroupDTO dto = new CreateGroupDTO();
        // 群聊基本信息
        String patientName = !StringUtils.isEmpty(patient.getName()) ? patient.getName()
                : (!StringUtils.isEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + patient.getUcUserId());
        dto.setGroupName(doctor.getName() + "-" + patientName);
        dto.setDescription(dto.getGroupName() + "的医患群聊");
        dto.setCreateTime(relation.getCreateAt());

        // 设置群主信息
        GroupMemberDTO ownerInfo = new GroupMemberDTO().setUserId(doctor.getUcUserId())
                .setHeadUrl(doctorUrlPrefix + doctor.getHeadUrl()).setUsername(doctor.getName()).setIdentityType(1);
        dto.setOwnerInfo(ownerInfo).setOwner(doctor.getUcUserId());

        // 构建群成员list
        List<GroupMemberDTO> members = new ArrayList<>();
        dto.setGroupMembers(members);

        // 构建患者信息
        GroupMemberDTO patientMember = new GroupMemberDTO();
        patientMember.setIdentityType(0).setUserId(patient.getUcUserId())
                .setHeadUrl(patient.getHeadUrl()).setUsername(patientName);
        members.add(patientMember);

        // 如果授权了医助，需要将医助加入， 构建医生助理信息
        if (relation.getAuthorizeStatus() == 1) {
            BsUserInfo bsUserInfo = doctorIdToBsUserInfoMap.get(relation.getDoctorId());
            if (bsUserInfo != null) {
                GroupMemberDTO assistantMember = new GroupMemberDTO();
                assistantMember.setIdentityType(6).setUsername(bsUserInfo.getUserName())
                        .setUserId(bsUserInfo.getUcUserId());
                members.add(assistantMember);
            } else {
                log.error("未查询到医生授权的医助, doctorId={}", relation.getDoctorId());
            }
        }
        return dto;
    }

    @Override
    public CommonResponse batchInitChatRecord() {
        START_MSG_ID = 4000000000000000L;
        // 查出所有已经迁移过的记录idSet
        Set<String> doneIdSet = getDoneIdSet();
        // 查询最大的记录id
        // String maxId = getDoneMaxId();

        // 查询所有的groupId和对应的医生及患者的对应关系
        Map<String, String> ownerPatientToGroupIdMap = getOwnerPatientToGroupIdMap();

        // 查询所有有ucId的医生患者及医助对应ucId的关系map
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery().gt(Doctor::getUcUserId, EMPTY_FLAG)
                .select(Doctor::getId, Doctor::getUcUserId));
        Map<Long, Long> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, Doctor::getUcUserId));

        List<Patient> patients = patientService.list(Wrappers.<Patient>lambdaQuery().gt(Patient::getUcUserId, EMPTY_FLAG)
                .select(Patient::getId, Patient::getUcUserId));
        Map<Long, Long> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, Patient::getUcUserId));

        List<BsUserInfo> bsUserInfos = bsUserInfoService.list(Wrappers.<BsUserInfo>lambdaQuery()
                .gt(BsUserInfo::getUcUserId, EMPTY_FLAG).select(BsUserInfo::getId, BsUserInfo::getUcUserId));
        Map<Long, Long> assistantMap = bsUserInfos.stream()
                .collect(Collectors.toMap(BsUserInfo::getId, BsUserInfo::getUcUserId));

        log.info("doctorMap.size={}, patientMap.size={}, assistantMap.size={}",
                doctorMap.size(), patientMap.size(), assistantMap.size());

        // 查出所有需要迁移的id 和对应迁移后的msgId的映射关系
        // Map<String, Long> initMsgIdMap = getIdToMsgIdMap();
        // long totalNum = initMsgIdMap.size();
        Query query1 = new Query();
        long totalNum = secondMongoTemplate.count(query1, Message.class, COLLECTION_IM_MSG);

        // for循环 每次处理100000条数据
        log.info("共查询到数据总数：{}", totalNum);
        int count = 0;
        int totalSelect = 0;
        int totalSuccess = 0;
        long begin = System.currentTimeMillis();
        for (int i = 0; i < totalNum; i += batchRecordNum) {
            count += batchRecordNum;
            // 查询 count-100000 到 end  左闭右开 的数据处理
            Query query = new Query().with(Sort.by(Sort.Order.asc("_id")));
            *//*if (!StringUtils.isEmpty(maxId)) {
                ObjectId objectId = new ObjectId(maxId);
                query.addCriteria(Criteria.where("_id").gt(objectId));
            }*//*
            query.skip(count - batchRecordNum).limit(batchRecordNum);
            query.fields().include("_id").include("type").include("from").include("to")
                    .include("relation").include("sendTime").include("asTo").include("content");
            List<Message> messages = secondMongoTemplate.find(query, Message.class, COLLECTION_IM_MSG);

            if (CollectionUtils.isEmpty(messages)) {
                log.info("未查询到要处理的messages数据");
                continue;
            }
            totalSelect += messages.size();

            // 转化原数据为现在数据结构
            List<ChatRecord> records = getChatRecordsByMessages(messages,doneIdSet,
                    ownerPatientToGroupIdMap, doctorMap, patientMap, assistantMap);

            if (CollectionUtils.isEmpty(records)) {
                log.info("查询{}数据，过滤后没了", messages.size());
                continue;
            }
            // 批量保存records
            if (!CollectionUtils.isEmpty(records)) {
                mongoTemplate.insert(records, COLLECTION_IM_CHAT_RECORD);
            }
            totalSuccess += records.size();
            log.info("查询到数据{}条，筛选后迁移数据{}条,累计查询数据：{}，迁移成功：{}，耗时：{}s", messages.size(),
                    records.size(), totalSelect, totalSuccess, (System.currentTimeMillis() - begin) / 1000);
        }
        log.info("处理完成，累计过滤重复数据：{}", existCount);
        return CommonResponse.success();
    }

    private long getTotalNum(String maxId) {
        Query query = new Query();
        if (!StringUtils.isEmpty(maxId)) {
            ObjectId id = new ObjectId(maxId);
            query.addCriteria(Criteria.where("_id").gt(id));
        }
        return secondMongoTemplate.count(query, Message.class, COLLECTION_IM_MSG);
    }

    private String getDoneMaxId() {
        Query query = new Query();
        query.fields().include("_id");
        query.with(Sort.by(Sort.Order.desc("_id"))).limit(1);
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        if (CollectionUtils.isEmpty(records)) {
            return null;
        }
        String maxId = records.get(0).get_id();
        log.info("获取到done maxId={}", maxId);
        START_MSG_ID = 2000000000000000L;
        return maxId;
    }

    @Override
    public CommonResponse batchInitChatRecordClear() {
        DeleteResult remove = mongoTemplate.remove(new Query(), ChatRecord.class);

        return CommonResponse.success("已删除chatRecord表数据:" + remove.getDeletedCount());
    }

    private List<ChatRecord> getChatRecordsByMessages(List<Message> messages,
                                                      //Map<String, Long> initMsgIdMap,
                                                      Set<String> doneIdSet, Map<String, String> ownerPatientToGroupIdMap,
                                                      Map<Long, Long> doctorMap, Map<Long, Long> patientMap,
                                                      Map<Long, Long> assistantMap) {
        List<ChatRecord> records = new ArrayList<>();
        for (Message message : messages) {
            if (message == null) {
                continue;
            }
            if (doneIdSet.contains(message.getId())) {
                existCount++;
                continue;
            }
            // 获取医生和患者id
            Long doctorId = null;
            Long patientId = null;
            Long assistantId = null;
            if (message.getRelation() == 1) {
                doctorId = message.getFrom().getId();
                patientId = message.getTo().getId();
            }
            if (message.getRelation() == 0) {
                doctorId = message.getTo().getId();
                patientId = message.getFrom().getId();
            }
            if (message.getRelation() == 6 && message.getAsTo() != null) {
                doctorId = message.getAsTo().getDoctorId();
                patientId = message.getAsTo().getPatientId();
                assistantId = message.getAsTo().getAssistentId();
                // 医助发消息时，找不到则不处理
                assistantId = assistantMap.get(assistantId);
                if (assistantId == null) {
                    continue;
                }
            }
            if (doctorId == null || patientId == null) {
                // log.error("获取医生和患者id失败");
                continue;
            }
            // 将其转化为ucId
            doctorId = doctorMap.get(doctorId);
            patientId = patientMap.get(patientId);

            if (doctorId == null || patientId == null) {
                // log.error("获取医生和患者ucId失败，doctorId={}, patientId={}", doctorId, patientId);
                continue;
            }
            // 根据ucDoctorId和ucPatientId获取groupId
            String groupId = ownerPatientToGroupIdMap.get("" + doctorId + patientId);
            if (StringUtils.isEmpty(groupId)) {
                // log.error("查询群组失败，ucDoctorId={}, ucPatientId={}", doctorId, patientId);
                continue;
            }
            // 获取按固定规则定义好的msgId
            Long newMsgId = START_MSG_ID;
            START_MSG_ID += 100;
            *//*if (newMsgId == null) {
                continue;
            }*//*
            // 根据relation获取from
            String from = message.getRelation() == 1 ? "" + doctorId : (message.getRelation() == 0
                    ? "p" + patientId : "a" + assistantId);
            MsgTypeEnum msgType = getMsgTypeByType(message.getType());
            if (msgType == null) {
                // 10004病例的不需要处理
                if (message.getType() != 10004) {
                    log.error("未匹配到msgType: message.type={}", message.getType());
                }
                continue;
            }
            PayLoad payLoad = null;
            try {
                payLoad = getPayLoad(msgType, message, doctorId, patientId);
            } catch (Exception e) {
                log.error("拼接payload出错：messageId:{}", message.getId());
            }
            if (payLoad == null) {
                continue;
            }
            ChatRecord record = new ChatRecord();
            record.set_id(message.getId()).setMsgId(newMsgId).setChat_type("groupchat").setMsgStatus(0)
                    .setTimestamp(message.getSendTime()).setFrom(from).setTo(groupId)
                    .setMsgType(msgType.getBusinessType()).setPayload(payLoad);
            records.add(record);
        }
        log.info("查询到消息数量：{}, 过滤后待处理数量为：{}", messages.size(), records.size());
        return records;
    }

    private PayLoad getPayLoad(MsgTypeEnum msgType, Message message, Long doctorId, Long patientId) {
        PayLoad payLoad = new PayLoad();
        Map<String, Object> map = new HashMap<>();
        map.put("type", "custom");
        Object content = message.getContent();
        Map<String, Object> contentMap = new HashMap<>();
        Map<String, Object> customExts = new HashMap<>();
        if (msgType != MsgTypeEnum.TXT) {
            contentMap = (Map<String, Object>) content;
        }
        switch (msgType) {
            case TXT:
                map.put("type", "txt");
                map.put("msg", content.toString());
                break;
            case IMG:
                map.put("type", "img");
                // 数据中有部分是拼接了前缀的！！！   需要特殊处理。。。。
                if (contentMap.get("path") != null && contentMap.get("path").toString().startsWith("http")) {
                    map.put("url", contentMap.get("path"));
                } else {
                    map.put("url", pathPrefix + contentMap.get("path"));
                }
                break;
            case AUDIO:
                map.put("type", "audio");
                // 长度必须有值，如果取不到设置默认值 3
                map.put("length", contentMap.get("timeLength") == null ? "3" : contentMap.get("timeLength"));
                if (contentMap.get("path") != null && contentMap.get("path").toString().startsWith("http")) {
                    map.put("url", contentMap.get("path"));
                } else {
                    map.put("url", pathPrefix + contentMap.get("path"));
                }
                break;
            case VIDEO:
                map.put("type", "video");
                if (contentMap.get("path") != null && contentMap.get("path").toString().startsWith("http")) {
                    map.put("url", contentMap.get("path"));
                } else {
                    map.put("url", pathPrefix + contentMap.get("path"));
                }
                break;
            case WESTERN_RECOMMEND:
                List<Map<String, Object>> westernItems = (List<Map<String, Object>>) contentMap.get("items");
                customExts.put("showPublicFee", contentMap.get("showPublicFee"));
                customExts.put("requireId", contentMap.get("requireId"));
                customExts.put("recommandStatus", contentMap.get("recommandStatus"));
                customExts.put("invalid", contentMap.get("invalid"));
                customExts.put("auditDesc", contentMap.get("auditDesc"));
                customExts.put("recommandId", contentMap.get("recommandId"));
                customExts.put("items", JSONArray.toJSONString(westernItems));

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case CHINESE_RECOMMEND:
                Map<String, Object> usage = (Map<String, Object>) contentMap.get("usage");
                List<Map<String, Object>> chineseItems = (List<Map<String, Object>>) contentMap.get("items");
                Map<String, Object> summation = (Map<String, Object>) contentMap.get("summation");
                customExts.put("showPublicFee", contentMap.get("showPublicFee"));
                customExts.put("requireId", contentMap.get("requireId"));
                customExts.put("recommandStatus", contentMap.get("recommandStatus"));
                customExts.put("taboo", contentMap.get("taboo"));
                customExts.put("advice", contentMap.get("advice"));
                customExts.put("prescriptionAmount", contentMap.get("prescriptionAmount"));
                customExts.put("invalid", contentMap.get("invalid"));
                customExts.put("summation", summation);
                customExts.put("recommandId", contentMap.get("recommandId"));
                customExts.put("usage", JSON.toJSONString(usage));
                customExts.put("items", JSONArray.toJSONString(chineseItems));

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case HEALTH_RECOMMEND:
                List<Map<String, Object>> healthItems = (List<Map<String, Object>>) contentMap.get("items");
                customExts.put("prescriptionId", contentMap.get("prescriptionId"));
                customExts.put("doctorId", doctorId);
                customExts.put("patientId", patientId);
                customExts.put("totalPrice", contentMap.get("totalPrice"));
                customExts.put("items", JSONArray.toJSONString(healthItems));

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case OFFLINE_EMR:
                String text = contentMap.get("text").toString();
                text = text.replace("\\", "");
                Map<String, Object> textMap = JSON.parseObject(text);
                Long createAt = (Long) textMap.get("createAt");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String dateString = sdf.format(new Date(createAt));

                customExts.put("id", textMap.get("id"));
                customExts.put("patientName", textMap.get("patientName"));
                customExts.put("patientId", textMap.get("patientId"));
                customExts.put("offlineDepartment", textMap.get("offlineDepartment"));
                customExts.put("patientGender", textMap.get("patientGender"));
                customExts.put("description", textMap.get("description"));
                customExts.put("patientAgeUnit", textMap.get("patientAgeUnit"));
                customExts.put("offlineDiagnosis", textMap.get("offlineDiagnosis"));
                customExts.put("patientAge", textMap.get("patientAge"));
                customExts.put("ucDoctorId", doctorId);
                customExts.put("ucPatientId", patientId);
                customExts.put("inquiryTime", dateString);

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case DOCTOR_SURVEY:
            case HEALTH_ASSISTANT_SURVEY:
                Long formTime = (Long) contentMap.get("formTime");
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String formTimeString = simpleDateFormat.format(new Date(formTime));
                // formUrl: "https://patient.drstrong.cn/vue/dist/#/quesPrvw/15?x_field_1=74083"
                String formUrl = contentMap.get("formUrl").toString();
                String[] split = formUrl.split("=");
                String formSendId = split[split.length - 1];

                customExts.put("formRecordId", contentMap.get("formRecordId"));
                customExts.put("doctorId", contentMap.get("doctorId"));
                customExts.put("patientId", contentMap.get("patientId"));
                customExts.put("formUrl", formUrl);
                customExts.put("sendType", contentMap.get("sendType"));
                customExts.put("formTitle", contentMap.get("formTitle"));
                customExts.put("formTime", formTimeString);
                customExts.put("formSendId", formSendId);

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case PATIENT_FILL_SURVEY:
                customExts.put("formRecordId", contentMap.get("formRecordId"));
                customExts.put("formSendTime", contentMap.get("formSendTime"));
                customExts.put("formUrl", contentMap.get("formUrl"));
                customExts.put("formSendId", contentMap.get("formSendId"));
                customExts.put("formSubmitTime", contentMap.get("formSubmitTime"));
                customExts.put("formTitle", contentMap.get("formTitle"));
                customExts.put("formResult", contentMap.get("formResult"));

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case SURVEY_PLAN:
                List<String> planDetail = (List<String>) contentMap.get("planDetail");
                String planRecordId = contentMap.get("planRecordId").toString();
                customExts.put("planRecordId", planRecordId);
                customExts.put("surveyTitle", contentMap.get("surveyTitle"));
                customExts.put("planTitle", contentMap.get("planTitle"));
                customExts.put("planType", contentMap.get("planType"));
                customExts.put("planDetailString", JSONArray.toJSONString(planDetail));
                customExts.put("doctorId", doctorId);
                customExts.put("patientId", patientId);

                // surveyId 需要查询drPlan表查询   formSendId查询不到
                DrPlan plan = drPlanService.getOne(Wrappers.<DrPlan>lambdaQuery()
                        .eq(DrPlan::getId, Long.valueOf(planRecordId)).select(DrPlan::getId, DrPlan::getSurveyId));
                customExts.put("formRecordId", plan == null ? "" : plan.getSurveyId());
                customExts.put("formSendId", contentMap.get("formResult"));

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            case PAYMENT_SUCCESS:
                customExts.put("consultId", 0);
                customExts.put("price", contentMap.get("price"));

                map.put("customEvent", msgType.getBusinessType());
                map.put("customExts", customExts);
                break;
            default:
                return null;
        }
        payLoad.setBodies(Arrays.asList(map));
        return payLoad;
    }

    private MsgTypeEnum getMsgTypeByType(Integer type) {
        if (type == null) {
            return null;
        }
        switch (type) {
            case 1:
                return MsgTypeEnum.TXT;
            case 2:
                return MsgTypeEnum.IMG;
            case 4:
                return MsgTypeEnum.AUDIO;
            case 8:
                return MsgTypeEnum.VIDEO;
            case 16:
                return MsgTypeEnum.WESTERN_RECOMMEND;
            case 17:
                return MsgTypeEnum.CHINESE_RECOMMEND;
            case 22:
                return MsgTypeEnum.HEALTH_RECOMMEND;
            case 10011:
                return MsgTypeEnum.OFFLINE_EMR;
            case 10010:
                return MsgTypeEnum.DOCTOR_SURVEY;
            case 10020:
                return MsgTypeEnum.HEALTH_ASSISTANT_SURVEY;
            case 10030:
                return MsgTypeEnum.PATIENT_FILL_SURVEY;
            case 10009:
                return MsgTypeEnum.SURVEY_PLAN;
            case 1024:
                return MsgTypeEnum.PAYMENT_SUCCESS;
            default:
                return null;
        }
    }

    private Map<String, String> getOwnerPatientToGroupIdMap() {
        Query query = new Query();
        query.fields().include("groupId").include("owner").include("groupBusinessId");
        List<ImGroup> records = mongoTemplate.find(query, ImGroup.class);
        Map<String, String> map = new HashMap<>();
        // key : doctorId+patientId  value: groupId
        records.forEach(record -> map.put(record.getOwner() + record.getGroupBusinessId(), record.getGroupId()));
        log.info("获取到ownerPatientToGroupIdMap.size={}", map.size());
        return map;
    }

    private Map<String, Long> getIdToMsgIdMap() {
        Query query = new Query();
        query.fields().include("_id");
        query.with(Sort.by(Sort.Order.asc("_id")));
        List<Message> messages = secondMongoTemplate.find(query, Message.class, COLLECTION_IM_MSG);
        if (CollectionUtils.isEmpty(messages)) {
            return new HashMap<>();
        }

        List<String> list = messages.stream().map(Message::getId).collect(Collectors.toList());
        Map<String, Long> map = new HashMap<>();
        // 为了防止当出现问题时， msgId的顺序依然有效，这里直接定义号msgId的赋值规则
        long startMsgId = START_MSG_ID;
        for (String id : list) {
            map.put(id, startMsgId);
            startMsgId += 100;
        }
        return map;
    }

    private Set<String> getDoneIdSet() {
        Query query = new Query();
        query.fields().include("_id");
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        if (CollectionUtils.isEmpty(records)) {
            return new HashSet<>();
        }
        return records.stream().map(ChatRecord::get_id).collect(Collectors.toSet());
    }*/


    /** =======================处理线上数据接口结束===============================================**/


    /** ======================================废弃代码==========================================**/

    /*@Override
    public CommonResponse batchAssistantOn() {
        // 查询所有医助开启的数据
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                .eq(Doctor::getAuthorizeStatus, 1).select(Doctor::getId, Doctor::getUcUserId));

        // 找到医生和医助的关系
        Set<Long> doctorIdSet = doctors.stream().map(Doctor::getId).collect(Collectors.toSet());
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIdSet);

        log.info("查询到开启医助的医生数量：{}", doctors.size());
        // 循环调用开启医助
        emptyAssistantCount = 0;
        assistantOnSuccess = 0;
        assistantOnFail = 0;
        for (Doctor doctor : doctors) {
            BsUserInfo info = doctorIdToBsUserInfoMap.get(doctor.getId());
            if (info == null) {
                emptyAssistantCount++;
                log.error("查询医助信息失败，doctorId={}", doctor.getId());
                continue;
            }
            if (info.getUcUserId() == null) {
                emptyAssistantCount++;
                log.error("未查询到医助的ucId，assistantId={}", info.getUcUserId());
                continue;
            }
            AssistantDTO dto = new AssistantDTO();
            dto.setDoctorId(doctor.getUcUserId()).setAssistantId(info.getUcUserId()).setHeadUrl("")
                    .setIdentityType(GroupMemberContant.ASSISTANT).setUsername(info.getUserName());
            CommonResponse<List<AssistantFailVO>> response = new CommonResponse<>();
            try {
                response = groupService.addAssistantOn(dto);
            } catch (Exception e) {
                assistantOnFail++;
                log.error("医助加入群组异常：e={}", e);
                log.info("当前成功数:{},当前失败数：{}", assistantOnSuccess, assistantOnFail);
                continue;
            }
            if (CollectionUtils.isEmpty(response.getData())) {
                assistantOnSuccess++;
            }
            if (response.getData().size() > 0) {
                assistantOnFail++;
                log.error("加入群组失败：{}", response.getData());
            }
            log.info("当前成功数:{},当前失败数：{}", assistantOnSuccess, assistantOnFail);
        }

        return CommonResponse.success("已处理完成医助数据初始化加入群组");
    }*/

    /**
     * 线程池中删除环信用户
     *
     * @param begin
     * @param userRole
     * @param rateLimiter
     */
    /*private void executeDelete(long begin, UcUserRole userRole, RateLimiter rateLimiter) {
        rateLimiter.acquire();
        CommonResponse response = null;
        try {
            UserTypeEnum type = UserTypeEnum.ASSISTANT;
            if (userRole.getRoleId() == 1) {
                type = UserTypeEnum.PATIENT;
            }
            if (userRole.getRoleId() == 2) {
                type = UserTypeEnum.DOCTOR;
            }

            response = userService.initDelete(String.valueOf(userRole.getUserId()), type);
        } catch (Exception e) {
            //log.error("删除用户异常：入参:{}, msg:{}", ucUserId, e.getMessage());
        }
        if (response != null && response.isSuccess()) {
            dealDeleteSuccess(begin, userRole.getUserId());
        } else {
            // 查询是否已删除,如果已删除也作为成功处理
            try {
                CommonResponse<EMUser> one = userService.getOne(String.valueOf(ucUserId));
                if (one !=null && one.getData() == null) {
                    dealDeleteSuccess(begin, ucUserId);
                    return;
                }
            } catch (Exception e) {

            }

            deleteFailCount++;
            if (deleteFailCount == 1 || deleteFailCount == 100 || deleteFailCount == 500
                    || deleteFailCount == 1000 || deleteFailCount % 2000 == 0) {
                log.info("已删除用户失败：{}，耗时：{} s", deleteFailCount, (System.currentTimeMillis() - begin) / 1000);
            }
        }
    }*/

    /*private void dealDeleteSuccess(long begin, Long ucUserId) {
        // 删除成功后将状态改回 未注册状态0
        ucUserRoleService.update(Wrappers.<UcUserRole>lambdaUpdate()
                .eq(UcUserRole::getUserId, ucUserId).set(UcUserRole::getFlag, EMPTY_FLAG));

        deleteSuccessCount++;
        if (deleteSuccessCount % 2000 == 0) {
            log.info("已成功删除用户：{}，耗时：{} s", deleteSuccessCount, (System.currentTimeMillis() - begin) / 1000);
        }
    }
    */
    /*@Override
    public CommonResponse repairDelete() {
        log.info("开始删除医助注册环信");
        long begin = System.currentTimeMillis();

        List<Long> commons = ucUserRoleMapper.getCommonIds();

        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery().eq(UcUserRole::getRoleId, 3)
                .select(UcUserRole::getUserId, UcUserRole::getRoleId).notIn(UcUserRole::getUserId, commons));

        log.info("查出{}条数据需要删除", list.size());
        deleteFailCount = 0;
        deleteSuccessCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        // 令牌桶限速
        RateLimiter rateLimiter = RateLimiter.create(50, 1, TimeUnit.SECONDS);
        for (UcUserRole ucUserRole : list) {
            executor.execute(() -> {
                executeDeleteTemp(begin, ucUserRole, rateLimiter);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理删除所有环信用户,所有删除线程执行结束,删除成功数:" + deleteSuccessCount
                + ",删除失败数:" + deleteFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }*/

    /*@Override
    public CommonResponse repairRegister() {
        long begin = System.currentTimeMillis();
        log.info("开始修复数据");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery().eq(UcUserRole::getRoleId, 3)
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));

        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());

        List<RegisterParam> requestParams = getRegisterParamsTemp(list, userMap);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        log.info("参数构建完成：总共需要注册数量：{}，需要批量注册环信数量：{}, 开始批量注册", list.size(), requestParams.size());

        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (RegisterParam param : requestParams) {
            executor.execute(() -> {
                executeRegister(begin, param);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化环信注册,所有注册环信线程执行结束,注册成功数:" + registerSuccessCount
                + ",注册失败数:" + registerFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }*/

    /**
     * 清理全部用户 rest处理
     *
     * @return
     */
     /*public CommonResponse destroyAllRest() {
        long begin = System.currentTimeMillis();
        log.info("开始rest批量删除用户");
        deleteSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        RateLimiter rateLimiter = RateLimiter.create(2, 1, TimeUnit.SECONDS);
        for (int i = 0; i < 7000; i++) {
            executor.execute(() -> {
                // 令牌桶限速
                rateLimiter.acquire();
                //CommonResponse<String> response = emUtils.synSendGet("users?limit=100");
                CommonResponse<String> response = emUtils.synSendDelete("users?limit=100");
                if (response.isSuccess()) {
                    BatchRegisterResponse result = JSONObject.parseObject(response.getData(), BatchRegisterResponse.class);
                    deleteSuccessCount = deleteSuccessCount + result.getEntities().size();
                }
                if (batchCount < 1000 || batchCount % 2000 == 0) {
                    log.info("成功删除用户数：{}， 耗时：{}s", deleteSuccessCount, (System.currentTimeMillis() - begin) / 1000);
                }
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);
        return CommonResponse.success("结束rest批量删除用户,所有线程执行结束，成功删除用户数:" + registerSuccessCount
                + "总耗时：" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }

   private long getAvgTime(List<Long> timeList) {
        long avgTime = 0;
        long allResisterTime = 0;
        if (timeList.size() > 0) {
            if (timeList.size() > 30) {
                // 大于30个时  去掉前7个 后7个 再取平均值
                List<Long> list = timeList.subList(7, timeList.size() - 8);
                for (Long registerTime : list) {
                    allResisterTime += registerTime;
                }
                avgTime = allResisterTime / list.size();
            } else {
                for (Long registerTime : timeList) {
                    allResisterTime += registerTime;
                }
                avgTime = allResisterTime / timeList.size();
            }
        }
        return avgTime;
    }


    @Override
    public CommonResponse initDevData() {
        *//*long begin = System.currentTimeMillis();
        log.info("开始处理初始化环信注册");
        // 查询需要处理的数据 ucUser表
        List<Patient> list1 = patientService.list(Wrappers.<Patient>lambdaQuery()
                .select(Patient::getId, Patient::getName, Patient::getNickName, Patient::getUcUserId));

        List<Doctor> list2 = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                .select(Doctor::getId, Doctor::getName, Doctor::getUcUserId));

        List<BsUserInfo> list3 = bsUserInfoService.list(Wrappers.<BsUserInfo>lambdaQuery()
                .select(BsUserInfo::getId, BsUserInfo::getUserName, BsUserInfo::getUcUserId));
        List<UcUser> list = new ArrayList<>();
        for (Patient patient : list1) {
            UcUser ucUser = new UcUser();
            ucUser.setId(patient.getUcUserId());
            ucUser.setRealName(patient.getName());
            ucUser.setNickname(patient.getNickName());
            list.add(ucUser);
        }
        for (Doctor doctor : list2) {
            UcUser ucUser = new UcUser();
            ucUser.setId(doctor.getUcUserId());
            ucUser.setRealName(doctor.getName());
            list.add(ucUser);
        }
        for (BsUserInfo bsUserInfo : list3) {
            UcUser ucUser = new UcUser();
            ucUser.setId(bsUserInfo.getUcUserId());
            ucUser.setRealName(bsUserInfo.getUserName());
            list.add(ucUser);
        }


        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要处理的数据");
        }
        log.info("查询出{}条数据，开始构建参数", list.size());

        List<RegisterParam> requestParams = getRegisterParams(list);
        if (requestParams.isEmpty()) {
            return CommonResponse.success("查询出" + list.size() + "条数据需要注册环信, 构造参数后没有需要注册的数据");
        }
        log.info("参数构建完成：总共需要批量注册环信数量：{}, 开始批量注册", requestParams.size());

        // 用之前先初始化为0  创建线程池
        registerFailCount = 0;
        registerSuccessCount = 0;
        batchCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (RegisterParam param : requestParams) {
            executor.execute(() -> {
                executeRegister(begin, param);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理初始化环信注册,所有注册环信线程执行结束,注册成功数:" + registerSuccessCount
                + ",注册失败数:" + registerFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");*//*
        return null;
    }

    *//**
     * 清理全部用户
     *
     * @return
     *//*
    public CommonResponse batchDestroyAll() {
        long begin = System.currentTimeMillis();
        log.info("开始删除所有注册环信用户");
        // 查询需要处理的数据 ucUser表
        List<UcUser> ucUsers = ucUserService.list(Wrappers.<UcUser>lambdaQuery()
                .select(UcUser::getId, UcUser::getRealName, UcUser::getNickname));
        Map<Long, UcUser> userMap = ucUsers.stream().collect(Collectors.toMap(UcUser::getId, i -> i));
        List<UcUserRole> list = ucUserRoleService.list(Wrappers.<UcUserRole>lambdaQuery().eq(UcUserRole::getFlag, EMPTY_FLAG)
                .select(UcUserRole::getUserId, UcUserRole::getRoleId));
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success("未查询到要删除的数据");
        }
        log.info("查询出{}条数据，开始批量删除", list.size());

        // 用之前先初始化为0  创建线程池
        deleteFailCount = 0;
        deleteSuccessCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        // 令牌桶限速
        RateLimiter rateLimiter = RateLimiter.create(50, 1, TimeUnit.SECONDS);
        for (UcUserRole ucUser : list) {
            executor.execute(() -> {
                executeDelete(begin, ucUser, rateLimiter);
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        return CommonResponse.success("结束处理删除所有环信用户,所有删除线程执行结束,删除成功数:" + deleteSuccessCount
                + ",删除失败数:" + deleteFailCount + ",总耗时:" + (System.currentTimeMillis() - begin) / 1000 + "s");
    }


    *//**
     * 测试注册时间
     *
     * @return
     *//*
    public CommonResponse testBatchRegisterTime() {
        log.info("开始测试注册时间");
        CommonResponse initData = userService.initDelete("9999999999999", UserTypeEnum.PATIENT);
        int failCount = 0;

        List<Long> registerTimeList = new ArrayList<>();
        List<Long> destroyTimeList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            EmUserDTO dto = new EmUserDTO();
            dto.setUserId(9999999999999L);
            dto.setAccountType(AccountTypeEnum.PATIENT);
            CommonResponse response = null;
            long registerBegin = System.currentTimeMillis();
            try {
                response = userService.initRegister(dto);
            } catch (Exception e) {
                log.error("注册环信异常：入参：{}", dto, e);
            }
            if (response != null && response.isSuccess()) {
                long registerEnd = System.currentTimeMillis();
                registerTimeList.add(registerEnd - registerBegin);

                // 注册成功后  注销用户 不要产生多余数据
                long deleteBegin = System.currentTimeMillis();
                CommonResponse delete = userService.initDelete("9999999999999", UserTypeEnum.PATIENT);
                if (!delete.isSuccess()) {
                    try {
                        Thread.currentThread().sleep(15);
                        userService.initDelete("9999999999999", UserTypeEnum.PATIENT);
                    } catch (InterruptedException e) {

                    }
                } else {
                    long deleteEnd = System.currentTimeMillis();
                    destroyTimeList.add(deleteEnd - deleteBegin);
                }

            } else {
                failCount++;
            }
        }

        registerTimeList.sort(Comparator.comparing(Long::valueOf));
        destroyTimeList.sort(Comparator.comparing(Long::valueOf));
        long avgRegisterTime = getAvgTime(registerTimeList);
        long avgDestroyTime = getAvgTime(destroyTimeList);


        String failResult = "注册失败数：" + failCount;
        String registerResult = "注册环信成功数量：" + registerTimeList.size() + "，平均耗时：" + avgRegisterTime + "ms，耗时列表：" + registerTimeList;
        String destroyResult = "注销环信成功数量：" + destroyTimeList.size() + "，平均耗时：" + avgDestroyTime + "ms，耗时列表：" + destroyTimeList;

        log.info(failResult);
        log.info(registerResult);
        log.info(destroyResult);

        CommonResponse destroyData = userService.initDelete("9999999999999", UserTypeEnum.PATIENT);

        log.info("结束测试注册时间");
        return CommonResponse.success(failResult + "========================</br>" + registerResult
                + "========================</br>" + destroyResult);
    }

    *//**
     * 测试创建群聊时间
     *
     * @return
     *//*
    public CommonResponse testBatchCreateGroup() {
        *//*doctor 13282808589  patient 6023916*//*
        log.info("开始测试创建群聊时间");
        // 清空mongo数据
        mongoTemplate.remove(Query.query(Criteria.where("owner").is(13282808589L)), ChatRecord.class);

        List<Long> createTimeList = new ArrayList<>();
        List<Long> destroyTimeList = new ArrayList<>();
        List<String> groupIdList = new ArrayList<>();
        int failCount = 0;

        // 创建群组
        for (int i = 0; i < 100; i++) {
            // 构建参数
            CreateGroupDTO dto = new CreateGroupDTO();
            dto.setOwner(13282808589L);
            GroupMemberDTO owner = new GroupMemberDTO().setUserId(13282808589L).setIdentityType(1).setUsername("测耗时医生").setHeadUrl("");
            dto.setOwnerInfo(owner);
            GroupMemberDTO patient = new GroupMemberDTO().setUserId(6023916L).setIdentityType(0).setUsername("测耗时患者").setHeadUrl("");
            dto.setGroupMembers(Arrays.asList(patient));
            dto.setGroupName("测试创建群组耗时");

            // 开始创建
            CommonResponse<CreateGroupVO> response = null;
            long createBegin = System.currentTimeMillis();
            try {
                response = groupService.initCreateGroup(dto);
            } catch (Exception e) {
                log.error("创建群聊异常：入参：{}", dto, e);
            }
            if (response != null && response.isSuccess()) {
                // 成功后统计用时  记录groupId  到时候再注销群
                long createEnd = System.currentTimeMillis();
                createTimeList.add(createEnd - createBegin);
                groupIdList.add(response.getData().getGroupId());
            } else {
                failCount++;
            }
        }

        // 注销刚刚创建成功的群
        for (String groupId : groupIdList) {
            // 开始注销
            CommonResponse<CreateGroupVO> response = null;
            long destroyBegin = System.currentTimeMillis();
            try {
                response = groupService.initDestroyGroup(groupId);
            } catch (Exception e) {
                log.error("注销群组异常：入参：{}", groupId, e);
            }
            if (response != null && response.isSuccess()) {
                // 成功后统计用时
                long destroyEnd = System.currentTimeMillis();
                destroyTimeList.add(destroyEnd - destroyBegin);
            }
        }

        // 清空mongo数据
        mongoTemplate.remove(Query.query(Criteria.where("owner").is(13282808589L)), ChatRecord.class);

        createTimeList.sort(Comparator.comparing(Long::valueOf));
        destroyTimeList.sort(Comparator.comparing(Long::valueOf));
        long avgCreateTime = getAvgTime(createTimeList);
        long avgDestroyTime = getAvgTime(destroyTimeList);


        String failResult = "创建群组失败数：" + failCount;
        String createResult = "创建环信群组成功数量：" + createTimeList.size() + "，平均耗时：" + avgCreateTime + "ms，耗时列表：" + createTimeList;
        String destroyResult = "注销环信群组成功数量：" + destroyTimeList.size() + "，平均耗时：" + avgDestroyTime + "ms，耗时列表：" + destroyTimeList;

        log.info(failResult);
        log.info(createResult);
        log.info(destroyResult);

        log.info("结束创建群聊时间");
        return CommonResponse.success(failResult + "=======================</br>" + createResult
                + "=======================</br>" + destroyResult);
    }


    *//**
     * 测试大批量数据更新
     *
     * @return
     *//*
    public CommonResponse update() {
        log.info("测试开始");
        long begin = System.currentTimeMillis();

        // 处理h患者
        List<Patient> list = patientService.list(Wrappers.<Patient>lambdaQuery().select(Patient::getId));
        List<Long> successIds = list.stream().map(Patient::getId).collect(Collectors.toList());

        System.out.println(list.size());
        //List<Long> subList = successIds.subList(300000, 700000);

        boolean update = patientService.update(Wrappers.<Patient>lambdaUpdate().in(Patient::getId, successIds).set(Patient::getAge, 1));
        System.out.println(update);

        long end = System.currentTimeMillis();
        System.out.println("结束：总耗时 " + (end - begin) / 1000 + " s");
        return null;
    }

    private static void testThreadPool() {
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (int i = 0; i < 50; i++) {
            int num = i;
            executor.execute(() -> {
                if (!Thread.currentThread().getName().contains("第")) {
                    Thread.currentThread().setName("第" + num + "号线程");
                }
                System.out.println(Thread.currentThread().getName() + " === 开始");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println(Thread.currentThread().getName() + " === 结束");
            });
        }

        executor.shutdown();
        for (; ; ) {
            if (executor.isTerminated()) {
                System.out.println("===================结束了=====================");
                break;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {

            }
        }
    }


    /**
     * 初始化用户信息到注册环信 测试少量数据
     *
     * @return
     */
    /*public CommonResponse batchRegister(int beginNum, int registerNum) {
        String param = buildBatchRegisterParam(beginNum, registerNum);

        long begin = System.currentTimeMillis();
        List<String> successList = new ArrayList<>();
        CommonResponse<String> response = emUtils.synSendPost("users", param);
        if (response.isSuccess()) {
            BatchRegisterResponse result = JSONObject.parseObject(response.getData(), BatchRegisterResponse.class);
            for (RegisterDetailResponse entity : result.getEntities()) {
                if (entity.getActivated()) {
                    successList.add(entity.getUsername());
                }
            }
        }

        log.info("批量注册成功数：{}， 耗时：{}ms", successList.size(), (System.currentTimeMillis() - begin));
        return CommonResponse.success();
    }

    private String buildBatchRegisterParam(int beginNum, int registerNum) {
        JSONArray array = new JSONArray();
        for (int i = beginNum; i < beginNum + registerNum; i++) {
            JSONObject json = new JSONObject();
            json.put("username", i);
            json.put("password", i + "ssssssssssssssssss");
            json.put("nickname", "第" + i + "号选手");
            array.add(json);
        }
        return JSONArray.toJSONString(array);
    }

    */
    /**
     * 初始化医生信息到注册环信
     *
     * @return
     *//*
    public CommonResponse groupCreate() {
        *//*List<Doctor> list1 = doctorService.list(Wrappers.<Doctor>lambdaQuery()
                .select(Doctor::getUcUserId).eq(Doctor::getFlag, 1));
        List<Patient> list2 = patientService.list(Wrappers.<Patient>lambdaQuery()
                .select(Patient::getUcUserId).eq(Patient::getFlag, 1));
        List<BsUserInfo> list3 = bsUserInfoService.list(Wrappers.<BsUserInfo>lambdaQuery()
                .select(BsUserInfo::getUcUserId).eq(BsUserInfo::getFlag, 1));
        Set<Long> set = new HashSet<>();
        list1.forEach(i->set.add(i.getUcUserId()));
        list2.forEach(i->set.add(i.getUcUserId()));
        list3.forEach(i->set.add(i.getUcUserId()));
        if (true) {
            System.out.println(set.size());
            return null;
        }*//*

        log.info("开始处理初始化创建群组");
        long createGroupBegin = System.currentTimeMillis();
        // 从医生患者关联表查询所有的关系 并创建群聊
        List<PatientPersonalDoctor> list = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                //.eq(PatientPersonalDoctor::getFlag, 0)
                //.isNotNull(PatientPersonalDoctor::getUcPatientId)
                //.isNotNull(PatientPersonalDoctor::getUcDoctorId)
        );

        if (CollectionUtils.isEmpty(list)) {
            log.info("未查询到符合条件的数据，结束初始化");
            return CommonResponse.success();
        }
        log.info("查询出{}条医患绑定关系数据，开始处理", list.size());

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());

        // 查询医生信息
        Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);

        // 查询患者信息
        Map<Long, Patient> patientMap = getPatientMap(list);

        // 筛选出需要查询的医助id并查询基本信息
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 构建所有参数集合
        Map<PatientPersonalDoctor, CreateGroupDTO> relations = new HashMap<>();
        for (PatientPersonalDoctor relation : list) {
            Doctor doctor = doctorMap.get(relation.getDoctorId());
            Patient patient = patientMap.get(relation.getPatientId());
            if (doctor == null || patient == null) {
                log.error("医生或患者为空,relation:{}", relation);
                continue;
            }
            if (doctor.getUcUserId() == null || patient.getUcUserId() == null) {
                log.error("医生或患者对应用户中心id为空,relation={}", relation);
                continue;
            }
            // 构建群主信息
            CreateGroupDTO dto = buildCreateParam(doctorIdToBsUserInfoMap, relation, doctor, patient);
            relations.put(relation, dto);
        }
        if (relations.isEmpty()) {
            return CommonResponse.success("没有需要创建的群组");
        }

        log.info("所有参数构造完成：总共需要创建群组数量：{}， 开始创建群组~", relations.size());
        // 需要并发添加，所以用Vector
        List<UpdateRelationDTO> successDtos = new Vector<>();
        groupFailCount = 0;
        ExecutorService executor = Executors.newFixedThreadPool(30);
        for (Map.Entry<PatientPersonalDoctor, CreateGroupDTO> entry : relations.entrySet()) {
            executor.execute(() -> {
                // 令牌桶限速
                rateLimiter.acquire();
                long begin = System.currentTimeMillis();

                CommonResponse<CreateGroupVO> response = null;
                try {
                    response = groupService.createPublicGroup(entry.getValue());
                } catch (Exception e) {
                    log.error("创建群聊异常：入参:{}, msg:{}", entry.getValue(), e.getMessage());
                }
                if (response != null && response.isSuccess()) {
                    log.info("创建成功，耗时：{}ms", System.currentTimeMillis() - begin);
                    UpdateRelationDTO update = new UpdateRelationDTO();
                    update.setDoctorId(entry.getKey().getDoctorId()).setPatientId(entry.getKey().getPatientId());
                    successDtos.add(update);
                    // log.info("当前成功创建数量");
                } else {
                    log.info("创建失败，耗时：{}ms", System.currentTimeMillis() - begin);
                    groupFailCount++;
                }
            });
        }

        // 不再接收线程任务，等到所有线程执行完；
        shutdownExecutor(executor);

        String result = "所有线程执行结束，总共需要创建群组：" + relations.size() + "，成功创建群组：" + successDtos.size()
                + "，失败：" + groupFailCount + "，耗时：" + (System.currentTimeMillis() - createGroupBegin) / 1000
                + "s， 开始更新数据库，需要更新数量：" + successDtos.size();
        log.info(result);
        log.info(successDtos.toString());

        // 分批次每次10000更新
        if (!CollectionUtils.isEmpty(successDtos)) {
            int count = 0;
            for (int i = 0; i < successDtos.size(); i += 10000) {
                count += 10000;
                int end = Math.min(count, successDtos.size());
                patientPersonalDoctorService.updateRelationBatch(successDtos.subList(count - 10000, end));
            }
            log.info("更新成功flag=1数据 {} 条", successDtos.size());
        }

        log.info("结束处理初始化创建群组");
        return CommonResponse.success(result);

    }*/

    /**
     * 初始化医生信息到注册环信
     *
     * @param doctorList
     * @return
     *//*
    public CommonResponse doctorRegister(List<Long> doctorList, List<Long> patientList) {
        // 查询医生基本信息  剔除没有注册环信的
        //List<Doctor> doctorsList = doctorService.listByIds(doctorList);
        List<Doctor> doctorsList = doctorService.list(Wrappers.<Doctor>lambdaQuery().in(Doctor::getId, doctorList)
                .select(Doctor::getId, Doctor::getName, Doctor::getHeadUrl, Doctor::getUcUserId));
        List<Long> noUcIdDoctors = doctorsList.stream().filter(i -> i.getUcUserId() == null)
                .map(Doctor::getId).collect(Collectors.toList());
        Set<Long> registerDoctorIdss = doctorsList.stream().filter(i -> i.getUcUserId() != null)
                .map(Doctor::getUcUserId).collect(Collectors.toSet());
        String dataResult = "";
        if (!CollectionUtils.isEmpty(noUcIdDoctors)) {
            dataResult = "未注册用户中心id的医生：" + noUcIdDoctors;
            log.error(dataResult);
        }
        List<Long> finalDoctorIds = doctorsList.stream().filter(i -> i.getUcUserId() != null)
                .map(Doctor::getId).collect(Collectors.toList());
        List<Doctor> finalDoctors = doctorsList.stream().filter(i -> i.getUcUserId() != null).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(finalDoctors)) {
            String result = "过滤后没有可处理的医生";
            log.info(result);
            return CommonResponse.success(result);
        }

        // 查出医生患者对应关系
        LambdaQueryWrapper<PatientPersonalDoctor> query = Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .in(PatientPersonalDoctor::getDoctorId, finalDoctorIds);
        if (!CollectionUtils.isEmpty(patientList)) {
            query.in(PatientPersonalDoctor::getPatientId, patientList);
        }
        List<PatientPersonalDoctor> list = patientPersonalDoctorService.list(query);
        log.info("查询出{}条医患绑定关系数据，开始处理", list.size());


        if (!CollectionUtils.isEmpty(patientList)) {
            List<Patient> registerPatients = patientService.list(Wrappers.<Patient>lambdaQuery()
                    .in(Patient::getId, patientList).isNotNull(Patient::getUcUserId)
                    .select(Patient::getId, Patient::getName, Patient::getHeadUrl,
                            Patient::getUcUserId, Patient::getNickName));
            Set<Long> patientss = registerPatients.stream().map(Patient::getUcUserId).collect(Collectors.toSet());
            // 先注册
            register(patientss);
            register(registerDoctorIdss);
        }

        // 过滤出医生和患者的id, 然后再分别查询其头像姓名等信息  因为有重复，所以去重用set
        Set<Long> doctorIds = list.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
        List<Doctor> doctors = doctorService.list(Wrappers.<Doctor>lambdaQuery().in(Doctor::getId, doctorIds)
                .select(Doctor::getId, Doctor::getName, Doctor::getHeadUrl, Doctor::getUcUserId));
        // 注册医生环信
        Set<Long> registerDoctorIds = doctors.stream().filter(i -> i.getUcUserId() != null)
                .map(Doctor::getUcUserId).collect(Collectors.toSet());
        List<Long> failDoctorList = register(registerDoctorIds);
        // 过滤没有注册环信的数据
        if (!CollectionUtils.isEmpty(failDoctorList)) {
            doctors = doctors.stream().filter(i -> !failDoctorList.contains(i.getUcUserId())).collect(Collectors.toList());
        }
        Map<Long, Doctor> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, i -> i));
        log.info("查询出{}条医生信息", doctors.size());


        // 查询患者信息
        Set<Long> patientIds = list.stream().map(PatientPersonalDoctor::getPatientId).collect(Collectors.toSet());
        List<Patient> patients = patientService.list(Wrappers.<Patient>lambdaQuery()
                .in(Patient::getId, patientIds).isNotNull(Patient::getUcUserId)
                .select(Patient::getId, Patient::getName, Patient::getHeadUrl, Patient::getUcUserId));
        // 注册患者环信
        Set<Long> registerPatientIds = patients.stream().filter(i -> i.getUcUserId() != null)
                .map(Patient::getUcUserId).collect(Collectors.toSet());
        List<Long> failPatientList = register(registerPatientIds);
        // 过滤没有注册环信的数据
        if (!CollectionUtils.isEmpty(failPatientList)) {
            patients = patients.stream().filter(i -> !failPatientList.contains(i.getUcUserId())).collect(Collectors.toList());
        }
        Map<Long, Patient> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, i -> i));
        log.info("查询出{}条患者信息", patients.size());

        // 筛选出需要查询的医助id并查询基本信息
        Map<Long, BsUserInfo> doctorIdToBsUserInfoMap = getDoctorIdToBsUserInfoMap(doctorIds);

        // 遍历分别创建群聊  其中关系为已删除的也需要创建，创建后禁言该患者
        List<UpdateRelationDTO> successDtos = new ArrayList<>();
        List<UpdateRelationDTO> halfSuccessDtos = new ArrayList<>();
        List<UpdateRelationDTO> failDtos = new ArrayList<>();
        long time = 0;

        log.info("开始遍历医患绑定关系创建群聊");
        for (PatientPersonalDoctor relation : list) {
            Doctor doctor = doctorMap.get(relation.getDoctorId());
            Patient patient = patientMap.get(relation.getPatientId());
            if (doctor == null || patient == null) {
                log.error("医生或患者为空,医生={},患者={}", relation.getDoctorId(), relation.getPatientId());
                continue;
            }
            if (doctor.getUcUserId() == null || patient.getUcUserId() == null) {
                log.error("医生或患者对应用户中心id为空,跳过: doctorId={}, patientId={}", doctor.getId(), patient.getId());
                continue;
            }
            // 构建群主信息
            CreateGroupDTO dto = buildCreateParam(doctorIdToBsUserInfoMap, relation, doctor, patient);

            // 调用创建群聊
            CommonResponse<CreateGroupVO> response = null;
            try {
                long now = System.currentTimeMillis();
                if (now - time < 20) {
                    long sleepMillSecs = 20 + time - now;
                    log.info("sleep {} ms", sleepMillSecs);
                    // 如果小于20ms 则sleep到20ms
                    Thread.currentThread().sleep(sleepMillSecs);
                }
                // 当前时间赋值给time
                time = now;
                response = groupService.createPublicGroup(dto);
            } catch (Exception e) {
                log.error("创建群聊异常：入参:{}, msg:{}", dto, e.getMessage(), e);
            }
            UpdateRelationDTO update = new UpdateRelationDTO();
            update.setDoctorId(relation.getDoctorId()).setPatientId(relation.getPatientId());
            if (response != null && response.isSuccess()) {
                if (relation.getRelationFlag() == 1) {
                    // 医生拉黑患者场景处理： 禁言该患者
                    CommonResponse block = null;
                    try {
                        block = groupService.blockUserSendMsgToGroup(relation.getUcPatientId(), UserTypeEnum.PATIENT,
                                response.getData().getGroupId(), null);
                    } catch (Exception e) {
                        log.error("禁言患者异常：入参：userId={}, groupId={}",
                                relation.getUcPatientId(), response.getData().getGroupId(), e);
                    }
                    if (block != null && block.isSuccess()) {
                        // 成功则添加到成功列表
                        successDtos.add(update);
                    } else {
                        // 失败则添加到半成功列表
                        log.error("禁言失败：userId={}, groupId={}", relation.getUcPatientId(), response.getData().getGroupId());
                        halfSuccessDtos.add(update);
                    }
                } else {
                    // 没拉黑患者时  直接添加到成功列表
                    successDtos.add(update);
                }
            } else {
                failDtos.add(update);
            }
        }

        // 分批次每次10000更新
        if (!CollectionUtils.isEmpty(halfSuccessDtos)) {
            int count = 0;
            for (int i = 0; i < halfSuccessDtos.size(); i += 10000) {
                count += 10000;
                int end = Math.min(count, halfSuccessDtos.size());
                patientPersonalDoctorService.updateSendBlockBatch(halfSuccessDtos.subList(count - 10000, end));
            }
            log.info("更新半成功flag=2 数据 {} 条", halfSuccessDtos.size());
        }

        // 分批次每次10000更新
        if (!CollectionUtils.isEmpty(successDtos)) {
            int count = 0;
            for (int i = 0; i < successDtos.size(); i += 10000) {
                count += 10000;
                int end = Math.min(count, successDtos.size());
                patientPersonalDoctorService.updateRelationBatch(successDtos.subList(count - 10000, end));
            }
            log.info("更新成功flag=1数据 {} 条", successDtos.size());
        }

        String result = "成功创建群组" + successDtos.size() + "条，失败" + failDtos.size() + "条，禁言失败" + halfSuccessDtos.size() + "条";
        String resultDetail = "成功创建群组的具体信息：" + successDtos.toString() + ", 失败的具体信息：" + failDtos;

        log.info(result);
        log.info(resultDetail);
        return CommonResponse.success(dataResult + "===========</br>" + result + "================</br>" + resultDetail);
    }*/

    /*private List<Long> register(Set<Long> registerIds) {
        // 注册方法中用户类型必填  todo
        List<Long> failList = new ArrayList<>();
        for (Long id : registerIds) {
            EmUserDTO dto = new EmUserDTO();
            dto.setUserId(id);
            CommonResponse response = userService.register(dto);
            if (!response.isSuccess()) {
                failList.add(id);
                continue;
            }
            // 更新记录表  data有值说明是注册过的，不需要再注册   为空时才需要重新注册  才需要更新表
            if (response.isSuccess() && ObjectUtils.isEmpty(response.getData())) {
                patientService.update(Wrappers.<Patient>lambdaUpdate().eq(Patient::getUcUserId, id).set(Patient::getFlag, 1));
                doctorService.update(Wrappers.<Doctor>lambdaUpdate().eq(Doctor::getUcUserId, id).set(Doctor::getFlag, 1));
                bsUserInfoService.update(Wrappers.<BsUserInfo>lambdaUpdate().eq(BsUserInfo::getUcUserId, id).set(BsUserInfo::getFlag, 1));
                ucUserService.update(Wrappers.<UcUser>lambdaUpdate().eq(UcUser::getId, id).set(UcUser::getFlag, 1));
            }
        }
        return failList;
    }
*/
    @Override
    public CommonResponse registerDoctorTeam() {
        int success = 0;
        int fail = 0;
        // 查询团队
        Wrapper<DrTeam> drTeamLambdaQueryWrapper = Wrappers.<DrTeam>lambdaQuery()
                .eq(DrTeam::getIsDeleted, 0)
                .eq(DrTeam::getGroupId, "");//未注册环信
        List<DrTeam> drTeams = iDrTeamService.list(drTeamLambdaQueryWrapper);

        if (CollectionUtils.isEmpty(drTeams)) {
            return CommonResponse.success("没有团队数据");
        }
        int total = drTeams.size();
        log.info("registerDoctorTeam：一共{}个团队需要处理", total);
        // 查询团队成员
        Wrapper<DrTeamMember> drTeamMemberLambdaQueryWrapper = Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getIsDeleted, 0);
        List<DrTeamMember> drTeamMembers = iDrTeamMemberService.list(drTeamMemberLambdaQueryWrapper);
        Map<Long, List<DrTeamMember>> teamIdMap = drTeamMembers.stream().collect(Collectors.groupingBy(DrTeamMember::getTeamId));
        log.info("registerDoctorTeam：一共{}个团队成员需要处理", drTeamMembers.size());
        long beginAll = System.currentTimeMillis();
        for (DrTeam drTeam : drTeams) {
            long begin = System.currentTimeMillis();
            Long teamId = drTeam.getId();
            Long teamLeaderId = drTeam.getTeamLeaderId();
            Long ucTeamLeaderId = drTeam.getUcTeamLeaderId();
            String teamLeaderName = drTeam.getTeamLeaderName();
            String headImage = drTeam.getHeadImage();
            Date teamCreatedAt = drTeam.getCreatedAt();
            String groupName = String.format(CommonConstant.DOCTOR_TEAM_NAME, teamLeaderName);

            //注册环信群构建群成员信息
            List<GroupMemberDTO> createEmGroupMembers = new ArrayList<>();
            // 当前团队的成员信息
            List<DrTeamMember> myTeamMembers = teamIdMap.get(teamId);
            if (!CollectionUtils.isEmpty(myTeamMembers)) {
                createEmGroupMembers = myTeamMembers.stream().map(drTeamMember -> {
                    GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
                    groupMemberDTO.setGroupRole(Constant.GROUP_ROLE.MEMBER);
                    groupMemberDTO.setUserId(drTeamMember.getUcMemberId());
                    groupMemberDTO.setOldUserId(drTeamMember.getMemberId());
                    groupMemberDTO.setUsername(drTeamMember.getMemberName());
                    groupMemberDTO.setIdentityType(drTeamMember.getMemberType());
                    groupMemberDTO.setHeadUrl(drTeamMember.getMemberHeadUrl());
                    return groupMemberDTO;
                }).collect(Collectors.toList());
            }

            /** 构建注册环信对象 */
            CreateGroupDTO createGroupDTO = new CreateGroupDTO();
            createGroupDTO.setGroupMembers(createEmGroupMembers);
            createGroupDTO.setMaxMembers(CommonConstant.EM_GROUP_MEMBER_MAX_CNT);
            createGroupDTO.setGroupName(groupName);
            //不需要再转环信id，因为群主就是医生，而医生的用户中心id和环信的id是一致的
            createGroupDTO.setOwner(ucTeamLeaderId);
            createGroupDTO.setDescription("");

            CommonResponse<CreateGroupVO> commonResponse = null;
            try {
                rateLimiter.acquire();
                /** 注册环信 */
                commonResponse = groupManager.createPublicGroup(createGroupDTO);
                if (!commonResponse.isSuccess()) {
                    log.error("registerDoctorTeam初始化医生团队时，createPublicGroup失败，teamId:[{}],teamName:[{}],原因：{}", teamId, drTeam.getTeamName(), commonResponse.getMsg());
                    fail++;
                    continue;
                }
            } catch (Exception e) {
                log.error("registerDoctorTeam初始化医生团队时，createPublicGroup异常：teamId:[{}],", teamId, e);
                fail++;
                continue;
            }
            String groupId = commonResponse.getData().getGroupId();
            if (StringUtils.isEmpty(groupId)) {
                log.error("registerDoctorTeam初始化医生团队时，groupId为空：teamId:[{}],", teamId);
                fail++;
                continue;
            }

            /** 更新DrTeam的group_id字段 */
            DrTeam newDrTeam = new DrTeam();
            newDrTeam.setId(teamId);
            newDrTeam.setGroupId(groupId);
            iDrTeamService.updateById(newDrTeam);

            /** 保存群信息到mongo */
            // 群主信息
            GroupMember owner = new GroupMember();
            owner.setIdentityType(UserTypeEnum.DOCTOR.getValue());
            owner.setOldUserId(teamLeaderId);
            owner.setUserId(ucTeamLeaderId);
            owner.setUsername(teamLeaderName);
            owner.setHeadUrl(headImage);
            owner.setJoinTime(teamCreatedAt);
            owner.setGroupRole(Constant.GROUP_ROLE.OWNER);
            // 群成员信息
            List<GroupMember> mongoGroupMembers = new ArrayList<>();
            if (!CollectionUtils.isEmpty(myTeamMembers)) {
                mongoGroupMembers = myTeamMembers.stream().map(drTeamMember -> {
                    GroupMember groupMember = new GroupMember();
                    groupMember.setGroupRole(Constant.GROUP_ROLE.MEMBER);
                    groupMember.setUserId(drTeamMember.getUcMemberId());
                    groupMember.setOldUserId(drTeamMember.getMemberId());
                    groupMember.setUsername(drTeamMember.getMemberName());
                    groupMember.setIdentityType(drTeamMember.getMemberType());
                    groupMember.setHeadUrl(drTeamMember.getMemberHeadUrl());
                    groupMember.setJoinTime(drTeamMember.getCreatedAt());
                    return groupMember;
                }).collect(Collectors.toList());
            }
            // 群信息
            ImGroup imGroup = new ImGroup();
            imGroup.setGroupId(groupId);
            imGroup.setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR);
            imGroup.setGroupName(groupName);
            imGroup.setOwner(ucTeamLeaderId);
            imGroup.setDescription(groupName);
            imGroup.setMaxMembers(CommonConstant.EM_GROUP_MEMBER_MAX_CNT);
            imGroup.setCreateTime(teamCreatedAt);
            imGroup.setOwnerInfo(owner);
            imGroup.setDeleteFlag(false);
            // 该字段存医生团队的id
            imGroup.setGroupBusinessId(String.valueOf(teamId));
            imGroup.setGroupMembers(mongoGroupMembers);

            // 创建成功后保存数据库
            imGroupMongoService.saveGroupInfo(imGroup);

            //记录群成员快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            success++;
            long end = System.currentTimeMillis();
            log.info("registerDoctorTeam：一共{}个,已成功{}个，本次耗时{}ms,累计耗时{}ms", total, success, begin - end, beginAll - end);
        }
        log.info("registerDoctorTeam over：一共{}个,成功{}个，失败{}个,共耗时{}ms", total, success, fail, beginAll - System.currentTimeMillis());
        return CommonResponse.success();
    }


    @Override
    public CommonResponse registerDoctorTeamByTeamIds(List<Long> teamIds) {
        int success = 0;
        int fail = 0;
        // 查询团队
        Wrapper<DrTeam> drTeamLambdaQueryWrapper = Wrappers.<DrTeam>lambdaQuery()
                .in(DrTeam::getId, teamIds)
                .eq(DrTeam::getIsDeleted, 0)
                .eq(DrTeam::getGroupId, "");//未注册环信
        List<DrTeam> drTeams = iDrTeamService.list(drTeamLambdaQueryWrapper);

        if (CollectionUtils.isEmpty(drTeams)) {
            return CommonResponse.success("没有团队数据");
        }
        int total = drTeams.size();
        log.info("registerDoctorTeamByTeamIds：一共{}个团队需要处理", total);
        // 查询团队成员
        Wrapper<DrTeamMember> drTeamMemberLambdaQueryWrapper = Wrappers.<DrTeamMember>lambdaQuery()
                .in(DrTeamMember::getTeamId, teamIds)
                .eq(DrTeamMember::getIsDeleted, 0);
        List<DrTeamMember> drTeamMembers = iDrTeamMemberService.list(drTeamMemberLambdaQueryWrapper);
        Map<Long, List<DrTeamMember>> teamIdMap = drTeamMembers.stream().collect(Collectors.groupingBy(DrTeamMember::getTeamId));
        log.info("registerDoctorTeamByTeamIds：一共{}个团队成员需要处理", drTeamMembers.size());
        long beginAll = System.currentTimeMillis();
        for (DrTeam drTeam : drTeams) {
            long begin = System.currentTimeMillis();
            Long teamId = drTeam.getId();
            Long teamLeaderId = drTeam.getTeamLeaderId();
            Long ucTeamLeaderId = drTeam.getUcTeamLeaderId();
            String teamLeaderName = drTeam.getTeamLeaderName();
            String headImage = drTeam.getHeadImage();
            Date teamCreatedAt = drTeam.getCreatedAt();
            String groupName = String.format(CommonConstant.DOCTOR_TEAM_NAME, teamLeaderName);

            //注册环信群构建群成员信息
            List<GroupMemberDTO> createEmGroupMembers = new ArrayList<>();
            // 当前团队的成员信息
            List<DrTeamMember> myTeamMembers = teamIdMap.get(teamId);
            if (!CollectionUtils.isEmpty(myTeamMembers)) {
                createEmGroupMembers = myTeamMembers.stream().map(drTeamMember -> {
                    GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
                    groupMemberDTO.setGroupRole(Constant.GROUP_ROLE.MEMBER);
                    groupMemberDTO.setUserId(drTeamMember.getUcMemberId());
                    groupMemberDTO.setOldUserId(drTeamMember.getMemberId());
                    groupMemberDTO.setUsername(drTeamMember.getMemberName());
                    groupMemberDTO.setIdentityType(drTeamMember.getMemberType());
                    groupMemberDTO.setHeadUrl(drTeamMember.getMemberHeadUrl());
                    return groupMemberDTO;
                }).collect(Collectors.toList());
            }

            /** 构建注册环信对象 */
            CreateGroupDTO createGroupDTO = new CreateGroupDTO();
            createGroupDTO.setGroupMembers(createEmGroupMembers);
            createGroupDTO.setMaxMembers(CommonConstant.EM_GROUP_MEMBER_MAX_CNT);
            createGroupDTO.setGroupName(groupName);
            //不需要再转环信id，因为群主就是医生，而医生的用户中心id和环信的id是一致的
            createGroupDTO.setOwner(ucTeamLeaderId);
            createGroupDTO.setDescription("");

            CommonResponse<CreateGroupVO> commonResponse = null;
            try {
                rateLimiter.acquire();
                /** 注册环信 */
                commonResponse = groupManager.createPublicGroup(createGroupDTO);
                if (!commonResponse.isSuccess()) {
                    log.error("registerDoctorTeamByTeamIds初始化医生团队时，createPublicGroup失败，teamId:[{}],teamName:[{}],原因：{}", teamId, drTeam.getTeamName(), commonResponse.getMsg());
                    fail++;
                    continue;
                }
            } catch (Exception e) {
                log.error("registerDoctorTeamByTeamIds初始化医生团队时，createPublicGroup异常：teamId:[{}],", teamId, e);
                fail++;
                continue;
            }
            String groupId = commonResponse.getData().getGroupId();
            if (StringUtils.isEmpty(groupId)) {
                log.error("registerDoctorTeamByTeamIds初始化医生团队时，groupId为空：teamId:[{}],", teamId);
                fail++;
                continue;
            }

//            try {
//                Thread.sleep(20);
//            } catch (InterruptedException e) {
//                e.printStackTrace();
//            }
            /** 更新DrTeam的group_id字段 */
            DrTeam newDrTeam = new DrTeam();
            newDrTeam.setId(teamId);
            newDrTeam.setGroupId(groupId);
            iDrTeamService.updateById(newDrTeam);

            /** 保存群信息到mongo */
            // 群主信息
            GroupMember owner = new GroupMember();
            owner.setIdentityType(UserTypeEnum.DOCTOR.getValue());
            owner.setOldUserId(teamLeaderId);
            owner.setUserId(ucTeamLeaderId);
            owner.setUsername(teamLeaderName);
            owner.setHeadUrl(headImage);
            owner.setJoinTime(teamCreatedAt);
            owner.setGroupRole(Constant.GROUP_ROLE.OWNER);
            // 群成员信息
            List<GroupMember> mongoGroupMembers = new ArrayList<>();
            if (!CollectionUtils.isEmpty(myTeamMembers)) {
                mongoGroupMembers = myTeamMembers.stream().map(drTeamMember -> {
                    GroupMember groupMember = new GroupMember();
                    groupMember.setGroupRole(Constant.GROUP_ROLE.MEMBER);
                    groupMember.setUserId(drTeamMember.getUcMemberId());
                    groupMember.setOldUserId(drTeamMember.getMemberId());
                    groupMember.setUsername(drTeamMember.getMemberName());
                    groupMember.setIdentityType(drTeamMember.getMemberType());
                    groupMember.setHeadUrl(drTeamMember.getMemberHeadUrl());
                    groupMember.setJoinTime(drTeamMember.getCreatedAt());
                    return groupMember;
                }).collect(Collectors.toList());
            }
            // 群信息
            ImGroup imGroup = new ImGroup();
            imGroup.setGroupId(groupId);
            imGroup.setGroupType(Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR);
            imGroup.setGroupName(groupName);
            imGroup.setOwner(ucTeamLeaderId);
            imGroup.setDescription(groupName);
            imGroup.setMaxMembers(CommonConstant.EM_GROUP_MEMBER_MAX_CNT);
            imGroup.setCreateTime(teamCreatedAt);
            imGroup.setOwnerInfo(owner);
            imGroup.setDeleteFlag(false);
            // 该字段存医生团队的id
            imGroup.setGroupBusinessId(String.valueOf(teamId));
            imGroup.setGroupMembers(mongoGroupMembers);

            // 创建成功后保存数据库
            imGroupMongoService.saveGroupInfo(imGroup);

            //记录群成员快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            success++;
            long end = System.currentTimeMillis();
            log.info("registerDoctorTeamByTeamIds：一共{}个,已成功{}个，本次耗时{}ms,累计耗时{}ms", total, success, begin - end, beginAll - end);
        }
        log.info("registerDoctorTeamByTeamIds over：一共{}个,成功{}个，失败{}个,共耗时{}ms", total, success, fail, beginAll - System.currentTimeMillis());
        return CommonResponse.success();
    }

    @Override
    public CommonResponse updateDoctorTeamGroupName() {
        int success = 0;
        // 查询团队
        Wrapper<DrTeam> drTeamLambdaQueryWrapper = Wrappers.<DrTeam>lambdaQuery()
                .eq(DrTeam::getIsDeleted, 0)
                .eq(DrTeam::getDismissFlag, 0)
                .select(DrTeam::getGroupId, DrTeam::getTeamName);
        List<DrTeam> drTeams = iDrTeamService.list(drTeamLambdaQueryWrapper);

        if (CollectionUtils.isEmpty(drTeams)) {
            return CommonResponse.success("没有团队数据");
        }
        int total = drTeams.size();
        log.info("updateDoctorTeamGroupName：一共{}个团队需要处理", total);
        long beginAll = System.currentTimeMillis();
        ImGroup group = new ImGroup();
        for (DrTeam drTeam : drTeams) {
            group.setGroupId(drTeam.getGroupId());
            group.setGroupName(drTeam.getTeamName());
            imGroupMongoService.updateTeamName(group);
            success++;
            log.info("updateDoctorTeamGroupName：一共{}个,已成功{}个", total, success);
        }
        log.info("updateDoctorTeamGroupName over：一共{}个,成功{}个,共耗时{}ms", total, success, beginAll - System.currentTimeMillis());
        return CommonResponse.success();

    }

    @Override
    public CommonResponse<Void> repairGroupHeadUrl(List<String> groupIds) {
        // 当前页是从0开始
        int page = 0;
        final int size = 500;
        int sum = 0;
        long sumCost = 0L;
        Sort sort = Sort.by("_id");

        // 患者的医助团队不需要处理
//        Criteria criteria = Criteria.where("groupType").in(Arrays.asList(0, 1)).and("flag").exists(false);
        Criteria criteria = Criteria.where("groupType").in(Arrays.asList(0, 1));
        if (!CollectionUtils.isEmpty(groupIds)) {
            //用于线上环境测试
            criteria.and("groupId").in(groupIds);
        }
        Query query = Query.query(criteria);

        long total = mongoTemplate.count(query, ImGroup.class);
        log.info("repairGroupHeadUrl：一共{}条数据需要处理，分{}次处理", total, total / size + 1);

        long begin = System.currentTimeMillis();
        for (; ; ) {
            long beginIn = System.currentTimeMillis();
            Pageable pageable = PageRequest.of(page, size, sort);
            query.with(pageable);
            List<ImGroup> imGroups = mongoTemplate.find(query, ImGroup.class);

            if (CollectionUtils.isEmpty(imGroups)) {
                break;
            }
            int currentSize = imGroups.size();
            sum = sum + currentSize;
            List<Pair<Query, Update>> pairs = new ArrayList<>();
            for (ImGroup imGroup : imGroups) {
                Query groupIdQuery = Query.query(Criteria.where("groupId").is(imGroup.getGroupId()));
                Update update = new Update();
                //标志这条数据已经处理过
                update.set("flag", 1);

                // 处理群主头像url，groupType为0和1的群的群主都是医生
                GroupMember ownerInfo = imGroup.getOwnerInfo();
                if (ownerInfo != null) {
                    String headUrl = ownerInfo.getHeadUrl();
                    if (StringUtils.isNotEmpty(headUrl)) {
                        if (headUrl.startsWith("http:") || headUrl.startsWith("https:")) {
                            // 替换域名为七牛云域名
                            String newHeadUrl = headUrl.replaceAll("(http|https):\\/\\/[^/]+", pathPrefix);
                            update.set("ownerInfo.headUrl", newHeadUrl);
                        }
                    }
                }

                // 医生团队群，还需要处理群成员头像路径
                if (imGroup.getGroupType() == 1) {
                    List<GroupMember> groupMembers = imGroup.getGroupMembers();
                    if (!CollectionUtils.isEmpty(groupMembers)) {
                        List<GroupMember> members = groupMembers.stream().map(groupMember -> {
                            String groupMemberHeadUrl = groupMember.getHeadUrl();
                            if (StringUtils.isNotEmpty(groupMemberHeadUrl)) {
                                String newUrl = groupMemberHeadUrl.replaceAll("(http|https):\\/\\/[^/]+", pathPrefix);
                                groupMember.setHeadUrl(newUrl);
                            }
                            return groupMember;
                        }).collect(Collectors.toList());
                        update.set("groupMembers", members);
                    }
                }
                // 构建批操作对象
                pairs.add(Pair.of(groupIdQuery, update));

            }
            /**
             * BulkOperations.BulkMode.UNORDERED 和 BulkOperations.BulkMode.ORDERED的区别：
             * UNORDERED是平行处理，即使某条记录出错了，其余的也会继续处理；
             * ORDERED是队列排序处理，只要中途有个失败了，那么后续的操作流程就会终止了。
             */
            if (!CollectionUtils.isEmpty(pairs)) {
                BulkOperations operations = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ImGroup.class);
                operations.updateMulti(pairs);
                BulkWriteResult execute = operations.execute();
                log.info("repairGroupHeadUrl第{}次处理,mongo批处理结果:{}", page + 1, execute);
            }
            long thisCost = System.currentTimeMillis() - beginIn;
            sumCost += thisCost;
            page++;
            log.info("repairGroupHeadUrl第{}次处理，共{}条，本次处理{}条，累计处理{}条，还剩{}条，本次耗时:{}s,累计耗时：{}s", page, total, currentSize, sum, total - sum, thisCost / 1000, sumCost / 1000);

        }
        log.info("repairGroupHeadUrl处理完成，共处理{}条，总耗时:{}s", sum, (System.currentTimeMillis() - begin) / 1000);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> repairChatRecordFileUrl(List<Long> msgIds) {

        // 从0开始，不能从1
        int page = 0;
        final int size = 500;
        int sum = 0;
        long sumCost = 0L;
        Sort sort = Sort.by("_id");

        //患者的医助团队不需要处理
        Criteria criteria = Criteria.where("msgType").in(Arrays.asList(20002, 20003, 20004))
                // 2021-10-18 00:11:35:215 以前的数据，共【730987】条
                .and("timestamp").lte(1634487095215L);
//                .and("flag").exists(false);
        if (!CollectionUtils.isEmpty(msgIds)) {
            //用于线上环境测试
            criteria.and("msg_id").in(msgIds);
        }
        Query query = Query.query(criteria);

        long total = mongoTemplate.count(query, ChatRecord.class);
        log.info("repairChatRecordFileUrl：一共{}条数据需要处理，分{}次处理", total, total / size + 1);

        long begin = System.currentTimeMillis();
        for (; ; ) {
            long beginIn = System.currentTimeMillis();
            Pageable pageable = PageRequest.of(page, size, sort);
            query.with(pageable);
            List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);

            if (CollectionUtils.isEmpty(chatRecords)) {
                break;
            }
            int currentSize = chatRecords.size();
            sum += currentSize;
            List<Pair<Query, Update>> pairs = new ArrayList<>();
            for (ChatRecord chatRecord : chatRecords) {
//                ObjectId objectId = new ObjectId(chatRecord.get_id());
//                Query idQuery = Query.query(Criteria.where("_id").is(objectId));
                Query idQuery = Query.query(Criteria.where("msg_id").is(chatRecord.getMsgId()));
                Update update = new Update();
                // 标志这条数据已经处理过
                update.set("flag", 1);

                Map<String, Object> fileMap = Optional.ofNullable(chatRecord.getPayload())
                        .map(PayLoad::getBodies)
                        .map(maps -> maps.get(0))
                        .orElse(new HashMap<>());
                if (!CollectionUtils.isEmpty(fileMap)) {
                    String fileUrl = fileMap.get("url").toString();
                    if (StringUtils.isEmpty(fileUrl)) {
                        continue;
                    }

                    String newFileUrl = fileUrl.replaceFirst("(http|https):\\/\\/[^/]+", pathPrefix);
                    fileMap.put("url", newFileUrl);

                    List<Map<String, Object>> bodyList = new ArrayList<>();
                    bodyList.add(fileMap);
                    update.set("payload.bodies", bodyList);
                }
                // 构建批操作对象
                pairs.add(Pair.of(idQuery, update));

            }
            /**
             * BulkOperations.BulkMode.UNORDERED 和 BulkOperations.BulkMode.ORDERED的区别：
             * UNORDERED是平行处理，即使某条记录出错了，其余的也会继续处理；
             * ORDERED是队列排序处理，只要中途有个失败了，那么后续的操作流程就会终止了。
             */
            if (!CollectionUtils.isEmpty(pairs)) {
                BulkOperations operations = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ChatRecord.class);
                operations.updateMulti(pairs);
                BulkWriteResult execute = operations.execute();
                log.info("repairChatRecordFileUrl第{}次处理,mongo批处理结果:{}", page + 1, execute);
            }
            long thisCost = System.currentTimeMillis() - beginIn;
            sumCost += thisCost;
            page++;
            log.info("repairChatRecordFileUrl第{}次处理，共{}条，本次处理{}条，累计处理{}条，还剩{}条，本次耗时:{}s,累计耗时：{}s", page, total, currentSize, sum, total - sum, thisCost / 1000, sumCost / 1000);

        }
        log.info("repairChatRecordFileUrl处理完成，共处理{}条，总耗时:{}s", sum, (System.currentTimeMillis() - begin) / 1000);
        return CommonResponse.success();
    }

    public static void main(String[] args) {
        String headUrl = "https://img1.drstrong.cn/doctor/images/photo/1001295/f3586059-80cf-4fde-9563-09e89f3330a0.jpg";
        String newHeadUrl = headUrl.replaceAll("(http|https):\\/\\/[^/]+", "http://filetest.drstrong.cn");
        String newHeadUrl2 = headUrl.replaceAll("(http|https):\\/\\/[^/]+", "");
        System.out.println(newHeadUrl);
        System.out.println(newHeadUrl2);
    }
//################################################################################################################################

    @Override
    public CommonResponse<Void> repairGroupHeadUrl2(List<String> groupIds) {
        final String redisKey = "repairGroupHeadUrl2";
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 4, TimeUnit.HOURS);
        if (absent == null || !absent) {
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }
        int page = 0;
        final int size = 500;
        int sum = 0;
        long sumCost = 0L;

        // 患者的医助团队不需要处理
        Criteria criteria = Criteria.where("groupType").in(Arrays.asList(0, 1)).and("flag").exists(false);
        if (!CollectionUtils.isEmpty(groupIds)) {
            //用于线上环境测试
            criteria.and("groupId").in(groupIds);
        }
        Query query = Query.query(criteria);
        long total = mongoTemplate.count(query, ImGroup.class);
        long handleTimes = total / size + 1;
        log.info("repairGroupHeadUrl2：一共{}条数据需要处理，分{}次处理", total, handleTimes);

        query.limit(size);
        long begin = System.currentTimeMillis();
        for (; ; ) {
            boolean keyFlag = redisTemplate.hasKey(redisKey);
            // 手动终止操作
            if (!keyFlag) {
                break;
            }
            if (page > handleTimes + 10) {
                // 防止死循环
                break;
            }
            long beginIn = System.currentTimeMillis();
            List<ImGroup> imGroups = mongoTemplate.find(query, ImGroup.class);

            if (CollectionUtils.isEmpty(imGroups)) {
                break;
            }
            int currentSize = imGroups.size();
            sum = sum + currentSize;
            List<Pair<Query, Update>> pairs = new ArrayList<>();
            for (ImGroup imGroup : imGroups) {
                Query groupIdQuery = Query.query(Criteria.where("groupId").is(imGroup.getGroupId()));
                Update update = new Update();
                //标志这条数据已经处理过
                update.set("flag", 1);

                // 处理群主头像url，groupType为0和1的群的群主都是医生
                GroupMember ownerInfo = imGroup.getOwnerInfo();
                if (ownerInfo != null) {
                    String headUrl = ownerInfo.getHeadUrl();
                    if (StringUtils.isNotEmpty(headUrl)) {
                        if (headUrl.startsWith("http:") || headUrl.startsWith("https:")) {
                            // 替换域名为七牛云域名
                            String newHeadUrl = headUrl.replaceAll("(http|https):\\/\\/[^/]+", pathPrefix);
                            update.set("ownerInfo.headUrl", newHeadUrl);
                        }
                    }
                }

                // 医生团队群，还需要处理群成员头像路径
                if (imGroup.getGroupType() == 1) {
                    List<GroupMember> groupMembers = imGroup.getGroupMembers();
                    if (!CollectionUtils.isEmpty(groupMembers)) {
                        List<GroupMember> members = groupMembers.stream().map(groupMember -> {
                            String groupMemberHeadUrl = groupMember.getHeadUrl();
                            if (StringUtils.isNotEmpty(groupMemberHeadUrl)) {
                                String newUrl = groupMemberHeadUrl.replaceAll("(http|https):\\/\\/[^/]+", pathPrefix);
                                groupMember.setHeadUrl(newUrl);
                            }
                            return groupMember;
                        }).collect(Collectors.toList());
                        update.set("groupMembers", members);
                    }
                }
                // 构建批操作对象
                pairs.add(Pair.of(groupIdQuery, update));

            }
            /**
             * BulkOperations.BulkMode.UNORDERED 和 BulkOperations.BulkMode.ORDERED的区别：
             * UNORDERED是平行处理，即使某条记录出错了，其余的也会继续处理；
             * ORDERED是队列排序处理，只要中途有个失败了，那么后续的操作流程就会终止了。
             */
            if (!CollectionUtils.isEmpty(pairs)) {
                BulkOperations operations = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ImGroup.class);
                operations.updateMulti(pairs);
                BulkWriteResult execute = operations.execute();
                log.info("repairGroupHeadUrl2第{}次处理,mongo批处理结果:{}", page + 1, execute);
            }
            long thisCost = System.currentTimeMillis() - beginIn;
            sumCost += thisCost;
            page++;
            log.info("repairGroupHeadUrl2第{}次处理，共{}条，本次处理{}条，累计处理{}条，还剩{}条，本次耗时:{}s,累计耗时：{}s", page, total, currentSize, sum, total - sum, thisCost / 1000, sumCost / 1000);

        }
        log.info("repairGroupHeadUrl2处理完成，共处理{}条，总耗时:{}s", sum, (System.currentTimeMillis() - begin) / 1000);

        Boolean deleteFlag = redisTemplate.delete(redisKey);
        log.info("repairChatRecordFileUrl2删除key结果：{}", deleteFlag);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> repairChatRecordFileUrl2(List<Long> msgIds) {
        String redisKey = "repairChatRecordFileUrl2";
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 4, TimeUnit.HOURS);
        if (absent == null || !absent) {
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }
        int page = 0;
        final int size = 500;
        int sum = 0;
        long sumCost = 0L;

        Criteria criteria = Criteria.where("msgType").in(Arrays.asList(20002, 20003, 20004))
                // 2021-10-18 00:11:35:215 以前的数据，共【730987】条
                .and("timestamp").lte(1634487095215L)
                .and("flag").exists(false);
        if (!CollectionUtils.isEmpty(msgIds)) {
            //用于线上环境测试
            criteria.and("msg_id").in(msgIds);
        }
        Query query = Query.query(criteria);
        long total = mongoTemplate.count(query, ChatRecord.class);
        long handleTimes = total / size + 1;
        log.info("repairChatRecordFileUrl2：一共{}条数据需要处理，分{}次处理", total, handleTimes);
        query.limit(size);
        long begin = System.currentTimeMillis();
        for (; ; ) {
            boolean keyFlag = redisTemplate.hasKey(redisKey);
            // 手动终止操作
            if (!keyFlag) {
                break;
            }

            if (page > handleTimes + 10) {
                long left = mongoTemplate.count(query, ChatRecord.class);
                log.info("repairChatRecordFileUrl2跳出死循环：{}", left);
                // 防止死循环
                break;
            }


            long beginIn = System.currentTimeMillis();
            List<ChatRecord> chatRecords = mongoTemplate.find(query, ChatRecord.class);

            if (CollectionUtils.isEmpty(chatRecords)) {
                break;
            }
            int currentSize = chatRecords.size();
            sum += currentSize;
            List<Pair<Query, Update>> pairs = new ArrayList<>();
            for (ChatRecord chatRecord : chatRecords) {
                try {
                    Query idQuery = Query.query(Criteria.where("msg_id").is(chatRecord.getMsgId()));
                    Update update = new Update();
                    // 标志这条数据已经处理过
                    update.set("flag", 1);

                    Map<String, Object> fileMap = Optional.ofNullable(chatRecord.getPayload())
                            .map(PayLoad::getBodies)
                            .map(maps -> maps.get(0))
                            .orElse(new HashMap<>());
                    if (!CollectionUtils.isEmpty(fileMap)) {
                        String fileUrl = fileMap.getOrDefault("url", "").toString();
                        if (!StringUtils.isEmpty(fileUrl)) {
                            String newFileUrl = fileUrl.replaceFirst("(http|https):\\/\\/[^/]+", pathPrefix);
                            fileMap.put("url", newFileUrl);

                            List<Map<String, Object>> bodyList = new ArrayList<>();
                            bodyList.add(fileMap);
                            update.set("payload.bodies", bodyList);
                        }
                    }
                    // 构建批操作对象
                    pairs.add(Pair.of(idQuery, update));
                } catch (Exception e) {
                    log.error("repairChatRecordFileUrl2异常，记录={}", chatRecord, e);
                }
            }
            /**
             * BulkOperations.BulkMode.UNORDERED 和 BulkOperations.BulkMode.ORDERED的区别：
             * UNORDERED是平行处理，即使某条记录出错了，其余的也会继续处理；
             * ORDERED是队列排序处理，只要中途有个失败了，那么后续的操作流程就会终止了。
             */
            if (!CollectionUtils.isEmpty(pairs)) {
                BulkOperations operations = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, ChatRecord.class);
                operations.updateMulti(pairs);
                BulkWriteResult execute = operations.execute();
                log.info("repairChatRecordFileUr2第{}次处理,mongo批处理结果:{}", page + 1, execute);
            }
            long thisCost = System.currentTimeMillis() - beginIn;
            sumCost += thisCost;
            page++;
            log.info("repairChatRecordFileUrl2第{}次处理，共{}条，本次处理{}条，累计处理{}条，还剩{}条，本次耗时:{}s,累计耗时：{}s", page, total, currentSize, sum, total - sum, thisCost / 1000, sumCost / 1000);

        }
        log.info("repairChatRecordFileUrl2处理完成，共处理{}条，总耗时:{}s", sum, (System.currentTimeMillis() - begin) / 1000);
        Boolean deleteFlag = redisTemplate.delete(redisKey);
        log.info("repairChatRecordFileUrl2删除key结果：{}", deleteFlag);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> handlePrivateGroup(List<String> groupIds) {
        String redisKey = "handlePrivateChatGroup";
        // 控制同一用户同一操作不能同时进行
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "DEALING", 24, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", redisKey);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        try {
            //获取所有历史私聊群
            List<ImGroup> imGroups = new ArrayList<>();
            if (!CollectionUtils.isEmpty(groupIds)) {
                imGroups = imGroupMongoService.getGroupInfos(groupIds, Constant.GROUP_TYPE.PATIENT_TO_DA);
            } else {
                imGroups = imGroupMongoService.getAllHistoryPrivateGroup();
            }
            int total = imGroups.size();
            int page = 0;
            int sum = 0;
            long sumCost = 0L;
            long begin = System.currentTimeMillis();
            if (!CollectionUtils.isEmpty(imGroups)) {
                Set<Long> ucPatientIds = imGroups.stream().map(ImGroup::getOwner).collect(Collectors.toSet());
                //私聊群患者关联医生
                List<PatientPersonalDoctor> patientPersonalDoctors = patientPersonalDoctorService.list(Wrappers.<PatientPersonalDoctor>lambdaQuery()
                        .in(PatientPersonalDoctor::getUcPatientId, ucPatientIds)
                        .eq(PatientPersonalDoctor::getRelationFlag, 0)
                        .gt(PatientPersonalDoctor::getUcDoctorId, 0)
                        .select(PatientPersonalDoctor::getUcDoctorId, PatientPersonalDoctor::getCreateAt, PatientPersonalDoctor::getUcPatientId, PatientPersonalDoctor::getPatientId, PatientPersonalDoctor::getDoctorId)
                );
                //患者对应关注的医生列表
                Map<Long, List<PatientPersonalDoctor>> relationMap = patientPersonalDoctors.stream().filter(p -> null != p.getUcDoctorId() && null != p.getUcPatientId()).collect(Collectors.groupingBy(PatientPersonalDoctor::getUcPatientId));
                //医生用户中心id列表
                Set<Long> ucDoctorIds = patientPersonalDoctors.stream().map(PatientPersonalDoctor::getUcDoctorId).collect(Collectors.toSet());
                //医生业务id列表
                Set<Long> doctorIds = patientPersonalDoctors.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet());
                //白名单医生列表
                List<DaGenerateOrderWhiteList> whiteLists = daGenerateOrderWhiteListService.list(Wrappers.<DaGenerateOrderWhiteList>lambdaQuery().in(DaGenerateOrderWhiteList::getDoctorId, doctorIds));
                //白名单医生ids
                Set<Long> whiteListIds = whiteLists.stream().map(DaGenerateOrderWhiteList::getDoctorId).collect(Collectors.toSet());
                //医生列表
                List<Doctor> doctorList = doctorService.list(Wrappers.<Doctor>lambdaQuery().in(Doctor::getUcUserId, ucDoctorIds).select(Doctor::getUcUserId, Doctor::getName, Doctor::getId));
                //患者列表
                List<Patient> patientList = patientService.list(Wrappers.<Patient>lambdaQuery().in(Patient::getUcUserId, ucPatientIds).select(Patient::getUcUserId, Patient::getName, Patient::getId, Patient::getNickName, Patient::getStatus));
                Map<Long, List<Doctor>> doctorMap = doctorList.stream().collect(Collectors.groupingBy(Doctor::getUcUserId));
                Map<Long, List<Patient>> patientMap = patientList.stream().collect(Collectors.groupingBy(Patient::getId));
                List<String> groupIdList = new ArrayList<>();
                //白名单结果
                Set<Long> whiteListResult = new HashSet<>();
                //群更新失败结果集
                Set<String> updateFailResult = new HashSet<>();
                //群更新成功结果集
                Set<String> updateSuccessResult = new HashSet<>();
                for (ImGroup i : imGroups) {
                    boolean keyFlag = redisTemplate.hasKey(redisKey);
                    // 手动终止操作
                    if (!keyFlag) {
                        break;
                    }
                    long beginIn = System.currentTimeMillis();
                    //清空白名单交集
                    whiteListResult.clear();
                    whiteListResult.addAll(whiteListIds);
                    Long ucPatientId = i.getOwner();
                    //患者关注医生列表
                    List<PatientPersonalDoctor> personalDoctorList = relationMap.get(ucPatientId);
                    if (!CollectionUtils.isEmpty(personalDoctorList)) {
                        //校验关注的医生是否存在白名单中
                        whiteListResult.retainAll(personalDoctorList.stream().map(PatientPersonalDoctor::getDoctorId).collect(Collectors.toSet()));
                        //关联的医生中优先取白名单中最早关注的，没有在白名单中只取最早关注的
                        if (!CollectionUtils.isEmpty(whiteListResult)) {
                            //过滤掉非白名单医生
                            personalDoctorList = personalDoctorList.stream().filter(p -> whiteListResult.contains(p.getDoctorId())).collect(Collectors.toList());
                        }
                        //时间正序排序
                        personalDoctorList = personalDoctorList.stream().sorted(Comparator.comparing(PatientPersonalDoctor::getCreateAt)).collect(Collectors.toList());
                        //取患者最早关注的一个医生关联信息
                        PatientPersonalDoctor patientPersonalDoctor = personalDoctorList.get(0);
                        //群成员
                        List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(i);
                        //医生助手信息joinAndGetDaMemberInfoNew
                        List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
                        if (null != patientPersonalDoctor && null != doctorMap.get(patientPersonalDoctor.getUcDoctorId()) && null != patientMap.get(patientPersonalDoctor.getPatientId())) {
                            //TODO 先上预发环境，暂时不清理医助
                            //所有医生助手移出群聊
                            doctorAssistants.forEach(da -> {
                                groupService.removeGroupMember(i.getGroupId(), da.getUcUserId(), UserTypeEnum.DOCTOR_ASSISTANT);
                            });
                            //更新私聊群groupBusinessId
                            Patient p = patientMap.get(patientPersonalDoctor.getPatientId()).get(0);
                            Doctor d = doctorMap.get(patientPersonalDoctor.getUcDoctorId()).get(0);
                            String patientName = p.getName() != null ? p.getName() : (p.getNickName() != null ? p.getNickName() : "患者" + p.getUcUserId());
                            String groupName = patientName + "-" + d.getName();
                            String description = patientName + "-" + d.getName() + "的患者私聊群";
                            boolean result = imGroupMongoService.updatePrivateGroupBusinessId(i.getGroupId(), String.valueOf(patientPersonalDoctor.getUcDoctorId()), groupName, description);
                            if (result) {
                                //更新私聊群工单
                                LambdaUpdateWrapper<DaWorkOrder> updateWrapper = Wrappers.<DaWorkOrder>lambdaUpdate()
                                        .set(DaWorkOrder::getUcDoctorId, d.getUcUserId())
                                        .set(DaWorkOrder::getDoctorId, d.getId())
                                        .eq(DaWorkOrder::getAssistantPatientGroupId, i.getGroupId())
                                        .eq(DaWorkOrder::getEventId, "PatientHaveQuestion")
                                        .eq(DaWorkOrder::getUcDoctorId, 0);
                                daWorkOrderService.update(updateWrapper);
                                updateSuccessResult.add(i.getGroupId());
                                log.info("私聊群groupBusinessId更新成功,groupId:{}", i.getGroupId());
                            } else {
                                updateFailResult.add(i.getGroupId());
                                log.error("私聊群groupBusinessId更新失败,groupId:{}", i.getGroupId());
                            }
                        }
                    }
                    long thisCost = System.currentTimeMillis() - beginIn;
                    sumCost += thisCost;
                    page++;
                    sum++;
                    log.info("handlePrivateGroup第{}次处理，共{}条，累计处理{}条，还剩{}条，本次耗时:{}s,累计耗时：{}s", page, total, sum, total - sum, thisCost / 1000, sumCost / 1000);
                }
                log.info("私聊群历史数据处理,私聊群一共total:{},共处理{}条,总耗时:{}s, 更新失败updateFailResult:{}", total, sum, (System.currentTimeMillis() - begin) / 1000, updateFailResult);
            }
        } finally {
            redisTemplate.delete(redisKey);
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> handleYzExitPrivateGroup(List<String> groupIds) {
        String redisKey = "handleYzExitPrivateGroup";
        // 控制同一用户同一操作不能同时进行
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "DEALING", 24, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", redisKey);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        try {
            int page = 0;
            int sum = 0;
            long sumCost = 0L;
            long begin = System.currentTimeMillis();
            //获取所有历史私聊群
            List<ImGroup> imGroups = new ArrayList<>();
            if (!CollectionUtils.isEmpty(groupIds)) {
                imGroups = imGroupMongoService.getGroupInfos(groupIds, Constant.GROUP_TYPE.PATIENT_TO_DA);
            } else {
                imGroups = imGroupMongoService.getAllPrivateGroup();
            }
            int total = imGroups.size();
            //群更新失败结果集
            Set<String> updateFailResult = new HashSet<>();
            if (!CollectionUtils.isEmpty(imGroups)) {
                for (ImGroup imGroup : imGroups) {
                    boolean keyFlag = redisTemplate.hasKey(redisKey);
                    // 手动终止操作
                    if (!keyFlag) {
                        break;
                    }
                    long beginIn = System.currentTimeMillis();
                    //群成员
                    List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(imGroup);
                    //医生助手信息
                    List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
                    //所有医生助手移出群聊
                    doctorAssistants.forEach(da -> {
                        CommonResponse<Void> response = groupService.removeGroupMember(imGroup.getGroupId(), da.getUcUserId(), UserTypeEnum.DOCTOR_ASSISTANT);
                        if (!response.isSuccess()) {
                            updateFailResult.add(imGroup.getGroupId());
                        }
                    });
                    long thisCost = System.currentTimeMillis() - beginIn;
                    sumCost += thisCost;
                    page++;
                    sum++;
                    log.info("handleYzExitPrivateGroup第{}次处理，共{}条，累计处理{}条，还剩{}条，本次耗时:{}s,累计耗时：{}s", page, total, sum, total - sum, thisCost / 1000, sumCost / 1000);
                }
            }
            log.info("医助退出私聊群处理,私聊群一共total:{},共处理{}条,总耗时:{}s, 更新失败updateFailResult:{}", total, sum, (System.currentTimeMillis() - begin) / 1000, updateFailResult);
        } finally {
            redisTemplate.delete(redisKey);
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<List<Long>> getDaWorkOrderStatus() {
        //获取所有私聊群
        List<ImGroup> imGroups = imGroupMongoService.getAllHistoryPrivateGroup();
        //私聊群医助用户中心id
        Set<Long> daUcUserIdsSet = new HashSet<>();
        imGroups.forEach(i -> {
            //群成员
            List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(i);
            //医生助手信息
            List<GroupMemberInfoVO> doctorAssistants = getDaGroupMemberInfoVOS(vos, GroupMemberContant.DOCTOR_ASSISTANT);
            doctorAssistants.forEach(da -> {
                daUcUserIdsSet.add(da.getUcUserId());
            });
        });
        List<Long> daUcUserIds = new ArrayList<>();
        daUcUserIds.addAll(daUcUserIdsSet);
        List<DaWorkOrder> daWorkOrders = daWorkOrderService.list(
                Wrappers.<DaWorkOrder>lambdaQuery().in(DaWorkOrder::getUcAssistantId, daUcUserIds).lt(DaWorkOrder::getOrderStatus, 4).select(DaWorkOrder::getId));
        List<Long> workOrderIds = daWorkOrders.stream().map(DaWorkOrder::getId).collect(Collectors.toList());
        return CommonResponse.success(workOrderIds);
    }

    @Override
    public CommonResponse<Void> privateGroupDirtyData() {
        String redisKey = "privateGroupDirtyDataHandle";
        // 控制同一用户同一操作不能同时进行
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "DEALING", 8, TimeUnit.HOURS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", redisKey);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        try {
            //根据groupType=2,groupBusinessId的长度小于6查询出所有群聊
            List<ImGroup> privateGroupDirtyData = imGroupMongoService.getPrivateGroupDirtyData();
            log.info("私聊群脏数据条数:size:{}", privateGroupDirtyData.size());
            if (!CollectionUtils.isEmpty(privateGroupDirtyData)) {
                Set<Long> doctorIds = privateGroupDirtyData.stream().map(g -> Long.valueOf(g.getGroupBusinessId())).collect(Collectors.toSet());
                Map<Long, Doctor> doctorMap = getDoctorMap(doctorIds);
                for (ImGroup s : privateGroupDirtyData) {
                    Long doctorId = Long.valueOf(s.getGroupBusinessId());
                    Long ucDoctorId = Optional.ofNullable(doctorMap.get(doctorId)).map(Doctor::getUcUserId).orElse(null);
                    if(null == ucDoctorId){
                        continue;
                    }
                    //查出的群聊
                    ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(s.getOwner(), ucDoctorId.toString(), CommonConstant.GROUP_PATIENT_DA);
                    //修改原群groupBusinessId
                    imGroupMongoService.updateGroupBusinessIdByGroupId(s.getGroupId(), ucDoctorId.toString());
                    if (Objects.nonNull(group)) {
                        //删除查出的群
                        boolean groupResult = imGroupMongoService.logicDeletePrivateGroup(group.getGroupId(), -(group.getOwner()), group.getGroupBusinessId());
                        log.info("删除的群聊：groupResult:{},groupId:{}",groupResult, group.getGroupId());
                        //更新群聊天to为新的groupId
                        Boolean chatResult = recordMongoService.updateToByGroupId(group.getGroupId(), s.getGroupId());
                    }
                    log.info("私聊群脏数据处理结束:groupId:{}", s.getGroupId());
                }
            }
        } finally {
            redisTemplate.delete(redisKey);
        }
        return CommonResponse.success();
    }

    private List<GroupMemberInfoVO> getGroupMemberInfoVOS(ImGroup group) {
        List<GroupMember> memberInfos = group.getGroupMembers();
        if (CollectionUtils.isEmpty(memberInfos)) {
            memberInfos = new ArrayList<>();
        }
        memberInfos.add(group.getOwnerInfo());
        List<GroupMemberInfoVO> vos = BeanMapper.mapList(memberInfos, GroupMember.class, GroupMemberInfoVO.class);
        vos.forEach(i -> {
            Long ucUserId = Long.valueOf(i.getUserId());
            String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(i.getIdentityType()));
            i.setUcUserId(ucUserId);
            i.setUserId(emUserId);
        });
        return vos;
    }

    private List<GroupMemberInfoVO> getDaGroupMemberInfoVOS(List<GroupMemberInfoVO> vos, Integer doctorAssistant) {
        return vos.stream().filter(i -> doctorAssistant
                .equals(i.getIdentityType())).collect(Collectors.toList());
    }

    @Override
    public CommonResponse<GroupRecoveryVO> groupRecovery(List<String> groupIds) {
        long l = System.currentTimeMillis();
        GroupRecoveryVO vo = new GroupRecoveryVO();
        Map<Long, Doctor> allDoctor = getAllDoctor();
        Map<Long, Patient> allPatient = getAllPatient();
        Map<Long, BsUserInfo> allAssistant = getAllAssistant();
        Map<Long, DaDoctorAssistant> allDoctorAssistant = getAllDoctorAssistant();
        Set<String> successGroupIds = new HashSet<>();
        Set<String> failGroupIds = new HashSet<>();

        for (String groupId : groupIds) {
            long start = System.currentTimeMillis();
            String queryGroupId = groupService.getGroupId(groupId);
            if(StrUtil.isNotEmpty(queryGroupId)){
                log.info("群聊数据存在,groupId:{}", queryGroupId);
                continue;
            }
            //查询环信群聊信息
            CommonResponse groupDetail = groupManager.getGroupDetail(groupId);
            EMGroup emGroup = (EMGroup) groupDetail.getData();
            EMGroup.Affiliation affiliations = emGroup.getAffiliations();
            //群主
            String owner = affiliations.getOwner();
            //群成员
            String[] members = affiliations.getMembers();
            String description = emGroup.getDescription();
            String groupName = emGroup.getName();
            String groupBusinessId = "";
            Integer groupType = 0;
            GroupMember ownerInfo = null;
            List<GroupMember> memberList = getGroupMember(members, allDoctor, allPatient, allAssistant, allDoctorAssistant);
            if (description.contains("团队")) {
                //医生团队群1
                groupType = ImGroupTypeEnum.DOCTOR_TEAM_GROUP.getValue();
                groupBusinessId = String.valueOf(getTeamId(groupId));
                Doctor doctor = allDoctor.get(Long.valueOf(owner));
                ownerInfo = buildGroupMember(GroupMemberContant.DOCTOR, doctor.getUcUserId(),
                        doctor.getName(), doctor.getHeadUrl(), doctor.getId(), Constant.GROUP_ROLE.OWNER);
            } else if (groupName.contains("导诊")) {
                //导诊群3
                groupType = ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue();
                groupBusinessId = "-1";
                owner = owner.substring(1);
                Patient patient = allPatient.get(Long.valueOf(owner));
                if(ObjectUtil.isNull(patient)){
                    log.info("导诊群患者不存在，不恢复群聊，groupId:{},ucPatientId:{}", groupId, owner);
                    failGroupIds.add(groupId);
                    continue;
                }
                ownerInfo = buildGroupMember(GroupMemberContant.PATIENT, patient.getUcUserId(),
                        getPatientName(patient), patient.getHeadUrl(), patient.getId(), Constant.GROUP_ROLE.OWNER);
            } else if (description.contains("医患群")) {
                //医患群0
                groupType = ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue();
                Doctor doctor = allDoctor.get(Long.valueOf(owner));
                if(ObjectUtil.isNull(doctor)){
                    log.info("医患群医生不存在，不恢复群聊，groupId:{},ucDoctorId:{}", groupId, owner);
                    failGroupIds.add(groupId);
                    continue;
                }
                ownerInfo = buildGroupMember(GroupMemberContant.DOCTOR, doctor.getUcUserId(),
                        doctor.getName(), doctor.getHeadUrl(), doctor.getId(), Constant.GROUP_ROLE.OWNER);
                groupBusinessId = getGroupBusinessId(members,GroupMemberContant.PATIENT);
            } else {
                //私聊群
                if (owner.contains("p")) {
                    //患者私聊群
                    groupType = ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue();
                    owner = owner.substring(1);
                    Patient patient = allPatient.get(Long.valueOf(owner));
                    if(ObjectUtil.isNull(patient)){
                        log.info("患者不存在，不恢复群聊，groupId:{},ucPatientId:{}", groupId, owner);
                        failGroupIds.add(groupId);
                        continue;
                    }
                    ownerInfo = buildGroupMember(GroupMemberContant.PATIENT, patient.getUcUserId(),
                            getPatientName(patient), patient.getHeadUrl(), patient.getId(), Constant.GROUP_ROLE.OWNER);
                    groupBusinessId = getGroupBusinessId(members,GroupMemberContant.DOCTOR);
                    //TODO 患者私聊群没人问题，不知道医生businessId
                    String[] names = groupName.split("-");
                    Doctor doctor = getDoctorByNameAndPatientId(names[1], patient.getId());
                    if(ObjectUtil.isNull(doctor)){
                        log.warn("医患私聊群未查询到医生,环信param:{}", JSONUtil.toJsonStr(emGroup));
                        failGroupIds.add(groupId);
                        continue;
                    }
                } else {
                    //医生私聊群
                    groupType = ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue();
                    Doctor doctor = allDoctor.get(Long.valueOf(owner));
                    if(ObjectUtil.isNull(doctor)){
                        log.info("医生不存在，不恢复群聊，groupId:{},ucPatientId:{}", groupId, owner);
                        failGroupIds.add(groupId);
                        continue;
                    }
                    ownerInfo = buildGroupMember(GroupMemberContant.DOCTOR, doctor.getUcUserId(),
                            doctor.getName(), doctor.getHeadUrl(), doctor.getId(), Constant.GROUP_ROLE.OWNER);
                    groupBusinessId = doctor.getUcUserId().toString();
                }
            }
            ImGroup imGroup = new ImGroup();
            imGroup.setGroupId(groupId);
            imGroup.setGroupType(groupType);
            imGroup.setOwner(Long.valueOf(owner));
            imGroup.setGroupBusinessId(groupBusinessId);
            imGroup.setOwnerInfo(ownerInfo);
            imGroup.setGroupMembers(memberList);
            imGroup.setGroupName(emGroup.getName());
            imGroup.setDescription(emGroup.getDescription());
            imGroup.setCreateTime(new Date());
            imGroup.setMaxMembers(50);
            imGroupMongoService.saveGroupInfo(imGroup);
            long end = System.currentTimeMillis();
            successGroupIds.add(groupId);
            log.info("group已恢复,groupId:{},param:{},耗时：{}", groupId,JSONUtil.toJsonStr(imGroup), end - start);
        }
        long as = System.currentTimeMillis();
        log.info("群聊恢复完，共耗时:{}",as - l);
        vo.setSuccessGroupIds(successGroupIds);
        vo.setFailGroupIds(failGroupIds);
        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<GroupRecoveryVO> groupPrivateRecovery() {
        List<ImGroup> allPrivateGroup = imGroupMongoService.getAllHistoryPrivateGroup();
        Map<Long, Patient> allPatient = getAllPatient();
        for (ImGroup imGroup : allPrivateGroup) {
            Patient patient = allPatient.get(imGroup.getOwner());
            String[] names = imGroup.getGroupName().split("-");
            Doctor doctor = getDoctorByNameAndPatientId(names[1], patient.getId());
            if(ObjectUtil.isNull(doctor)){
                log.info("未查询到医生，groupId:{}", imGroup.getGroupId());
                continue;
            }
            imGroupMongoService.updatePrivateGroupBusinessId(imGroup.getGroupId(),String.valueOf(doctor.getUcUserId()), imGroup.getGroupName(), imGroup.getDescription());
            log.info("已处理完：groupId:{}", imGroup.getGroupId());
        }
        return null;
    }

    @Override
    public void clearGroupMember(String key, List<String> groupIds) {
        //获取群聊信息
        List<ImGroup> imGroups = imGroupMongoService.getGroupInfos(groupIds, null);
        if (CollectionUtil.isEmpty(imGroups)) {
            return;
        }
        //删除健管群成员
        for (ImGroup imGroup : imGroups) {
            //群成员
            List<GroupMemberInfoVO> vos = getGroupMemberInfoVOS(imGroup);
            //医生助手未删除的信息
            List<GroupMemberInfoVO> doctorAssistants = vos.stream()
                    .filter(groupMember -> GroupMemberContant.DOCTOR_ASSISTANT.equals(groupMember.getIdentityType()))
                    .filter(groupMember -> Boolean.FALSE.equals(groupMember.getDeleteFlag()))
                    .collect(Collectors.toList());
            //所有医生助手移出群聊
            doctorAssistants.forEach(da -> {
                removeGroupMember(imGroup.getGroupId(), da.getUcUserId(), UserTypeEnum.DOCTOR_ASSISTANT);
            });
        }
    }

    public void removeGroupMember(String groupId, Long userId, UserTypeEnum type) {
        //
        String redisKey = RedisKeyGenerator.genRemoveGroupMember(groupId, userId, type.getValue()+1);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "REMOVE", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前存在正在处理的删除群成员请求：groupId:{},userId:{}, type:{}", groupId, userId, type.getValue());
        }
        try {
            // 查询环信  查询全部群成员（限制20个）
            String emUserId = UserUtil.getEmUserId(userId, type);
            CommonResponse<List<String>> listResponse = groupManager.listAllGroupMembers(groupId);
            if (listResponse == null || !listResponse.isSuccess()) {
                // 更新库
                imGroupMongoService.removeGroupMember(groupId, userId, type.getValue());
                //记录群快照
                groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
                return;
            }
            if (listResponse.getData() != null && listResponse.getData().contains(emUserId)) {
                // 如果包含 则环信删除
                CommonResponse<Void> vo = groupManager.removeGroupMember(groupId, Long.toString(userId), type);
                if (vo == null || !vo.isSuccess()) {
                    log.error("删除成员失败：:{}", vo == null ? "" : vo.getMsg());
                }
            }
            // 更新库
            imGroupMongoService.removeGroupMember(groupId, userId, type.getValue());
            //记录群快照
            groupMemberSnapshotService.saveGroupMemberSnapshot(groupId);
            return ;
        } finally {
            redisTemplate.delete(redisKey);
        }
    }

    private Map<Long, Doctor> getAllDoctor(){
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .gt(Doctor::getUcUserId, 0)
                .select(Doctor::getId,Doctor::getUcUserId,Doctor::getName,Doctor::getHeadUrl);
        List<Doctor> list = doctorService.list(queryWrapper);
        if(CollUtil.isNotEmpty(list)){
            Map<Long, Doctor> doctorMap = list.stream().collect(Collectors.toMap(Doctor::getUcUserId, y -> y, (v1, v2) -> v1));
            return doctorMap;
        }
        return MapUtil.empty();
    }

    private Doctor getDoctorByNameAndPatientId(String name, Long patientId){
        Doctor doctor = doctorMapper.selectDoctorByNameAndPatientId(name, patientId);
        return doctor;
    }

    private Map<Long, Patient> getAllPatient(){
        LambdaQueryWrapper<Patient> queryWrapper = Wrappers.<Patient>lambdaQuery()
                .gt(Patient::getUcUserId, 0)
                .select(Patient::getId,Patient::getUcUserId,Patient::getName,Patient::getHeadUrl,Patient::getNickName);
        List<Patient> list = patientService.list(queryWrapper);
        if(CollUtil.isNotEmpty(list)){
            Map<Long, Patient> patientMap = list.stream().collect(Collectors.toMap(Patient::getUcUserId, y -> y, (v1, v2) -> v1));
            return patientMap;
        }
        return MapUtil.empty();
    }

    private Map<Long, BsUserInfo> getAllAssistant(){
        LambdaQueryWrapper<BsUserInfo> queryWrapper = Wrappers.<BsUserInfo>lambdaQuery()
                .gt(BsUserInfo::getUcUserId, 0)
                .select(BsUserInfo::getId,BsUserInfo::getUcUserId,BsUserInfo::getUserName);
        List<BsUserInfo> list = bsUserInfoService.list();
        if(CollUtil.isNotEmpty(list)){
            Map<Long, BsUserInfo> assistantMap = list.stream().collect(Collectors.toMap(BsUserInfo::getUcUserId, y -> y, (v1, v2) -> v1));
            return assistantMap;
        }
        return MapUtil.empty();
    }

    private Map<Long, DaDoctorAssistant> getAllDoctorAssistant(){
        LambdaQueryWrapper<DaDoctorAssistant> queryWrapper = Wrappers.<DaDoctorAssistant>lambdaQuery()
                .gt(DaDoctorAssistant::getUcUserId, 0)
                .select(DaDoctorAssistant::getId,DaDoctorAssistant::getUcUserId,DaDoctorAssistant::getRealName);
        List<DaDoctorAssistant> list = daDoctorAssistantService.list();
        if(CollUtil.isNotEmpty(list)){
            Map<Long, DaDoctorAssistant> daDoctorAssistantMap = list.stream().collect(Collectors.toMap(DaDoctorAssistant::getUcUserId, y -> y, (v1, v2) -> v1));
            return daDoctorAssistantMap;
        }
        return MapUtil.empty();
    }

    private Long getTeamId(String groupId){
        Wrapper<DrTeam> drTeamLambdaQueryWrapper = Wrappers.<DrTeam>lambdaQuery()
                .eq(DrTeam::getGroupId, groupId)
                .select(DrTeam::getId);
        DrTeam one = iDrTeamService.getOne(drTeamLambdaQueryWrapper);
        return one.getId();
    }

    private GroupMember buildGroupMember(Integer identityType, Long userId, String username, String headUrl, Long oldUserId, Integer groupRole){
        GroupMember groupMember = new GroupMember();
        groupMember.setIdentityType(identityType);
        groupMember.setUserId(userId);
        groupMember.setUsername(username);
        if(ObjectUtil.equals(identityType, GroupMemberContant.DOCTOR)){
            headUrl = doctorUrlPrefix + headUrl;
        }
        groupMember.setHeadUrl(headUrl);
        groupMember.setOldUserId(oldUserId);
        groupMember.setGroupRole(groupRole);
        return groupMember;
    }

    private String getPatientName(Patient patient) {
        String name = "";
        if (ObjectUtil.isNotNull(patient)) {
            if (StrUtil.isNotEmpty(patient.getName())) {
                name = patient.getName();
            } else if (StrUtil.isNotEmpty(patient.getNickName())) {
                name = patient.getNickName();
            } else {
                name = "患者" + patient.getUcUserId();
            }
        }
        return name;
    }

    private String getGroupBusinessId(String[] members, Integer identityType) {
        if (ObjectUtil.equals(identityType, GroupMemberContant.PATIENT)) {
            for (String member : members) {
                if (member.startsWith("p")) {
                    return member.substring(1);
                }
            }
        } else if(ObjectUtil.equals(identityType, GroupMemberContant.DOCTOR)){
            for (String member : members) {
                if (!containsLetter(member)) {
                    return member;
                }
            }
        }
        return null;
    }
    private boolean containsLetter(String str) {
        // 使用正则表达式匹配字母
        return Pattern.compile("[a-zA-Z]").matcher(str).find();
    }

    private List<GroupMember> getGroupMember(String[] members, Map<Long, Doctor> doctorMap, Map<Long, Patient> patientMap, Map<Long, BsUserInfo> assistantMap, Map<Long, DaDoctorAssistant> doctorAssistantMap) {
        List<GroupMember> groupMembers = new ArrayList<>();
        if (members.length > 0) {
            for (String member : members) {
                GroupMember groupMember = new GroupMember();
                if (member.startsWith("p")) {
                    Patient patient = patientMap.get(getUcUserId(member));
                    if(ObjectUtil.isNotNull(patient)){
                        groupMember = buildGroupMember(GroupMemberContant.PATIENT, patient.getUcUserId(),
                                getPatientName(patient), patient.getHeadUrl(), patient.getId(), Constant.GROUP_ROLE.MEMBER);
                    }
                } else if (member.startsWith("z")) {
                    DaDoctorAssistant daDoctorAssistant = doctorAssistantMap.get(getUcUserId(member));
                    if (ObjectUtil.isNotNull(daDoctorAssistant)) {
                        groupMember = buildGroupMember(GroupMemberContant.DOCTOR_ASSISTANT, daDoctorAssistant.getUcUserId(),
                                daDoctorAssistant.getRealName(), StrUtil.EMPTY, daDoctorAssistant.getId(), Constant.GROUP_ROLE.MEMBER);
                    }
                } else if (member.startsWith("h")) {
                    DoctorHelperInfoVO doctorHelper = getDoctorHelper(getUcUserId(member));
                    if (ObjectUtil.isNotNull(doctorHelper)) {
                        groupMember = buildGroupMember(GroupMemberContant.DOCTOR_HELPER, doctorHelper.getUcUserId(),
                                doctorHelper.getRealName(), StrUtil.EMPTY, doctorHelper.getId(), Constant.GROUP_ROLE.MEMBER);
                    }
                } else if (member.startsWith("a")) {
                    BsUserInfo bsUserInfo = assistantMap.get(getUcUserId(member));
                    if(ObjectUtil.isNotNull(bsUserInfo)){
                        groupMember = buildGroupMember(GroupMemberContant.ASSISTANT, bsUserInfo.getUcUserId(),
                                bsUserInfo.getUserName(), StrUtil.EMPTY, bsUserInfo.getId(), Constant.GROUP_ROLE.MEMBER);
                    }
                } else {
                    Doctor doctor = doctorMap.get(Long.valueOf(member));
                    if(ObjectUtil.isNotNull(doctor)){
                        groupMember = buildGroupMember(GroupMemberContant.DOCTOR, doctor.getUcUserId(),
                                doctor.getName(), doctor.getHeadUrl(), doctor.getId(), Constant.GROUP_ROLE.MEMBER);
                    }
                }
                groupMembers.add(groupMember);
            }
        }
        return groupMembers;
    }
    private Long getUcUserId(String member){
        return Long.valueOf(member.substring(1));
    }

    private DoctorHelperInfoVO getDoctorHelper(Long ucUserId) {
        DoctorHelperInfoVO vo = null;
        try {
            Result<DoctorHelperInfoVO> result = doctorHelperFacade.queryByUcUserId(ucUserId);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询医生辅助号异常", e);
        }
        return vo;
    }

}
