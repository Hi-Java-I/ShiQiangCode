package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.form.model.response.form.FormDetailResponse;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.config.CustomFormConfig;
import com.naiterui.ehp.bs.doctor.config.ImMsgSettingConfig;
import com.naiterui.ehp.bs.doctor.dao.IPlanTimeDao;
import com.naiterui.ehp.bs.doctor.dao.ISurveyDao;
import com.naiterui.ehp.bs.doctor.dao.ISurveySendDao;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveySendReportDao;
import com.naiterui.ehp.bs.doctor.domain.PlanTime;
import com.naiterui.ehp.bs.doctor.domain.Survey;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import com.naiterui.ehp.bs.doctor.dto.SurveyAdminSendDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectManageFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectScaleRecordFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.CustomFormFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.UserFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.SurveySendMapper;
import com.naiterui.ehp.bs.doctor.service.ILogService;
import com.naiterui.ehp.bs.doctor.service.ISurveySendService;
import com.naiterui.ehp.bs.doctor.service.survey.ISurveySendAnswerService;
import com.naiterui.ehp.bs.doctor.utils.PatientProfileUtil;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyCommonVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class SurveySendServiceImpl implements ISurveySendService {

    @Autowired
    private ISurveyDao surveyDao;
    @Autowired
    private ISurveySendDao surveySendDao;
    @Autowired
    private ISurveySendReportDao surveySendReportDao;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Resource
    private SurveySendMapper surveySendMapper;

    @Autowired
    private ILogService logService;

    @Autowired
    private IPlanTimeDao planTimeDao;

    @Autowired
    private ISurveySendAnswerService surveySendAnswerService;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private CustomFormFeignPlus customFormFeignPlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Resource
    private ActivityProjectScaleRecordFeignPlus activityProjectScaleRecordFeignPlus;
    @Autowired
    private ActivityProjectManageFeignPlus activityProjectManageFeignPlus;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long sendSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO) {
        surveyAdminSendDTO.checkParam();
        //保存量表发送记录
        Long surveySendId = this.doSaveUseSurveyByAdmin(surveyAdminSendDTO);
        //发送量表im
        this.sendUseSurveyByAdmin(surveySendId, surveyAdminSendDTO);
        return surveySendId;
    }

    @Override
    @Transactional
    public void batchSurveySendDTO(BatchSurveySendDTO batchSurveySendDTO) {
        Map<Long, Long> surveyIdSurveySendIdMap = new HashMap<>();
        for (Long surveyId : batchSurveySendDTO.getSurveyIds()) {
            // 获取量表模板
            Survey survey = surveyDao.get(surveyId);
            // 保存发送量表数据
            SurveySend surveySend = saveSurveySend(batchSurveySendDTO, surveyId, survey);
            // 累加发送总数
            surveySendReportDao.updateSendCount(surveySend.getSurveyId(), 1);

            // 发送量表  调用im新接口发送消息
            sendSurveyCardToGroup(batchSurveySendDTO, survey, surveySend);

            // 设置结果
            surveyIdSurveySendIdMap.put(surveyId, surveySend.getId());

            //记录日志
            try {
                SurveyCommonVO surveyCommonVO = this.surveyList(surveySend.getId());
                logService.pushSurveyPlanSendLog(surveySend, surveyCommonVO);
            } catch (Exception e) {
                log.info("随访量表记录推送日志错误,{}", surveySend, e);
            }
        }
        batchSurveySendDTO.setSurveyIdSurveySendIdMap(surveyIdSurveySendIdMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSurveySendDTOV2(BatchSurveySendDTO batchSurveySendDTO) {
        if (ObjectUtil.isNull(batchSurveySendDTO) || CollectionUtil.isEmpty(batchSurveySendDTO.getSurveyIds())) {
            return;
        }
        Set<Long> surveyIds = batchSurveySendDTO.getSurveyIds();
        // 查询对应的类型，区分老随访量表，项目量表，新量表中心
        List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleSimpleListByIds(new ArrayList<>(surveyIds));
        Map<Integer, List<ScaleSimpleVO>> scaleSimpleVOMap = scaleSimpleVOList.stream().collect(Collectors.groupingBy(ScaleSimpleVO::getScaleType));

        List<ScaleSimpleVO> oldSurveyVOList = scaleSimpleVOMap.get(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
        List<ScaleSimpleVO> newSurveyVOList = scaleSimpleVOMap.get(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
        List<ScaleSimpleVO> projectSurveyVOList = scaleSimpleVOMap.get(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue());

        if (CollectionUtil.isEmpty(oldSurveyVOList) && CollectionUtil.isEmpty(newSurveyVOList) && CollectionUtil.isEmpty(projectSurveyVOList)) {
            log.warn("入参拆分的模块有误，scaleSimpleVOList:{}", JSONObject.toJSONString(scaleSimpleVOList));
            return;
        }
        // 处理老随访量表
        Map<Long, Long> scaleCenterIdAndScaleResultIdMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(oldSurveyVOList)) {
            log.info("处理老随访量表发送 oldSurveyVOList：{}", oldSurveyVOList);
            // 映射到dr_survey表的id，老随访量表ID
            Set<Long> surveyIdSet = oldSurveyVOList.stream().map(ScaleSimpleVO::getScaleId).collect(Collectors.toSet());
            batchSurveySendDTO.setSurveyIds(surveyIdSet);
            this.batchSurveySendDTO(batchSurveySendDTO);

            // 获取老随访量表的映射 Map<surveyId, surveySendId> 老随访ID 老随访发送ID
            scaleCenterIdAndScaleResultIdMap = batchSurveySendDTO.getSurveyIdSurveySendIdMap();
            // 需要转换成 Map<scaleCenterId, surveySendId> 新健康量表中心ID 老随访发送ID，需要统一Key，不然会有重复，导致有些数值被替换
            Map<Long, Long> finalSurveyIdSurveySendIdMap = scaleCenterIdAndScaleResultIdMap;
            Map<Long, Long> scaleCenterIdSurveySendIdMap = oldSurveyVOList.stream()
                    .collect(Collectors.toMap(
                        ScaleSimpleVO::getScaleCenterId,
                        vo -> finalSurveyIdSurveySendIdMap.get(vo.getScaleId()),
                        (existing, replacement) -> existing
                    ));
            scaleCenterIdAndScaleResultIdMap = scaleCenterIdSurveySendIdMap;
        }
        // 处理新量表中心量表
        if (CollectionUtil.isNotEmpty(newSurveyVOList)) {
            log.info("处理新量表中心量表发送 newSurveyVOList：{}", newSurveyVOList);
            if (MapUtil.isEmpty(scaleCenterIdAndScaleResultIdMap)) {
                scaleCenterIdAndScaleResultIdMap = Maps.newHashMap();
            }
            for (ScaleSimpleVO scaleSimpleVO : newSurveyVOList) {
                // 保存推送记录
                ScaleCenterSendRecordVO recordVO = saveNewSurveyRecord(batchSurveySendDTO, scaleSimpleVO);
                if (ObjectUtil.isNotNull(recordVO) && ObjectUtil.isNotNull(recordVO.getId())) {
                    // 设置结果
                    scaleCenterIdAndScaleResultIdMap.put(scaleSimpleVO.getScaleCenterId(), recordVO.getScaleResultId());
                    // 发送IM卡片
                    sendNewSurveyImMessage(batchSurveySendDTO, recordVO);
                    logService.pushScaleRecordLog(recordVO);
                }
            }
        }
        // 处理项目量表
        if (CollectionUtil.isNotEmpty(projectSurveyVOList)) {
            log.info("处理项目量表发送 projectSurveyVOList：{}", projectSurveyVOList);
            // 根据量表ID查询对应的项目Code
            List<Long> scaleIdList = projectSurveyVOList.stream().map(ScaleSimpleVO::getScaleId).distinct().collect(Collectors.toList());
            Map<Long, String> projectCodeMap = activityProjectManageFeignPlus.queryProjectCodeMapByScaleIdList(scaleIdList);
            if (MapUtil.isNotEmpty(projectCodeMap)) {
                if (MapUtil.isEmpty(scaleCenterIdAndScaleResultIdMap)) {
                    scaleCenterIdAndScaleResultIdMap = Maps.newHashMap();
                }
                for (ScaleSimpleVO scaleSimpleVO : projectSurveyVOList) {
                    // 保存推送记录
                    ActivityRecordResponse activityRecordResponse = saveProjectSurveyRecord(batchSurveySendDTO, projectCodeMap, scaleSimpleVO);
                    // 设置结果
                    scaleCenterIdAndScaleResultIdMap.put(scaleSimpleVO.getScaleCenterId(), activityRecordResponse.getScaleResultId());
                    // 发送IM卡片
                    sendProjectSurveyImMessage(batchSurveySendDTO, activityRecordResponse);
                    logService.pushScaleRecordLog(activityRecordResponse);
                }
            }
        }
        batchSurveySendDTO.setSurveyIdSurveySendIdMap(scaleCenterIdAndScaleResultIdMap);
    }

    /**
     * 保存新量表中心记录
     */
    private ScaleCenterSendRecordVO saveNewSurveyRecord(BatchSurveySendDTO batchSurveySendDTO, ScaleSimpleVO scaleSimpleVO) {
        ScaleCenterSendVO scaleCenterSendVO = BeanUtil.copyProperties(batchSurveySendDTO, ScaleCenterSendVO.class);
        scaleCenterSendVO.setScaleCenterId(scaleSimpleVO.getScaleCenterId());
        scaleCenterSendVO.setSendUserType(UserTypeEnum.transUserTypeToAccountType(batchSurveySendDTO.getFromType()).getValue());
        scaleCenterSendVO.setSendUserId(Long.valueOf(batchSurveySendDTO.getFrom()));
        scaleCenterSendVO.setReceiveUserType(AccountTypeEnum.PATIENT.getValue());
        scaleCenterSendVO.setReceiveUserId(batchSurveySendDTO.getUcPatientId());
        if (ObjectUtil.isNotNull(batchSurveySendDTO.getFuPlanRelationId())) {
            scaleCenterSendVO.setAdPlanId(batchSurveySendDTO.getFuPlanRelationId());
        }

        return userFeignPlus.pushScaleCenter(scaleCenterSendVO);
    }

    /**
     * 发送新量表中心IM消息
     */
    private void sendNewSurveyImMessage(BatchSurveySendDTO batchSurveySendDTO, ScaleCenterSendRecordVO recordVO) {
        FormDetailResponse form = customFormFeignPlus.getFormById(recordVO.getScaleId());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateString = dateFormat.format(recordVO.getCreatedAt());

        Map<String, Object> data = new HashMap<>();
        data.put("formRecordId", form.getId());
        data.put("formSendId", recordVO.getScaleResultId());
        data.put("formTime", dateString);
        data.put("formTitle", form.getFormName());
        data.put("formUrl", String.format(customFormConfig.getCustomFormFillUrl(), form.getId(), recordVO.getScaleResultId()));
        data.put("content", "您好！为了帮助了解您的病情变化，请您如实填写问卷~");
        data.put("sendType", 4);
        data.put("doctorId", batchSurveySendDTO.getUcDoctorId());
        data.put("patientId", batchSurveySendDTO.getUcPatientId());
        data.put("surveyType", 2);
        data.put("scaleCenterId", recordVO.getScaleCenterId());

        sendImMessage(batchSurveySendDTO, data, recordVO);
    }

    /**
     * 保存项目量表记录
     */
    private ActivityRecordResponse saveProjectSurveyRecord(BatchSurveySendDTO batchSurveySendDTO, Map<Long, String> projectCodeMap, ScaleSimpleVO scaleSimpleVO) {
        ActivityProjectScaleRecordPushRequest request = new ActivityProjectScaleRecordPushRequest()
                .setProjectCode(projectCodeMap.get(scaleSimpleVO.getScaleId()))
                .setDoctorId(batchSurveySendDTO.getDoctorId())
                .setPatientId(batchSurveySendDTO.getPatientId())
                .setPushUcUserId(Long.valueOf(batchSurveySendDTO.getFrom()))
                .setPushUserType(batchSurveySendDTO.getFromType().getValue())
                .setScaleId(scaleSimpleVO.getScaleId())
                .setGroupId(batchSurveySendDTO.getGroupId())
                .setUcUserId(batchSurveySendDTO.getUcPatientId())
                .setUserType(AccountTypeEnum.PATIENT.getValue());
        if (ObjectUtil.isNotNull(batchSurveySendDTO.getFuPlanRelationId())) {
            request.setAdPlanId(batchSurveySendDTO.getFuPlanRelationId());
        }

        ActivityRecordResponse response = activityProjectScaleRecordFeignPlus.push(request);
        if (ObjectUtil.isNull(response)) {
            log.error("随访量表推送记录不存在, surveySendId:{}", response.getId());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表推送记录不存在");
        }
        return response;
    }

    /**
     * 发送项目量表IM消息
     */
    private void sendProjectSurveyImMessage(BatchSurveySendDTO batchSurveySendDTO, ActivityRecordResponse response) {
        FormDetailResponse form = customFormFeignPlus.getFormById(response.getScaleId());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dateString = dateFormat.format(response.getCreatedAt());

        Map<String, Object> data = new HashMap<>();
        data.put("formRecordId", form.getId());
        data.put("formSendId", response.getScaleResultId());
        data.put("formTime", dateString);
        data.put("formTitle", form.getFormName());
        data.put("formUrl", String.format(customFormConfig.getCustomFormFillUrl(), form.getId(), response.getScaleResultId()));
        data.put("content", "您好！医生建议您完善一份健康量表，能更好关注您的健康状况，请您及时填写。后续我们会定期为您发送量表，有需要随时联系我们。");
        data.put("sendType", 4);
        data.put("doctorId", batchSurveySendDTO.getUcDoctorId());
        data.put("patientId", batchSurveySendDTO.getUcPatientId());
        data.put("surveyType", 3);

        sendImMessage(batchSurveySendDTO, data, response);
    }

    /**
     * 通用的IM消息发送方法
     */
    private void sendImMessage(BatchSurveySendDTO batchSurveySendDTO, Map<String, Object> data, Object recordVO) {
        CustomMessageDTO dto = new CustomMessageDTO();
        dto.setFrom(batchSurveySendDTO.getFrom());
        dto.setFromType(batchSurveySendDTO.getFromType());
        dto.setChatType("chatgroups");
        dto.setTo(batchSurveySendDTO.getGroupId());
        dto.setMsgType(MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType());

        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        data.putAll(settingBodyMap);
        dto.setData(data);
        dto.setExtension(buildSettingExtMap());

        log.info("量表保存成功, recordVO:{} 开始调IM发送量表:param={}", recordVO, dto);
        CommonResponse<MsgVO> msgResp = imServiceApi.sendCustomMessageAndExtWithGroup(dto);
        log.info("结束调IM发送量表：response={}", msgResp);
    }


    private void sendSurveyCardToGroup(BatchSurveySendDTO batchSurveySendDTO, Survey survey, SurveySend surveySend) {
        Map<String, Object> data = new HashMap<>();
        data.put("formRecordId", surveySend.getSurveyId());
        data.put("formSendId", surveySend.getId());
        data.put("formTime", surveySend.getSendAt());
        data.put("formTitle", surveySend.getSurveyName());
        data.put("formUrl", survey.getUrl() + "?" + "x_field_1" + "=" + surveySend.getId());
        data.put("sendType", survey.getType() == 1 ? 3 : 2);
        data.put("doctorId", surveySend.getUcDoctorId());
        data.put("patientId", surveySend.getUcPatientId());
        data.put("content","您好！为了帮助了解您的病情变化，请您如实填写问卷~");
        data.put("surveyType", 1);

        CustomMessageDTO dto = new CustomMessageDTO();
        dto.setFrom(batchSurveySendDTO.getFrom());
        dto.setFromType(batchSurveySendDTO.getFromType());
        dto.setChatType("chatgroups");
        dto.setTo(batchSurveySendDTO.getGroupId());
        dto.setMsgType(MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType());
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        data.putAll(settingBodyMap);
        dto.setData(data);
        dto.setExtension(buildSettingExtMap());

        log.info("/batch/send 量表保存成功, surveySend:{} 开始调IM发送量表:param={}", surveySend, dto);
        CommonResponse<MsgVO> msgResp = imServiceApi.sendCustomMessageAndExtWithGroup(dto);
        log.info("/batch/send 结束调IM发送量表：response={}", msgResp);
    }

    /**
     * 为了客户端展示
     */
    private Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of("VisibleSetting", imMsgSettingConfig.getDoctorSendSurveyMsgVisibleSetting()),
                Pair.of("RedDotReminderSetting", imMsgSettingConfig.getDoctorSendSurveyMsgRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    private Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put("imVisibleSetting", imMsgSettingConfig.getDoctorSendSurveyMsgVisibleSetting());
        extMap.put("imRedDotReminderSetting", imMsgSettingConfig.getDoctorSendSurveyMsgRedDotReminderSetting());
        extMap.put("em_ignore_notification", Boolean.TRUE);
        return extMap;
    }

    private SurveySend saveSurveySend(BatchSurveySendDTO batchSurveySendDTO, Long surveyId, Survey survey) {
        Date sendTime = new Date();

        // 获取就诊人ID信息
        PatientProfileCommonVO commonVO = patientProfileUtil.getBusinessPatientProfileInfoSortDefault(batchSurveySendDTO.getUcPatientId(), batchSurveySendDTO.getUcDoctorId(), null);

        SurveySend surveySend = SurveySend.builder()
                .sendAt(sendTime)
                .writingAt(sendTime)
                .writingStart(sendTime)
                .surveyId(surveyId)
                .patientProfileId(commonVO == null ? 0L : commonVO.getPatientProfileId())
                .doctorId(batchSurveySendDTO.getDoctorId())
                .patientId(batchSurveySendDTO.getPatientId())
                .ucDoctorId(batchSurveySendDTO.getUcDoctorId())
                .ucPatientId(batchSurveySendDTO.getUcPatientId())
                .status(SurveySend.STATUS_SENDED)
                .surveyUrl(survey.getUrl())
                .activityFlag(batchSurveySendDTO.getSurveySource() == 2 ? 1 : 0)
                // surveySource和adPlanId很重要  用于结果更新  adPlan意义更新为随访子表的ID 配合surveySource区分随访类型
                .surveySource(batchSurveySendDTO.getSurveySource())
                .sendPersonType(0)
                .sendPersonId(0L)
                .adPlanId(batchSurveySendDTO.getFuPlanRelationId())
                // 虽然不符合 但必须设置一个值。。。表结构设计有问题
                .onLine(0)
                .recomId(0L)
                .surveyShape(0)
                .ucAssistantId(-1L)
                .build();
        if (batchSurveySendDTO.getFromType() != null) {
            surveySend.setSendPersonType(UserTypeEnum.transUserTypeToAccountType(batchSurveySendDTO.getFromType()).getValue());
        }
        if (StrUtil.isNotEmpty(batchSurveySendDTO.getFrom())) {
            surveySend.setSendPersonId(Long.parseLong(batchSurveySendDTO.getFrom()));
        }
        surveySend.fillSurveySendNewField(survey);
        surveySendMapper.insert(surveySend);
        return surveySend;
    }

    public Long doSaveUseSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO) {
        Survey survey = surveyDao.get(surveyAdminSendDTO.getSurveyId());

        // 获取用户中心的ID
        Result<UcUserIdVO> ucUserIdVoResult = ucUserFacade.businessId2ucId(new BusinessUserIdDTO(surveyAdminSendDTO.getPatientId(), surveyAdminSendDTO.getDoctorId(), null));

        Long ucDoctorId = Optional.ofNullable(ucUserIdVoResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(GlobalConstant.ADMIN);
        Long ucPatientId = Optional.ofNullable(ucUserIdVoResult).map(Result::getData).map(UcUserIdVO::getUcPatientId).orElse(GlobalConstant.ADMIN);

        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            log.error("用户id参数错误");
        }

        ActivityRecord activityRecord = recomFeginClient.getActivityRecordFromAll(surveyAdminSendDTO.getSerialNumber());
        activityRecord = Optional.ofNullable(activityRecord)
                .orElse(new ActivityRecord());
        log.info("活动处方发送记录:{}", activityRecord);

        Date sendTime = new Date();
        // 录入发送记录
        SurveySend surveySend = SurveySend.builder()
                .sendAt(sendTime)
                .writingAt(sendTime)
                .writingStart(sendTime)
                .surveyId(surveyAdminSendDTO.getSurveyId())
                .doctorId(surveyAdminSendDTO.getDoctorId())
                .patientId(surveyAdminSendDTO.getPatientId())
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .status(SurveySend.STATUS_SENDED)
                .surveyUrl(survey.getUrl())
                .recomId(activityRecord.getRecommendId())
                .activityFlag(Objects.equals(activityRecord.getPrescriptionActivityType(), YesNoEnum.NO.getValue()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue())
                .surveySource(surveyAdminSendDTO.getSurveySource())
                .onLine(surveyAdminSendDTO.getSerialNumber().startsWith("HR") ? YesNoEnum.YES.getValue() : null)
                .ucAssistantId(-1L)
                .build();
        surveySend.fillSurveySendNewField(survey);
//        if (CharSequenceUtil.isNotBlank(surveyAdminSendDTO.getSerialNumber())) {
//            CommonResponse<FollowUpPlanVO> response = followupServiceApi.getDaPlanId(surveyAdminSendDTO.getSerialNumber());
//            if (response.isSuccess() && Objects.nonNull(response.getData())) {
//                FollowUpPlanVO followUpPlan = response.getData();
//                surveySend.setAdPlanId(followUpPlan.getId());
//            }
//        }
        if (surveyAdminSendDTO.getFuPlanRelationId() != null) {
            // 设置该字段值为随访子表ID
            surveySend.setAdPlanId(surveyAdminSendDTO.getFuPlanRelationId());
        }
        log.info("图片量表发送记录保存:{}", surveySend);
        surveySendMapper.insert(surveySend);
        return surveySend.getId();
    }


    /**
     * 发送量表im
     */
    public void sendUseSurveyByAdmin(Long surveySendId, SurveyAdminSendDTO surveyAdminSendDTO) {
        SurveySend surveySend = surveySendDao.get(surveySendId);
        log.info("发送随访量表:surveySendId:{},surveySend:{}", surveySendId, surveySend);
        // 维护survey_send状态
        surveySend.setStatus(SurveySend.STATUS_SENDED);
        surveySendDao.update(surveySend);
        // 累加发送总数
        surveySendReportDao.updateSendCount(surveySend.getSurveyId(), 1);

        this.sendUseSurveyByAdminExecute(surveySend, surveyAdminSendDTO);

        //记录日志
        try {
            SurveyCommonVO surveyCommonVO = this.surveyList(surveySend.getId());
            logService.pushSurveyPlanSendLog(surveySend, surveyCommonVO);
        } catch (Exception e) {
            log.info("随访量表记录推送日志错误,{}", surveySend, e);
        }
    }

    /**
     * 执行发送量表im
     */
    private void sendUseSurveyByAdminExecute(SurveySend surveySend, SurveyAdminSendDTO surveyAdminSendDTO) {
        Survey survey = surveyDao.get(surveySend.getSurveyId());

        //调用im新接口发送消息
        Map<String, Object> data = new HashMap<>();
        data.put("formRecordId", surveySend.getSurveyId());
        data.put("formSendId", surveySend.getId());
        data.put("formTime", surveySend.getSendAt());
        data.put("formTitle", surveySend.getSurveyName());
        data.put("formUrl", survey.getUrl() + "?" + "x_field_1" + "=" + surveySend.getId());
        data.put("sendType", survey.getType() == 1 ? 3 : 2);
        data.put("doctorId", surveySend.getUcDoctorId());
        data.put("patientId", surveySend.getUcPatientId());

        log.info("发送系统量表surveySend:{},surveyAdminSendDTO:{}", surveySend, surveyAdminSendDTO);
        CommonResponse<MsgVO> msgResp = imServiceApi.sendCustomMessageToGroupByDoctorAssistant(surveyAdminSendDTO.getGroupId().toString(), String.valueOf(MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType()), data);
        log.info("量表发送结果：{}", msgResp);
    }

    public SurveyCommonVO surveyList(Long id) {
        SurveyCommonVO surveyCommonVO = surveySendMapper.getListById(id);
        if (Objects.nonNull(surveyCommonVO)) {
            //随访计划总次数
            List<PlanTime> planTimeList = planTimeDao.getByPlanId(surveyCommonVO.getPlanId());
            Map<Long, Long> planIdCountMap = planTimeList.stream().collect(Collectors.groupingBy(PlanTime::getPlanId, Collectors.counting()));
            //属性处理
            List<Long> ucUserIdList = new ArrayList<>();
            ucUserIdList.add(surveyCommonVO.getUcAssistantId());
            ucUserIdList.add(surveyCommonVO.getUcDoctorId());
            Result<List<SimpleUcUserVO>> result = ucUserFacade.getUcUserInfoByIds(ucUserIdList);
            Map<Long, SimpleUcUserVO> ucUserVoMap = result.getData().stream().collect(Collectors.toMap(SimpleUcUserVO::getId, x -> x));

            //图片量表处理
            List<Long> surveySendIdList = Stream.of(surveyCommonVO).filter(x -> YesNoEnum.isYes(x.getSurveyShape()))
                    .map(SurveyCommonVO::getId).collect(Collectors.toList());
            Map<Long, List<SurveySendAnswer>> surveySendAnswerListMap = surveySendAnswerService.getSurveyMapBySurveySendIdList(surveySendIdList);
            log.info("筛选图片量表:{}->{}", surveySendIdList, surveySendAnswerListMap);

            surveyCommonVO.dealField(planIdCountMap, ucUserVoMap, surveySendAnswerListMap);
        }
        return surveyCommonVO;
    }

}
