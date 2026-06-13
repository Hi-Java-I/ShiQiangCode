package com.drstrong.health.assistant.mq.service.Impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.PrivateChatWorkOrderRole;
import cn.strong.letao.work.order.constants.WorkOrderEventConst;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.enums.UserRoleMapEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.ImFeignClient;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.service.IDoctorListService;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AuditReadMsg;
import com.drstrong.health.common.mq.MsgReadNotifyMqMsg;
import com.drstrong.health.common.mq.PrivateChatWorkOrderMqMsg;
import com.drstrong.health.common.mq.SignForCreateMqMsg;
import com.drstrong.health.common.request.CreateDoctorRegisterOrderRequest;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanFlowVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.BatchQueryGroupDTO;
import com.drstrong.health.imapi.domain.dto.GroupLastLimitChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.dto.WorkOrderGroupInfoDTO;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.drstrong.health.assistant.constants.WorkOrderConstant.BD_BLACK_LIST;
import static com.drstrong.health.assistant.constants.WorkOrderConstant.DA_BLACK_LIST;
import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.*;

/**
 * @author liping
 * @since 2022/11/24
 */
@Slf4j
@Component
public class WorkOrderEventParent {

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IDoctorListService doctorListService;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Resource
    private TcccRecordApi tcccRecordApi;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    //上线发布兼容使用，后面可以删除配置
    @Value("${auth.doctorIds.generate.workOrder}")
    private List<Long> authUcDoctorIds;

    @Value("${health.default.daHeadUrl}")
    private String defaultDaHeadUrl;

    @Resource
    private TcccRecordApi recordApi;

    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private ImFeignClient imFeignClient;

    @Resource
    private IWorkOrderCenterFeignClient iWorkOrderCenterFeignClient;

    @Qualifier("MsgReadCloseWorkerLua")
    @Resource
    private RedisScript<Long> MsgReadCloseWorkerLua;
    private final String key = "signDoctor_workorder_complete";
    private final String SPLIT = StrUtil.AT;

    public Integer defaultMsgLimit = 5;
    //消息类型是医生
    private static final Integer IDENTITY_TYPE =1;


