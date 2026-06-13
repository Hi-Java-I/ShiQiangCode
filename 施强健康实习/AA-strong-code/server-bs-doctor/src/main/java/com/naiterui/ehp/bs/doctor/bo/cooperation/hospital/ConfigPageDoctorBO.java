package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 合作医院配置-首页医生列表信息
 *
 * @author lsx
 * @date 2022/12/15 15:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfigPageDoctorBO implements Serializable {
    private static final long serialVersionUID = -2095738198872503394L;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 真实科室名称
     */
    private String departmentName;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医生电话
     */
    private String phone;
}
