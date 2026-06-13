package com.naiterui.ehp.bs.patient.dto.bind;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 15:30
 */
@Data
public class DrPatientBindDTO implements Serializable {
    private boolean isBind;

    private String groupId;

    private Long ucDoctorId;

    private String doctorName;

    private Long doctorId;
}
