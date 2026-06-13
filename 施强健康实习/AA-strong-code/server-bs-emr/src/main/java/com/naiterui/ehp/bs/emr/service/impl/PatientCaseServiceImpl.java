package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.RequireFeeRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO.AgeUnitEunm;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.PatientDoctorBO;
import com.naiterui.ehp.bp.bo.emr.ScreenPatientBO;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.patient.FamilyBO;
import com.naiterui.ehp.bp.bo.patient.FamilyBO.GenderEnum;
import com.naiterui.ehp.bp.bo.patient.PersonalDoctorBO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.PatientInfoAndDiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bs.emr.controller.usercenter.util.PatientUtil;
import com.naiterui.ehp.bs.emr.dao.mongo.DrRecordDao;
import com.naiterui.ehp.bs.emr.dao.mongo.PatientDiseaseDao;
import com.naiterui.ehp.bs.emr.dto.request.SimpleIdRequest;
import com.naiterui.ehp.bs.emr.entity.mongo.*;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.handler.PatientProfileHandler;
import com.naiterui.ehp.bs.emr.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.remote.IRemoter;
import com.naiterui.ehp.bs.emr.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.emr.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.emr.repository.mongo.MedicalRecordRepository;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientDiseaseRepository;
import com.naiterui.ehp.bs.emr.repository.mongo.PatientMedicalRecordRepository;
import com.naiterui.ehp.bs.emr.service.ILogService;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import com.naiterui.ehp.bs.emr.utils.Constants;
import com.naiterui.ehp.bs.emr.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.emr.utils.LimitValueConfig;
import com.naiterui.ehp.bs.emr.utils.PatientProfileUtil;
import com.naiterui.ehp.bs.emr.utils.enums.ERelation;
import com.naiterui.ehp.bs.emr.vo.*;
import com.naiterui.ehp.bs.emr.vo.patient.*;
import com.naiterui.ehp.bs.emr.vo.scale.DoctorScaleVO;
import com.naiterui.ehp.bs.emr.vo.scale.PatientScaleVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * 病例业务逻辑实现层
 *
 * @since 2.18
 */

