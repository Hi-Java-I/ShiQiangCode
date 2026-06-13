package com.naiterui.ehp.bs.patient.vo.parameters;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.domain.Patient;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 患者绑定医生参数
 * @author: zkp
 * @date: 2021/10/16
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BindDoctorVO {

    private Long ucUserId;

    private String unionId;

    private String openId;

    private Integer agencyId;

    private Long doctorId;

    private Long ucDoctorId;

    private Integer bindSource;

    private Patient patient;

    private Long patientId;

    private Boolean isCallbackBind = Boolean.FALSE;

    private String remarks;

    private Long teamId;

    private Boolean isScanCallbackFlag = Boolean.FALSE;

    private Integer bindBusinessType;

    private Boolean priceFree = Boolean.FALSE;

    private Integer consultType;

}
