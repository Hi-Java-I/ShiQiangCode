package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 9:25
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentConfigInfoVO implements Serializable {

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 唯一识别码
     */
    private String serialNo;

    /**
     * 配置主键id
     */
    private Long configId;


    /**
     * 医生信息配置列表
     */
    private List<DoctorConfigInfoVO> doctorConfigList;
}
