package com.naiterui.ehp.bs.cms.modules.freight.vo;

import com.naiterui.ehp.bs.cms.modules.freight.bo.AreaFreightBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@Data
@ApiModel(description = "配送费设置保存")
public class AreaFreightVO implements Serializable {
    private static final long serialVersionUID = -962188128136891058L;
    
    @NotNull(message = "药房/药店Id不能为空")
    @ApiModelProperty(value = "药房/药店Id")
    private Long wpId;
    
    @NotNull(message = "药房/药店类型不能为空")
    @ApiModelProperty(value = "药房0，三方药店1")
    private Integer wpType;

    @NotNull(message = "满多少包邮不能为空")
    @ApiModelProperty(value = "满多少包邮(分)")
    private Integer freeShippingPrice;

    @NotEmpty(message = "配送区域邮费设置不能为空")
    @ApiModelProperty(value = "配送区域邮费")
    @Valid
    private List<AreaFreightBO> areaFreightList;
}