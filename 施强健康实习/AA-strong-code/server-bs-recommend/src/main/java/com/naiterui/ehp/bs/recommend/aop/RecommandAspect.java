package com.naiterui.ehp.bs.recommend.aop;

import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.remote.IEmrFeignClient;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


//@Aspect
//@Slf4j
//@Component
public class RecommandAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecommandAspect.class);

    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Autowired
    private IEmrFeignClient emrFeignClient;

    @SuppressWarnings("unused")
    @Pointcut("execution(public * com.naiterui.ehp.bs.recommend.service.impl.RecomCreaterServiceImpl.saveRecomConfirmIm(..)) && args(recomId,..)")
    private void doSendWesternRecordPoint(Long recomId) {}

    @SuppressWarnings("unused")
    @Pointcut("execution(public * com.naiterui.ehp.bs.recommend.service.impl.ChineseMedicinePrescriptionServiceImpl.saveRecomConfirmIm(..)) && args(param)")
    private void doSendChineseRecordPoint(ChineseMedicinePrescriptionVO param) {}

    @Before("doSendWesternRecordPoint(recomId)")
    public void sendWesternMedicalRecord(Long recomId) {
        this.sendRecord(recomId);
    }

    @Before("doSendChineseRecordPoint(param)")
    public void sendChineseMedicalRecord(ChineseMedicinePrescriptionVO param){
        this.sendRecord(param.getRecomId());
    }

    private void sendRecord(Long recomId){
        MedicationRecom medicationRecom = medicationRecomDao.get(recomId);
        Integer chineseMedicine = Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, medicationRecom.getRecomType()) ? 1 : 0;
        boolean existRecord = emrFeignClient.checkPatientIfExistRecord(medicationRecom.getUcPatientId(), medicationRecom.getDoctorId(), chineseMedicine);
        LOGGER.info("发送处方后校验是否发送病历：recomId:{}, existRecord:{}", recomId, existRecord);
        if(medicationRecom != null && !existRecord){
            DrMedicationRecomInfo medicationRecomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
            List<DrMedicationRecomDiagnosis> medicationRecomDiagnoses = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
            DrCaseParams drCaseParams = new DrCaseParams();
            drCaseParams.setDoctorId(medicationRecom.getDoctorId());
            drCaseParams.setPatientId(medicationRecom.getPatientId());
            drCaseParams.setUcDoctorId(medicationRecom.getUcDoctorId());
            drCaseParams.setUcPatientId(medicationRecom.getUcPatientId());
            drCaseParams.setPatientName(medicationRecomInfo.getPatientName());
            drCaseParams.setPatientGender(medicationRecomInfo.getPatientGender());
            drCaseParams.setAge(medicationRecomInfo.getPatientAge());
            drCaseParams.setAgeUnit(medicationRecomInfo.getPatientAgeUnit());
            drCaseParams.setMainComplaint(medicationRecom.getMainComplaint());
            drCaseParams.setDiagnosisList(medicationRecomDiagnoses.stream().map(DrMedicationRecomDiagnosis :: getName).collect(Collectors.toList()));
            drCaseParams.setRevisitFalg(2);
            drCaseParams.setTemplateType(1);
            drCaseParams.setTemplateId(1L);
            LOGGER.info("AOP发送电子病历卡片：drCaseParams:{}", drCaseParams.toString());
            emrFeignClient.firstSaveCaseRecord(drCaseParams, chineseMedicine);
        }
    }
}
