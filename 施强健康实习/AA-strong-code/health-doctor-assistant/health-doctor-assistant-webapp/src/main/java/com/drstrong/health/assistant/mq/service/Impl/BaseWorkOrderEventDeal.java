package com.drstrong.health.assistant.mq.service.Impl;


import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import cn.strong.letao.work.order.model.request.create.CreateWorkOrderRequest;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.CommonImEventMqMsg;
import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Date;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
public class BaseWorkOrderEventDeal {

    @Autowired
    protected RedisTemplate<String, String> redisTemplate;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Value("${workOrder.prevent.repeat.expiration.time:10080}")
    public Long workOrderpreventRepeatexpirationTime;

    /**
     * 构建 事件对象基本信息
     * 1、填充事件名
     * 2、填充请求ID
     * 如果事件对象 为创建类型 继承 CreateWorkOrderRequest类则：
     * 1、填充工单来源为 个人
     * 2、填充默认优先级 （普通）
     */
    protected <T extends WorkOrderEventReq> T buildBaseEventInfo(WorkOrderEventRequest<CommonWorkOrderMqMsg> request, Class<T> tClass) {
        T req = null;
        try {
            req = tClass.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        if (StringUtils.isBlank(req.getEventName())){
            req.setEventName(request.getEventName());
        }
        if (Objects.isNull(req.getRequestId())){
            req.setRequestId(IdWorker.getId());
        }
        if (req instanceof CreateWorkOrderRequest) {
            buildBaseCreateEventInfo((CreateWorkOrderRequest) req);
        }
        return req;
    }


    protected <T extends CreateWorkOrderRequest> void buildBaseCreateEventInfo(T req) {
        req.setSource(req.getSource()!=null?req.getSource():WorkOrderConstant.SOURCE_PERSON);
        req.setPriority(req.getPriority()!=null?req.getPriority():WorkOrderPriority.NORMAL.getCode());
    }



    /**
     * 填充拓展字段信息(患者信息)
     * 注意不是所有工单创建都能调/需要用这个方法！！需要根据实际情况决定扩展字段 的数据填充
     */
    protected PatientVO fillPatientInfoExtraInfo(CommonCreateWorkOrderMqMsg msg, HealthExtraInfo healthExtraInfo,Boolean throwAble) {
        if (Objects.isNull(msg.getUcPatientId()) && Objects.isNull(msg.getPatientId())) {
            log.error("fillPatientInfoExtraInfo 获取 患者 id 或者 ucID 失败 CommonCreateWorkOrderMqMsg:{}", msg);
            if (Boolean.TRUE.equals(throwAble)) throw new BusinessException("获取患者信息失败");
        }
        PatientVO patientVO;
        // 如果ucId 存在则优先通过ucId 获取
        if (Objects.nonNull(msg.getUcPatientId())) {
            patientVO = workOrderEventParent.getPatientInfoByUcIdV2(msg.getUcPatientId());
        } else {
            // 通过id 获取
            patientVO = workOrderEventParent.getPatientInfoByIdV2(msg.getPatientId());
        }
        if (Objects.isNull(patientVO)){
            log.error("获取 患者 失败 CommonCreateWorkOrderMqMsg:{} throwAble:{}", msg,throwAble);
            if (Boolean.TRUE.equals(throwAble)) throw new BusinessException("获取患者信息失败");
        }
        healthExtraInfo.setUcPatientId(patientVO.getUcUserId());
        healthExtraInfo.setPatientId(patientVO.getId());
        healthExtraInfo.setUcPatientName(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
        healthExtraInfo.setIcon(patientVO.getHeadUrl()!=null?patientVO.getHeadUrl(): StringUtils.EMPTY);
        return patientVO;
    }


    /**
     * 填充拓展字段信息(医生信息)
     * 注意不是所有工单创建都能调/需要用这个方法！！需要根据实际情况决定扩展字段 的数据填充
     */
    protected DoctorVO fillDoctorInfoExtraInfo(CommonCreateWorkOrderMqMsg msg, HealthExtraInfo healthExtraInfo,Boolean throwAble) {
        if (Objects.isNull(msg.getUcDoctorId()) && Objects.isNull(msg.getDoctorId())) {
            log.error("fillDoctorInfoExtraInfo 获取 医生 id 或者 ucID 失败 CommonCreateWorkOrderMqMsg:{}", msg);
            if (Boolean.TRUE.equals(throwAble)) throw new BusinessException("获取医生信息失败");
        }
        DoctorVO doctorVO;
        // 如果ucId 存在则优先通过ucId 获取
        if (Objects.nonNull(msg.getUcDoctorId())) {
            doctorVO = workOrderEventParent.getDoctorInfoByUcIdV2(msg.getUcDoctorId());
        } else {
            // 通过id 获取
            doctorVO = workOrderEventParent.getDoctorInfoByIdV2(msg.getDoctorId());
        }
        if (Objects.isNull(doctorVO)){
            log.error("获取 医生 失败 CommonCreateWorkOrderMqMsg:{}", msg);
            if (Boolean.TRUE.equals(throwAble)) throw new BusinessException("获取医生信息失败");
        }
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        return doctorVO;
    }

    /**
     * 填充拓展字段信息(BD信息)
     * 注意不是所有工单创建都能调/需要用这个方法！！需要根据实际情况决定扩展字段 的数据填充
     */
    protected BsUserInfoVO fillBDInfoExtraInfo(CommonCreateWorkOrderMqMsg msg, HealthExtraInfo healthExtraInfo, Boolean throwAble) {
        BsUserInfoVO bsUserInfoVO;
        if (Objects.isNull(msg.getUcDoctorId()) && Objects.isNull(msg.getDoctorId())) {
            log.error("fillBDInfoExtraInfo 获取 医生 id 或者 ucID 失败 CommonCreateWorkOrderMqMsg:{}", msg);
            if (Boolean.TRUE.equals(throwAble)) {
                throw new BusinessException("获取医生信息失败");
            }
            return null;
        }
        // 如果ucId 存在则优先通过ucId 获取
        if (Objects.nonNull(msg.getUcDoctorId())) {
            bsUserInfoVO = workOrderEventParent.getBdUserInfoByDoctorUcIdV2(msg.getUcDoctorId());
        } else {
            // 通过id 获取
            bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorIdV2(msg.getDoctorId());
        }
        if (Objects.isNull(bsUserInfoVO)){
            log.error("获取 BD 失败 CommonCreateWorkOrderMqMsg:{}", msg);
            if (Boolean.TRUE.equals(throwAble)) {
                throw new BusinessException("获取BD信息失败");
            }
            return null;
        }
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        healthExtraInfo.setErpSn(bsUserInfoVO.getErpId());
        return bsUserInfoVO;
    }

    /**
     * 填充拓展字段信息(群组信息)
     * 注意不是所有工单创建都能调/需要用这个方法！！需要根据实际情况决定扩展字段 的数据填充
     * 注意:HealthExtraInfo 需要存在医患信息！
     */
    protected PatientGroupChatIdDTO fillImInfoExtraInfo(CommonCreateWorkOrderMqMsg msg, HealthExtraInfo healthExtraInfo,Boolean throwAble) {
        if (Objects.isNull(healthExtraInfo.getUcDoctorId()) || Objects.isNull(healthExtraInfo.getUcPatientId())) {
            log.error("fillImInfoExtraInfo 获取 医生ucID 或者  失败 healthExtraInfo:{}", healthExtraInfo);
            if (Boolean.TRUE.equals(throwAble)) throw new BusinessException("获取医生或患者ucId失败");
        }
        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfoV2(msg.getUcPatientId(), msg.getUcDoctorId());
        if (Objects.isNull(dto)) {
            log.error("fillImInfoExtraInfo 获取 群组信息失败  失败 healthExtraInfo:{}", healthExtraInfo);
            if (Boolean.TRUE.equals(throwAble)) throw new BusinessException("获取群组信息失败");
        }
        healthExtraInfo.setDoctorPatientGroupId(dto.getGroupId());
        healthExtraInfo.setAssistantPatientGroupId(dto.getPrivateGroupId());
        return dto;
    }

    /**
     * 填充提醒人(患者)
     * @param healthExtraInfo
     * @param patientVO
     */
    protected void fillReminder(HealthExtraInfo healthExtraInfo ,PatientVO patientVO){
        healthExtraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
        healthExtraInfo.setReminder(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
    }

    /**
     * 填充提醒人(医生)
     * @param healthExtraInfo
     * @param doctorVO
     */
    protected void fillDoctorReminder(HealthExtraInfo healthExtraInfo ,DoctorVO doctorVO){
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
        healthExtraInfo.setReminder(doctorVO.getName() == null ? "" : doctorVO.getName());
    }

    /**
     * 用于 IM 消息失效工单 的缓存
     *
     * @param ucPatientId  患者ucID
     * @param ucDoctorId   医生ucID
     * @param businessType 工单的业务类型
     */
    protected void cacheImCommonWorkOrder(Long ucPatientId, Long ucDoctorId, Integer businessType,Integer expireDay) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            log.warn("cacheTcccCommonWorkOrder ucPatientId or ucDoctorId is null！");
            return;
        }
        String redisKey = RedisKeyGenerator.genIMCommonWorkOrderPool(ucPatientId, ucDoctorId);
        redisTemplate.opsForSet().add(redisKey, String.valueOf(businessType));
        redisTemplate.expire(redisKey, expireDay, TimeUnit.DAYS);
        log.info("add cacheImCommonWorkOrder success redisKey:{}", redisKey);
    }

    /**
     * 目前仅用于私聊工单完成逻辑
     * 工单生成后相关数据缓存，用于IM消息撤回
     */
    protected void cacheImRevocationCommonWorkOrder(String assistantPatientGroupId,
                                          Long ucPatientId,
                                          Long ucDoctorId,
                                          Integer businessType,
                                          Integer expireDay) {
        if (Objects.isNull(assistantPatientGroupId)||Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            log.warn("cacheImRevocationCommonWorkOrder ucPatientId or ucDoctorId is null！");
            return;
        }
        CommonImEventMqMsg mqMsg = new CommonImEventMqMsg();
        mqMsg.setGroupId(assistantPatientGroupId);
        mqMsg.setBusinessType(businessType);
        mqMsg.setUcDoctorId(ucDoctorId);
        mqMsg.setUcPatientId(ucPatientId);
        mqMsg.setWorkOrderCreatTime(new Date());
        String redisKey = RedisKeyGenerator.genIMRevocationCommonWorkOrderPool(assistantPatientGroupId);
        redisTemplate.opsForValue().set(redisKey, JSONObject.toJSONString(mqMsg));
        redisTemplate.expire(redisKey, expireDay, TimeUnit.DAYS);
        log.info("add cacheImRevocationCommonWorkOrder success redisKey:{}", redisKey);
    }

    protected void cacheImCommonWorkOrder(Long ucPatientId, Long ucDoctorId, Integer businessType) {
        cacheImCommonWorkOrder(ucPatientId,ucDoctorId,businessType,30);
    }

    /**
     * 用于 虚拟电话失效工单 的缓存
     *
     * @param ucPatientId  患者ucID
     * @param businessType 工单的业务类型
     */
    protected void cacheTcccCommonWorkOrder(Long ucPatientId, Integer businessType,Integer expireDay) {
        if (Objects.isNull(ucPatientId)) {
            log.warn("cacheTcccCommonWorkOrder ucPatientId is null！");
            return;
        }
        String redisKey = RedisKeyGenerator.genTcccommonWorkOrderPool(ucPatientId);
        redisTemplate.opsForSet().add(redisKey, String.valueOf(businessType));
        redisTemplate.expire(redisKey, expireDay, TimeUnit.DAYS);
        log.info("add cacheTcccCommonWorkOrder success redisKey:{}", redisKey);
    }

    protected void cacheTcccCommonWorkOrder(Long ucPatientId, Integer businessType) {
        cacheTcccCommonWorkOrder(ucPatientId,businessType,30);
    }

}
