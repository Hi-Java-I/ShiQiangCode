package com.naiterui.ehp.bs.doctor.dao;

import cn.strong.common.utils.JsonUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.mybatis.utils.DataDesensitizationUtils;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Feedback;
import com.naiterui.ehp.bp.domain.Login;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bp.utils.encypt.GengerCode;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.BaseDataDictVO;
import com.naiterui.ehp.bs.doctor.Application;
import com.naiterui.ehp.bs.doctor.dao.user.IRecordAgencyDao;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigDictFacade;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.FeedbackMapper;
import com.naiterui.ehp.bs.doctor.mapper.LoginMapper;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.service.*;
import org.apache.commons.collections.list.PredicatedList;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/9
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class IDoctorDaoTest {

    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;
    @Resource
    private FeedbackMapper feedbackMapper;
    @Autowired
    private ILoginMybatisService LoginMybatisService;
    @Autowired
    private IPatientMybatisService patientMybatisService;
    @Autowired
    private IDoctorMybatisService doctorMybatisService;
    @Autowired
    private IRecordAgencyDao recordAgencyDao;
    @Autowired
    private ILoginService loginService;
    @Autowired
    private LoginMapper loginMapper;
    @Value("${mybatis-plugin.encrypt.encryptKey}")
    private String encryptKey;


    @Test
    public void getDoctorByPhone() {
        Doctor doctor = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getId, 1));
        doctor.setSubmitAuditTime(new Date());
        doctor.setChangedAt(new Date());
        doctorMapper.updateById(doctor);
        System.out.println(doctor.getEncryptMobile());
        Doctor doctor1 = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, 1601766));
        System.out.println(doctor1.getEncryptMobile());

        Patient patient = patientMapper.selectOne(Wrappers.<Patient>lambdaQuery().eq(Patient::getId, 1000071));
        System.out.println(patient.getEncryptMobile() + "-------" + patient.getEncryptIdCard());


    }

    @Test
    public void selectList() {
        List<Long> patientIds = new ArrayList<>();
        patientIds.add(1000071L);
        patientIds.add(1000075L);
        List<Patient> allPatientByIds = patientMybatisService.selectList(patientIds);
//        List<Patient> allPatientByIds = patientMapper.selectList(Wrappers.<Patient>lambdaQuery().in(Patient::getId, patientIds));
        System.out.println(allPatientByIds.get(0).getEncryptMobile() + "-------" + allPatientByIds.get(0).getEncryptIdCard());
        System.out.println(allPatientByIds.get(1).getEncryptMobile() + "-------" + allPatientByIds.get(1).getEncryptIdCard());

        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(1601766L);
        doctorIds.add(123456L);
//        List<Doctor> doctors = doctorMapper.selectList(Wrappers.<Doctor>lambdaQuery().in(Doctor::getUcUserId, doctorIds));
        List<Doctor> doctors = doctorMybatisService.selectList(doctorIds);
        System.out.println(doctors.get(0).getEncryptMobile() + "-------");
        System.out.println(doctors.get(1).getEncryptMobile() + "-------");
    }

    @Test
    public void map() {
        List<Long> patientIds = new ArrayList<>();
        patientIds.add(1000071L);
        patientIds.add(1000075L);
//        List<Patient> allPatientByIds = patientMapper.selectList(Wrappers.<Patient>lambdaQuery().in(Patient::getId, patientIds));
        List<Patient> allPatientByIds = patientMybatisService.selectList(patientIds);
//        Map<Long, Patient> collect = allPatientByIds.stream().collect(Collectors.toMap(Patient::getId, t -> t, (t1, t2) -> t1));
        Map<Long, Patient> collect = patientMybatisService.selectMap(patientIds);
        Set<Long> doctorIds = new HashSet<>();
        doctorIds.add(1000L);
        doctorIds.add(1001113L);
//        List<Doctor> doctors = doctorMapper.selectList(Wrappers.<Doctor>lambdaQuery().in(Doctor::getId, doctorIds));
        List<Doctor> doctors = doctorMybatisService.selectList(doctorIds);
//        Map<Long, Doctor> collect1 = doctors.stream().collect(Collectors.toMap(Doctor::getId, t -> t, (t1, t2) -> t1));
        Map<Long, Doctor> collect1 = doctorMybatisService.selectMap(doctorIds);
    }

    @Test
    public void xml(){
        Doctor doctorByPhone = doctorMapper.getDoctorByPhone("1213123");
        System.out.println(doctorByPhone);
    }

    @Test
    public void feedBack(){
        Feedback feedback = new Feedback();
        feedback.setEncryptMobile("123123123");
        feedback.setUserId(123456L);
        feedback.setUserName("abcc");
        feedback.setFeedbackType(1);
        feedback.setFeedbackDetail("sdasdasd");
        feedback.setPicUrls("http://imgtest1.drstrong.cn/doctor/images/feedback/1001105/cb1a55d53ff246c088345d3001ae3fa1.jpg");
        feedback.setPhone("123123123");
        feedback.setFeedbackSource(1);
        feedback.setFeedbackLogs("机型null;操作系统版本号Android8.1.0;APP版本号null;网络信息wifi");
        feedback.setCreatedAt(new Date());
        feedback.setCreatedBy("admin");
        feedback.setChangedAt(new Date());
        feedback.setChangedBy("admin");
        int insert = feedbackMapper.insert(feedback);
        System.out.println(insert);
    }

    @Test
    public void save(){
        String salt = GengerCode.generateSaltCode();
        Login login = new Login();
        login.setPhoneNum("17816611114");
        login.setPassword(MD5.md5("123456"+salt));
        login.setType(1);
        login.setRelationId(123L);
        login.setSalt(salt);
        login.setRecommCode("bEmH");
        login.setRegType(0);
        login.setCreatedAt(new Date(System.currentTimeMillis()));
        login.setLastPwdModify(new Date());
        LoginMybatisService.save(login);
        Long loginId = login.getId();
        System.out.println(loginId);
    }

    @Test
    public void select(){
        Login loginByPhoneNum = LoginMybatisService.findLoginByPhoneNum("17816611114");
        System.out.println(loginByPhoneNum);
        Login byId = LoginMybatisService.getById(1002163);
        System.out.println(loginByPhoneNum);
        boolean countByPhoneNum = LoginMybatisService.findCountByPhoneNum("17816613111");
        System.out.println(countByPhoneNum);
    }

    @Test
    public void error(){
        Doctor doctor = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getId, 1));
        Integer recordStatus = doctor.getRecordStatus();
        RecordAgency recordAgency = recordAgencyDao.findAllAgencysSorted().get(0);
        System.out.println(recordAgency);
    }

    @Test
    public void encrypt(){
        String encrypt = DataDesensitizationUtils.decrypt("h+rhyrsYN7UDC5dpl1+RDA==", encryptKey);
        String encrypt1 = DataDesensitizationUtils.encrypt("17816613111", encryptKey);
        String encrypt2 = DataDesensitizationUtils.decrypt("LSj5MAg/DeH5iO/yqc3iRw==", encryptKey);
        System.out.println(encrypt);
        System.out.println(encrypt1);
        System.out.println(encrypt2);
        Login loginByPhoneNum = loginService.findLoginByPhoneNum("17816613111");
        Login loginByPhoneNum1 = loginMapper.findLoginByPhoneNum("17816613111");
        Login loginByPhoneNum2 = loginService.findLoginByPhoneNum(encrypt1);
        System.out.println(loginByPhoneNum);
        System.out.println(loginByPhoneNum1);
        System.out.println(loginByPhoneNum2);
    }

}