package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.storage.client.StorageClient;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.emr.MedicalRecordListRequest;
import com.drstrong.health.common.response.emr.MedicalRecordResponse;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.*;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.bo.emr.params.RevisitNoticeParamBO;
import com.naiterui.ehp.bp.bo.im.DoctorsMedicalRecordBO;
import com.naiterui.ehp.bp.bo.im.MessageSendResultBO;
import com.naiterui.ehp.bp.bo.im.NotifyRevisitBO;
import com.naiterui.ehp.bp.bo.im.RecommandDrugBO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.File2MultipartFileUtil;
import com.naiterui.ehp.bp.utils.lang.ImageUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.emr.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.emr.dao.mongo.DrRecordDao;
import com.naiterui.ehp.bs.emr.dao.mongo.PatientDiseaseDao;
import com.naiterui.ehp.bs.emr.entity.mongo.*;
import com.naiterui.ehp.bs.emr.entity.mysql.EmrRecordTemplate;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.handler.PatientProfileHandler;
import com.naiterui.ehp.bs.emr.manage.WorkOrderManage;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import com.naiterui.ehp.bs.emr.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.emr.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRemoter;
import com.naiterui.ehp.bs.emr.repository.mongo.MedicalRecordRepository;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseaseRepository;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientMedicalRecordRepository;
import com.naiterui.ehp.bs.emr.repository.mysql.IEmrRecordTemplateRepository;
import com.naiterui.ehp.bs.emr.service.IDrCaseService;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.IPatientIntelligentLabelService;
import com.naiterui.ehp.bs.emr.utils.*;
import com.naiterui.ehp.bs.emr.vo.*;
import com.naiterui.ehp.bs.emr.vo.amc.AmcResultVO;
import com.naiterui.ehp.bs.emr.vo.amc.ConclusionVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HistoryDiagnosisParam;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import com.naiterui.ehp.bs.emr.vo.scale.DoctorScaleVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

