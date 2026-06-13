package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/4
 * Time: 14:42
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorConfigInfoVO implements Serializable {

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

    /**
     * 唯一识别码
     */
    private String serialNo;

    /**
     * 配置主键id
     */
    private Long configId;

    /**
     * 科室id
     */
    private Long departmentId;
}
