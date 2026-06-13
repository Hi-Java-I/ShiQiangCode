package com.naiterui.ehp.bs.patient.vo.fullcourseservices;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/6 21:01
 */
@Data
public class JoinCourseServicesRequest {

    private Long ucPatientId;

    private Integer courseServicesFlag;

    private String courseServicesCause;

    private Long ucDoctorId;
}
