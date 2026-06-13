package com.naiterui.ehp.bs.patient.service.statistics.impl;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.UserUnionIdVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.patient.dto.statistics.PatientClientStatisticsRequest;
import com.naiterui.ehp.bs.patient.enums.PatientClientStatisticsEventTypeEnum;
import com.naiterui.ehp.bs.patient.service.statistics.IPatientClientStatisticsService;
import com.naiterui.ehp.bs.patient.utils.statistics.PatientClientStatisticsRemoteUtils;
import com.naiterui.ehp.bs.patient.utils.statistics.PatientClientStatisticsUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author lx
 * @date 2022/11/5 10:23
 */
@Slf4j
@Service
public class IPatientClientStatisticsServiceImpl implements IPatientClientStatisticsService {
    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientClientStatisticsRemoteUtils patientClientStatisticsRemoteUtils;

    @Autowired
    private PatientFacade patientFacade;

    @Override
    public Result<Void> recordPatientClientBehaviourWhenPatientNotLogin(String wxJsCode, String eventType) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!checkBeforeRecord(eventType, stringBuilder)) {
            return Result.failed(stringBuilder.toString());
        }

        Long ucPatientId = getUcPatientIdByWxJsCode(wxJsCode);
        if (ucPatientId == null || ucPatientId == 0L) {
            return Result.failed("获取患者用户中心id失败");
        }
        recordByUcPatientIdAndEventType(ucPatientId, eventType);
        return Result.success();
    }

    @Override
    public Result<Void> recordPatientClientBehaviour(String eventType) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!checkBeforeRecord(eventType, stringBuilder)) {
            return Result.failed(stringBuilder.toString());
        }
        Long ucPatientId = UserUtil.getUserId();
        recordByUcPatientIdAndEventType(ucPatientId, eventType);
        return Result.success();
    }

    @Override
    public void recordPatientReceiveWeChatOfflineTemplateMsg(Long patientId, Integer msgType) {
        log.info("recordPatientReceiveWeChatOfflineTemplateMsg patientId={}, msgType={}", patientId, msgType);
        try {
            Long ucPatientId = getUcPatientIdByPatientId(patientId);
            // 记录 患者收到离线模板消息
            if(PatientClientStatisticsUtils.is100Scene(msgType)){
                recordByUcPatientIdAndEventType(ucPatientId, PatientClientStatisticsEventTypeEnum.RECEIVE_OFFLINE_MSG.getCode());
            }

            // 记录 患者收到处方离线模板消息
            if(PatientClientStatisticsUtils.is200Scene(msgType)){
                recordByUcPatientIdAndEventType(ucPatientId, PatientClientStatisticsEventTypeEnum.RECEIVE_RECOM_OFFLINE_MSG.getCode());
            }
        } catch (Exception e) {
            log.error("recordPatientReceiveWeChatOfflineTemplateMsg 异常， patientId={}, msgType={}", patientId, msgType, e);
        }
    }

    @Override
    public void recordByUcPatientIdAndEventType(Long ucPatientId, String eventType) {
        PatientClientStatisticsRequest request = PatientClientStatisticsRequest.builder()
                .eventType(eventType)
                .userType(AccountTypeEnum.PATIENT.getValue())
                .ucUserId(ucPatientId).build();
        patientClientStatisticsRemoteUtils.record(request);
    }

    private boolean checkBeforeRecord(String eventType, StringBuilder stringBuilder){
        if (PatientClientStatisticsEventTypeEnum.getByCode(eventType) == null) {
            stringBuilder.append("暂不统计该场景值");
            return false;
        }
        return true;
    }

    private Long getUcPatientIdByWxJsCode(String wxJsCode){
        // 患者未登录小程序，根据微信jsCode获取用户的信息
        Result<UserUnionIdVO> voResult = ucUserFacade.jsCode2UserInfo(wxJsCode);
        log.info("jsCode2UserInfo, param={}, result={}", wxJsCode, voResult);
        return Optional.ofNullable(voResult)
                .map(Result::getData)
                .map(UserUnionIdVO::getId)
                .orElse(0L);
    }

    private Long getUcPatientIdByPatientId(Long patientId) {
        log.info("getUcPatientIdByPatientId,patientId={}", patientId);
        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        return Optional.ofNullable(patientVOResult).map(Result::getData).map(PatientVO::getUcUserId).orElseThrow(() -> new RuntimeException("获取患者信息失败"));
    }

}
