package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.log.api.LogFacade;
import com.drstrong.health.log.vo.HealthLogDatePageQueryVO;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.log.vo.OperationLogTimeVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecord;
import com.naiterui.ehp.bs.emr.entity.mongo.MedicalRecordDoctor;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.entity.mysql.Checklist;
import com.naiterui.ehp.bs.emr.entity.mysql.DaDoctorAssistant;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrFile;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrHealthInfo;
import com.naiterui.ehp.bs.emr.enums.HealthArchivesOperateTypeVoEnum;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import com.naiterui.ehp.bs.emr.service.IChecklistService;
import com.naiterui.ehp.bs.emr.service.IHealthArchivesService;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.IPhrFileService;
import com.naiterui.ehp.bs.emr.service.offlinecase.IPatientDiseaseService;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OnlineCaseDetailVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OperationLogDateVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OperationLogVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.offlinecase.OfflineMedicalRecordDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zws
 * 操作日志
 */
@Service
@Slf4j
public class LogServiceImpl implements ILogService {

    @Autowired
    private LogFacade logFacade;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private IChecklistService checklistService;

    @Autowired
    private IHealthArchivesService healthArchivesService;

    @Autowired
    private IPatientDiseaseService patientDiseaseServiceImpl;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @Value("${file.pre.fix}")
    private String checkFilePre;

    @Value("${emr.img.url}")
    private String emrFilePre;

    @Value("${sunshine_settlement.work.order.switch:false}")
    private Boolean sunshineSettlementWorkOrderSwitch;

    @Resource
    private IPhrFileService phrFileService;

    @Override
    public PageResult<HealthLogVO> queryLogListByObjectIdAndPage(HealthLogPageQueryVO healthLogPageQueryVO) {
        final Result<PageResult<HealthLogVO>> pageResultResult = logFacade.queryLogListByObjectIdAndPage(healthLogPageQueryVO);
        if (pageResultResult.isSuccess()) {
            return pageResultResult.getData();
        }
        return new PageResult<>(new ArrayList<>(), 0, 1, 0);
    }

    @Override
    public PageResult<OperationLogDateVO> getOperationLogTimeQuery(HealthArchivesParam param) {
        //1.构建时间分组查询条件
        HealthLogDatePageQueryVO healthLogDatePageQueryVO = param.buildHealthLogDatePageQueryVO();

        //2.查询并转化为结果
        log.info("时间分组查询条件：healthLogDatePageQueryVO：{}", healthLogDatePageQueryVO);
        PageResult<OperationLogTimeVO> operationLogTimeVoPageResult = logFacade.queryLogListByObjectIdAndDatePage(healthLogDatePageQueryVO).getData();
        log.info("服务记录日志查询结果:{}", operationLogTimeVoPageResult);
        PageResult<OperationLogDateVO> operationLogDateVoPageResult = OperationLogDateVO.buildPageResultByOperationLogTimeVoPageResult(operationLogTimeVoPageResult, checkFilePre, emrFilePre);

        for (OperationLogDateVO operationLogDateVO : operationLogDateVoPageResult.getList()) {
            operationLogDateVO.setOperationLogVOList(operationLogDateVO.getOperationLogVOList().stream().filter(o -> !Objects.equals(o.getLogType(), 12)).collect(Collectors.toList()));
        }

        //3.处理数据
        this.dealOperationLogDateVoPageResult(operationLogDateVoPageResult);
        return operationLogDateVoPageResult;
    }

