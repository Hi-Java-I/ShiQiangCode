package com.drstrong.health.common.vo.fullcourseservices;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Set;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/11/19 13:39
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FullCourseRelationBusinessResponse {

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 业务类型，2：处方、3：门诊病历
     */
    private Integer businessType;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 业务ID（联合处方子实例ID）
     */
    private Set<Long> subBusinessIds;
}
