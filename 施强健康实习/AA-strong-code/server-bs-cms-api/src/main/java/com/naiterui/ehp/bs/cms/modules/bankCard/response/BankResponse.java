package com.naiterui.ehp.bs.cms.modules.bankCard.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@ApiModel(description = "银行信息")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankResponse implements Serializable {

    private static final long serialVersionUID = 3364263899704187182L;
    @ApiModelProperty("银行Id")
    private Long bankId;
    @ApiModelProperty("银行编码")
    private String bankCode;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("银行ICON")
    private String bankIcon;

}