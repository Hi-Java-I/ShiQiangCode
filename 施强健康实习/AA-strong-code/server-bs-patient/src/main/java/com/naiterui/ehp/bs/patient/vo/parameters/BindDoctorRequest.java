package com.naiterui.ehp.bs.patient.vo.parameters;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/28 10:52
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BindDoctorRequest implements Serializable {

    private Long ucDoctorId;

    private Long ucPatientId;

    private Integer bindSource;

    private Integer bindBusinessType;

    private Boolean priceFree = Boolean.FALSE;

    private Integer consultType;
}
