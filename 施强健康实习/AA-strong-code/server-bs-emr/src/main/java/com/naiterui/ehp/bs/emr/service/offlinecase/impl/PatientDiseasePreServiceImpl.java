package com.naiterui.ehp.bs.emr.service.offlinecase.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.PrivateChatGroupInfoVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDiseasePre;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseasePreRepository;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseaseRepository;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseasePreService;
import com.naiterui.ehp.bs.emr.utils.DateUtil;
import com.naiterui.ehp.bs.emr.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.emr.vo.DiseaseMessageVO;
import com.naiterui.ehp.bs.emr.vo.InnerBindBdInfoVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import com.naiterui.ehp.bs.emr.vo.offlinecase.PreOfflineMedicalRecordDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * 预线下病历
 */
@Service
@Slf4j
public class PatientDiseasePreServiceImpl implements IPatientDiseasePreService  {

    @Autowired
    private PatientDiseasePreRepository patientDiseasePreRepository;

    @Autowired
    private PatientDiseaseRepository patientDiseaseRepository;

    @Autowired
    private IRecommendFeignClient recommendFeignClient;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IPatientCaseService patientCaseService;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Value("${emr.img.url}")
    private String filePrefix;

    @Value("${msg.patient-upload-pre-offline.patient}")
    private String patientUploadPreOfflineToPatient;
    @Value("${msg.patient-upload-pre-offline.doctor}")
    private String patientUploadPreOfflineToDoctor;
    @Value("${msg.patient-upload-pre-offline.bd}")
    private String patientUploadPreOfflineToBD;
    @Value("${msg.patient-upload-pre-offline.da}")
    private String patientUploadPreOfflineToDA;
    @Value("${msg.patient-upload-pre-offline.highlight}")
    private String patientUploadPreOfflineHighlight;

