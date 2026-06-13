package com.naiterui.ehp.bs.patient.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.DrConsultComment;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IConsultActivityService;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.service.IPatientRecordService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.doctor.ConsultCommentVO;

@Service
public class ConsultActivityServiceImpl implements IConsultActivityService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultActivityServiceImpl.class);
    /**
     * 患者域名
     */
    private static final String PATIENT_URL = ConfigKeyUtil.getString("patient.url");
    /**
     * 评价最多显示页数
     */
    private static final int COMMENT_PAGE = 3;
    @Autowired
    private IPatientDao patientDao;
    @Autowired
    private IPatientDoctorService patientDoctorService;
    @Autowired
    private IPatientRecordService patientRecordService;

    @Override
    public void bindDoctor(Long doctorId, Long patientId) throws BusinessException {
        // 绑定医生
        try {
            this.patientDoctorService.addPersonalDoctor(doctorId, patientId, 0, PatientConstant.SCAN_SOUREC_CONSULT_ACTIVITY);
        } catch (Exception e) {
            LOGGER.error("绑定失败,doctorId:{},patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        Patient patient = this.patientDao.get(patientId);
        // 已绑定手机号的老用户扫描医生二维码，检测是否在医生的手机联系人内，在的话要迁移，包括诊疗记录
        try {
            if (patient.getPhone() != null) {
                this.patientRecordService.removeContactsRecordByDoctor(patient, doctorId);
            }
        } catch (Exception e) {
            LOGGER.error("迁移联系人异常,doctorId:{},patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }
}
