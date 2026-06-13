package com.naiterui.ehp.bs.cms.modules.freight.vo;

import io.swagger.annotations.ApiModel;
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
@ApiModel(description = "配送费首页数据")
public class FreightListResultVO implements Serializable {

    private static final long serialVersionUID = 8004006060663167090L;
    
    @ApiModelProperty("订单金额买多少包邮")
    private Integer totalOrderShippingPrice;
    @ApiModelProperty("药店邮费列表")
    private List<FreightListVO> freightList;
}