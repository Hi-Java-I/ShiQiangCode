package com.naiterui.ehp.bs.doctor.service.config.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DoctorCommonConfigItemDto;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital.DoctorInfoVO;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.config.DoctorConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生配置服务实现类
 *
 * @author liuqiuyi
 * @date 2025/10/24 11:12
 */
@Slf4j
@Service
public class DoctorConfigServiceImpl implements DoctorConfigService {
    @Resource
    IDoctorService doctorService;
    @Resource
    private DoctorMapper doctorMapper;

    @Value("#{${dept.consult.guide.content}}")
    private Map<String, String> deptConsultGuideContentMap;

    @Value("#{${dept.phone.consult.guide.content}}")
    private Map<String, String> deptPhoneConsultGuideContentMap;

    @Value("#{${dept.video.consult.guide.content}}")
    private Map<String, String> deptVideoConsultGuideContentMap;

    /**
     * 根据配置获取医生的医院名称
     * <p/> 0-显示第一执业点 1-显示所属互联网医院  2-均不展示
     *
     * @param commonConfigItem
     * @param doctorId
     * @author liuqiuyi
     * @date 2025/8/6 16:53
     */
    @Override
    public Pair<Integer, String> buildDoctorHospitalName(String commonConfigItem, Long doctorId, String hospitalName) {
        if (StrUtil.isEmpty(commonConfigItem)) {
            // 默认显示第一执业点医院
            return Pair.of(DoctorCommonConfigItemDto.SHOW_FIRST_PRACTICE_POINT, hospitalName);
        }
        DoctorCommonConfigItemDto doctorCommonConfigItemDto = JSONUtil.toBean(commonConfigItem, DoctorCommonConfigItemDto.class);
        if (ObjectUtil.equals(doctorCommonConfigItemDto.getHospitalDisplayType(), DoctorCommonConfigItemDto.SHOW_FIRST_PRACTICE_POINT)) {
            return Pair.of(DoctorCommonConfigItemDto.SHOW_FIRST_PRACTICE_POINT, hospitalName);
        } else if (ObjectUtil.equals(doctorCommonConfigItemDto.getHospitalDisplayType(), DoctorCommonConfigItemDto.SHOW_BELONG_INTERNET_HOSPITAL)) {
            // 显示所属互联网医院名称,没备案默认显示桐庐
            List<DoctorInfoVO> doctorInfoVOList = doctorMapper.selectAgencyIdByDoctorId(doctorId);
            if (CollectionUtil.isEmpty(doctorInfoVOList)) {
                return Pair.of(DoctorCommonConfigItemDto.SHOW_BELONG_INTERNET_HOSPITAL, AgencyNewContant.getNameByCode(AgencyNewContant.TONGLU_AGENCY, new Date()));
            }
            DoctorInfoVO doctorInfoVO = doctorInfoVOList.get(0);
            return Pair.of(DoctorCommonConfigItemDto.SHOW_BELONG_INTERNET_HOSPITAL, AgencyNewContant.getNameByCode(doctorInfoVO.getAgencyId().intValue(), doctorInfoVO.getRecordTime()));
        } else if (ObjectUtil.equals(doctorCommonConfigItemDto.getHospitalDisplayType(), DoctorCommonConfigItemDto.SHOW_NONE)) {
            return Pair.of(DoctorCommonConfigItemDto.SHOW_NONE, "");
        }
        return Pair.of(DoctorCommonConfigItemDto.SHOW_FIRST_PRACTICE_POINT, hospitalName);
    }

    /**
     * 查询医生通用配置项
     *
     * @param doctorId
     * @author liuqiuyi
     * @date 2025/8/13 10:01
     */
    @Override
    public DoctorCommonConfigItemDto queryDoctorCommonConfigItem(String commonConfigItem, Long doctorId, Long ucDoctorId) {
        if (StrUtil.isBlank(commonConfigItem)) {
            if (Objects.nonNull(doctorId)) {
                commonConfigItem = doctorService.getDoctorById(doctorId).getCommonConfigItem();
            } else if (Objects.nonNull(ucDoctorId)) {
                commonConfigItem = doctorService.getDoctorByUcId(ucDoctorId).getCommonConfigItem();
            } else {
                return null;
            }
        }
        return StrUtil.isBlank(commonConfigItem) ? null : JSONUtil.toBean(commonConfigItem, DoctorCommonConfigItemDto.class);
    }

