package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 银行卡信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@ApiModel(description = "医生银行卡信息")
public class InnerBankCardInfoVO extends BankCardInfoVO {

    @ApiModelProperty("医生证件号")
    private String doctorIdCard;
    @ApiModelProperty("银行卡证件号")
    private String idCard;
}