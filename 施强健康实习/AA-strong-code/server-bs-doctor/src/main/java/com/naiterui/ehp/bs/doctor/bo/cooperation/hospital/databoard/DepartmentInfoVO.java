package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 11:13
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentInfoVO extends HospitalInfoVO {

    /**
     * 部门科室ID
     */
    private Long departmentId;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 真实的医院id
     */
    private Long realHospitalId;
}
