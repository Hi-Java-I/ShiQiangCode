package com.naiterui.ehp.bs.cms.modules.recommend.vo.sub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "用法用量")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usage implements Serializable {
    private static final long serialVersionUID = -1664377017127865762L;
    @ApiModelProperty(value = "用药方式：内服 外敷")
    @NotBlank(message = "用药方式不能为空")
    private String mode;
    @ApiModelProperty(value = "贴数")
    @NotNull(message = "贴数不能为空")
    @Min(1)
    private Integer postsNum;
    @ApiModelProperty(value = "服用方式")
    @NotBlank(message = "服用方式不能为空")
    private String takeMode;
    @ApiModelProperty(value = "服用时间")
    @NotBlank(message = "服用时间不能为空")
    private String takeTime;
}
