package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 15:23
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentDataConfigVO extends HospitalInfoVO{

    /**
     * 配置id
     */
    private Long configId;

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 科室名称
     */
    private String departmentName;
}
