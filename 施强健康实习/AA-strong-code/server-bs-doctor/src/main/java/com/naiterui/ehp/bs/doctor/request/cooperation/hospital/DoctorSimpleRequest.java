package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/1
 * Time: 20:52
 * @author Administrator
 */
@Data
public class DoctorSimpleRequest implements Serializable {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 合作时间
     */
    private String cooperationDate;
}
