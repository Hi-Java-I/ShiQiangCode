package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.SmsInfoDao;
import com.drstrong.health.assistant.entity.SmsInfo;
import com.drstrong.health.assistant.enums.SmsResponseStatusEnum;
import com.drstrong.health.assistant.enums.SmsStatusEnum;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.feign.pro.EventTraceFeignPlus;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import com.drstrong.health.assistant.strategy.smsTemplate.SmsTemplateContext;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.SmsMsgReadMqMsg;
import com.drstrong.health.common.vo.sms.SmsInfoVO;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.SmsRecordContent;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 短信信息service 实现类
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:42 2024/10/10
 * @Description：短信信息service 实现类
 * @Modified By：
 */
@Service
@Slf4j
public class SmsInfoServiceImpl extends ServiceImpl<SmsInfoDao, SmsInfo> implements ISmsInfoService {

    @Resource
    private SmsInfoDao smsInfoDao;

    @Resource
    private EventTraceFeignPlus eventTraceFeignPlus;

    @Resource
    private SmsTemplateContext smsTemplateContext;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${doctor.assistant.sms.read.topic}")
    private String smsReadTopic;

    @Value("${doctor.assistant.sms.read.tag}")
    private String smsReadTag;

    @Override
    public PageResult<SmsInfoResponse> getSmsInfoPage(SmsInfoPageRequest request) {
        Page<SmsInfo> page = new Page<>(request.getPageNo(), request.getPageSize());
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class)
                .ge(Objects.nonNull(request.getSendStartTime()), SmsInfo::getSendTime, Optional.ofNullable(request.getSendStartTime()).map(item -> DateUtil.beginOfDay(item).toJdkDate()).orElse(null))
                .le(Objects.nonNull(request.getSendEndTime()), SmsInfo::getSendTime, Optional.ofNullable(request.getSendEndTime()).map(item -> DateUtil.endOfDay(item).toJdkDate()).orElse(null))
                .eq(Objects.nonNull(request.getPatientUcId()) && Objects.isNull(request.getDoctorUcId()), SmsInfo::getReceivePersonId, request.getPatientUcId())
                .eq(Objects.nonNull(request.getDoctorUcId()) && Objects.isNull(request.getPatientUcId()), SmsInfo::getReceivePersonId, request.getDoctorUcId())
                .and(Objects.nonNull(request.getDoctorUcId()) && Objects.nonNull(request.getPatientUcId()), queryWrapper -> queryWrapper.eq(SmsInfo::getReceivePersonId, request.getDoctorUcId()).or().eq(SmsInfo::getReceivePersonId, request.getPatientUcId()))
                .eq(Objects.nonNull(request.getWorkOrderId()), SmsInfo::getMainRelatedWorkOrder, request.getWorkOrderId())
                .eq(Objects.nonNull(request.getReceivePersonRole()) && Objects.isNull(request.getSendPersonRole()), SmsInfo::getReceivePersonRole, request.getReceivePersonRole())
                .eq(StrUtil.isNotEmpty(request.getReceivePersonName()) && Objects.isNull(request.getSendPersonName()), SmsInfo::getReceivePerson, request.getReceivePersonName())
                .eq(Objects.nonNull(request.getSendPersonRole()) && Objects.isNull(request.getReceivePersonRole()), SmsInfo::getSendPersonRole, request.getSendPersonRole())
                .eq(StrUtil.isNotEmpty(request.getSendPersonName()) && Objects.isNull(request.getReceivePersonName()), SmsInfo::getSendPerson, request.getSendPersonName())
                .and(Objects.nonNull(request.getReceivePersonRole()) && Objects.nonNull(request.getSendPersonRole()), queryWrapper -> queryWrapper.eq(SmsInfo::getReceivePersonRole, request.getReceivePersonRole()).or().eq(SmsInfo::getSendPersonRole, request.getSendPersonRole()))
                .and(StrUtil.isNotEmpty(request.getSendPersonName()) && StrUtil.isNotEmpty(request.getReceivePersonName()), queryWrapper -> queryWrapper.eq(SmsInfo::getSendPerson, request.getSendPersonName()).or().eq(SmsInfo::getReceivePerson, request.getReceivePersonName()))
                .likeRight(StrUtil.isNotEmpty(request.getSendType()), SmsInfo::getSendTypeSnapshot, request.getSendType())
                .eq(Objects.nonNull(request.getSendStatus()), SmsInfo::getSendStatus, request.getSendStatus())
                .eq(Objects.nonNull(request.getReadStatus()), SmsInfo::getReadStatus, request.getReadStatus())
                .orderByDesc(SmsInfo::getId);
        smsInfoDao.selectPage(page, query);
        /*对短信触达状态处理 begin*/
        Map<Long, Integer> statusMap = this.getSmsReachTrace(page.getRecords());
        List<SmsInfoResponse> smsInfoResponses = convertResponse(page.getRecords());
        this.dealReachStatusAndDesensitization(smsInfoResponses, statusMap);
        /*对短信触达状态处理 end*/
        return new PageResult<>(smsInfoResponses, (int)page.getTotal(), (int)page.getSize(), (int)page.getCurrent());
    }

    @Override
    public void callBackSmsInfo(SmsInfoCallBackRequest request) {
        log.info("短信回调信息：{}", JSONObject.toJSONString(request));
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class).eq(SmsInfo::getSmsId, request.getSmsMsgId());
        SmsInfo smsInfo = smsInfoDao.selectOne(query);
        Optional.ofNullable(smsInfo).orElseThrow(() -> new BusinessException("短信记录不存在"));
        if (SmsResponseStatusEnum.isSuccess(request.getStatus())) {
            smsInfo.setSendStatus(SmsStatusEnum.SUCCESS.getCode());
            smsInfo.setCallbackStatus(request.getStatus());
        }else {
            smsInfo.setSendStatus(SmsStatusEnum.FAIL.getCode());
            smsInfo.setCallbackStatus(request.getStatus());
        }
        smsInfoDao.updateById(smsInfo);
    }

    @Override
    public List<SmsInfoResponse> getSmsInfo(SmsInfoRequest request) {
        Assert.notNull(request,"参数不能为空");
        Assert.notNull(request.getStartTime(),"时间范围不能为空");
        Assert.notNull(request.getEndTime(),"时间范围不能为空");
        Assert.notNull(request.getSendPersonId(),"发送人不能为空");
        log.info("查询短信发送时间范围查询入参 param={}", JSON.toJSONString(request));
        //过滤null值
        List<Long> receiveIds = request.getReceivePersonIds().stream().filter(Objects::nonNull).collect(Collectors.toList());
        request.setReceivePersonIds(receiveIds);
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class).eq(SmsInfo::getSendPersonId, request.getSendPersonId())
                        .between(SmsInfo::getSendTime,request.getStartTime(),request.getEndTime());
        query.in(CollectionUtil.isNotEmpty(request.getReceivePersonIds()),SmsInfo::getReceivePersonId,request.getReceivePersonIds());
        return this.convertResponse(smsInfoDao.selectList(query));
    }

    @Override
    public List<SmsInfoResponse> getSmsInfoApi(Long sendPersonId, Integer sendPersonRole, Long ucDoctorId, Long ucPatientId, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("查询短信记录入参, sendPersonId:{}, sendPersonRole:{}, ucDoctorId:{}, ucPatientId:{}, startTime:{}, endTime:{}", sendPersonId, sendPersonRole, ucDoctorId, ucPatientId, startTime, endTime);
        SmsInfoRequest request = new SmsInfoRequest();
        request.setSendPersonId(sendPersonId);
        request.setStartTime(new DateTime(startTime));
        request.setEndTime(new DateTime(endTime));
        request.setReceivePersonIds(Arrays.asList(ucDoctorId,ucPatientId));
        List<SmsInfoResponse> smsInfoResponses = this.getSmsInfo(request);
        log.info("查询短信记录getSmsInfoApi smsInfoResponses={}", JSON.toJSONString(smsInfoResponses));
        if (CollectionUtil.isNotEmpty(smsInfoResponses)) {
            smsInfoResponses = smsInfoResponses.stream()
                    .filter(smsInfoResponse -> Objects.equals(sendPersonRole, smsInfoResponse.getSendPersonRole())) // 筛选操作人角色
                    .collect(Collectors.toList());
            return smsInfoResponses;
        }
        return Collections.emptyList();
    }

    @Override
    public void smsReach(String uniqueCode) {
        Assert.notNull(uniqueCode, "短信唯一标识不能为空");
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class).eq(SmsInfo::getMid, uniqueCode);
        SmsInfo smsInfo = smsInfoDao.selectOne(query);
        Assert.notNull(smsInfo, "未查询到该短信发送信息");
        if (Objects.equals(smsInfo.getReadStatus(), SmsStatusEnum.SUCCESS.getCode())) {
            //防止重复触达导致数据不准确,记录日志
            log.info("短信uniqueCode={}已经触达过,无需再次触达", uniqueCode);
            return;
        }
        smsInfo.setReadStatus(SmsStatusEnum.SUCCESS.getCode());
        // 短信已读，默认发送成功了
        smsInfo.setSendStatus(SmsStatusEnum.SUCCESS.getCode());
        smsInfo.setCallbackStatus(SmsResponseStatusEnum.DELIVRD.getCode());
        smsInfo.setReadTime(new Date());
        smsInfoDao.updateById(smsInfo);
        //发送已读MQ
        mqMessageHandler.sendMsg(smsReadTopic, smsReadTag, SmsMsgReadMqMsg.builder().smsId(smsInfo.getSmsId()).build());
    }

    @Override
    public List<SmsInfoResponse> listByIds(SmsInfoSimpleRequest request) {
        Assert.notNull(request,"请求对象不能为空");
        Assert.notEmpty(request.getIds(),"短信id集合不能为空");
        List<SmsInfo> smsInfos = smsInfoDao.selectBatchIds(request.getIds());
        //查询埋点痕迹,观察短信触达状态
        Map<Long, Integer> statusMap = getSmsReachTrace(smsInfos);
        List<SmsInfoResponse> result = convertResponse(smsInfos);
        this.dealReachStatusAndDesensitization(result, statusMap);
        return result;
    }

    /**
     * 处理短信触达以及对短信链接进行脱敏
     * @param result
     * @param statusMap
     */
    private void dealReachStatusAndDesensitization(List<SmsInfoResponse> result, Map<Long, Integer> statusMap) {
        result.forEach(item->{
            item.setReachStatusDesc(Objects.isNull(statusMap.get(item.getId()))?"--":Objects.equals(statusMap.get(item.getId()),
                    SmsStatusEnum.SUCCESS.getCode())?"已触达":"未触达");
            ISmsTemplateStrategy strategy = smsTemplateContext.getStrategy(SmsTemplateEnum.getSmsTemplateByTemplateId(item.getTemplateId()).getEventId());
            if (Objects.nonNull(strategy)) {
                item.setSmsInfo(strategy.desensitizationSmsInfo(item.getSmsInfo()));
            }
        });
    }

    private Map<Long, Integer> getSmsReachTrace(List<SmsInfo> smsInfos) {
        if (CollUtil.isEmpty(smsInfos)) {
            return Maps.newHashMap();
        }
        List<Long> ids = smsInfos.stream().map(SmsInfo::getId).collect(Collectors.toList());
        List<BusinessEventRecordResponse> responses = eventTraceFeignPlus.getBusinessEventRecordByCorrelationIds(ids, EventCategoryEnum.SMS_MESSAGE.getCategory());
        List<String> smsTrace = responses.stream().map(BusinessEventRecordResponse::getEventContent).collect(Collectors.toList());
        Map<Long,Integer> statusMap = new HashMap<>();
        smsTrace.forEach(item->{
            SmsRecordContent smsInfoResponse = JSON.parseObject(item, SmsRecordContent.class);
            statusMap.put(smsInfoResponse.getId(),smsInfoResponse.getReadStatus());
        });
        return statusMap;
    }

    @Override
    public List<SmsInfoResponse> getSmsInfoByDp(Long sendPersonId, Long doctorId, Long patientId, Date startTime, Date endTime, String templateId) {
        log.info("查询短信发送时间范围查询入参sendUser={},doctorId={},patientId={},startTime={},endTime={},templateId:{}",sendPersonId,doctorId,patientId,
                DateUtil.format(startTime,"yyyy-MM-dd HH:mm:ss") ,DateUtil.format(endTime,"yyyy-MM-dd HH:mm:ss"), templateId);
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class)
                .between(SmsInfo::getSendTime,startTime,endTime);
        query.eq(Objects.nonNull(sendPersonId),SmsInfo::getSendPersonId,sendPersonId);
        query.eq(Objects.nonNull(doctorId),SmsInfo::getDoctorUcId,doctorId);
        query.eq(Objects.nonNull(patientId),SmsInfo::getPatientUcId,patientId);
        query.eq(Objects.nonNull(templateId),SmsInfo::getTemplateId,templateId);
        return this.convertResponse(smsInfoDao.selectList(query));
    }


    @Override
    public List<SmsInfoResponse> getBySendAndReceive(Long sendPersonId, Long receiveId) {
        LambdaQueryWrapper<SmsInfo> query = Wrappers.lambdaQuery(SmsInfo.class)
        .eq(Objects.nonNull(sendPersonId),SmsInfo::getSendPersonId,sendPersonId)
        .eq(Objects.nonNull(receiveId),SmsInfo::getReceivePersonId,receiveId)
        .orderByDesc(SmsInfo::getId);
        return this.convertResponse(smsInfoDao.selectList(query));
    }

    @Override
    public List<SmsInfoVO> getSmsByWorkOrderAndUcUserId(SmsInspectionRequest request) {
        log.info("根据工单ID和用户中心ID查询短信记录, request:{}", JSON.toJSONString(request));
        List<SmsInfoVO> smsInfoVOS = new ArrayList<>();
        if (Objects.isNull(request) || (Objects.isNull(request.getSendPersonRole()) ||
                StrUtil.isEmpty(request.getSendPersonId()) ||
                Objects.isNull(request.getReceivePersonRole()) ||
                StrUtil.isEmpty(request.getReceiverPersonId()) ||
                Objects.isNull(request.getStartTime()) ||
                Objects.isNull(request.getEndTime()))) {
            // 对所有参数做校验，必传，防止出现全表查询的问题
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        LambdaQueryWrapper<SmsInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(request.getSendPersonRole()), SmsInfo::getSendPersonRole, request.getSendPersonRole());
        wrapper.eq(StrUtil.isNotEmpty(request.getSendPersonId()), SmsInfo::getSendPersonId, request.getSendPersonId());
        wrapper.eq(Objects.nonNull(request.getReceivePersonRole()), SmsInfo::getReceivePersonRole, request.getReceivePersonRole());
        wrapper.eq(StrUtil.isNotEmpty(request.getReceiverPersonId()), SmsInfo::getReceivePersonId, request.getReceiverPersonId());
        wrapper.gt(Objects.nonNull(request.getStartTime()), SmsInfo::getSendTime, request.getStartTime());
        wrapper.lt(Objects.nonNull(request.getEndTime()), SmsInfo::getSendTime, request.getEndTime());
        List<SmsInfo> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return smsInfoVOS;
        }
        list.forEach(smsInfo -> {
            smsInfoVOS.add(BeanUtil.copyProperties(smsInfo, SmsInfoVO.class));
        });
        return smsInfoVOS;
    }

    private List<SmsInfoResponse> convertResponse(List<SmsInfo> records) {
        return records.stream().map(item -> {
                    SmsInfoResponse smsInfoResponse = BeanUtil.copyProperties(item, SmsInfoResponse.class);
                    smsInfoResponse.setSendPersonDesc(getSendPersonRoleDesc(item.getSendPersonRole()) + "-" + item.getSendPerson());
                    smsInfoResponse.setReceivePersonDesc(getSendPersonRoleDesc(item.getSendPersonRole()) + "-" + item.getReceivePerson());
                    smsInfoResponse.setSendStatusDesc(SmsStatusEnum.SUCCESS.getCode().equals(item.getSendStatus()) ? StrUtil.EMPTY : SmsResponseStatusEnum.getDescByCode(item.getCallbackStatus()));
                    smsInfoResponse.setReadStatusDesc(SmsStatusEnum.SUCCESS.getCode().equals(item.getReadStatus()) ? "已读" : "未读");
                    return smsInfoResponse;
                }
        ).collect(Collectors.toList());
    }

    private String getSendPersonRoleDesc(Integer sendPersonRole) {
        String desc = null;
        AccountTypeEnum accountTypeEnum = AccountTypeEnum.getByValue(sendPersonRole);
        switch (accountTypeEnum) {
            case DOCTOR_ASSISTANT:
                desc = "健管";
                break;
            default:
                desc = accountTypeEnum.getDescription();
                break;
        }
        return desc;
    }
}
