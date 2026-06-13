package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/17
 * Time: 10:59
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalCockpitStatBO extends BaseCockStatBO{

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 医院名称
     */
    private String hospitalName;
}
