package com.drstrong.health.user.controller.dataInitialization;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dao.*;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.impl.DrLoginServiceImpl;
import com.drstrong.health.user.service.feedback.impl.FeedbackServiceImpl;
import com.drstrong.health.user.service.patient.impl.PatientServiceImpl;
import com.drstrong.health.user.service.ucenter.impl.UcUserServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/22
 */
@Service
@Slf4j
public class InitializationServiceImpl implements InitializationService {

    @Autowired
    private PatientDao patientDao;
    @Autowired
    private PatientServiceImpl patientService;
    @Autowired
    private UcUserDao ucUserDao;
    @Autowired
    private UcUserServiceImpl ucUserService;
    @Autowired
    private FeedbackDao feedbackDao;
    @Autowired
    private FeedbackServiceImpl feedbackService;
    @Autowired
    private DrLoginServiceImpl drLoginService;
    @Autowired
    private DrLoginDao drLoginDao;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private DoctorDao doctorDao;


    @Override
    public Result<Void> initialization(String tableName) {
        switch (tableName) {
            case "doctor":
                List<DoctorDTO> doctorList = doctorDao.getList();
                List<DoctorEntity> doctorEntities = new ArrayList<>();
                doctorList.forEach(o -> {
                    DoctorEntity doctorEntity = new DoctorEntity();
                    doctorEntity.setId(o.getId());
                    doctorEntity.setPhone(o.getPhone());
                    doctorEntities.add(doctorEntity);
                });
                boolean flag1 = doctorService.updateBatchById(doctorEntities, 10000);
                log.info("doctor表 初始化 : {}", flag1);
                break;
            case "patient":
                List<PatientDTO> patientList = patientDao.getList();
                List<PatientEntity> patientEntities = new ArrayList<>();
                patientList.forEach(o -> {
                    PatientEntity patientEntity = new PatientEntity();
                    patientEntity.setId(o.getId());
                    patientEntity.setPhone(o.getPhone());
                    patientEntity.setIdCard(o.getIdCard());
                    patientEntity.setFlag(55);
                    patientEntities.add(patientEntity);
                });
                boolean flag2 = patientService.updateBatchById(patientEntities, 50000);
                log.info("patient 初始化 : {}", flag2);
                break;
            case "uc_user":
                List<UcUserDTO> ucUserList = ucUserDao.getList();
                List<UcUserEntity> ucUserEntities = new ArrayList<>();
                ucUserList.forEach(o -> {
                    UcUserEntity ucUserEntity = new UcUserEntity();
                    ucUserEntity.setId(o.getId());
                    ucUserEntity.setMobile(o.getMobile());
                    ucUserEntity.setIdCard(o.getIdCard());
                    ucUserEntities.add(ucUserEntity);
                });
                boolean flag3 = ucUserService.updateBatchById(ucUserEntities, 50000);
                log.info("uc_user 初始化 : {}", flag3);
                break;
            case "feedback":
                List<FeedbackDTO> feedbackList = feedbackDao.getList();
                List<FeedbackEntity> feedbackEntities = new ArrayList<>();
                feedbackList.forEach(o -> {
                    FeedbackEntity feedbackEntity = new FeedbackEntity();
                    feedbackEntity.setId(o.getId());
                    feedbackEntity.setPhone(o.getPhone());
                    feedbackEntities.add(feedbackEntity);
                });
                boolean flag4 = feedbackService.updateBatchById(feedbackEntities, 1000);
                log.info("uc_user 初始化 : {}", flag4);
                break;
            case "login":
                List<DrLoginDTO> drLoginList = drLoginDao.getList();
                List<DrLoginEntity> drLoginEntities = new ArrayList<>();
                drLoginList.forEach(o -> {
                    DrLoginEntity drLoginEntity = new DrLoginEntity();
                    drLoginEntity.setId(o.getId());
                    drLoginEntity.setPhoneNum(o.getPhoneNum());
                    drLoginEntities.add(drLoginEntity);
                });
                boolean flag5 = drLoginService.updateBatchById(drLoginEntities, 10000);
                log.info("login 初始化 : {}", flag5);
                break;
            default:
                break;
        }
        return Result.success();
    }
}
