package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.bo.SmsRestrictionsBO;
import com.drstrong.health.assistant.constants.RedisConstant;
import com.drstrong.health.assistant.entity.SmsInfo;
import com.drstrong.health.assistant.enums.SmsSendStatusEnum;
import com.drstrong.health.assistant.enums.SmsStatusEnum;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.SmsInfoListRequest;
import com.drstrong.health.assistant.model.request.SmsInfoPageRequest;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientTwoTemplateReq;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.assistant.service.SendSmsService;
import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import com.drstrong.health.assistant.strategy.smsTemplate.SmsTemplateContext;
import com.drstrong.health.assistant.strategy.smsTemplate.impl.SmsTemplateUtil;
import com.drstrong.health.assistant.util.CommonUtil;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.CureSmsTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.gray.common.context.StrongGrayRequestContextHolder;
import com.drstrong.health.gray.common.properties.StrongGrayCoreProperties;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.mq.ThirdPartyMappingMqMsg;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.message.model.sms.response.SendSmsResponse;
import com.drstrong.health.message.remote.api.sms.SmsSendApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Author: zsy
 * @Date: 2024/10/9 15:41
 */
@Service
@Slf4j
public class SendSmsServiceImpl implements SendSmsService {

    @Resource
    private UcUserFacade ucUserFacade;
    @Resource
    private ISmsInfoService smsInfoService;
    @Resource(name = "genericRedisTemplate")
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private SmsTemplateContext smsTemplateContext;
    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;
    @Resource
    private DoctorFacade doctorFacade;
    @Resource
    private PatientFacade patientFacade;
    @Resource
    private SmsSendApi smsSendApi;
    @Resource
    private CureFeignPlus cureFeignPlus;

    @Value("${send.sms.restrictions:[{\"startTime\":\"00:00:00\",\"endTime\":\"23:59:59\",\"maximum\":1,\"role\":1},{\"startTime\":\"00:00:00\",\"endTime\":\"23:59:59\",\"maximum\":1,\"role\":2}]}")
    private String smsRestrictionsJsonArrayStr;
    @Value("${sms.mid.length:10}")
    private Integer SMS_MID_LENGTH;

    // 这里的key需要和sms服务保持一致
    private static final String SMS_MSG_ID_key = "sms|mag_id_";