    /**
     * 处理OperationLogDateVO数据
     */
    public void dealOperationLogDateVoPageResult(PageResult<OperationLogDateVO> operationLogDateVoPageResult) {
        List<Long> ucUserIdList = operationLogDateVoPageResult.getList().stream().map(OperationLogDateVO::getOperationLogVOList)
                .flatMap(Collection::stream)
                .map(OperationLogVO::getCreatedById)
                .filter(CharSequenceUtil::isNotBlank)
                .map(Long::new).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(ucUserIdList)) {
            List<SimpleUcUserVO> simpleUcUserVoList = ucUserFacade.getUcUserInfoByIds(ucUserIdList.stream().filter(i->i!=-1).collect(Collectors.toList())).getData();
            if (CollUtil.isNotEmpty(simpleUcUserVoList)) {
                Map<Long, SimpleUcUserVO> simpleUcUserVoMap = simpleUcUserVoList.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, Function.identity(), (x, y) -> x));
                log.info("用户中心姓名:{}", simpleUcUserVoMap);
                //医生的用户中心姓名可能与医生表不一致，需要单独做查询
                List<Long> ucDoctorIdList = operationLogDateVoPageResult.getList().stream().map(OperationLogDateVO::getOperationLogVOList)
                        .flatMap(Collection::stream)
                        .filter(x -> Objects.equals(AccountTypeEnum.DOCTOR.getValue(), x.getUploaderType()))
                        .map(OperationLogVO::getCreatedById)
                        .map(Long::new).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(ucDoctorIdList)) {
                    List<DoctorVO> doctorVoList = doctorFacade.selectByUcUserIds(ucDoctorIdList).getData();
                    log.info("用户中心医生姓名:{}", doctorVoList);
                    doctorVoList.forEach(doctorVO -> {
                        SimpleUcUserVO simpleUcUserVO = simpleUcUserVoMap.get(doctorVO.getUcUserId());
                        simpleUcUserVO.setRealName(doctorVO.getName());
                    });
                }

                operationLogDateVoPageResult.getList().stream().map(OperationLogDateVO::getOperationLogVOList)
                        .flatMap(Collection::stream)
                        .peek(operationLogVO -> {
                            SimpleUcUserVO simpleUcUserVO = Optional.ofNullable(operationLogVO.getCreatedById())
                                    .map(Long::new)
                                    .map(simpleUcUserVoMap::get).orElse(new SimpleUcUserVO());
                            operationLogVO.fillBySimpleUcUserVO(simpleUcUserVO);
                        }).collect(Collectors.toList());
            }
        }
        // 如果phr_file中不存在检查单数据则不展示
        Set<Long> businessIdSet = operationLogDateVoPageResult.getList().stream().map(OperationLogDateVO::getOperationLogVOList).flatMap(Collection::stream).filter(i->Objects.equals(i.getLogType(), 8)).map(i -> Long.valueOf(i.getBusinessId())).collect(Collectors.toSet());
        List<PhrFile> phrFiles = CollectionUtils.isNotEmpty(businessIdSet)?phrFileService.list(new LambdaUpdateWrapper<PhrFile>().in(PhrFile::getBusinessId, businessIdSet).eq(PhrFile::getDeleteFlag, DelFlagEnum.NO.getValue())):Collections.emptyList();
        Set<Long> phrFilesBusinessIdSet = Optional.ofNullable(phrFiles).orElse(Collections.emptyList()).stream().map(PhrFile::getBusinessId).collect(Collectors.toSet());
        if (null != operationLogDateVoPageResult.getList() && operationLogDateVoPageResult.getList().size() > 0) {
            Iterator<OperationLogDateVO> it =  operationLogDateVoPageResult.getList().iterator();
            while(it.hasNext()){
                OperationLogDateVO dateVO = it.next();
                List<OperationLogVO> operationLogVO = dateVO.getOperationLogVOList().stream().filter(i->{
                   return i.getLogType() != 8 || phrFilesBusinessIdSet.contains(Long.valueOf(i.getBusinessId()));
                        }).collect(Collectors.toList());
                dateVO.setOperationLogVOList(operationLogVO);
                if (CollectionUtils.isEmpty(operationLogVO)){
                    it.remove();
                }
            }
        }
    }

    @Override
    public CommonResponse<PageResult<OperationLogVO>> getOperationLog(HealthArchivesParam param) throws BusinessException {
        //1.构建查询条件
        HealthLogPageQueryVO healthLogPageQueryVO = param.buildHealthLogPageQueryVO();

        //2.查询并转化为结果
        log.info("查询条件：healthLogPageQueryVO：{}", healthLogPageQueryVO);
        PageResult<HealthLogVO> healthLogVoPageResult = this.queryLogListByObjectIdAndPage(healthLogPageQueryVO);
        log.info("健康档案日志查询结果:{}", healthLogVoPageResult);
        PageResult<OperationLogVO> operationLogVoPageResult = OperationLogVO.buildPageResultByPageResultHealthLogVO(healthLogVoPageResult, checkFilePre, emrFilePre,sunshineSettlementWorkOrderSwitch);

        operationLogVoPageResult.setList(operationLogVoPageResult.getList().stream().filter(o -> !Objects.equals(o.getLogType(), 12)).collect(Collectors.toList()));

        return CommonResponse.success(operationLogVoPageResult);
    }

    @Override
    public void pushPatientHealthInfoLog(PhrHealthInfo phrHealthInfo, String operation, Integer operationType) {
        log.info("健康信息日志:{}", phrHealthInfo);
        final SimpleUcUserVO uploadUser = this.getUploadUser();

        //医助、患者操作健康信息日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(-1L)
                .logType(HealthArchivesOperateTypeEnum.HEALTH_INFO.getLogType())
                .operation(operation)
                .operationType(operationType)
                .snapshot(JSON.toJSONString(phrHealthInfo)).build();
        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });

        final Integer role = UserUtil.getRole();
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(phrHealthInfo.getId().toString())
                .objectId(phrHealthInfo.getUcPatientId().toString())
                .createdById(uploadUser.getId().toString())
                .createdBy(CharSequenceUtil.isNotBlank(uploadUser.getRealName()) ? uploadUser.getRealName() : uploadUser.getNickname())
                .createdAt(new Date())
                .uploaderType(UserUtil.getRole())
                .contentMaps(parseObject).build();
        final BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(healthLog);
        log.info(String.format("%s操作健康信息日志，日志存储，发送mq内容:%s", AccountTypeEnum.getByValue(role).getDescription(), msg));
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushOfflineCaseLog(PatientDisease patientDisease, String operation, Integer operationType) {
        log.info("线下病历日志:{}", patientDisease);
        final SimpleUcUserVO uploadUser = this.getUploadUser();

        //线下病历详情快照
        OfflineMedicalRecordDetailVO offlineCaseDetailVO = patientDiseaseServiceImpl.getOfflineCaseDetail(patientDisease.getId());

        //线下病历调用日志服务，存储操作日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(patientDisease.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.OFFLINE_CASE.getLogType())
                .operation(operation)
                .operationType(operationType)
                .diagnosisName(patientDisease.getOfflineDiagnosis())
                .snapshot(JSON.toJSONString(offlineCaseDetailVO)).build();
        //病历图片
        List<String> imgUrls = patientDisease.getImgUrls();
        if (CollectionUtils.isNotEmpty(imgUrls)) {
            logContentDTO.setCaseImgUrls(String.join(HealthArchivesConstants.DIAGNOSIS_JOIN_STR, imgUrls));
        }

        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });
        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(patientDisease.getId())
                .objectId(patientDisease.getUcPatientId().toString())
                .createdById(uploadUser.getId().toString())
                .createdBy(CharSequenceUtil.isNotBlank(uploadUser.getRealName()) ? uploadUser.getRealName() : uploadUser.getNickname())
                .createdAt(new Date())
                .uploaderType(UserUtil.getRole())
                .contentMaps(parseObject)
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("线下病历，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushOfflineCaseLogNotAuth(PatientDisease patientDisease, String operation, Integer operationType, Integer role, Long ucUserId, Integer aiFlag) {
        log.info("线下病历日志:{}", patientDisease);
        final SimpleUcUserVO uploadUser = this.getUploadUser(ucUserId);

        //线下病历详情快照
        OfflineMedicalRecordDetailVO offlineCaseDetailVO = patientDiseaseServiceImpl.getOfflineCaseDetail(patientDisease.getId());

        //线下病历调用日志服务，存储操作日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(patientDisease.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.OFFLINE_CASE.getLogType())
                .operation(operation)
                .operationType(operationType)
                .diagnosisName(patientDisease.getOfflineDiagnosis())
                .snapshot(JSON.toJSONString(offlineCaseDetailVO)).build();
        //病历图片
        List<String> imgUrls = patientDisease.getImgUrls();
        if (CollectionUtils.isNotEmpty(imgUrls)) {
            logContentDTO.setCaseImgUrls(String.join(HealthArchivesConstants.DIAGNOSIS_JOIN_STR, imgUrls));
        }

        boolean isAi = Objects.nonNull(aiFlag) && aiFlag == 1;

        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });
        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(patientDisease.getId())
                .objectId(patientDisease.getUcPatientId().toString())
                .createdById(isAi ? "0" : uploadUser.getId().toString())
                .createdBy(isAi ? AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getDescription() : CharSequenceUtil.isNotBlank(uploadUser.getRealName()) ? uploadUser.getRealName() : uploadUser.getNickname())
                .createdAt(new Date())
                .uploaderType(isAi ? AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue() : role)
                .contentMaps(parseObject)
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("线下病历，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushOnlineCaseLog(MedicalRecord medicalRecord, String operation, Integer operationType) {
        log.info("线上病历日志:{}", medicalRecord);
        Ensure.that(medicalRecord).isNotNull().orThrowBusinessException("病历操作日志失败，病历信息为空");

        //1.统一为存储为ucId
        final Long patientId = medicalRecord.getPatientId();
        if (Objects.isNull(medicalRecord.getUcPatientId()) && Objects.nonNull(patientId)) {
            Result<PatientVO> patientVoResult = patientFacade.selectById(patientId);
            Ensure.that(patientVoResult.isSuccess() && Objects.nonNull(patientVoResult.getData()))
                    .isTrue().orThrowBusinessException("病历操作日志失败，查询用户失败");
            medicalRecord.setUcPatientId(patientVoResult.getData().getUcUserId());
        }
        final Long doctorId = medicalRecord.getDoctorId();
        DoctorVO doctorVo = null;
        if (Objects.isNull(medicalRecord.getUcDoctorId()) && Objects.nonNull(doctorId)) {
            Result<DoctorVO> doctorVoResult = doctorFacade.selectById(doctorId);
            doctorVo = doctorVoResult.getData();
            medicalRecord.setUcDoctorId(doctorVo.getUcUserId());
        }
        doctorVo = Optional.ofNullable(doctorVo).orElse(new DoctorVO());


        //2.处理诊断
        MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
        List<DiagnosisRecomVO> diagnosisInfoList = medicalRecord.getDiagnosisInfoList();


        String diagnosisNames = CollectionUtils.isNotEmpty(diagnosisInfoList) ? diagnosisInfoList.stream().map(diagnosisRecomBO -> {
            String diagnosisName = diagnosisRecomBO.getDiagnosisName();
            if (org.apache.commons.lang.StringUtils.isNotBlank(diagnosisRecomBO.getRemark())) {
                diagnosisName = diagnosisRecomBO.getDiagnosisName() + "【" + diagnosisRecomBO.getRemark() + "】";
            }
            return diagnosisName;
        }).collect(Collectors.joining(HealthArchivesConstants.DIAGNOSIS_JOIN_STR)) : HealthArchivesConstants.EMPTY_STR;

        if (StringUtils.isBlank(diagnosisNames) && Objects.nonNull(recordDoctor)) {
            List<String> doctorDiagnosisList = recordDoctor.getDiagnosisList();
            diagnosisNames = CollectionUtils.isNotEmpty(doctorDiagnosisList) ? String.join(HealthArchivesConstants.DIAGNOSIS_JOIN_STR, doctorDiagnosisList) : HealthArchivesConstants.EMPTY_STR;
        }

        if (StringUtils.isBlank(medicalRecord.getMainComplaint()) && Objects.nonNull(recordDoctor)) {
            medicalRecord.setMainComplaint(recordDoctor.getMainComplaint());
        }
        //线下病历快照
        OnlineCaseDetailVO onlineCaseDetailVO = healthArchivesService.getOnlineCaseDetailById(medicalRecord.getId());
        log.info("线下病历快照:{}", onlineCaseDetailVO);


        //3.构建存储日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(medicalRecord.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.ONLINE_CASE.getLogType())
                .operation(operation)
                .operationType(operationType)
                .recommendType(YesNoEnum.isYes(medicalRecord.getChineseMedicine()) ? RecomTypeEnum.RECOM_TYPE_CHINESE.getValue() : RecomTypeEnum.RECOM_TYPE_WESTERN.getValue())
                .mainComplaint(medicalRecord.getMainComplaint())
                .diagnosisName(diagnosisNames)
                .snapshot(JSON.toJSONString(onlineCaseDetailVO)).build();

        if (CollUtil.isNotEmpty(diagnosisInfoList)) {
            logContentDTO.setChineseDiagnosisName(distinguishDiagnosis(diagnosisInfoList, ChineseConstant.CHINESE));
            logContentDTO.setWesternDiagnosisName(distinguishDiagnosis(diagnosisInfoList, ChineseConstant.WESTERN));
        }

        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });
        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(medicalRecord.getId())
                .objectId(medicalRecord.getUcPatientId().toString())
                .createdById(medicalRecord.getUcDoctorId().toString())
                .createdBy(doctorVo.getName())
                .createdAt(new Date())
                .uploaderType(AccountTypeEnum.DOCTOR.getValue())
                .contentMaps(parseObject)
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("生成线上病历，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    private List<String> distinguishDiagnosis(List<DiagnosisRecomVO> diagnosisList, Integer diagnosisType){
        List<String> diagnosisRecomVOS = Optional.ofNullable(diagnosisList).map(d -> d.stream()
                .filter(diagnosis -> ObjectUtil.equals(diagnosisType, diagnosis.getDiagnosisType())).map(DiagnosisRecomVO::getDiagnosisName)
                .collect(Collectors.toList())).orElse(Collections.emptyList());
        return diagnosisRecomVOS;
    }

    @Override
    public void pushChecklistLog(Checklist checklist, DaDoctorAssistant doctorAssistant, String operation, Integer operationType) {
        log.info("检查单日志:{}", checklist);
        Long ucDoctorId = Optional.ofNullable(checklist.getUcDoctorId()).orElse(-1L);

        //检查单快照
        ChecklistVO checklistVO = checklistService.checklistDetail(checklist.getId(), Boolean.FALSE);

        //构建存储日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(ucDoctorId)
                .logType(HealthArchivesOperateTypeEnum.CHECKLIST.getLogType())
                .operation(operation)
                .operationType(operationType)
                .snapshot(JSON.toJSONString(checklistVO)).build();
        Map<String, String> parseObject = JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
        });
        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(checklist.getId().toString())
                .objectId(checklist.getUcPatientId().toString())
                .createdById(doctorAssistant.getId().toString())
                .createdBy(doctorAssistant.getRealName())
                .createdAt(new Date())
                .uploaderType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                .contentMaps(parseObject)
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("医助录入检查表单，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushChecklistLog(ChecklistClinicalDTO checklistDto, Checklist checklist) {
        log.info("检查单日志:参数{}, 数据{}", checklistDto, checklist);
        Long ucDoctorId = Optional.ofNullable(checklist.getUcDoctorId()).orElse(-1L);
        //检查单图片
        List<String> checklistUrlList = checklistDto.getChecklistUrls();
        String checklistUrls = CollUtil.isNotEmpty(checklistUrlList) ?
                String.join(HealthArchivesConstants.DIAGNOSIS_JOIN_STR, checklistUrlList)
                : HealthArchivesConstants.EMPTY_STR;

        //检查单快照
        ChecklistVO checklistVO = checklistService.checklistDetail(checklist.getId(), Boolean.FALSE);

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(ucDoctorId)
                .logType(HealthArchivesOperateTypeEnum.CHECKLIST.getLogType())
                .operation(HealthLogConstant.ACTION_UPLOAD + HealthLogConstant.CONTENT_CHECKLIST)
                .operationType(HealthArchivesActionTypeEnum.UPLOAD.getActionType())
                .checklistUrls(checklistUrls)
                .snapshot(JSON.toJSONString(checklistVO))
                .build();

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(checklist.getId().toString())
                .objectId(checklist.getUcPatientId().toString())
                .createdAt(new Date())
                .createdById(Objects.nonNull(checklistDto.getUpdateId()) ? checklistDto.getUpdateId().toString() : null)
                .uploaderType(Objects.nonNull(checklistDto.getUpdateType()) ? checklistDto.getUpdateType() : checklist.getUploadType())
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送检查单操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }


    /**
     * 获取上传人类型
     */
    private SimpleUcUserVO getUploadUser() {
        final Long uploadId = UserUtil.getUserId();
        Result<SimpleUcUserVO> ucUserInfoById = ucUserFacade.getUcUserInfoById(uploadId);
        if (ucUserInfoById.isSuccess()) {
            return ucUserInfoById.getData();
        }
        return new SimpleUcUserVO();
    }

    private SimpleUcUserVO getUploadUser(Long ucUserId) {
        Result<SimpleUcUserVO> ucUserInfoById = ucUserFacade.getUcUserInfoById(ucUserId);
        if (ucUserInfoById.isSuccess()) {
            return ucUserInfoById.getData();
        }
        return new SimpleUcUserVO();
    }
}