@Slf4j
@Service
public class PatientCaseServiceImpl extends AbstractMedicalRecordServiceImpl implements IPatientCaseService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PatientCaseServiceImpl.class);

    /**
     * 中医处方
     */
    private static final Integer CHINESE_MEDICINE_PRESCRIPTION = 2;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    @Autowired
    private PatientMedicalRecordRepository patientMedicalRecordRepository;
    @Autowired
    private PatientDiseaseRepository patientDiseaseRepository;

    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IRecommendFeignClient recommendFeignClient;

    @Autowired
    private DrRecordDao drRecordDao;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Autowired
    private IPatientFeignClient patientFeignClient;

    @Autowired
    private UserInfoImpl userInfoImpl;

    @Autowired
    private PatientDiseaseDao patientDiseaseDao;

    @Autowired
    private ILogService logService;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private PatientProfileHandler patientProfileHandler;

    @Autowired
    RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DoctorFacadePlus doctorFacadePlus;
    @Value("${emr.img.url}")
    private String filePrefix;

    @Value("#{'${use.require-fee-config.doctor-ids:}'.split(',')}")
    private Set<Long> useRequireFeeConfigDoctorIds;

    @Override
    public DocumentInitVO initDocument(Long patientId, Long familyId) throws BusinessException {
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByPatientIdAndFamilyIdAndStatus(patientId, familyId,
                Constants.CASE_STATUS_DRAFT);
        DocumentInitVO documentInitVO = new DocumentInitVO();
        DocumentVO documentVO = this.convertCaseToDocumentInitVO(patientMedicalRecord);
        String amcSeqNum;
        if (documentVO != null && StringUtils.isNotEmpty(documentVO.getAmcSeqNum())) {
            amcSeqNum = documentVO.getAmcSeqNum();
        } else {
            amcSeqNum = patientId + "" + System.currentTimeMillis();
        }
        documentInitVO.setAmcSeqNum(amcSeqNum);

        // 获取家庭成员信息判断是否孕期
//        FamilyBO familyBo = this.remoter.getFamilyByID(familyId);
        FamilyBO familyBo = patientFeignClient.detail(familyId);
        if (familyBo == null || familyBo.getId() == null) {
            LOGGER.warn("错误的成员id，familyId: {}", familyId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        boolean showPregnancy = this.checkPregnancy(familyBo);
        FamilyVO familyVo = new FamilyVO();
        BeanUtils.copyProperties(familyBo, familyVo);
        documentInitVO.setShowPregnancy(showPregnancy);
        documentInitVO.setDocumentVO(documentVO);
        documentInitVO.setFamilyVO(familyVo);
        return documentInitVO;
    }

    /**
     * 校验是否是孕期
     * PatientCaseServiceImpl.checkPregnancy()
     *
     * @param family
     *
     * @return
     *
     * @Date 2018年5月30日
     * @since 2.18
     */
    private boolean checkPregnancy(FamilyBO family) {
        // 20-45岁含，女性，默认显示孕期和哺乳期
        if (GenderEnum.val(family.getGender()) == GenderEnum.GENDER_FEMALE) {
            Integer age = family.getAge();
            String ageUnit = family.getAgeUnit();
            LimitConfigVO limitVO = LimitValueConfig.getLimitConfig(LimitValueConfig.LIMIT_PREGNANCY_AGE);
            return AgeUnitEunm.val(ageUnit) == AgeUnitEunm.YEAR && age >= limitVO.getMin() && age <= limitVO.getMax();
        }
        return false;
    }

    /**
     * 转换病例mongo实例为基本病情VO
     * PatientCaseServiceImpl.convertCaseToDocumentInitVO()
     *
     * @param patientMedicalRecord
     *
     * @return
     *
     * @Date 2018年5月30日
     * @since 2.18
     */
    private DocumentVO convertCaseToDocumentInitVO(PatientMedicalRecord patientMedicalRecord) {
        if (patientMedicalRecord == null) {
            return null;
        }
        DocumentVO documentVO = new DocumentVO();
        BeanUtils.copyProperties(patientMedicalRecord, documentVO);
        MedicalRecordPatient medicalRecordPatient = patientMedicalRecord.getMedicalRecordPatient();
        if (medicalRecordPatient.getMedicAllergys() != null) {
            MSelectOrOthersVO medicAllergys = new MSelectOrOthersVO();
            BeanUtils.copyProperties(medicalRecordPatient.getMedicAllergys(), medicAllergys);
            documentVO.setMedicAllergys(medicAllergys);
        }
        if (medicalRecordPatient.getPastDiseases() != null) {
            MSelectOrOthersVO pastDiseases = new MSelectOrOthersVO();
            BeanUtils.copyProperties(medicalRecordPatient.getPastDiseases(), pastDiseases);
            documentVO.setPastDiseases(pastDiseases);
        }
        if (medicalRecordPatient.getHereditaryDiseases() != null) {
            MSelectOrOthersVO hereditaryDiseases = new MSelectOrOthersVO();
            BeanUtils.copyProperties(medicalRecordPatient.getHereditaryDiseases(), hereditaryDiseases);
            documentVO.setHereditaryDiseases(hereditaryDiseases);
        }

        if (medicalRecordPatient.getSmoke() != null) {
            MSmokeVO smoke = new MSmokeVO();
            BeanUtils.copyProperties(medicalRecordPatient.getSmoke(), smoke);
            documentVO.setSmoke(smoke);
        }

        if (medicalRecordPatient.getDrink() != null) {
            MDrinkVO drink = new MDrinkVO();
            BeanUtils.copyProperties(medicalRecordPatient.getDrink(), drink);
            MSelectOrOthers wines = medicalRecordPatient.getDrink().getWines();
            if (wines != null) {
                MSelectOrOthersVO winesVO = new MSelectOrOthersVO();
                BeanUtils.copyProperties(wines, winesVO);
                drink.setWines(winesVO);
            }
            documentVO.setDrink(drink);
        }
        documentVO.setCaseId(patientMedicalRecord.getId());
        return documentVO;
    }

    @Override
    public DocumentResultVO saveDocument(Long patientId, Long familyId, DocumentVO documentVO) throws BusinessException {
        // 校验参数
        documentVO.validation();
        // 获取家庭成员信息判断是否孕期
//        FamilyBO family = this.remoter.getFamilyByID(familyId);
        FamilyBO family = patientFeignClient.detail(familyId);
        if (family == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        boolean showPregnancy = this.checkPregnancy(family);
        // 孕期则孕期项必填
        if (showPregnancy) {
            if (documentVO.getPregnancy() == null) {
                LOGGER.warn("孕期哺乳期未输入，patientId：{}, familyId: {}", patientId, familyId);
                throw new BusinessException(ExceptionCodes.PREGNANCY_EMPTY); // 孕期哺乳期未输入提示文案
            }
        }

        // 新增或修改草稿
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByPatientIdAndFamilyIdAndStatus(patientId, familyId,
                Constants.CASE_STATUS_DRAFT);
        if (patientMedicalRecord == null) {// 新增草稿
            patientMedicalRecord = this.convertDocument2Case(documentVO, family, patientId, null);
            this.patientMedicalRecordRepository.save(patientMedicalRecord);
        } else {// 更新草稿
            this.convertDocument2Case(documentVO, family, patientId, patientMedicalRecord);
            this.patientMedicalRecordRepository.update(patientMedicalRecord);
        }

        DocumentResultVO resultVO = new DocumentResultVO();
        // 获取关注医生信息
        Long doctorId = documentVO.getDoctorId();
        if (doctorId != null) {
            resultVO.setDoctorCount(1);
            resultVO.setDoctorId(doctorId);
        } else {
//            List<PersonalDoctorBO> doctorList = this.remoter.getPersonalDoctorList(patientId);
            List<PersonalDoctorBO> doctorList = patientFeignClient.count(patientId);
            int count = doctorList.size();
            resultVO.setDoctorCount(count);
            if (count == 1) {
                resultVO.setDoctorId(doctorList.get(0).getDoctorId());
            }
        }

        resultVO.setCaseId(patientMedicalRecord.getId());
        return resultVO;
    }

    /**
     * 将基本病情VO转化为病例mongo实例
     * PatientCaseServiceImpl.convertDocument2Case()
     *
     * @param paramVO
     * @param family
     * @param patientId
     *
     * @return
     *
     * @Date 2018年5月31日
     * @since 2.18
     */
    private PatientMedicalRecord convertDocument2Case(DocumentVO paramVO, FamilyBO family, Long patientId,
                                                      PatientMedicalRecord patientMedicalRecord) {
        boolean amcModifyFlag = false;
        Date date = new Date();
        if (patientMedicalRecord == null) {
            amcModifyFlag = true;
            patientMedicalRecord = new PatientMedicalRecord();
            BeanUtils.copyProperties(family, patientMedicalRecord, "id");
            patientMedicalRecord.setPatientId(patientId);
            patientMedicalRecord.setFamilyId(family.getId());
            patientMedicalRecord.setMedicalRecordPatient(new MedicalRecordPatient());
            patientMedicalRecord.setCreateAt(date);
            patientMedicalRecord.setCreateBy("patient:" + patientId);
        } else {
            patientMedicalRecord.setChangeAt(date);
            patientMedicalRecord.setChangeBy("patient:" + patientId);
        }
        BeanUtils.copyProperties(paramVO, patientMedicalRecord);
        MedicalRecordPatient medicalRecordPatient = patientMedicalRecord.getMedicalRecordPatient();
        //复制身高，体重、病情描述
        BeanUtils.copyProperties(paramVO, medicalRecordPatient);
        List<MFamilyDisease> mFamilyDiseases = Optional.ofNullable(paramVO.getFamilyDiseases()).orElse(Lists.newArrayList())
                                                       .stream()
                                                       .map(mfdvo -> {
                                                           MFamilyDisease mFamilyDisease = new MFamilyDisease();
                                                           mFamilyDisease.setMember(mfdvo.getMember());
                                                           MSelectOrOthers mSelectOrOthers = new MSelectOrOthers();
                                                           BeanUtils.copyProperties(Optional.ofNullable(mfdvo.getDisease())
                                                                                            .orElse(new MSelectOrOthersVO()), mSelectOrOthers);
                                                           mFamilyDisease.setDisease(mSelectOrOthers);
                                                           return mFamilyDisease;
                                                       }).collect(Collectors.toList());
        medicalRecordPatient.setFamilyDiseases(mFamilyDiseases);

        BeanUtils.copyProperties(paramVO, medicalRecordPatient);
        if (paramVO.getMedicAllergys() != null) {
            MSelectOrOthers medicAllergys = new MSelectOrOthers();
            BeanUtils.copyProperties(paramVO.getMedicAllergys(), medicAllergys);
            medicalRecordPatient.setMedicAllergys(medicAllergys);
        }
        if (paramVO.getPastDiseases() != null) {
            MSelectOrOthers pastDiseases = new MSelectOrOthers();
            BeanUtils.copyProperties(paramVO.getPastDiseases(), pastDiseases);
            medicalRecordPatient.setPastDiseases(pastDiseases);
        }
        if (paramVO.getHereditaryDiseases() != null) {
            MSelectOrOthers hereditaryDiseases = new MSelectOrOthers();
            BeanUtils.copyProperties(paramVO.getHereditaryDiseases(), hereditaryDiseases);
            medicalRecordPatient.setHereditaryDiseases(hereditaryDiseases);
        }

        if (paramVO.getSmoke() != null) {
            MSmoke smoke = new MSmoke();
            BeanUtils.copyProperties(paramVO.getSmoke(), smoke);
            medicalRecordPatient.setSmoke(smoke);
        }

        if (paramVO.getDrink() != null) {
            MDrink drink = new MDrink();
            BeanUtils.copyProperties(paramVO.getDrink(), drink);
            MSelectOrOthersVO winesVO = paramVO.getDrink().getWines();
            if (winesVO != null) {
                MSelectOrOthers wines = new MSelectOrOthers();
                BeanUtils.copyProperties(winesVO, wines);
                drink.setWines(wines);
            }
            medicalRecordPatient.setDrink(drink);
        }
        if (paramVO.getDoctorId() != null) {
            patientMedicalRecord.setSource(Constants.CASE_SOURCE_ASK);
        } else {
            patientMedicalRecord.setSource(Constants.CASE_SOURCE_SELF);
        }
        patientMedicalRecord.setStatus(Constants.CASE_STATUS_DRAFT);
        return patientMedicalRecord;
    }

    @Override
    public CaseFileResultVO saveCaseFile(Long patientId, Long familyId, CaseFileVO caseFileVO) throws BusinessException {
        caseFileVO.validCaseParam();
        String caseId = caseFileVO.getCaseId();
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByIdAndPatientId(caseId, patientId);
        Assert.notNull(patientMedicalRecord, String.format("患者病历为null id：%s", caseId));
        this.convertCaseFileVO2Case(caseFileVO, patientMedicalRecord);

        // 校验绑定医生,如果有绑定医生，直接向IM发送通知
        Long doctorId = patientMedicalRecord.getDoctorId();
        boolean sendflag = false;
        boolean needpay = false;
        if (doctorId != null) {
            sendflag = true;
        } else {
//            List<PersonalDoctorBO> doctorList = this.remoter.getPersonalDoctorList(patientId);
            List<PersonalDoctorBO> doctorList = patientFeignClient.count(patientId);
            int count = doctorList.size();
            if (count == 1) {
                sendflag = true;
                doctorId = doctorList.get(0).getDoctorId();
                patientMedicalRecord.setDoctorId(doctorId);
            }
        }

        this.patientMedicalRecordRepository.update(patientMedicalRecord);
        if (sendflag) {
            Integer imRet = this.remoter.sendImCase(patientId, doctorId, caseId);
            if (imRet == Constants.IM_RET_NEEDPAY) {
                needpay = true;
            }
        }
        return new CaseFileResultVO(needpay, doctorId);
    }

    /**
     * 将病例VO 转为实体对象
     * PatientCaseServiceImpl.convertCaseFileVO2Case()
     *
     * @param paramVO
     * @param patientMedicalRecord
     *
     * @Date 2018年6月1日
     * @since 2.18
     */
    private void convertCaseFileVO2Case(CaseFileVO paramVO, PatientMedicalRecord patientMedicalRecord) {
        if (paramVO == null || patientMedicalRecord == null) {
            return;
        }
        //复制病历基础信息
        BeanUtils.copyProperties(paramVO, patientMedicalRecord, "id");
        //复制患者自己填写的病历信息
        MedicalRecordPatient medicalRecordPatient = patientMedicalRecord.getMedicalRecordPatient();
        BeanUtils.copyProperties(paramVO, medicalRecordPatient);
        patientMedicalRecord.setStatus(Constants.CASE_STATUS_FINISH);
        patientMedicalRecord.setChangeAt(new Date());
        patientMedicalRecord.setFinishTime(System.currentTimeMillis());
    }

    @Override
    public Integer sendCase(Long patientId, Long doctorId, String caseId) throws BusinessException {
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByIdAndPatientId(caseId, patientId);
        Assert.notNull(patientMedicalRecord, String.format("患者病历为null id：%s", caseId));
        patientMedicalRecord.setDoctorId(doctorId);
        this.patientMedicalRecordRepository.update(patientMedicalRecord);
        return this.remoter.sendImCase(patientId, doctorId, caseId);
    }

    @Override
    public String syncCaseToDoctor(Long patientId, String caseId) {
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByIdAndPatientId(caseId, patientId);
        Assert.notNull(patientMedicalRecord, String.format("患者病历为null id：%s", caseId));
        MedicalRecord medicalRecord = this.convertCaseToMedicalRecord(patientMedicalRecord);
        this.medicalRecordRepository.save(medicalRecord);
        // 同步病例成员信息，已经存在的不用再同步
        Long doctorId = patientMedicalRecord.getDoctorId();
        Integer relation = patientMedicalRecord.getRelation();
        boolean hasContainFamily = this.medicalRecordScreenRepository.existsByDoctorIdAndPatientIdAndRelation(doctorId, patientId, relation);
        if (!hasContainFamily) {
            MedicalRecordScreen recordScreen = new MedicalRecordScreen();
            recordScreen.setDoctorId(doctorId);
            recordScreen.setPatientId(patientId);
            recordScreen.setRelation(relation);
            ERelation eRelation = ERelation.val(relation);
            if (eRelation != null) {
                recordScreen.setRelationName(eRelation.getName());
            }
            recordScreen.setCreateAt(new Date());
            recordScreen.setCreateBy("patient:" + patientId);
            this.medicalRecordScreenRepository.save(recordScreen);
        }
        return medicalRecord.getId();
    }

    /**
     * 转换患者病例为医生病例
     * PatientCaseServiceImpl.convertCaseToMedicalRecord()
     *
     * @param patientMedicalRecord
     *
     * @return
     *
     * @Date 2018年6月1日
     * @since 2.18
     */
    private MedicalRecord convertCaseToMedicalRecord(PatientMedicalRecord patientMedicalRecord) {
        MedicalRecord medicalRecord = new MedicalRecord();
        BeanUtils.copyProperties(patientMedicalRecord, medicalRecord, "id");
        medicalRecord.setHospitalName(patientMedicalRecord.getHospitalName());
        medicalRecord.setDepartment(patientMedicalRecord.getDepartmentName());
        medicalRecord.setCaseType(MedicalRecord.CASETYPE_PATIENTRECORD);
        medicalRecord.setCreateAt(new Date());
        medicalRecord.setCreateBy("patient:" + patientMedicalRecord.getPatientId());

        MedicalRecordFromPatient medicalRecordFromPatient = new MedicalRecordFromPatient();
        MedicalRecordPatient medicalRecordPatient = patientMedicalRecord.getMedicalRecordPatient();
        BeanUtils.copyProperties(medicalRecordPatient, medicalRecordFromPatient);
        medicalRecordFromPatient.setPatientCaseId(patientMedicalRecord.getId());
        medicalRecordFromPatient.setPatientCreateDate(patientMedicalRecord.getCreateAt());
        medicalRecordFromPatient.setFinishTime(patientMedicalRecord.getFinishTime());
        medicalRecord.setRecordPatient(medicalRecordFromPatient);
        return medicalRecord;
    }

    /**
     * 组装医生发送病例信息
     * param patientMedicalRecord
     *
     * @return
     */
    private DoctorMedicalRecordVO assembleCaseInfo(PatientMedicalRecord patientMedicalRecord) {
        DoctorMedicalRecordVO doctorMedicalRecordVO = new DoctorMedicalRecordVO();
        //病历作废状态
        doctorMedicalRecordVO.setMedicalRecordiInvalid(Optional.ofNullable(patientMedicalRecord.getInvalid())
                                                               .orElse(MedicalRecord.INVALID_STATUS_NORMAL));
        //病历作废时间
        doctorMedicalRecordVO.setMedicalRecordiInvalidTime(patientMedicalRecord.getInvalidTime());
        MedicalRecordDoctor medicalRecordDoctor = patientMedicalRecord.getDoctorMedicalRecord();

        BeanUtils.copyProperties(medicalRecordDoctor, doctorMedicalRecordVO);

        MedicalRecordRecom medicalRecordRecom = medicalRecordDoctor.getRecom();
        if (medicalRecordRecom != null) {
            doctorMedicalRecordVO.setRecommendId(medicalRecordRecom.getRecommendId());
            //推荐作废状态
            doctorMedicalRecordVO.setPrescriptionInvalid(medicalRecordRecom.getInvalid());
        }

        // 组装图片地址
        List<ImgFileVO> imgListVo = Optional.ofNullable(medicalRecordDoctor.getImgList())
                                            .orElse(Lists.newArrayList())
                                            .stream()
                                            .map(imgFile -> {
                                                String url = ImageUrlUtil.getMedicalRecordImg(imgFile.getUrl());
                                                return new ImgFileVO(imgFile.getUuid(), url);
                                            }).collect(Collectors.toList());
        doctorMedicalRecordVO.setImgList(imgListVo);
        List<String> diagnosisList = medicalRecordDoctor.getDiagnosisList();
        // 组装诊断信息
        doctorMedicalRecordVO.setDiagnosis(Joiner.on("，").join(Optional.ofNullable(diagnosisList).orElse(Lists.newArrayList())));

        //量表
        MedicalRecordScale medicalRecordDoctorScale = medicalRecordDoctor.getScale();
        if (Objects.nonNull(medicalRecordDoctorScale)) {
            doctorMedicalRecordVO.setDoctorScaleVO(new DoctorScaleVO(medicalRecordDoctorScale.getExtBizId()));
        }
        doctorMedicalRecordVO.setTemplateName(medicalRecordDoctor.getTemplateName());
        return doctorMedicalRecordVO;
    }

    private PatientCaseDetailVO convertCaseToDetailVO(PatientMedicalRecord patientMedicalRecord) {
        PatientCaseDetailVO detailVO = new PatientCaseDetailVO();
        BeanUtils.copyProperties(patientMedicalRecord, detailVO);
        Integer source = patientMedicalRecord.getSource();
        switch (source) {
            case Constants.CASE_SOURCE_ASK:
                //医生邀请填写
                this.handlePatientWrite(detailVO, patientMedicalRecord.getMedicalRecordPatient());
                break;
            case Constants.CASE_SOURCE_SELF:
                //自己添加
                this.handlePatientWrite(detailVO, patientMedicalRecord.getMedicalRecordPatient());
                break;
            case Constants.CASE_SOURCE_DOCTOR:
                // 医生推送
                detailVO.setDoctorMedicalRecord(this.assembleCaseInfo(patientMedicalRecord));
                break;
            case Constants.CASE_SOURCE_SCALE:
                //患者填写量表
                String extBizId = patientMedicalRecord.getRecordScale().getExtBizId();
                detailVO.setPatientScale(new PatientScaleVO(extBizId));
                break;
            default:
                LOGGER.warn("当前病历来源不需要处理 recordId:{} source:{}", patientMedicalRecord.getId(), source);
        }

        if (patientMedicalRecord.getAge() != null) {
            String age = patientMedicalRecord.getAge() + Optional.ofNullable(patientMedicalRecord.getAgeUnit()).orElse("");
            detailVO.setAge(age);
        }
        detailVO.setMember(patientMedicalRecord.getRelation());

        return detailVO;
    }


    private MedicalRecordVO convertPatientCaseToMedicalRecordVO(MedicalRecord medicalRecord) {
        MedicalRecordVO detailVO = MedicalRecordVO.builder().build();
        detailVO.setId(medicalRecord.getId());
        detailVO.setName(medicalRecord.getName());
        detailVO.setGender(medicalRecord.getGender());
        detailVO.setCreateAt(medicalRecord.getCreateAt());
        detailVO.setUcPatientId(medicalRecord.getUcPatientId());
        detailVO.setDepartment(medicalRecord.getDepartment());
        detailVO.setDoctorName(medicalRecord.getDoctorName());

        MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
        DoctorMedicalRecordVO doctorMedicalRecordVO = new DoctorMedicalRecordVO();
        if (recordDoctor != null){
            BeanUtils.copyProperties(recordDoctor,doctorMedicalRecordVO);
        }

        //图片处理
        List<ImgFile> imgList = recordDoctor.getImgList();
        if (!CollectionUtils.isEmpty(imgList)){
            imgList.forEach(imgFile -> {
                imgFile.setUrl(ImageUrlUtil.getMedicalRecordImg(imgFile.getUrl()));
            });
        }
        //诊断赋值
        List<String> diagnosisList = recordDoctor.getDiagnosisList();
        detailVO.setDiagnosisInfoList(recordDoctor.getDiagnosisInfoList());

        if (!CollectionUtils.isEmpty(diagnosisList)){
            String dio =  diagnosisList.stream().map(s -> String.valueOf(s)).collect(Collectors.joining(","));
            detailVO.setDiagnosis(dio);
        }

        if (medicalRecord.getAge() != null) {
            String age = medicalRecord.getAge() + Optional.ofNullable(medicalRecord.getAgeUnit()).orElse("");
            detailVO.setAge(age);
        }
        return detailVO;
    }


    private PatientCaseDetailVO convertPatientCaseToDetailVO(MedicalRecord medicalRecord) {
        PatientCaseDetailVO detailVO = new PatientCaseDetailVO();

        detailVO.setId(medicalRecord.getId());
        detailVO.setName(medicalRecord.getName());
        detailVO.setGender(medicalRecord.getGender());
        detailVO.setCreateAt(medicalRecord.getCreateAt());

        MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
        DoctorMedicalRecordVO doctorMedicalRecordVO = new DoctorMedicalRecordVO();
        if (recordDoctor != null){
            BeanUtils.copyProperties(recordDoctor,doctorMedicalRecordVO);
        }
//        detailVO.setDoctorMedicalRecord(doctorMedicalRecordVO);


        //图片处理
        List<ImgFile> imgList = recordDoctor.getImgList();
        if (!CollectionUtils.isEmpty(imgList)){
            imgList.forEach(imgFile -> {
                imgFile.setUrl(ImageUrlUtil.getMedicalRecordImg(imgFile.getUrl()));
            });
        }
        //诊断赋值
        List<String> diagnosisList = recordDoctor.getDiagnosisList();

        if (!CollectionUtils.isEmpty(diagnosisList)){
            String dio =  diagnosisList.stream().map(s -> String.valueOf(s)).collect(Collectors.joining(","));
            detailVO.setDiagnosis(dio);
        }

        // 智能处方优化，返回值增加诊断备注
        List<DiagnosisRecomBO> diagnosisRecomBOList = recordDoctor.getDiagnosisInfoList();
        if (CollectionUtils.isNotEmpty(diagnosisRecomBOList)) {
            List<DiagnosisRecomVO> diagnosisInfoList = Lists.newArrayListWithCapacity(diagnosisRecomBOList.size());

            diagnosisRecomBOList.forEach(diagnosisRecomBO -> {
                DiagnosisRecomVO recomVO = new DiagnosisRecomVO();
                recomVO.setDiagnosisName(diagnosisRecomBO.getDiagnosisName());
                recomVO.setRemark(diagnosisRecomBO.getRemark());
                diagnosisInfoList.add(recomVO);
            });
            detailVO.setDiagnosisInfoList(diagnosisInfoList);
        }


        if (medicalRecord.getAge() != null) {
            String age = medicalRecord.getAge() + Optional.ofNullable(medicalRecord.getAgeUnit()).orElse("");
            detailVO.setAge(age);
        }
        detailVO.setMember(medicalRecord.getRelation());

        return detailVO;
    }

    /**
     * 构建医生邀请填写和患者主动填写病历
     *
     * @param detailVO
     * @param medicalRecordPatient
     */
    private void handlePatientWrite(PatientCaseDetailVO detailVO, MedicalRecordPatient medicalRecordPatient) {
        //就诊时间
        detailVO.setVistingTime(medicalRecordPatient.getVistingTime());
        //TODO 2018/11/21 4:07 PM wangzehao 这里需要使用beanutil
        if (medicalRecordPatient.getMedicAllergys() != null) {
            MSelectOrOthersVO medicAllergys = new MSelectOrOthersVO();
            BeanUtils.copyProperties(medicalRecordPatient.getMedicAllergys(), medicAllergys);
            if (!medicAllergys.isEmpty()) {
                detailVO.setMedicAllergys(medicAllergys);
            }
        }
        if (medicalRecordPatient.getPastDiseases() != null) {
            MSelectOrOthersVO pastDiseases = new MSelectOrOthersVO();
            BeanUtils.copyProperties(medicalRecordPatient.getPastDiseases(), pastDiseases);
            if (!pastDiseases.isEmpty()) {
                detailVO.setPastDiseases(pastDiseases);
            }
        }

        if (medicalRecordPatient.getHereditaryDiseases() != null) {
            MSelectOrOthersVO hereditaryDiseases = new MSelectOrOthersVO();
            BeanUtils.copyProperties(medicalRecordPatient.getHereditaryDiseases(), hereditaryDiseases);
            if (!hereditaryDiseases.isEmpty()) {
                detailVO.setHereditaryDiseases(hereditaryDiseases);
            }
        }

        if (medicalRecordPatient.getSmoke() != null) {
            MSmokeVO smoke = new MSmokeVO();
            BeanUtils.copyProperties(medicalRecordPatient.getSmoke(), smoke);
            if (!smoke.isEmpty()) {
                detailVO.setSmoke(smoke);
            }
        }
        BeanUtils.copyProperties(medicalRecordPatient, detailVO);
        // 处理家族病史，过滤历史数据中的空对象
        List<MFamilyDiseaseVO> familyDiseaseVOList = Optional.ofNullable(medicalRecordPatient.getFamilyDiseases())
                                                             .orElse(Lists.newArrayList())
                                                             .stream()
                                                             .map(disease -> {
                                                                 MFamilyDiseaseVO mFamilyDiseaseVO = new MFamilyDiseaseVO();
                                                                 BeanUtils.copyProperties(disease, mFamilyDiseaseVO);
                                                                 MSelectOrOthers diseaseBean = disease.getDisease();
                                                                 if (diseaseBean != null) {
                                                                     MSelectOrOthersVO diseaseVO = new MSelectOrOthersVO();
                                                                     BeanUtils.copyProperties(diseaseBean, diseaseVO);
                                                                     mFamilyDiseaseVO.setDisease(diseaseVO);
                                                                 }
                                                                 return mFamilyDiseaseVO;
                                                             }).filter(MFamilyDiseaseVO::isNotEmpty).collect(Collectors.toList());

        detailVO.setFamilyDiseases(familyDiseaseVOList);


        if (medicalRecordPatient.getDrink() != null) {
            MDrinkVO drink = new MDrinkVO();
            BeanUtils.copyProperties(medicalRecordPatient.getDrink(), drink);
            MSelectOrOthers wines = medicalRecordPatient.getDrink().getWines();
            if (wines != null) {
                MSelectOrOthersVO winesVO = new MSelectOrOthersVO();
                BeanUtils.copyProperties(wines, winesVO);
                if (!winesVO.isEmpty()) {
                    drink.setWines(winesVO);
                }
            }
            if (!drink.isEmpty()) {
                detailVO.setDrink(drink);
            }
        }
        List<MCaseFileImgVO> adviceList = new ArrayList<>();
        if (medicalRecordPatient.getAdviceList() != null) {
            BeanUtil.copyList(medicalRecordPatient.getAdviceList(), adviceList, MCaseFileImgVO.class);
            this.fillImgDomain(adviceList);
            detailVO.setAdviceList(adviceList);
        }
        if (medicalRecordPatient.getPrescriptionList() != null) {
            List<MCaseFileImgVO> prescriptionList = new ArrayList<>();
            BeanUtil.copyList(medicalRecordPatient.getPrescriptionList(), prescriptionList, MCaseFileImgVO.class);
            this.fillImgDomain(prescriptionList);
            detailVO.setPrescriptionList(prescriptionList);
        }
        if (medicalRecordPatient.getCheckList() != null) {
            List<MCaseFileImgVO> checkList = new ArrayList<>();
            BeanUtil.copyList(medicalRecordPatient.getCheckList(), checkList, MCaseFileImgVO.class);
            this.fillImgDomain(checkList);
            detailVO.setCheckList(checkList);
        }
    }

    /**
     * 病例图片加域名
     * PatientCaseServiceImpl.fillImgDomain()
     *
     * @param imgList
     *
     * @Date 2018年6月5日
     * @since 2.18
     */
    private void fillImgDomain(List<MCaseFileImgVO> imgList) {
        Optional.ofNullable(imgList)
                .orElse(Lists.newArrayList())
                .stream()
                .filter(caseFileImgVO -> StringUtils.isNotEmpty(caseFileImgVO.getImgUrl()))
                .forEachOrdered(caseFileImgVO -> caseFileImgVO.setImgUrl(ImageUrlUtil.getCaseImgDomain(caseFileImgVO.getImgUrl())));
    }

    @Override
    public PatientCaseDetailVO getCaseDetail(Long patientId, String caseId) {
        PatientMedicalRecord patientMedicalRecord = this.patientMedicalRecordRepository.findByIdAndPatientId(caseId, patientId);
        Assert.notNull(patientMedicalRecord, String.format("患者病历为null id：%s", caseId));
        return this.convertCaseToDetailVO(patientMedicalRecord);
    }

    @Override
    public PageVO<PatientCaseDetailVO> getCasePageList(Long patientId, PageParamVO pageParamVO) throws BusinessException {
        Pageable pageable = pageParamVO.getPageable(Sort.by(Sort.Order.desc("finishTime")));
        Page<PatientMedicalRecord> patientMedicalRecords = this.patientMedicalRecordRepository.getCasePageByPatientId(patientId, pageable);
        List<PatientMedicalRecord> patientMedicalRecordList = patientMedicalRecords.getContent();
        //量表ID集合
        Set<String> extBizIds = patientMedicalRecordList.stream()
                                                        .filter(patientMedicalRecord -> patientMedicalRecord.getSource() == Constants.CASE_SOURCE_SCALE)
                                                        .map(PatientMedicalRecord::getRecordScale)
                                                        .map(MedicalRecordScale::getExtBizId)
                                                        .collect(Collectors.toSet());
        List<PatientCaseDetailVO> caseVOList = patientMedicalRecordList.stream()
                                                                       .map(this::convertCaseToDetailVO)
                                                                       .filter(Objects::nonNull)
                                                                       .peek(patientCaseDetailVO -> patientCaseDetailVO.setAmcId(""))
                                                                       .peek(patientCaseDetailVO -> patientCaseDetailVO.setAmcResult(null))
                                                                       //将病例图片放入一个集合中
                                                                       .peek(this::processImgList)
                                                                       //设置患者填写的金数据表单
                                                                       .peek(p -> {
                                                                           PatientScaleVO patientScale = p.getPatientScale();
                                                                           if (patientScale != null) {
                                                                               String extBizId = patientScale.getExtBizId();
                                                                               LOGGER.warn("没有查询到量表信息,只设置量表编号 extBizId：{}", extBizId);
                                                                               p.setPatientScale(new PatientScaleVO(extBizId));
                                                                           }
                                                                       })
                                                                       .collect(Collectors.toList());
        return PageVO.newBuilder()
                     .pageNo(pageParamVO.getNum())
                     .pageSize(pageParamVO.getPage())
                     .totalCount((int) patientMedicalRecords.getTotalElements())
                     .result(caseVOList)
                     .build();
    }

    @Override
    public PageVO<PatientCaseDetailVO> getCasePageListByDoctor(Long patientId, Long doctorId, PageParamVO pageParamVO) throws BusinessException {
        Pageable pageable = pageParamVO.getPageable(Sort.by(Sort.Order.desc("finishTime")));
        Page<PatientMedicalRecord> patientMedicalRecords = this.patientMedicalRecordRepository.getCasePageByPatientAndDoctorId(patientId, doctorId,
                pageable);
        List<PatientMedicalRecord> patientMedicalRecordList = patientMedicalRecords.getContent();
        //量表ID集合
        Set<String> extBizIds = patientMedicalRecordList.stream()
                                                        .filter(patientMedicalRecord -> patientMedicalRecord.getSource() == Constants.CASE_SOURCE_SCALE)
                                                        .map(PatientMedicalRecord::getRecordScale)
                                                        .map(MedicalRecordScale::getExtBizId)
                                                        .collect(Collectors.toSet());
        List<PatientCaseDetailVO> caseVOList = patientMedicalRecordList.stream()
                                                                       .map(this::convertCaseToDetailVO)
                                                                       .filter(Objects::nonNull)
                                                                       .peek(patientCaseDetailVO -> patientCaseDetailVO.setAmcId(""))
                                                                       .peek(patientCaseDetailVO -> patientCaseDetailVO.setAmcResult(null))
                                                                       //将病例图片放入一个集合中
                                                                       .peek(this::processImgList)
                                                                       //设置患者填写的金数据表单
                                                                       .peek(p -> {
                                                                           PatientScaleVO patientScale = p.getPatientScale();
                                                                           if (patientScale != null) {
                                                                               String extBizId = patientScale.getExtBizId();
                                                                               LOGGER.warn("没有查询到量表信息,只设置量表编号 extBizId：{}", extBizId);
                                                                               p.setPatientScale(new PatientScaleVO(extBizId));
                                                                           }
                                                                       })
                                                                       .collect(Collectors.toList());
        return PageVO.newBuilder()
                     .pageNo(pageParamVO.getPage())
                     .pageSize(pageParamVO.getNum())
                     .totalCount((int) patientMedicalRecords.getTotalElements())
                     .result(caseVOList)
                     .build();
    }

    @Override
    public PageVO<PatientCaseDetailVO> getPatientCasePageListByDoctor(Long patientId, Long doctorId, PageParamVO pageParamVO) {
        Pageable pageable = pageParamVO.getPageable(Sort.by(Sort.Order.desc("createAt")));
//        Page<MedicalRecord> patientMedicalRecords = this.medicalRecordRepository.getCasePageByPatientAndDoctorId(patientId, doctorId,
//                pageable);
        Page<MedicalRecord> patientMedicalRecords = this.medicalRecordRepository.getCasePageByPatient(patientId,
                pageable);
        List<MedicalRecord> medicalRecordList = patientMedicalRecords.getContent();
        List<PatientCaseDetailVO> caseVOList = medicalRecordList.stream()
               .filter(Objects::nonNull)
               .map(this::convertPatientCaseToDetailVO)
               .peek(patientCaseDetailVO -> patientCaseDetailVO.setAmcId(""))
               .peek(patientCaseDetailVO -> patientCaseDetailVO.setAmcResult(null))
               .peek(this::processImgList)
               .collect(Collectors.toList());

        return PageVO.newBuilder()
                .pageNo(pageParamVO.getPage())
                .pageSize(pageParamVO.getNum())
                .totalCount((int) patientMedicalRecords.getTotalElements())
                .result(caseVOList)
                .build();
    }

    @Override
    public PageVO<MedicalRecordVO> getPatientCasePageList(Long ucPatientId, PageParamVO pageVO){
        Pageable pageable = pageVO.getPageable(Sort.by(Sort.Order.desc("createAt")));
        Page<MedicalRecord> patientMedicalRecords = this.medicalRecordRepository.getCasePageByPatient(ucPatientId,
                pageable);
        List<MedicalRecord> medicalRecordList = patientMedicalRecords.getContent();
        List<MedicalRecordVO> caseVOList = medicalRecordList.stream()
                .filter(Objects::nonNull)
                .map(this::convertPatientCaseToMedicalRecordVO)
                .collect(Collectors.toList());
        return PageVO.newBuilder()
                .pageNo(pageVO.getPage())
                .pageSize(pageVO.getNum())
                .totalCount((int) patientMedicalRecords.getTotalElements())
                .result(caseVOList)
                .build();
    }

    @Override
    public PatientCaseDetailVO getPatientCaseDetail(String id){
        MedicalRecord medicalRecord = this.medicalRecordRepository.findById(id).get();
        PatientCaseDetailVO patientCaseDetailVO = convertPatientCaseToDetailVO(medicalRecord);
        BeanUtils.copyProperties(medicalRecord, patientCaseDetailVO);

        patientCaseDetailVO.setDepartmentName(medicalRecord.getDepartment());
        patientCaseDetailVO.setTitle(medicalRecord.getTitle());

        MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
        DoctorMedicalRecordVO doctorMedicalRecordVO = new DoctorMedicalRecordVO();
        if (recordDoctor != null){
            BeanUtils.copyProperties(recordDoctor,doctorMedicalRecordVO);
        }
        patientCaseDetailVO.setDoctorMedicalRecord(doctorMedicalRecordVO);

        // 电子病历不再展示成医生的实体医院，改为互联网医院
        boolean isHaiNan = Objects.equals(AgencyContant.HAINAN_AGENCY, medicalRecord.getAgencyId());
        patientCaseDetailVO.setHospitalName(isHaiNan ? AgencyContant.HAINAN_AGENCY_NAME : AgencyContant.TONGLU_AGENCY_NAME);

        return patientCaseDetailVO;
    }

    /**
     * 将病例图片放入一个集合中
     * PatientCaseServiceImpl.processImgList()
     *
     * @param detailVO
     *
     * @Date 2018年6月8日
     * @since 2.18
     */
    private void processImgList(PatientCaseDetailVO detailVO) {
        // 设置图片集合
        List<MCaseFileImgVO> adviceList = detailVO.getAdviceList();
        List<MCaseFileImgVO> prescriptionList = detailVO.getPrescriptionList();
        List<MCaseFileImgVO> checkList = detailVO.getCheckList();
        List<MCaseFileImgVO> imgList = new ArrayList<>(Optional.ofNullable(adviceList).orElse(Lists.newArrayList()));
        imgList.addAll(Optional.ofNullable(prescriptionList).orElse(Lists.newArrayList()));
        imgList.addAll(Optional.ofNullable(checkList).orElse(Lists.newArrayList()));
        detailVO.setImgList(imgList);
    }

    /**
     * 患者添加病情描述
     */
    @Override
    public String addPatientDisease(PatientDiseaseParamVO patientDiseaseParamVO) {
        PatientDisease patientDisease = patientDiseaseRepository.save(PatientDisease
                .builder()
                .patientId(patientDiseaseParamVO.getPatientId())
                .patientAge(patientDiseaseParamVO.getPatientAge())
                .patientAgeUnit(patientDiseaseParamVO.getPatientAgeUnit())
                .patientGender(patientDiseaseParamVO.getPatientGender())
                .patientName(patientDiseaseParamVO.getPatientName())
                .doctorId(patientDiseaseParamVO.getDoctorId())
                .offlineDepartment(patientDiseaseParamVO.getOfflineDepartment())
                .offlineDiagnosis(patientDiseaseParamVO.getOfflineDiagnosis())
                .offlineDoctor(patientDiseaseParamVO.getOfflineDoctor())
                .offlineHospital(patientDiseaseParamVO.getOfflineHospital())
                .description(patientDiseaseParamVO.getDescription())
                .createAt(new Date())
                .createBy("SYSTEM")
                .build());
        return patientDisease.getId();
    }


    @Override
    public String addDisease(DiseaseVO paramVO) throws BusinessException {

        if (paramVO.getDoctorId() != null){
            //获取医生用户中心id
            BusinessUserIdDTO businessUserIdDTO = BusinessUserIdDTO.builder().doctorId(paramVO.getDoctorId()).build();
            UcUserIdVO ucUserId = ucUserFacade.businessId2ucId(businessUserIdDTO).getData();
            if (Objects.isNull(ucUserId) || Objects.isNull(ucUserId.getUcDoctorId())){
                log.error("医生用户中心id获取失败, doctorId:{}", paramVO.getDoctorId());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生用户中心id获取失败");
            }
            Long ucDoctorId = ucUserId.getUcDoctorId();
            paramVO.setUcDoctorId(ucDoctorId);
        }

        //获取患者 patientId
        List<SimplePatientVO> simplePatientVOS = ucUserFacade.ucId2Patient(paramVO.getUcPatientId()).getData();
        if (Objects.isNull(simplePatientVOS)){
            log.error("患者id获取失败, ucPatientId:{}", paramVO.getUcPatientId());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "患者id获取失败");
        }
        SimplePatientVO latestPatient = PatientUtil.getLatestPatient(simplePatientVOS);
        paramVO.setPatientId(latestPatient.getPatientId());

        PatientDisease patientDisease = patientDiseaseRepository.save(PatientDisease
                .builder()
                .patientId(paramVO.getPatientId())
                .patientAge(paramVO.getPatientAge())
                .patientGender(paramVO.getPatientGender())
                .patientAgeUnit(paramVO.getPatientAgeUnit())
                .patientName(paramVO.getPatientName())
                .doctorId(paramVO.getDoctorId())
                .offlineDepartment(paramVO.getOfflineDepartment())
                .offlineDiagnosis(paramVO.getOfflineDiagnosis())
                .description(paramVO.getDescription())
                .createAt(new Date())
                .createBy(paramVO.getUcPatientId() + "")
                .createName(paramVO.getPatientName())
                .inquiryTime(paramVO.getInquiryTime())
                .imgUrls(paramVO.getImgUrls())
                .ucDoctorId(paramVO.getUcDoctorId())
                .ucPatientId(paramVO.getUcPatientId())
                .departmentId(paramVO.getDepartmentId())
                .build());

        // 将此病历消息发送到群中，患者私聊群或者医患群
        sendDiseaseMsgToGroup(paramVO, patientDisease);

        //记录更新日志
        try {
            log.info("添加线下病历日志");
            logService.pushOfflineCaseLog(patientDisease, HealthLogConstant.ACTION_UPLOAD + HealthLogConstant.CONTENT_OFFLINE_CASE, HealthArchivesActionTypeEnum.UPLOAD.getActionType());
        } catch (Exception e) {
            log.info("添加线下病历日志失败：{}", patientDisease, e);
        }

        return patientDisease.getId();
    }

    private void sendDiseaseMsgToGroup(DiseaseVO paramVO, PatientDisease patientDisease) {
        String groupId = paramVO.getGroupId();
        if (StringUtils.isEmpty(groupId)) {
            // 兼容旧版本小程序，2022.5.17号以前
            CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
            customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            customMessageDTO.setFrom(patientDisease.getUcPatientId().toString());
            customMessageDTO.setFromType(UserTypeEnum.PATIENT);
            customMessageDTO.setDoctorId(patientDisease.getUcDoctorId());
            customMessageDTO.setPatientId(patientDisease.getUcPatientId());
            customMessageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
            customMessageDTO.setData(getDiseaseMsgContentMap(paramVO, patientDisease));
            log.info("上传病历，使用医患id发送im消息，消息内容={}", customMessageDTO);
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
            log.info("上传病历，使用医患id发送im消息，结果={}", msgVOCommonResponse);
        }else {
            CustomMessageDTO messageDTO = new CustomMessageDTO();
            messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            messageDTO.setFrom(patientDisease.getUcPatientId().toString());
            messageDTO.setFromType(UserTypeEnum.PATIENT);
            messageDTO.setTo(groupId);
            messageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
            messageDTO.setData(getDiseaseMsgContentMap(paramVO, patientDisease));
            log.info("上传病历，使用groupId发送im消息，消息内容={}", messageDTO);
            CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
            log.info("上传病历，使用groupId发送im消息，结果={}", commonResponse);
        }
    }

    private Map<String, Object> getDiseaseMsgContentMap(DiseaseVO paramVO, PatientDisease patientDisease) {
        DiseaseMessageVO messageVO = new DiseaseMessageVO();
        BeanUtils.copyProperties(paramVO, messageVO);

        List<String> imgUrls = paramVO.getImgUrls();
        String imgStr = JSONObject.toJSONString(imgUrls);
        messageVO.setImgUrls(imgStr);
        messageVO.setId(patientDisease.getId());
        return JSONObject.parseObject(JSONObject.toJSONString(messageVO), Map.class);
    }


    @Override
    public String addRecord(DiseaseVO paramVO) throws BusinessException {
        //获取患者 patientId
        List<PatientVO> patientVOList = patientFacade.selectByUcUserIds(Arrays.asList(paramVO.getUcPatientId())).getData();
        if (CollUtil.isEmpty(patientVOList)) {
            log.error("患者id获取失败, ucPatientId:{}", paramVO.getUcPatientId());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "患者id获取失败");
        } else {
            PatientVO patient = patientVOList.stream().filter(patientVO -> AgencyEnum.isTongLu(patientVO.getAgencyId())).findFirst()
                    .orElse(patientVOList.get(0));
            paramVO.setPatientId(patient.getId());
            paramVO.setPatientAge(patient.getAge());
            paramVO.setPatientGender(patient.getGender());
            paramVO.setPatientName(StringUtils.isEmpty(patient.getName()) ? patient.getNickName() : patient.getName());
            Result<SimpleUcUserVO> ucUserInfo = ucUserFacade.getUcUserInfoById(Long.parseLong(paramVO.getCreateBy()));
            if(ucUserInfo != null){
                SimpleUcUserVO simpleUcUserVo = ucUserInfo.getData();
                if (simpleUcUserVo != null) {
                    paramVO.setCreateName(StringUtils.isEmpty(simpleUcUserVo.getRealName()) ? simpleUcUserVo.getNickname() : simpleUcUserVo.getRealName());
                }
            }

        }

        PatientDisease patientDisease = patientDiseaseRepository.save(PatientDisease
                .builder()
                .patientId(paramVO.getPatientId())
                .patientAge(paramVO.getPatientAge())
                .patientGender(paramVO.getPatientGender())
                .patientAgeUnit(paramVO.getPatientAgeUnit())
                .patientName(paramVO.getPatientName())
                .offlineDepartment(paramVO.getOfflineDepartment())
                .offlineDiagnosis(paramVO.getOfflineDiagnosis())
                .description(paramVO.getDescription())
                .createAt(new Date())
                .createBy(String.valueOf(paramVO.getCreateBy()))
                .createName(paramVO.getCreateName())
                .inquiryTime(paramVO.getInquiryTime())
                .imgUrls(paramVO.getImgUrls())
                .ucPatientId(paramVO.getUcPatientId())
                .departmentId(paramVO.getDepartmentId())
                .build());

        //记录更新日志
        try {
            log.info("添加线下病历日志");
            logService.pushOfflineCaseLog(patientDisease, HealthLogConstant.ACTION_UPLOAD + HealthLogConstant.CONTENT_OFFLINE_CASE, HealthArchivesActionTypeEnum.UPLOAD.getActionType());
        } catch (Exception e) {
            log.info("添加线下病历日志失败:{}", patientDisease, e);
        }
        return patientDisease.getId();
    }
    @Override
    public List<DiseaseVO> getDisease(Long patientId, Long doctorId) throws BusinessException{
        BusinessUserIdDTO businessUserIdDTO = BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build();
        UcUserIdVO ucUserId = ucUserFacade.businessId2ucId(businessUserIdDTO).getData();

        if (ucUserId == null){
            log.info("获取用户中心Id失败: patientId:{}, doctorId:{}", patientId, doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取用户中心Id失败");
        }
        Long ucDoctorId = ucUserId.getUcDoctorId();
        Long ucPatientId = ucUserId.getUcPatientId();
        //获取此医生下该患者的所有线下病历列表
        List<PatientDisease> diseaseList = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(ucDoctorId, ucPatientId);
        List<DiseaseVO> diseaseVOList = diseaseList.stream().filter(Objects::nonNull)
                .map(this::convertDiseaseVO)
                .collect(Collectors.toList());
        return diseaseVOList;
    }




    @Override
    public PageVO<List<DiseaseVO>> getRecord(Long patientId, PageParamVO pageParamVO){
        Pageable pageable = pageParamVO.getPageable(Sort.by(Sort.Order.desc("createAt")));
        Page<PatientDisease> allByUcPatientId = patientDiseaseRepository.findAllByUcPatientId(patientId, pageable);
        List<PatientDisease> content = allByUcPatientId.getContent();
        List<DiseaseVO> list = content.stream().filter(Objects::nonNull)
                .map(this::convertDiseaseVO)
                .collect(Collectors.toList());
        int totalCount = (int)allByUcPatientId.getTotalElements();
        return PageVO.newBuilder().pageNo(pageParamVO.getPage()).pageSize(pageParamVO.getNum()).totalCount(totalCount).result(list).build();
    }

    private DiseaseVO convertDiseaseVO(PatientDisease disease){
        DiseaseVO diseaseVO = new DiseaseVO();
        BeanUtils.copyProperties(disease, diseaseVO);
        //年龄单位空值处理
        diseaseVO.setPatientAgeUnit(Objects.nonNull(diseaseVO.getPatientAgeUnit())? diseaseVO.getPatientAgeUnit(): "岁");
        //图片处理
        if(CollectionUtils.isNotEmpty(diseaseVO.getImgUrls())){
            diseaseVO.setImgUrls(replaceUrlAddPrefix(diseaseVO.getImgUrls()));
        }
        return diseaseVO;
    }

    private List<String> replaceUrlAddPrefix(List<String> picUrls) {
        List<String> list = new ArrayList<>();
        for (String url : picUrls) {
            if (!url.contains(filePrefix)) {
                // 不包含前缀  为相对路径时，加上前缀
                list.add(filePrefix + url);
            } else {
                // 否则不加前缀
                list.add(url);
            }
        }
        return list;
    }

    @Override
    public DiseaseVO getDiseaseDetail(String id) throws BusinessException {
        PatientDisease patientDisease = patientDiseaseRepository.findById(id).get();
        if (patientDisease == null){
            log.info("未查询到门诊病历：id:{}", id);
            throw  new BusinessException(ExceptionCodes.PARAM_ERROR, "未查询到门诊病历");
        }
        return convertDiseaseVO(patientDisease);
    }

    @Override
    public void removePatientMedicalRecord(String id) {
        patientMedicalRecordRepository.removeById(id);
    }


    @Override
    public void removeMedicalRecord(String id){
        medicalRecordRepository.removeById(id);
    }

    @Override
    public InitPatientCaseInfoVO getPatientCaseInfo(Long patientId, Long doctorId, Integer ifChinese, Integer businessType, String originInstanceSn, String instanceSnDoctor) throws BusinessException{
        // 1.参数校验
        InitPatientCaseInfoVO infoVO = new InitPatientCaseInfoVO();
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId,false);
        if (userInfo == null) {
            LOGGER.warn("医生信息和医生备注患者信息为null,doctorId:{},patient:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        LOGGER.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        if (ObjectUtil.isNull(data)) {
            return null;
        }
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            LOGGER.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }

        // 2.返回值设置
        RecomPatientBO patientBO = userInfo.getPatient();
        infoVO.setPatientId(patientBO.getId());
        infoVO.setUcPatientId(ucPatientId);

        // 处理就诊人信息
        patientProfileHandler.fillPatientProfileInfo(infoVO, originInstanceSn, instanceSnDoctor);

        // 查询处方信息-中医诊断版本兼容
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        PatientInfoAndDiagnosisBO diagnosisBO = recommendFeignClient.findLastDiagnosisListAndPatientInfoV2(doctorId, ucPatientId, ifChinese, businessType, infoVO.getPatientProfileId() ,version);
//        List<PatientInfoAndDiagnosisBO.DiagnosisBO> lastDiagnosisList = Optional.ofNullable(diagnosisBO).map(PatientInfoAndDiagnosisBO::getDiagnosisBOList).orElse(Lists.newArrayList());
        // 查询病历信息(智能处方优化迭代，查询病历时不区分中西药病历)
        List<MedicalRecord> recordList = this.drRecordDao.queryFirstMedicalRecordByPatientMerge(doctorId, ucPatientId, 1, 1);

        // 获取医生信息
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        Long ucDoctorId = doctorVO.getUcUserId();
        // 取医生互联网医院id
        Integer doctorAgencyId = userInfoImpl.getDoctorAgencyIdByDoctorId(doctorId);
        if(doctorAgencyId.equals(AgencyContant.HAINAN_AGENCY)){
            infoVO.setHospitalName(AgencyContant.HAINAN_AGENCY_NAME);
        } else if(doctorAgencyId.equals(AgencyContant.TONGLU_AGENCY)){
            infoVO.setHospitalName(AgencyContant.TONGLU_AGENCY_NAME);
        }

        // 3 获取诊断信息
        buildDiagnosisList(infoVO, ifChinese, diagnosisBO, recordList, businessType);

        // 4.患者信息获取
        buildPatientInfo(diagnosisBO, infoVO, recordList, patientBO);
        // 5.用法用量
        infoVO.setUsage(buildLastRecomUsage(doctorId, patientId, ifChinese, businessType));
        // 6. 填充是否首次开方
        convertFirstPrescribe(ucDoctorId, ucDoctorId, infoVO);
        // 7.查询医患诊疗费信息
        buildDoctorConsultationFeeConfig(infoVO, ucDoctorId, ucDoctorId);
        // 8.填充问诊诊费信息，根据配置项针对指定医生来设值，包含续方时问诊费/诊疗费逻辑
        buildRequireFee(infoVO, originInstanceSn, ucDoctorId, ucPatientId);

        return infoVO;
    }

    private void buildRequireFee(InitPatientCaseInfoVO infoVO, String originInstanceSn, Long ucDoctorId, Long ucPatientId) {

        RequireFeeRequest requireFeeRequest = new RequireFeeRequest();
        requireFeeRequest.setUcDoctorId(ucDoctorId);
        requireFeeRequest.setUcPatientId(ucPatientId);
        if (StrUtil.isNotBlank(originInstanceSn)) {
            //续方场景
            requireFeeRequest.setOriginInstanceSn(originInstanceSn);
            requireFeeRequest.setScene(1);
        } else {
            //正常开方
            requireFeeRequest.setScene(0);
        }
        log.info("当前医生需要按照特定业务流程获取问诊费和诊疗费，远程调用的参数为:{}", JSONUtil.toJsonStr(requireFeeRequest));
        TreatmentServiceFeeSettingLogResponse fee = recommendFeignClient.getFee(requireFeeRequest);
        infoVO.setTreatmentServiceFeeSettingLogResponse(fee);
    }

    /**
     * 查询医患诊疗费信息
     *
     * @author liuqiuyi
     * @date 2025/8/20 13:47
     */
    private void buildDoctorConsultationFeeConfig(InitPatientCaseInfoVO infoVO, Long ucDoctorId, Long ucPatientId) {
        DoctorConsultationFeeConfigVo doctorConsultationFeeConfigVo = cureFeignPlus.getFeeConfig(ucDoctorId, ucPatientId);
        if (Objects.nonNull(doctorConsultationFeeConfigVo)) {
            infoVO.setDoctorConsultationFeeConfigVo(doctorConsultationFeeConfigVo);
        }
    }

    /**
     * 赋值患者是否首次开方
     */
    private void convertFirstPrescribe(Long ucDoctorId, Long ucPatientId, InitPatientCaseInfoVO infoVO) {
        try {
            Boolean treatmentExistFlag = recommendFeignClient.checkExistByTreatment(ucDoctorId, ucPatientId);
            infoVO.setFirstPrescribe(!treatmentExistFlag);
        } catch (Exception e) {
            log.error("是否给该患者首次开方报错，ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId, e);
        }
    }

    public void setTreatmentServiceFeeSettingLogResponse(InitPatientCaseInfoVO infoVO, Long ucDoctorId) {
        cn.hutool.core.lang.Assert.isTrue(Objects.nonNull(ucDoctorId), () -> new com.drstrong.health.common.exception.BusinessException("获取医生信息失败"));
        CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorId(infoVO.getUcPatientId(), ucDoctorId, 1);
        if (Objects.isNull(cureConsultVO) || Objects.isNull(cureConsultVO.getConsultId())) {
            TreatmentServiceFeeSettingLogResponse response = new TreatmentServiceFeeSettingLogResponse();
            response.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET);
            infoVO.setTreatmentServiceFeeSettingLogResponse(response);
            return;
        }
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setConsultId(cureConsultVO.getConsultId());
        TreatmentServiceFeeSettingLogResponse response = cureFeignPlus.selectByCureId(request);
        infoVO.setTreatmentServiceFeeSettingLogResponse(response);
    }

    @Override
    public List<Long> screenPatientIdList(ScreenPatientBO bo) {
        List<PatientDoctorBO> idList = bo.getList();
        List<Long> patientIdList = idList.stream().map(PatientDoctorBO::getPatientId).collect(Collectors.toList());
        //查出符合条件的线下病历数据
        List<PatientDisease> diseaseList = patientDiseaseDao.getPatientDiseaseList(bo.getDiagnosisType(), bo.getDiagnosisId(), patientIdList);
        List<Long> diseasePatientList = idList.stream().filter(l -> diseaseList.stream().map(m -> m.getPatientId() + "|" + m.getDoctorId()).collect(Collectors.toList()).contains(l.getPatientId() + "|" + l.getDoctorId())).map(PatientDoctorBO::getPatientId).collect(Collectors.toList());
        //查出符合条件的线上病历数据
        List<MedicalRecord> recordList = medicalRecordRepository.getPatientRecordList(patientIdList, bo.getDiagnosisName(), bo.getDiagnosisType());
        List<Long> recordPatientList = idList.stream().filter(l -> recordList.stream().map(m -> m.getPatientId() + "|" + m.getDoctorId()).collect(Collectors.toList()).contains(l.getPatientId() + "|" + l.getDoctorId())).map(PatientDoctorBO::getPatientId).collect(Collectors.toList());
        //符合条件的id合并去重
        diseasePatientList.addAll(recordPatientList);
        diseasePatientList = diseasePatientList.stream().distinct().collect(Collectors.toList());
        return diseasePatientList;
    }

    @Override
    public String getAllDiagnosisByPatientIdAndDoctorId(Long patientId, Long doctorId, Long patientProfileId) {
        log.info("getPatientDiagnosisListAndPatientProfileId入参信息patientId,doctorId,patientProfileId：{},{},{}", patientId, doctorId, patientProfileId);
        List<String> list = getPatientDiagnosisListAndPatientProfileId(patientId, doctorId, patientProfileId);
        log.info("getPatientDiagnosisListAndPatientProfileId返回结果：{}", list);
        StringBuilder diagnosisName = new StringBuilder();
        if (!list.isEmpty()) {
            list.stream().distinct().forEach(l -> diagnosisName.append(l).append(","));
            diagnosisName.setLength(diagnosisName.length() - 1);
        }
        return diagnosisName.toString();
    }

    @Override
    public Integer getIsPatientDiseaseArchiveByDoctorPatientId(Long doctorId, Long patientId) {
        //【全病程三期】只要存在线下病历或线上病历即认为已建档
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByDoctorIdAndPatientId(doctorId, patientId);
        if (CollectionUtils.isNotEmpty(patientDiseaseList)){
            return YesNoEnum.YES.getValue();
        }
        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        List<MedicalRecord> medicalRecordList = medicalRecordRepository.findAllByDoctorIdAndPatientIdAndCaseTypeIn(doctorId, patientId, caseList);
        if (CollectionUtils.isNotEmpty(medicalRecordList)){
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public Map<String, Long> batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds) {
        if (doctorId == null || CollectionUtils.isEmpty(patientIds)) {
            log.warn("batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds 参数为空, doctorId={}, patientIds={}", doctorId, patientIds);
            return new HashMap<>();
        }
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByDoctorIdAndPatientIdIn(doctorId, patientIds);

        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        List<MedicalRecord> medicalRecordList = medicalRecordRepository.findAllByDoctorIdAndPatientIdInAndCaseTypeIn(doctorId, new ArrayList<>(patientIds), caseList);

        if (CollectionUtils.isEmpty(patientDiseaseList) && CollectionUtils.isEmpty(medicalRecordList)) {
            return new HashMap<>();
        }

        //【全病程三期】只要存在线下病历或线上病历即认为已建档
        Map<String, Long> collect = patientDiseaseList.stream()
//                .filter(patientDisease -> patientDisease.getPrescriptionInfo() != null && patientDisease.getPrescriptionInfo().getBeginTime() != null)
                .collect(Collectors.groupingBy(this::generateDoctorIdPatientIdKey, Collectors.counting()));
        collect.putAll(
                medicalRecordList.stream()
                .collect(Collectors.groupingBy(this::generateDoctorIdPatientIdKey, Collectors.counting())));
        return collect;

    }

    private String generateDoctorIdPatientIdKey(PatientDisease patientDisease){
        return String.format("%s_%s", patientDisease.getDoctorId(), patientDisease.getPatientId());
    }

    private String generateDoctorIdPatientIdKey(MedicalRecord medicalRecord){
        return String.format("%s_%s", medicalRecord.getDoctorId(), medicalRecord.getPatientId());
    }

    @Override
    public List<OfflineRecomMaxEndTimeVO> batchGetOfflineRecomMaxEndTimeByUcDoctorPatientIds(List<SimpleIdRequest> simpleIdRequestList) {
        if (CollectionUtils.isEmpty(simpleIdRequestList)) {
            return Lists.newArrayList();
        }
        List<Long> ucPatientIds = simpleIdRequestList.stream()
                .map(SimpleIdRequest::getUcPatientId)
                .distinct()
                .collect(Collectors.toList());
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByUcPatientIdIn(ucPatientIds);

        if (CollectionUtils.isEmpty(patientDiseaseList)) {
            return Lists.newArrayList();
        }
        List<OfflineRecomMaxEndTimeVO> resultList = new ArrayList<>();
        Map<String, PatientDisease.PrescriptionInfo> prescriptionInfoMap = patientDiseaseList.stream()
                .filter(patientDisease -> Objects.nonNull(patientDisease.getPrescriptionInfo()) && Objects.nonNull(patientDisease.getPrescriptionInfo().getEndTime()))
                .collect(toMap(
                        patientDisease -> generateUcDoctorPatientIdKey(patientDisease.getUcDoctorId(), patientDisease.getUcPatientId()),
                        PatientDisease::getPrescriptionInfo,
                        (v1, v2) -> DateUtil.compare(v1.getEndTime(), v2.getEndTime()) <= 0 ? v2 : v1
                ));
        for (SimpleIdRequest simpleIdRequest : simpleIdRequestList) {
            Long ucDoctorId = simpleIdRequest.getUcDoctorId();
            Long ucPatientId = simpleIdRequest.getUcPatientId();
            String ucDoctorPatientIdKey = generateUcDoctorPatientIdKey(ucDoctorId, ucPatientId);
            PatientDisease.PrescriptionInfo prescriptionInfo = prescriptionInfoMap.get(ucDoctorPatientIdKey);
            if (prescriptionInfo != null) {
                OfflineRecomMaxEndTimeVO vo = new OfflineRecomMaxEndTimeVO(ucDoctorId, ucPatientId, prescriptionInfo.getEndTime());
                resultList.add(vo);
            }
        }
        return resultList;
    }

    private String generateUcDoctorPatientIdKey(Long ucDoctorId, Long ucPatientId) {
        return String.format("d%s-p%s", ucDoctorId, ucPatientId);
    }

    @Override
    public Integer getIsPatientDiseaseArchiveMapByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId) {
        /**
         * 【全病程三期】建档规则修改
         */
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        /*if (CollectionUtils.isEmpty(patientDiseaseList)) {
            return YesNoEnum.NO.getValue();
        }
        for (PatientDisease patientDisease : patientDiseaseList) {
            PatientDisease.PrescriptionInfo prescriptionInfo = patientDisease.getPrescriptionInfo();
            if (prescriptionInfo != null && prescriptionInfo.getBeginTime() != null) {
                return YesNoEnum.YES.getValue();
            }
        }
        return YesNoEnum.NO.getValue();*/

        if (CollectionUtils.isNotEmpty(patientDiseaseList)) {
            return YesNoEnum.YES.getValue();
        }

        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        List<MedicalRecord> medicalRecordList = medicalRecordRepository.findAllByUcDoctorIdAndUcPatientIdAndCaseTypeIn(ucDoctorId, ucPatientId, caseList);
        if (CollectionUtils.isNotEmpty(medicalRecordList)) {
            return YesNoEnum.YES.getValue();
        }

        return YesNoEnum.NO.getValue();
    }

    @Override
    public List<Long> getPatientIdArchiveByDoctorId(Long doctorId) {


        /**
         * 【全病程三期】建档规则修改
         */
        List<Long> patientIds = new ArrayList<>();
        List<PatientDisease> patientDiseaseList = patientDiseaseDao.getPatientIdArchiveByDoctorId(doctorId);

        if (CollectionUtils.isNotEmpty(patientDiseaseList)){
            patientIds.addAll(patientDiseaseList.stream().map(PatientDisease::getPatientId)
                    .distinct().collect(Collectors.toList()));
        }
        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        List<MedicalRecord> medicalRecordList = medicalRecordRepository.findAllByDoctorIdAndCaseTypeIn(doctorId, caseList);

        if (CollectionUtils.isNotEmpty(medicalRecordList)){
            patientIds.addAll(medicalRecordList.stream().map(MedicalRecord::getPatientId)
                    .distinct().collect(Collectors.toList()));
        }
        return patientIds;
    }

    /**
     * 患者信息，优先取上一个处方中的患者信息，其次取病历中的信息,然后取认证的信息，
     */
    private void buildPatientInfo(PatientInfoAndDiagnosisBO infoAndDiagnosisBO, InitPatientCaseInfoVO infoVO, List<MedicalRecord> recordList, RecomPatientBO patientBO) {
        if (Objects.nonNull(infoAndDiagnosisBO) && Objects.nonNull(infoAndDiagnosisBO.getPatientId())) {
            infoVO.setPatientName(infoAndDiagnosisBO.getPatientName());
            infoVO.setPatientAge(infoAndDiagnosisBO.getPatientAge());
            infoVO.setPatientAgeUnit(infoAndDiagnosisBO.getPatientAgeUnit());
            infoVO.setRemark(infoAndDiagnosisBO.getRemark());
            infoVO.setMainComplaint(infoAndDiagnosisBO.getMainComplaint());
            Integer gender = Optional.ofNullable(infoAndDiagnosisBO.getGenderStr()).map(Integer::valueOf).orElse(2);
            infoVO.setGenderStr(MedicalRecord.GenderEnum.val(gender).getName());
        } else if (CollectionUtils.isNotEmpty(recordList) && recordList.get(0) != null) {
            MedicalRecord mr = recordList.get(0);
            infoVO.setPatientName(mr.getName());
            infoVO.setPatientAge(mr.getAge());
            infoVO.setPatientAgeUnit(mr.getAgeUnit());
            infoVO.setGenderStr(MedicalRecord.GenderEnum.val(mr.getGender()).getName());
        } else if (patientBO.getStatus().equals(1) || Optional.of(patientBO).map(RecomPatientBO::getInformationStatus).orElse(0).equals(1)) {
            // 4.如果认证过，取认证信息
            infoVO.setPatientName(patientBO.getName());
            infoVO.setGenderStr(patientBO.getGenderStr());
            infoVO.setPatientAge(patientBO.getAge());
            infoVO.setPatientAgeUnit(patientBO.getPreciseAgeUnit());
        } else if (StrUtil.isNotBlank(patientBO.getName()) && !patientBO.getName().startsWith("患者")) {
            // 3.如果没认证过，name有值时，直接取
            infoVO.setPatientName(patientBO.getName());
            infoVO.setGenderStr(patientBO.getGenderStr());
            infoVO.setPatientAge(patientBO.getAge());
            infoVO.setPatientAgeUnit(patientBO.getPreciseAgeUnit());
        }
    }

    /**
     * 如果处方信息为空，就取病历中的诊断信息
     * <p> 之前的方法，抽取了下 </>
     */
    private void buildDiagnosisList(InitPatientCaseInfoVO infoVO, Integer ifChinese, PatientInfoAndDiagnosisBO diagnosisBO, List<MedicalRecord> recordList, Integer businessType) {
        List<PatientInfoAndDiagnosisBO.DiagnosisBO> lastDiagnosisList = Optional.ofNullable(diagnosisBO).map(PatientInfoAndDiagnosisBO::getDiagnosisBOList).orElse(Lists.newArrayList());
        List<PatientInfoAndDiagnosisBO.DiagnosisBO> westernDiagnosis = Optional.ofNullable(diagnosisBO).map(PatientInfoAndDiagnosisBO::getWesternDiagnosis).orElse(Lists.newArrayList());
        List<PatientInfoAndDiagnosisBO.DiagnosisBO> chineseDiagnosisList = Optional.ofNullable(diagnosisBO).map(PatientInfoAndDiagnosisBO::getChineseDiagnosis).orElse(Lists.newArrayList());
        List<DiagnosisVO> diagnosisList = new ArrayList<>();
        if (CollUtil.isEmpty(recordList)) {
            return;
        }

        MedicalRecord medicalRecord = recordList.get(0);
        boolean isChinese = false;
        if (null != medicalRecord) {
            isChinese = null != medicalRecord.getChineseMedicine() && medicalRecord.getChineseMedicine() == 1;
        }

        if (CollUtil.isEmpty(lastDiagnosisList) && CollUtil.isEmpty(westernDiagnosis)) {
            if (CollUtil.isEmpty(recordList)) {
                return;
            }
            if (ObjectUtil.isNull(medicalRecord) || ObjectUtil.isNull(medicalRecord.getRecordDoctor()) ||
                    CollUtil.isEmpty(medicalRecord.getRecordDoctor().getDiagnosisList())) {
                return;
            }
            MedicalRecordDoctor recordDoctor = medicalRecord.getRecordDoctor();
            // 老的业务逻辑
            List<String> diagnoses = recordDoctor.getDiagnosisList();
            List<DiagnosisBO> boList;
            if (MedicalRecord.CHINESE_MEDICINE.equals(ifChinese)) {
                List<Long> gb21Ids = new ArrayList<>();
                List<DiagnosisRecomBO> diagnosisRecomBOList = Optional.ofNullable(recordDoctor).map(s -> s.getDiagnosisInfoList()).orElse(Lists.newArrayList());
                if (CollUtil.isNotEmpty(diagnosisRecomBOList)) {
                    diagnosisRecomBOList.forEach(d -> {
                        if (null != d.getId()) {
                            gb21Ids.add(d.getId());
                        }
                    });
                }
                //有诊断id,则病历中的诊断为gb21版诊断
                if (CollectionUtils.isNotEmpty(gb21Ids)) {
                    boList = recommendFeignClient.findChineseDiagnosisByIds(gb21Ids);
                } else {
                    boList = recommendFeignClient.findByNamesChinese(diagnoses);
                }
            } else {
                boList = recommendFeignClient.getDiagnosisByNames(diagnoses);
            }

            if (new Integer(1).equals(businessType)) {
                if (isChinese) {
                    List<Long> gb21Ids = new ArrayList<>();
                    List<DiagnosisRecomBO> diagnosisRecomBOList = Optional.ofNullable(recordDoctor).map(s -> s.getDiagnosisInfoList()).orElse(Lists.newArrayList());
                    if (CollUtil.isNotEmpty(diagnosisRecomBOList)) {
                        diagnosisRecomBOList.forEach(d -> {
                            if (null != d.getId()) {
                                gb21Ids.add(d.getId());
                            }
                        });
                    }
                    //有诊断id,则病历中的诊断为gb21版诊断
                    if (CollectionUtils.isNotEmpty(gb21Ids)) {
                        boList = recommendFeignClient.findChineseDiagnosisByIds(gb21Ids);
                    } else {
                        boList = recommendFeignClient.findByNamesChinese(diagnoses);
                    }
                }else  {
                   boList = recommendFeignClient.getDiagnosisByNames(diagnoses);
                }
            }



            // 智能处方优化，需要把诊断备注带上
            List<DiagnosisRecomBO> diagnosisInfoList = recordDoctor.getDiagnosisInfoList();
            Map<String, String> stringStringMap = Maps.newHashMap();
            if (CollectionUtils.isNotEmpty(diagnosisInfoList)) {
                stringStringMap = diagnosisInfoList.stream().filter(x -> StringUtils.isNotBlank(x.getRemark()))
                        .collect(toMap(DiagnosisRecomBO::getDiagnosisName, DiagnosisRecomBO::getRemark, (v1, v2) -> v1));
            }
            if (CollectionUtils.isNotEmpty(boList)) {
                for (DiagnosisBO bo : boList) {
                    DiagnosisVO vo = new DiagnosisVO();
                    BeanUtils.copyProperties(bo, vo);
                    vo.setRemark(stringStringMap.get(bo.getName()));
                    diagnosisList.add(vo);
                }
            }
        } else {
            // 2.4 如果处方中诊断信息不为空，优先取处方中的诊断信息
            for (PatientInfoAndDiagnosisBO.DiagnosisBO bo : lastDiagnosisList) {
                DiagnosisVO vo = new DiagnosisVO();
                BeanUtils.copyProperties(bo, vo);
                diagnosisList.add(vo);
            }
        }
        infoVO.setDiagnosisVOList(diagnosisList);
        if (CollUtil.isEmpty(recordList)) {
            return;
        }


        if (CollUtil.isNotEmpty(chineseDiagnosisList)) {
            infoVO.setChineseDiagnosis(cn.hutool.core.bean.BeanUtil.copyToList(chineseDiagnosisList, DiagnosisVO.class));
        } else {
            if (isChinese && new Integer(1).equals(businessType)) {
                infoVO.setChineseDiagnosis(cn.hutool.core.bean.BeanUtil.copyToList(diagnosisList, DiagnosisVO.class));
            }
        }
        if (CollUtil.isNotEmpty(westernDiagnosis)) {
            infoVO.setWesternDiagnosis(cn.hutool.core.bean.BeanUtil.copyToList(westernDiagnosis, DiagnosisVO.class));
        } else {
            if (!isChinese && new Integer(1).equals(businessType)) {
                infoVO.setWesternDiagnosis(cn.hutool.core.bean.BeanUtil.copyToList(diagnosisList, DiagnosisVO.class));
            }
        }
    }

    /**
     * 取患者上次开方用法用量
     */
    private UsageVO buildLastRecomUsage(Long doctorId, Long patientId, Integer ifChinese, Integer businessType){
        UsageVO vo = new UsageVO();
        //中药处方初始化用法用量信息
        if (MedicalRecord.CHINESE_MEDICINE.equals(ifChinese) && ObjectUtil.isNull(businessType)) {
            UsageBO usageBO = recommendFeignClient.findLastRecomUsage(doctorId, patientId, CHINESE_MEDICINE_PRESCRIPTION);
            if (null != usageBO) {
                BeanUtils.copyProperties(usageBO, vo);
            }
        }
        return vo;
    }

    @Override
    public Integer getIsPatientDiseaseArchiveByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllPatientDiseaseByDoctorIdAndPatientId(doctorId, patientId);
        if (CollectionUtils.isEmpty(patientDiseaseList)) {
            return YesNoEnum.NO.getValue();
        }
        for (PatientDisease patientDisease : patientDiseaseList) {
            PatientDisease.PrescriptionInfo prescriptionInfo = patientDisease.getPrescriptionInfo();
            if (prescriptionInfo != null && prescriptionInfo.getBeginTime() != null) {
                return YesNoEnum.YES.getValue();
            }
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public List<String> getPatientDiagnosis(Long patientId, Long doctorId) {
        List<String> diagnosisList = getPatientDiagnosisList(patientId, doctorId);
            diagnosisList = diagnosisList.stream().distinct().collect(Collectors.toList());
            return diagnosisList;
        }
    @Override
    public List<String> getPatientDiagnosis(Long patientId, Long doctorId, Long patientProfileId) {
        List<String> diagnosisList = getPatientDiagnosisListAndPatientProfileId(patientId, doctorId, patientProfileId);
        diagnosisList = diagnosisList.stream().distinct().collect(Collectors.toList());
        return diagnosisList;
    }


    @Override
    public Integer checkPatientIsArchive(Long ucDoctorId, Long ucPatientId) {
        Integer isPdArchive = this.getIsPatientDiseaseArchiveMapByUcDoctorPatientId(ucDoctorId, ucPatientId);
        Integer isDrugArchive = YesNoEnum.NO.getValue();
        try {
            Integer drugArchiveResult = recommendFeignClient.getIsDrugArchiveByUcDoctorPatientId(ucDoctorId, ucPatientId);
            log.info("获取患者线上处方建档标志, doctorId={},patientId={},result={}", ucDoctorId, ucPatientId, drugArchiveResult);
        } catch (Exception e) {
            log.error("获取患者线上处方建档标志异常,doctorId={},patientId={}", ucDoctorId, ucPatientId, e);
        }
        if (YesNoEnum.isYes(isPdArchive) || YesNoEnum.isYes(isDrugArchive)) {
            //线上病历和线下病例有一个建档数据，就表示已建档
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public Integer checkPatientIsArchiveByBusinessTime(Long ucDoctorId, Long ucPatientId, Long businessTimeTimeStamp) {
        Date businessTime = new Date(businessTimeTimeStamp);
        Integer isPdArchive = getIsPatientDiseaseArchiveMapByUcDoctorPatientIdBusinessTime(ucDoctorId, ucPatientId, businessTime);
        Integer isDrugArchive = YesNoEnum.NO.getValue();
        try {
            Integer drugArchiveResult = recommendFeignClient.getIsDrugArchiveByUcDoctorPatientIdBusinessTime(ucDoctorId, ucPatientId, businessTimeTimeStamp);
            log.info("获取患者线上处方建档标志, doctorId={}, patientId={}, businessTimeTimeStamp={}, result={}", ucDoctorId, ucPatientId, businessTimeTimeStamp, drugArchiveResult);
        } catch (Exception e) {
            log.error("获取患者线上处方建档标志异常, doctorId={}, patientId={}", ucDoctorId, ucPatientId, e);
        }
        if (YesNoEnum.isYes(isPdArchive) || YesNoEnum.isYes(isDrugArchive)) {
            //线上病历和线下病例有一个建档数据，就表示已建档
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public DiseaseVO getRecentOfflineCase(Long ucDoctorId, Long ucPatientId) {
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByUcDoctorIdAndUcPatientIdOrderByCreateAtDesc(ucDoctorId, ucPatientId);
        if (CollUtil.isNotEmpty(patientDiseaseList)) {
            PatientDisease patientDisease = patientDiseaseList.get(0);
            return convertDiseaseVO(patientDisease);
        } else {
            log.info("未查询到线下病历 ucDoctorId：{}，ucPatientId：{}", ucDoctorId, ucPatientId);
            return null;
        }
    }

    private Integer getIsPatientDiseaseArchiveMapByUcDoctorPatientIdBusinessTime(Long ucDoctorId, Long ucPatientId, Date businessTime) {
        List<PatientDisease> patientDiseaseList = patientDiseaseRepository.findAllByCreateAtGreaterThanAndUcDoctorIdAndUcPatientId(businessTime, ucDoctorId, ucPatientId);
        if (CollectionUtils.isNotEmpty(patientDiseaseList)) {
            return YesNoEnum.YES.getValue();
        }
        List<Integer> caseList = new ArrayList<>();
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD_RECOM);
        caseList.add(MedicalRecord.CASETYPE_DOCTORRECORD);
        List<MedicalRecord> medicalRecordList = medicalRecordRepository.findAllByCreateAtGreaterThanUcDoctorIdAndUcPatientIdAndCaseTypeIn(businessTime, ucDoctorId, ucPatientId, caseList);
        if (CollectionUtils.isNotEmpty(medicalRecordList)) {
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }


    private List<String> getPatientDiagnosisList(Long patientId, Long doctorId) {
        return getPatientDiagnosisListAndPatientProfileId(patientId, doctorId, null);
    }

    private List<String> getPatientDiagnosisListAndPatientProfileId(Long patientId, Long doctorId, Long patientProfileId) {
        List<String> list = new ArrayList<>();
        //查出患者所有线下病历数据
        List<PatientDisease> diseaseList = null;
        if (patientProfileId == null) {
            diseaseList = patientDiseaseDao.getPatientDiseaseListByPaitentIdAndDoctorId(patientId, doctorId);
        }else {
            diseaseList = patientDiseaseDao.getPatientDiseaseListByPaitentIdAndDoctorId(patientId, doctorId, patientProfileId);
        }
        if (!diseaseList.isEmpty()) {
            diseaseList.forEach(l -> list.add(l.getOfflineDiagnosis()));
        }
        //查出患者所有线上病历数据
        List<MedicalRecord> recordList = null;
        recordList = medicalRecordRepository.getMedicalRecordListByPaitentIdAndDoctorId(patientId, doctorId);
        List<Long> ucPatients = recordList.stream().map(MedicalRecord::getUcPatientId).collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(null, ucPatients);
        recordList.forEach(l -> {
            PatientProfileCommonVO profileCommonVO = patientProfileUtil.getPatientProfileCommonVO(l.getUcPatientId(), l.getPatientProfileId(), profileCommonVOS);
            if (profileCommonVO != null) {
                l.setPatientProfileId(profileCommonVO.getPatientProfileId());
            }
        });
        if (patientProfileId != null) {
            recordList = recordList.stream().filter(l -> l.getPatientProfileId().equals(patientProfileId)).collect(Collectors.toList());
        }
        if (!recordList.isEmpty()) {
            recordList.forEach(l -> {
                list.addAll(l.getRecordDoctor().getDiagnosisList());
            });
        }
        return list;
    }

    @Override
    public Set<Long> getUseRequireFeeConfigDoctorIds() {
        if (CollUtil.isEmpty(useRequireFeeConfigDoctorIds)){
            return Sets.newHashSet();
        }
        return useRequireFeeConfigDoctorIds;
    }
}
