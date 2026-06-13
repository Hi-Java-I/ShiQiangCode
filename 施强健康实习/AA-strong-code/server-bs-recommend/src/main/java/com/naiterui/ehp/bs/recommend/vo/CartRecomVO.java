package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: zkp
 * @Date: 2021/6/1
 */
@Data
@Builder
@ApiModel(value = "处方信息")
public class CartRecomVO {

    @ApiModelProperty(value = "处方ID")
    private Long id;

    private String serialNumber;

    @ApiModelProperty(value = "处方医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "处方状态( 0:失效, 1:正常)")
    private Integer status;

    @ApiModelProperty(value = "失效日期")
    private Date expiredTime;
}