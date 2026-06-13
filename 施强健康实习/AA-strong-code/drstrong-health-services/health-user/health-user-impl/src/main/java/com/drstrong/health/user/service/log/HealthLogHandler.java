package com.drstrong.health.user.service.log;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.config.CustomFormConfig;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.entity.SurveySendEntity;
import com.drstrong.health.user.entity.scale.ScaleCenterResultEntity;
import com.drstrong.health.user.enums.ScaleCenterStatusEnum;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.feign.IDoctorFeignClient;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.remote.CustomFormRemoteApiPlus;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.utils.SurveyUtils;
import com.drstrong.health.user.vo.ResponseVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.drstrong.health.user.vo.survery.SurveyCommonVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 日志处理
 *
 * @author admin
 * @date 2022/10/12 15:12
 */
@Service
@Slf4j
public class HealthLogHandler {

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    @Resource
    private CustomFormRemoteApiPlus customFormRemoteApiPlus;

    @Resource
    private CustomFormConfig customFormConfig;

    public void pushSurveyPlanSendLog(SurveySendEntity surveySend) {
        log.info("患者提交随访量表操作日志参数:{}", surveySend);
        String operation = String.format(HealthLogConstant.ACTION_COMMIT + "了" + HealthLogConstant.CONTENT_SURVEY, surveySend.getSurveyName());

        //量表快照
        ResponseVO<SurveyCommonVO> surveyCommonVOResponseVO = doctorFeignClient.surveyCard(surveySend.getId());
        log.info("量表快照:{}", surveyCommonVOResponseVO);

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(surveySend.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.SURVEY.getLogType())
                .operation(operation)
                .operationType(HealthArchivesActionTypeEnum.SUBMIT.getActionType())
                .content(SurveyUtils.surveySendAnsweredUrl(surveySend.getId(), surveySend.getSurveyId(), surveySend.getSurveyUrl()))
                .snapshot(JSON.toJSONString(surveyCommonVOResponseVO.getData().get(0)))
                .build();
        String upLoadName = null;
        Long upLoadId = UserUtil.getUserId();
        Integer upLoadType = UserUtil.getRole();
        if (Objects.nonNull(upLoadId)) {
            SimpleUcUserVO simpleUcUserVo;
            Result<SimpleUcUserVO> ucUserInfoById = ucUserFacade.getUcUserInfoById(upLoadId);
            simpleUcUserVo = ucUserInfoById.getData();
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
        log.info("患者提交随访量表操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    public void pushScaleCenterFillLog(ScaleCenterSendRecordVO scaleCenterSendRecordVO) {
        log.info("患者提交量表中心量表操作日志参数:{}", scaleCenterSendRecordVO);
        if (ObjectUtil.isNull(scaleCenterSendRecordVO) || ObjectUtil.isNull(scaleCenterSendRecordVO.getScaleCenterId())) {
            return;
        }
        Long scaleCenterId = scaleCenterSendRecordVO.getScaleCenterId();
        List<ScaleSimpleVO> scaleSimpleVOList = scaleCenterBaseService.queryScaleSimpleListByIds(Collections.singletonList(scaleCenterId), ScaleCenterStatusEnum.ENABLE.getValue());
        if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
            return;
        }
        List<Long> scaleIdList = scaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleId).distinct().collect(Collectors.toList());
        FormListRequest request = new FormListRequest();
        request.setIds(scaleIdList);
        List<FormResponse> formResponses = customFormRemoteApiPlus.getFormList(request);
        if (CollUtil.isEmpty(formResponses)) {
            log.warn("pushScaleCenterFillLog:量表不存在, scaleCenterSendRecordVO:{}", scaleCenterSendRecordVO);
            return;
        }
        scaleCenterSendRecordVO.setBusinessType(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
        String operation = String.format(HealthLogConstant.ACTION_COMMIT + "了" + HealthLogConstant.CONTENT_SURVEY, formResponses.get(0).getFormName());

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(scaleCenterSendRecordVO.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.SURVEY.getLogType())
                .operation(operation)
                .operationType(HealthArchivesActionTypeEnum.SUBMIT.getActionType())
                .content(String.format(customFormConfig.getCustomFormFillDetailUrl(), scaleIdList.get(0), scaleCenterSendRecordVO.getScaleResultId()))
                // 量表快照
                .snapshot(JSON.toJSONString(scaleCenterSendRecordVO))
                .build();
        String upLoadName = null;
        Long upLoadId = UserUtil.getUserId();
        Integer upLoadType = UserUtil.getRole();
        if (Objects.nonNull(upLoadId)) {
            SimpleUcUserVO simpleUcUserVo;
            Result<SimpleUcUserVO> ucUserInfoById = ucUserFacade.getUcUserInfoById(upLoadId);
            simpleUcUserVo = ucUserInfoById.getData();
            upLoadName = CharSequenceUtil.isNotBlank(simpleUcUserVo.getRealName()) ? simpleUcUserVo.getRealName() : simpleUcUserVo.getNickname();
        }
        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(String.valueOf(scaleCenterSendRecordVO.getId()))
                .objectId(String.valueOf(scaleCenterSendRecordVO.getUcPatientId()))
                .createdById(Objects.nonNull(upLoadId) ? upLoadId.toString() : "")
                .createdBy(upLoadName)
                .createdAt(new Date())
                .uploaderType(upLoadType)
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {}))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("患者提交量表中心量表操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }
}
