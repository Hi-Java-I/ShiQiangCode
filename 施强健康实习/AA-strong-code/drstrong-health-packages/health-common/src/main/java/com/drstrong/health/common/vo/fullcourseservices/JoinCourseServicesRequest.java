package com.drstrong.health.common.vo.fullcourseservices;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/15 17:10
 */
@Data
public class JoinCourseServicesRequest {

    private Long ucPatientId;

    private Integer courseServicesFlag;

    private String courseServicesCause;

    private Long ucDoctorId;
}
