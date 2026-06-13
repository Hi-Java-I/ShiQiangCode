package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/22
 * Time: 15:41
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseInfoBO implements Serializable {

    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 城市名称
     */
    private String areaName;

    /**
     * 科室名称
     */
    private String departmentName;

    /**
     * 医生名称
     */
    private String doctorName;
}
