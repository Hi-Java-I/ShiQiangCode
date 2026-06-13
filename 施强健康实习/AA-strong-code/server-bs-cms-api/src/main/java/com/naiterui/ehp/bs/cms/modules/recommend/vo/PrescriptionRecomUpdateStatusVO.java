package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "推荐方上下架VO")
@Data
public class PrescriptionRecomUpdateStatusVO implements Serializable {

    private static final long serialVersionUID = -939528026424092344L;
    @NotNull(message = "ID不能为空")
    @ApiModelProperty(value = "ID")
    private Long id;
    @NotNull(message = "状态不能为空")
    @ApiModelProperty(value = "操作状态：0 使用 1 不使用")
    private Integer status;

}
