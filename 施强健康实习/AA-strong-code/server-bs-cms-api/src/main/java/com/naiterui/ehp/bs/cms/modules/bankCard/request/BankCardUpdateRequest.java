package com.naiterui.ehp.bs.cms.modules.bankCard.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改银行卡入参
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@ApiModel(description = "银行卡管理入参")
public class BankCardUpdateRequest implements Serializable {

    private static final long serialVersionUID = 6882299310533695404L;
    @ApiModelProperty("医生银行卡Id（编辑时）")
    private Long bankCardId;
    @ApiModelProperty("银行卡类型（0：本人卡，1：亲属卡）")
    private Integer cardType;
    @ApiModelProperty("医生Id")
    private Long doctorId;
    @ApiModelProperty("银行卡姓名")
    private String name;
    @ApiModelProperty("银行卡证件号")
    private String idCard;
    @ApiModelProperty("银行Id")
    private Long bankId;
    @ApiModelProperty("支行信息")
    private String branch;
    @ApiModelProperty("银行卡号")
    private String bankNum;
    @ApiModelProperty("操作人ID")
    private Long operateId;
    @ApiModelProperty("操作人姓名")
    private String operateName;
}