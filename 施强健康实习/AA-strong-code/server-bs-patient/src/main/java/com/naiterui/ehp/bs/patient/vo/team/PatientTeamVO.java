package com.naiterui.ehp.bs.patient.vo.team;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class PatientTeamVO implements Serializable {

    private static final long serialVersionUID = 8814759429860905292L;

    /**
     * 是否绑定团队其他医生
     */
    private Boolean bindTeamOtherDoctor;


    /**
     * 是否存在医生团队
     */
    private Boolean existDoctorTeam;


}
