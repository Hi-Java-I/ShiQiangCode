package com.naiterui.ehp.bs.emr.service.offlinecase.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.BooleanUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.HandleWorkOrderMqMsg;
import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.HandleActivityFollowupDTO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.MessageDadaDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.MedicationPlanConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import com.naiterui.ehp.bs.emr.remote.CureConsultFeignClient;
import com.naiterui.ehp.bs.emr.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseaseRepository;
import com.naiterui.ehp.bs.emr.service.impl.ChecklistServiceImpl;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseaseService;
import com.naiterui.ehp.bs.emr.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.emr.utils.StringUtil;
import com.naiterui.ehp.bs.emr.vo.DiseaseMessageVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HistoryDiagnosisParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.PresOfflineRecommendDTO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zws
 * 线下病历
 */
@Service
@Slf4j
public abstract class AbstractPatientDiseaseServiceImpl implements IPatientDiseaseService {

    @Autowired
    PatientDiseaseRepository patientDiseaseRepository;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    IRecommendFeignClient recommendFeignClient;

    @Autowired
    FollowupServiceApi followupServiceApi;

    @Autowired
    IDoctorFeignClient doctorFeignClient;

    @Autowired
    CureConsultFeignClient cureConsultFeignClient;

    @Autowired
    ChecklistServiceImpl checklistService;

    @Value("${emr.img.url}")
    String filePrefix;

    // 从配置文件中读取允许的天数范围（默认 7）
    @Value("${date.range.days:7}")
    Integer allowedDaysRange;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value(value = "${rocketmq.topic.offline-case-handle-work-order-topic}")
    String handleWorkOrderTopic;

    @Value(value = "${rocketmq.topic.offline-case-handle-work-order-tag}")
    String handleWorkOrderTag;

    @Value(value = "${rocketmq.topic.generate-medication-plan-topic}")
    String generateMedicationPlanTopic;

    @Value(value = "${rocketmq.tag.add-offline-case-generate-medication-plan-tag}")
    String addOfflineCaseGenerateMedicationPlanTag;

    @Value(value = "${rocketmq.tag.update-offline-case-generate-medication-plan-tag}")
    String updateOfflineCaseGenerateMedicationPlanTag;

    @Value(value = "${rocketmq.tag.delete-offline-case-medication-plan-tag}")
    String deleteOfflineCaseMedicationPlanTag;

    @Value(value = "${rocketmq.topic.work-order-event-topic}")
    String workOrderEventTopic;

    @Value(value = "${rocketmq.tag.biz-complete-event-tag}")
    String bizCompleteEventTag;

    void sendDiseaseMsgToDoctorPatientGroup(OfflineMedicalRecordDetailVO paramVO, PatientDisease patientDisease) {
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(patientDisease.getUcPatientId().toString());
        customMessageDTO.setFromType(UserTypeEnum.PATIENT);
        customMessageDTO.setDoctorId(patientDisease.getUcDoctorId());
        customMessageDTO.setPatientId(patientDisease.getUcPatientId());
        customMessageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
        customMessageDTO.setData(this.getDiseaseMsgContentMap(paramVO, patientDisease));
        log.info("上传线下病历，使用医患id发送im消息，消息内容={}", customMessageDTO);
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
        log.info("上传线下病历，使用医患id发送im消息，结果={}", commonResponse);

        MsgVO data = commonResponse.getData();
        String msgId = data.getMsgId();
        patientDisease.setMsgId(msgId);
        patientDiseaseRepository.update(patientDisease);
    }

    void sendDiseaseMsgToDoctorPatientGroup(SupplementMedicalRecordDTO paramVO, PatientDisease patientDisease) {
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(patientDisease.getUcPatientId().toString());
        customMessageDTO.setFromType(UserTypeEnum.PATIENT);
        customMessageDTO.setDoctorId(patientDisease.getUcDoctorId());
        customMessageDTO.setPatientId(patientDisease.getUcPatientId());
        customMessageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
        customMessageDTO.setData(this.getDiseaseMsgContentMap(paramVO, patientDisease));
        log.info("上传线下病历，使用医患id发送im消息，消息内容={}", customMessageDTO);
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
        log.info("上传线下病历，使用医患id发送im消息，结果={}", commonResponse);

        MsgVO data = commonResponse.getData();
        String msgId = data.getMsgId();
        patientDisease.setMsgId(msgId);
        patientDiseaseRepository.update(patientDisease);
    }

