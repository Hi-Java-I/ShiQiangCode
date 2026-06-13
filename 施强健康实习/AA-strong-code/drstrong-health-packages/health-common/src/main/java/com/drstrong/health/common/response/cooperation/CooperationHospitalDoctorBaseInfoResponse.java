package com.drstrong.health.common.response.cooperation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CooperationHospitalDoctorBaseInfoResponse implements Serializable {

    private static final long serialVersionUID = 202412231545523523L;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 全局排序字段
     */
    private Integer globalSort;

    /**
     * 真实科室名称
     */
    private String departmentName;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医生电话
     */
    private String phone;
}
