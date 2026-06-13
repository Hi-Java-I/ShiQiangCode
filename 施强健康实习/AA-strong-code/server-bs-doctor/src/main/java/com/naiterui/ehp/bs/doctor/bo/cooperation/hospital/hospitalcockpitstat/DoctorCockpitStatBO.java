package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/15
 * Time: 16:54
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorCockpitStatBO extends BaseCockStatBO {

    /**
     * 医生id
     */
    private Long doctor_id;

    /**
     * 医生名称
     */
    private String doctor_name;

    /**
     * 部门名称
     */
    private String dept_name;

    /**
     * 职称
     */
    private String title;


}
