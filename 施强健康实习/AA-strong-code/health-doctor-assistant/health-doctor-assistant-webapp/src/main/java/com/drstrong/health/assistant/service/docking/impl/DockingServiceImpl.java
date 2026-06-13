package com.drstrong.health.assistant.service.docking.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.MsgContentConstant;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.DaWorkOrderDao;
import com.drstrong.health.assistant.dao.DaWorkOrderRelationDao;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.enums.UserRoleMapEnum;
import com.drstrong.health.assistant.feign.ILeTaoWorkOrderFeignClient;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.model.request.HandleOrderRequest;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.model.request.docking.event.DetailDockingEvent;
import com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat.*;
import com.drstrong.health.assistant.mq.handler.ImMessageHandler;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.service.docking.IDockingService;
import com.drstrong.health.assistant.strategy.generateOrder.GenerateOrderContext;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.domain.dto.GroupLastLimitChatRecordDTO;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DockingServiceImpl implements IDockingService {
    @Autowired
    private DaWorkOrderDao daWorkOrderDao;

    @Autowired
    private IWorkOrderService iWorkOrderService;

    @Autowired
    private GenerateOrderContext generateOrderContext;

    @Autowired
    private DaWorkOrderRelationDao daWorkOrderRelationDao;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private ImMessageHandler imMessageHandler;

    // todo apollo配置
    private Integer defaultMsgLimit = 5;

    /**
     * 患者私聊超时没有BD回复
     */
    @Value("${docking.chatRecord.NoReply.timeout}")
    private Long sessionTimeoutMinute;

    /**
     * 回复工单超时没有回复
     */
    @Value("${privatechat.order.handle.timeout}")
    private Long timeOutSeconds;

    @Value("${health.default.daHeadUrl}")
    private String defaultDaHeadUrl;

    @Autowired
    private ILeTaoWorkOrderFeignClient iLeTaoWorkOrderFeignClient;

    @Resource
    private RedisUtils redisUtils;

    private List<Integer> msgTypeList  = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(),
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

    /**
     * 回复工单 title 格式
     */
    private final String TITLE_BD_WORK_ORDER = "“{patientFuzzyName}”发送了一条消息，“{bdName}”（BD）超过{sessionTimeoutSeconds}未回复，推送工单";

    /**
     * 根据工单 title 格式
     */
    private final String TITLE_DA_WORK_ORDER = "“{bdName}”（BD）超过{timeOutSeconds}未回复，推送医助";

    /**
     * 完成工单 title 格式
     */
    private final String TITLE_DA_WORK_ORDER_FINISH = "“{assistFuzzyName}”已回复患者，工单完成";

    /**
     * 工单等级，10:低;20:中;30:高;
     */
    private final Integer priority = 30;

    /**
     * 工单来源，1:系统;2:个人;
     */
    private final Integer source = 1;

    private final String RECEIVE_LETAO_KEY = "doctor:assistant:receive:letao:";

    @Override
    public Result<Void> receive(JSONObject jsonObject) {
        log.info("receive 请求信息 : {}", jsonObject.toJSONString());
        boolean hasReceive = redisUtils.setIfAbsent(RECEIVE_LETAO_KEY + jsonObject.hashCode(), "receive", TimeUnit.SECONDS.toSeconds(5L));
        if(!hasReceive){
            log.error("receive 重复请求信息");
            return Result.failed("重复调用");
        }
        Ensure.that(jsonObject).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        Integer eventType = jsonObject.getInteger("eventType");
        Ensure.that(jsonObject).isNotNull().orThrowBusinessException(BizCodeEnum.EVENT_TYPE_CAN_NOT_BLANK);
        if(Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT, eventType)){
            log.info("LETAO_CREATE_PRIVATE_CHAT_EVENT parseRequest 解析请求信息");
            CreatePrivateChatWorkOrderRequest createPrivateChatWorkOrderRequest = JSONObject.parseObject(jsonObject.toJSONString(), CreatePrivateChatWorkOrderRequest.class);
            log.info("LETAO_CREATE_PRIVATE_CHAT_EVENT receive 接收请求事件");
            createPrivateChatWorkOrderRequest.setPriority(DockingConstant.PRIORITY_REPLY);
            generateOrderContext.getStrategy(DockingConstant.CREATE_PRIVATE_CHAT_EVENT).generateOrder(buildOrderRequest(createPrivateChatWorkOrderRequest));
            /*log.info("患者私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案");
            sendSystemMsgToPrivateChatGroup(createPrivateChatWorkOrderRequest);*/
        } else if(Objects.equals(DockingConstant.LETAO_TIME_OUT_EVENT, eventType)){
            log.info("LETAO_TIME_OUT_EVENT parseRequest 解析请求信息");
            CreatePrivateChatWorkOrderRequest createPrivateChatWorkOrderRequest = JSONObject.parseObject(jsonObject.toJSONString(), CreatePrivateChatWorkOrderRequest.class);
            log.info("LETAO_TIME_OUT_EVENT receive 接收请求事件");
            ChatEventRequest chatEventRequest = new ChatEventRequest();
            chatEventRequest.setWorkOrderId(getHealthWorkOrderId(createPrivateChatWorkOrderRequest.getRelatePrivateChatWorkOrderId()));
            chatEventRequest.setEventId(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT);
            chatEventRequest.setLetaoWorkOrderId(createPrivateChatWorkOrderRequest.getWorkOrderId());
            chatEventRequest.setLetaoRelatePrivateChatWorkOrderId(createPrivateChatWorkOrderRequest.getRelatePrivateChatWorkOrderId());
            createPrivateChatWorkOrderRequest.setPriority(DockingConstant.PRIORITY_FOLLOWUP);
            Result<DetailDockingEvent> result = this.buildEvent(chatEventRequest);
            generateOrderContext.getStrategy(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT).generateOrder(buildOrderRequest((CreatePrivateChatWorkOrderRequest)result.getData().getDockingEvent()));
            this.send(result.getData());
        } else if(Objects.equals(DockingConstant.LETAO_FINISH_EVENT, eventType)){
            log.info("LETAO_FINISH_EVENT parseRequest 解析请求信息");
            CompletePrivateChatWorkOrderEventRequest completePrivateChatWorkOrderEventRequest = JSONObject.parseObject(jsonObject.toJSONString(), CompletePrivateChatWorkOrderEventRequest.class);
            log.info("LETAO_FINISH_EVENT receive 接收请求事件");
            for (CompletePrivateChatWorkOrderEventRequest.WorkOrderCompleteState completeState : completePrivateChatWorkOrderEventRequest.getCompleteStates()) {
                HandleOrderRequest handleOrderRequest = new HandleOrderRequest();
                handleOrderRequest.setWorkOrderId(getHealthWorkOrderId(completeState.getWorkOrderId()));
                if(Objects.equals(completeState.getState(), 200)){
                    iWorkOrderService.finishBySystemWithoutUser(handleOrderRequest, WorkOrderConstant.ORDER_STATUS_COMPLETE);
                }else {
                    iWorkOrderService.finishBySystemWithoutUser(handleOrderRequest, WorkOrderConstant.ORDER_STATUS_INVALID);
                }
            }
        }
        return Result.success();
    }

    // TODO 优化
    @Override
    public Result<DetailDockingEvent> buildEvent(ChatEventRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        Result<DetailDockingEvent> result = new Result<>();
        DetailDockingEvent detailDockingEvent = new DetailDockingEvent();
        if(Objects.equals(DockingConstant.CREATE_PRIVATE_CHAT_EVENT, request.getEventId())){
            log.info("CREATE_PRIVATE_CHAT_EVENT buildEvent 组装请求事件");
            if (request.getUserType() != DockingConstant.USER_PATIENT){
                return null;
            }
            detailDockingEvent.setDockingEvent(buildCreatePrivateChatWorkOrderRequest(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_TYPE, DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT, request));
            detailDockingEvent.setEventType(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT);
            result.data(detailDockingEvent);
        } else if(Objects.equals(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT, request.getEventId())){
            log.info("CREATE_PRIVATE_CHAT_TIME_OUT_EVENT buildEvent 组装请求事件");
            DaWorkOrderEntity daWorkOrderEntity = daWorkOrderDao.findById(request.getWorkOrderId());
            if(null == daWorkOrderEntity){
                log.error("组装请求事件出错，回复工单不存在，workOrderId={}", request.getWorkOrderId());
                throw new BusinessException("组装请求事件出错，回复工单不存在，workOrderId = " + request.getWorkOrderId());
            }
            request = setChatEventRequest(daWorkOrderEntity, request);
            detailDockingEvent.setDockingEvent(buildCreatePrivateChatWorkOrderRequest(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_TIME_OUT_TYPE, DockingConstant.LETAO_TIME_OUT_EVENT, request));
            detailDockingEvent.setEventType(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT);
            result.data(detailDockingEvent);
        } else if(Objects.equals(DockingConstant.FINISH_EVENT, request.getEventId())){
            log.info("FINISH_EVENT buildEvent 组装请求事件");
            DaWorkOrderEntity daWorkOrderEntity = daWorkOrderDao.findById(request.getWorkOrderId());
            FinishPrivateChatWorkOrderRequest finishPrivateChatWorkOrderRequest = new FinishPrivateChatWorkOrderRequest();
            finishPrivateChatWorkOrderRequest.setWorkOrderId(getLeTaoWorkOrderId(request.getWorkOrderId()));
            if (Objects.equals(request.getUserType(), DockingConstant.USER_SALE)){
                finishPrivateChatWorkOrderRequest.setErpSn(getErpId(request.getUcBDId()));
            }else if (Objects.equals(request.getUserType(), DockingConstant.USER_ASSISTANT)){
                finishPrivateChatWorkOrderRequest.setErpSn(getErpId(request.getUcAssistantId()));
            }
            finishPrivateChatWorkOrderRequest.setRoleId(getRoleId(request.getUserType()));
            String title = getTitle(DockingConstant.LETAO_FINISH_EVENT, getName(daWorkOrderEntity.getUcAssistantId()), null);
            finishPrivateChatWorkOrderRequest.setContent(getContent(request.getUserType(), getUcUserId(request), daWorkOrderEntity.getAssistantPatientGroupId(),null, title));
            finishPrivateChatWorkOrderRequest.setCompleteTime(LocalDateTime.now());
            finishPrivateChatWorkOrderRequest.setEventType(DockingConstant.LETAO_FINISH_EVENT);
            detailDockingEvent.setDockingEvent(finishPrivateChatWorkOrderRequest);
            detailDockingEvent.setEventType(DockingConstant.LETAO_FINISH_EVENT);
            result.data(detailDockingEvent);
        } else if(Objects.equals(DockingConstant.BINDING_EVENT, request.getEventId())) {
            log.info("BINDING_EVENT buildEvent 组装请求事件");
            DaWorkOrderEntity daWorkOrderEntity = daWorkOrderDao.findById(request.getWorkOrderId());
            BindDaRequest bindDaRequest = new BindDaRequest();
            bindDaRequest.setWorkOrderId(getLeTaoWorkOrderId(request.getWorkOrderId()));
            bindDaRequest.setEventType(DockingConstant.LETAO_BINDING_EVENT);
            bindDaRequest.setDaUser(getDaUser(daWorkOrderEntity.getUcAssistantId()));
            detailDockingEvent.setDockingEvent(bindDaRequest);
            detailDockingEvent.setEventType(DockingConstant.LETAO_BINDING_EVENT);
            result.data(detailDockingEvent);
        }
        return result;
    }

    @Override
    public Result<Void> send(DetailDockingEvent request) {
        log.info("send request : {}", request.toString());
        JSONObject jsonObject = null;
        try {
            if(Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT, request.getEventType())){
                log.info("LETAO_CREATE_PRIVATE_CHAT_EVENT 发送至乐桃工单系统");
                jsonObject = iLeTaoWorkOrderFeignClient.sendCreateWorkOrder((CreatePrivateChatWorkOrderRequest)request.getDockingEvent());
            }else if(Objects.equals(DockingConstant.LETAO_FINISH_EVENT, request.getEventType())){
                log.info("LETAO_FINISH_EVENT 发送至乐桃工单系统");
                jsonObject = iLeTaoWorkOrderFeignClient.sendCompleteWorkOrder((FinishPrivateChatWorkOrderRequest)request.getDockingEvent());
            }else if(Objects.equals(DockingConstant.LETAO_BINDING_EVENT, request.getEventType())) {
                log.info("LETAO_BINDING_EVENT 发送至乐桃工单系统");
                jsonObject = iLeTaoWorkOrderFeignClient.sendBindWorkOrder((BindDaRequest)request.getDockingEvent());
            }
        } catch (Exception e){
            log.error("调用乐桃异常返回", e);
            return Result.failed("调用乐桃异常返回");
        }
        Boolean success = jsonObject.getBoolean("success");
        if(!success){
            log.error("postUrlByFeign 返回值:{}", jsonObject);
        }
        return Result.success();
    }

    private CreatePrivateChatWorkOrderRequest buildCreatePrivateChatWorkOrderRequest(Integer type,
                                                                                     Integer eventType,
                                                                                     ChatEventRequest request){
        CreatePrivateChatWorkOrderRequest chatWorkOrderRequest = new CreatePrivateChatWorkOrderRequest();
        chatWorkOrderRequest.setExtraInfo(getExtraInfo(request, type));
        chatWorkOrderRequest.setEventType(eventType);
        chatWorkOrderRequest.setBelongUserErpSn(request.getErpId());
        chatWorkOrderRequest.setType(type);
        chatWorkOrderRequest.setPriority(priority);
        String title = getTitle(eventType, getName(request.getUcBDId()), getName(request.getUcPatientId()));
        chatWorkOrderRequest.setSource(source);
        chatWorkOrderRequest.setContent(getContent(request.getUserType(), getUcUserId(request), request.getAssistantPatientGroupId(), null, title));
        chatWorkOrderRequest.setCreateTime(LocalDateTime.now());
        chatWorkOrderRequest.setTimeoutTime(LocalDateTime.now().plusSeconds(timeOutSeconds));
        chatWorkOrderRequest.setWorkOrderId(request.getLetaoWorkOrderId());
        chatWorkOrderRequest.setRelatePrivateChatWorkOrderId(request.getLetaoRelatePrivateChatWorkOrderId());
        chatWorkOrderRequest.setGroupId(request.getAssistantPatientGroupId());
        chatWorkOrderRequest.setGroupType(1);
        chatWorkOrderRequest.setBelongUserId(request.getUcBDId());
        return chatWorkOrderRequest;
    }

    private PrivateChatContent getContent(Integer userType, Long ucUserId, String groupId, Long msgId, String title){
        // 获取该群最近的聊天消息
        List<NormalMessageVO> normalMessageVOS = getLastMessages(groupId, msgId);

        PrivateChatContent.User user = getUser(userType, ucUserId);
        PrivateChatContent chatContent = new PrivateChatContent();
        chatContent.setSessionId(groupId);
        chatContent.setTitle(title);
        chatContent.setUser(user);
        chatContent.setMessages(normalMessageVOS);
        return chatContent;
    }

    private PrivateChatContent.User getUser(Integer userType, Long ucUserId) {
        String avatar = "";
        String name = "";
        if (UserTypeEnum.isPatient(userType)) {
            Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(ucUserId);
            avatar = Optional.ofNullable(patientVOResult).map(Result::getData).map(PatientVO::getHeadUrl).orElse("");
            name = getName(ucUserId, userType);
        }
        if (UserTypeEnum.isAssistant(userType)) {
            avatar = defaultDaHeadUrl;
            name = getName(ucUserId);
        }
        if (UserTypeEnum.isDoctorAssistant(userType)) {
            avatar = defaultDaHeadUrl;
            name = getName(ucUserId);
        }
        PrivateChatContent.User user = new PrivateChatContent.User();
        user.setRoleType(getRoleId(userType));
        user.setUserId(ucUserId + "");
        user.setUsername(name);
        user.setAvatar(avatar);
        return user;
    }

    private String getName(Long ucUserId, final Integer userType){
        if (UserTypeEnum.isPatient(userType)) {
            return Optional.ofNullable(getName(ucUserId)).orElse("患者");
        }
        if (UserTypeEnum.isAssistant(userType)) {
            return getName(ucUserId);
        }
        if (UserTypeEnum.isDoctorAssistant(userType)) {
            return getName(ucUserId);
        }
        return StringUtils.EMPTY;
    }

    private String getName(final Long ucId){
        if(Objects.equals(ucId, null)){
            return StringUtils.EMPTY;
        }
        Result<SimpleUcUserVO> result = ucUserFacade.getUcUserInfoById(ucId);
        String realName = Optional.ofNullable(result).map(Result::getData).map(SimpleUcUserVO::getRealName).orElse("");
        if (StringUtils.isNotBlank(realName)) {
            return realName;
        }
        return Optional.ofNullable(result).map(Result::getData).map(SimpleUcUserVO::getNickname).orElse("");
    }

    /**
     * 获取该群最近的聊天消息
     *
     * @param groupId 群id
     * @param msgId   消息id
     * @return {@link List}<{@link NormalMessageVO}>
     */
    private List<NormalMessageVO> getLastMessages(String groupId, Long msgId) {
        GroupLastLimitChatRecordDTO dto = new GroupLastLimitChatRecordDTO();
        dto.setLimit(defaultMsgLimit);
        dto.setGroupId(groupId);
        dto.setMsgId(msgId);
        dto.setMsgTypeList(msgTypeList);
        List<NormalMessageVO> resultList =  imChatRecordApi.getGroupLastLimitChatRecords(dto);
        Map<Long, String> userIdNameMap = getUserIdNameMap(resultList);
        for (NormalMessageVO normalMessageVO : resultList) {
            String username = normalMessageVO.getUsername();
            if (StringUtils.isNotBlank(username)) {
                String deletedFirstUserName = username.replaceFirst("[a-zA-Z]", "");
                if (deletedFirstUserName.chars().allMatch(Character::isDigit)) {
                    Long userId = Long.valueOf(deletedFirstUserName);
                    normalMessageVO.setUsername(userIdNameMap.getOrDefault(userId, ""));
                }
            }
            normalMessageVO.setRoleId(getRoleId(normalMessageVO.getRoleId()));
        }
        return resultList;
    }

    private Map<Long, String> getUserIdNameMap(List<NormalMessageVO> normalMessageVOS){
        if (CollectionUtils.isEmpty(normalMessageVOS)){
            return new HashMap<>();
        }

        Set<Long> userIds = normalMessageVOS.stream()
                .map(NormalMessageVO::getUsername)
                .map(username -> username.replaceFirst("[a-zA-Z]", ""))
                .filter(deletedFirstUserName -> deletedFirstUserName.chars().allMatch(Character::isDigit))
                .map(Long::valueOf)
                .collect(Collectors.toSet());

        if (CollUtil.isEmpty(userIds)){
            return new HashMap<>();
        }

        Result<List<SimpleUcUserVO>> userResult = ucUserFacade.getUcUserInfoByIds(new ArrayList<>(userIds));
        if (userResult == null || !userResult.isSuccess()){
            return new HashMap<>();
        }
        List<SimpleUcUserVO> userList = userResult.getData();
        if (CollectionUtils.isEmpty(userList)) {
            return new HashMap<>();
        }
        return userList.stream()
                .collect(Collectors.toMap(SimpleUcUserVO::getId, simpleUcUserVO -> StringUtils.isBlank(simpleUcUserVO.getRealName()) ? simpleUcUserVO.getNickname() : simpleUcUserVO.getRealName()));
    }

    /**
     *
     * @param eventType "工单类型，可传值：1:BD私聊回复工单;2:医助跟进工单;",
     * @param bdName
     * @return
     */
    private String getTitle(final Integer eventType, final String bdName, final String patientName){
        String title;
        String patientFuzzyName = getFuzzyName(patientName);
        if (Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_EVENT, eventType)){
            title = TITLE_BD_WORK_ORDER.replace("{bdName}", bdName)
                    .replace("{sessionTimeoutSeconds}",getSessionTimeoutSeconds()/60 + "分钟")
                    .replace("{patientFuzzyName}",Optional.ofNullable(patientFuzzyName).orElse("患者"));
            return title;
        }else if(Objects.equals(DockingConstant.LETAO_TIME_OUT_EVENT, eventType)){
            title = TITLE_DA_WORK_ORDER.replace("{bdName}", bdName)
                    .replace("{timeOutSeconds}",timeOutSeconds/60 + "分钟");
            return title;
        }else{
            title = TITLE_DA_WORK_ORDER_FINISH.replace("{assistFuzzyName}", Optional.ofNullable(bdName).orElse("医生助手"));
            return title;
        }
    }

    /**
     * 名字脱敏
     * @param name
     * @return
     */
    private String getFuzzyName(final String name){
        if(StringUtils.isBlank(name)){
            return "患者";
        }else {
            return name.substring(0,1) + "X";
        }
    }

    /**
     * 生成扩展信息
     * @param request
     * @return
     */
    private CreatePrivateChatWorkOrderRequest.ExtraInfo getExtraInfo(ChatEventRequest request, Integer type){
        CreatePrivateChatWorkOrderRequest.ExtraInfo extraInfo = new CreatePrivateChatWorkOrderRequest.ExtraInfo();
        extraInfo.setSessionTimeoutSeconds(getSessionTimeoutSeconds());
        extraInfo.setUcPatientId(request.getUcPatientId());
        extraInfo.setUcPatientName(Optional.ofNullable(getName(request.getUcPatientId())).orElse("患者"));
        extraInfo.setUcDoctorId(request.getUcDoctorId());
        extraInfo.setUcDoctorName(getName(request.getUcDoctorId()));
        extraInfo.setMsgId(request.getMsgId());
        extraInfo.setUcBDId(request.getUcBDId());
        extraInfo.setUcBDName(getName(request.getUcBDId()));
        if(Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_TYPE, type)){
            extraInfo.setAcceptorId(request.getUcBDId());
            extraInfo.setAcceptorName(getName(request.getUcBDId()));
        }else if(Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_TIME_OUT_TYPE, type)){
            extraInfo.setAcceptorId(request.getUcAssistantId());
            extraInfo.setAcceptorName(getName(request.getUcAssistantId()));
        }
        return extraInfo;
    }

    private String getErpId(final Long ucId){
        if(Objects.equals(ucId, null)){
            return StringUtils.EMPTY;
        }
        Result<SimpleUcUserVO> result = ucUserFacade.getUcUserInfoById(ucId);
        return Optional.ofNullable(result).map(Result::getData).map(SimpleUcUserVO::getErpId).orElse("");
    }

    /**
     * 工单id转换
     * @param healthWorkOrderId
     * @return
     */
    private Long getLeTaoWorkOrderId(final Long healthWorkOrderId){
        Ensure.that(healthWorkOrderId).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        return daWorkOrderRelationDao.findLetaoWorkOrderId(healthWorkOrderId);
    }

    /**
     * 工单id转换
     * @param LeTaoWorkOrderId
     * @return
     */
    private Long getHealthWorkOrderId(final Long LeTaoWorkOrderId){
        Ensure.that(LeTaoWorkOrderId).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        return daWorkOrderRelationDao.findHealthWorkOrderId(LeTaoWorkOrderId);
    }

    /**
     * 茴茴角色编码转乐淘角色编码
     *
     * @param huihui 发送者类型 ,0患者，1医生，6医助,7医生助手
     * @return roleId ； 工单完成者角色，可选值 1患者 2bd 3医生助手
     */
    private Integer getRoleId(final Integer huihui) {
        return UserRoleMapEnum.getLetaoByHuihui(huihui);
    }

    /**
     *
     * @param request userType 发送者类型 ,0患者，1医生，6医助,7医生助手
     * @return
     */
    private Long getUcUserId(ChatEventRequest request){
        if(Objects.equals(request.getUserType(), DockingConstant.USER_PATIENT )){
            return request.getUcPatientId();
        } else if(Objects.equals(request.getUserType(), DockingConstant.USER_SALE)){
            return request.getUcBDId();
        }else if(Objects.equals(request.getUserType(), DockingConstant.USER_ASSISTANT)){
            return request.getUcAssistantId();
        }
        return null;
    }

    private BindDaRequest.DaUserInfo getDaUser(final Long ucAssistantId){
        BindDaRequest.DaUserInfo daUser = new BindDaRequest.DaUserInfo();
        daUser.setUserId(ucAssistantId);
        daUser.setUsername(getName(ucAssistantId));
        daUser.setErpSn(getErpId(ucAssistantId));
        return daUser;
    }

    private String getEventId(Integer type){
        if(Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_TYPE, type)){
            return DockingConstant.CREATE_PRIVATE_CHAT_EVENT;
        }else if(Objects.equals(DockingConstant.LETAO_CREATE_PRIVATE_CHAT_TIME_OUT_TYPE, type)) {
            return DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT;
        }
        return StringUtils.EMPTY;
    }

    /**
     * 组装生成工单参数
     * @param createPrivateChatWorkOrderRequest
     * @return
     */
    private GenerateOrderRequest buildOrderRequest(final CreatePrivateChatWorkOrderRequest createPrivateChatWorkOrderRequest){
        GenerateOrderRequest generateOrderRequest = new GenerateOrderRequest();
        generateOrderRequest.setUcPatientId(createPrivateChatWorkOrderRequest.getExtraInfo().getUcPatientId());
        generateOrderRequest.setUcDoctorId(createPrivateChatWorkOrderRequest.getExtraInfo().getUcDoctorId());
        generateOrderRequest.setUcBDId(createPrivateChatWorkOrderRequest.getExtraInfo().getUcBDId());
        generateOrderRequest.setEventId(getEventId(createPrivateChatWorkOrderRequest.getType()));
        generateOrderRequest.setAssistantPatientGroupId(createPrivateChatWorkOrderRequest.getContent().getSessionId());
        if (createPrivateChatWorkOrderRequest.getExtraInfo().getMsgId() == null){
            generateOrderRequest.setBusinessId(createPrivateChatWorkOrderRequest.getWorkOrderId().toString());
        }else {
            generateOrderRequest.setBusinessId(createPrivateChatWorkOrderRequest.getExtraInfo().getMsgId().toString());
        }
        generateOrderRequest.setPriority(createPrivateChatWorkOrderRequest.getPriority());
        generateOrderRequest.setLeTaoWorkOrderId(createPrivateChatWorkOrderRequest.getWorkOrderId());
        return generateOrderRequest;
    }

    /**
     * 已有回复工单的情况下，set 跟进工单参数
     * @param daWorkOrderEntity
     * @param request
     * @return
     */
    private ChatEventRequest setChatEventRequest(DaWorkOrderEntity daWorkOrderEntity, ChatEventRequest request){
        request.setUserType(0);
        request.setUcPatientId(daWorkOrderEntity.getUcPatientId());
        request.setUcDoctorId(daWorkOrderEntity.getUcDoctorId());
        request.setAssistantPatientGroupId(daWorkOrderEntity.getAssistantPatientGroupId());
        request.setEventId(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT);
        request.setUcBDId(daWorkOrderEntity.getUcAssistantId());
        return request;
    }

    /**
     * 患者私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案
     *
     * @param createPrivateChatWorkOrderRequest
     */
    private void sendSystemMsgToPrivateChatGroup(CreatePrivateChatWorkOrderRequest createPrivateChatWorkOrderRequest) {
        try {
            String groupId = createPrivateChatWorkOrderRequest.getContent().getSessionId();
            if (StringUtils.isBlank(groupId)) {
                log.error("sendSystemMsgToPrivateChatGroup时groupId为空，request={}", createPrivateChatWorkOrderRequest);
                return;
            }
            System50Msg system50Msg = new System50Msg();
            system50Msg.setToPatient(MsgContentConstant.PRIVATE_CHAT_MSG_TO_PATIENT);
            system50Msg.setToBd(MsgContentConstant.PRIVATE_CHAT_MSG_TO_BD);
            system50Msg.setToDa(MsgContentConstant.PRIVATE_CHAT_MSG_TO_DA);
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.PRIVATE_CHAT_EVENT_REMIND_PATIENT.getBusinessType(), system50Msg);
        } catch (Exception e) {
            log.error("sendSystemMsgToPrivateChatGroup异常", e);
        }
    }

    private Long getSessionTimeoutSeconds(){
        return sessionTimeoutMinute * 60;
    }
}
