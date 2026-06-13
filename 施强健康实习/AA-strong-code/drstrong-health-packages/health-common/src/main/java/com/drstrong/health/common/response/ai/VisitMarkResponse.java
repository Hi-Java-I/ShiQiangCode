package com.drstrong.health.common.response.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("拜访打标")
public class VisitMarkResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("标签代码")
    private String code;

    @ApiModelProperty("常规")
    private String final_label;

    @ApiModelProperty("推理")
    private String reasoning;


}
