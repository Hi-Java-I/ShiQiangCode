package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.form.model.response.form.FormResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.dto.doctor.ConsultationTimeChangeDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.doctor.config.CustomFormConfig;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoAddDTO;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoLogDTO;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.CustomFormFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.UserFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.service.ILogService;
import com.naiterui.ehp.bs.doctor.utils.SurveyUtils;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyCommonVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zws
 * 操作日志
 */
@Service
@Slf4j
public class LogServiceImpl implements ILogService {

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private CustomFormFeignPlus customFormFeignPlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @Override
    public void pushSurveyPlanSendLog(SurveySend surveySend, SurveyCommonVO surveyCommonVO) {
        log.info("随访量表日志参数:{}", surveySend);
        String operation = String.format(HealthLogConstant.ACTION_PUSH + "了" + HealthLogConstant.CONTENT_SURVEY, surveySend.getSurveyName());

        //量表快照
        // 添加类型
        surveyCommonVO.setBusinessType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
        log.info("量表快照:{}", surveyCommonVO);

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(surveySend.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.SURVEY.getLogType())
                .operation(operation)
                .operationType(HealthArchivesActionTypeEnum.PUSH.getActionType())
                .content(SurveyUtils.surveySendAnsweredUrl(surveySend.getId(), surveySend.getSurveyId(), surveySend.getSurveyUrl()))
                .snapshot(JSON.toJSONString(surveyCommonVO))
                .build();

        String upLoadName = null;
        Long upLoadId = Optional.ofNullable(surveyCommonVO.getSendPersonId())
                .orElse(surveySend.getUpLoadId());
        Integer upLoadType = Optional.ofNullable(surveyCommonVO.getSendPersonType())
                .orElse(surveySend.getUpLoadType());
        if (Objects.nonNull(upLoadId)) {
            SimpleUcUserVO simpleUcUserVo;
            if (AccountTypeEnum.isAssistant(upLoadType)) {
                BusinessUserIdDTO businessUserIdDTO = BusinessUserIdDTO.builder()
                        .patientId(surveySend.getPatientId())
                        .doctorId(surveySend.getDoctorId())
                        .businessId(upLoadId).build();
                upLoadId = Optional.ofNullable(ucUserFacade.businessId2ucId(businessUserIdDTO))
                        .map(Result::getData)
                        .map(UcUserIdVO::getUcBusinessId)
                        .orElse(upLoadId);
                log.info("销售推送量表，查询ucUpLoadId:{},upLoadId:{}", upLoadId, surveySend.getUpLoadId());
            }
            Result<SimpleUcUserVO> ucUserInfoById = ucUserFacade.getUcUserInfoById(upLoadId);
            log.info("调用用户中心获取姓名ucUpLoadId:{}", ucUserInfoById);
            List<Long> ucUserIdList = Collections.singletonList(surveyCommonVO.getSendPersonId());
            SimpleUcUserVO cmsUser = Optional.ofNullable(cmsFeignClient.simpleInfoByIdList(ucUserIdList))
                    .map(x -> x.get(0)).orElse(new SimpleUcUserVO());
            simpleUcUserVo = Optional.ofNullable(ucUserInfoById.getData())
                    .orElse(cmsUser);
            upLoadName = CharSequenceUtil.isNotBlank(simpleUcUserVo.getRealName()) ? simpleUcUserVo.getRealName() : simpleUcUserVo.getNickname();
        }

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(surveySend.getId().toString())
                .objectId(surveySend.getUcPatientId().toString())
                .createdById(Objects.nonNull(upLoadId) ? upLoadId.toString() : "")
                .createdBy(upLoadName)
                .createdAt(new Date())
                .uploaderType(upLoadType)
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送随访量表操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushConsultationTimeChangeLog(ConsultationTimeChangeDTO timeChangeDTO) {
        try {
            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.DOCTOR_CONSULTATION_TIME_CHANGE)
                    .tag(logTag)
                    .businessId(String.valueOf(timeChangeDTO.getUcDoctorId()))
                    .objectId(String.valueOf(timeChangeDTO.getUcDoctorId()))
                    .createdById(String.valueOf(timeChangeDTO.getOperatorUcId()))
                    .createdBy(StrUtil.EMPTY)
                    .createdAt(DateUtil.getCurrentDate())
                    .uploaderType(timeChangeDTO.getOperatorRole())
                    .contentMaps(JSON.parseObject(JSON.toJSONString(timeChangeDTO), new TypeReference<Map<String, String>>() {
                    })).build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            log.info("pushConsultationTimeChangeLog 发送医生出诊时间变更操作日志，日志存储，发送mq内容:{}", msg);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
        } catch (Exception e) {
            log.error("医生出诊时间变更日志保存异常,timeChangeDTO:{}", JSONUtil.toJsonStr(timeChangeDTO), e);
        }
    }

