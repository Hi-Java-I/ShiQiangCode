package com.naiterui.ehp.bs.cms.modules.bankCard.response;

import com.drstrong.health.common.sensitive.annotation.SensitiveBankCard;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 银行卡信息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@ApiModel(description = "医生银行卡信息")
public class BankCardResponse implements Serializable {

    private static final long serialVersionUID = 6882299310533695404L;
    @ApiModelProperty("医生银行卡Id")
    private Long bankCardId;
    @ApiModelProperty("医生Id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("执业医院")
    private String hospitalName;
    @ApiModelProperty("银行卡类型描述")
    private String cardTypeStr;
    @ApiModelProperty("开户姓名")
    private String name;
    @ApiModelProperty("开户银行")
    private String bankName;
    @SensitiveBankCard
    @ApiModelProperty("银行卡号")
    private String bankNum;
    @ApiModelProperty("绑定销售")
    private String bd;
    @ApiModelProperty("销售所属部门")
    private String bdDept;
    @ApiModelProperty("绑卡时间")
    private Date createdAt;
    @ApiModelProperty("更新时间")
    private Date changedAt;
}