    /**
     * 与上传线下病历相比减少下面步骤
     * //2、防重复提交 同一个上传人，同一个患者 10秒内只能提交一次
     * // 数据完善度统计
     * //4、保存线下处方
     * //5、记录历史诊断
     * //6、调用日志服务，存储操作日志
     * //7、上传线下病历，发送完成建档工单消息
     * @param request
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addPreOfflineCase(PreOfflineMedicalRecordDetailVO request) {
        // 升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        checkWesternDiagnosis(request.getDiagnosisList());
        //1、参数校验
        request.checkSavePreOfflineCase(filePrefix);

        //3、保存预线下病历
        PatientDiseasePre patientDiseasePre = new PatientDiseasePre();
        BeanUtil.copyProperties(request, patientDiseasePre);
        if (Objects.equals(request.getId(), "null")) {
            patientDiseasePre.setId(null);
        }
        patientDiseasePre.setDealFlag(0);
        reSubmit(patientDiseasePre.getUcDoctorId(), patientDiseasePre.getUcPatientId());

        //复诊预约优化迭代注释下面代码 2023-08-18 by liping
        //如果当前医患已存在预线下病历，则走编辑逻辑
//        PreOfflineMedicalRecordDetailVO vo = getPreOfflineCaseDetailByUcUserId(patientDiseasePre.getUcDoctorId(), patientDiseasePre.getUcPatientId());
//        if (Objects.equals(vo.getPreOfflineIsExist(), YesNoEnum.YES.getValue())) {
//            updatePreOfflineCase(request);
//            return vo.getId();
//        }

        PatientDiseasePre save;
        if (StringUtils.isNotBlank(patientDiseasePre.getId())) {
            // 因为预病历id提前生成了，这里由save改成update
            save = patientDiseasePreRepository.update(patientDiseasePre);
        } else {
            save = patientDiseasePreRepository.save(patientDiseasePre);
        }

        log.info("保存预线下病历:{}", save);

        //患者完善信息调用保存接口
        ImproveInformationRequest improveInformationRequest = buildImproveInformationRequest(request);
        patientFacade.improveInformation(improveInformationRequest);

        // 获取私聊群id
        String privateGroupId = getPrivateGroupId(patientDiseasePre);
        // 校验BD是否在私聊群中
        checkAndDealBdIsInPrivateGroup(privateGroupId, patientDiseasePre.getDoctorId());
        if (privateGroupId != null) {
            // 发送卡片消息到私聊群
            sendDiseaseMsgToAssistantPatientGroup(request, patientDiseasePre, privateGroupId);
            // 发送系统消息到私聊群
            uploadPreOffLineCaseSendSystemMsg(privateGroupId, save.getId());
        } else {
            log.error("未获取到私聊群id，预病历卡片消息，系统消息未发送：{}", patientDiseasePre);
        }
        return save.getId();
    }

    private void checkAndDealBdIsInPrivateGroup(String privateGroupId, Long doctorId) {
        // 查询此群聊是否存在
        CommonResponse<PrivateChatGroupInfoVO> commonResponse = imServiceApi.getPrivateGroupByGroupIdReal(privateGroupId);
        // 已经存在此群
        if (commonResponse.isSuccess() && commonResponse.getData() != null){
            InnerBindBdInfoVO vo = doctorFeignClient.getDoctorBindBdByDoctorId(doctorId);
            if (vo == null) {
                return;
            }
            // 检验BD是否在群内
            boolean isExist = false;
            for (GroupMemberInfoVO groupMemberInfoVO : commonResponse.getData().getDoctorAssistantInfos()){
                // 判断是否存在 userType + ucUserId
                if (groupMemberInfoVO.getUcUserId().equals(vo.getBdUcUserId()) && groupMemberInfoVO.getIdentityType().equals(GroupMemberContant.ASSISTANT) ){
                    isExist = true;
                }
            }
            if (!isExist) {
                GroupMemberDTO bd = new GroupMemberDTO();
                bd.setGroupId(commonResponse.getData().getGroupId());
                bd.setIdentityType(GroupMemberContant.ASSISTANT);
                bd.setUserId(vo.getBdUcUserId());
                bd.setUsername(vo.getBdName());
                CommonResponse<Void> response = imServiceApi.addGroupMember(bd);
                if (!response.isSuccess()){
                    log.error("add Private-Group error bd-userId:{}, CommonResponse:{}, group:{}", vo.getBdUcUserId(), response, privateGroupId);
                }
                log.info("add Private-Group success bd-userId:{}, CommonResponse:{}, group:{}", vo.getBdUcUserId(), response, privateGroupId);
            }
        }
    }

    /**
     * 避免重复提交
     */
    private void reSubmit(Long ucDoctorId, Long ucPatientId) {
        //2、防重复提交 同一个上传人，同一个患者 5秒内只能提交一次
        String key = RedisKeyGenerator.genEmrUploadPreOffLineKey(ucDoctorId, ucPatientId);
        boolean existsKey = RedisUtil.keyOps().existsKey(key);
        AssertUtils.isTrue(!existsKey, BusinessExceptionEnum.CASE_REPEATED_SUBMIT.getValue());
        RedisUtil.valueOps().set(key, "1");
        RedisUtil.keyOps().expire(key, 5);
    }

    private String getPrivateGroupId(PatientDiseasePre patientDiseasePre) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(patientDiseasePre.getUcPatientId(), patientDiseasePre.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (response.isSuccess() && response.getData() != null) {
            return response.getData().getPrivateGroupId();
        }
        return null;
    }

    private ImproveInformationRequest buildImproveInformationRequest(PreOfflineMedicalRecordDetailVO vo) {
        ImproveInformationRequest request = new ImproveInformationRequest();
        request.setName(vo.getPatientName());
        request.setGender(vo.getPatientGender());
        request.setUcPatientId(vo.getUcPatientId());
        request.setBirthday(DateUtil.birthDaydateDeal(vo.getPatientBirth()));
        return request;
    }

