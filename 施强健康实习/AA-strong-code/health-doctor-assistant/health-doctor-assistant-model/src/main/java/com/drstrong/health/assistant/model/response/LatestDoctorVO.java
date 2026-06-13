package com.drstrong.health.assistant.model.response;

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
public class LatestDoctorVO implements Serializable {

    private static final long serialVersionUID = -1527593326638755167L;


    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生名称
     */
    private String doctorName;

    /**
     * 医患群组id
     */
    private String groupId;


    /**
     * 医生归属
     */
    private Integer agencyId;


    /**
     * 诊费
     */
    private Integer charge;


    /**
     * 问诊状态，未问诊返回null
     */
    private Integer consultStatus;
}
