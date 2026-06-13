package com.naiterui.ehp.bs.cms.modules.freight.vo;

import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import com.naiterui.ehp.bs.cms.modules.freight.bo.AreaFreightResultBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2021/1/13
 * @Description:
 */
@Data
public class AreaFreightResultVO implements Serializable {
    private static final long serialVersionUID = 4240589240795078445L;
    
    @ApiModelProperty(value = "药房/药店Id")
    private Long wpId;

    @ApiModelProperty(value = "药房0，三方药店1")
    private Integer wpType;

    @Fen2Yuan
    @ApiModelProperty(value = "满多少包邮(分)")
    private Integer freeShippingPrice;

    @ApiModelProperty(value = "配送区域邮费")
    private List<AreaFreightResultBO> areaFreight;
    
}