    private void checkWesternDiagnosis(List<DiagnosisDTO> diagnosisList) {
        if (CollectionUtil.isEmpty(diagnosisList)) {
            return;
        }
        // 1.获取最新的西医诊断信息
        Set<Long> diagnosisIds = diagnosisList.stream().filter(diagnosisDTO -> ObjectUtil.equal(diagnosisDTO.getDiagnosisType(), 1))
                .map(DiagnosisDTO::getDiagnosisId)
                .collect(Collectors.toSet());
        Set<DiagnosisDTO> filterDiagnosis = diagnosisList.stream().filter(diagnosisDTO -> ObjectUtil.equal(diagnosisDTO.getDiagnosisType(), 1))
                .collect(Collectors.toSet());

        if (CollectionUtil.isEmpty(diagnosisIds)) {
            return;
        }
        Map<String, Long> lastNameDiagnosisIdMap = recommendFeignClient.findWesternDiagnosisByIds(diagnosisIds);
        // 2.筛选出ICD-10中不存在的诊断,抛错 .. 如果ICD-10存在但是id不一致，自动更新
        Set<String> notIcd10DiagonsisNames = Sets.newHashSet();
        filterDiagnosis.forEach(diagnosisRecomBO -> {
            if (!lastNameDiagnosisIdMap.containsKey(diagnosisRecomBO.getDiagnosisName())) {
                notIcd10DiagonsisNames.add(diagnosisRecomBO.getDiagnosisName());
            } else {
                Long newDiagnosisId = lastNameDiagnosisIdMap.get(diagnosisRecomBO.getDiagnosisName());
                Long oldDiagnosisId = diagnosisRecomBO.getDiagnosisId();
                if (ObjectUtil.notEqual(oldDiagnosisId, newDiagnosisId)) {
                    diagnosisRecomBO.setDiagnosisId(newDiagnosisId);
                    log.info("诊断：{} 的id由原 {} 自动更新为最新的ICD-10的id：{}", diagnosisRecomBO.getDiagnosisName(), oldDiagnosisId, newDiagnosisId);
                }
            }
        });
        if (CollectionUtil.isNotEmpty(notIcd10DiagonsisNames)) {
            String errorMsg = String.join("；", notIcd10DiagonsisNames) + " 与icd-10无法匹配成功，请重新选择";
            throw new BusinessException(13050202, errorMsg);
        }
    }

    private void sendDiseaseMsgToAssistantPatientGroup(PreOfflineMedicalRecordDetailVO paramVO, PatientDiseasePre patientDiseasePre, String privateGroupId) {
        String msgId = "";
        try {
            CustomMessageDTO messageDTO = new CustomMessageDTO();
            messageDTO.setFromType(UserTypeEnum.PATIENT);
            messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            messageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
            messageDTO.setFrom(UserUtil.getUserId().toString());
            messageDTO.setTo(privateGroupId);
            //设置消息内容体
            messageDTO.setData(this.getDiseaseMsgContentMap(paramVO, patientDiseasePre));
            log.info("上传预线下病历，使用群组id发送im消息，消息内容={}", messageDTO);
            CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
            log.info("上传预线下病历，使用群组id发送im消息，结果={}", commonResponse);
            MsgVO data = commonResponse.getData();
            msgId = data.getMsgId();
        } catch (Exception e) {
            log.error("发送消息异常,params:{}", patientDiseasePre.getUcDoctorId(), e);
        }
        patientDiseasePre.setMsgId(msgId);
        patientDiseasePreRepository.update(patientDiseasePre);
    }

    private void uploadPreOffLineCaseSendSystemMsg(String privateGroupId, String caseId) {
        try {
            // 发送系统消息
            Map<String, Object> map = new HashMap<>();
            map.put("toPatient", patientUploadPreOfflineToPatient);
            map.put("toDoctor", patientUploadPreOfflineToDoctor);
            map.put("toBd", patientUploadPreOfflineToBD);
            map.put("toDa", patientUploadPreOfflineToDA);
            map.put("highlight", patientUploadPreOfflineHighlight);
            map.put("preOfflineCaseId", caseId);
            log.info("上传预线下病历，发送系统消息，消息内容={}", map);
            CommonResponse<MsgVO> systemMsgResponse = imServiceApi.sendCustomMessageToGroupByAdmin(privateGroupId, String.valueOf(MsgTypeEnum.PATIENT_UPLOAD_PRE_PATIENT_DISEASE.getBusinessType()), map);
            log.info("上传预线下病历，发送系统消息，结果={}", systemMsgResponse);
        } catch (Exception e) {
            log.error("发送系统消息异常，privateGroupId:{}", privateGroupId, e);
        }
    }

