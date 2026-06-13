package com.naiterui.ehp.bs.recommend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zkp
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LatestPrescriptionDoctorDTO implements Serializable {

    private static final long serialVersionUID = -1527593326638755167L;

    private Long id;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生归属
     */
    private Integer agencyId;

    private Long ucUserId;



}
