package com.naiterui.ehp.bs.doctor.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dao.IRecordUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.service.IChineseDoctorService;
import com.naiterui.ehp.bs.doctor.service.IDoctorMybatisService;
import com.naiterui.ehp.bs.doctor.service.IDrTeamMemberService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ChineseDoctorServiceImpl implements IChineseDoctorService {

    @Autowired
    private IRecordUserInfoDao recordUserInfoDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IDoctorMybatisService doctorMybatisService;

    @Override
    public Boolean ifChinese(Long doctorId) {
        Boolean b = false;
        /*RecordUserInfo userInfo = this.recordUserInfoDao.findByUserIdAndUserType(doctorId, RecordUserInfo.USER_TYPE_DR);
        if (userInfo == null) {
            return false;
        }
        String pracType = userInfo.getPracType();
        if ("中医".equals(pracType) || "中西医结合".equals(pracType)) {
            b = true;
        }*/
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor != null && Doctor.CHINESE_MEDICINE.equals(doctor.getPracType())) {
            b = true;
        }
        return b;
    }

    @Override
    public Map<Long, String> doctorNames(Set<Long> doctorIds) {
        Map<Long, String> map = new HashMap<>();
        List<Doctor> doctors = doctorMybatisService.selectList(doctorIds);
//        List<Doctor> doctors = doctorDao.getDoctors(doctorIds);
        if (CollectionUtils.isNotEmpty(doctors)) {
            map = doctors.stream().collect(Collectors.toMap(t -> t.getId(), t -> t.getName(), (t1, t2) -> t1));
        }
        return map;
    }
}
