package com.naiterui.ehp.bs.cms.modules.oms.vo;

import lombok.Data;

@Data
public class InitEvaluationTempReceiveVO {

    private Long consultId;

    private Long doctorId;

    private Long ucDoctorId;

    private Long patientId;

    private Long ucPatientId;

    private String doctorName;

    private String patientName;

    private String patientNickName;

    // private Integer agencyId;

}