    /**
     * 查询医生图文咨询的文案配置项
     *
     * @author liuqiuyi
     * @date 2025/10/24 13:56
     */
    @Override
    public String queryDoctorConsultGuideContent(Long doctorId, Long ucDoctorId) {
        Doctor doctor;
        if (Objects.nonNull(doctorId)) {
            doctor = doctorService.getDoctorById(doctorId);
        } else if (Objects.nonNull(ucDoctorId)) {
            doctor = doctorService.getDoctorByUcId(ucDoctorId);
        } else {
            doctor = null;
        }
        Assert.notNull(doctor, "未查到该医生信息");
        // 1.查询医生的科室信息,如果没有科室 id,返回默认值
        if (Objects.isNull(doctor.getDepartmentId())) {
            return deptConsultGuideContentMap.get("-1");
        }
        // 2.查询该科室的咨询文案信息,按照逗号分割之后判断是否存在
        String consultGuideContent = null;
        for (String deptStr : deptConsultGuideContentMap.keySet()) {
            if (deptStr.contains(String.valueOf(doctor.getDepartmentId())) && Arrays.asList(deptStr.split(",")).contains(String.valueOf(doctor.getDepartmentId()))) {
                consultGuideContent = deptConsultGuideContentMap.get(deptStr);
            }
        }
        if (StrUtil.isBlank(consultGuideContent)) {
            return deptConsultGuideContentMap.get("-1");
        } else {
            return consultGuideContent;
        }
    }

    @Override
    public String queryDoctorPhoneConsultGuideContent(Long doctorId, Long ucDoctorId) {
        Doctor doctor;
        if (Objects.nonNull(doctorId)) {
            doctor = doctorService.getDoctorById(doctorId);
        } else if (Objects.nonNull(ucDoctorId)) {
            doctor = doctorService.getDoctorByUcId(ucDoctorId);
        } else {
            doctor = null;
        }
        Assert.notNull(doctor, "未查到该医生信息");
        // 1.查询医生的科室信息,如果没有科室 id,返回默认值
        if (Objects.isNull(doctor.getDepartmentId())) {
            return deptPhoneConsultGuideContentMap.get("-1");
        }
        // 2.查询该科室的电话咨询文案信息,按照逗号分割之后判断是否存在
        String consultGuideContent = null;
        for (String deptStr : deptPhoneConsultGuideContentMap.keySet()) {
            if (deptStr.contains(String.valueOf(doctor.getDepartmentId())) && Arrays.asList(deptStr.split(",")).contains(String.valueOf(doctor.getDepartmentId()))) {
                consultGuideContent = deptPhoneConsultGuideContentMap.get(deptStr);
            }
        }
        if (StrUtil.isBlank(consultGuideContent)) {
            return deptPhoneConsultGuideContentMap.get("-1");
        } else {
            return consultGuideContent;
        }
    }

    @Override
    public String queryDoctorVideoConsultGuideContent(Long doctorId, Long ucDoctorId) {
        Doctor doctor;
        if (Objects.nonNull(doctorId)) {
            doctor = doctorService.getDoctorById(doctorId);
        } else if (Objects.nonNull(ucDoctorId)) {
            doctor = doctorService.getDoctorByUcId(ucDoctorId);
        } else {
            doctor = null;
        }
        Assert.notNull(doctor, "未查到该医生信息");
        // 1.查询医生的科室信息,如果没有科室 id,返回默认值
        if (Objects.isNull(doctor.getDepartmentId())) {
            return deptVideoConsultGuideContentMap.get("-1");
        }
        // 2.查询该科室的视频咨询文案信息,按照逗号分割之后判断是否存在
        String consultGuideContent = null;
        for (String deptStr : deptVideoConsultGuideContentMap.keySet()) {
            if (deptStr.contains(String.valueOf(doctor.getDepartmentId())) && Arrays.asList(deptStr.split(",")).contains(String.valueOf(doctor.getDepartmentId()))) {
                consultGuideContent = deptVideoConsultGuideContentMap.get(deptStr);
            }
        }
        if (StrUtil.isBlank(consultGuideContent)) {
            return deptVideoConsultGuideContentMap.get("-1");
        } else {
            return consultGuideContent;
        }
    }
}
