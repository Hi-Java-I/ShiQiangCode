package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 17:06
 *
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentCockpitStatBO extends BaseCockStatBO {

    /**
     * 归属部门
     */
    private String dept_name;

    /**
     * 合作科室名称
     */
    private String department_name;

    /**
     * 科室id
     */
    private Long department_id;

}
