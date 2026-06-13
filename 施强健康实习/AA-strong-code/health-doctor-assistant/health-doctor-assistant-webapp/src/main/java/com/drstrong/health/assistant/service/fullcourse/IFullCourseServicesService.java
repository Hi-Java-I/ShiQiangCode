package com.drstrong.health.assistant.service.fullcourse;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/7 9:59
 */
public interface IFullCourseServicesService {
    void wholePatientServiceCreateEvent(boolean isYesterday);

    void wholePatientServiceInvalidEvent(Long ucDoctorId, Long ucPatientId);

    void wholePatientServiceCreateWorkOrder(Long ucDoctorId, Long ucPatientId);

    void wholePatientServiceInvalidWorkOrder(Long ucDoctorId, Long ucPatientId);
}
