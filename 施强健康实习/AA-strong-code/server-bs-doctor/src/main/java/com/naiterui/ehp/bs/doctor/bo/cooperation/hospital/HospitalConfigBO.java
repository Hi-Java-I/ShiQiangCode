package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 14:06
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalConfigBO implements Serializable {
    /**
     * 医院ID
     */
    private Long hospitalId;

    /**
     * 科室ID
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
     * 排序
     */
    private Integer globalSort;
}
