package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 11:09
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalInfoVO implements Serializable {

    private static final long serialVersionUID = -2095738198872503394L;

    /**
     * 配置id主键
     */
    private Long configId;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 真实的医院id
     */
    private Long realHospitalId;

    /**
     * 医院名称
     */
    private String hospitalName;
}
