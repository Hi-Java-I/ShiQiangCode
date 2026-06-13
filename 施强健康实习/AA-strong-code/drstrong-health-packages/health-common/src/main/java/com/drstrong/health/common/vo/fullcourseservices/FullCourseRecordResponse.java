package com.drstrong.health.common.vo.fullcourseservices;

import lombok.Data;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/7 13:39
 */
@Data
public class FullCourseRecordResponse {
    private Long id;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Integer courseServicesFlag;

    private String courseServicesCause;

    private Date createdAt;

    private Long createdBy;

    private Date changedAt;

    private Long changedBy;

    private Integer delFlag;

    private String remarks;
}