    private Map<String, Object> getDiseaseMsgContentMap(PreOfflineMedicalRecordDetailVO vo, PatientDiseasePre patientDiseasePre) {
        DiseaseMessageVO messageVO = new DiseaseMessageVO();
        BeanUtils.copyProperties(vo, messageVO);
        PatientDisease.PrescriptionInfo prescriptionInfo = vo.getPrescriptionInfo();
        if (Objects.nonNull(prescriptionInfo)) {
            List<String> medicationNames = prescriptionInfo.getMedicationNames();
            messageVO.setMedicationNames(CollectionUtils.isNotEmpty(medicationNames) ? String.join("，", medicationNames) : "");
        }
        ImageUrlUtil.replaceUrlRemovePrefix(vo.getImgUrlList(), filePrefix);
        List<String> imgUrls = Optional.ofNullable(vo.getImgUrlList()).map(imgUrlList -> imgUrlList.stream().map(PatientDisease.FileVO::getFilePath).collect(Collectors.toList())).orElse(new ArrayList<>());
        String imgStr = JSON.toJSONString(imgUrls);
        messageVO.setArchiveFlag(buildArchiveFlag(patientDiseasePre.getUcDoctorId(), patientDiseasePre.getUcPatientId()));
        messageVO.setImgUrls(imgStr);
        messageVO.setOfflineDiagnosis(buildOfflineDiagnosisStr(vo.getDiagnosisList()));
        messageVO.setId(patientDiseasePre.getId());
        messageVO.setJumpFlag(0);
        return JSON.parseObject(JSON.toJSONString(messageVO), Map.class);
    }

    private String buildOfflineDiagnosisStr(List<DiagnosisDTO> diagnosisList) {
        String returnStr = "";
        if (CollUtil.isNotEmpty(diagnosisList)) {
            returnStr = diagnosisList.stream().map(DiagnosisDTO::getDiagnosisName).collect(Collectors.joining(", "));
        }
        return returnStr;
    }

