package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/3
 * Time: 15:36
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentSimpleInfoVO implements Serializable {

    /**
     * 部门科室ID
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
     * 科室下属的医生列表
     */
    private List<DoctorSimpleInfoVO> doctorConfigList;

    /**
     * 配置主键id
     */
    private Long configId;

    /**
     * 合作日期
     */
    private String cooperationDate;

    /**
     * 获取反选的医生Id集合
     */
    private List<Long> noSelectedDoctorIdList = new ArrayList<>();

}
