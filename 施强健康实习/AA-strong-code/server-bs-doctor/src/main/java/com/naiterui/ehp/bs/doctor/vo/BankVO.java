package com.naiterui.ehp.bs.doctor.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(description = "银行信息")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankVO implements java.io.Serializable {

    private static final long serialVersionUID = 2123042882194610669L;
    @ApiModelProperty("银行Id")
    private Long bankId;
    @ApiModelProperty("银行编码")
    private String bankCode;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("银行ICON")
    private String bankIcon;
    @ApiModelProperty("银行卡背景色")
    private String color;

}