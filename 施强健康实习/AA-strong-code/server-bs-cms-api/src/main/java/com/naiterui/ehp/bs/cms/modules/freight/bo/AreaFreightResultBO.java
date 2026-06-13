package com.naiterui.ehp.bs.cms.modules.freight.bo;

import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@Data
@ApiModel(description = "区域配送费")
public class AreaFreightResultBO {
    @NotEmpty(message = "区域不能为空")
    @ApiModelProperty(value = "区域Id")
    private AreaBO area;

    @Fen2Yuan
    @NotNull(message = "区域邮费不能为空")
    @ApiModelProperty(value = "邮费(分)")
    private Integer freightPrice;
}