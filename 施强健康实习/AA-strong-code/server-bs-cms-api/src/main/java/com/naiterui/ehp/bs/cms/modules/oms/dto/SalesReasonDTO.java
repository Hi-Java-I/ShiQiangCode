package com.naiterui.ehp.bs.cms.modules.oms.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel("售后原因传输DTO")
@Data
public class SalesReasonDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "售后原因", required = true)
    @NotNull
    private Integer salesSelection;

    @ApiModelProperty("备注说明")
    @Length(max = 1000, message = "备注说明长度超过1000")
    private String salesReason;
}
