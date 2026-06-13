package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 银行卡信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@ApiModel(description = "医生银行卡信息")
public class BankCardInfoH5VO implements Serializable {

    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("医生证件号")
    private String doctorIdCard;
    @ApiModelProperty("银行卡用户名")
    private String name;
    @ApiModelProperty("银行卡号")
    private String bankCardNum;
    @ApiModelProperty("银行名称")
    private String bankName;
}