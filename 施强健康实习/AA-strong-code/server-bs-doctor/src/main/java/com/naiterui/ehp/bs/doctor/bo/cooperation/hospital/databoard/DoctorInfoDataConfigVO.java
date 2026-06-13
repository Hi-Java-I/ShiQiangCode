package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.Data;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 15:31
 * @author Administrator
 */
@Data
public class DoctorInfoDataConfigVO implements Serializable {

    /**
     * 配置id
     */
    private Long configId;

    /**
     * 医生Id
     */
    private Long doctorId;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 医生名称
     */
    private String doctorName;
}
