package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/3
 * Time: 15:32
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentCockpitConfigInfoVO implements Serializable {

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 医生名称
     */
    private String hospitalName;

    /**
     * 唯一识别码
     */
    private String serialNo;


    /**
     * 获取医院下属的科室列表
     */
    private List<DepartmentSimpleInfoVO> departmentConfigList;
}
