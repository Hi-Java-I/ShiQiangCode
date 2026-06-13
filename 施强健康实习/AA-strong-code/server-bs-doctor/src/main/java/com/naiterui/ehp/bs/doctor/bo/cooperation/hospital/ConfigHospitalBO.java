package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 合作医院配置-医院返回值
 *
 * @author lsx
 * @date 2022/12/15 15:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfigHospitalBO implements Serializable {
    private static final long serialVersionUID = -2095738198872503394L;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 医院名称
     */
    private String hospitalName;
}
