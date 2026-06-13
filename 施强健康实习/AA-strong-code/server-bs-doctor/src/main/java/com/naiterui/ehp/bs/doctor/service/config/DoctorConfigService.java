package com.naiterui.ehp.bs.doctor.service.config;

import cn.hutool.core.lang.Pair;
import com.naiterui.ehp.bp.domain.DoctorCommonConfigItemDto;

/**
 * 医生配置服务
 *
 * @author liuqiuyi
 * @date 2025/10/24 11:14
 */
public interface DoctorConfigService {
    /**
     * 根据配置获取医生的医院名称
     * <p/> 0-显示第一执业点 1-显示所属互联网医院  2-均不展示
     *
     * @author liuqiuyi
     * @date 2025/8/6 16:53
     */
    Pair<Integer, String> buildDoctorHospitalName(String commonConfigItem, Long doctorId, String hospitalName);

    /**
     * 查询医生通用配置项
     *
     * @author liuqiuyi
     * @date 2025/8/13 10:01
     */
    DoctorCommonConfigItemDto queryDoctorCommonConfigItem(String commonConfigItem, Long doctorId, Long ucDoctorId);

    /**
     * 查询医生图文咨询的文案配置项
     *
     * @author liuqiuyi
     * @date 2025/10/24 13:56
     */
    String queryDoctorConsultGuideContent(Long doctorId, Long ucDoctorId);

    /**
     * 查询医生电话咨询的文案配置项
     *
     * @param doctorId
     * @param ucDoctorId
     * @return
     */
    String queryDoctorPhoneConsultGuideContent(Long doctorId, Long ucDoctorId);

    String queryDoctorVideoConsultGuideContent(Long doctorId, Long ucDoctorId);
}
