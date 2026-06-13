package com.naiterui.ehp.bs.patient.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import com.naiterui.ehp.bs.patient.entity.FullCourseRecord;
import com.naiterui.ehp.bs.patient.vo.fullcourseservices.JoinCourseServicesRequest;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/6 15:24
 */
public interface IFullCourseServicesService extends IService<FullCourseRecord> {
    void initCourseServices(JoinCourseServicesRequest joinCourseServicesRequest);

    void joinCourseServices(JoinCourseServicesRequest joinCourseServicesRequest);

    List<FullCourseRecord> getAllList();

    FullCourseRecord selectByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId);

    List<FullCourseRecord> getByUcPatientIdList(List<Long> ucPatientIdList);

    List<FullCourseRecord> getFullCourseServicesByFlag(Integer courseServicesFlag);

    /**
     * 查询医患的全病程周期列表
     *
     * @author liuqiuyi
     * @date 2025/7/9 20:17
     */
    List<DiseaseCourseCycleResponse> queryDiseaseCourseCycleListById(Long ucDoctorId, Long ucPatientId);
}
