package com.naiterui.ehp.bs.doctor.vo;

import com.drstrong.health.common.sensitive.annotation.SensitiveIdCard;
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
public class BankCardInfoVO implements Serializable {

    @ApiModelProperty("医生银行卡Id（编辑时）")
    private Long bankCardId;
    @ApiModelProperty("医生Id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @SensitiveIdCard
    @ApiModelProperty("医生证件号")
    private String doctorIdCard;
    @ApiModelProperty("银行卡用户名")
    private String name;
    @SensitiveIdCard
    @ApiModelProperty("银行卡证件号")
    private String idCard;
    @ApiModelProperty("银行卡类型（0：本人卡，1：亲属卡）")
    private Integer cardType;
    @ApiModelProperty("银行Id")
    private Integer bankId;
    @ApiModelProperty("银行名称")
    private String bankName;
    @ApiModelProperty("支行信息")
    private String branch;
    @ApiModelProperty("银行卡号")
    private String bankNum;
    @ApiModelProperty("提示语")
    private String cuePhrases;
}