    @Override
    public void pushScaleRecordLog(ActivityRecordResponse activityRecordResponse) {
        List<FormResponse> formResponses = customFormFeignPlus.getFromListByIds(Lists.newArrayList(activityRecordResponse.getScaleId()));
        if (CollUtil.isEmpty(formResponses)) {
            log.warn("pushScaleRecordLog:量表不存在,activityRecordResponse:{}", activityRecordResponse);
            return;
        }
        activityRecordResponse.setBusinessType(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue());
        Patient patient = patientMapper.selectById(activityRecordResponse.getPatientId());
        Doctor doctor = doctorMapper.selectById(activityRecordResponse.getDoctorId());
        String operation = String.format(HealthLogConstant.ACTION_PUSH + "了" + HealthLogConstant.CONTENT_SURVEY, formResponses.get(0).getFormName());
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId((Objects.nonNull(doctor)&&Objects.nonNull(doctor.getUcUserId()))?doctor.getUcUserId():0L)
                .logType(HealthArchivesOperateTypeEnum.SURVEY.getLogType())
                .operation(operation)
                .operationType(HealthArchivesActionTypeEnum.PUSH.getActionType())
                .content(String.format(customFormConfig.getCustomFormFillUrl(), activityRecordResponse.getScaleId(), activityRecordResponse.getScaleResultId()))
                .snapshot(JSON.toJSONString(activityRecordResponse))
                .build();

        String upLoadName = null;
        Long upLoadId = activityRecordResponse.getPushUcUserId();
        Integer upLoadType = activityRecordResponse.getPushUserType();
        if (AccountTypeEnum.SYSTEM.getLongValue().equals(upLoadType)) {
            upLoadName = "系统";
        }else {
            Result<SimpleUcUserVO> simpleUcUserVOResult = ucUserFacade.getUcUserInfoById(upLoadId);
            log.info("调用用户中心获取姓名ucUpLoadId:{}", simpleUcUserVOResult);
            upLoadName = Optional.ofNullable(simpleUcUserVOResult)
                    .map(Result::getData)
                    .map(SimpleUcUserVO::getRealName).orElse("");
        }

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(String.valueOf(activityRecordResponse.getId()))
                .objectId(patient.getUcUserId().toString())
                .createdById(String.valueOf(upLoadId))
                .createdBy(upLoadName)
                .createdAt(new Date())
                .uploaderType(upLoadType)
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                })).build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送随访量表操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushDrOutpatientInfoLog(DrOutpatientInfoLogDTO drOutpatientInfoLogDTO) {
        try {
            if (drOutpatientInfoLogDTO.getTimestamp() == null) {
                drOutpatientInfoLogDTO.setTimestamp(System.currentTimeMillis());
            }
            if (StrUtil.isEmpty(drOutpatientInfoLogDTO.getOperationBy())) {
                // 根据id查询操作人姓名
                try {
                    drOutpatientInfoLogDTO.setOperationBy(ucUserFacade.getUcUserInfoById(drOutpatientInfoLogDTO.getUcUserId()).getData().getRealName());
                } catch (Exception e) {
                    log.error("pushDrOutpatientInfoLog:根据id查询操作人姓名异常,drOutpatientInfoLogDTO:{}", JSONUtil.toJsonStr(drOutpatientInfoLogDTO), e);
                }
            }
            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.DR_OUT_PATIENT_INFO)
                    .tag(logTag)
                    .businessId(String.valueOf(drOutpatientInfoLogDTO.getUcDoctorId()))
                    .objectId(String.valueOf(drOutpatientInfoLogDTO.getUcDoctorId()))
                    .createdById(String.valueOf(drOutpatientInfoLogDTO.getUcUserId()))
                    .createdBy(drOutpatientInfoLogDTO.getOperationBy())
                    .createdAt(DateUtil.getCurrentDate())
                    .uploaderType(drOutpatientInfoLogDTO.getUcRole())
                    .contentMaps(JSON.parseObject(JSON.toJSONString(drOutpatientInfoLogDTO), new TypeReference<Map<String, String>>() {
                    })).build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            log.info("pushDrOutpatientInfoLog 发送医生排班时间变更操作日志，日志存储，发送mq内容:{}", msg);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
        } catch (Exception e) {
            log.error("医生排班时间变更日志保存异常,drOutpatientInfoAddDTO:{}", JSONUtil.toJsonStr(drOutpatientInfoLogDTO), e);
        }
    }

    @Override
    public void pushScaleRecordLog(ScaleCenterSendRecordVO scaleCenterSendRecordVO) {
        if (ObjectUtil.isNull(scaleCenterSendRecordVO) || ObjectUtil.isNull(scaleCenterSendRecordVO.getScaleCenterId())) {
            return;
        }
        Long scaleCenterId = scaleCenterSendRecordVO.getScaleCenterId();
        List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleSimpleListByIds(Collections.singletonList(scaleCenterId));
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return;
        }
        List<Long> scaleIdList = scaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleId).distinct().collect(Collectors.toList());
        List<FormResponse> formResponses = customFormFeignPlus.getFromListByIds(Lists.newArrayList(scaleIdList));
        if (CollUtil.isEmpty(formResponses)) {
            log.warn("pushScaleRecordLog:量表不存在, scaleCenterSendRecordVO:{}", scaleCenterSendRecordVO);
            return;
        }
        scaleCenterSendRecordVO.setBusinessType(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
        String operation = String.format(HealthLogConstant.ACTION_PUSH + "了" + HealthLogConstant.CONTENT_SURVEY, formResponses.get(0).getFormName());
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(scaleCenterSendRecordVO.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.SURVEY.getLogType())
                .operation(operation)
                .operationType(HealthArchivesActionTypeEnum.PUSH.getActionType())
                .content(String.format(customFormConfig.getCustomFormFillDetailUrl(), scaleIdList.get(0), scaleCenterSendRecordVO.getScaleResultId()))
                .snapshot(JSON.toJSONString(scaleCenterSendRecordVO))
                .build();

        String upLoadName = null;
        Long upLoadId = scaleCenterSendRecordVO.getSendUserId();
        Integer upLoadType = scaleCenterSendRecordVO.getSendUserType();
        if (AccountTypeEnum.SYSTEM.getLongValue().equals(upLoadType)) {
            upLoadName = "系统";
        }else {
            Result<SimpleUcUserVO> simpleUcUserVOResult = ucUserFacade.getUcUserInfoById(upLoadId);
            log.info("调用用户中心获取姓名ucUpLoadId:{}", simpleUcUserVOResult);
            upLoadName = Optional.ofNullable(simpleUcUserVOResult).map(Result::getData).map(SimpleUcUserVO::getRealName).orElse("");
        }

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(String.valueOf(scaleCenterSendRecordVO.getId()))
                .objectId(String.valueOf(scaleCenterSendRecordVO.getUcPatientId()))
                .createdById(String.valueOf(upLoadId))
                .createdBy(upLoadName)
                .createdAt(new Date())
                .uploaderType(upLoadType)
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                })).build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送随访量表操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }
}
