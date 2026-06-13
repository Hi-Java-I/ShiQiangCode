package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "确认中医处方对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicinePrescriptionConfirmVO implements Serializable {
    private static final long serialVersionUID = -8230925970055686006L;
    @ApiModelProperty(value = "医生ID")
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @ApiModelProperty(value = "处方ID")
    @NotNull(message = "处方ID不能为空")
    private Long recomId;
    /*@ApiModelProperty(value = "病历ID")
    @NotBlank(message = "病历ID不能为空")
    private String recordId;*/
    @ApiModelProperty(value = "是否强制推荐")
    @NotNull(message = "是否强制推荐不能为空")
    private Boolean force;
}
