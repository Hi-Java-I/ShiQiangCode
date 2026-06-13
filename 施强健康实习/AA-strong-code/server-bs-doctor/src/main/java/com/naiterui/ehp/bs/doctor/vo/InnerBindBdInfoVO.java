package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liping
 * @since 2023/7/31
 */
@Data
@ApiModel(description = "医生绑定的BD信息")
public class InnerBindBdInfoVO implements Serializable {

    private static final long serialVersionUID = -3439169725328431793L;

    private Long bdUcUserId;

    private Long bdId;

    private Long doctorId;

    private Long ucDoctorId;

    private String bdName;

    private Long daUcUserId;

}