    @Override
    @Transactional(rollbackFor = Exception.class)
    public SmsResultVO sendSms(SendSmsRequest sendSmsRequest) {
        // 加锁控制并发 防止同一时间段多个健管同时给一个用户发送短信
        String key = RedisConstant.getDoctorAssistantSendSms(sendSmsRequest.getReceivePersonId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "sendSms", 60, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前存在多名健管同时给该用户发送短信，请稍后再试, redisKey={}", key);
            throw new BusinessException("当前存在多名健管同时给该用户发送短信，请稍后再试");
        }
        try {
            UserVO userVo = ucUserFacade.getUserPhoneById(sendSmsRequest.getReceivePersonId()).getData();
            Assert.isTrue(userVo != null, () -> new BusinessException("未查询到接收人的用户信息"));
            Assert.isTrue(StringUtils.isNotBlank(userVo.getPhone()), () -> new BusinessException("未查询到接收人的手机号，短信无法发送"));
            // 校验短信发送上限
            SmsResultVO resultJson = checkSmsRestrictions(sendSmsRequest.getReceivePersonId(), sendSmsRequest.getReceivePersonRole());
            if (Objects.nonNull(resultJson)) {
                log.info("短信发送已到达上线，ucUserId:{},role:{}", sendSmsRequest.getReceivePersonId(), sendSmsRequest.getReceivePersonRole());
                return resultJson;
            }
            // 初始化短信链接唯一码
            initMid(sendSmsRequest);
            // 获取短信变量
            String[] templateParas = getTemplateParas(sendSmsRequest);
            // 保存发送记录
            SmsInfo smsInfo = saveSendSmsInfo(sendSmsRequest, templateParas, userVo.getPhone());
            // 发送短信
            Result<SendSmsResponse> sendSmsResponseResult = smsSendApi.sendSms(convertApiReq(userVo.getPhone(), sendSmsRequest.getTemplateId(), templateParas, StrUtil.EMPTY));
            log.info("短信发送结果:{}", JSONObject.toJSONString(sendSmsResponseResult));
            if (!Objects.equals(sendSmsResponseResult.getCode(), "0")) {
                throw new BusinessException(String.format("短信发送失败，原因：%s", sendSmsResponseResult.getMsg()));
            }
            // 保存发送smsId
            saveSendSmsInfo(smsInfo, sendSmsResponseResult.getData());
            // 缓存msgId，回调时要用到
            String smsMsgId = sendSmsResponseResult.getData().getSmsMsgId();
            redisTemplate.opsForValue().set(SMS_MSG_ID_key + smsMsgId, smsMsgId, 1, TimeUnit.DAYS);
            SmsResultVO smsResultVO = new SmsResultVO(SmsSendStatusEnum.SUCCESS.getCode());
            smsResultVO.setSmsMsgId(smsMsgId);
            return smsResultVO;
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                redisTemplate.delete(key);
            }
        }
    }

    @Override
    public SmsResultVO checkSendSms(Long ucUserId, Integer role) {
        List<SmsRestrictionsBO> smsRestrictionsBoS = JSONArray.parseArray(smsRestrictionsJsonArrayStr, SmsRestrictionsBO.class);
        LocalTime nowTime = LocalTime.now();
        LocalDate nowDate = LocalDate.now();
        // 查询当前时间段内可发送短信数量
        SmsRestrictionsBO smsRestrictionsBO = smsRestrictionsBoS.stream().filter(i -> i.getRole().equals(role) && i.getStartTime().isBefore(nowTime) && i.getEndTime().isAfter(nowTime)).findFirst().orElse(null);
        if (Objects.isNull(smsRestrictionsBO)) {
            return new SmsResultVO(SmsSendStatusEnum.FAIL.getCode(), "未配置该时间段可发送短信!");
        }
        // 查询当前时间段已发送短信数量
        LocalDateTime startTime = nowDate.atTime(smsRestrictionsBO.getStartTime());
        LocalDateTime endTime = nowDate.atTime(smsRestrictionsBO.getEndTime());
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class)
                .ge(Objects.nonNull(startTime), SmsInfo::getSendTime, startTime)
                .le(Objects.nonNull(endTime), SmsInfo::getSendTime, endTime)
                .eq(Objects.nonNull(ucUserId), SmsInfo::getReceivePersonId, ucUserId)
                // 系统发送的不计算限制
                .ne(SmsInfo::getSendPersonRole,AccountTypeEnum.SYSTEM.getValue())
                .eq(SmsInfo::getSendStatus, SmsStatusEnum.SUCCESS.getCode());
        int currentSendCount = smsInfoService.count(query);
        String startTimeStr = DateUtil.localTimeConvertToStr(smsRestrictionsBO.getStartTime());
        String endTimeStr = DateUtil.localTimeConvertToStr(smsRestrictionsBO.getEndTime());
        if (currentSendCount >= smsRestrictionsBO.getMaximum()) {
            return new SmsResultVO(SmsSendStatusEnum.FAIL.getCode(), startTimeStr + "至" + endTimeStr + "该时间段已到达短信发送上限!");
        }
        return new SmsResultVO(SmsSendStatusEnum.SUCCESS.getCode());
    }

    @Override
    public Boolean checkSmsRead(String smsId) {
        if (StrUtil.isEmpty(smsId)) {
            return Boolean.FALSE;
        }
        SmsInfo smsInfo = smsInfoService.getOne(new LambdaQueryWrapper<SmsInfo>().eq(SmsInfo::getSmsId, smsId)
                .eq(SmsInfo::getSendStatus, SmsStatusEnum.SUCCESS.getCode())
                .eq(SmsInfo::getCallbackStatus, SmsStatusEnum.SUCCESS.getCode())
                .eq(SmsInfo::getDeleteFlag, DelFlagEnum.NO.getValue()));
        return Objects.nonNull(smsInfo) ? ObjectUtil.equals(smsInfo.getReadStatus(), SmsStatusEnum.SUCCESS.getCode()) : Boolean.FALSE;
    }

    @Override
    public SmsResultVO cureSendSms(Long reserveId, Long workOrderId) {
        // 更新预约单短信状态
        cureFeignPlus.updateSendSmsStatus(reserveId, CureSmsTypeEnum.HAS_BEEN_SENT.getCode());
        SendSmsRequest sendSmsRequest = this.buildSendSmsRequest(reserveId, workOrderId);
        return sendSms(sendSmsRequest);
    }

    @Override
    public List<SmsInfoResponse> smsList(SmsInfoListRequest request) {

        LambdaQueryWrapper<SmsInfo> wrapper = Wrappers.lambdaQuery();
        // 发送人 ucId
        if (request.getSendPersonId() != null) {
            wrapper.eq(SmsInfo::getSendPersonId, request.getSendPersonId());
        }
        // 医生 ucId
        if (request.getUcDoctorId() != null) {
            wrapper.eq(SmsInfo::getDoctorUcId, request.getUcDoctorId());
        }
        // 患者 ucId
        if (request.getUcPatientId() != null) {
            wrapper.eq(SmsInfo::getPatientUcId, request.getUcPatientId());
        }
        // 发送状态
        if (request.getSendStatus() != null) {
            wrapper.eq(SmsInfo::getSendStatus, request.getSendStatus());
        }
        // 开始时间
        if (request.getStartTime() != null) {
            wrapper.ge(SmsInfo::getSendTime, request.getStartTime());
        }
        // 结束时间
        if (request.getEndTime() != null) {
            wrapper.le(SmsInfo::getSendTime, request.getEndTime());
        }
        // 未删除
        wrapper.eq(SmsInfo::getDeleteFlag, 0);
        // 时间倒序
        wrapper.orderByDesc(SmsInfo::getSendTime);
        if (Objects.nonNull(request.getLimitNum()) && request.getLimitNum() > 0) {
            wrapper.last("limit " + request.getLimitNum());
        }
        // 查询
        List<SmsInfo> list = smsInfoService.list(wrapper);
        return BeanUtil.copyToList(list, SmsInfoResponse.class);
    }

    private SendSmsRequest buildSendSmsRequest(Long reserveId, Long workOrderId) {
        CureReserveInfoResponse cureReserveOrder = cureFeignPlus.baseDetail(reserveId);
        if (Objects.isNull(cureReserveOrder)) {
            throw new BusinessException("预约单不存在！");
        }
        SendSmsRequest sendSmsRequest = new SendSmsRequest();
        sendSmsRequest.setSendType(AccountTypeEnum.PATIENT.getValue());
        sendSmsRequest.setSendTypeSnapshot("通用-提醒类");
        sendSmsRequest.setWorkOrderId(workOrderId);
        sendSmsRequest.setTemplateId(SmsTemplateEnum.PATIENT_THREE.getTemplateId());
        sendSmsRequest.setTemplateName(SmsTemplateEnum.PATIENT_THREE.getTemplateContent());
        sendSmsRequest.setReceivePersonId(cureReserveOrder.getUcPatientId());
        sendSmsRequest.setReceivePersonRole(AccountTypeEnum.PATIENT.getValue());
        sendSmsRequest.setDoctorUcId(cureReserveOrder.getUcDoctorId());
        sendSmsRequest.setPatientUcId(cureReserveOrder.getUcPatientId());
        PatientTwoTemplateReq templateReq = new PatientTwoTemplateReq();
        templateReq.setDoctorUcId(cureReserveOrder.getUcDoctorId());
        templateReq.setHospitalId(cureReserveOrder.getHospitalId());
        JSONObject jsonObject = (JSONObject) JSON.toJSON(templateReq);
        sendSmsRequest.setTemplateParas(jsonObject);
        return sendSmsRequest;
    }

    private String[] getTemplateParas(SendSmsRequest sendSmsRequest) {
        SmsTemplateEnum smsTemplateEnum = SmsTemplateEnum.getSmsTemplateByTemplateId(sendSmsRequest.getTemplateId());
        if (smsTemplateEnum == null) {
            return null;
        }
//        LambdaQueryWrapper<SmsTemplateContentEntity> queryWrapper = Wrappers.<SmsTemplateContentEntity>lambdaQuery()
//                .eq(SmsTemplateContentEntity::getTemplateId, smsTemplateEnum.getTemplateId()).last("limit 1");
//        SmsTemplateContentEntity smsTemplateContent = smsTemplateContentService.getOne(queryWrapper);
        sendSmsRequest.setTemplateName(smsTemplateEnum.getTemplateContent());
        ISmsTemplateStrategy strategy = smsTemplateContext.getStrategy(smsTemplateEnum.getEventId());
        if (strategy == null) {
            return null;
        }
        return strategy.getTemplateParas(sendSmsRequest.getTemplateParas());
    }

    private void initMid(SendSmsRequest sendSmsRequest) {
        // 生成短信链接唯一码
        String mid = CommonUtil.getStringNumRandom(SMS_MID_LENGTH);
        sendSmsRequest.setMid(mid);
        JSONObject templateParas = sendSmsRequest.getTemplateParas();
        templateParas.put("mid", mid);
        sendSmsRequest.setTemplateParas(templateParas);
    }

    public SmsInfo saveSendSmsInfo(SendSmsRequest sendSmsRequest, String[] datas, String phone) {
        SmsInfo smsInfo = new SmsInfo();
        if (Objects.nonNull(sendSmsRequest.getSendPersonId())) {
            smsInfo.setSendPersonId(sendSmsRequest.getSendPersonId());
            smsInfo.setSendPerson(sendSmsRequest.getSendPerson());
            smsInfo.setSendPersonRole(sendSmsRequest.getSendPersonRole());
        } else {
            DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByUcUserId(UserUtil.getUserId());
            smsInfo.setSendPersonId(UserUtil.getUserId());
            smsInfo.setSendPerson(daDoctorAssistantVO.getRealName());
            smsInfo.setSendPersonRole(UserUtil.getRole());
        }
        Integer personRole = sendSmsRequest.getReceivePersonRole();
        if (AccountTypeEnum.DOCTOR.getValue().equals(personRole)) {
            DoctorVO data = doctorFacade.selectByUcUserId(sendSmsRequest.getReceivePersonId()).getData();
            smsInfo.setReceivePerson(StringUtils.isBlank(data.getName()) ? String.valueOf(sendSmsRequest.getReceivePersonId()) : data.getName());
        } else if (AccountTypeEnum.PATIENT.getValue().equals(personRole)) {
            PatientVO data = patientFacade.selectByUcUserId(sendSmsRequest.getReceivePersonId()).getData();
            smsInfo.setReceivePerson(StringUtils.isBlank(data.getName()) ? String.valueOf(sendSmsRequest.getReceivePersonId()) : data.getRealName());
        }
        smsInfo.setReceivePersonId(sendSmsRequest.getReceivePersonId());
        smsInfo.setReceivePersonRole(sendSmsRequest.getReceivePersonRole());
        smsInfo.setTemplateId(sendSmsRequest.getTemplateId());
        smsInfo.setSmsInfo(SmsTemplateUtil.replacePlaceholders(sendSmsRequest.getTemplateName(), datas));
        smsInfo.setDoctorUcId(sendSmsRequest.getDoctorUcId());
        smsInfo.setPatientUcId(sendSmsRequest.getPatientUcId());
        smsInfo.setSendTime(new Date());
        smsInfo.setSendTypeSnapshot(sendSmsRequest.getSendTypeSnapshot());
        smsInfo.setMainRelatedWorkOrder(sendSmsRequest.getWorkOrderId());
        if (sendSmsRequest.getWorkOrderId() != null) {
            JSONArray jsonArray = new JSONArray();
            jsonArray.add(sendSmsRequest.getWorkOrderId());
            smsInfo.setRelatedWorkOrder(jsonArray.toJSONString());
        } else {
            smsInfo.setRelatedWorkOrder("[]");
        }
        smsInfo.setSendStatus(SmsStatusEnum.SUCCESS.getCode());
        smsInfo.setCreatedBy(smsInfo.getSendPersonId());
        smsInfo.setChangedBy(smsInfo.getSendPersonId());
        smsInfo.setReceivePhone(phone);
        smsInfo.setMid(sendSmsRequest.getMid());
        smsInfoService.save(smsInfo);
        return smsInfo;
    }

    /**
     * 发送后保存短信id和状态
     *
     * @param smsInfo
     * @return
     */
    public void saveSendSmsInfo(SmsInfo smsInfo, SendSmsResponse sendSmsResponse) {
        smsInfo.setSmsId(sendSmsResponse.getSmsMsgId());
        smsInfoService.updateById(smsInfo);
    }

    private SmsResultVO checkSmsRestrictions(Long ucUserId, Integer role) {
        SmsResultVO smsResultVO = this.checkSendSms(ucUserId, role);
        if (smsResultVO.getCode().equals(0)) {
            return null;
        }
        return smsResultVO;
    }

    private com.drstrong.health.message.model.sms.request.SendSmsRequest convertApiReq(String phone, String templateId, String[] datas, String extend) {
        com.drstrong.health.message.model.sms.request.SendSmsRequest request = new com.drstrong.health.message.model.sms.request.SendSmsRequest();
        SmsTemplateEnum smsTemplateEnum = SmsTemplateEnum.getSmsTemplateByTemplateId(templateId);
        request.setPhone(phone);
        request.setTemplateId(smsTemplateEnum.getSmsTemplateId());
        request.setDatas(datas);
        request.setExtend(extend);
        return request;
    }

}
