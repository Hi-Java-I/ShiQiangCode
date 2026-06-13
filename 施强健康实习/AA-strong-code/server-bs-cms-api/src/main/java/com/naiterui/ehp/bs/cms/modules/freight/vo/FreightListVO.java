package com.naiterui.ehp.bs.cms.modules.freight.vo;

import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2021/1/13
 * @Description:
 */
@Data
@ApiModel(description = "配送费首页列表")
public class FreightListVO implements Serializable {
    private static final long serialVersionUID = 4888199663404648039L;
    
    @ApiModelProperty("药房/药店Id")
    private Long wpId;
    @ApiModelProperty("药房0，三方药店1")
    private Integer wpType;
    @ApiModelProperty("药房/药店名")
    private String wpName;
    @ApiModelProperty("默认配送费")
    @Fen2Yuan
    private Integer defaultFreightPrice;
    @ApiModelProperty("阈值")
    @Fen2Yuan
    private Integer freeShippingPrice;
}