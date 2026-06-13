package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author devjys
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatePrivateGroupDTO extends CreateGroupDTO{

    @NotNull
    @ApiModelProperty(value = "医生ID，",required = true)
    private Long doctorId;

    @NotNull
    @ApiModelProperty(value = "医生Name，",required = true)
    private String doctorName;

    @Override
    public String toString() {
        String dto = super.toString();
        return "CreatePrivateGroupDTO{" +
                "doctorId=" + doctorId +
                ", doctorName='" + doctorName + '\'' +
                '}'
                + " " + dto;
    }
}
