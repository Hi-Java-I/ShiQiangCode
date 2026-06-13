package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 09:33
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorCockpitConfigInfoVO implements Serializable {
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
     * 配置id
     */
    private Long configId;

    /**
     * 唯一识别码
     */
    private String serialNo;

    /**
     * 合作时间
     */
    private String cooperationDate;

    /**
     * 医生id列表
     */
    private List<Long> noSelectedDoctorIdList;
}