@RefreshScope
@Slf4j
@Service
public class DrCaseServiceImpl extends AbstractMedicalRecordServiceImpl implements IDrCaseService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrCaseServiceImpl.class);
    //医院签章图片地址
    private static final String PRESCRIPTION_HISTORY_HAINAN_URL = ConfigUtil.getString("prescription.seal.hainan.url");
    private static final String PRESCRIPTION_HISTORY_TONGLU_URL = ConfigUtil.getString("prescription.seal.tonglu.url");

    /**
     * 复诊时间key
     */
    private static final String NOTIFY_REVISIT_RECORDID_KEY = CommonConstant.REDIS_PRE_EMR + "revisit_record_key";
    /**
     * 医生病历全部祥情
     */
    private static final int DR_RECORD_ALL = 1;
    /**
     * 医生病历子祥情
     */
    private static final int DR_RECORD_SON = 2;
    /**
     * 患者发送病历全部祥情
     */
    private static final int PT_RECORD_ALL = 1;
    /**
     * 患者发送病历子祥情
     */
    private static final int PT_RECORD_SON = 2;
    /**
     * 患者线上诊室病历全部祥情
     */
    private static final int PT_CONSULT_ROOM_ALL = 1;
    /**
     * 患者线上诊室病历子祥情
     */
    private static final int PT_CONSULT_ROOM_SON = 2;

    @Autowired
    private IRemoter remoter;
    @Autowired
    private DrRecordDao drRecordDao;
    @Autowired
    private PatientDiseaseDao patientDiseaseDao;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    @Autowired
    private PatientMedicalRecordRepository patientMedicalRecordRepository;
    @Autowired
    private PatientDiseaseRepository patientDiseaseRepository;
    @Autowired
    private IPatientIntelligentLabelService patientIntelligentLabelService;
    @Autowired
    private IEmrRecordTemplateRepository emrRecordTemplateRepository;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Autowired
    private IRecommendFeignClient recommendFeignClient;

    @Autowired
    private ImServiceApi imFeignClient;


    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private StorageClient storageClient;

    @Autowired
    private ILogService logService;

    @Autowired
    private WorkOrderManage workOrderManage;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    /**
     * 开病历校验问诊开关
     */
    @Value("${emr.case.cure.switch}")
    private Boolean cureSwitch;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    RedisTemplate redisTemplate;

    @Autowired
    private IPatientFeignClient patientFeignClient;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private UserInfoImpl userInfoImpl;

    @Autowired
    private PatientProfileHandler patientProfileHandler;

    @Override
    public CaseInitVO initCase(Long doctorId, Long patientId) throws BusinessException {
        CaseInitVO caseInitVO = new CaseInitVO();
        // 医生信息和医生备注患者信息
        RecomUserInfoBO recomUserInfoBO = this.remoter.getUserInfo(doctorId, patientId, true);
        if (recomUserInfoBO == null) {
            LOGGER.warn("医生信息和医生备注患者信息为null,doctorId:{},patient:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        RecomDoctorBO doctorBO = recomUserInfoBO.getDoctor();
        RecomPatientBO patientBO = recomUserInfoBO.getPatient();
        caseInitVO.setDoctorName(doctorBO.getName());

        // 电子病历不再展示医生的实体医院，改为互联网医院
        Integer doctorAgencyId = userInfoImpl.getDoctorAgencyIdByDoctorId(doctorId);

        //改成一级科室
        caseInitVO.setDepartment(UserUtil.getOneDepartName(doctorBO));
        Integer status = patientBO.getStatus();
        if (status == 1 || patientBO.getInformationStatus() == 1) {
            String patientName = patientBO.getName();
            caseInitVO.setName(NameUtils.handleUtf8mb4(patientName, ""));
            caseInitVO.setGender(patientBO.getGender());
            caseInitVO.setAge(patientBO.getPreciseAge());
            caseInitVO.setAgeUnit(patientBO.getPreciseAgeUnit());
        }
        // 主诉、现病史、既往史必填控制标识1必2非必(2.19之后弃用)
        caseInitVO.setRequiredFlag(Integer.parseInt(ConfigUtil.getString("main.complaint.flag")));
        // 患者发送最近本人病历
        MedicalRecord medicalRecord = this.drRecordDao.getPatientSendLateCase(doctorId, patientId);
        caseInitVO.setHospital(AgencyNewContant.getNameByCode(doctorAgencyId, Objects.isNull(medicalRecord) ? null : medicalRecord.getCreateAt()));
        if (medicalRecord == null) {
            return caseInitVO;
        }

        // 病历类型
        caseInitVO.setCaseType(medicalRecord.getCaseType());
        // 患者普通病历
        if (medicalRecord.getCaseType() == MedicalRecord.CASETYPE_PATIENTRECORD) {
            if (medicalRecord.getRecordPatient() != null) {
                MedicalRecordFromPatient recordPatient = medicalRecord.getRecordPatient();
                caseInitVO.setDescription(recordPatient.getDescription());// 病情描述
                caseInitVO.setAmcResult(recordPatient.getAmcResult());
                // 清空预诊建议(前端后来不需要显示)
                if (caseInitVO.getAmcResult() != null) {
                    caseInitVO.getAmcResult().setConclusions(null);
                }
                // 处理换行和回车
                this.handleAmc(caseInitVO.getAmcResult());
                // 是否孕期
                if (recordPatient.getPregnancy() != null) {
                    if (RecordPaitentCaseVO.EPregnancy.val(recordPatient.getPregnancy()) != null) {
                        caseInitVO.setPregnancy(RecordPaitentCaseVO.EPregnancy.val(recordPatient.getPregnancy()).getName());
                    }
                }
                caseInitVO.setHeight(recordPatient.getHeight());
                caseInitVO.setWeight(recordPatient.getWeight());
                caseInitVO.setMedicAllergys(recordPatient.getMedicAllergysStr());// 过敏药物
                caseInitVO.setPastDiseases(recordPatient.getPastDiseasesStr());// 过往病史
                caseInitVO.setFamilyDiseases(recordPatient.getFamilyDiseasesStr());// 家族病史
                caseInitVO.setHereditaryDiseases(recordPatient.getHereditaryDiseasesStr());// 遗传病
                caseInitVO.setSmoke(recordPatient.getSmokeStr());// 吸烟情况
                caseInitVO.setDrink(recordPatient.getDrinkStr());// 饮酒情况
            } else {
                LOGGER.warn("患者发送病历无子对象,recordId:{}", medicalRecord.getId());
            }
        }// 线上诊室病历
        else if (medicalRecord.getCaseType() == MedicalRecord.CASETYPE_CONSULT) {
            caseInitVO.setDrCaseVO(this.handleConsultRoom(medicalRecord.getRecordConsult(), medicalRecord, PT_CONSULT_ROOM_ALL));
        }
        return caseInitVO;
    }

    @Override
    public List<String> uploadFiles(Long doctorId, MultipartFile[] files) throws BusinessException {
        List<String> list = new ArrayList<>();
        try {
            String params = doctorId + "";
            for (MultipartFile file : files) {
                String fileName = "";
                String databaseFilePath = "";
                if (upload2OldServer) {
                    databaseFilePath = ImageUtil.getUri(ImageUtil.upload(Constants.RECORD_TYPE, file, params), Constants.RECORD_TYPE);
                    // 如果开启同时上传旧文件服务，则使用已经生成的文件名，保持二者的路径是一致的。
                    fileName = FileNameUtils.getFileNameFormUrlStr(databaseFilePath);
                }else {
                    // 关闭上传旧文件服务，重新生成文件名
                    fileName = FileNameUtils.generateName(file);
                }
                //七牛云上传路径不要以/开头
                String uploadPath = String.format(FileUrlRoleConstants.DOCTOR_PATIENT_ONLINE_EMR, doctorId, fileName);
                LOGGER.info("emr: start upload to qiniu, uri:{}", uploadPath);
                storageClient.upload(uploadPath, file.getInputStream());
                LOGGER.info("emr: upload to qiniu success, uri:{}", uploadPath);

                databaseFilePath = uploadPath.replace(FileUrlRoleConstants.DOCTOR_PATIENT_EMR_COMMON, "");
                list.add(databaseFilePath);
            }
        } catch (Exception e) {
            LOGGER.error("图片上传错误,doctorId:{}", doctorId, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        return list;
    }

    @Override
    public SaveCaseVO saveDrMedicalRecord(DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException {
        SaveCaseVO saveCaseVO = new SaveCaseVO();
        // 验证并装配数据
        MedicalRecord medicalRecord = this.drCaseToMedicalRecord(params, chineseMedicine);
        if (send != null && send) {
            medicalRecord.setSend(MedicalRecord.SEND_YES);// 已发送标识
        }
        // 保存病历
        this.medicalRecordRepository.save(medicalRecord);
        // 判断病历页筛选条件是否已存在
        super.saveMedicalRecordScreen(medicalRecord);
        // 保存患者发送病历
        PatientMedicalRecord patientMedicalRecord = null;
        /*if (send != null && send) {
            patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_FINISH);
            this.patientMedicalRecordRepository.save(patientMedicalRecord);
        }*/
        //TODO 2019/9/10 5:53 下午 屏蔽发送标识，只保存也同步至患者病历,并且表示为存在病历，可提供线下咨询
        patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_FINISH);
        this.patientMedicalRecordRepository.save(patientMedicalRecord);
//        RedisUtil.hashOps()
//                 .hset(CommonConstant.CONSULT_MEDICAL_RECORD_EXIST, params.getPatientId() + "_" + params.getDoctorId(), patientMedicalRecord.getId());

        MessageSendResultBO resultBO;
        List<String> diagnosisList = medicalRecord.getRecordDoctor().getDiagnosisList();
        // 更新自定义诊断库-2.20
        Long doctorId = medicalRecord.getDoctorId();
        // 回写备注
        try {
            Long patientId = medicalRecord.getPatientId();
//            Boolean remarkFlag = this.remoter.saveRemarkName(doctorId, patientId, params.getPatientName(),
//                    params.getPatientGender(), params.getAge(), params.getAgeUnit());
            Boolean remarkFlag = doctorFeignClient.saveRemarkName(doctorId, patientId, params.getPatientName(),
                    params.getPatientGender(), params.getAge(), params.getAgeUnit());
            saveCaseVO.setRemarkFlag(remarkFlag);
        } catch (Exception e) {
            LOGGER.warn("反写患者备注异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 调用IM发送病历
        //if (send != null && send) {
        DoctorsMedicalRecordBO doctorsMedicalRecordBO;
        try {
            doctorsMedicalRecordBO = this.buildImRecordMessage(medicalRecord);
//            doctorsMedicalRecordBO.setPatientsMedicalRecordId(patientMedicalRecord.getId());// 患者病历id
            //患者端改用 medical_record
            doctorsMedicalRecordBO.setPatientsMedicalRecordId(medicalRecord.getId());
        } catch (Exception e) {
            LOGGER.error("发送病历拼装消息数据异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        try {
            resultBO = this.remoter.sendDoctorRecord(doctorsMedicalRecordBO);
            BeanUtils.copyProperties(resultBO, saveCaseVO);
        } catch (Exception e) {
            LOGGER.warn("调用IM发送病历异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        //}

        // 存入redis复诊时间,放在最后,以免事务异常需要删除
        try {
            this.setRecordKey(medicalRecord);
        } catch (Exception e) {
            LOGGER.warn("存入redis复诊异常");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        saveCaseVO.setRecordId(medicalRecord.getId());// 病历id
        // 更新复诊时间和诊断结果
        this.patientIntelligentLabelService.updateRevisitTimeAndDiagnosis(medicalRecord);
        return saveCaseVO;
    }

    /**
     * 存放redis复诊时间和复诊对象(复诊通知会用)
     * DrCaseServiceImpl.setRecordKey()
     *
     * @param medicalRecord
     *
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    private void setRecordKey(MedicalRecord medicalRecord) throws Exception {
        MedicalRecordDoctor medicalRecordDoctor = medicalRecord.getRecordDoctor();
        if (medicalRecordDoctor.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {// 有复诊时间
            RedisRevisitBO redisRevisitBO = new RedisRevisitBO();
            redisRevisitBO.setId(medicalRecord.getId());
            redisRevisitBO.setDoctorId(medicalRecord.getDoctorId());
            Long patientId = medicalRecord.getPatientId();
            redisRevisitBO.setPatientId(patientId);
            redisRevisitBO.setPatientName(medicalRecord.getName());
            redisRevisitBO.setDoctorName(medicalRecord.getDoctorName());
            String boStr = JSON.toJSONString(redisRevisitBO);
            Date date = medicalRecordDoctor.getRevisitDate();
            String partKey = DateUtil.formatDate(date, DateUtil.DATE_FORMAT);
            RedisUtil.listOps().rpush(NOTIFY_REVISIT_RECORDID_KEY + partKey, boStr);

            // 删除复诊提醒记录
//            this.remoter.asyncDelRebuyNotice(patientId, date);
            String visitTimeStr = DateUtil.formatDate(date, DateUtil.DAY_TIME_FORMAT);
            recommendFeignClient.removeUnsend(patientId, visitTimeStr);
        }
    }

    /**
     * 装配好的对象
     * DrCaseServiceImpl.drCaseToMedicalRecord()
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年5月30日
     * @since 1.0.0
     */
    private MedicalRecord drCaseToMedicalRecord(DrCaseParams params, Integer chineseMedicine) throws BusinessException {
        // 查询医生信息
        Long doctorId = params.getDoctorId();
        Long patientId = params.getPatientId();
        if (chineseMedicine !=null && chineseMedicine == 1){
            //校验医生是否中医
            Boolean ifChinese = doctorFeignClient.ifChinese(doctorId);
            if (ifChinese == null || !ifChinese) {
                throw new BusinessException(BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getCode(), BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getValue());
            }
        }
        RecomUserInfoBO remoterUserInfo = this.remoter.getUserInfo(doctorId, patientId, true);
        if (remoterUserInfo == null) {
            LOGGER.warn("医生信息和医生备注患者信息为null,doctorId:{},patient:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        RecomDoctorBO doctorBO = remoterUserInfo.getDoctor();
        // 验证数据
        this.verifyMedicalRecord(params, doctorBO);

        // 判断家庭成员关系
        Integer relation;
        String patientName = params.getPatientName();
        Integer patientGender = params.getPatientGender();
        String ageUnit = params.getAgeUnit();
        try {
//            relation = this.remoter.judgeFamily(patientId, patientName, patientGender, params.getAge(), ageUnit);
            relation = patientFeignClient.judgeFamily(patientId, patientName, patientGender, params.getAge(), ageUnit);
        } catch (Exception e) {
            LOGGER.error("判断家庭成员关系异常,params:{}", params, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        if (relation == -1) {// 家庭关系不存在，存为其它家庭成员
            relation = MedicalRecord.ERelation.RELATION_OTHER.getValue();
        }
        LOGGER.info("判断过后家庭成员关系参数,realtion:{}", relation);
        // 判断医生病历类型和暂存状态
        int caseType = MedicalRecord.CASETYPE_DOCTORRECORD;// 不带处方病历
        Integer temporary = null;// 暂存标识
        if (params.getRecommendId() != null) {
            caseType = MedicalRecord.CASETYPE_DOCTORRECORD_RECOM;// 带处方病历
            temporary = MedicalRecord.TEMPORARY_YES;// 暂存
        }
        // 基本信息
        String doctorBOName = doctorBO.getName();
        //String departmentName = doctorBO.getDepartmentName();
        String hospitalName = doctorBO.getHospitalName();

        // 装配病历子对象
        // 复诊时间
        Date revisitDate = null;
        Integer revisitNumber = null;
        String revisitDateUnit = null;
        if (params.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {// 有复诊时间
            revisitNumber = params.getRevisitNumber();
            revisitDateUnit = params.getRevisitDateUnit();
            Integer day = params.getRevisitNumber();
            if (MedicalRecordDoctor.DATE_UNTI_WEKK.equals(params.getRevisitDateUnit())) {
                day = day * 7;
            } else if (MedicalRecordDoctor.DATE_UNTI_MONTH.equals(params.getRevisitDateUnit())) {
                day = day * 30;
            }
            Date nowDate = new Date();
            Calendar cl = Calendar.getInstance();
            cl.setTime(nowDate);
            cl.add(Calendar.DATE, day);
            revisitDate = cl.getTime();
        }
        // 图片处理（有可能是别的病历图片带过来的）
        List<String> imgStrList;
        try {
            imgStrList = this.handleImgList(doctorId, params.getImgList());
        } catch (Exception e) {
            LOGGER.warn("图片处理异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 图片加uuid
        List<ImgFile> imgList = Optional.ofNullable(imgStrList)
                                        .orElse(Lists.newArrayList())
                                        .stream()
                                        .map(s -> {
                                            String uuid = StringUtil.formatUUID();
                                            ImgFile img = new ImgFile();
                                            img.setUuid(uuid);
                                            img.setUrl(s);
                                            return img;
                                        }).collect(Collectors.toList());

        // 诊断处理
        List<String> diagnosisList = params.getDiagnosisList();

        //量表编号处理
        MedicalRecordScale scale = null;
        if (params.getExtBizId() != null) {
            scale = new MedicalRecordScale();
            String extBizId = EmrScaleUtil.handleExtBizId(params.getExtBizId());
            scale.setExtBizId(extBizId);
        }
        //查询模板名称
        Long templateId = params.getTemplateId();
        String templateName = null;
        if (templateId != null) {
            EmrRecordTemplate template = this.emrRecordTemplateRepository.get(params.getTemplateId());
            if (template == null) {
                LOGGER.info("查询模板对象为空,templateId:{}", templateId);
                throw new BusinessException(ExceptionCodes.EMR_RECORD_TEMPLATE_NO_EXIST);
            }
            templateName = template.getName();

        }
        // 医生病历信息
        MedicalRecordDoctor medicalRecordDoctor = MedicalRecordDoctor.newBuilder()
                .mainComplaint(params.getMainComplaint())
                .presentDisease(params.getPresentDisease())
                .pastHistory(params.getPastHistory())
                .temperature(params.getTemperature())
                .weight(params.getWeight())
                .heartRete(params.getHeartRete())
                .systolic(params.getSystolic())
                .diastole(params.getDiastole())
                .moreExamine(params.getMoreExamin())
                .alt(params.getAlt())
                .ast(params.getAst())
                .hbvDna(params.getHbvDna())
                .diagnosisList(diagnosisList)
                .diagnosisInfoList(CollectionUtils.isEmpty(params.getDiagnosisInfoList()) ? Lists.newArrayList() : params.getDiagnosisInfoList())
                .doctorOrder(params.getDoctorOrder())
                .revisitFalg(params.getRevisitFalg())
                .revisitNumber(revisitNumber)
                .revisitDateUnit(revisitDateUnit)
                .revisitDate(revisitDate)
                .imgList(imgList)
                .templateType(params.getTemplateType())
                .templateId(params.getTemplateId())
                .scale(scale)
                .templateName(templateName)
                .build();
        // 设置处方对象
        if (params.getRecommendId() != null) {
            MedicalRecordRecom recom = new MedicalRecordRecom();
            recom.setRecommendId(params.getRecommendId());
            recom.setInvalid(MedicalRecordRecom.INVALID_STATUS_NORMAL);
            medicalRecordDoctor.setRecom(recom);
        }
        MedicalRecord build = MedicalRecord.newBuilder()
                .doctorId(doctorId)
                .doctorName(doctorBOName)
                .department(UserUtil.getOneDepartName(doctorBO))
                .hospitalName(hospitalName)
                .patientId(patientId)
                .name(patientName)
                .gender(patientGender)
                .age(params.getAge())
                .ageUnit(ageUnit)
                .caseType(caseType)
                .relation(relation)
                // 暂存标识
                .temporary(temporary)
                // 医生职称
                .title(doctorBO.getTitle())
                //病历状态
                .invalid(MedicalRecord.INVALID_STATUS_NORMAL)
                .recordDoctor(medicalRecordDoctor)
                .createAt(new Date())
                .changedAt(new Date())
                .createBy(doctorBOName)
                .changedBy(doctorBOName)
                .build();
        if (chineseMedicine != null){
            build.setChineseMedicine(chineseMedicine);
        }
        return build;
    }

    /**
     * 【医生端 用户中心改造】
     * @param params
     * @param chineseMedicine
     * @return
     * @throws BusinessException
     */
    private MedicalRecord drCaseToMedicalRecordByUserCenter(DrCaseParams params, Integer chineseMedicine) throws BusinessException {
        // 查询医生信息
        Long doctorId = params.getDoctorId();
        Long patientId = params.getPatientId();

        //获取用户中心id
        UcUserIdVO ucUserIdVO = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).doctorId(doctorId).build()).getData();
        if (ucUserIdVO == null){
            throw new BusinessException(ExceptionCodes.UC_ID_GET_ERROR, "用户中心id获取失败");
        }
        Long ucPatientId = ucUserIdVO.getUcPatientId();
        Long ucDoctorId = ucUserIdVO.getUcDoctorId();

        if (chineseMedicine !=null && chineseMedicine == 1){
            //校验医生是否中医
            Boolean ifChinese = doctorFeignClient.ifChinese(doctorId);
            if (ifChinese == null || !ifChinese) {
                throw new BusinessException(BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getCode(), BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getValue());
            }
        }
        RecomUserInfoBO remoterUserInfo = this.remoter.getUserInfo(doctorId, patientId, true);
        if (remoterUserInfo == null) {
            LOGGER.warn("医生信息和医生备注患者信息为null,doctorId:{},patient:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        RecomDoctorBO doctorBO = remoterUserInfo.getDoctor();
        // 验证数据
        this.verifyMedicalRecord(params, doctorBO);

        // 判断家庭成员关系
        Integer relation;
        String patientName = params.getPatientName();
        Integer patientGender = params.getPatientGender();
        String ageUnit = params.getAgeUnit();
        try {
//            relation = this.remoter.judgeFamily(patientId, patientName, patientGender, params.getAge(), ageUnit);
            relation = patientFeignClient.judgeFamily(patientId, patientName, patientGender, params.getAge(), ageUnit);
        } catch (Exception e) {
            LOGGER.error("判断家庭成员关系异常,params:{}", params, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        if (relation == -1) {// 家庭关系不存在，存为其它家庭成员
            relation = MedicalRecord.ERelation.RELATION_OTHER.getValue();
        }
        LOGGER.info("判断过后家庭成员关系参数,realtion:{}", relation);
        // 判断医生病历类型和暂存状态
        int caseType = MedicalRecord.CASETYPE_DOCTORRECORD;// 不带处方病历
        Integer temporary = null;// 暂存标识
        if (params.getRecommendId() != null) {
            caseType = MedicalRecord.CASETYPE_DOCTORRECORD_RECOM;// 带处方病历
            temporary = MedicalRecord.TEMPORARY_YES;// 暂存
        }
        // 基本信息
        String doctorBOName = doctorBO.getName();
        //String departmentName = doctorBO.getDepartmentName();
        String hospitalName = doctorBO.getHospitalName();

        // 装配病历子对象
        // 复诊时间
        Date revisitDate = null;
        Integer revisitNumber = null;
        String revisitDateUnit = null;
        if (params.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {// 有复诊时间
            revisitNumber = params.getRevisitNumber();
            revisitDateUnit = params.getRevisitDateUnit();
            Integer day = params.getRevisitNumber();
            if (MedicalRecordDoctor.DATE_UNTI_WEKK.equals(params.getRevisitDateUnit())) {
                day = day * 7;
            } else if (MedicalRecordDoctor.DATE_UNTI_MONTH.equals(params.getRevisitDateUnit())) {
                day = day * 30;
            }
            Date nowDate = new Date();
            Calendar cl = Calendar.getInstance();
            cl.setTime(nowDate);
            cl.add(Calendar.DATE, day);
            revisitDate = cl.getTime();
        }
        // 图片处理（有可能是别的病历图片带过来的）
        List<String> imgStrList;
        try {
            imgStrList = this.handleImgList(doctorId, params.getImgList());
        } catch (Exception e) {
            LOGGER.warn("图片处理异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 图片加uuid
        List<ImgFile> imgList = Optional.ofNullable(imgStrList)
                .orElse(Lists.newArrayList())
                .stream()
                .map(s -> {
                    String uuid = StringUtil.formatUUID();
                    ImgFile img = new ImgFile();
                    img.setUuid(uuid);

                    try {
                        if (StringUtils.isNotEmpty(s)) {
                            // 获取文件名
                            String fileName = FileNameUtils.getFileNameFormUrlStr(s);
                            // 拼接上传七牛云的新路径：user/{ucPatientId}/emr/{文件名}
                            String toFileKey = String.format(FileUrlRoleConstants.DOCTOR_PATIENT_ONLINE_EMR_NEW, ucPatientId, fileName);
                            // 获取七牛云的原文件对应的key：emr/doctor/{医生id}/{文件名}
                            String fromFileKey = FileUrlRoleConstants.DOCTOR_PATIENT_EMR_COMMON + s;
                            if (storageClient.exists(fromFileKey)) {
                                LOGGER.info("onlineEmr:start copy fromFileKey={} to toFileKey={}", fromFileKey, toFileKey);
                                storageClient.copy(fromFileKey, toFileKey,true);
                                LOGGER.info("onlineEmr: copy fromFileKey={} to toFileKey={} success", fromFileKey, toFileKey);
                            }else {
                                LOGGER.error("onlineEmr:when copy fromFileKey={} to toFileKey={},but fromFileKey is not exists in qiniu server", fromFileKey, toFileKey);
                            }
                            // 保存新路径
                            img.setUrl("/" + toFileKey);
                        }
                    } catch (Exception e) {
                        LOGGER.error("onlineEmr:handle new file path error,url={}", s, e);
                    }

                    return img;
                }).collect(Collectors.toList());

        // 诊断处理
        List<String> diagnosisList = params.getDiagnosisList();

        //量表编号处理
        MedicalRecordScale scale = null;
        if (params.getExtBizId() != null) {
            scale = new MedicalRecordScale();
            String extBizId = EmrScaleUtil.handleExtBizId(params.getExtBizId());
            scale.setExtBizId(extBizId);
        }
        //查询模板名称
        Long templateId = params.getTemplateId();
        String templateName = null;
        if (templateId != null) {
            EmrRecordTemplate template = this.emrRecordTemplateRepository.get(params.getTemplateId());
            if (template == null) {
                LOGGER.info("查询模板对象为空,templateId:{}", templateId);
                throw new BusinessException(ExceptionCodes.EMR_RECORD_TEMPLATE_NO_EXIST);
            }
            templateName = template.getName();

        }
        // 医生病历信息
        MedicalRecordDoctor medicalRecordDoctor = MedicalRecordDoctor.newBuilder()
                .mainComplaint(params.getMainComplaint())
                .presentDisease(params.getPresentDisease())
                .pastHistory(params.getPastHistory())
                .temperature(params.getTemperature())
                .weight(params.getWeight())
                .heartRete(params.getHeartRete())
                .systolic(params.getSystolic())
                .diastole(params.getDiastole())
                .moreExamine(params.getMoreExamin())
                .alt(params.getAlt())
                .ast(params.getAst())
                .hbvDna(params.getHbvDna())
                .diagnosisList(diagnosisList)
                .diagnosisInfoList(params.getDiagnosisInfoList())
                .doctorOrder(params.getDoctorOrder())
                .revisitFalg(params.getRevisitFalg())
                .revisitNumber(revisitNumber)
                .revisitDateUnit(revisitDateUnit)
                .revisitDate(revisitDate)
                .imgList(imgList)
                .templateType(params.getTemplateType())
                .templateId(params.getTemplateId())
                .scale(scale)
                .templateName(templateName)
                .build();
        // 设置处方对象
        if (params.getRecommendId() != null) {
            MedicalRecordRecom recom = new MedicalRecordRecom();
            recom.setRecommendId(params.getRecommendId());
            recom.setInvalid(MedicalRecordRecom.INVALID_STATUS_NORMAL);
            medicalRecordDoctor.setRecom(recom);
        }

        //【患者管理一期】病历新增问诊id

        String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        String sessionId =RedisUtil.hashOps().hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
        Long consultId = null;
        //校验问诊开关
        if (cureSwitch){
            if(org.apache.commons.lang3.StringUtils.isEmpty(sessionId)){
                throw new BusinessException(ExceptionCodes.NEED_APPLY_SESSION);
            }else {
                consultId = Long.valueOf(sessionId);
            }
        }
        MedicalRecord build = MedicalRecord.newBuilder()
                .doctorId(doctorId)
                .doctorName(doctorBOName)
                .department(UserUtil.getOneDepartName(doctorBO))
                .hospitalName(hospitalName)
                .patientId(patientId)
                .name(patientName)
                .gender(patientGender)
                .age(params.getAge())
                .ageUnit(ageUnit)
                .caseType(caseType)
                .relation(relation)
                // 暂存标识
                .temporary(temporary)
                // 医生职称
                .title(doctorBO.getTitle())
                //病历状态
                .invalid(MedicalRecord.INVALID_STATUS_NORMAL)
                .recordDoctor(medicalRecordDoctor)
                .createAt(new Date())
                .changedAt(new Date())
                .createBy(doctorBOName)
                .changedBy(doctorBOName)
                //【添加用户中心id】
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .build();

        // 电子病历增加互联网医院属性，取医生所在的互联网医院
        DoctorVO doctorVO = getDoctorInfoByUcDoctorId(ucDoctorId);
        build.setAgencyId(doctorVO.getAgencyId());

        build.setSessionId(consultId);
        if (chineseMedicine != null){
            build.setChineseMedicine(chineseMedicine);
        }
        return build;
    }

    private DoctorVO getDoctorInfoByUcDoctorId(Long ucDoctorId){
        Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(ucDoctorId);
        return Optional.ofNullable(doctorVOResult)
                .map(Result::getData)
                .orElseThrow(() -> new com.drstrong.health.common.exception.BusinessException("根据ucDoctorId获取医生互联网医院信息失败"));
    }
    private DoctorVO getDoctorInfoByDoctorId(Long doctorId){
        Result<List<DoctorVO>> doctorVOResult = doctorFacade.selectByIds(Collections.singletonList(doctorId));
        return Optional.ofNullable(doctorVOResult)
                .map(Result::getData)
                .map(doctorVOS -> doctorVOS.get(0))
                .orElseThrow(() -> new com.drstrong.health.common.exception.BusinessException("根据doctorId获取医生互联网医院信息失败"));
    }
    /**
     * 验证数据准确性
     * DrCaseServiceImpl.verifyMedicalRecord()
     *
     * @throws BusinessException
     * @since 1.0.0
     */
    private void verifyMedicalRecord(DrCaseParams drCaseParams, RecomDoctorBO doctorBO) throws BusinessException {
        // 验证患者姓名
        String patientName = drCaseParams.getPatientName();
        LimitValueConfig.validationString(LimitValueConfig.LIMIT_PATIENT_NAME, patientName);

        // 将中文标点符号替换为英文标点符号 from V2.9.2(保存处方中引过来的)
        patientName = NameUtils.replaceChinesePunctuation(patientName);

        if (!patientName.trim().matches(NameUtils.VALIDATE_REGEX_NAME)) {
            LOGGER.warn("患者姓名包含特殊字符: patientName:{}", patientName);
            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
        }
        drCaseParams.setPatientName(patientName);
        // 验证性别
        Integer gender = drCaseParams.getPatientGender();
        MedicalRecord.GenderEnum gEnum = MedicalRecord.GenderEnum.val(gender);
        if (gEnum == null) {
            LOGGER.warn("患者性别不合法,gender : {}", gender);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 验证年龄
        Integer patientAge = drCaseParams.getAge();
        LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_PATIENT_AGE, patientAge);

        // 校验输入的年龄单位，允许的值（周，个月，岁）
        String ageUnit = drCaseParams.getAgeUnit();
        if (MedicalRecord.AgeUnitEunm.val(ageUnit) == null) {
            LOGGER.warn("患者性别不合法,gender : {}", gender);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 诊断非空验证
        if (drCaseParams.getRecommendId() != null) {// 有推荐id时诊断必填
            if (drCaseParams.getDiagnosisList() == null || drCaseParams.getDiagnosisList().isEmpty()) {
                LOGGER.warn("有推荐id,诊断必填,recomId:{}", drCaseParams.getRecommendId());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }
        //如果是灰度医生需要返回icd10诊断
        if (doctorBO.getLabel().getDiagnosis() && drCaseParams.getDiagnosisList() != null && !drCaseParams.getDiagnosisList().isEmpty()) {
            RecomDiagnosisBO diagnosisBO = this.remoter.getRecomICD10(drCaseParams.getDiagnosisList());
            List<String> diagnosisList = diagnosisBO.getDiagnosis();
            if (diagnosisList == null || diagnosisList.isEmpty() || diagnosisList.size() != drCaseParams.getDiagnosisList().size()) {
                LOGGER.warn("保存病历，灰度医生不可以选择非标准诊断");
                throw new BusinessException(ExceptionCodes.ICD10_DIAGNOSIS_SELECT);
            }
        }
        // 主诉、现病史、既往史必填标识1必0非
        int requFalg = Integer.parseInt(ConfigUtil.getString("main.complaint.flag"));
        // 验证主诉和现病史
        String mainCom = drCaseParams.getMainComplaint();
        String presentD = drCaseParams.getPresentDisease();
        LOGGER.info("主诉原始输入: mainCom:{} 现病史原始输入: presentD:{}", mainCom, presentD);
        if (StringUtils.isAllBlank(mainCom, presentD) && requFalg == CaseInitVO.REQUIRED_YES) {
            LOGGER.warn("主诉或现病史为空: mainCom:{},presentD:{}", mainCom, presentD);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 表情处理
        if (StringUtils.isNotBlank(mainCom)) {
            mainCom = NameUtils.handleUtf8mb4(mainCom.trim(), "");
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_DISEASE_MAINCOMPLAINT, mainCom)) {
                LOGGER.warn("患者主诉长度不符合规定,mainCom : {}", mainCom);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            drCaseParams.setMainComplaint(mainCom);
        } else {
            drCaseParams.setMainComplaint(null);
        }
        if (StringUtils.isNotBlank(presentD)) {
            presentD = NameUtils.handleUtf8mb4(presentD.trim(), "");
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_DISEASE_PRESENTDISEASE, presentD)) {
                LOGGER.warn("患者现病史长度不符合规定,presentD : {}", presentD);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            drCaseParams.setPresentDisease(presentD);
        } else {
            drCaseParams.setPresentDisease(null);
        }
        // 验证既往史
        String pastHistory = drCaseParams.getPastHistory();
        LOGGER.info("既往史原始输入: pastHistory:{}", pastHistory);
        if (StringUtils.isBlank(pastHistory) && requFalg == CaseInitVO.REQUIRED_YES) {
            LOGGER.warn("既往史为空: pastHistory:{}", pastHistory);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (StringUtils.isNotBlank(pastHistory)) {
            pastHistory = NameUtils.handleUtf8mb4(pastHistory.trim(), null);
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_DISEASE_PAST, pastHistory)) {
                LOGGER.warn("患者既往史长度不符合规定,pastHistory : {}", pastHistory);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            drCaseParams.setPastHistory(pastHistory);
        } else {
            drCaseParams.setPastHistory(null);
        }

        // 体温
        Double temperature = drCaseParams.getTemperature();
        if (temperature != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_TEMPERATURE, temperature);
        }
        // 体重
        Double weight = drCaseParams.getWeight();
        if (weight != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_WEIGHT, weight);
        }
        // 心率
        Integer heartRete = drCaseParams.getHeartRete();
        if (heartRete != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_HEARTRETE, heartRete);
        }
        // 收缩压
        Integer systolic = drCaseParams.getSystolic();
        if (systolic != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_SYSTOLIC, systolic);
        }
        // 舒张压
        Integer diastole = drCaseParams.getDiastole();
        if (diastole != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_DIASTOLE, diastole);
        }
        // 更多检查
        String moreExamin = drCaseParams.getMoreExamin();
        if (StringUtils.isNotBlank(moreExamin)) {
            moreExamin = NameUtils.handleUtf8mb4(moreExamin.trim(), "");
            LimitValueConfig.validationString(LimitValueConfig.LIMIT_DISEASE_MOREEXAMINE, moreExamin);
            drCaseParams.setMoreExamin(moreExamin);
        } else {
            drCaseParams.setMoreExamin(null);
        }
        //验证模板
        if (Objects.equals(drCaseParams.getTemplateType(), MedicalRecordDoctor.TEMPLATE_TYPE_HEPATOPATHY)) {
            // alt
            Integer alt = drCaseParams.getAlt();
            if (alt != null) {
                LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_ALT, alt);
            }
            // ast
            Integer ast = drCaseParams.getAst();
            if (ast != null) {
                LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_AST, ast);
            }
            // hbvDna
            String hbvDna = drCaseParams.getHbvDna();
            if (StringUtils.isNotBlank(hbvDna)) {
                hbvDna = NameUtils.handleUtf8mb4(hbvDna.trim(), "");
                LimitValueConfig.validationString(LimitValueConfig.LIMIT_DISEASE_HBV_DNA, hbvDna);
                drCaseParams.setHbvDna(hbvDna);
            } else {
                drCaseParams.setHbvDna(null);
            }
            drCaseParams.setExtBizId(null);
        } else if (Objects.equals(drCaseParams.getTemplateType(), MedicalRecordDoctor.TEMPLATE_TYPE_COMMON)) {
            drCaseParams.setAst(null);
            drCaseParams.setAlt(null);
            drCaseParams.setHbvDna(null);
            drCaseParams.setExtBizId(null);
        } else if (Objects.equals(drCaseParams.getTemplateType(), MedicalRecordDoctor.TEMPLATE_TYPE_SCALE)) {
            drCaseParams.setAst(null);
            drCaseParams.setAlt(null);
            drCaseParams.setHbvDna(null);
            if (drCaseParams.getTemplateId() == null) {
                LOGGER.warn("模板类型为量表类型，模板id必传");
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        } else {
            LOGGER.warn("模板类型错误,template:{}", drCaseParams.getTemplateType());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //模板id和模板类型作验证
        if (drCaseParams.getTemplateId() != null) {
            EmrRecordTemplate template = this.emrRecordTemplateRepository.get(drCaseParams.getTemplateId());
            if (template == null) {
                LOGGER.info("查询模板对象为空,templateId:{}", drCaseParams.getTemplateId());
                throw new BusinessException(ExceptionCodes.EMR_RECORD_TEMPLATE_NO_EXIST);
            }
            if (template.getType().intValue() != drCaseParams.getTemplateType().intValue()) {
                LOGGER.info("模板id和模板类型不匹配");
                throw new BusinessException(ExceptionCodes.TEMPLATE_ID_TYPE_NOT_MATCH);
            }


        }
        // 医嘱小结
        String doctorOrder = drCaseParams.getDoctorOrder();
        if (StringUtils.isNotBlank(doctorOrder)) {
            doctorOrder = NameUtils.handleUtf8mb4(doctorOrder.trim(), "");
            LimitValueConfig.validationString(LimitValueConfig.LIMIT_DISEASE_DOCTORORDER, doctorOrder);
            drCaseParams.setDoctorOrder(doctorOrder);
        } else {
            drCaseParams.setDoctorOrder(null);
        }
        if (drCaseParams.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {
            String revisitDateUnit = drCaseParams.getRevisitDateUnit();
            if (drCaseParams.getRevisitNumber() == null || revisitDateUnit == null) {
                LOGGER.warn("复诊天数或单位为空,revisitNumber:{},revisitDateUnit:{}", drCaseParams.getRevisitNumber(), revisitDateUnit);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            if (!MedicalRecordDoctor.DATE_UNTI_WEKK.equals(revisitDateUnit)
                    && !MedicalRecordDoctor.DATE_UNTI_DAY.equals(revisitDateUnit)
                    && !MedicalRecordDoctor.DATE_UNTI_MONTH.equals(revisitDateUnit)) {
                LOGGER.warn("复诊单位不符合规范,revisitDateUnit:{}", revisitDateUnit);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }
    }

    @Override
    public PageVO<DrRecordVO> getMedicalRecordList(Long doctorId, Long patientId, Integer page, Integer num,
                                                   Integer relation,String _v,Integer type) throws BusinessException {
        // 全部
        if (relation != null && relation == -1) {
            relation = null;
        }

        //互联网医院url
        String hospitalSealUrl = null;
        if (StringUtils.isNotEmpty(_v)) {
            try {
                String replace = _v.replace(".", "");
                int i = Integer.parseInt(replace);
                //v2.0.1版本之上才返回，医院url
                if (i > 200) {
                    RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId, false);
                    if (userInfo == null) {
                        LOGGER.info("医生或患者信息不存在。doctorId={}, patientId={}", doctorId, patientId);
                        throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
                    }
                    Integer agencyId = userInfo.getPatient().getAgencyId();
                    //默认桐庐
                    hospitalSealUrl = PRESCRIPTION_HISTORY_TONGLU_URL;
                    if (agencyId != null && agencyId == AgencyContant.HAINAN_AGENCY) {
                        hospitalSealUrl = PRESCRIPTION_HISTORY_HAINAN_URL;
                    }
                }
            } catch (Exception e) {
                LOGGER.error("病历app版本判断出错,_v:{},e:{}", _v, e);
            }
        }

        //筛选病历和处方, 默认值设为 2
        List<Integer> list = Arrays.asList(MedicalRecord.CASETYPE_RECOM);
        if (null != type) {
            list = null;
            //1 筛选病历 如果是病历筛选的话3,4,处方筛选的话只要类型为2,7
            if (CommonConstant.TYPE_CASE == type) {
                list = Arrays.asList(MedicalRecord.CASETYPE_PATIENTRECORD, MedicalRecord.CASETYPE_DOCTORRECORD);
            } else {
//                list = Arrays.asList(MedicalRecord.CASETYPE_RECOM, MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
                //2 为处方  7为带处方病历
                list = Arrays.asList(MedicalRecord.CASETYPE_RECOM);
            }

        }
        // 查询记录
        List<MedicalRecord> recordList = this.drRecordDao.queryMedicalRecordList(doctorId, patientId, page, num, relation, list);
        // 查询记录数
        Long count = this.drRecordDao.queryCount(doctorId, patientId, relation);
        // 装配VO
        List<DrRecordVO> recordVOList = new ArrayList<>();
        //批量获取患者填写量表祥情
        Set<String> extBizIdSet = new HashSet<>();
        for (MedicalRecord medicalRecord : Optional.ofNullable(recordList).orElse(Lists.newArrayList())) {
            if (medicalRecord.getCaseType() != MedicalRecord.CASETYPE_PATIENT_SCALE) {
                continue;
            }
            if (medicalRecord.getRecordScale() == null || medicalRecord.getRecordScale().getExtBizId() == null) {
                LOGGER.info("医生病历中有患者填写量表脏数据");
                continue;
            }
            extBizIdSet.add(medicalRecord.getRecordScale().getExtBizId());
        }
        // 病历记录
        for (MedicalRecord medicalRecord : Optional.ofNullable(recordList).orElse(Lists.newArrayList())) {
            Date date = medicalRecord.getCreateAt();
            if (date == null) {
                LOGGER.warn("创建时间没有，recordId:{}", medicalRecord.getId());
                continue;
            }
            DrRecordVO recordVO = new DrRecordVO();
            recordVO.setHospitalSealUrl(hospitalSealUrl);
            BeanUtils.copyProperties(medicalRecord, recordVO);
            //默认不显示作废按钮，因为目前只有先病历后处方的才会有作废按钮
            recordVO.setShowInvalidBtn(1);
            recordVO.setCreateAt(date.getTime());
            Integer caseType = medicalRecord.getCaseType();
            if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD || caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                // 医生填写病历
                DrCaseVO drCaseVO = this.buildDrRecordVO(medicalRecord, DR_RECORD_SON);
                if (drCaseVO == null) {
                    continue;
                }
                //如果是先病历后处方的，才有作废状态
                if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                    Integer invalid = Optional.ofNullable(drCaseVO.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
                    recordVO.setShowInvalidBtn(invalid.equals(MedicalRecord.INVALID_STATUS_NORMAL) ? 0 : 1);
                }
                recordVO.setMdicalRecordVO(drCaseVO);
            } else if (caseType == MedicalRecord.CASETYPE_PATIENTRECORD) {
                // 患者发送病历
                RecordPaitentCaseVO recordPaitentCaseVO = this.buildPtRecordVO(medicalRecord, PT_RECORD_SON);
                if (recordPaitentCaseVO == null) {
                    continue;
                }
                recordVO.setMdicalRecordVO(recordPaitentCaseVO);
            } else if (caseType == MedicalRecord.CASETYPE_RECOM) {
                // 老数据没有单位，默认返回"岁"
                String ageUnit = medicalRecord.getAgeUnit();
                if (StringUtils.isEmpty(ageUnit)) {
                    recordVO.setAgeUnit(MedicalRecord.AgeUnitEunm.YEAR.getUnit());
                }
                // 处方和带基本病情的处方
                RecordPrescriptionVO prescriptionVO = this.buildRecom(medicalRecord);
                if (prescriptionVO == null) {
                    continue;
                }
                recordVO.setMdicalRecordVO(prescriptionVO);
            } else if (caseType == MedicalRecord.CASETYPE_CONSULT) {
                DrCaseVO vo = this.handleConsultRoom(medicalRecord.getRecordConsult(), medicalRecord, PT_CONSULT_ROOM_SON);
                if (vo == null) {
                    continue;
                }
                recordVO.setMdicalRecordVO(vo);
            } else {
                LOGGER.warn("返回病历记录列表有脏数据,recordId:{}", medicalRecord.getId());
                continue;
            }
            recordVO.setChineseMedicine(medicalRecord.getChineseMedicine() == null ? 0 : medicalRecord.getChineseMedicine());
            recordVOList.add(recordVO);
        }

        return PageVO.newBuilder()
                .pageNo(page)
                .pageSize(num)
                .totalCount(count.intValue())
                .result(recordVOList)
                .build();
    }


    /**
     *【2.1.9】 查询病历处方列表
     * @param doctorId
     * @param patientId
     * @param page
     * @param num
     * @param _v
     * @param type 1-处方  2-病历  对应数据库   2-处方 4-病历
     * @return
     * @throws BusinessException
     */
    @Override
    public PageResult<List<DrRecordVO>> getMedicalRecordListByCaseType(Long doctorId, Long patientId, Integer page, Integer num,
                                                                 String _v , Integer type) throws BusinessException {
        //对应 caseType
        if (type == 1){
            type = MedicalRecord.CASETYPE_RECOM;
        }else if (type == 2){
            type = MedicalRecord.CASETYPE_DOCTORRECORD;
        }

        //互联网医院url
        String hospitalSealUrl = null;
        if(StringUtils.isNotEmpty(_v)){
            try{
                String replace = _v.replace(".", "");
                int i = Integer.parseInt(replace);
                //v2.0.1版本之上才返回，医院url
                if(i>200){
                    RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId,false);
                    if(userInfo == null){
                        LOGGER.info("医生或患者信息不存在。doctorId={}, patientId={}", doctorId, patientId);
                        throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
                    }
                    Integer agencyId = userInfo.getPatient().getAgencyId();
                    //默认桐庐
                    hospitalSealUrl = PRESCRIPTION_HISTORY_TONGLU_URL;
                    if(agencyId != null && agencyId == AgencyContant.HAINAN_AGENCY){
                        hospitalSealUrl = PRESCRIPTION_HISTORY_HAINAN_URL;
                    }
                }
            }catch (Exception e){
                LOGGER.error("病历app版本判断出错,_v:{},e:{}",_v,e);
            }
        }

        // 查询记录
        List<MedicalRecord> recordList = this.drRecordDao.queryMedicalRecordListByCaseType(doctorId, patientId, page, num, type);
        // 查询记录数
        Long count = this.drRecordDao.queryCountByCaseType(doctorId, patientId, type);
        // 装配VO
        List<DrRecordVO> recordVOList = new ArrayList<>();

        // 病历记录
        for (MedicalRecord medicalRecord : Optional.ofNullable(recordList).orElse(Lists.newArrayList())) {
            Date date = medicalRecord.getCreateAt();
            if (date == null) {
                LOGGER.warn("创建时间没有，recordId:{}", medicalRecord.getId());
                continue;
            }
            DrRecordVO recordVO = new DrRecordVO();
            recordVO.setHospitalSealUrl(hospitalSealUrl);
            BeanUtils.copyProperties(medicalRecord, recordVO);
            //默认不显示作废按钮，因为目前只有先病历后处方的才会有作废按钮
            recordVO.setShowInvalidBtn(1);
            recordVO.setCreateAt(date.getTime());
            Integer caseType = medicalRecord.getCaseType();
            if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD || caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                // 医生填写病历
                DrCaseVO drCaseVO = this.buildDrRecordVO(medicalRecord, DR_RECORD_SON);
                if (drCaseVO == null) {
                    continue;
                }
                //如果是先病历后处方的，才有作废状态
                if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                    Integer invalid = Optional.ofNullable(drCaseVO.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
                    recordVO.setShowInvalidBtn(invalid.equals(MedicalRecord.INVALID_STATUS_NORMAL) ? 0 : 1);
                }
                recordVO.setMdicalRecordVO(drCaseVO);
            } else if (caseType == MedicalRecord.CASETYPE_RECOM) {
                // 老数据没有单位，默认返回"岁"
                String ageUnit = medicalRecord.getAgeUnit();
                if (StringUtils.isEmpty(ageUnit)) {
                    recordVO.setAgeUnit(MedicalRecord.AgeUnitEunm.YEAR.getUnit());
                }
                // 处方和带基本病情的处方
                RecordPrescriptionVO prescriptionVO = this.buildRecom(medicalRecord);
                if (prescriptionVO == null) {
                    continue;
                }
                recordVO.setMdicalRecordVO(prescriptionVO);
            } else {
                LOGGER.warn("返回病历记录列表有脏数据,recordId:{}", medicalRecord.getId());
                continue;
            }
            recordVO.setChineseMedicine(medicalRecord.getChineseMedicine() == null ? 0 : medicalRecord.getChineseMedicine());
            recordVOList.add(recordVO);
        }
        return new PageResult(recordVOList, count.intValue(), num, page);
    }



    /**
     *【2.2.0】 患者账号合并
     * @param doctorId
     * @param patientId
     * @param page
     * @param num
     * @param _v
     * @param type 1-病历  2-处方  对应数据库   2-处方 4-病历
     * @return
     * @throws BusinessException
     */
    @Override
    public PageResult<List<DrRecordVO>> getMedicalRecordListPatientMerage(Long doctorId, Long patientId, Integer page, Integer num,
                                                                       String _v , Integer type) throws BusinessException {

        LOGGER.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            LOGGER.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }

        LOGGER.info("调用医生服务根据ucPatientId获取最新patientId，doctorId：{}, ucPatientId：{}", doctorId, ucPatientId);
        Long latestPatientId = doctorFeignClient.getPatientIdPatientMerge(doctorId, ucPatientId);
        LOGGER.info("调用医生服务获取到的latestPatientId:{}", latestPatientId);
        if (Objects.isNull(latestPatientId)){
            LOGGER.error("获取患者信息失败ucPatientId:{}", ucPatientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }


        //对应 caseType
        if (type == 1){
            type = MedicalRecord.CASETYPE_DOCTORRECORD;
        }else if (type == 2){
            type = MedicalRecord.CASETYPE_RECOM;
        }
        // 查询记录
//        List<MedicalRecord> recordList = this.drRecordDao.queryMedicalRecordListByCaseType(doctorId, patientId, page, num, type);
        List<MedicalRecord> recordList = this.drRecordDao.queryMedicalRecordListPatientMerge(doctorId, ucPatientId, page, num, type);
        List<Long> presIds = null ;
        Map<Long,Integer> presMap = new HashMap<>();
        if(type == MedicalRecord.CASETYPE_RECOM && CollectionUtils.isNotEmpty(recordList)){
            presIds = recordList.stream().map(MedicalRecord::getRecordRecom).map(MedicalRecordRecom::getRecommendId).collect(Collectors.toList());
            presMap = recommendFeignClient.getPresIfExistActivity(presIds,PrescriptionConstant.PRES_ONLINE);
            LOGGER.info("活动标签map:{}",presMap);
        }
        // 查询记录数
        Long count = this.drRecordDao.queryCountPatientMerge(doctorId, ucPatientId, type);
        // 装配VO
        List<DrRecordVO> recordVOList = new ArrayList<>();

        Map<Long, MedicationRecomBO> recomMap = getRecomMap(presIds);
        // 病历记录
        for (MedicalRecord medicalRecord : Optional.ofNullable(recordList).orElse(Lists.newArrayList())) {
            Date date = medicalRecord.getCreateAt();
            if (date == null) {
                LOGGER.warn("创建时间没有，recordId:{}", medicalRecord.getId());
                continue;
            }
            DrRecordVO recordVO = new DrRecordVO();
            BeanUtils.copyProperties(medicalRecord, recordVO);

            // 电子病历不再展示医生的实体医院，改为互联网医院
            Integer medicalRecordAgencyId = getMedicalRecordAgencyId(medicalRecord, type, recomMap);
            if (medicalRecordAgencyId == null) {
                log.error("获取medicalRecord互联网医院id失败，caseType={}，medicalRecord={}", type, medicalRecord);
            }
            boolean isHaiNan = Objects.equals(AgencyContant.HAINAN_AGENCY, medicalRecordAgencyId);
            recordVO.setHospitalSealUrl(isHaiNan ? PRESCRIPTION_HISTORY_HAINAN_URL : PRESCRIPTION_HISTORY_TONGLU_URL);
            recordVO.setHospitalName(isHaiNan ? AgencyContant.HAINAN_AGENCY_NAME : AgencyContant.TONGLU_AGENCY_NAME);

            //默认不显示作废按钮，因为目前只有先病历后处方的才会有作废按钮
            recordVO.setShowInvalidBtn(1);
            recordVO.setCreateAt(date.getTime());
            Integer caseType = medicalRecord.getCaseType();
            if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD || caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                // 医生填写病历
                DrCaseVO drCaseVO = this.buildDrRecordVO(medicalRecord, DR_RECORD_SON);
                if (drCaseVO == null) {
                    continue;
                }

                //如果是先病历后处方的，才有作废状态
                if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                    Integer invalid = Optional.ofNullable(drCaseVO.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
                    recordVO.setShowInvalidBtn(invalid.equals(MedicalRecord.INVALID_STATUS_NORMAL) ? 0 : 1);
                }
                recordVO.setMdicalRecordVO(drCaseVO);
            } else if (caseType == MedicalRecord.CASETYPE_RECOM) {
                // 老数据没有单位，默认返回"岁"
                String ageUnit = medicalRecord.getAgeUnit();
                if (StringUtils.isEmpty(ageUnit)) {
                    recordVO.setAgeUnit(MedicalRecord.AgeUnitEunm.YEAR.getUnit());
                }
                // 处方和带基本病情的处方
                RecordPrescriptionVO prescriptionVO = this.buildRecom(medicalRecord);
                if (prescriptionVO == null) {
                    continue;
                }
                recordVO.setMdicalRecordVO(prescriptionVO);
                LOGGER.info("线上处方prescriptionVO:{}",prescriptionVO);
                LOGGER.info("处方标签activityLabel:{}",presMap.get(prescriptionVO.getRecommendId()));
                recordVO.setActivityLabel(presMap.get(prescriptionVO.getRecommendId()));
            } else {
                LOGGER.warn("返回病历记录列表有脏数据,recordId:{}", medicalRecord.getId());
                continue;
            }
            recordVO.setChineseMedicine(medicalRecord.getChineseMedicine() == null ? 0 : medicalRecord.getChineseMedicine());
            recordVOList.add(recordVO);
        }
        return new PageResult(recordVOList, count.intValue(), num, page);
    }


    /**
     * 获取处方信息map
     *
     * @param recomIds recom id
     * @return {@link Map}<{@link Long}, {@link MedicationRecomBO}>
     */
    private Map<Long, MedicationRecomBO> getRecomMap(List<Long> recomIds){
        if (CollectionUtils.isEmpty(recomIds)) {
            return new HashMap<>();
        }
        String recomIdsStr = recomIds.stream()
                .map(aLong -> String.valueOf(aLong))
                .collect(Collectors.joining(","));
        List<MedicationRecomBO> recomList = recommendFeignClient.getRecomList(recomIdsStr);
        if (CollectionUtils.isEmpty(recomList)) {
            return new HashMap<>();
        }
        return recomList.stream().collect(Collectors.toMap(MedicationRecomBO::getId, Function.identity()));
    }

    private Integer getMedicalRecordAgencyId(MedicalRecord medicalRecord, Integer type, Map<Long, MedicationRecomBO> recomMap){
        // 病历的互联网医院id
        Integer agencyId = medicalRecord.getAgencyId();
        if(type == MedicalRecord.CASETYPE_RECOM){
            // 处方的互联网医院id
            Long recommendId = Optional.ofNullable(medicalRecord.getRecordRecom()).map(MedicalRecordRecom::getRecommendId).orElse(0L);
            MedicationRecomBO medicationRecomBO = recomMap.get(recommendId);
            agencyId =  Optional.of(medicationRecomBO).map(MedicationRecomBO::getAgencyId).orElse(null);
        }
        return agencyId;
    }
    @Override
    public PatientOrDoctorCaseVO getPtOrDrMedicalRecord(String id) throws BusinessException {
        MedicalRecord medicalRecord = this.medicalRecordRepository.get(id);
        Assert.notNull(medicalRecord, String.format("没有查询到病历 recordId:%s", id));
        PatientOrDoctorCaseVO patientOrDoctorCaseVO = new PatientOrDoctorCaseVO();
        patientOrDoctorCaseVO.setRecoreId(id);
        patientOrDoctorCaseVO.setCaseType(medicalRecord.getCaseType());
        //默认不显示作废按钮，因为目前只有先病历后处方的才会有作废按钮
        patientOrDoctorCaseVO.setShowInvalidBtn(1);
        // 医生病历或医生带处方病历
        Integer caseType = patientOrDoctorCaseVO.getCaseType();
        if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD || caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
            DrCaseVO drCaseVO = this.buildDrRecordVO(medicalRecord, DR_RECORD_ALL);
            //如果是先病历后处方的，才有作废状态
            if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                Integer invalid = Optional.ofNullable(drCaseVO.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
                patientOrDoctorCaseVO.setShowInvalidBtn(invalid.equals(MedicalRecord.INVALID_STATUS_NORMAL) ? 0 : 1);
            }
            patientOrDoctorCaseVO.setDrCaseVO(drCaseVO);
        } else if (caseType == MedicalRecord.CASETYPE_PATIENTRECORD) {// 患者病历
            patientOrDoctorCaseVO.setPtCaseVO(this.buildPtRecordVO(medicalRecord, PT_RECORD_ALL));
        } else if (caseType == MedicalRecord.CASETYPE_CONSULT) {
            patientOrDoctorCaseVO.setDrCaseVO(this.handleConsultRoom(medicalRecord.getRecordConsult(), medicalRecord, PT_CONSULT_ROOM_ALL));
        }
        patientOrDoctorCaseVO.setChineseMedicine(medicalRecord.getChineseMedicine());
        return patientOrDoctorCaseVO;
    }

    @Override
    public DrRecordVO getDrMedicalRecord(String recordId) throws BusinessException {
        MedicalRecord medicalRecord = this.medicalRecordRepository.get(recordId);
        if(medicalRecord !=null){
            String hospitalSealUrl = null;
            Long patientId = medicalRecord.getPatientId();
            RecomUserInfoBO userInfo = this.remoter.getUserInfo(null, patientId,false);
            Integer agencyId = userInfo.getPatient().getAgencyId();
            //默认桐庐
            hospitalSealUrl = PRESCRIPTION_HISTORY_TONGLU_URL;
            if(agencyId != null && agencyId == AgencyContant.HAINAN_AGENCY){
                hospitalSealUrl = PRESCRIPTION_HISTORY_HAINAN_URL;
            }
            Date date = medicalRecord.getCreateAt();
            DrRecordVO recordVO = new DrRecordVO();
            recordVO.setHospitalSealUrl(hospitalSealUrl);
            BeanUtils.copyProperties(medicalRecord, recordVO);
            //默认不显示作废按钮，因为目前只有先病历后处方的才会有作废按钮
            recordVO.setShowInvalidBtn(1);
            recordVO.setCreateAt(date.getTime());
            Integer caseType = medicalRecord.getCaseType();
            if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD || caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                // 医生填写病历
                DrCaseVO drCaseVO = this.buildDrRecordVO(medicalRecord, DR_RECORD_SON);
                //如果是先病历后处方的，才有作废状态
                if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                    Integer invalid = Optional.ofNullable(drCaseVO.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
                    recordVO.setShowInvalidBtn(invalid.equals(MedicalRecord.INVALID_STATUS_NORMAL) ? 0 : 1);
                }
                recordVO.setMdicalRecordVO(drCaseVO);
            }
            recordVO.setChineseMedicine(medicalRecord.getChineseMedicine() == null ? 0 : medicalRecord.getChineseMedicine());
            return recordVO;
        }
        return null;
    }

    /**
     * 构建医生填写病历祥情
     * DrCaseServiceImpl.drMedicalRecordToVO()
     *
     * @param medicalRecord
     * @param flag          ：1全部祥情，2:子祥情
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     */
    private DrCaseVO buildDrRecordVO(MedicalRecord medicalRecord, int flag) throws BusinessException {
        MedicalRecordDoctor medicalRecordDoctor = medicalRecord.getRecordDoctor();
        // 图片
        List<ImgFileVO> imgVOList = Optional.ofNullable(medicalRecordDoctor.getImgList())
                                            .orElse(Lists.newArrayList())
                                            .stream()
                                            .map(img -> new ImgFileVO(img.getUuid(), ImageUrlUtil.getMedicalRecordImg(img.getUrl())))
                                            .collect(Collectors.toList());
        // double类型转str
        Double temperature = medicalRecordDoctor.getTemperature();// 体温
        String temperatureStr = null;
        if (temperature != null) {
            temperatureStr = String.valueOf(temperature.doubleValue());
        }
        Double weight = medicalRecordDoctor.getWeight();// 体重
        String weightStr = null;
        if (weight != null) {
            weightStr = String.valueOf(weight.doubleValue());
        }

        // 病历祥情
        DrCaseVO drCaseVO = new DrCaseVO();
        //复制患者医生基本数据
        BeanUtils.copyProperties(medicalRecord, drCaseVO);
        //复制患者病历
        BeanUtils.copyProperties(medicalRecordDoctor, drCaseVO);

        // 电子病历不再展示医生的实体医院，改为互联网医院
        boolean isHaiNan = Objects.equals(AgencyContant.HAINAN_AGENCY, medicalRecord.getAgencyId());
        drCaseVO.setHospitalName(isHaiNan ? AgencyContant.HAINAN_AGENCY_NAME : AgencyContant.TONGLU_AGENCY_NAME);

        drCaseVO.setMoreExamin(medicalRecordDoctor.getMoreExamine());
        drCaseVO.setTemperature(temperatureStr);
        drCaseVO.setWeight(weightStr);
        List<String> diagnosisList = medicalRecordDoctor.getDiagnosisList();
        //drCaseVO.setDiagnosis(diagnosis);
        drCaseVO.setDiagnosisList(diagnosisList);
        drCaseVO.setDiagnosisInfoList(buildDiagnosisVoList(medicalRecordDoctor.getDiagnosisInfoList()));
        drCaseVO.setImgList(imgVOList);
        drCaseVO.setInvalid(Optional.ofNullable(medicalRecord.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL));
        drCaseVO.setInvalidTime(medicalRecord.getInvalidTime());
        drCaseVO.setTemplateId(medicalRecordDoctor.getTemplateId());
        drCaseVO.setTemplateName(medicalRecordDoctor.getTemplateName());
        //判断是否有量表
        if (medicalRecordDoctor.getScale() != null) {
            DoctorScaleVO doctorScaleVo = new DoctorScaleVO();
            doctorScaleVo.setExtBizId(medicalRecordDoctor.getScale().getExtBizId());
            drCaseVO.setDoctorScaleVO(doctorScaleVo);
        }
        //祥情多取的字段
        if (flag == DrCaseServiceImpl.DR_RECORD_ALL) {
            Date date = medicalRecord.getCreateAt();
            String createDate = DateUtil.formatDate(date, "yyyy-MM-dd hh:mm");
            drCaseVO.setCreateDate(createDate);
            drCaseVO.setCreateAt(date.getTime());
            //标准诊断
            drCaseVO.setStandardDiagList(diagnosisList);
            if (diagnosisList != null && !diagnosisList.isEmpty()) {
                //如果是灰度医生，取出icd10诊断
                RecomUserInfoBO remoterUserInfo = this.remoter.getUserInfo(medicalRecord.getDoctorId(), medicalRecord.getPatientId(), true);
                RecomDoctorBO doctorBO = remoterUserInfo.getDoctor();
                if (doctorBO.getLabel().getDiagnosis()) {
                    RecomDiagnosisBO diagnosisBo = this.remoter.getRecomICD10(diagnosisList);
                    if (diagnosisBo != null) {
                        drCaseVO.setStandardDiagList(diagnosisBo.getDiagnosis());
                        drCaseVO.setDiagnoseDeleteTip(diagnosisBo.getDiagnoseDeleteTip());
                    }
                }
            }

        }
        // 有推荐类型返回推荐对象
        if (medicalRecord.getCaseType() == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
            if (medicalRecordDoctor.getRecom() != null) {
                RecordPrescriptionVO recordPrescriptionVO = new RecordPrescriptionVO();
                recordPrescriptionVO.setRecommendId(medicalRecordDoctor.getRecom().getRecommendId());
                recordPrescriptionVO.setInvalid(Optional.ofNullable(medicalRecordDoctor.getRecom().getInvalid())
                                                        .orElse(MedicalRecord.INVALID_STATUS_NORMAL));
                //设置处方图片
                if (recordPrescriptionVO.getInvalid().equals(MedicalRecord.INVALID_STATUS_INVALID)) {
                    recordPrescriptionVO.setUrl(ImageUrlUtil.getMedicalRecordImg(ConfigUtil.getString("prescription.invalid.img.url")));
                } else {
                    recordPrescriptionVO.setUrl(ImageUrlUtil.getMedicalRecordImg(ConfigUtil.getString("prescription.img.url")));
                }
                drCaseVO.setPrescriptionVO(recordPrescriptionVO);
            } else {
                LOGGER.info("带处方病历有脏数据");
            }
        }
        return drCaseVO;
    }

    private List<DiagnosisRecomVO> buildDiagnosisVoList(List<DiagnosisRecomBO> diagnosisInfoList) {
        if (CollectionUtils.isEmpty(diagnosisInfoList)) {
            return Lists.newArrayList();
        }
        List<DiagnosisRecomVO> recomVOList = Lists.newArrayListWithCapacity(diagnosisInfoList.size());
        diagnosisInfoList.forEach(diagnosisRecomBO -> {
            DiagnosisRecomVO recomVO = new DiagnosisRecomVO();
            BeanUtils.copyProperties(diagnosisRecomBO, recomVO);
            recomVOList.add(recomVO);
        });
        return recomVOList;
    }

    /**
     * 转患者发送病历VO对象
     * DrCaseServiceImpl.ptMedicalRecordToVO()
     *
     * @param medicalRecord
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月6日
     * @since 1.0.0
     */
    private RecordPaitentCaseVO buildPtRecordVO(MedicalRecord medicalRecord, int flag) {
        MedicalRecordFromPatient medicalRecordFromPatient = medicalRecord.getRecordPatient();
        if (medicalRecordFromPatient == null) {
            LOGGER.warn("患者发送病历为空,recordId:{}", medicalRecord.getId());
            return null;
        }

        // 患者病历祥情
        RecordPaitentCaseVO pateintCaseVO = new RecordPaitentCaseVO();
        BeanUtils.copyProperties(medicalRecordFromPatient, pateintCaseVO);
        pateintCaseVO.setMedicAllergys(medicalRecordFromPatient.getMedicAllergysStr());
        pateintCaseVO.setPastDiseases(medicalRecordFromPatient.getPastDiseasesStr());
        pateintCaseVO.setFamilyDiseases(medicalRecordFromPatient.getFamilyDiseasesStr());
        pateintCaseVO.setHereditaryDiseases(medicalRecordFromPatient.getHereditaryDiseasesStr());
        pateintCaseVO.setSmoke(medicalRecordFromPatient.getSmokeStr());
        pateintCaseVO.setDrink(medicalRecordFromPatient.getDrinkStr());

        // 医嘱图片
        List<MCaseFileImgVO> adviceList = Optional.ofNullable(medicalRecordFromPatient.getAdviceList())
                                                  .orElse(Lists.newArrayList())
                                                  .stream()
                                                  .map(img -> new MCaseFileImgVO(img.getUploadTime(), ImageUrlUtil.getCaseImgDomain(img.getImgUrl())))
                                                  .collect(Collectors.toList());
        pateintCaseVO.setAdviceList(adviceList);

        // 处方图片
        List<MCaseFileImgVO> prescriptionList = Optional.ofNullable(medicalRecordFromPatient.getPrescriptionList())
                                                        .orElse(Lists.newArrayList())
                                                        .stream()
                                                        .map(img -> new MCaseFileImgVO(img.getUploadTime(),
                                                                ImageUrlUtil.getCaseImgDomain(img.getImgUrl())))
                                                        .collect(Collectors.toList());
        pateintCaseVO.setPrescriptionList(prescriptionList);

        // 检查单图片
        List<MCaseFileImgVO> checkList = Optional.ofNullable(medicalRecordFromPatient.getCheckList())
                                                 .orElse(Lists.newArrayList())
                                                 .stream()
                                                 .map(img -> new MCaseFileImgVO(img.getUploadTime(), ImageUrlUtil.getCaseImgDomain(img.getImgUrl())))
                                                 .collect(Collectors.toList());
        pateintCaseVO.setCheckList(checkList);
        pateintCaseVO.setInvalid(Optional.ofNullable(medicalRecord.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL));
        if (flag == DrCaseServiceImpl.PT_RECORD_ALL) {// 全部祥情
            Date date = medicalRecord.getCreateAt();
            String createDate = DateUtil.formatDate(date, "yyyy-MM-dd hh:mm");
            BeanUtils.copyProperties(medicalRecord, pateintCaseVO);
            pateintCaseVO.setCreateDate(createDate);
            pateintCaseVO.setCreateAt(date.getTime());
        }
        // 处理换行和回车
        this.handleAmc(pateintCaseVO.getAmcResult());
        // 是否孕期
        Integer pregnancy = medicalRecordFromPatient.getPregnancy();
        if (pregnancy != null && RecordPaitentCaseVO.EPregnancy.val(pregnancy) != null) {
            pateintCaseVO.setPregnancy(RecordPaitentCaseVO.EPregnancy.val(pregnancy).getName());
        }
        return pateintCaseVO;
    }

    @Override
    public MedicalRecordIdBO getMedicalRecordId(Long doctorId, Long patientId) {
        MedicalRecordIdBO medicalRecordIdBO = new MedicalRecordIdBO();
        MedicalRecord medicalRecord = this.drRecordDao.getPtOrDrSendLateCase(doctorId, patientId,
                MedicalRecord.ERelation.RELATION_ONESELF.getValue(),null);
        if (medicalRecord == null) {
            medicalRecordIdBO.setIdFlag(MedicalRecordIdBO.IDFLAG_NO);
            return medicalRecordIdBO;
        }
        medicalRecordIdBO.setIdFlag(MedicalRecordIdBO.IDFLAG_YES);
        String recordId = medicalRecord.getId();
        medicalRecordIdBO.setId(recordId);
        if (medicalRecord.getCreateAt() == null) {
            LOGGER.warn("病历记录创建时间为空,recordId:{}", recordId);
        } else {
            String dateStr = DateUtil.formatDate(medicalRecord.getCreateAt(), DateUtil.DATE_FORMAT_CN);
            medicalRecordIdBO.setCreateDate(dateStr);
        }
        return medicalRecordIdBO;
    }

    @Override
	public MedicalRecordBO getMedicalRecord(Long doctorId, Long patientId, Integer chineseMedicine) {
    	Criteria criteria = Criteria.where("doctorId").is(doctorId).and("patientId").is(patientId)
    			.and("caseType").is(MedicalRecord.CASETYPE_DOCTORRECORD);
    	if (chineseMedicine != null) {
    		if (chineseMedicine.equals(1)) {
    			criteria.and("chineseMedicine").is(chineseMedicine);
    		} else {
    			criteria.orOperator(Criteria.where("chineseMedicine").is(0), Criteria.where("chineseMedicine").exists(false));
    		}
    	}
    	Query query = Query.query(criteria).with(Sort.by(Direction.DESC, "id")).limit(1);
    	List<MedicalRecord> records = medicalRecordRepository.find(query);
    	MedicalRecord record = !CollectionUtils.isEmpty(records) ? records.get(0) : null;
    	MedicalRecordBO bo = new MedicalRecordBO();
    	if (record != null) {
    		BeanUtils.copyProperties(record, bo);
    	}
		return bo;
	}
    
    @Override
    public void addMedicalRecordByBO(MedicalRecordBO medicalRecordBO) {

        // 病历记录
        MedicalRecord medicalRecord = new MedicalRecord();
        BeanUtils.copyProperties(medicalRecordBO, medicalRecord);
        medicalRecordBO.setRelation(MedicalRecord.ERelation.RELATION_ONESELF.getValue());

        // 处理就诊人
        if (medicalRecordBO.getPatientProfileId() == null || medicalRecordBO.getPatientProfileId() == 0) {
            Long patientProfileId = patientProfileHandler.getPatientProfileId(medicalRecordBO.getUcDoctorId(), medicalRecordBO.getPatientId(), medicalRecordBO.getUcPatientId());
            medicalRecord.setPatientProfileId(patientProfileId);
        }

        if (medicalRecordBO.getCaseType() == MedicalRecord.CASETYPE_RECOM) {// 系统处方
            MedicalRecordRecomBO recomBO = medicalRecordBO.getRecordRecom();
            MedicalRecordRecom recom = new MedicalRecordRecom();
            recom.setRecommendId(recomBO.getRecommendId());
            recom.setInvalid(recomBO.getInvalid());
            medicalRecord.setRecordRecom(recom);
        }
        medicalRecord.setPatientProfileId(medicalRecordBO.getPatientProfileId());
        this.medicalRecordRepository.save(medicalRecord);
        // 发送MQ完成预约病历工单
        workOrderManage.sendReserveMedicalRrecordEventCompletedEventMqMsg(medicalRecord.getUcDoctorId(), medicalRecord.getUcPatientId(), WorkOrderConstant.COMPLETE_TYPE_A);
    }

    @Override
    public List<MedicalRecordScreenBO> getScreenList(Long doctorId, Long patientId) {
        // 查询筛选条件列表
        List<MedicalRecordScreen> list = this.medicalRecordScreenRepository.findByDoctorIdAndPatientId(doctorId, patientId);
        List<MedicalRecordScreenBO> boList = new ArrayList<>();
        MedicalRecordScreenBO bo = new MedicalRecordScreenBO(-1, "全部");
        boList.add(bo);
        // 以防有脏数据，手动去重
        List<Integer> valueList = new ArrayList<>();
        // 装配
        Optional.ofNullable(list).orElse(Lists.newArrayList()).forEach(mrc -> {
            if (valueList.contains(mrc.getRelation())) {
                LOGGER.warn("筛选条件有脏数据,doctorId:{},patientId:{},relation:{}", doctorId, patientId, mrc.getRelation());
                return;
            }
            MedicalRecordScreenBO mrsBo = new MedicalRecordScreenBO(mrc.getRelation(), mrc.getRelationName());
            boList.add(mrsBo);
            valueList.add(mrc.getRelation());
        });
        return boList;
    }

    @Override
    @Async
    public void notifyRevisit(Long dId) {
        List<String> drPrIdList = new ArrayList<>();
        String toDayPartKey = DateUtil.formatDate(new Date(), DateUtil.DATE_FORMAT);
        // 今天
        String dayKey = NOTIFY_REVISIT_RECORDID_KEY + toDayPartKey;
        Long length = RedisUtil.listOps().llen(dayKey);
        for (int i = 0; i < length; i++) {
            String revisitStr = RedisUtil.listOps().lindex(dayKey, i);
            // String revisitStr = RedisUtil.listOps().lpop(dayKey);移除元素并返回
            RedisRevisitBO redisRevisitBO;
            try {
                redisRevisitBO = JacksonMapper.toObj(revisitStr, RedisRevisitBO.class);
            } catch (IOException e) {
                LOGGER.error("今天复诊提醒转换json出错,json:{}", revisitStr);
                continue;
            }
            if (redisRevisitBO == null) {
                LOGGER.error("今天复诊提醒转换json为空,json:{}", revisitStr);
                continue;
            }
            // 方便测试
            if (dId != null) {
                if (redisRevisitBO.getDoctorId().longValue() != dId.longValue()) {
                    continue;
                }
            }
            String drPrId = redisRevisitBO.getDoctorId() + "-" + redisRevisitBO.getPatientId();
            if (drPrIdList.contains(drPrId)) {
                LOGGER.info("今天该患者和该医生已发过通知,drPrId:{}", drPrId);
                continue;
            }
            String recoreId = redisRevisitBO.getId();
            MedicalRecord medicalRecord = this.medicalRecordRepository.get(recoreId);
            Integer invalid = Optional.ofNullable(medicalRecord.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
            if (invalid != MedicalRecord.INVALID_STATUS_NORMAL) {
                LOGGER.warn("病历作废，不发送提醒，recoreId:{}", recoreId);
                continue;
            }
            NotifyRevisitBO revisitBO = new NotifyRevisitBO();
            revisitBO.setDoctorId(redisRevisitBO.getDoctorId());
            revisitBO.setPatientId(redisRevisitBO.getPatientId());
            revisitBO.setDoctorName(redisRevisitBO.getDoctorName());
            revisitBO.setPatientName(redisRevisitBO.getPatientName());
            revisitBO.setDayFlag(NotifyRevisitBO.DAYFLAG_TODAY);// 今天
            revisitBO.setRevisitDate(toDayPartKey);
            // 发通知
            try {
                this.remoter.notifyRevisitIM(revisitBO);
            } catch (Exception e) {
                LOGGER.error("今天复诊提醒调用IM异常,json:{}", revisitStr, e);
                continue;
            }
            drPrIdList.add(drPrId);
        }
    }

    /**
     * 构建处方VO
     * DrCaseServiceImpl.buildRecom()
     *
     * @param medicalRecord
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月4日
     * @since 1.0.0
     */
    private RecordPrescriptionVO buildRecom(MedicalRecord medicalRecord) {
        MedicalRecordRecom medicalRecordRecom = medicalRecord.getRecordRecom();
        if (medicalRecordRecom == null) {
            LOGGER.warn("系统处方为空,recordId:{}", medicalRecord.getId());
            return null;
        }
        RecordPrescriptionVO recordPrescriptionVO = new RecordPrescriptionVO(medicalRecordRecom.getRecommendId(), null);
        //处方作废
        recordPrescriptionVO.setInvalid(Optional.ofNullable(medicalRecordRecom.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL));
        //处方默认图片
        if (recordPrescriptionVO.getInvalid() == MedicalRecord.INVALID_STATUS_INVALID) {
            recordPrescriptionVO.setUrl(ImageUrlUtil.getMedicalRecordImg(ConfigUtil.getString("prescription.invalid.img.url")));
        } else {
            recordPrescriptionVO.setUrl(ImageUrlUtil.getMedicalRecordImg(ConfigUtil.getString("prescription.img.url")));
        }
        return recordPrescriptionVO;
    }

    /**
     * 处理换行。
     * DrCaseServiceImpl.handleAmc()
     *
     * @param result
     *
     * @Author lichaopi
     * @Date 2018年6月11日
     * @since 1.0.0
     */
    private void handleAmc(AmcResultVO result) {
        if (result == null) {
            return;
        }
        String inquirySymptom = result.getInquirySymptom();
        if (StringUtils.isNotEmpty(inquirySymptom)) {
            result.setInquirySymptom(inquirySymptom.replaceAll("\\r|\\n", ""));
        }
        List<ConclusionVO> list = result.getConclusions();
        Optional.ofNullable(list).orElse(Lists.newArrayList()).forEach(conclusionVO -> {
            if (StringUtils.isNotEmpty(conclusionVO.getTitle())) {
                conclusionVO.setTitle(conclusionVO.getTitle().replaceAll("\\r|\\n", ""));
            }
            if (StringUtils.isNotEmpty(conclusionVO.getContent())) {
                conclusionVO.setContent(conclusionVO.getContent().replaceAll("\\r|\\n", ""));
            }
        });
    }

    @Override
    public DrRecordIdBO saveDrRecordTemporary(DrCaseParams params) throws BusinessException {
        DrRecordIdBO recordIdBO = new DrRecordIdBO();
        // 验证并装配数据
        MedicalRecord medicalRecord = this.drCaseToMedicalRecord(params, null);
        // 保存病历
        this.medicalRecordRepository.save(medicalRecord);

        PatientMedicalRecord patientMedicalRecord;
        try {
            patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_TEMPORARY);// 暂存
            this.patientMedicalRecordRepository.save(patientMedicalRecord);
        } catch (Exception e) {
            LOGGER.warn("保存患者发送病历异常", e);
            this.medicalRecordRepository.remove(medicalRecord);
            LOGGER.info("异常成功删除病历记录");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        recordIdBO.setRecordId(medicalRecord.getId());
        // 更新复诊时间和诊断结果
        this.patientIntelligentLabelService.updateRevisitTimeAndDiagnosis(medicalRecord);
        return recordIdBO;
    }

    @Override
    public MedicalRecordDoctorBO getDrRecordBOMessage(Long recommendId) {
        MedicalRecord medicalRecord = this.medicalRecordRepository.getMRByRecomId(recommendId);
        // 查询患者病历
        if (medicalRecord == null) {
            return null;
        }
        MedicalRecordDoctorBO medicalRecordDoctorBO = this.buildRecordMessageBO(medicalRecord);
        // 查询患者病历
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByDrRecordId(medicalRecord.getId());
        if (patientMedicalRecord != null) {
            medicalRecordDoctorBO.setPtRecordId(patientMedicalRecord.getId());
        }
        return medicalRecordDoctorBO;
    }

    /**
     * 构建Im病历消息
     * DrCaseServiceImpl.buildImRecordMessage()
     *
     * @param medicalRecord
     *
     * @return
     *
     * @since 1.0.0
     */
    private DoctorsMedicalRecordBO buildImRecordMessage(MedicalRecord medicalRecord) {
        DoctorsMedicalRecordBO doctorsMedicalRecordBO = new DoctorsMedicalRecordBO();
        MedicalRecordDoctorBO medicalRecordDoctorBO = this.buildRecordMessageBO(medicalRecord);
        //复制属性
        BeanUtils.copyProperties(medicalRecordDoctorBO, doctorsMedicalRecordBO);
        doctorsMedicalRecordBO.setMedicalRecordId(medicalRecordDoctorBO.getRecordId());// 病历id
        doctorsMedicalRecordBO.setDoctorHospital(medicalRecordDoctorBO.getHospitalName());// 医院姓名
        doctorsMedicalRecordBO.setPatientGender(medicalRecordDoctorBO.getGenderName());// 性别
        doctorsMedicalRecordBO.setAge(medicalRecordDoctorBO.getAge() + medicalRecordDoctorBO.getAgeUnit());// 年龄
        doctorsMedicalRecordBO.setDoctorTitle(medicalRecordDoctorBO.getTitle());// 职称
        doctorsMedicalRecordBO.setDoctorsSummary(medicalRecordDoctorBO.getPatientOrder());// 医嘱内容
        String diagnosisInfoListStr = Optional.ofNullable(medicalRecordDoctorBO.getDiagnosisInfoList()).map(JSON::toJSONString).orElse(null);
        doctorsMedicalRecordBO.setDiagnosisInfoList(diagnosisInfoListStr);
        return doctorsMedicalRecordBO;
    }

    /**
     * 构建病历消息BO
     * DrCaseServiceImpl.buildRecordMessage()
     *
     * @param medicalRecord
     *
     * @return
     *
     * @since 1.0.0
     */
    private MedicalRecordDoctorBO buildRecordMessageBO(MedicalRecord medicalRecord) {
        MedicalRecordDoctorBO medicalRecordDoctorBO = new MedicalRecordDoctorBO();
        medicalRecordDoctorBO.setRecordId(medicalRecord.getId());
        MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
        MedicalRecordRecom medicalRecordRecom = recordDoctor.getRecom();
        if (medicalRecordRecom != null) {
            medicalRecordDoctorBO.setRecommendId(medicalRecordRecom.getRecommendId());
        }
        BeanUtils.copyProperties(medicalRecord, medicalRecordDoctorBO);
        medicalRecordDoctorBO.setPatientName(medicalRecord.getName());

        Integer gender = medicalRecord.getGender();
        medicalRecordDoctorBO.setGender(gender);
        medicalRecordDoctorBO.setGenderName(MedicalRecord.GenderEnum.val(gender).getName());

        // 主诉截取100个字符
        String mainComplaint = recordDoctor.getMainComplaint();
        medicalRecordDoctorBO.setMainComplaint(mainComplaint);
        if (mainComplaint != null && mainComplaint.length() > 100) {
            medicalRecordDoctorBO.setMainComplaint(mainComplaint.substring(0, 99));
        }
        // 诊断
        List<String> diagnosisList = recordDoctor.getDiagnosisList();
        medicalRecordDoctorBO.setDiagnosis(this.buildDiagnosis(diagnosisList));
        medicalRecordDoctorBO.setDiagnosisInfoList(recordDoctor.getDiagnosisInfoList());
        // 拼装医嘱内容
        this.buildOrder(medicalRecord, medicalRecordDoctorBO);
        return medicalRecordDoctorBO;
    }

    /**
     * 诊断列表转换成字符串
     * DrCaseServiceImpl.buildDiagnosis()
     *
     * @param diagnosisList
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    private String buildDiagnosis(List<String> diagnosisList) {
        return Joiner.on(",").skipNulls().join(Optional.ofNullable(diagnosisList).orElse(Lists.newArrayList()));
    }


    /**
     * 拼装患者端和医生端医嘱内容
     * DrCaseServiceImpl.buildOrder()
     *
     * @param medicalRecord
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    private void buildOrder(MedicalRecord medicalRecord, MedicalRecordDoctorBO medicalRecordDoctorBO) {
        // 处方字符串
        String recomStr = ConfigUtil.getString("patient.recom.text");// 请按医嘱购药后服用
        String reversitFormat = ConfigUtil.getString("reversit.text");// 下次复诊....
        String messageStr = ConfigUtil.getString("record.message.text");// 我为你写了一份...
        // 复诊字符串
        String reversit = "";
        // 判断有无复诊时间
        MedicalRecordDoctor medicalRecordDoctor = medicalRecord.getRecordDoctor();
        if (medicalRecordDoctor.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {
            Integer number = medicalRecordDoctor.getRevisitNumber();// 几天、几周后
            String dateUnit = medicalRecordDoctor.getRevisitDateUnit();
            if (Objects.equals(dateUnit, MedicalRecordDoctor.DATE_UNTI_MONTH)) {
                dateUnit = "个" + dateUnit;
            }
            String revisitDate = DateUtil.formatDate(medicalRecordDoctor.getRevisitDate(), DateUtil.DATE_FORMAT_CN);
            reversit = String.format(reversitFormat, number, dateUnit, revisitDate);
        }
        // 医嘱小结
        String orderStr = "";
        if (medicalRecordDoctor.getDoctorOrder() != null) {
            orderStr = medicalRecordDoctor.getDoctorOrder();
            // 超过100字符串，截取
            if (orderStr.length() > 100) {
                orderStr = orderStr.substring(0, 99);
            }
        }
        String patientOrder;// 医嘱内容
        Integer displayType; // 病历类型
        // 没有处方
        if (medicalRecord.getRecordDoctor().getRecom() == null) {
            // 患者医嘱内容
            patientOrder = reversit + orderStr;
            // 当没有复诊时间和医嘱小结时，加一段文字
            if (StringUtils.isEmpty(patientOrder)) {
                patientOrder = messageStr;
            }
            // 病历类型
            if (!StringUtils.isEmpty(reversit) && !StringUtils.isEmpty(orderStr)) {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_FIFTH;// 复诊+医嘱小结
            } else if (!StringUtils.isEmpty(reversit) && StringUtils.isEmpty(orderStr)) {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_SIXTH;// 复诊
            } else if (StringUtils.isEmpty(reversit) && !StringUtils.isEmpty(orderStr)) {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_SEVENTH;// 医嘱小结
            } else {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_ETGHTH;//
            }
        } else {// 有处方
            // 患者医嘱内容
            patientOrder = recomStr + reversit + orderStr;
            // 病历类型
            if (!StringUtils.isEmpty(reversit) && !StringUtils.isEmpty(orderStr)) {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_FIRST;// 处方+复诊+医嘱小结
            } else if (!StringUtils.isEmpty(reversit) && StringUtils.isEmpty(orderStr)) {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_SECOND;// 处方+复诊
            } else if (StringUtils.isEmpty(reversit) && !StringUtils.isEmpty(orderStr)) {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_THIRD;// 处方+医嘱小结
            } else {
                displayType = DoctorsMedicalRecordBO.MEDICAL_DISPLAY_TYPE_FOURTH;// 处方
            }

        }
        medicalRecordDoctorBO.setDisplayType(displayType);
        medicalRecordDoctorBO.setPatientOrder(patientOrder);
    }


    @Override
    public void updateDrCase(String recordId) throws BusinessException {
        // 查询病历
        MedicalRecord medicalRecord = this.medicalRecordRepository.get(recordId);
        Assert.notNull(medicalRecord, String.format("没有查询到病历 recordId:%s", recordId));
        // 更新病历状态（去掉暂存）
        medicalRecord.setTemporary(null);
        // 已发送标识
        medicalRecord.setSend(MedicalRecord.SEND_YES);
        this.medicalRecordRepository.update(medicalRecord);
        // 判断病历页筛选条件是否已存在
        super.saveMedicalRecordScreen(medicalRecord);
        // 更新患者发送病历状态
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByDrRecordId(medicalRecord.getId());
        try {
            if (patientMedicalRecord == null) {
                LOGGER.warn("查询患者发送病历为空,drRecordId:{}", medicalRecord.getId());
                throw new BusinessException(ExceptionCodes.FAILED);
            }
            patientMedicalRecord.setStatus(Constants.CASE_STATUS_FINISH);
            this.patientMedicalRecordRepository.update(patientMedicalRecord);
        } catch (Exception e) {
            LOGGER.warn("更新医生发送病历错误", e);
            medicalRecord.setTemporary(MedicalRecord.TEMPORARY_YES);
            medicalRecord.setSend(null);
            this.medicalRecordRepository.update(medicalRecord);
            LOGGER.info("异常成功更新病历记录为暂存");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 保存redis复诊时间
        try {
            this.setRecordKey(medicalRecord);
        } catch (Exception e) {
            LOGGER.warn("保存医生发送病历错误", e);
            medicalRecord.setTemporary(MedicalRecord.TEMPORARY_YES);
            medicalRecord.setSend(null);
            this.medicalRecordRepository.update(medicalRecord);
            LOGGER.info("异常成功更新病历记录为暂存");
            patientMedicalRecord.setStatus(Constants.CASE_STATUS_TEMPORARY);
            this.patientMedicalRecordRepository.update(patientMedicalRecord);
            LOGGER.info("异常成功还原医生发送病历");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
    }

    /**
     * 构造医生发送病历
     * DrCaseServiceImpl.buildPatientCase()
     *
     * @param medicalRecord
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    private PatientMedicalRecord buildPatientCase(MedicalRecord medicalRecord, Integer status) {
        PatientMedicalRecord patientMedicalRecord = new PatientMedicalRecord();
        BeanUtils.copyProperties(medicalRecord, patientMedicalRecord);
        patientMedicalRecord.setId(null);//清空id
        patientMedicalRecord.setDepartmentName(medicalRecord.getDepartment());//科室
        patientMedicalRecord.setSource(Constants.CASE_SOURCE_DOCTOR);// 医生填写病历
        patientMedicalRecord.setStatus(status);// 是否暂存
        patientMedicalRecord.setDrRecordId(medicalRecord.getId());// 病历id
        patientMedicalRecord.setFinishTime(medicalRecord.getCreateAt().getTime());
        patientMedicalRecord.setDoctorMedicalRecord(medicalRecord.getRecordDoctor());// 医生填写病历
        return patientMedicalRecord;
    }

    @Override
    public boolean getRevisitInfo(RevisitNoticeParamBO revisitNoticeParamBO) {
        Date startTime = DateUtil.parseStrToDateTime(revisitNoticeParamBO.getStartTime());
        Date endTime = DateUtil.parseStrToDateTime(revisitNoticeParamBO.getEndTime());
        Long doctorId = revisitNoticeParamBO.getDoctorId();
        Long patientId = revisitNoticeParamBO.getPatientId();
        List<MedicalRecord> revisitList = this.drRecordDao.getRevisitInfoList(doctorId, patientId, startTime, endTime);
        return !CollectionUtils.isEmpty(revisitList);
    }

    /**
     * 图片复制处理
     * DrCaseServiceImpl.handleImgList()
     *
     * @param doctorId
     * @param imgList
     *
     * @return
     *
     * @throws Exception
     * @Author lichaopi
     * @Date 2018年6月29日
     * @since 1.0.0
     */
    private List<String> handleImgList(Long doctorId, List<String> imgList) throws Exception {
        List<String> list = new ArrayList<>();
        String url = ConfigUtil.getString("emr.img.url");
        String dir = ImageUtil.getBaseUpload(Constants.RECORD_TYPE);
        for (String imgStr : Optional.ofNullable(imgList).orElse(Lists.newArrayList())) {
            if (imgStr.contains(url)) {// 有域名
                // 读取图片
                File file = new File(dir + imgStr.replace(url, ""));
                if (!file.exists()) {
                    LOGGER.info("图片文件不存在,imgUrl:{}", imgStr);
                    throw new IllegalArgumentException(String.format("图片文件不存在,imgUrl:%s", imgStr));
                }
                // 图片转换成MultipartFile
                MultipartFile mFile = File2MultipartFileUtil.convert(file);
                // 图片上传
                String imgUrl = ImageUtil.getUri(ImageUtil.upload(Constants.RECORD_TYPE, mFile, doctorId), Constants.RECORD_TYPE);
                list.add(imgUrl);
            } else {
                list.add(imgStr);
            }
        }
        return list;
    }

    @Override
    public PatientOrDoctorCaseVO getLateRecord(Long doctorId, Long patientId,Integer num) throws BusinessException {
        MedicalRecord medicalRecord = this.drRecordDao.getPtOrDrSendLateCase(doctorId, patientId, null,num);
        PatientOrDoctorCaseVO patientOrDoctorCaseVO = new PatientOrDoctorCaseVO();
        if (medicalRecord == null) {
            patientOrDoctorCaseVO.setCaseType(PatientOrDoctorCaseVO.CASE_TYPE_NO);
            LOGGER.debug("最近病历为空 doctorId:{} patientId:{}", doctorId, patientId);
            return patientOrDoctorCaseVO;
        }
        patientOrDoctorCaseVO.setCaseType(medicalRecord.getCaseType());
        // 医生病历或医生带处方病历
        Integer caseType = patientOrDoctorCaseVO.getCaseType();
        switch (caseType) {
            case MedicalRecord.CASETYPE_DOCTORRECORD:
                patientOrDoctorCaseVO.setDrCaseVO(this.buildDrRecordVO(medicalRecord, DR_RECORD_ALL));
                break;
            case MedicalRecord.CASETYPE_DOCTORRECORD_RECOM:
                patientOrDoctorCaseVO.setDrCaseVO(this.buildDrRecordVO(medicalRecord, DR_RECORD_ALL));
                break;
            case MedicalRecord.CASETYPE_PATIENTRECORD: // 患者病历
                patientOrDoctorCaseVO.setPtCaseVO(this.buildPtRecordVO(medicalRecord, PT_RECORD_ALL));
                break;
            case MedicalRecord.CASETYPE_CONSULT: // 线上诊室病历
                patientOrDoctorCaseVO.setDrCaseVO(this.handleConsultRoom(medicalRecord.getRecordConsult(), medicalRecord, PT_CONSULT_ROOM_ALL));
                break;
            default:
                LOGGER.warn("病历类型不匹配 caseId:{} caseType:{}", medicalRecord.getId(), caseType);
        }
        return patientOrDoctorCaseVO;
    }

    @Override
    public List<RecordRecomIdBO> getRecordRecomIdBO(List<Long> recomIdList) {
        List<MedicalRecord> mrList = this.drRecordDao.getRecordListByRecomIdList(recomIdList);
        Function<MedicalRecord, RecordRecomIdBO> medicalRecordRecordRecomIdBOFunction = medicalRecord -> {
            RecordRecomIdBO recordRecomIdBO = new RecordRecomIdBO();
            recordRecomIdBO.setRecordId(medicalRecord.getId());
            recordRecomIdBO.setRecomId(medicalRecord.getRecordDoctor().getRecom().getRecommendId());
            return recordRecomIdBO;
        };
        return Optional.ofNullable(mrList).orElse(Lists.newArrayList())
                       .stream()
                       .map(medicalRecordRecordRecomIdBOFunction)
                       .collect(Collectors.toList());
    }

    @Override
    public void updatePrescriptionStatus(Long doctorId, Long recommendId, Integer invalidStatus) {
        MedicalRecord medicalRecord = this.medicalRecordRepository.findByDoctorIdAndRecommendId(doctorId, recommendId);
        Assert.notNull(medicalRecord, String.format("没有查询到病历信息，doctorId : %s recommendId : %s", doctorId, recommendId));
        String drRecordId = medicalRecord.getId();
        Integer caseType = medicalRecord.getCaseType();
        if (MedicalRecord.CASETYPE_DOCTORRECORD_RECOM == caseType) {
            //设置病历中处方状态
            medicalRecord.getRecordDoctor().getRecom().setInvalid(invalidStatus);
            PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByDrRecordId(drRecordId);
            MedicalRecordDoctor medicalRecordDoctor = patientMedicalRecord.getDoctorMedicalRecord();
            MedicalRecordRecom medicalRecordRecom = medicalRecordDoctor.getRecom();
            medicalRecordRecom.setInvalid(invalidStatus);
            this.patientMedicalRecordRepository.update(patientMedicalRecord);
        } else {
            MedicalRecordRecom recordRecom = medicalRecord.getRecordRecom();
            recordRecom.setInvalid(invalidStatus);
        }
        this.medicalRecordRepository.update(medicalRecord);
    }

    @Override
    public DrCaseInvalidVO updateDrCaseStatus(Long doctorId, String recordId, Integer invalidStatus) throws BusinessException {
        MedicalRecord medicalRecord = this.medicalRecordRepository.get(recordId);
        if (medicalRecord == null) {
            LOGGER.warn("没有查询到病历信息，doctorId = {} recordId = {}", doctorId, recordId);
            throw new BusinessException(BaseExceptionCodes.FAILED);
        }
        if (Objects.equals(medicalRecord.getInvalid(), invalidStatus)) {
            LOGGER.warn("病历当前作废状态和需要修改状态一致，不更新病历状态 recordId = {}", recordId);
            return new DrCaseInvalidVO(recordId, medicalRecord.getInvalid(), medicalRecord.getInvalidTime());
        }
        medicalRecord.setInvalid(invalidStatus);
        medicalRecord.setInvalidTime(new Date());
        this.medicalRecordRepository.update(medicalRecord);

        //更新患者病历作废状态
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByDrRecordId(recordId);
        patientMedicalRecord.setInvalid(medicalRecord.getInvalid());
        patientMedicalRecord.setInvalidTime(medicalRecord.getInvalidTime());
        this.patientMedicalRecordRepository.update(patientMedicalRecord);

        //删除X天复诊智能标签
        PatientIntelligentLabelUtil.removeRevisitTime(doctorId, patientMedicalRecord.getPatientId());
        //更新消息卡片状态
        RecommandDrugBO recommandDrugBO = new RecommandDrugBO();
        //病历ID
        recommandDrugBO.setMedicalRecordId(recordId);
        //病历作废状态
        recommandDrugBO.setInvalid(medicalRecord.getInvalid());
        try {
            String noticeRecordImUrl = ConfigUtil.getString("notice.record.invalid");
            RpcHttpUtils.asyncCallPost(noticeRecordImUrl, JacksonMapper.toJson(recommandDrugBO));
        } catch (JsonProcessingException e) {
            LOGGER.error("json转换失败 {}", recommandDrugBO, e);
        }
        return new DrCaseInvalidVO(recordId, medicalRecord.getInvalid(), medicalRecord.getInvalidTime());
    }

    @Override
    public List<RecordTemplateVO> getTemplateList() {
        Sort sort = new Sort(Sort.Direction.ASC, "sort");
        Iterable<EmrRecordTemplate> templateList = this.emrRecordTemplateRepository.findAll(sort);
        List<RecordTemplateVO> templateVoLis = new ArrayList<>();
        templateList.forEach(template -> {
            RecordTemplateVO recordTemplateVO = new RecordTemplateVO();
            BeanUtils.copyProperties(template, recordTemplateVO);
            templateVoLis.add(recordTemplateVO);
        });
        return templateVoLis;
    }

    /**
     * 处理线上诊室病历
     * DrCaseServiceImpl.handleConsultRoom()
     *
     * @param medicalRecordConsultRoom
     * @param medicalRecord
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年9月12日
     * @since 1.0.0
     */
    private DrCaseVO handleConsultRoom(MedicalRecordConsultRoom medicalRecordConsultRoom, MedicalRecord medicalRecord, int flag) {
        if (medicalRecordConsultRoom == null) {
            LOGGER.info("线上认定病历为空");
            return null;
        }
        DrCaseVO recordVO = new DrCaseVO();
        if (flag == PT_CONSULT_ROOM_ALL) {
            BeanUtils.copyProperties(medicalRecord, recordVO);
            recordVO.setCreateAt(medicalRecord.getCreateAt().getTime());
            String createDate = DateUtil.formatDate(medicalRecord.getCreateAt(), "yyyy-MM-dd hh:mm");
            recordVO.setCreateDate(createDate);
        }
        // 默认普通模板
        recordVO.setTemplateType(MedicalRecordDoctor.TEMPLATE_TYPE_COMMON);
        // 装配主诉,咨询主题>病情主诉>患病时长>用药情况
        recordVO.setMainComplaint(super.getMainComplaint(medicalRecordConsultRoom));
        // 装配既往史,既往病史>药物过敏史
        recordVO.setPastHistory(super.getPastHistory(medicalRecordConsultRoom));
        // 装配舒张压和收缩压和医嘱小结
        Integer type = Optional.ofNullable(medicalRecordConsultRoom.getType()).orElse(BaseMedicalRecordConsultRoom.CONSULT_ROOM_TYPE_OLD);
        if (type == BaseMedicalRecordConsultRoom.CONSULT_ROOM_TYPE_OLD) {
            recordVO.setDiastole(medicalRecordConsultRoom.getDiastole());
            recordVO.setSystolic(medicalRecordConsultRoom.getSystolic());
        }
        recordVO.setDoctorOrder(medicalRecordConsultRoom.getTreatment());
        // 组装图片地址
        List<ImgFileVO> imgListVo = Optional.ofNullable(medicalRecordConsultRoom.getImgList()).orElse(Lists.newArrayList())
                                            .stream()
                                            .map(imgFile -> ImageUrlUtil.getCaseImgDomain(imgFile.getImgUrl()))
                                            .map(url -> new ImgFileVO(null, url))
                                            .collect(Collectors.toList());
        recordVO.setImgList(imgListVo);
        return recordVO;
    }

    /**
     * 获取患者首聊：病情描述、病历描述文案
     *
     * @param doctorId
     * @param patientId
     * @param type
     * @param recordId
     *
     * @return
     */
    @Override
    public String getDiseaseContent(Long doctorId, Long patientId, Integer type, String recordId) {

        String content = "";
        switch (type) {

            case Constants.PATIENT_CONSULT_TYPE_MEDICATRECORD:
                PatientMedicalRecord patientMedicalRecord = patientMedicalRecordRepository.findByDrRecordId(recordId);
                if (patientMedicalRecord != null && patientMedicalRecord.getDoctorMedicalRecord() != null) {
                    /*
                    病历详情
                    ----------
                    【患者】姓名  性别  年龄+年龄单位
                    【主诉】
                    【现病史】
                    【既往史】
                    【诊断】
                    */
                    String name = patientMedicalRecord.getName();
                    String gender = MedicalRecord.GenderEnum.val(patientMedicalRecord.getGender()).getName();
                    String age = patientMedicalRecord.getAge() + Optional.ofNullable(patientMedicalRecord.getAgeUnit()).orElse("");
                    String patientInfo = "【患者】" + String.join("\t", name, gender, age);
                    String mainComplaint = "【主诉】" + Optional.ofNullable(patientMedicalRecord.getDoctorMedicalRecord().getMainComplaint()).orElse("");
                    String preDisease = "【现病史】" + Optional.ofNullable(patientMedicalRecord.getDoctorMedicalRecord().getPresentDisease()).orElse("");
                    String pastHistory = "【既往史】" + Optional.ofNullable(patientMedicalRecord.getDoctorMedicalRecord().getPastHistory()).orElse("");
                    List<String> diagnosisList = patientMedicalRecord.getDoctorMedicalRecord().getDiagnosisList();
                    String diagnosis = "【诊断】" + String.join(",", Optional.ofNullable(diagnosisList).orElse(Collections.emptyList()));
                    content = String.join("<br/>", "病历详情", "--------------------", patientInfo, mainComplaint, preDisease, pastHistory, diagnosis);
                }

                break;
            case Constants.PATIENT_CONSULT_TYPE_DISEASE:
                PatientDisease patientDisease = patientDiseaseRepository.get(recordId);
                if (patientDisease != null) {
                    /*
                    病情描述
                    ----------
                    【患者】姓名  性别  年龄+年龄单位
                    【诊断】
                    病情描述病情描述病情描述
                    ----------
                    医院|科室|医生
                    */
                    String gender = MedicalRecord.GenderEnum.val(patientDisease.getPatientGender()).getName();
                    String age = patientDisease.getPatientAge() + Optional.ofNullable(patientDisease.getPatientAgeUnit()).orElse("");
                    String patientInfo = "【患者】" + String.join("\t", patientDisease.getPatientName(), gender, age);
                    String diagnosis = "【诊断】" + patientDisease.getOfflineDiagnosis();
                    String diseaseContent = patientDisease.getDescription();
                    String offlineDoctorInfo = String.join("|", patientDisease.getOfflineHospital(), patientDisease.getOfflineDepartment(),
                            patientDisease.getOfflineDoctor());
                    content = String.join("<br/>", "病情描述", "--------------------", patientInfo, diagnosis, diseaseContent, "--------------------",
                            offlineDoctorInfo);
                }
                break;

            default:
                LOGGER.error("获取患者首聊：病情描述、病历描述文案失败， doctorId={},patientId={},type={},recordId={}", doctorId, patientId, type, recordId);
                break;
        }

        return content;
    }

    @Override
    public Boolean getCaseExist(Long patientId, Long doctorId,Boolean isAddRecommed) throws BusinessException {

        LOGGER.info("调用用户中心获取id 入参 patientId：{}， doctorId:{}", patientId, doctorId);
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build());
        Long ucDoctorId = ucUserIdVOResult.getData().getUcDoctorId();
        Long ucPatientId = ucUserIdVOResult.getData().getUcPatientId();
        LOGGER.info("调用用户中心获取id 返回 ucPatientId：{}， ucDoctorId:{}", ucPatientId, ucDoctorId);
        //发送处方按钮需要校验
        if(isAddRecommed != null && isAddRecommed){
            //有问诊，才能开处方
          /*  if(!RedisUtil.hashOps().hexist(doctorId + "_" + patientId , "sessionId")){
                throw new BusinessException(ExceptionCodes.NEED_APPLY_SESSION);
            }*/
            String existKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
            if (!RedisUtil.keyOps().existsKey(existKey)) {
                throw new BusinessException(ExceptionCodes.NEED_APPLY_SESSION);
            }else {
                Integer consultStatus = Integer.valueOf(RedisUtil.hashOps().hget(existKey, ConsultConstant.CONSULT_STATUS_KEY));
                if(Objects.equals(consultStatus,5)){
                    /**
                     * 先比较版本号，小于2.3.1 则提示升级，否则提示等待医生接诊
                     */
                    boolean flag = false;
                    try {
                        flag = checkVersion();
                    } catch (Exception e) {
                        LOGGER.error("获取版本号比较版本大小异常", e);
                    }
                    if (flag) {
                        throw new BusinessException(ExceptionCodes.UPGRADE_REMIND);
                    }

                    throw new BusinessException(ExceptionCodes.WAIT_DOCTOR_ACCEPT);
                }
                if(!Objects.equals(consultStatus,1)){
                    throw new BusinessException(ExceptionCodes.WAIT_PATIENT_PAY_SESSION);
                }

            }
        }
        List<Integer> caseList = new ArrayList<>();
        //纯手填病历才视为医生填写病历
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);

        return medicalRecordRepository.existMedicalRecordByUcPatient(doctorId, ucPatientId, caseList);
    }

    @Override
    public Boolean getChineseCaseExist(Long patientId, Long doctorId) {
        LOGGER.info("调用用户中心获取id 入参 patientId：{}， doctorId:{}", patientId, doctorId);
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build());
        Long ucPatientId = ucUserIdVOResult.getData().getUcPatientId();
        LOGGER.info("调用用户中心获取id 返回 ucPatientId：{}", ucPatientId);

        List<Integer> caseList = new ArrayList<>();
        //纯手填病历才视为医生填写病历
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        //中医病历
        Integer chineseMedicine = MedicalRecord.CHINESE_MEDICINE;
        return medicalRecordRepository.existChineseMedicalRecordByUcPatient(doctorId, ucPatientId, caseList, chineseMedicine);
    }

    @Override
    public PatientDisease getLastCondition(Long doctorId, Long patientId) {
        return patientDiseaseDao.getPatientSendLateCase(doctorId,patientId);
    }

    @Override
    public List<DiagnosisVO> diagnosisList(Long patientId, Long doctorId, Integer ifChinese) {
        List<DiagnosisVO> diagnosisList = new ArrayList<>();
        List<MedicalRecord> recordList = this.drRecordDao.queryFirstMedicalRecordByChineseMedicine(doctorId, patientId, 1, 1, null, ifChinese);
        if (CollectionUtils.isNotEmpty(recordList) && recordList.get(0) != null && recordList.get(0).getRecordDoctor() != null
                && CollectionUtils.isNotEmpty(recordList.get(0).getRecordDoctor().getDiagnosisList())) {
            List<String> diagnoses = recordList.get(0).getRecordDoctor().getDiagnosisList();
            List<DiagnosisBO> boList;
            if (MedicalRecord.CHINESE_MEDICINE.equals(ifChinese)) {
                boList = recommendFeignClient.findByNamesChinese(diagnoses);
            } else {
                boList =  recommendFeignClient.getDiagnosisByNames(diagnoses);
            }
            if (CollectionUtils.isNotEmpty(boList)){
                for (DiagnosisBO bo : boList) {
                    DiagnosisVO vo = new DiagnosisVO();
                    BeanUtils.copyProperties(bo, vo);
                    diagnosisList.add(vo);
                }
            }
        }
        return diagnosisList;
    }


    @Override
    public List<DiagnosisVO> diagnosisListPatientMerge(Long ucPatientId, Long doctorId, Integer ifChinese) {
        List<DiagnosisVO> diagnosisList = new ArrayList<>();
        List<MedicalRecord> recordList = this.drRecordDao.queryFirstMedicalRecordByChineseMedicinePatientMerge(doctorId, ucPatientId, 1, 1, null, ifChinese);
        if (CollectionUtils.isNotEmpty(recordList) && recordList.get(0) != null && recordList.get(0).getRecordDoctor() != null
                && CollectionUtils.isNotEmpty(recordList.get(0).getRecordDoctor().getDiagnosisList())) {
            MedicalRecordDoctor recordDoctor = recordList.get(0).getRecordDoctor();
            List<String> diagnoses = recordDoctor.getDiagnosisList();
            List<DiagnosisBO> boList;
            if (MedicalRecord.CHINESE_MEDICINE.equals(ifChinese)) {
                boList = recommendFeignClient.findByNamesChinese(diagnoses);
            } else {
                boList =  recommendFeignClient.getDiagnosisByNames(diagnoses);
            }
            if (CollectionUtils.isNotEmpty(boList)){
                // 智能处方优化，诊断中需要带上备注信息
                Map<String, String> nameRemarkMap = Maps.newHashMap();
                if (CollectionUtils.isNotEmpty(recordDoctor.getDiagnosisInfoList())) {
                    nameRemarkMap = recordDoctor.getDiagnosisInfoList().stream()
                            .filter(diagnosisRecomBO -> StringUtils.isNotBlank(diagnosisRecomBO.getDiagnosisName()) && StringUtils.isNotBlank(diagnosisRecomBO.getRemark()))
                            .collect(toMap(DiagnosisRecomBO::getDiagnosisName, DiagnosisRecomBO::getRemark, (v1, v2) -> v1));
                }
                for (DiagnosisBO bo : boList) {
                    DiagnosisVO vo = new DiagnosisVO();
                    BeanUtils.copyProperties(bo, vo);
                    vo.setRemark(nameRemarkMap.get(bo.getName()));
                    diagnosisList.add(vo);
                }
            }
        }
        return diagnosisList;
    }


    @Override
    public List<DiagnosisVO> recomDiagnosisList(Long patientId, Long doctorId, Integer ifChinese) {
        List<DiagnosisVO> diagnosisList = new ArrayList<>();
        List<DiagnosisBO> lastDiagnosisList = recommendFeignClient.findLastDiagnosisList(doctorId, patientId, ifChinese);
        if (CollectionUtils.isEmpty(lastDiagnosisList)){
            return this.diagnosisList(patientId,doctorId,ifChinese);
        }
        for (DiagnosisBO bo : lastDiagnosisList) {
            DiagnosisVO vo = new DiagnosisVO();
            BeanUtils.copyProperties(bo, vo);
            diagnosisList.add(vo);
        }
        return diagnosisList;
    }

    @Override
    public List<DiagnosisVO> recomDiagnosisListPatientMerge(Long patientId, Long doctorId, Integer ifChinese) throws BusinessException {
        List<DiagnosisVO> diagnosisList = new ArrayList<>();
        LOGGER.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            LOGGER.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        List<DiagnosisBO> lastDiagnosisList = recommendFeignClient.findLastDiagnosisListPatientMerge(doctorId, ucPatientId, ifChinese);
        if (CollectionUtils.isEmpty(lastDiagnosisList)){
            return this.diagnosisListPatientMerge(ucPatientId, doctorId, ifChinese);
        }
        for (DiagnosisBO bo : lastDiagnosisList) {
            DiagnosisVO vo = new DiagnosisVO();
            BeanUtils.copyProperties(bo, vo);
            diagnosisList.add(vo);
        }
        return diagnosisList;
    }

    @Override
    public SaveCaseVO newSaveDrMedicalRecord(DrCaseParams params, Boolean send, Integer chineseMedicine, Long groupId) throws BusinessException {
        SaveCaseVO saveCaseVO = new SaveCaseVO();
        // 验证并装配数据
        MedicalRecord medicalRecord = this.drCaseToMedicalRecord(params, chineseMedicine);
        if (send != null && send) {
            medicalRecord.setSend(MedicalRecord.SEND_YES);// 已发送标识
        }
        // 保存病历
        this.medicalRecordRepository.save(medicalRecord);
        // 判断病历页筛选条件是否已存在
        super.saveMedicalRecordScreen(medicalRecord);
        // 保存患者发送病历
        PatientMedicalRecord patientMedicalRecord = null;
        /*if (send != null && send) {
            patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_FINISH);
            this.patientMedicalRecordRepository.save(patientMedicalRecord);
        }*/
        //TODO 2019/9/10 5:53 下午 屏蔽发送标识，只保存也同步至患者病历,并且表示为存在病历，可提供线下咨询
        patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_FINISH);
        this.patientMedicalRecordRepository.save(patientMedicalRecord);
//        RedisUtil.hashOps()
//                .hset(CommonConstant.CONSULT_MEDICAL_RECORD_EXIST, params.getPatientId() + "_" + params.getDoctorId(), patientMedicalRecord.getId());

        MessageSendResultBO resultBO;
        List<String> diagnosisList = medicalRecord.getRecordDoctor().getDiagnosisList();
        // 更新自定义诊断库-2.20
        Long doctorId = medicalRecord.getDoctorId();
        // 回写备注
        try {
            Long patientId = medicalRecord.getPatientId();
//            Boolean remarkFlag = this.remoter.saveRemarkName(doctorId, patientId, params.getPatientName(),
//                    params.getPatientGender(), params.getAge(), params.getAgeUnit());
            Boolean remarkFlag = doctorFeignClient.saveRemarkName(doctorId, patientId, params.getPatientName(),
                    params.getPatientGender(), params.getAge(), params.getAgeUnit());
            saveCaseVO.setRemarkFlag(remarkFlag);
            saveCaseVO.setRemarkFlag(remarkFlag);
        } catch (Exception e) {
            LOGGER.warn("反写患者备注异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 调用IM发送病历
        //if (send != null && send) {
        DoctorsMedicalRecordBO doctorsMedicalRecordBO;
        try {
            doctorsMedicalRecordBO = this.buildImRecordMessage(medicalRecord);
//            doctorsMedicalRecordBO.setPatientsMedicalRecordId(patientMedicalRecord.getId());// 患者病历id
            //患者端改用 medical_record
            doctorsMedicalRecordBO.setPatientsMedicalRecordId(medicalRecord.getId());
        } catch (Exception e) {
            LOGGER.error("发送病历拼装消息数据异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        try {
            //调用im新接口
            Map map = JSON.parseObject(JSON.toJSONString(doctorsMedicalRecordBO), Map.class);
            CustomMessageDTO customMessageDTO = new CustomMessageDTO();
            customMessageDTO.setChatType("chatgroups");
            customMessageDTO.setTo(String.valueOf(groupId));
            customMessageDTO.setData(map);
            customMessageDTO.setMsgType(MsgTypeEnum.ONLINE_EMR.getBusinessType());
            imFeignClient.sendCustomMessageWithGroup(customMessageDTO);
        } catch (Exception e) {
            LOGGER.warn("调用IM发送病历异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        //}

        // 存入redis复诊时间,放在最后,以免事务异常需要删除
        try {
            this.setRecordKey(medicalRecord);
        } catch (Exception e) {
            LOGGER.warn("存入redis复诊异常");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        saveCaseVO.setRecordId(medicalRecord.getId());// 病历id
        // 更新复诊时间和诊断结果
        this.patientIntelligentLabelService.updateRevisitTimeAndDiagnosis(medicalRecord);
        return saveCaseVO;
    }

    private void checkWesternDiagnosis(List<DiagnosisRecomBO> diagnosisRecomBOList) {
        if (CollectionUtil.isEmpty(diagnosisRecomBOList)) {
            return;
        }
        // 1.获取最新的西医诊断信息
        Set<Long> diagnosisIds = diagnosisRecomBOList.stream().map(DiagnosisRecomBO::getId).collect(Collectors.toSet());
        Map<String, Long> lastNameDiagnosisIdMap = recommendFeignClient.findWesternDiagnosisByIds(diagnosisIds);
        // 2.筛选出ICD-10中不存在的诊断,抛错 .. 如果ICD-10存在但是id不一致，自动更新
        Set<String> notIcd10DiagonsisNames = Sets.newHashSet();
        diagnosisRecomBOList.forEach(diagnosisRecomBO -> {
            if (!lastNameDiagnosisIdMap.containsKey(diagnosisRecomBO.getDiagnosisName())) {
                notIcd10DiagonsisNames.add(diagnosisRecomBO.getDiagnosisName());
            } else {
                Long newDiagnosisId = lastNameDiagnosisIdMap.get(diagnosisRecomBO.getDiagnosisName());
                Long oldDiagnosisId = diagnosisRecomBO.getId();
                if (ObjectUtil.notEqual(oldDiagnosisId, newDiagnosisId)) {
                    diagnosisRecomBO.setId(newDiagnosisId);
                    log.info("诊断：{} 的id由原 {} 自动更新为最新的ICD-10的id：{}", diagnosisRecomBO.getDiagnosisName(), oldDiagnosisId, newDiagnosisId);
                }
            }
        });
        if (CollectionUtil.isNotEmpty(notIcd10DiagonsisNames)) {
            String errorMsg = String.join("；", notIcd10DiagonsisNames) + " 与icd-10无法匹配成功，请重新选择";
            throw new BusinessException(13050202, errorMsg);
        }
    }

    @Transactional
    @Override
    public SaveCaseVO saveDrMedicalRecordByUserCenter(DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException{
        // 升级了最新的西医 ICD-10 编码后,需要对编码进行校验,不满足的直接报错
        if (Objects.equals(0, chineseMedicine)) {
            checkWesternDiagnosis(params.getDiagnosisInfoList());
        }

        SaveCaseVO saveCaseVO = new SaveCaseVO();
        // 验证并装配数据
        MedicalRecord medicalRecord = this.drCaseToMedicalRecordByUserCenter(params, chineseMedicine);
        if (send != null && send) {
            medicalRecord.setSend(MedicalRecord.SEND_YES);// 已发送标识
        }
        // 保存病历
        this.medicalRecordRepository.save(medicalRecord);
        // 发送MQ完成预约病历工单
        workOrderManage.sendReserveMedicalRrecordEventCompletedEventMqMsg(medicalRecord.getUcDoctorId(), medicalRecord.getUcPatientId(), WorkOrderConstant.COMPLETE_TYPE_A);

        // 判断病历页筛选条件是否已存在
        super.saveMedicalRecordScreenByUserCenter(medicalRecord);
        // 保存患者发送病历
        PatientMedicalRecord patientMedicalRecord = null;
        patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_FINISH);
        this.patientMedicalRecordRepository.save(patientMedicalRecord);
//        RedisUtil.hashOps()
//                .hset(CommonConstant.CONSULT_MEDICAL_RECORD_EXIST, params.getPatientId() + "_" + params.getDoctorId(), patientMedicalRecord.getId());

        MessageSendResultBO resultBO;
        List<String> diagnosisList = medicalRecord.getRecordDoctor().getDiagnosisList();
        // 更新自定义诊断库-2.20
        Long doctorId = medicalRecord.getDoctorId();
        // 回写备注
        try {
//            Long patientId = medicalRecord.getPatientId();
//            Boolean remarkFlag = this.remoter.saveRemarkName(doctorId, patientId, params.getPatientName(),
//                    params.getPatientGender(), params.getAge(), params.getAgeUnit());
            saveCaseVO.setRemarkFlag(false);
        } catch (Exception e) {
            LOGGER.warn("反写患者备注异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 调用IM发送病历
        //if (send != null && send) {
        DoctorsMedicalRecordBO doctorsMedicalRecordBO;
        try {
            doctorsMedicalRecordBO = this.buildImRecordMessage(medicalRecord);
            //患者端改用 medical_record
            doctorsMedicalRecordBO.setPatientsMedicalRecordId(medicalRecord.getId());
            //既往史和患病史封装
            if(null!=params.getPastHistory()){
                doctorsMedicalRecordBO.setPastHistory(params.getPastHistory());
            }
            if(null!=params.getPresentDisease()){
                doctorsMedicalRecordBO.setPresentDisease(params.getPresentDisease());
            }
        } catch (Exception e) {
            LOGGER.error("发送病历拼装消息数据异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        //调用im新接口
        Map map = JSON.parseObject(JSON.toJSONString(doctorsMedicalRecordBO), Map.class);
        CustomMessagePatientDoctorDTO dto  = new CustomMessagePatientDoctorDTO();
        dto.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        dto.setFrom(String.valueOf(medicalRecord.getUcDoctorId()));
        dto.setFromType(UserTypeEnum.DOCTOR);
        dto.setPatientId(medicalRecord.getUcPatientId());
        dto.setDoctorId(medicalRecord.getUcDoctorId());
        dto.setMsgType(MsgTypeEnum.ONLINE_EMR.getBusinessType());
        dto.setData(map);

        LOGGER.info("调用 im 发送病历：ucPatientId：{}， UCDoctorID：{}", medicalRecord.getUcPatientId(), medicalRecord.getUcDoctorId());
        CommonResponse<MsgVO> msgVOCommonResponse = imFeignClient.sendCustomMessageWithPatientDoctor(dto);

        LOGGER.info("调用 im 发送病历response：code：{}， msg：{}", msgVOCommonResponse.getCode(), msgVOCommonResponse.getMsg());
        if (msgVOCommonResponse.getCode() != 0){
            throw new BusinessException(ExceptionCodes.SEND_CASE_FAIL, "IM 病历发送失败");
        }

        // 存入redis复诊时间,放在最后,以免事务异常需要删除
        try {
            this.setRecordKey(medicalRecord);
        } catch (Exception e) {
            LOGGER.warn("存入redis复诊异常");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        saveCaseVO.setRecordId(medicalRecord.getId());// 病历id
        // 更新复诊时间和诊断结果
        this.patientIntelligentLabelService.updateRevisitTimeAndDiagnosis(medicalRecord);

        // 记录历史诊断
        recordHistoryDiagnosis(params.getDiagnosisInfoList(), medicalRecord.getUcDoctorId(), chineseMedicine);

        //调用日志服务，存储操作日志，线上病历日志操作
        try {
            log.info("上传线上病历medicalRecord:{}", medicalRecord);
            logService.pushOnlineCaseLog(medicalRecord, HealthLogConstant.ACTION_ADD + HealthLogConstant.CONTENT_ONLINE_CASE, HealthArchivesActionTypeEnum.ADD.getActionType());
        } catch (Exception e) {
            log.info("上传线上病历日志失败：{}", medicalRecord, e);
        }
        return saveCaseVO;

    }

    /**
     * 医生给患者添加线上病历时，记录历史诊断
     *
     * @param diagnosisList
     * @param ucDoctorId
     * @param chineseMedicine 是否中医（1是 0否）
     */
    private void recordHistoryDiagnosis(List<DiagnosisRecomBO> diagnosisList, Long ucDoctorId, Integer chineseMedicine){
        try {
            if (CollectionUtils.isEmpty(diagnosisList) || ucDoctorId == null || chineseMedicine == null) {
                log.warn("医生为患者填写线上病历时记录历史诊断，参数错误，diagnosisList={},ucDoctorId={},chineseMedicine={}", diagnosisList, ucDoctorId, chineseMedicine);
                return;
            }
            HistoryDiagnosisParam param = HistoryDiagnosisParam.builder()
                    .businessId(ucDoctorId)
                    .role(com.drstrong.health.common.utils.UserUtil.getRole())
                    .build();
            Integer type = YesNoEnum.isYes(chineseMedicine) ? HealthArchivesConstants.DIAGNOSIS_TYPE_CHINESE : HealthArchivesConstants.DIAGNOSIS_TYPE_WEST;
            List<DiagnosisDTO> diagnosisDTOS = diagnosisList.stream()
                    .filter(bo -> bo.getId() != null)
                    .map(bo -> new DiagnosisDTO(bo.getId(), bo.getDiagnosisName(), type, bo.getRemark()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(diagnosisDTOS)){
                return;
            }
            if (YesNoEnum.isYes(chineseMedicine)){
                param.setChineseDiagnosis(diagnosisDTOS);
            }else {
                param.setWestDiagnosis(diagnosisDTOS);
            }
            log.info("医生为患者填写线上病历时，记录历史诊断，param：{}", param);
            recommendFeignClient.saveHistoryDiagnosis(param);
        } catch (Exception e) {
           log.error("医生为患者填写线上病历时记录历史诊断异常，diagnosisList={},ucDoctorId={},chineseMedicine={}", diagnosisList, ucDoctorId, chineseMedicine, e);
        }
    }

    @Override
    public DrRecordVO getEmrRecordCaseDetail(String id) throws BusinessException {

        Optional<MedicalRecord> optional = this.medicalRecordRepository.findById(id);
        MedicalRecord medicalRecord;
        if(optional.isPresent()){
            medicalRecord = optional.get();
        } else {
            throw new BusinessException(ExceptionCodes.RECORD_NOT_EXIST);
        }
        DrRecordVO recordVO = new DrRecordVO();
        Date date = medicalRecord.getCreateAt();
        if (date == null) {
            LOGGER.warn("创建时间没有，recordId:{}", medicalRecord.getId());
        }
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(medicalRecord.getDoctorId(), medicalRecord.getPatientId(),false);
        if(userInfo == null){
            LOGGER.info("医生或患者信息不存在。doctorId={}, patientId={}", medicalRecord.getDoctorId(), medicalRecord.getPatientId());
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        Integer agencyId = medicalRecord.getAgencyId();

        BeanUtils.copyProperties(medicalRecord, recordVO);

        // 电子病历不再展示医生的实体医院，改为互联网医院
        boolean isHaiNan = Objects.equals(AgencyContant.HAINAN_AGENCY, agencyId);
        recordVO.setHospitalSealUrl(isHaiNan ? PRESCRIPTION_HISTORY_HAINAN_URL : PRESCRIPTION_HISTORY_TONGLU_URL);
        recordVO.setHospitalName(isHaiNan ? AgencyContant.HAINAN_AGENCY_NAME : AgencyContant.TONGLU_AGENCY_NAME);

        //默认不显示作废按钮，因为目前只有先病历后处方的才会有作废按钮
        recordVO.setShowInvalidBtn(1);
        recordVO.setCreateAt(date.getTime());
        Integer caseType = medicalRecord.getCaseType();
        if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD || caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
            // 医生填写病历
            DrCaseVO drCaseVO = this.buildDrRecordVO(medicalRecord, DR_RECORD_SON);
            //如果是先病历后处方的，才有作废状态
            if (caseType == MedicalRecord.CASETYPE_DOCTORRECORD_RECOM) {
                Integer invalid = Optional.ofNullable(drCaseVO.getInvalid()).orElse(MedicalRecord.INVALID_STATUS_NORMAL);
                recordVO.setShowInvalidBtn(invalid.equals(MedicalRecord.INVALID_STATUS_NORMAL) ? 0 : 1);
            }
            recordVO.setMdicalRecordVO(drCaseVO);
        } else if (caseType == MedicalRecord.CASETYPE_RECOM) {
            // 老数据没有单位，默认返回"岁"
            String ageUnit = medicalRecord.getAgeUnit();
            if (StringUtils.isEmpty(ageUnit)) {
                recordVO.setAgeUnit(MedicalRecord.AgeUnitEunm.YEAR.getUnit());
            }
            // 处方和带基本病情的处方
            RecordPrescriptionVO prescriptionVO = this.buildRecom(medicalRecord);
            recordVO.setMdicalRecordVO(prescriptionVO);
        } else {
            LOGGER.warn("返回病历记录列表有脏数据,recordId:{}", medicalRecord.getId());
        }
        recordVO.setChineseMedicine(medicalRecord.getChineseMedicine() == null ? 0 : medicalRecord.getChineseMedicine());
        return recordVO;
    }

    @Override
    public boolean getPatientIfExistRecord(Long ucPatientId, Long doctorId, Integer chineseMedicine) throws BusinessException {
        List<Integer> chineseMedicineList = new ArrayList<>();
        if(Constants.CHINESE_MEDICINE_RECORD == chineseMedicine){
            chineseMedicineList.add(Constants.CHINESE_MEDICINE_RECORD);
        } else {
            chineseMedicineList.add(Constants.WESTERN_MEDICINE_RECORD);
            //为空或者为0为西药病历
            chineseMedicineList.add(null);
        }
        LOGGER.warn("校验患者是否存在病历,chineseMedicine:{},chineseMedicineList:{}", chineseMedicine,chineseMedicineList);
        return this.medicalRecordRepository.patientIfExistRecord(ucPatientId, doctorId, MedicalRecord.CASETYPE_DOCTORRECORD, chineseMedicineList);
    }

    @Override
    public boolean invalidMedicalRecord(Long recomId) throws BusinessException {
        MedicalRecord medicalRecord = medicalRecordRepository.getByRecomId(recomId);
        if(null != medicalRecord && Objects.equals(medicalRecord.getRecordRecom().getInvalid(), MedicalRecord.INVALID_STATUS_NORMAL)){
            medicalRecord.getRecordRecom().setInvalid(MedicalRecord.INVALID_STATUS_INVALID);
            medicalRecordRepository.update(medicalRecord);
            return true;
        }
        return false;
    }
    @Transactional
    @Override
    public SaveCaseVO saveFastDrMedicalRecordByUserCenter(DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException{

        SaveCaseVO saveCaseVO = new SaveCaseVO();
        // 验证并装配数据
        MedicalRecord medicalRecord = this.drCaseToFastMedicalRecordByUserCenter(params, chineseMedicine);
        if (send != null && send) {
            medicalRecord.setSend(MedicalRecord.SEND_YES);// 已发送标识
        }
        // 保存病历
        this.medicalRecordRepository.save(medicalRecord);
        // 判断病历页筛选条件是否已存在
        super.saveMedicalRecordScreenByUserCenter(medicalRecord);
        // 保存患者发送病历
        PatientMedicalRecord patientMedicalRecord = null;
        patientMedicalRecord = this.buildPatientCase(medicalRecord, Constants.CASE_STATUS_FINISH);
        this.patientMedicalRecordRepository.save(patientMedicalRecord);
//        RedisUtil.hashOps()
//                .hset(CommonConstant.CONSULT_MEDICAL_RECORD_EXIST, params.getPatientId() + "_" + params.getDoctorId(), patientMedicalRecord.getId());

        MessageSendResultBO resultBO;
        List<String> diagnosisList = medicalRecord.getRecordDoctor().getDiagnosisList();
        // 更新自定义诊断库-2.20
        Long doctorId = medicalRecord.getDoctorId();
        // 回写备注
        try {
//            Long patientId = medicalRecord.getPatientId();
//            Boolean remarkFlag = this.remoter.saveRemarkName(doctorId, patientId, params.getPatientName(),
//                    params.getPatientGender(), params.getAge(), params.getAgeUnit());
            saveCaseVO.setRemarkFlag(false);
        } catch (Exception e) {
            LOGGER.warn("反写患者备注异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 调用IM发送病历
        //if (send != null && send) {
        DoctorsMedicalRecordBO doctorsMedicalRecordBO;
        try {
            doctorsMedicalRecordBO = this.buildImRecordMessage(medicalRecord);
            //患者端改用 medical_record
            doctorsMedicalRecordBO.setPatientsMedicalRecordId(medicalRecord.getId());
            //既往史和患病史封装
            if(null!=params.getPastHistory()){
                doctorsMedicalRecordBO.setPastHistory(params.getPastHistory());
            }
            if(null!=params.getPresentDisease()){
                doctorsMedicalRecordBO.setPresentDisease(params.getPresentDisease());
            }
        } catch (Exception e) {
            LOGGER.error("发送病历拼装消息数据异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        //调用im新接口
        Map map = JSON.parseObject(JSON.toJSONString(doctorsMedicalRecordBO), Map.class);
        CustomMessagePatientDoctorDTO dto  = new CustomMessagePatientDoctorDTO();
        dto.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        dto.setFrom(String.valueOf(medicalRecord.getUcDoctorId()));
        dto.setFromType(UserTypeEnum.DOCTOR);
        dto.setPatientId(medicalRecord.getUcPatientId());
        dto.setDoctorId(medicalRecord.getUcDoctorId());
        dto.setMsgType(MsgTypeEnum.ONLINE_EMR.getBusinessType());
        dto.setData(map);

        LOGGER.info("调用 im 发送病历：ucPatientId：{}， UCDoctorID：{}", medicalRecord.getUcPatientId(), medicalRecord.getUcDoctorId());
        CommonResponse<MsgVO> msgVOCommonResponse = imFeignClient.sendCustomMessageWithPatientDoctor(dto);

        LOGGER.info("调用 im 发送病历response：code：{}， msg：{}", msgVOCommonResponse.getCode(), msgVOCommonResponse.getMsg());
        if (msgVOCommonResponse.getCode() != 0){
            throw new BusinessException(ExceptionCodes.SEND_CASE_FAIL, "IM 病历发送失败");
        }

        // 存入redis复诊时间,放在最后,以免事务异常需要删除
        try {
            this.setRecordKey(medicalRecord);
        } catch (Exception e) {
            LOGGER.warn("存入redis复诊异常");
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        saveCaseVO.setRecordId(medicalRecord.getId());// 病历id
        // 更新复诊时间和诊断结果
        this.patientIntelligentLabelService.updateRevisitTimeAndDiagnosis(medicalRecord);


        //调用日志服务，存储操作日志，线上病历日志操作
        try {
            log.info("上传线上病历");
            logService.pushOnlineCaseLog(medicalRecord, HealthLogConstant.ACTION_ADD + HealthLogConstant.CONTENT_ONLINE_CASE, HealthArchivesActionTypeEnum.ADD.getActionType());
        } catch (Exception e) {
            log.info("上传线上病历日志失败：{}", medicalRecord, e);
        }
        return saveCaseVO;

    }
    /**
     * 【医生端 用户中心改造】
     * @param params
     * @param chineseMedicine
     * @return
     * @throws BusinessException
     */
    private MedicalRecord drCaseToFastMedicalRecordByUserCenter(DrCaseParams params, Integer chineseMedicine) throws BusinessException {
        // 查询医生信息
        Long doctorId = params.getDoctorId();
        Long patientId = params.getPatientId();

        //获取用户中心id
        UcUserIdVO ucUserIdVO = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).doctorId(doctorId).build()).getData();
        if (ucUserIdVO == null){
            throw new BusinessException(ExceptionCodes.UC_ID_GET_ERROR, "用户中心id获取失败");
        }
        Long ucPatientId = ucUserIdVO.getUcPatientId();
        Long ucDoctorId = ucUserIdVO.getUcDoctorId();

        if (chineseMedicine !=null && chineseMedicine == 1){
            //校验医生是否中医
            Boolean ifChinese = doctorFeignClient.ifChinese(doctorId);
            if (ifChinese == null || !ifChinese) {
                throw new BusinessException(BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getCode(), BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getValue());
            }
        }
        RecomUserInfoBO remoterUserInfo = this.remoter.getUserInfo(doctorId, patientId, true);
        if (remoterUserInfo == null) {
            LOGGER.warn("医生信息和医生备注患者信息为null,doctorId:{},patient:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        RecomDoctorBO doctorBO = remoterUserInfo.getDoctor();
        // 验证数据
        this.verifyFastMedicalRecord(params, doctorBO);

        // 判断家庭成员关系
        Integer relation;
        String patientName = params.getPatientName();
        Integer patientGender = params.getPatientGender();
        String ageUnit = params.getAgeUnit();
        try {
//            relation = this.remoter.judgeFamily(patientId, patientName, patientGender, params.getAge(), ageUnit);
            relation = patientFeignClient.judgeFamily(patientId, patientName, patientGender, params.getAge(), ageUnit);
        } catch (Exception e) {
            LOGGER.error("判断家庭成员关系异常,params:{}", params, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        if (relation == -1) {// 家庭关系不存在，存为其它家庭成员
            relation = MedicalRecord.ERelation.RELATION_OTHER.getValue();
        }
        LOGGER.info("判断过后家庭成员关系参数,realtion:{}", relation);
        // 判断医生病历类型和暂存状态
        int caseType = MedicalRecord.CASETYPE_DOCTORRECORD;// 不带处方病历
        Integer temporary = null;// 暂存标识
        if (params.getRecommendId() != null) {
            caseType = MedicalRecord.CASETYPE_DOCTORRECORD_RECOM;// 带处方病历
            temporary = MedicalRecord.TEMPORARY_YES;// 暂存
        }
        // 基本信息
        String doctorBOName = doctorBO.getName();
        //String departmentName = doctorBO.getDepartmentName();
        String hospitalName = doctorBO.getHospitalName();

        // 装配病历子对象
        // 复诊时间
        Date revisitDate = null;
        Integer revisitNumber = null;
        String revisitDateUnit = null;
        if (params.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {// 有复诊时间
            revisitNumber = params.getRevisitNumber();
            revisitDateUnit = params.getRevisitDateUnit();
            Integer day = params.getRevisitNumber();
            if (MedicalRecordDoctor.DATE_UNTI_WEKK.equals(params.getRevisitDateUnit())) {
                day = day * 7;
            } else if (MedicalRecordDoctor.DATE_UNTI_MONTH.equals(params.getRevisitDateUnit())) {
                day = day * 30;
            }
            Date nowDate = new Date();
            Calendar cl = Calendar.getInstance();
            cl.setTime(nowDate);
            cl.add(Calendar.DATE, day);
            revisitDate = cl.getTime();
        }
        // 图片处理（有可能是别的病历图片带过来的）
        List<String> imgStrList;
        try {
            imgStrList = this.handleImgList(doctorId, params.getImgList());
        } catch (Exception e) {
            LOGGER.warn("图片处理异常", e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }

        // 图片加uuid
        List<ImgFile> imgList = Optional.ofNullable(imgStrList)
                .orElse(Lists.newArrayList())
                .stream()
                .map(s -> {
                    String uuid = StringUtil.formatUUID();
                    ImgFile img = new ImgFile();
                    img.setUuid(uuid);
                    img.setUrl(s);
                    return img;
                }).collect(Collectors.toList());

        // 诊断处理
        List<String> diagnosisList = params.getDiagnosisList();
        List<DiagnosisRecomBO> diagnosisInfoList = params.getDiagnosisInfoList();

        //量表编号处理
        MedicalRecordScale scale = null;
        if (params.getExtBizId() != null) {
            scale = new MedicalRecordScale();
            String extBizId = EmrScaleUtil.handleExtBizId(params.getExtBizId());
            scale.setExtBizId(extBizId);
        }
        //查询模板名称
        Long templateId = params.getTemplateId();
        String templateName = null;
        if (templateId != null) {
            EmrRecordTemplate template = this.emrRecordTemplateRepository.get(params.getTemplateId());
            if (template == null) {
                LOGGER.info("查询模板对象为空,templateId:{}", templateId);
                throw new BusinessException(ExceptionCodes.EMR_RECORD_TEMPLATE_NO_EXIST);
            }
            templateName = template.getName();

        }
        // 医生病历信息
        MedicalRecordDoctor medicalRecordDoctor = MedicalRecordDoctor.newBuilder()
                .mainComplaint(params.getMainComplaint())
                .presentDisease(params.getPresentDisease())
                .pastHistory(params.getPastHistory())
                .temperature(params.getTemperature())
                .weight(params.getWeight())
                .heartRete(params.getHeartRete())
                .systolic(params.getSystolic())
                .diastole(params.getDiastole())
                .moreExamine(params.getMoreExamin())
                .alt(params.getAlt())
                .ast(params.getAst())
                .hbvDna(params.getHbvDna())
                .diagnosisList(diagnosisList)
                .diagnosisInfoList(diagnosisInfoList)
                .doctorOrder(params.getDoctorOrder())
                .revisitFalg(params.getRevisitFalg())
                .revisitNumber(revisitNumber)
                .revisitDateUnit(revisitDateUnit)
                .revisitDate(revisitDate)
                .imgList(imgList)
                .templateType(params.getTemplateType())
                .templateId(params.getTemplateId())
                .scale(scale)
                .templateName(templateName)
                .build();
        // 设置处方对象
        if (params.getRecommendId() != null) {
            MedicalRecordRecom recom = new MedicalRecordRecom();
            recom.setRecommendId(params.getRecommendId());
            recom.setInvalid(MedicalRecordRecom.INVALID_STATUS_NORMAL);
            medicalRecordDoctor.setRecom(recom);
        }
        MedicalRecord build = MedicalRecord.newBuilder()
                .doctorId(doctorId)
                .doctorName(doctorBOName)
                .department(UserUtil.getOneDepartName(doctorBO))
                .hospitalName(hospitalName)
                .patientId(patientId)
                .name(patientName)
                .gender(patientGender)
                .age(params.getAge())
                .ageUnit(ageUnit)
                .caseType(caseType)
                .relation(relation)
                // 暂存标识
                .temporary(temporary)
                // 医生职称
                .title(doctorBO.getTitle())
                //病历状态
                .invalid(MedicalRecord.INVALID_STATUS_NORMAL)
                .recordDoctor(medicalRecordDoctor)
                .createAt(new Date())
                .changedAt(new Date())
                .createBy(doctorBOName)
                .changedBy(doctorBOName)
                //【添加用户中心id】
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .build();

        // 病历添加互联网医院id属性
        fillAgencyIdInfo(build, doctorId);

        if (chineseMedicine != null){
            build.setChineseMedicine(chineseMedicine);
        }
        return build;
    }
    private void fillAgencyIdInfo(MedicalRecord medicalRecord, Long doctorId){
        Integer doctorAgencyId = AgencyContant.TONGLU_AGENCY;
        try {
            doctorAgencyId = userInfoImpl.getDoctorAgencyIdByDoctorId(doctorId);
        } catch (Exception e) {
            log.error("drCaseToFastMedicalRecordByUserCenter获取医生互联医院id失败", e);
        }
        medicalRecord.setAgencyId(doctorAgencyId);
    }
    private void verifyFastMedicalRecord(DrCaseParams drCaseParams, RecomDoctorBO doctorBO) throws BusinessException {
        // 验证患者姓名
        String patientName = drCaseParams.getPatientName();
        LimitValueConfig.validationString(LimitValueConfig.LIMIT_PATIENT_NAME, patientName);

        // 将中文标点符号替换为英文标点符号 from V2.9.2(保存处方中引过来的)
        patientName = NameUtils.replaceChinesePunctuation(patientName);

        if (!patientName.trim().matches(NameUtils.VALIDATE_REGEX_NAME)) {
            LOGGER.warn("患者姓名包含特殊字符: patientName:{}", patientName);
            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
        }
        drCaseParams.setPatientName(patientName);
        // 验证性别
        Integer gender = drCaseParams.getPatientGender();
        MedicalRecord.GenderEnum gEnum = MedicalRecord.GenderEnum.val(gender);
        if (gEnum == null) {
            LOGGER.warn("患者性别不合法,gender : {}", gender);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 验证年龄
        Integer patientAge = drCaseParams.getAge();
        LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_PATIENT_AGE, patientAge);

        // 校验输入的年龄单位，允许的值（周，个月，岁）
        String ageUnit = drCaseParams.getAgeUnit();
        if (MedicalRecord.AgeUnitEunm.val(ageUnit) == null) {
            LOGGER.warn("患者性别不合法,gender : {}", gender);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 诊断非空验证
        if (drCaseParams.getRecommendId() != null) {// 有推荐id时诊断必填
            if (drCaseParams.getDiagnosisList() == null || drCaseParams.getDiagnosisList().isEmpty()) {
                LOGGER.warn("有推荐id,诊断必填,recomId:{}", drCaseParams.getRecommendId());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }
        //如果是灰度医生需要返回icd10诊断
        if (doctorBO.getLabel().getDiagnosis() && drCaseParams.getDiagnosisList() != null && !drCaseParams.getDiagnosisList().isEmpty()) {
            RecomDiagnosisBO diagnosisBO = this.remoter.getRecomICD10(drCaseParams.getDiagnosisList());
            List<String> diagnosisList = diagnosisBO.getDiagnosis();
            if (diagnosisList == null || diagnosisList.isEmpty() || diagnosisList.size() != drCaseParams.getDiagnosisList().size()) {
                LOGGER.warn("保存病历，灰度医生不可以选择非标准诊断");
                throw new BusinessException(ExceptionCodes.ICD10_DIAGNOSIS_SELECT);
            }
        }
        // 主诉、现病史、既往史必填标识1必0非
        int requFalg = Integer.parseInt(ConfigUtil.getString("main.complaint.flag"));
        // 验证主诉和现病史
        String mainCom = drCaseParams.getMainComplaint();
        String presentD = drCaseParams.getPresentDisease();
        LOGGER.info("主诉原始输入: mainCom:{} 现病史原始输入: presentD:{}", mainCom, presentD);
        if (StringUtils.isAllBlank(mainCom, presentD) && requFalg == CaseInitVO.REQUIRED_YES) {
            LOGGER.warn("主诉或现病史为空: mainCom:{},presentD:{}", mainCom, presentD);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 表情处理
        if (StringUtils.isNotBlank(mainCom)) {
            mainCom = NameUtils.handleUtf8mb4(mainCom.trim(), "");
            drCaseParams.setMainComplaint(mainCom);
        } else {
            drCaseParams.setMainComplaint(null);
        }
        if (StringUtils.isNotBlank(presentD)) {
            presentD = NameUtils.handleUtf8mb4(presentD.trim(), "");
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_DISEASE_PRESENTDISEASE, presentD)) {
                LOGGER.warn("患者现病史长度不符合规定,presentD : {}", presentD);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            drCaseParams.setPresentDisease(presentD);
        } else {
            drCaseParams.setPresentDisease(null);
        }
        // 验证既往史
        String pastHistory = drCaseParams.getPastHistory();
        LOGGER.info("既往史原始输入: pastHistory:{}", pastHistory);
        if (StringUtils.isBlank(pastHistory) && requFalg == CaseInitVO.REQUIRED_YES) {
            LOGGER.warn("既往史为空: pastHistory:{}", pastHistory);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (StringUtils.isNotBlank(pastHistory)) {
            pastHistory = NameUtils.handleUtf8mb4(pastHistory.trim(), null);
            if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_DISEASE_PAST, pastHistory)) {
                LOGGER.warn("患者既往史长度不符合规定,pastHistory : {}", pastHistory);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }
            drCaseParams.setPastHistory(pastHistory);
        } else {
            drCaseParams.setPastHistory(null);
        }

        // 体温
        Double temperature = drCaseParams.getTemperature();
        if (temperature != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_TEMPERATURE, temperature);
        }
        // 体重
        Double weight = drCaseParams.getWeight();
        if (weight != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_WEIGHT, weight);
        }
        // 心率
        Integer heartRete = drCaseParams.getHeartRete();
        if (heartRete != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_HEARTRETE, heartRete);
        }
        // 收缩压
        Integer systolic = drCaseParams.getSystolic();
        if (systolic != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_SYSTOLIC, systolic);
        }
        // 舒张压
        Integer diastole = drCaseParams.getDiastole();
        if (diastole != null) {
            LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_DIASTOLE, diastole);
        }
        // 更多检查
        String moreExamin = drCaseParams.getMoreExamin();
        if (StringUtils.isNotBlank(moreExamin)) {
            moreExamin = NameUtils.handleUtf8mb4(moreExamin.trim(), "");
            LimitValueConfig.validationString(LimitValueConfig.LIMIT_DISEASE_MOREEXAMINE, moreExamin);
            drCaseParams.setMoreExamin(moreExamin);
        } else {
            drCaseParams.setMoreExamin(null);
        }
        //验证模板
        if (Objects.equals(drCaseParams.getTemplateType(), MedicalRecordDoctor.TEMPLATE_TYPE_HEPATOPATHY)) {
            // alt
            Integer alt = drCaseParams.getAlt();
            if (alt != null) {
                LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_ALT, alt);
            }
            // ast
            Integer ast = drCaseParams.getAst();
            if (ast != null) {
                LimitValueConfig.validationNumber(LimitValueConfig.LIMIT_DISEASE_AST, ast);
            }
            // hbvDna
            String hbvDna = drCaseParams.getHbvDna();
            if (StringUtils.isNotBlank(hbvDna)) {
                hbvDna = NameUtils.handleUtf8mb4(hbvDna.trim(), "");
                LimitValueConfig.validationString(LimitValueConfig.LIMIT_DISEASE_HBV_DNA, hbvDna);
                drCaseParams.setHbvDna(hbvDna);
            } else {
                drCaseParams.setHbvDna(null);
            }
            drCaseParams.setExtBizId(null);
        } else if (Objects.equals(drCaseParams.getTemplateType(), MedicalRecordDoctor.TEMPLATE_TYPE_COMMON)) {
            drCaseParams.setAst(null);
            drCaseParams.setAlt(null);
            drCaseParams.setHbvDna(null);
            drCaseParams.setExtBizId(null);
        } else if (Objects.equals(drCaseParams.getTemplateType(), MedicalRecordDoctor.TEMPLATE_TYPE_SCALE)) {
            drCaseParams.setAst(null);
            drCaseParams.setAlt(null);
            drCaseParams.setHbvDna(null);
            if (drCaseParams.getTemplateId() == null) {
                LOGGER.warn("模板类型为量表类型，模板id必传");
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        } else {
            LOGGER.warn("模板类型错误,template:{}", drCaseParams.getTemplateType());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        //模板id和模板类型作验证
        if (drCaseParams.getTemplateId() != null) {
            EmrRecordTemplate template = this.emrRecordTemplateRepository.get(drCaseParams.getTemplateId());
            if (template == null) {
                LOGGER.info("查询模板对象为空,templateId:{}", drCaseParams.getTemplateId());
                throw new BusinessException(ExceptionCodes.EMR_RECORD_TEMPLATE_NO_EXIST);
            }
            if (template.getType().intValue() != drCaseParams.getTemplateType().intValue()) {
                LOGGER.info("模板id和模板类型不匹配");
                throw new BusinessException(ExceptionCodes.TEMPLATE_ID_TYPE_NOT_MATCH);
            }


        }
        // 医嘱小结
        String doctorOrder = drCaseParams.getDoctorOrder();
        if (StringUtils.isNotBlank(doctorOrder)) {
            doctorOrder = NameUtils.handleUtf8mb4(doctorOrder.trim(), "");
            LimitValueConfig.validationString(LimitValueConfig.LIMIT_DISEASE_DOCTORORDER, doctorOrder);
            drCaseParams.setDoctorOrder(doctorOrder);
        } else {
            drCaseParams.setDoctorOrder(null);
        }
        if (drCaseParams.getRevisitFalg() == MedicalRecordDoctor.REVISITFALG_YES) {
            String revisitDateUnit = drCaseParams.getRevisitDateUnit();
            if (drCaseParams.getRevisitNumber() == null || revisitDateUnit == null) {
                LOGGER.warn("复诊天数或单位为空,revisitNumber:{},revisitDateUnit:{}", drCaseParams.getRevisitNumber(), revisitDateUnit);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            if (!MedicalRecordDoctor.DATE_UNTI_WEKK.equals(revisitDateUnit)
                    && !MedicalRecordDoctor.DATE_UNTI_DAY.equals(revisitDateUnit)
                    && !MedicalRecordDoctor.DATE_UNTI_MONTH.equals(revisitDateUnit)) {
                LOGGER.warn("复诊单位不符合规范,revisitDateUnit:{}", revisitDateUnit);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }
    }

    /**
     * 版本号 < 2.3.1  返回true  否则返回false
     * @return
     */
    private boolean checkVersion() {
        /**
         * _v  版本号  和2.3.1比较
         */
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");

        if (VersionUtil.compareVersion("2.3.1", version) == 1) {
            return true;
        }
        return false;
    }

    @Override
    public void repairMedicalRecord(String id) {
//        Query query = Query.query(Criteria.where("_id").is("5efad8c2945a36fb6f97279d"));
//        Criteria criteria = Criteria.where("ucPatientId").exists(true)
        Criteria criteria = Criteria.where("ucPatientId").ne(null)
                .and("caseType").is(4)
                .and("recordDoctor.imgList").ne(new ArrayList<>());
        if (StringUtils.isNotEmpty(id)) {
            //用于线上环境测试
            criteria.and("_id").is(id);
        }
        Query query = Query.query(criteria);

        int page = 0;
        final int size = 100;
        Sort sort = Sort.by("_id");
        long total = medicalRecordRepository.count(query);
        LOGGER.info("repairMedicalRecord一共需要处理的数据：{}条，分{}次处理", total, total%size == 0 ? total/size: total/size + 1);
        long begin = System.currentTimeMillis();
        for (;;){
            long beginIn = System.currentTimeMillis();
            Pageable pageable = PageRequest.of(page, size, sort);
            query.with(pageable);
            List<MedicalRecord> medicalRecords = medicalRecordRepository.find(query);
            if (CollectionUtils.isEmpty(medicalRecords)) {
                break;
            }
            int tobeHandleSize = medicalRecords.size();
            LOGGER.info("repairMedicalRecord开始第{}次处理,本次处理{}条", page + 1, tobeHandleSize);

            for (MedicalRecord medicalRecord : medicalRecords) {
                MedicalRecordDoctor doctor = medicalRecord.getRecordDoctor();
                String medicalRecordId = medicalRecord.getId();
                LOGGER.info("repairMedicalRecord mongoId:{}",medicalRecordId);
                Long ucPatientId = medicalRecord.getUcPatientId();
                //处理标志
                medicalRecord.setDataFlag(1);
                if (doctor == null ) {
                    LOGGER.info("repairMedicalRecord第{}次处理，医生信息为null，不再处理，_id={}", page + 1, medicalRecordId);
                    continue;
                }
                if (ucPatientId == null ) {
                    LOGGER.info("repairMedicalRecord第{}次处理，ucPatientId为null，不再处理，_id={}", page + 1, medicalRecordId);
                    continue;
                }
                List<ImgFile> imgList = doctor.getImgList();
                if (CollectionUtils.isEmpty(imgList)) {
                    LOGGER.info("repairMedicalRecord第{}次处理，imgList为null，不再处理，_id={}", page + 1, medicalRecordId);
                    continue;
                }
                for (ImgFile imgFile : imgList) {
                    String oldFilePath = imgFile.getUrl();
                    if (!oldFilePath.startsWith("/doctor") && !oldFilePath.startsWith("/user")) {
                        //已经是新路径不再处理
                        LOGGER.info("repairMedicalRecord第{}次处理，非法路径，不是以/doctor开头且不是/user开头，不再处理，_id={}，path={}", page + 1, medicalRecordId, oldFilePath);
                        continue;
                    }
                    if (oldFilePath.startsWith("/user")) {
                        //已经是新路径不再处理
                        LOGGER.info("repairMedicalRecord第{}次处理，已经是新路径，不再处理，_id={}，path={}", page + 1, medicalRecordId, oldFilePath);
                        continue;
                    }

                    if (StringUtils.isNotEmpty(oldFilePath)) {
                        String absolutePath = "/ehp/emr" + oldFilePath;
                        try {
                            File file = new File(absolutePath);
                            String filename = FileNameUtils.getFileNameFormUrlStr(oldFilePath);
                            //上传七牛云路径
                            String newFilePathUppload = String.format(FileUrlRoleConstants.DOCTOR_PATIENT_ONLINE_EMR_NEW, ucPatientId, filename);
                            if (!storageClient.exists(newFilePathUppload)) {
                                storageClient.upload(newFilePathUppload, file);
                                LOGGER.info("repairMedicalRecord第{}次处理，上传七牛云成功，_id={}，upLoadPath={}", page + 1, medicalRecordId, newFilePathUppload);
                            }
                            // 入库路径
                            String newFilePathSave = "/" + newFilePathUppload;
                            imgFile.setUrl(newFilePathSave);
                            medicalRecordRepository.update(medicalRecord);
                        } catch (Exception e) {
                            LOGGER.info("repairMedicalRecord第{}次处理时异常，_id={}，absolutePath={}", page + 1, medicalRecordId, absolutePath, e);
                        }
                    }
                }
                medicalRecordRepository.update(medicalRecord);
            }

            LOGGER.info("repairMedicalRecord第{}次处理完成,本次处理{}条，耗时：{}ms", page + 1, tobeHandleSize,(System.currentTimeMillis() - beginIn) );
            page++;
        }
        LOGGER.info("repairMedicalRecord处理完成，共{}条，总耗时:{} ms", total, (System.currentTimeMillis() - begin));
    }


    private ExecutorService pool = null;
    @Override
    public void repairMedicalRecord2(String id,int threadPoolSize,int limit,int flag) {
        String redisKey = "repairChatRecordFileUrl2";
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1");
        redisTemplate.expire(redisKey, 40, TimeUnit.HOURS);
        if (absent == null || !absent) {
            return ;
        }
        synchronized (this.getClass()){
            if(pool == null){
                pool =   new ThreadPoolExecutor(threadPoolSize, threadPoolSize,
                        0L, TimeUnit.MILLISECONDS,
                        new ArrayBlockingQueue<>(100),new ThreadPoolExecutor.CallerRunsPolicy());
            }
        }
        Criteria criteria = Criteria.where("ucPatientId").ne(null)
                .and("caseType").is(4)
                .and("dataFlag").exists(false)
                .and("recordDoctor.imgList").ne(new ArrayList<>());
        if (StringUtils.isNotEmpty(id)) {
            //用于线上环境测试
            criteria.and("_id").is(id);
        }
        Query query = Query.query(criteria);
        query.limit(limit);
        int page = 0;
        final int size = 1000;
        long total = medicalRecordRepository.count(query);
        LOGGER.info("repairMedicalRecord一共需要处理的数据：{}条，分{}次处理", total, total%size == 0 ? total/size: total/size + 1);
        long begin = System.currentTimeMillis();
        AtomicInteger counter  = new AtomicInteger();
        long beginIn = System.currentTimeMillis();
        List<MedicalRecord> medicalRecords = medicalRecordRepository.find(query);
        if(0==flag){
            return;
        }

        if (CollectionUtils.isEmpty(medicalRecords)) {
            //LOGGER.info("repairMedicalRecord处理完成，共{}条，总耗时:{} ms", total, (System.currentTimeMillis() - begin));
            return;
        }
        int tobeHandleSize = medicalRecords.size();
        LOGGER.info("repairMedicalRecord2 开始第{}次处理,本次处理{}条", page + 1, tobeHandleSize);

        for (MedicalRecord medicalRecord : medicalRecords) {

            int tempPage = page;

            pool.submit(()->{

                try {
                    processFile(tempPage, medicalRecord);
                } catch (Exception e) {
                    LOGGER.info("repairMedicalRecord处理时processFile异常，medicalRecord={}", medicalRecord, e);
                }
                counter.incrementAndGet();
                LOGGER.info("repairMedicalRecord开始第{}次处理,本次处理{}条", counter.get());
            });

        }
        LOGGER.info("repairMedicalRecord第{}次处理完成,本次处理{}条，耗时：{}ms", page + 1, tobeHandleSize,(System.currentTimeMillis() - beginIn) );
        page++;
        LOGGER.info("repairMedicalRecord处理完成，共{}条，总耗时:{} ms", total, (System.currentTimeMillis() - begin));
        Boolean deleteFlag = redisTemplate.delete(redisKey);
        LOGGER.info("repairChatRecordFileUrl2删除key结果：{}", deleteFlag);
    }

    private void processFile(int page, MedicalRecord medicalRecord) {
        MedicalRecordDoctor doctor = medicalRecord.getRecordDoctor();
        String medicalRecordId = medicalRecord.getId();
        LOGGER.info("repairMedicalRecord mongoId:{}",medicalRecordId);
        Long ucPatientId = medicalRecord.getUcPatientId();
        //处理标志
        medicalRecord.setDataFlag(1);

        if (doctor == null ) {
            LOGGER.info("repairMedicalRecord第{}次处理，医生信息为null，不再处理，_id={}", page + 1, medicalRecordId);
            return;
        }
        if (ucPatientId == null ) {
            LOGGER.info("repairMedicalRecord第{}次处理，ucPatientId为null，不再处理，_id={}", page + 1, medicalRecordId);
            return;
        }
        List<ImgFile> imgList = doctor.getImgList();
        if (CollectionUtils.isEmpty(imgList)) {
            LOGGER.info("repairMedicalRecord第{}次处理，imgList为null，不再处理，_id={}", page + 1, medicalRecordId);
            return;
        }
        for (ImgFile imgFile : imgList) {
            String oldFilePath = imgFile.getUrl();
            if (!oldFilePath.startsWith("/doctor") && !oldFilePath.startsWith("/user")) {
                //已经是新路径不再处理
                LOGGER.info("repairMedicalRecord第{}次处理，非法路径，不是以/doctor开头且不是/user开头，不再处理，_id={}，path={}", page + 1, medicalRecordId, oldFilePath);
                continue;
            }
            if (oldFilePath.startsWith("/user")) {
                //已经是新路径不再处理
                LOGGER.info("repairMedicalRecord第{}次处理，已经是新路径，不再处理，_id={}，path={}", page + 1, medicalRecordId, oldFilePath);
                continue;
            }

            if (StringUtils.isNotEmpty(oldFilePath)) {
                String absolutePath = "/ehp/emr" + oldFilePath;
                File file = new File(absolutePath);
                String filename = FileNameUtils.getFileNameFormUrlStr(oldFilePath);
                //上传七牛云路径
                String newFilePathUppload = String.format(FileUrlRoleConstants.DOCTOR_PATIENT_ONLINE_EMR_NEW, ucPatientId, filename);

                String newFilePathSave = "/" + newFilePathUppload;
                FileUtil.copy(absolutePath, "/ehp" + newFilePathSave, false);
                imgFile.setUrl(newFilePathSave);
            }
        }
        medicalRecordRepository.update(medicalRecord);
    }

    @Override
    public String getConsultIdByDoctorIdAndPatientId(Long doctorId, Long patientId) throws BusinessException{
        if(null == doctorId || null == patientId){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        LOGGER.info("调用用户中心获取id 入参 patientId：{}， doctorId:{}", patientId, doctorId);
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build());
        Long ucDoctorId = ucUserIdVOResult.getData().getUcDoctorId();
        Long ucPatientId = ucUserIdVOResult.getData().getUcPatientId();
        LOGGER.info("调用用户中心获取id 返回 ucPatientId：{}， ucDoctorId:{}", ucPatientId, ucDoctorId);
        String existKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        String consultId = "";
        if (!RedisUtil.keyOps().existsKey(existKey)) {
            throw new BusinessException(ExceptionCodes.NEED_APPLY_SESSION);
        }else {
            Integer consultStatus = Integer.valueOf(RedisUtil.hashOps().hget(existKey, ConsultConstant.CONSULT_STATUS_KEY));
            consultId = RedisUtil.hashOps().hget(existKey, ConsultConstant.CONSULT_ID_KEY);
            if(Objects.equals(consultStatus,ConsultConstant.CONSULT_STATUS_KEY)){
                throw new BusinessException(ExceptionCodes.WAIT_DOCTOR_ACCEPT);
            }
            if(!Objects.equals(consultStatus,1)){
                throw new BusinessException(ExceptionCodes.WAIT_PATIENT_PAY_SESSION);
            }
        }
        return consultId;
    }

    @Override
    public void repairMedicalRecordAgency(String id, int limit) {
        String redisKey = "repairMedicalRecordAgency";
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1");
        redisTemplate.expire(redisKey, 2, TimeUnit.HOURS);
        if (absent == null || !absent) {
            return;
        }
        Criteria criteria = Criteria.where("ucPatientId").ne(null).and("caseType").is(4).and("agencyId").is(null);
        if (StringUtils.isNotEmpty(id)) {
            //用于线上环境测试
            criteria.and("_id").is(id);
        }
        Query query = Query.query(criteria);
        query.limit(limit);
        long total = medicalRecordRepository.count(query);
        LOGGER.info("repairMedicalRecordAgency共需要处理{}条数据，分{}次处理", total, total % limit == 0 ? total / limit : total / limit + 1);

        int times = 0;
        int haveRepairCount = 0;
        long begin = System.currentTimeMillis();
        for (;;){
            long thisBegin = System.currentTimeMillis();
            if (!redisTemplate.hasKey(redisKey)) {
                break;
            }
            List<MedicalRecord> medicalRecords = medicalRecordRepository.find(query);
            if (CollUtil.isEmpty(medicalRecords)) {
                break;
            }
            Map<Long, Integer> patientAgencyIdMap = getPatientAgencyIdMap(medicalRecords);

            for (MedicalRecord medicalRecord : medicalRecords) {
                Long patientId = medicalRecord.getPatientId();
                medicalRecord.setAgencyId(patientAgencyIdMap.getOrDefault(patientId, 2));
                medicalRecordRepository.update(medicalRecord);
            }
            haveRepairCount += medicalRecords.size();
            times++;

            LOGGER.info("repairMedicalRecordAgency第{}次处理完成，本次处理{}条，累计处理{}条，还剩{}条，本次耗时{}s，累计耗时{}s", times, medicalRecords.size(), haveRepairCount, total - haveRepairCount, (System.currentTimeMillis() - thisBegin)/1000, (System.currentTimeMillis() - begin)/1000 );
        }

        LOGGER.info("repairMedicalRecordAgency处理完成，共{}条，总耗时{}s", total, (System.currentTimeMillis() - begin) / 1000);
        redisTemplate.delete(redisKey);
    }

    @Override
    public List<MedicalRecordResponse> getMedicalRecordListByCondition(MedicalRecordListRequest listRequest) {
        Query query = Query.query(Criteria.where("doctorId").is(listRequest.getDoctorId())
                .and("patientId").is(listRequest.getPatientId())
                .and("createAt").gte(listRequest.getCreateStartTime())
                .and("createAt").lte(listRequest.getCreateEndTime()));
        List<MedicalRecord> medicalRecords = medicalRecordRepository.find(query);
        return BeanUtil.copyToList(medicalRecords, MedicalRecordResponse.class);
    }

    private Map<Long, Integer> getPatientAgencyIdMap(List<MedicalRecord> medicalRecords) {
        Set<Long> patientIdSet = medicalRecords.stream()
                .filter(medicalRecord -> medicalRecord.getPatientId() != null && medicalRecord.getPatientId() > 0)
                .map(MedicalRecord::getPatientId).collect(Collectors.toSet());
        Result<List<PatientVO>> listResult = patientFacade.selectByPatientIds(new ArrayList<>(patientIdSet));
        List<PatientVO> patientVOS = Optional.ofNullable(listResult).map(Result::getData).orElse(new ArrayList<>());
        return patientVOS.stream().collect(Collectors.toMap(PatientVO::getId, PatientVO::getAgencyId));
    }
}