    private Integer buildArchiveFlag(Long ucDoctorId, Long ucPatientId) {
        return patientCaseService.checkPatientIsArchive(ucDoctorId, ucPatientId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updatePreOfflineCase(PreOfflineMedicalRecordDetailVO request) {
        // 升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        checkWesternDiagnosis(request.getDiagnosisList());

        //1.参数校验
        String caseId = request.getId();
        PatientDiseasePre patientDiseasePre = patientDiseasePreRepository.get(caseId);
        request.checkUpdatePreOfflineCase(filePrefix);
        request.updateByPatientDiseasePre(patientDiseasePre);
        reSubmit(patientDiseasePre.getUcDoctorId(), patientDiseasePre.getUcPatientId());

        PreOfflineMedicalRecordDetailVO oldOfflineMedicalRecordDetailVO = new PreOfflineMedicalRecordDetailVO();
        BeanUtil.copyProperties(patientDiseasePre, oldOfflineMedicalRecordDetailVO);
        log.info("旧预线下病历:{}", JsonUtils.toJSONString(oldOfflineMedicalRecordDetailVO));

        //4.更新数据
        PatientDiseasePre updatedPatientDiseasePre = new PatientDiseasePre();
        BeanUtil.copyProperties(request, updatedPatientDiseasePre);
        updatedPatientDiseasePre.setMsgId(patientDiseasePre.getMsgId());
        patientDiseasePreRepository.update(updatedPatientDiseasePre);

        return caseId;
    }

    @Override
    public PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetail(String id) {
        PatientDiseasePre patientDiseasePre = patientDiseasePreRepository.findById(id).orElse(null);
        return dealPreOfflineMedicalRecordDetailVO(patientDiseasePre);
    }

    @Override
    public PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetailByIdOrUcId(String id, Long ucDoctorId, Long ucPatientId) {
        PreOfflineMedicalRecordDetailVO vo;
        // 如果点击去整理，客户端入参为预病历id-根据id查询线下病历直接返回
        if (!Objects.equals(id, "null") && StringUtils.isNotBlank(id)) {
            vo = buildPreOfflineMedicalRecordDetailVOById(id);
        // 如果上传下线病历，客户端入参为用户中心id-根据用户中心id查询最新未整理的线下病历返回
        } else if (!(Objects.equals(ucDoctorId, 0L) || Objects.equals(ucPatientId, 0L))) {
            vo = buildPreOfflineMedicalRecordDetailVOByUcUserId(ucDoctorId, ucPatientId);
        } else {
            log.error("getPreOfflineCaseDetailByIdOrUcId参数错误");
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
        }
        return vo;
    }

    private PreOfflineMedicalRecordDetailVO buildPreOfflineMedicalRecordDetailVOByUcUserId(Long ucDoctorId, Long ucPatientId) {
        PreOfflineMedicalRecordDetailVO vo = getPreOfflineCaseDetailByUcUserId(ucDoctorId, ucPatientId);
        vo.setShowPreOfflineIsExist(vo.getPreOfflineIsExist());
        return vo;
    }

    private PreOfflineMedicalRecordDetailVO buildPreOfflineMedicalRecordDetailVOById(String id) {
        PreOfflineMedicalRecordDetailVO vo = new PreOfflineMedicalRecordDetailVO();
        PatientDiseasePre patientDiseasePre = patientDiseasePreRepository.findById(id).orElse(null);
        if (null != patientDiseasePre) {
            if (Objects.equals(patientDiseasePre.getDealFlag(), YesNoEnum.NO.getValue())) {
                BeanUtils.copyProperties(patientDiseasePre, vo);
                vo.dealResult(filePrefix, patientDiseasePre);
                vo.setShowPreOfflineIsExist(YesNoEnum.YES.getValue());
            } else {
                vo.setShowPreOfflineIsExist(YesNoEnum.NO.getValue());
            }
        } else {
            vo.setShowPreOfflineIsExist(YesNoEnum.NO.getValue());
        }
        return vo;
    }

    @Override
    public PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetailByUcUserId(Long ucDoctorId, Long ucPatientId) {
        //复诊预约优化迭代多个预病历取未整理过的最新的一条 2023-08-18 by liping
        List<PatientDiseasePre> patientDiseasePreList = patientDiseasePreRepository.findByUcDoctorIdAndUcPatientIdAndDealFlag(ucDoctorId, ucPatientId, YesNoEnum.NO.getValue());
        PatientDiseasePre patientDiseasePre = null;
        if (CollUtil.isNotEmpty(patientDiseasePreList)) {
            patientDiseasePre = patientDiseasePreList.stream().max(Comparator.comparing(PatientDiseasePre::getCreateAt)).orElse(null);
        }
        PreOfflineMedicalRecordDetailVO preOfflineMedicalRecordDetailVO = dealPreOfflineMedicalRecordDetailVO(patientDiseasePre);
        preOfflineMedicalRecordDetailVO.setArchiveFlag(buildArchiveFlag(ucDoctorId, ucPatientId));
        return preOfflineMedicalRecordDetailVO;
    }

    @Override
    public PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetailByParam(String id, Long ucDoctorId, Long ucPatientId) {
        if (!Objects.equals(id, "null") && StringUtils.isNotBlank(id)) {
            PatientDiseasePre patientDiseasePre = patientDiseasePreRepository.findById(id).orElse(null);
            return dealPreOfflineMedicalRecordDetailVO(patientDiseasePre);
        } else if (ucDoctorId != null && ucPatientId != null) {
            return getPreOfflineCaseDetailByUcUserId(ucDoctorId, ucPatientId);
        } else {
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
        }
    }

    @Override
    public void historyPreDataDeal() {
        log.info("=================历史预线下病历数据删除标记问题开始处理=================");
        // 查询预病历不为空的线下病历
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByPreOfflineCaseIdIsNotNull();
        if (CollUtil.isNotEmpty(patientDiseaseList)) {
            List<String> preOfflineCaseIdList = patientDiseaseList.stream().map(PatientDisease::getPreOfflineCaseId).collect(Collectors.toList());
            log.info("需要处理的预线下病历数据条数为：{}", preOfflineCaseIdList.size());
            log.info("历史预线下病历数据preOfflineCaseIdList为：{}", preOfflineCaseIdList);
            for (String item : preOfflineCaseIdList) {
                try {
                    PatientDiseasePre patientDiseasePre = patientDiseasePreRepository.findById(item).orElse(new PatientDiseasePre());
                    if (Objects.equals(patientDiseasePre.getDealFlag(), YesNoEnum.YES.getValue())) {
                        log.info("未做处理：{}", item);
                        continue;
                    }
                    PatientDiseasePre updatePre = new PatientDiseasePre();
                    BeanUtils.copyProperties(patientDiseasePre, updatePre);
                    updatePre.setDealFlag(YesNoEnum.YES.getValue());
                    patientDiseasePreRepository.update(updatePre);
                    log.info("已处理：{}", item);
                } catch (Exception e) {
                    log.error("预病历id为{}数据存在问题，未做处理", item);
                }
            }
        }
        log.info("=================历史预线下病历数据处理完成=================");
    }

    @Override
    public void historyPreErrorDataDeal() {
        log.info("=================历史预线下病历数据创建时间问题开始处理=================");
        // 查询预病历不为空的线下病历
        List<PatientDiseasePre> patientDiseasePreList = patientDiseasePreRepository.findByCreateAtIsNull();
        if (CollUtil.isNotEmpty(patientDiseasePreList)) {
            log.info("需要处理的历史预线下病历数据条数为：{}", patientDiseasePreList.size());
            for(PatientDiseasePre item : patientDiseasePreList){
                if (item.getChangeBy() == null || item.getChangeAt() == null) {
                    log.info("未做处理为：{}", item);
                    continue;
                }
                log.info("问题数据：{}", item);
                PatientDiseasePre updatePre = new PatientDiseasePre();
                BeanUtils.copyProperties(item, updatePre);
                updatePre.setCreateId(Long.parseLong(item.getChangeBy()));
                updatePre.setCreateAt(item.getChangeAt());
                patientDiseasePreRepository.update(updatePre);
            };
        }
        log.info("=================历史预线下病历数据创建时间问题处理结束=================");
    }

    @Override
    public String generatePreOfflineCaseId() {
        // 产生预病历id
        // 原方案是自己生成uuid，但是这种方式会被BaseMongoRepositoryImpl this.entityInformation.isNew 判断抛出persistent object detected !异常
        PatientDiseasePre entity = new PatientDiseasePre();
        PatientDiseasePre save = patientDiseasePreRepository.save(entity);
        return save.getId();
    }

    private PreOfflineMedicalRecordDetailVO dealPreOfflineMedicalRecordDetailVO(PatientDiseasePre patientDiseasePre) {
        log.info("patientDiseasePre 转换 vo，patientDiseasePre：{}", patientDiseasePre);
        if (patientDiseasePre == null || patientDiseasePre.getDealFlag() == null) {
            PreOfflineMedicalRecordDetailVO preOfflineMedicalRecordDetailVO = new PreOfflineMedicalRecordDetailVO();
            preOfflineMedicalRecordDetailVO.setPreOfflineIsExist(YesNoEnum.NO.getValue());
            return preOfflineMedicalRecordDetailVO;
        }
        PreOfflineMedicalRecordDetailVO preOfflineMedicalRecordDetailVO = BeanUtil.copyProperties(patientDiseasePre, PreOfflineMedicalRecordDetailVO.class);
        preOfflineMedicalRecordDetailVO.dealResult(filePrefix, patientDiseasePre);
        preOfflineMedicalRecordDetailVO.setPreOfflineIsExist(YesNoEnum.YES.getValue());
        log.info("patientDiseasePre 转换 vo，vo：{}", preOfflineMedicalRecordDetailVO);
        return preOfflineMedicalRecordDetailVO;
    }

}
