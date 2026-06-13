package com.naiterui.ehp.bs.cms.modules.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 银行卡VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(description = "医生银行卡信息")
public class BankCardVO implements java.io.Serializable {

    private static final long serialVersionUID = 5494052897993256957L;
    @ApiModelProperty("医生银行卡Id")
    private Long bankCardId;
    @ApiModelProperty("医生Id")
    private Long doctorId;
    @ApiModelProperty("银行卡用户名=医生姓名")
    private String name; // 用户名
    @ApiModelProperty("银行名称")
    private String bankName;  // 银行名称
    @ApiModelProperty("银行代码")
    private String bankCode;  // 银行业务代码
    @ApiModelProperty("支行信息")
    private String branch;// 银行卡支行信息
    @ApiModelProperty("银行卡号，后四位可见")
    private String shortNum;// 银行卡号，设置只返回尾号4位
    @ApiModelProperty("完整银行卡号")
    private String longNum;// 银行卡号,不含隐藏符
    @ApiModelProperty("银行icon")
    private String icon;
    @ApiModelProperty("银行卡背景色")
    private String color;

    private Integer isDefault;// 是否默认银行卡 0：否；1：是

}