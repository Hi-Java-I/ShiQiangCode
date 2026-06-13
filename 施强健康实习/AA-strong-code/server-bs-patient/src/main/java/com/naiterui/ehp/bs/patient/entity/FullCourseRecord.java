package com.naiterui.ehp.bs.patient.entity;

import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bs.patient.vo.fullcourseservices.JoinCourseServicesRequest;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/6 21:33
 */
@Entity
@Table(name = "full_course_record")
@Data
public class FullCourseRecord {
    @Id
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

    public static FullCourseRecord buildByJoinCourseServicesRequest(JoinCourseServicesRequest joinCourseServicesRequest) {
        FullCourseRecord fullCourseRecord = new FullCourseRecord();
        fullCourseRecord.setUcDoctorId(joinCourseServicesRequest.getUcDoctorId());
        fullCourseRecord.setUcPatientId(joinCourseServicesRequest.getUcPatientId());
        fullCourseRecord.setCourseServicesFlag(joinCourseServicesRequest.getCourseServicesFlag());
        fullCourseRecord.setCourseServicesCause(joinCourseServicesRequest.getCourseServicesCause());
        fullCourseRecord.setDelFlag(YesNoEnum.NO.getValue());
        return fullCourseRecord;
    }

}
