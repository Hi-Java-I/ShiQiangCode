package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.*;
import com.drstrong.health.assistant.entity.DaEventEntity;
import com.drstrong.health.assistant.entity.DaGenerateOrderWhiteListEntity;
import com.drstrong.health.assistant.entity.DaWorkOrderEntity;
import com.drstrong.health.assistant.entity.DaWorkOrderRelationEntity;
import com.drstrong.health.assistant.enums.StatusEnum;
import com.drstrong.health.assistant.enums.WorkOrderTypeEnum;
import com.drstrong.health.assistant.feign.HealthDoctorFeignClient;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ChatRecordMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.vo.prescription.PresActivityRelationInfoBO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author liping
 * @since 2022/1/24
 */
@Slf4j
public class GenerateOrderParent {

    @Autowired
    private DaGenerateOrderWhiteListDao daGenerateOrderWhiteListDao;

    @Autowired
    private DaEventDao daEventDao;

    @Autowired
    private DaWorkOrderDao daWorkOrderDao;

    @Autowired
    private DaWorkOrderRelationDao daWorkOrderRelationDao;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private HealthDoctorFeignClient healthDoctorFeignClient;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.doctor.assistant.privatechat.topic}")
    private String privateChatTopic;

    @Autowired
    private IRecomRemoteFeignClient iRecomRemoteFeignClient;

    /**
     * 根据医生id判断是否在白名单内
     * 不在返回true   在返回false
     *
     * @param doctorId
     * @return
     */
    public Boolean checkDoctorWhiteList(Long doctorId) {
        // 筛选白名单，考虑上线后的数据量及初次上线可能存在的不稳定因素，上线后，会先采取圈定小范围医生
        // 仅所圈定医生产生的业务数据会生成工单派发给医生助手进行处理
        // 患者在单聊群中主动有提问生成工单没有医生id不校验白名单
        Wrapper<DaGenerateOrderWhiteListEntity> whiteListQuaryWrapper = Wrappers.<DaGenerateOrderWhiteListEntity>lambdaUpdate()
                .eq(DaGenerateOrderWhiteListEntity::getDoctorId, doctorId);
        return daGenerateOrderWhiteListDao.selectCount(whiteListQuaryWrapper) == 0;
    }

    public Boolean checkDoctorWhiteListByEvent(Long doctorId, String eventId) {
        if(checkEvent(eventId)){
            return Boolean.FALSE;
        }
        // 筛选白名单，考虑上线后的数据量及初次上线可能存在的不稳定因素，上线后，会先采取圈定小范围医生
        // 仅所圈定医生产生的业务数据会生成工单派发给医生助手进行处理
        // 患者在单聊群中主动有提问生成工单没有医生id不校验白名单
        Wrapper<DaGenerateOrderWhiteListEntity> whiteListQuaryWrapper = Wrappers.<DaGenerateOrderWhiteListEntity>lambdaUpdate()
                .eq(DaGenerateOrderWhiteListEntity::getDoctorId, doctorId);
        return daGenerateOrderWhiteListDao.selectCount(whiteListQuaryWrapper) == 0;
    }

    /**
     * 不需要白名单
     * @param eventId
     * @return
     */
    private boolean checkEvent(String eventId){
        if(Objects.equals(eventId, EventIdConstant.OFFLINE_PRESCRIPTION)
                || Objects.equals(eventId, EventIdConstant.DRUG_RECEIPT)
                || Objects.equals(eventId, EventIdConstant.DRUG_MIDDLE)
                || Objects.equals(eventId, EventIdConstant.FOLLOW_UP_REMINDER)
                || Objects.equals(eventId, EventIdConstant.CURATIVE_EFFECT_FOLLOW)
                || Objects.equals(eventId, EventIdConstant.SCALE_TO_COMPLETED)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 不在白名单并且没有绑定db为 true
     * @param doctorId
     * @return
     */
    public boolean checkDoctorWhiteListAndBind(Long doctorId) {
        return checkDoctorWhiteList(doctorId) && !checkDoctorBinding(doctorId);
    }

    public boolean checkDoctorWhiteListAndBindByEvent(Long doctorId, String eventId) {
        return checkDoctorWhiteListByEvent(doctorId, eventId) && !checkDoctorBinding(doctorId);
    }

    /**
     *根据医生id 判断是否存在绑定的可用BD
     * @param doctorId 医生id
     * @return 是否绑定
     */
    public Boolean checkDoctorBinding(Long doctorId){
        Long ucUserId=healthDoctorFeignClient.bindingCount(doctorId);
        if(ucUserId==null){
            return false;
        }
        //查询销售是否可用
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserIdAndNotDel(ucUserId);
        if(result == null || result.getData() == null){
            return false;
        }
        return WorkOrderTypeEnum.BD_ASSISTANT.getWorkOrderType().equals(result.getData().getWorkOrderType());
    }

    /**
     * 判断规则是否可用
     * @param
     * @return
     */
    public Boolean checkEventUsable(GenerateOrderRequest request) {
        Wrapper<DaEventEntity> daEventQuaryWrapper = Wrappers.<DaEventEntity>lambdaUpdate()
                .eq(DaEventEntity::getEventId, request.getEventId())
                .eq(DaEventEntity::getUseStatus, WorkOrderConstant.USE_STATUS_ALLOW);
        DaEventEntity daEvent = daEventDao.selectOne(daEventQuaryWrapper);
        if (daEvent == null) {
            // 校验不通过
            return true;
        }
        request.setPriority(daEvent.getPriority());
        return false;
    }

    /**
     * 查询同一个医生，患者，事件，业务id是否已经存在工单
     * @param request
     * @return
     */
    public DaWorkOrderEntity getWorkOrder(GenerateOrderRequest request) {
        Wrapper<DaWorkOrderEntity> daWorkOrderQuaryWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .eq(DaWorkOrderEntity::getBusinessId, request.getBusinessId())
                .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                .eq(DaWorkOrderEntity::getEventId, request.getEventId())
                .ne(DaWorkOrderEntity::getOrderStatus, WorkOrderConstant.ORDER_STATUS_INVALID);
        return daWorkOrderDao.selectOne(daWorkOrderQuaryWrapper);
    }

    /**
     * 创建工单
     * @param request
     * @return
     */
    public DaWorkOrderEntity createOrder(GenerateOrderRequest request) {
        DaWorkOrderEntity daWorkOrder = buildCreateOrder(request);
        daWorkOrder = addDaWorkOrder(request, daWorkOrder);
        return daWorkOrder;
    }

    public DaWorkOrderEntity buildCreateOrder(GenerateOrderRequest request) {
        DaWorkOrderEntity daWorkOrder = new DaWorkOrderEntity();
        daWorkOrder = setCommon(request, daWorkOrder);
        daWorkOrder = setDoctor(request, daWorkOrder);
        daWorkOrder = setPatient(request, daWorkOrder);
        daWorkOrder = setDoctorPatientGroupId(request, daWorkOrder);
        return daWorkOrder;
    }

    //生成工单同时分配给bd
    public DaWorkOrderEntity createOrderAndAssign(GenerateOrderRequest request) {
        DaWorkOrderEntity daWorkOrder = buildCreateOrder(request);
        daWorkOrder.setUcAssistantId(request.getUcBDId());
        daWorkOrder.setOrderStatus(StatusEnum.PENDING.getCode());
        daWorkOrder.setManageAllotTime(new Date());
        daWorkOrder = addDaWorkOrder(request, daWorkOrder);
        return daWorkOrder;
    }

//    /**
//     * 创建工单同时分配个制定bd
//     * @param request
//     * @return
//     */
//    public Long createOrderAndAllot(GenerateOrderRequest request) {
//        DaWorkOrderEntity daWorkOrder = new DaWorkOrderEntity();
//        daWorkOrder = setCommon(request, daWorkOrder);
//        daWorkOrder = setDoctor(request, daWorkOrder);
//        daWorkOrder = setPatient(request, daWorkOrder);
//        daWorkOrder = setDoctorPatientGroupId(request, daWorkOrder);
//        daWorkOrder = addDaWorkOrder(request, daWorkOrder);
//        daWorkOrder.setOrderStatus(WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE);
//        return daWorkOrder.getId();
//    }

    private DaWorkOrderEntity addDaWorkOrder(GenerateOrderRequest request, DaWorkOrderEntity daWorkOrder){
        String lockKey = "generate:order:" + request.getEventId() + "_" + request.getBusinessId() + "_" + request.getDoctorId()  + "_" + request.getPatientId();
        log.info("----------------------lockKey:{}", lockKey);
        if (RedissLockUtil.tryLock(lockKey, 0, 3)) {
            log.info("----------------------开始:{}", daWorkOrder.getId());
            daWorkOrderDao.insert(daWorkOrder);
        }
        log.info("----------------------workOrderId:{}", daWorkOrder.getId());
        return daWorkOrder;
    }

    private DaWorkOrderEntity setCommon(GenerateOrderRequest request, DaWorkOrderEntity daWorkOrder){
        daWorkOrder.setOrderStatus(WorkOrderConstant.ORDER_STATUS_WAIT_ALLOCATE);
        daWorkOrder.setBusinessId(request.getBusinessId());
        daWorkOrder.setDoctorId(request.getDoctorId());
        daWorkOrder.setPatientId(request.getPatientId());
        daWorkOrder.setEventId(request.getEventId());
        daWorkOrder.setPriority(request.getPriority());
        if (request.getBusinessExtend() != null) {
            daWorkOrder.setBusinessExtend(request.getBusinessExtend());
        }
        if (request.getAssistantPatientGroupId() != null) {
            daWorkOrder.setAssistantPatientGroupId(request.getAssistantPatientGroupId());
        }
        if(request.getAlternateField()!=null){
            daWorkOrder.setBusinessExtend(request.getAlternateField());
        }
        return daWorkOrder;
    }

    private DaWorkOrderEntity setDoctor(GenerateOrderRequest request, DaWorkOrderEntity daWorkOrder){
        if (request.getDoctorId() != null) {
            Result<DoctorVO> result = doctorFacade.selectById(request.getDoctorId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setUcDoctorId(result.getData().getUcUserId());
                daWorkOrder.setDoctorName(result.getData().getName());
            }
        }else if (request.getUcDoctorId() != null) {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(request.getUcDoctorId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setDoctorId(result.getData().getId());
                daWorkOrder.setUcDoctorId(result.getData().getUcUserId());
                daWorkOrder.setDoctorName(result.getData().getName());
            }
        }
        return daWorkOrder;
    }

    private DaWorkOrderEntity setPatient(GenerateOrderRequest request, DaWorkOrderEntity daWorkOrder){
        if (request.getPatientId() != null) {
            Result<PatientVO> result = patientFacade.selectById(request.getPatientId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setUcPatientId(result.getData().getUcUserId());
                daWorkOrder.setPatientName(result.getData().getName());
                daWorkOrder.setPatientNickName(result.getData().getNickName());
            }
        }else if (request.getUcPatientId() != null) {
            Result<PatientVO> result = patientFacade.selectByUcUserId(request.getUcPatientId());
            if (result != null && result.getData() != null) {
                daWorkOrder.setPatientId(result.getData().getId());
                daWorkOrder.setUcPatientId(request.getUcPatientId());
                daWorkOrder.setPatientName(result.getData().getName());
                daWorkOrder.setPatientNickName(result.getData().getNickName());
            }
        }
        return daWorkOrder;
    }

    private DaWorkOrderEntity setDoctorPatientGroupId(GenerateOrderRequest request, DaWorkOrderEntity daWorkOrder){
        if (request.getDoctorPatientGroupId() != null) {
            daWorkOrder.setDoctorPatientGroupId(request.getDoctorPatientGroupId());
        } else if (daWorkOrder.getUcDoctorId() != null && daWorkOrder.getUcPatientId() != null) {
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(daWorkOrder.getUcDoctorId(), daWorkOrder.getUcPatientId());
            if (!Objects.equals("", response.getData())) {
                daWorkOrder.setDoctorPatientGroupId(response.getData());
            }{
                log.warn("createOrder创建工单时，找不到医患群id，ucDoctorId={},UcPatientId={},参数={}", daWorkOrder.getUcDoctorId(), daWorkOrder.getUcPatientId(), request);
            }
        }
        return daWorkOrder;
    }
    /**
     * 通用生成工单逻辑
     * @param request
     * @return
     */
    public Result<Void> commonGenerateOrder(GenerateOrderRequest request) {

        if (checkDoctorWhiteList(request.getDoctorId()) && !checkDoctorBinding(request.getDoctorId())) {
            log.warn("白名单内没有该医生&未绑定销售或可用销售医助:[doctorId-{}]", request.getDoctorId());
            return Result.failed(request.getDoctorId() + "不在白名单内&未绑定销售或可用销售医助");
        }

        if (checkEventUsable(request)) {
            log.warn("根据事件规则id:[{}]查询不到对应启用的事件规则", request.getEventId());
            return Result.failed("未查询到对应启用的事件规则");
        }

        //获取否存在工单
        DaWorkOrderEntity order = getWorkOrder(request);
        if (order != null) {
            log.warn("同类工单已存在:[{}]", order);
            return Result.failed("同类工单已存在");
        }
        createOrder(request);
        return Result.success();
    }


    /**
     * 通用生成工单逻辑，乐桃调用
     * @param request
     * @return
     */
    public Result<Void> commonGenerateOrderForLeTao(GenerateOrderRequest request) {
        if (checkEventUsable(request)) {
            log.warn("根据事件规则id:[{}]查询不到对应启用的事件规则", request.getEventId());
            return Result.failed("未查询到对应启用的事件规则");
        }

        //获取否存在工单
        Long letaoId = daWorkOrderRelationDao.findLetaoWorkOrderId(request.getLeTaoWorkOrderId());
        if (letaoId != null){
            log.warn("乐桃推送工单已存在:[{}]", letaoId);
            return Result.failed("同类工单已存在");
        }
        DaWorkOrderEntity order = getWorkOrderLeTao(request);
        if (order != null ) {
            log.warn("同类工单已存在:[{}]", order);
            return Result.failed("同类工单已存在");
        }

        DaWorkOrderEntity daWorkOrderEntity = null;
        if(Objects.equals(request.getEventId(), DockingConstant.CREATE_PRIVATE_CHAT_EVENT)){
            daWorkOrderEntity = createOrderAndAssign(request);
        }else if(Objects.equals(request.getEventId(), DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT)){
            request.setPriority(DockingConstant.PRIORITY_FOLLOWUP);
            daWorkOrderEntity = createOrder(request);
        }else {
            return Result.failed("生成工单失败，工单eventId错误");
        }
        if(!Objects.equals(daWorkOrderEntity.getId(),null)){
            addWorkOrderRelation(daWorkOrderEntity.getId(), request.getLeTaoWorkOrderId());
            if(Objects.equals(daWorkOrderEntity.getEventId(), DockingConstant.CREATE_PRIVATE_CHAT_EVENT)){
                sendMessage(daWorkOrderEntity.getId(), daWorkOrderEntity.getAssistantPatientGroupId());
            }
        }
        return Result.success();
    }

    private DaWorkOrderEntity getWorkOrderLeTao(GenerateOrderRequest request) {
        Wrapper<DaWorkOrderEntity> daWorkOrderQuaryWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .eq(DaWorkOrderEntity::getBusinessId, request.getBusinessId())
                .eq(DaWorkOrderEntity::getDoctorId, request.getDoctorId())
                .eq(DaWorkOrderEntity::getPatientId, request.getPatientId())
                .eq(DaWorkOrderEntity::getEventId, request.getEventId());
        return daWorkOrderDao.selectOne(daWorkOrderQuaryWrapper);
    }

    private void addWorkOrderRelation(Long healthWorkOrderId, Long letaoWorkOrderId){

        DaWorkOrderRelationEntity entity = new DaWorkOrderRelationEntity();
        entity.setHealthWorkOrderId(healthWorkOrderId);
        entity.setLetaoWorkOrderId(letaoWorkOrderId);
        daWorkOrderRelationDao.insert(entity);
    }

    private void sendMessage(Long workOrderId, String assistantPatientGroupId){
        ChatRecordMqMsg chatRecordMqMsg = new ChatRecordMqMsg();
        chatRecordMqMsg.setWorkOrderId(workOrderId);
        chatRecordMqMsg.setEventId(DockingConstant.UPDATERECORD_EVENT);
        chatRecordMqMsg.setAssistantPatientGroupId(assistantPatientGroupId);
        chatRecordMqMsg.setMsgId(workOrderId);
        mqMessageHandler.sendMsg(privateChatTopic, null, chatRecordMqMsg);
    }

    public boolean checkManualFollow(String businessId) {
        CommonResponse<Integer> commonResponse = followupServiceApi.daGetManualFollowCount(businessId);
        return commonResponse.getData() > 0;
    }

    /**
     * 参加临观生成工单
     * @param serialNumber
     * @return TRUE 临观处方相关
     */
    public boolean checkActivityFlagAndSend(String serialNumber){
        log.info("----------------------checkActivityFlagAndSend.serialNumber:{}", serialNumber);
        if(StringUtils.isEmpty(serialNumber)){
            return Boolean.FALSE;
        }
        List<PresActivityRelationInfoBO> relations = iRecomRemoteFeignClient.getActivityRelationBySerialNumbers(Lists.newArrayList(serialNumber));
        if(CollectionUtils.isEmpty(relations)){
            return Boolean.FALSE;
        }
        for (PresActivityRelationInfoBO relation : relations) {
            if(Objects.equals(serialNumber, relation.getSerialNumber()) &&
                    Objects.equals(relation.getActivityFlag(), 1)){
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

}
