package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 11:11
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorSimpleInfoVO{

    /**
     * 配置主键id
     */
    private Long configId;

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 医院id
     */
    private Long hospitalId;

    /**
     * 真实的医院id
     */
    private Long realHospitalId;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生联系方式
     */
    private String phone;

    /**
     * 唯一识别码
     */
    private String serialNo;

}