    Map<String, Object> getDiseaseMsgContentMap(OfflineMedicalRecordDetailVO paramVO, PatientDisease patientDisease) {
        DiseaseMessageVO messageVO = new DiseaseMessageVO();
        BeanUtils.copyProperties(paramVO, messageVO);
        OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo = paramVO.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)) {
            List<String> medicationNames = prescriptionInfo.getMedicationNames();
            messageVO.setMedicationNames(CollectionUtils.isNotEmpty(medicationNames) ? String.join("，", medicationNames) : "");
        }
        ImageUrlUtil.replaceUrlRemovePrefix(paramVO.getImgUrlList(), filePrefix);
        List<String> imgUrls = Optional.ofNullable(paramVO.getImgUrlList()).map(imgUrlList -> imgUrlList.stream().map(PatientDisease.FileVO::getFilePath).collect(Collectors.toList())).orElse(new ArrayList<>());
        String imgStr = JSON.toJSONString(imgUrls);

        messageVO.setImgUrls(imgStr);
        messageVO.setId(patientDisease.getId());
        return JSON.parseObject(JSON.toJSONString(messageVO), Map.class);
    }

    Map<String, Object> getDiseaseMsgContentMap(SupplementMedicalRecordDTO paramVO, PatientDisease patientDisease) {
        DiseaseMessageVO messageVO = new DiseaseMessageVO();
        BeanUtils.copyProperties(paramVO, messageVO);
        OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo = paramVO.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)) {
            List<String> medicationNames = prescriptionInfo.getMedicationNames();
            messageVO.setMedicationNames(CollectionUtils.isNotEmpty(medicationNames) ? String.join("，", medicationNames) : "");
        }
        ImageUrlUtil.replaceUrlRemovePrefix(paramVO.getImgUrlList(), filePrefix);
        List<String> imgUrls = Optional.ofNullable(paramVO.getImgUrlList()).map(imgUrlList -> imgUrlList.stream().map(PatientDisease.FileVO::getFilePath).collect(Collectors.toList())).orElse(new ArrayList<>());
        String imgStr = JSON.toJSONString(imgUrls);

        messageVO.setImgUrls(imgStr);
        messageVO.setId(patientDisease.getId());
        return JSON.parseObject(JSON.toJSONString(messageVO), Map.class);
    }

    /**
     * 避免重复提交
     */
    void reSubmit(Long uploaderId, Long ucPatientId) {
        //2、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
        String key = RedisKeyGenerator.genRcomOfflineSubmitKey(uploaderId, ucPatientId);
        boolean existsKey = RedisUtil.keyOps().existsKey(key);
        AssertUtils.isTrue(!existsKey, BusinessExceptionEnum.CASE_REPEATED_SUBMIT.getValue());
        RedisUtil.valueOps().set(key, "1");
        RedisUtil.keyOps().expire(key, 10);
    }

    /**
     * 线下病历保存线下处方
     */
    OfflineMedicalRecordGroupVO emrSaveOfflinePrescription(PresOfflineRecommendDTO presOfflineRecommendDTO, PatientDisease save, OfflineMedicalRecordDetailVO detailVO) {
        OfflineMedicalRecordGroupVO offlineMedicalRecordGroupVO = new OfflineMedicalRecordGroupVO();
        if (Objects.nonNull(save.getPrescriptionInfo())) {
            try {
                assert presOfflineRecommendDTO != null;
                presOfflineRecommendDTO.setOfflineCaseId(save.getId());
                log.info("关联生成线下处方 param：{}", presOfflineRecommendDTO);
                presOfflineRecommendDTO = recommendFeignClient.emrSaveOfflineRecommend(presOfflineRecommendDTO);
                log.info("线下处方返回值：{}", JsonUtils.toJSONString(presOfflineRecommendDTO));
                save.setChecklistFileList(presOfflineRecommendDTO.getChecklistUrlList());
                save.setImgUrlList(presOfflineRecommendDTO.getPrescriptionPicUrlList());
                save.setSurveySendId(presOfflineRecommendDTO.getSurveySendId());
                save.setSurveySendAnswerList(presOfflineRecommendDTO.getSurveySendAnswerList());
                patientDiseaseRepository.update(save);

                offlineMedicalRecordGroupVO.setId(save.getId())
                        .setRecommendId(presOfflineRecommendDTO.getId())
                        .setSerialNumber(presOfflineRecommendDTO.getSerialNumber());
                try {
                    doctorFeignClient.uploadMedicalRecordMaintainGroupSerialNumber(presOfflineRecommendDTO.getSerialNumber(), save.getDoctorId(), save.getPatientId());
                } catch (Exception e) {
                    log.error("关联处方笺编号失败", e);
                }

                // 发送MQ生成用药计划
//                if (Objects.equals(save.getAssistPermission(), HealthArchivesConstants.YES)
//                        && Objects.equals(save.getPatientPermission(), HealthArchivesConstants.YES)) {
//                    MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
//                    msg.setRecomId(offlineMedicalRecordGroupVO.getRecommendId());
//                    msg.setOfflineCaseId(save.getId());
//                    msg.setRecomType(MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE);
//                    msg.setSignOrUploadDate(presOfflineRecommendDTO.getPurchaseTime());
//                    mqMessageHandler.sendMsg(generateMedicationPlanTopic, addOfflineCaseGenerateMedicationPlanTag, msg);
//                    log.info("新增线下病历发送MQ生成用药计划{}", msg);
//                }

                // 处理临观随访计划 处理生成线下临观随访
                if (HealthArchivesConstants.YES == detailVO.getIsFollowup()) {
                    if ((ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getDoctorAssistantPermission())
                            && ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getPatientPermission()))
                            && detailVO.getPrescriptionInfo().getEndTime().after(new Date())) {
                        HandleActivityFollowupDTO dto = new HandleActivityFollowupDTO();
                        Set<String> serialNumberSet = new HashSet<>();
                        serialNumberSet.add(presOfflineRecommendDTO.getSerialNumber());
                        dto.setSerialNumbers(serialNumberSet);
                        followupServiceApi.handleActivityFollowupPlan(dto);
                    }
                }
//                else {
//                    // 发送MQ生成用药计划
//                    if (Objects.equals(save.getAssistPermission(), HealthArchivesConstants.YES)
//                            && Objects.equals(save.getPatientPermission(), HealthArchivesConstants.YES)) {
//                        MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
//                        msg.setRecomId(offlineMedicalRecordGroupVO.getRecommendId());
//                        msg.setOfflineCaseId(save.getId());
//                        msg.setRecomType(MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE);
//                        msg.setSignOrUploadDate(presOfflineRecommendDTO.getPurchaseTime());
//                        mqMessageHandler.sendMsg(generateMedicationPlanTopic, addOfflineCaseGenerateMedicationPlanTag, msg);
//                        log.info("新增线下病历发送MQ生成用药计划{}", msg);
//                    }
//                }

                // this.emrCreateOfflineFollow(save, presOfflineRecommendDTO.getSerialNumber());
            } catch (Exception e) {
                patientDiseaseRepository.deleteById(save.getId());
                log.error("关联生成线下处方失败", e);
                throw new BusinessException(-1, e.getMessage());
            }
        } else {
            //保存检查单
            checklistService.saveChecklistInfo(save);
            patientDiseaseRepository.update(save);
        }
        return offlineMedicalRecordGroupVO;
    }

    /**
     * 线下病历保存线下处方
     */
    public void emrSaveOfflinePrescription(PresOfflineRecommendDTO presOfflineRecommendDTO, PatientDisease patientDisease, SupplementMedicalRecordVO supplementMedicalRecordVO) {
        if (Objects.nonNull(patientDisease.getPrescriptionInfo())) {
            try {
                assert presOfflineRecommendDTO != null;
                presOfflineRecommendDTO.setOfflineCaseId(patientDisease.getId());
                log.info("supplementMedicalRecord 补充门诊病历 关联生成线下处方 param：{}", presOfflineRecommendDTO);
                presOfflineRecommendDTO = recommendFeignClient.emrSaveOfflineRecommend(presOfflineRecommendDTO);
                log.info("supplementMedicalRecord 补充门诊病历 线下处方返回值：{}", JsonUtils.toJSONString(presOfflineRecommendDTO));
                patientDisease.setChecklistFileList(presOfflineRecommendDTO.getChecklistUrlList());
                patientDisease.setImgUrlList(presOfflineRecommendDTO.getPrescriptionPicUrlList());
                patientDisease.setSurveySendId(presOfflineRecommendDTO.getSurveySendId());
                patientDisease.setSurveySendAnswerList(presOfflineRecommendDTO.getSurveySendAnswerList());
                patientDiseaseRepository.update(patientDisease);

                supplementMedicalRecordVO.setPatientDiseaseId(patientDisease.getId())
                        .setRecommendId(presOfflineRecommendDTO.getId())
                        .setSerialNumber(presOfflineRecommendDTO.getSerialNumber());
                try {
                    doctorFeignClient.uploadMedicalRecordMaintainGroupSerialNumber(presOfflineRecommendDTO.getSerialNumber(), patientDisease.getDoctorId(), patientDisease.getPatientId());
                } catch (Exception e) {
                    log.error("supplementMedicalRecord 补充门诊病历 关联处方笺编号失败", e);
                }
            } catch (Exception e) {
                patientDiseaseRepository.deleteById(patientDisease.getId());
                log.error("supplementMedicalRecord 关联生成线下处方失败", e);
                throw new BusinessException(-1, e.getMessage());
            }
        } else {
            //保存检查单
            checklistService.saveChecklistInfo(patientDisease);
            patientDiseaseRepository.update(patientDisease);
        }
    }

    /**
     * 更新线下处方
     */
    OfflineMedicalRecordGroupVO emrUpdateOfflinePrescription(PresOfflineRecommendDTO newPresOfflineRecommendDTO,
                                                             PresOfflineRecommendDTO oldPresOfflineSubmitDTO,
                                                             PatientDisease update, PatientDisease old,
                                                             OfflineMedicalRecordDetailVO detailVO) {
        OfflineMedicalRecordGroupVO offlineMedicalRecordGroupVO = new OfflineMedicalRecordGroupVO();
        if (Objects.nonNull(update.getPrescriptionInfo())) {
            try {
                assert newPresOfflineRecommendDTO != null;
                newPresOfflineRecommendDTO.setOfflineCaseId(update.getId());
                log.info("关联更新线下处方 param：{}", newPresOfflineRecommendDTO);

                //设置需要更新的字段
                newPresOfflineRecommendDTO.dealParam(update, old);

                newPresOfflineRecommendDTO = recommendFeignClient.emrUpdateOfflinePrescription(newPresOfflineRecommendDTO);
                log.info("线下处方返回值：{}", JsonUtils.toJSONString(newPresOfflineRecommendDTO));
                update.setChecklistFileList(newPresOfflineRecommendDTO.getChecklistUrlList());
                update.setImgUrlList(newPresOfflineRecommendDTO.getPrescriptionPicUrlList());
                update.setSurveySendId(newPresOfflineRecommendDTO.getSurveySendId());
                update.setSurveySendAnswerList(newPresOfflineRecommendDTO.getSurveySendAnswerList());
                patientDiseaseRepository.update(update);

                String serialNumber = newPresOfflineRecommendDTO.getSerialNumber();
                offlineMedicalRecordGroupVO.setId(update.getId())
                        .setRecommendId(newPresOfflineRecommendDTO.getId())
                        .setSerialNumber(serialNumber);

                // 发送MQ处理用药计划
//                if (Objects.equals(update.getAssistPermission(), HealthArchivesConstants.YES)
//                        && Objects.equals(update.getPatientPermission(), HealthArchivesConstants.YES)) {
//                    MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
//                    msg.setRecomId(offlineMedicalRecordGroupVO.getRecommendId());
//                    msg.setOfflineCaseId(update.getId());
//                    msg.setRecomType(MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE);
//                    msg.setSignOrUploadDate(newPresOfflineRecommendDTO.getPurchaseTime());
//                    mqMessageHandler.sendMsg(generateMedicationPlanTopic, updateOfflineCaseGenerateMedicationPlanTag, msg);
//                    log.info("编辑线下病历用药计划发送MQ生成用药计划{}", msg);
//                }

                // 处理临观随访计划 删除原临观随访计划,并处理生成新的线下临观随访
                if (detailVO.getIsFollowup() == HealthArchivesConstants.YES) {
                    // 删除原来临观随访计划 (可能会没有，但是没关系，代码已兼容)
                    followupServiceApi.offlinePresDeleteActivityFollowupPlan(serialNumber);

                    if ((ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getDoctorAssistantPermission())
                            && ObjectUtils.equals(HealthArchivesConstants.YES, detailVO.getPatientPermission()))
                            && detailVO.getPrescriptionInfo().getEndTime().after(new Date())) {
                        HandleActivityFollowupDTO dto = new HandleActivityFollowupDTO();
                        Set<String> serialNumberSet = new HashSet<>();
                        serialNumberSet.add(serialNumber);
                        dto.setSerialNumbers(serialNumberSet);
                        followupServiceApi.handleActivityFollowupPlan(dto);
                    }
                }
//                else {
//                    // 发送MQ处理用药计划
//                    if (Objects.equals(update.getAssistPermission(), HealthArchivesConstants.YES)
//                            && Objects.equals(update.getPatientPermission(), HealthArchivesConstants.YES)) {
//                        MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
//                        msg.setRecomId(offlineMedicalRecordGroupVO.getRecommendId());
//                        msg.setOfflineCaseId(update.getId());
//                        msg.setRecomType(MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE);
//                        msg.setSignOrUploadDate(newPresOfflineRecommendDTO.getPurchaseTime());
//                        mqMessageHandler.sendMsg(generateMedicationPlanTopic, updateOfflineCaseGenerateMedicationPlanTag, msg);
//                        log.info("编辑线下病历用药计划发送MQ生成用药计划{}", msg);
//                    }
//                }

                //取消随访计划
                // followupServiceApi.daCancelFollowUpPlan(newPresOfflineRecommendDTO.getSerialNumber());
                // this.emrCreateOfflineFollow(update, newPresOfflineRecommendDTO.getSerialNumber());
            } catch (Exception e) {
                patientDiseaseRepository.update(old);

                //失败时线下处方回滚，设置需要更新的字段
                oldPresOfflineSubmitDTO.dealParam(update, old);
                newPresOfflineRecommendDTO = recommendFeignClient.emrUpdateOfflinePrescription(oldPresOfflineSubmitDTO);
                log.info("失败时，线下处方回滚返回值：{}", JsonUtils.toJSONString(newPresOfflineRecommendDTO));
                update.setChecklistFileList(newPresOfflineRecommendDTO.getChecklistUrlList());
                update.setImgUrlList(newPresOfflineRecommendDTO.getPrescriptionPicUrlList());
                update.setSurveySendId(newPresOfflineRecommendDTO.getSurveySendId());
                update.setSurveySendAnswerList(newPresOfflineRecommendDTO.getSurveySendAnswerList());
                patientDiseaseRepository.update(update);

                log.error("关联生成线下处方失败", e);
                throw new BusinessException(-1, e.getMessage());
            }
        }
        return offlineMedicalRecordGroupVO;
    }

    /**
     * 更新线下处方
     */
    void emrUpdateOfflinePrescription(PresOfflineRecommendDTO newPresOfflineRecommendDTO,
                                                             PresOfflineRecommendDTO oldPresOfflineSubmitDTO,
                                                             PatientDisease update, PatientDisease old,
                                                             SupplementMedicalRecordVO detailVO) {
        if (Objects.nonNull(update.getPrescriptionInfo())) {
            try {
                assert newPresOfflineRecommendDTO != null;
                newPresOfflineRecommendDTO.setOfflineCaseId(update.getId());
                log.info("关联更新线下处方 param：{}", newPresOfflineRecommendDTO);

                //设置需要更新的字段
                newPresOfflineRecommendDTO.dealParam(update, old);

                newPresOfflineRecommendDTO = recommendFeignClient.emrUpdateOfflinePrescription(newPresOfflineRecommendDTO);
                log.info("线下处方返回值：{}", JsonUtils.toJSONString(newPresOfflineRecommendDTO));
                update.setChecklistFileList(newPresOfflineRecommendDTO.getChecklistUrlList());
                update.setImgUrlList(newPresOfflineRecommendDTO.getPrescriptionPicUrlList());
                update.setSurveySendId(newPresOfflineRecommendDTO.getSurveySendId());
                update.setSurveySendAnswerList(newPresOfflineRecommendDTO.getSurveySendAnswerList());
                patientDiseaseRepository.update(update);

                String serialNumber = newPresOfflineRecommendDTO.getSerialNumber();
                detailVO.setPatientDiseaseId(update.getId())
                        .setRecommendId(newPresOfflineRecommendDTO.getId())
                        .setSerialNumber(serialNumber);

                // 发送MQ处理用药计划
//                if (Objects.equals(update.getAssistPermission(), HealthArchivesConstants.YES)
//                        && Objects.equals(update.getPatientPermission(), HealthArchivesConstants.YES)) {
//                    MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
//                    msg.setRecomId(detailVO.getRecommendId());
//                    msg.setOfflineCaseId(update.getId());
//                    msg.setRecomType(MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE);
//                    msg.setSignOrUploadDate(newPresOfflineRecommendDTO.getPurchaseTime());
//                    mqMessageHandler.sendMsg(generateMedicationPlanTopic, updateOfflineCaseGenerateMedicationPlanTag, msg);
//                    log.info("编辑线下病历用药计划发送MQ生成用药计划{}", msg);
//                }
            } catch (Exception e) {
                patientDiseaseRepository.update(old);

                //失败时线下处方回滚，设置需要更新的字段
                oldPresOfflineSubmitDTO.dealParam(update, old);
                newPresOfflineRecommendDTO = recommendFeignClient.emrUpdateOfflinePrescription(oldPresOfflineSubmitDTO);
                log.info("失败时，线下处方回滚返回值：{}", JsonUtils.toJSONString(newPresOfflineRecommendDTO));
                update.setChecklistFileList(newPresOfflineRecommendDTO.getChecklistUrlList());
                update.setImgUrlList(newPresOfflineRecommendDTO.getPrescriptionPicUrlList());
                update.setSurveySendId(newPresOfflineRecommendDTO.getSurveySendId());
                update.setSurveySendAnswerList(newPresOfflineRecommendDTO.getSurveySendAnswerList());
                patientDiseaseRepository.update(update);

                log.error("关联生成线下处方失败", e);
                throw new BusinessException(-1, e.getMessage());
            }
        }
    }

    /**
     * 保存历史诊断
     */
    void saveHistoryDiagnosis(List<DiagnosisDTO> diagnosisList, Long businessId) {
        try {
            //西医诊断
            List<DiagnosisDTO> westDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> diagnosisDTO.getDiagnosisType() == HealthArchivesConstants.DIAGNOSIS_TYPE_WEST).collect(Collectors.toList());
            //中医诊断
            List<DiagnosisDTO> chineseDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> diagnosisDTO.getDiagnosisType() == HealthArchivesConstants.DIAGNOSIS_TYPE_CHINESE).collect(Collectors.toList());
            HistoryDiagnosisParam build = HistoryDiagnosisParam.builder().businessId(businessId).role(UserUtil.getRole()).build();
            if (CollUtil.isNotEmpty(westDiagnosis)) {
                build.setWestDiagnosis(westDiagnosis);
            }
            if (CollUtil.isNotEmpty(chineseDiagnosis)) {
                build.setChineseDiagnosis(chineseDiagnosis);
            }
            log.info("记录历史诊断：pram：{}", build);
            recommendFeignClient.saveHistoryDiagnosis(build);
        } catch (Exception e) {
            log.error("线下病历历史诊断保存失败：", e);
            throw new BusinessException(-1, e.getMessage());
        }
    }

    void saveHistoryDiagnosisNotAuth(List<DiagnosisDTO> diagnosisList, Long businessId,Integer role) {
        try {
            //西医诊断
            List<DiagnosisDTO> westDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> diagnosisDTO.getDiagnosisType() == HealthArchivesConstants.DIAGNOSIS_TYPE_WEST).collect(Collectors.toList());
            //中医诊断
            List<DiagnosisDTO> chineseDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> diagnosisDTO.getDiagnosisType() == HealthArchivesConstants.DIAGNOSIS_TYPE_CHINESE).collect(Collectors.toList());
            HistoryDiagnosisParam build = HistoryDiagnosisParam.builder().businessId(businessId).role(role).build();
            if (CollUtil.isNotEmpty(westDiagnosis)) {
                build.setWestDiagnosis(westDiagnosis);
            }
            if (CollUtil.isNotEmpty(chineseDiagnosis)) {
                build.setChineseDiagnosis(chineseDiagnosis);
            }
            log.info("记录历史诊断：pram：{}", build);
            recommendFeignClient.saveHistoryDiagnosis(build);
        } catch (Exception e) {
            log.error("线下病历历史诊断保存失败：", e);
            throw new BusinessException(-1, e.getMessage());
        }
    }

    /**
     * 发送完成建档工单消息
     */
    void handelWorkOrder(OfflineMedicalRecordDetailVO detail, Integer workOrderType) {
        HandleWorkOrderMqMsg workOrderMqMsg = HandleWorkOrderMqMsg.builder().patientId(detail.getPatientId()).ucPatientId(detail.getUcPatientId()).ucDoctorId(detail.getUcDoctorId()).doctorId(detail.getDoctorId()).ucDoctorId(detail.getUcDoctorId()).workOrderType(workOrderType).build();
        mqMessageHandler.sendMsg(handleWorkOrderTopic, handleWorkOrderTag, workOrderMqMsg);
    }

    /**
     * 发送完成建档工单消息
     */
    void handelWorkOrder(SupplementMedicalRecordDTO detail, Integer workOrderType) {
        HandleWorkOrderMqMsg workOrderMqMsg = HandleWorkOrderMqMsg.builder().patientId(detail.getPatientId()).ucPatientId(detail.getUcPatientId()).ucDoctorId(detail.getUcDoctorId()).doctorId(detail.getDoctorId()).ucDoctorId(detail.getUcDoctorId()).workOrderType(workOrderType).build();
        mqMessageHandler.sendMsg(handleWorkOrderTopic, handleWorkOrderTag, workOrderMqMsg);
    }

    /**
     * 返回临观组
     */
    Long getActivityGroupId(PatientDisease patientDisease) {
        try {
            if (!YesNoEnum.isYes(patientDisease.getIsFollowup())) {
                return null;
            }
            Boolean result = doctorFeignClient.checkCanInGroupByPatientId(patientDisease.getPatientId());
            log.info("检查患者是否在临观组:{}", result);
            return BooleanUtil.isTrue(result) ? patientDisease.getPrescriptionInfo().getActivityId() : null;
        } catch (Exception e) {
            log.error("返回临观组失败", e);
        }
        return null;
    }

    /**
     * 更新im消息
     */
    void updateIm(PatientDisease patientDisease, OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO) {
        MessageDadaDTO messageDadaDTO = new MessageDadaDTO();
        messageDadaDTO.setCaseId(patientDisease.getId());
        messageDadaDTO.setUcUserId(UserUtil.getUserId().toString());
        messageDadaDTO.setMsgId(patientDisease.getMsgId());
        Map<String, Object> diseaseMsgContentMap = this.getDiseaseMsgContentMap(offlineMedicalRecordDetailVO, patientDisease);
        messageDadaDTO.setData(diseaseMsgContentMap);
        log.info("调用IM更新卡片消息：messageDadaDTO:{}", messageDadaDTO);
        CommonResponse<Void> commonResponse = null;
        try {
            commonResponse = imServiceApi.updateMessageData(messageDadaDTO);
        } catch (Exception e) {
            log.error("调用IM服务更新卡片消息异常", e);
        }
        log.info("患者更新病历同步更新卡片消息：messageId:{},commonResponse:{}", patientDisease.getMsgId(), JsonUtils.toJSONString(commonResponse));
    }

    /**
     * 更新线下处方
     */
    OfflineMedicalRecordGroupVO updateOfflinePrescription(OfflineMedicalRecordDetailVO oldOfflineMedicalRecordDetailVO,
                                                          OfflineMedicalRecordDetailVO offlineMedicalRecordDetailVO,
                                                          PatientDisease updatedPatientDisease) {
        OfflineMedicalRecordGroupVO offlineMedicalRecordGroupVO = new OfflineMedicalRecordGroupVO();
        offlineMedicalRecordGroupVO.setId(updatedPatientDisease.getId());
        //原病历 处方信息
        PatientDisease oldPatientDisease = new PatientDisease();
        BeanUtil.copyProperties(oldOfflineMedicalRecordDetailVO, oldPatientDisease);
        PresOfflineRecommendDTO oldPresOfflineSubmitDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(oldOfflineMedicalRecordDetailVO);
        log.info("原病历处方参数：{}", oldPresOfflineSubmitDTO);
        //更新病历 处方信息
        PresOfflineRecommendDTO newPresOfflineRecommendDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(offlineMedicalRecordDetailVO);
        log.info("新病历处方参数：{}", newPresOfflineRecommendDTO);

        /**
         * 1、旧 null，      新 null     不处理
         * 2、旧 非 null，   新 null     标记删除
         * 3、旧 null ，     新 非 null   插入
         * 4、旧 非 null，   新 非 null   更新
         * ------------------
         * 更新时：
         * 原来不参加活动，新参加活动，插入活动表信息
         * 旧 参加活动   业务禁止
         */
        //1、更新为不带处方
        if (Objects.nonNull(oldPresOfflineSubmitDTO) && Objects.isNull(newPresOfflineRecommendDTO)) {
            this.deleteOfflinePrescription(oldPresOfflineSubmitDTO, updatedPatientDisease);
        }
        //2、更新为带处方
        //旧无处方、新有处方，直接调用关联生成线下处方接口
        else if (Objects.isNull(oldPresOfflineSubmitDTO) && Objects.nonNull(newPresOfflineRecommendDTO)) {
            //生成线下处方
            offlineMedicalRecordGroupVO = this.emrSaveOfflinePrescription(newPresOfflineRecommendDTO, updatedPatientDisease, offlineMedicalRecordDetailVO);
        }
        //3、更新处方信息
        else if (Objects.nonNull(oldPresOfflineSubmitDTO)) {
            //更新线下处方
            offlineMedicalRecordGroupVO = this.emrUpdateOfflinePrescription(newPresOfflineRecommendDTO, oldPresOfflineSubmitDTO,
                    updatedPatientDisease, oldPatientDisease, offlineMedicalRecordDetailVO);
        } else {
            //更新检查单
            checklistService.removeCheckListByCaseId(updatedPatientDisease.getId());
            checklistService.saveChecklistInfo(updatedPatientDisease);
            patientDiseaseRepository.update(updatedPatientDisease);
        }
        return offlineMedicalRecordGroupVO;
    }

    /**
     * 更新线下处方
     */
    SupplementMedicalRecordVO updateOfflinePrescription(SupplementMedicalRecordDTO oldSupplementMedicalRecordDTO,
                                                          SupplementMedicalRecordDTO supplementMedicalRecordDTO,
                                                          PatientDisease updatedPatientDisease,
                                                          SupplementMedicalRecordVO supplementMedicalRecordVO) {
        supplementMedicalRecordVO.setPatientDiseaseId(updatedPatientDisease.getId());
        //原病历 处方信息
        PatientDisease oldPatientDisease = new PatientDisease();
        BeanUtil.copyProperties(oldSupplementMedicalRecordDTO, oldPatientDisease);
        PresOfflineRecommendDTO oldPresOfflineSubmitDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(oldSupplementMedicalRecordDTO);
        log.info("原病历处方参数：{}", oldPresOfflineSubmitDTO);
        //更新病历 处方信息
        PresOfflineRecommendDTO newPresOfflineRecommendDTO = PresOfflineRecommendDTO.buildByOfflineMedicalRecordDetailVO(supplementMedicalRecordDTO);
        log.info("新病历处方参数：{}", newPresOfflineRecommendDTO);

        /**
         * 1、旧 null，      新 null     不处理
         * 2、旧 非 null，   新 null     标记删除
         * 3、旧 null ，     新 非 null   插入
         * 4、旧 非 null，   新 非 null   更新
         * ------------------
         * 更新时：
         * 原来不参加活动，新参加活动，插入活动表信息
         * 旧 参加活动   业务禁止
         */
        //1、更新为不带处方
        if (Objects.nonNull(oldPresOfflineSubmitDTO) && Objects.isNull(newPresOfflineRecommendDTO)) {
            this.deleteOfflinePrescription(oldPresOfflineSubmitDTO, updatedPatientDisease);
        }
        //2、更新为带处方
        //旧无处方、新有处方，直接调用关联生成线下处方接口
        else if (Objects.isNull(oldPresOfflineSubmitDTO) && Objects.nonNull(newPresOfflineRecommendDTO)) {
            //生成线下处方
            this.emrSaveOfflinePrescription(newPresOfflineRecommendDTO, updatedPatientDisease, supplementMedicalRecordVO);
        }
        //3、更新处方信息
        else if (Objects.nonNull(oldPresOfflineSubmitDTO)) {
            //更新线下处方
            this.emrUpdateOfflinePrescription(newPresOfflineRecommendDTO, oldPresOfflineSubmitDTO,
                    updatedPatientDisease, oldPatientDisease, supplementMedicalRecordVO);
        } else {
            //更新检查单
            checklistService.removeCheckListByCaseId(updatedPatientDisease.getId());
            checklistService.saveChecklistInfo(updatedPatientDisease);
            patientDiseaseRepository.update(updatedPatientDisease);
        }
        return supplementMedicalRecordVO;
    }

    /**
     * 线下处方删除
     */
    void deleteOfflinePrescription(PresOfflineRecommendDTO oldPresOfflineSubmitDTO, PatientDisease update) {
        if (oldPresOfflineSubmitDTO == null) {
            log.info("无旧处方信息，不处理");
            return;
        }
        //标记删除
        PresOfflineRecommendDTO newPresOfflineSubmitDTO = new PresOfflineRecommendDTO();
        BeanUtils.copyProperties(oldPresOfflineSubmitDTO, newPresOfflineSubmitDTO);
        newPresOfflineSubmitDTO.setOfflineCaseId(oldPresOfflineSubmitDTO.getOfflineCaseId());
        newPresOfflineSubmitDTO.setDelFlag(HealthArchivesConstants.YES);
        log.info("线下病历删除参数：{}", newPresOfflineSubmitDTO);
        PresOfflineRecommendDTO dto = recommendFeignClient.emrUpdateOfflinePrescription(newPresOfflineSubmitDTO);

        // 发送MQ处理用药计划
//        if (Objects.equals(update.getAssistPermission(), HealthArchivesConstants.YES)
//                && Objects.equals(update.getPatientPermission(), HealthArchivesConstants.YES)) {
//            MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
//            msg.setRecomId(dto.getId());
//            msg.setOfflineCaseId(update.getId());
//            msg.setRecomType(MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE);
//            mqMessageHandler.sendMsg(generateMedicationPlanTopic, deleteOfflineCaseMedicationPlanTag, msg);
//            log.info("编辑线下病历用药计划发送MQ生成用药计划{}", msg);
//        }

        // 处理删除临观
        if (oldPresOfflineSubmitDTO.getIsFollowup() == HealthArchivesConstants.YES) {
            // 删除原来临观随访计划 (可能会没有，但是没关系，代码已兼容)
            followupServiceApi.offlinePresDeleteActivityFollowupPlan(oldPresOfflineSubmitDTO.getSerialNumber());
        }
    }

    String getRoleName(Integer role, Integer nowRole) {
        AccountTypeEnum accountTypeEnum = AccountTypeEnum.getByValue(role);
        String roleName = null;
        switch (accountTypeEnum) {
            case ASSISTANT:
                roleName = "医助";
                break;
            case DOCTOR_ASSISTANT:
                roleName = AccountTypeEnum.isPatient(nowRole) || AccountTypeEnum.isDoctor(nowRole) ? "医助" : "健管";
                break;
            case DOCTOR_HELPER:
                roleName = AccountTypeEnum.DOCTOR_HELPER.getDescription();
                break;
            default:
                roleName = accountTypeEnum.getDescription();
        }
        return roleName;
    }

    /**
     * 处理姓名
     */
    void dealOfflineMedicalRecordVoName(List<OfflineMedicalRecordVO> offlineMedicalRecordVoList) {
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        for (OfflineMedicalRecordVO offlineMedicalRecordVO : offlineMedicalRecordVoList) {
            // TODO 枚举补充完就调整
            if (Objects.nonNull(offlineMedicalRecordVO.getOperateType()) && 13 == offlineMedicalRecordVO.getOperateType()) {
                continue;
            }
            String createBy = StringUtil.getName(offlineMedicalRecordVO.getCreateBy());
            createBy = Objects.nonNull(offlineMedicalRecordVO.getCreateType()) ? this.getRoleName(offlineMedicalRecordVO.getCreateType(), role) + StrPool.DASHED + createBy : createBy;
            // createBy = Objects.equals(role, offlineMedicalRecordVO.getCreateType()) && Objects.equals(userId, offlineMedicalRecordVO.getCreateId()) ? "本人" : createBy;
            offlineMedicalRecordVO.setCreateBy(createBy);

            if (Objects.nonNull(offlineMedicalRecordVO.getUploaderType())) {
                String changeName = this.getRoleName(offlineMedicalRecordVO.getUploaderType(), role);
                changeName = changeName + StrPool.DASHED + StringUtil.getName(offlineMedicalRecordVO.getUploader());
                // changeName = Objects.equals(role, offlineMedicalRecordVO.getUploaderType()) && Objects.equals(userId, offlineMedicalRecordVO.getUploaderId()) ? "本人" : changeName;
                offlineMedicalRecordVO.setChangeName(changeName);
            }
        }
    }

    /**
     * 处理姓名
     */
    void dealOfflineMedicalRecordVoName(OfflineMedicalRecordVO offlineMedicalRecordVO) {
        String createBy = StringUtil.getName(offlineMedicalRecordVO.getCreateBy());
        createBy = Objects.nonNull(offlineMedicalRecordVO.getCreateType()) ? this.getRoleName(offlineMedicalRecordVO.getCreateType(), AccountTypeEnum.ASSISTANT.getValue()) + StrPool.DASHED + createBy : createBy;
        offlineMedicalRecordVO.setCreateBy(createBy);

        if (Objects.nonNull(offlineMedicalRecordVO.getUploaderType())) {
            String changeName = this.getRoleName(offlineMedicalRecordVO.getUploaderType(), AccountTypeEnum.ASSISTANT.getValue());
            changeName = changeName + StrPool.DASHED + StringUtil.getName(offlineMedicalRecordVO.getUploader());
            offlineMedicalRecordVO.setChangeName(changeName);
        }
    }
}
