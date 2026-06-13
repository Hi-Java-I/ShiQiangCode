package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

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
    private String name;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("银行代码")
    private String bankCode;
    @ApiModelProperty("支行信息")
    private String branch;
    @ApiModelProperty("银行卡号，后四位可见")
    private String shortNum;
    @ApiModelProperty("完整银行卡号")
    private String longNum;
    @ApiModelProperty("银行icon")
    private String icon;
    @ApiModelProperty("银行卡背景色")
    private String color;
    @ApiModelProperty("银行卡类型（0：本人卡，1：亲属卡）")
    private Integer cardType;
    @ApiModelProperty("绑定时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdAt;

    @ApiModelProperty("是否默认银行卡 0：否；1：是")
    private Integer isDefault;

    @ApiModelProperty("是否模式二医生")
    private Boolean incomeModelTwo;
}