package com.naiterui.ehp.bs.patient.vo.parameters;

import lombok.Data;

import java.util.List;

/** 患者绑定医生参数
 * @author: zkp
 * @date: 2021/10/16
 */

@Data
public class ChangeBindDoctorRequest {

    private Long changeDoctorId;

    private Long toBindDoctorId;

    private List<Long> patientIds;

    private Long timestamp;

}
