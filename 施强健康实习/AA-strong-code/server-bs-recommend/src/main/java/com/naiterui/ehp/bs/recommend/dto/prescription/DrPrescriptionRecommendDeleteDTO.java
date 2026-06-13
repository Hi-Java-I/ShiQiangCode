package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author xushaohua
 */
@ApiModel(value = "删除医生推荐处方请求类")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrPrescriptionRecommendDeleteDTO implements Serializable {

    private static final long serialVersionUID = 1;

    @NotNull(message = "ID不能为空")
    @ApiModelProperty(value = "ID")
    private Long prescriptionRecommendId;

}