    public List<Integer> msgTypeList = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(),
            MsgTypeEnum.IMG.getBusinessType(),
            MsgTypeEnum.VIDEO.getBusinessType(),
            MsgTypeEnum.AUDIO.getBusinessType(),
            MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType(),
            MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType(),
            MsgTypeEnum.PATIENT_FILL_SURVEY.getBusinessType(),
            MsgTypeEnum.OFFLINE_EMR.getBusinessType(),
            MsgTypeEnum.CHECKLIST_UPLOAD.getBusinessType(),
            MsgTypeEnum.CHECKLIST_DETAIL.getBusinessType(),
            MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getBusinessType(),
            MsgTypeEnum.COMPLETE_OFFLINE_REGISTRATION.getBusinessType()
    );
    public static final List<String> BD_WORK_ORDER_CREATE_EVENT = Arrays.asList(
            BUILD_RECORD_CREAT_EVENT,
            PRESCRIPTION_NOT_PAY_EVENT,
            REQUIRE_MEDICATION_CREATE_EVENT,
            PRIVATE_NO_REPLY_CREAT_EVENT,
            OPEN_RESERVATION_CREATE_EVENT,
            TOMORROW_CLINIC_CREATE_EVENT,
            RESERVE_MEDICAL_RECORD_CREATE_EVENT,
            RESERVE_NOT_COMPLETED_CREATE_EVENT,
            WorkOrderEventConst.FOLLOWUP_REMINDER_CREATE_EVENT,
            SIGN_FOR_FOLLOWUP_CREATE_EVENT,
            WorkOrderEventConst.EFFECTIVENESS_CREATE_EVENT
    );

    public static final List<String> AD_ASSISTANT_WORK_ORDER_CREATE_EVENT = Arrays.asList(
            FOLLOWING_CREATE_EVENT,
            FOLLOWING_PUSH_CREATE_EVENT,
            GUIDE_CONSULT_CREATE_EVENT,
            ORDER_REGISTER_CREATE_EVENT,
            PRIVATE_NO_REPLY_CREAT_EVENT_DA,
            REFUND_CREATE_EVENT,
            TOBE_RECEIVED_CREATE_EVENT,
            SIGN_FOR_CREATE_EVENT
    );

    public List<BsUserInfoVO> selectBDsByUcUserIds(List<Long> ucUserIdList) {
        List<BsUserInfoVO> bsUserInfoVOS = new ArrayList<>();
        try {
            bsUserInfoVOS = ucUserFacade.selectByUcUserIds(ucUserIdList).getData();
        } catch (Exception e) {
            log.error("获取BD信息失败 e:{}", e.getMessage());
        }
        return bsUserInfoVOS;
    }

    public BsUserInfoVO selectBDByDoctorId(Long ucDoctorId) {
        BsUserInfoVO bsUserInfoVOS;
        try {
            bsUserInfoVOS = ucUserFacade.selectBDByDoctorId(ucDoctorId).getData();
        } catch (Exception e) {
            log.error("获取BD信息失败 e:{}", e.getMessage());
        }
        return null;
    }


    public Boolean getChatHistoryByBetween(Date timeFrom, Date timeTo, Long ucId, Integer userType, List<String> groupList, List<Integer> mesTypeList) {
        log.info("invoke whetherUsersChatInGroups start timeFrom:{} , timeTo:{} ,ucId:{} , groupList:{} ,mesTypeList:{}", timeFrom, timeTo, ucId, groupList, mesTypeList);
        CommonResponse<Boolean> commonResponse = imChatRecordApi.whetherUsersChatInGroups(groupList, ucId, userType, timeFrom.getTime(), timeTo.getTime(), mesTypeList);
        log.info("invoke  whetherUsersChatInGroups resp:{}", commonResponse);
        return commonResponse.getData();
    }


    public Boolean getTcccWorkOrderOneWayBetween(TcccTimeRequest request) {
        log.info("获取工单处理期间医生助手虚拟电电话 :{}", JSONObject.toJSONString(request));
        List<CdrVO> cdrVOList = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(request);
        log.info("获取工单处理期间医生助手虚拟电电话 resp:{}", cdrVOList);
        return CollectionUtil.isNotEmpty(cdrVOList);
    }

    /**
     * BD是否处理
     *
     * @param msg
     * @return
     */
    public boolean checkBdChat(SignForCreateMqMsg msg) {
        // 群组信息
        PatientGroupChatIdDTO dto = this.getGroupInfo(msg.getUcPatientId(), msg.getUcDoctorId());
        // 获取绑定的医生ID
        BsUserInfoVO bsUserInfoVO = this.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        if (bsUserInfoVO == null) {
            log.error("获取绑定信息失败 SignForCreateMqMsg:{}", msg);
            return false;
        }
        // 判断有没有聊天
        Boolean imChat = this.getChatHistoryByBetween(
                msg.getSignForDate(), new Date(),
                bsUserInfoVO.getUcUserId(), AccountTypeEnum.ASSISTANT.getValue(),
                Arrays.asList(dto.getGroupId(), dto.getPrivateGroupId()), null
        );
        if (Boolean.TRUE.equals(imChat)) {
            return Boolean.TRUE;
        }
        // 判断有没有打电话
        TcccTimeRequest request = TcccTimeRequest.builder()
                .ucUserFirst(bsUserInfoVO.getUcUserId())
                .ucUserSecond(msg.getUcPatientId())
                .timeFrom(LocalDateTimeUtil.of(msg.getSignForDate()))
                .timeTo(LocalDateTime.now())
                .chatTime(0L)
                .build();
        Boolean isTccc = this.getTcccWorkOrderOneWayBetween(request);
        if (Boolean.TRUE.equals(isTccc)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public List<CdrVO> findListByUcCallerIdAndUcCalleeIdOneWay(Long timeFrom, Long timeTo, Long bdUcUserId, Long ucPatient, Long chatTime) {
        TcccTimeRequest tcccTimeRequest = TcccTimeRequest.builder()
                .timeFrom(timeFrom != null ? LocalDateTimeUtil.of(timeFrom) : null)
                .timeTo(timeTo != null ? LocalDateTimeUtil.of(timeTo) : null)
                .ucUserFirst(bdUcUserId)
                .ucUserSecond(ucPatient)
                .chatTime(chatTime)
                .build();
        List<CdrVO> list = new ArrayList<>();
        try {
            list = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(tcccTimeRequest);
        } catch (Exception e) {
            log.error("获取通话信息失败 e:{}", e.getMessage());
            return list;
        }
        return list;
    }

    public List<CdrVO> findListByUcCallerIdAndUcCalleeId(TcccTimeRequest request) {
        List<CdrVO> cdrVOList = Collections.emptyList();
        try {
            cdrVOList = tcccRecordApi.findListByUcCallerIdAndUcCalleeId(request);
        } catch (Exception e) {
            log.error("invoke findListByUcCallerIdAndUcCalleeId error :{}", e.getMessage());

        }
        return cdrVOList;
    }

    public BsUserInfoVO getBdUserInfoByOldDoctorId(Long doctorId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByOldDoctorId(doctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new BsUserInfoVO();
        }
    }

    public BsUserInfoVO getBdUserInfoByUcId(Long ucDoctorId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByDoctorId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new BsUserInfoVO();
        }
    }

    public PatientVO getPatientInfoByUcId(Long ucPatientId) {
        Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new PatientVO();
        }
    }

    public String getPatientName(PatientVO patientVO) {
        if (Objects.isNull(patientVO)) {
            return StringUtils.EMPTY;
        }
        return patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
    }

    public PatientVO getPatientInfoById(Long patientId) {
        Result<PatientVO> result = patientFacade.selectById(patientId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new PatientVO();
        }
    }

    public DoctorVO getDoctorInfoByUcId(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DoctorVO();
        }
    }

    public String getDoctorNameByUcId(Long ucDoctorId) {
        DoctorVO doctorVO = this.getDoctorInfoByUcId(ucDoctorId);
        if (Objects.isNull(doctorVO)) {
            return StringUtils.EMPTY;
        }
        return doctorVO.getName();
    }

    public DoctorVO getDoctorInfoById(Long doctorId) {
        Result<DoctorVO> result = doctorFacade.selectById(doctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DoctorVO();
        }
    }

    public DaDoctorAssistantVO getDoctorAssistantInfo(Long ucUserId) {
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DaDoctorAssistantVO();
        }
    }


    public List<DaDoctorAssistantVO> selectByErpIdList(List<String> ucUserIdList) {
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByErpIdList(ucUserIdList);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return Collections.emptyList();
        }
    }

    public DaDoctorAssistantVO selectByErpId(String erpId) {
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByErpId(erpId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public BsUserInfoVO getBdInfo(Long id) {
        Result<BsUserInfoVO> result = ucUserFacade.selectById(id);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new BsUserInfoVO();
        }
    }

    public BsUserInfoVO getBdInfoByUcUserId(Long ucUserId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectByUcUserId(ucUserId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new BsUserInfoVO();
        }
    }

    public FollowUpPlanVO getDaPlanId(String serialNumber) {
        CommonResponse<FollowUpPlanVO> result = followupServiceApi.getDaPlanId(serialNumber);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public PatientGroupChatIdDTO getGroupInfo(Long ucPatientId, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        if (response.isSuccess() && response.getData() != null) {
            return response.getData();
        } else {
            return new PatientGroupChatIdDTO();
        }
    }

    public Boolean checkDoctorBlackList(JSONObject jsonObject) {
        //失效工单或者其他事件不走判断黑名单逻辑，默认为true，发送事件
        Boolean sendEventFlag = Boolean.TRUE;
        if (jsonObject.containsKey("extraInfo")) {
            HealthExtraInfo healthExtraInfo = JSON.parseObject(jsonObject.get("extraInfo").toString(), HealthExtraInfo.class);
            Long ucDoctorId = healthExtraInfo.getUcDoctorId();
            String eventName = jsonObject.get("eventName").toString();
            if (CollectionUtils.isNotEmpty(authUcDoctorIds) && !authUcDoctorIds.contains(ucDoctorId)) {
                log.info("该医生未配置生成工单权限:ucDoctorId:{}", ucDoctorId);
                sendEventFlag = Boolean.FALSE;
            } else if (BD_WORK_ORDER_CREATE_EVENT.contains(eventName)) {
                Boolean isBlackDoctor = checkDoctorIsInBdBlackListByUcDoctorId(ucDoctorId);
                if (Boolean.TRUE.equals(isBlackDoctor)) {
                    sendEventFlag = Boolean.FALSE;
                }
            } else if (AD_ASSISTANT_WORK_ORDER_CREATE_EVENT.contains(eventName)) {
                Boolean isBlackDoctor = checkDoctorIsInDaBlackListByUcDoctorId(ucDoctorId);
                if (Boolean.TRUE.equals(isBlackDoctor)) {
                    sendEventFlag = Boolean.FALSE;
                }
            }
        }
        return sendEventFlag;
    }

    public Boolean isBinding(JSONObject jsonObject) {
        Boolean sendEventFlag = Boolean.TRUE;
        if (jsonObject.containsKey("extraInfo")) {
            HealthExtraInfo healthExtraInfo = JSON.parseObject(jsonObject.get("extraInfo").toString(), HealthExtraInfo.class);
            Long ucDoctorId = healthExtraInfo.getUcDoctorId();
            Long ucPatientId = healthExtraInfo.getUcPatientId();
            if (null == ucDoctorId || null == ucPatientId) {
                return Boolean.TRUE;
            }
            PatientPersonalDoctorDTO patientPersonalDoctorDTO = userFeignPlus.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
            if (null == patientPersonalDoctorDTO || YesNoEnum.isYes(patientPersonalDoctorDTO.getRelationFlag())) {
                sendEventFlag = Boolean.FALSE;
                log.info("当前医患不存在绑定关系ucPatientId：{}，ucDoctorId：{}", ucPatientId, ucDoctorId);
            }
        }
        return sendEventFlag;
    }

    public Boolean patientIsCancel(JSONObject jsonObject) {
        Boolean sendEventFlag = Boolean.TRUE;
        if (jsonObject.containsKey("extraInfo")) {
            HealthExtraInfo healthExtraInfo = JSON.parseObject(jsonObject.get("extraInfo").toString(), HealthExtraInfo.class);
            Long ucPatientId = healthExtraInfo.getUcPatientId();
            if (null == ucPatientId) {
                return Boolean.TRUE;
            }
            PatientVO patientVO = patientFeignPlus.selectByUcUserId(ucPatientId);
            if (null == patientVO || StringUtils.startsWith(patientVO.getUnionId(), "-")) {
                sendEventFlag = Boolean.FALSE;
                log.info("当前患者已手动注销ucPatientId：{}", ucPatientId);
            }
        }
        return sendEventFlag;
    }

    /**
     * 根据医生用户中心id查询是否在销售黑名单内
     *
     * @param ucDoctorId
     * @return
     */
    public Boolean checkDoctorIsInBdBlackListByUcDoctorId(Long ucDoctorId) {
        Boolean result = Boolean.FALSE;
        CommonResponse<Boolean> response = doctorListService.checkDoctorBlackList(ucDoctorId, BD_BLACK_LIST);
        if (response.isSuccess() && response.getData() != null) {
            result = response.getData();
        }
        return result;
    }

    /**
     * 根据医生用户中心id查询是否在健管黑名单内
     *
     * @param ucDoctorId
     * @return
     */
    public Boolean checkDoctorIsInDaBlackListByUcDoctorId(Long ucDoctorId) {
        Boolean result = Boolean.FALSE;
        CommonResponse<Boolean> response = doctorListService.checkDoctorBlackList(ucDoctorId, DA_BLACK_LIST);
        if (response.isSuccess() && response.getData() != null) {
            result = response.getData();
        }
        return result;
    }


    public WorkOrderContent buildPatientContent(PrivateChatWorkOrderMqMsg message, PatientVO patientVo) {
        WorkOrderContent.User user = new WorkOrderContent.User();
        user.setUserId(String.valueOf(patientVo.getUcUserId()));
        user.setAvatar(patientVo.getHeadUrl());
        user.setUsername(patientVo.getName());
        user.setRoleType(PrivateChatWorkOrderRole.PATIENT.getCode());
        log.info("患者-构造五条信息数据入参buildPatientContent user：{}", user);
        WorkOrderContent content = new WorkOrderContent();
        content.setUser(user);
        content.setMessages(buildMessages(message));
        log.info("患者-构造五条信息数据获取buildPatientContent content：{}", content);
        return content;
    }

    public String buildPrivateChatWorkOrderTask(DoctorVO vo) {
        return String.format(DoctorAssistantConstant.PRIVATE_CHAT_STR, vo.getName());
    }

    public List<WorkOrderContent.Message> buildMessages(PrivateChatWorkOrderMqMsg message) {
        try {
            GroupLastLimitChatRecordDTO dto = new GroupLastLimitChatRecordDTO();
            dto.setLimit(defaultMsgLimit);
            dto.setGroupId(message.getAssistantPatientGroupId());
            dto.setMsgTypeList(msgTypeList);
            List<NormalMessageVO> resultList = imChatRecordApi.getGroupLastLimitChatRecords(dto);
            log.info("查询最近五条信息结果为：{}", resultList);
            Map<Long, String> userIdNameMap = getUserIdNameMap(resultList);
            List<WorkOrderContent.Message> list = new ArrayList<>();
            for (NormalMessageVO normalMessageVO : resultList) {
                WorkOrderContent.Message vo = new WorkOrderContent.Message();
                String username = normalMessageVO.getUsername();
                if (StringUtils.isNotBlank(username)) {
                    String deletedFirstUserName = username.replaceFirst("[a-zA-Z]", "");
                    if (deletedFirstUserName.chars().allMatch(Character::isDigit)) {
                        Long userId = Long.valueOf(deletedFirstUserName);
                        vo.setUsername(userIdNameMap.getOrDefault(userId, ""));
                    }
                }
                vo.setUrl(normalMessageVO.getUrl());
                vo.setContent(normalMessageVO.getContent());
                vo.setType(normalMessageVO.getType());
                vo.setDuration(normalMessageVO.getDuration());
                vo.setCreateTime(com.drstrong.health.assistant.util.DateUtil.dateFormatter(normalMessageVO.getCreateTime()));
                vo.setRoleId(getRoleId(normalMessageVO.getRoleId()));
                list.add(vo);
            }
            return list;
        } catch (Exception e) {
            log.error("创建私聊工单构建WorkOrderContent异常", e);
        }
        return Collections.emptyList();
    }

    public WorkOrderContent buildBDContent(PrivateChatWorkOrderMqMsg message, BsUserInfoVO vo) {
        WorkOrderContent.User user = new WorkOrderContent.User();
        user.setUserId(String.valueOf(vo.getUcUserId()));
        user.setAvatar(defaultDaHeadUrl);
        user.setUsername(vo.getUserName());
        user.setRoleType(PrivateChatWorkOrderRole.BD.getCode());
        log.info("医助-构造五条信息数据入参buildBDContent user：{}", user);
        WorkOrderContent content = new WorkOrderContent();
        content.setUser(user);
        content.setMessages(buildMessages(message));
        log.info("医助-构造五条信息数据入参buildBDContent content：{}", content);
        return content;
    }

    public WorkOrderContent buildDAContent(PrivateChatWorkOrderMqMsg message, DaDoctorAssistantVO vo) {
        WorkOrderContent.User user = new WorkOrderContent.User();
        user.setUserId(String.valueOf(vo.getUcUserId()));
        user.setAvatar(defaultDaHeadUrl);
        user.setUsername(vo.getRealName());
        user.setRoleType(PrivateChatWorkOrderRole.DA.getCode());
        log.info("健管-构造五条信息数据入参buildDAContent user：{}", user);
        WorkOrderContent content = new WorkOrderContent();
        content.setUser(user);
        content.setMessages(buildMessages(message));
        log.info("健管-构造五条信息数据入参buildDAContent content：{}", content);
        return content;
    }

    public Map<Long, String> getUserIdNameMap(List<NormalMessageVO> normalMessageVOS) {
        if (CollUtil.isEmpty(normalMessageVOS)) {
            return new HashMap<>();
        }
        // 提取所有符合条件的userId
        Set<Long> userIds = normalMessageVOS.stream()
                .map(NormalMessageVO::getUsername)
                .map(username -> username.replaceFirst("[a-zA-Z]", ""))
                .filter(deletedFirstUserName -> deletedFirstUserName.chars().allMatch(Character::isDigit))
                .map(Long::valueOf)
                .collect(Collectors.toSet());

        if(CollUtil.isEmpty(userIds)){
            return new HashMap<>();
        }
        Result<List<SimpleUcUserVO>> userResult = ucUserFacade.getUcUserInfoByIds(new ArrayList<>(userIds));
        if (userResult == null || !userResult.isSuccess()) {
            return new HashMap<>();
        }
        List<SimpleUcUserVO> userList = userResult.getData();
        if (userList.isEmpty()) {
            return new HashMap<>();
        }
        return userList.stream()
                .collect(Collectors.toMap(SimpleUcUserVO::getId, simpleUcUserVO -> StringUtils.isBlank(simpleUcUserVO.getRealName()) ? simpleUcUserVO.getNickname() : simpleUcUserVO.getRealName()));
    }

    public String getRoleId(Integer huihui) {
        // 辅助号回复完成工单算bd完成
        if (ObjectUtil.equals(UserTypeEnum.DOCTOR_HELPER.getValue(), huihui)) {
            huihui = UserRoleMapEnum.BD.getHuihui();
        }
        return UserRoleMapEnum.getLetaoByHuihui(huihui).toString();
    }


    public Integer getTimes(Long followUpPlanId, Long followUpPlanFlowId) {
        CommonResponse<FollowUpPlanDetailVO> response = followupServiceApi.cmsFollowUpPlanDetail(followUpPlanId);
        if (!response.isSuccess() || Objects.isNull(response.getData())) {
            return null;
        }

        FollowUpPlanDetailVO detailVO = response.getData();
        List<FollowUpPlanFlowVO> flows = detailVO.getFollowUpPlanFlows();
        flows = flows.stream().filter(f -> Objects.equals(followUpPlanFlowId, f.getId())).collect(Collectors.toList());
        Integer times = 0;
        if (CollectionUtils.isNotEmpty(flows)) {
            times = Arrays.stream(flows.get(0).getFlowName().split("\\D+"))
                    .filter(s -> !s.isEmpty())
                    .mapToInt(Integer::parseInt)
                    .findFirst()
                    .orElse(0);
        }

        return times;
    }

    public PatientVO getPatientInfoByUcIdV2(Long ucPatientId) {
        Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public PatientVO getPatientInfoByIdV2(Long patientId) {
        Result<PatientVO> result = patientFacade.selectById(patientId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public DoctorVO getDoctorInfoByUcIdV2(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public DoctorVO getDoctorInfoByIdV2(Long doctorId) {
        Result<DoctorVO> result = doctorFacade.selectById(doctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }


    public BsUserInfoVO getBdUserInfoByOldDoctorIdV2(Long doctorId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByOldDoctorId(doctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public BsUserInfoVO getBdUserInfoByDoctorUcIdV2(Long ucDoctorId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByDoctorId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public List<BsUserInfoVO> getBdUserInfoByDoctorUcIdsV2(List<Long> ucDoctorId) {
        Result<List<BsUserInfoVO>> result = ucUserFacade.selectBDByDoctorIds(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return null;
        }
    }

    public PatientGroupChatIdDTO getGroupInfoV2(Long ucPatientId, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        if (response.isSuccess() && response.getData() != null) {
            return response.getData();
        } else {
            return null;
        }
    }

    public List<WorkOrderGroupInfoDTO> WorkOrderGroupInfoByUcUserIds(List<BatchQueryGroupDTO> batchQueryGroupDtos) {
        CommonResponse<List<WorkOrderGroupInfoDTO>> response = imServiceApi.getWorkOrderGroupInfoByUcUserIds(batchQueryGroupDtos);
        if (response.isSuccess() && response.getData() != null) {
            return response.getData();
        } else {
            return null;
        }
    }

    public Result sendWorkOrderToBd(CreateDoctorRegisterOrderRequest request) {
        //校验医生是否绑定bd
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByOldDoctorId(request.getDoctorId());
        if (Objects.isNull(result.getData())) {
            //由于前端统一的msg的拦截，无法做成提示语，所以将提示语放在data;
            Map<String,String> message = new HashMap<>();
            message.put("message",BizCodeEnum.DOCTOR_IS_NOT_BD.getMessage());
            return Result.success(message);
        }
        //校验消息是否已读 如果已读则不需要创建BD工单
        CommonResponse<Boolean> imRes = imFeignClient.checkMsgReadByGroupId(Long.valueOf(request.getMessageGroupId()));
        if (imRes.getData()) {
            log.info("医生={}注册消息话术已读，无需创建BD工单",request.getDoctorName());
            Map<String,String> message = new HashMap<>();
            message.put("message","医生"+request.getDoctorName()+"注册消息话术已读，无需创建BD工单。");
            return Result.success(message);
        }
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> workResult = iWorkOrderCenterFeignClient.queryByParentId(request.getAssistantWorkOrderId());
        if (workResult.getSuccess()&&CollectionUtils.isNotEmpty(workResult.getData())){
            log.info("医生={}注册消息话术已读，无需创建BD工单",request.getDoctorName());
            Map<String,String> message = new HashMap<>();
            message.put("message","该医生已经存在医生注册成功工单,无法再次推送工单。");
            return Result.success(message);
        }
        request.setBdId(result.getData().getUcUserId());
        request.setBdErpSn(result.getData().getErpId());
        request.setBdUserName(result.getData().getUserName());
        WorkOrderEventRequest<CreateDoctorRegisterOrderRequest> workOrderRequest = new WorkOrderEventRequest<>();
        workOrderRequest.setEventName(WorkOrderEventConstant.DOCTOR_REGISTER_BD_EVENT);
        workOrderRequest.setRequest(request);
        String data = workOrderEventService.sendEventHandle(workOrderRequest);
        log.info("接收到中台医生注册创建BD返回体={}", data);
        return Result.success(data);
    }

    public Result sendWorkOrderToAssistant(CreateDoctorRegisterOrderRequest request) {
        WorkOrderEventRequest<CreateDoctorRegisterOrderRequest> workOrderRequest = new WorkOrderEventRequest<>();
        workOrderRequest.setEventName(DOCTOR_REGISTER_ASSISTANT_EVENT);
        workOrderRequest.setRequest(request);
        String data = workOrderEventService.sendEventHandle(workOrderRequest);
        log.info("接收到中台医生注册创建监管工单返回体={}", data);
        if (StringUtils.isEmpty(data)) {
            return Result.failed(data);
        }
        return Result.success(data);
    }

    public Result closeWorkOrder(MsgReadNotifyMqMsg readNotifyMqMsg) {
        String redisKey = key + SPLIT + readNotifyMqMsg.getUcUserId()+SPLIT+ readNotifyMqMsg.getMsgId();
        log.info("医生阅读话术后关闭工单 redisKey={}",redisKey);
        if (!redisTemplate.hasKey(redisKey)) {
            log.info("【{}】---【医生阅读话术后关闭工单】---消费失败，redis键不存在", readNotifyMqMsg.getMsgId());
            return Result.failed("消费失败，redis键不存在");
        }
//        redisTemplate.setValueSerializer(new StringRedisSerializer());
        String value = redisTemplate.opsForValue().get(redisKey);
        AuditReadMsg message = JSON.parseObject(value, AuditReadMsg.class);
        Long execute = redisTemplate.execute(MsgReadCloseWorkerLua, Collections.singletonList(redisKey));
        if (Objects.nonNull(execute) && execute.equals(0L) || Objects.isNull(execute)) {
            return Result.failed("消费失败，redis键不存在");
        }
        //构建参数  关闭工单
        WorkOrderEventRequest<CreateDoctorRegisterOrderRequest> workOrderRequest = buildCloseWorkOrderParam(message);
        String data = workOrderEventService.sendEventHandle(workOrderRequest);
        log.info("接收到中台关闭医生注册返回体={}", data);
        if (StringUtils.isEmpty(data)) {
            return Result.failed(data);
        }
        return Result.success(data);
    }

    private WorkOrderEventRequest<CreateDoctorRegisterOrderRequest> buildCloseWorkOrderParam(AuditReadMsg message) {
        CreateDoctorRegisterOrderRequest request = new CreateDoctorRegisterOrderRequest();
        request.setDoctorId(message.getDoctorId());
        request.setDoctorName(message.getDoctorName());
        request.setDoctorUserId(message.getUcUserId());
        request.setMessageGroupId(message.getGroupId());
        WorkOrderEventRequest<CreateDoctorRegisterOrderRequest> workOrderRequest = new WorkOrderEventRequest<>();
        workOrderRequest.setEventName(DOCTOR_REGISTER_COMPLETE);
        workOrderRequest.setRequest(request);
        return workOrderRequest;
    }
}
