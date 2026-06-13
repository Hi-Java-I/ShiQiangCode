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
 * Time: 9:16
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalCockpitConfigInfoVO implements Serializable {

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 唯一识别码
     */
    private String serialNo;


    /**
     * 配置主键id
     */
    private Long configId;

    /**
     * 获取反选的医生Id集合
     */
    private List<Long> noSelectedDoctorIdList;

    /**
     * 合作时间
     */
    private String cooperationDate;

    /**
     * 部门配置列表
     */
    private List<DepartmentConfigInfoVO> departmentConfigList;

}
