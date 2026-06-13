package com.naiterui.ehp.bs.cms.modules.bankCard.dto;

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
public class BankCardDTO implements Serializable {

    private static final long serialVersionUID = 6882299310533695404L;
    @ApiModelProperty("医生银行卡Id")
    private Long bankCardId;
    @ApiModelProperty("医生Id")
    private Long doctorId;
    @ApiModelProperty("医生用户Id")
    private Long doctorUcUserId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("执业医院")
    private String hospitalName;
    @ApiModelProperty("银行卡类型（0：本人卡，1：亲属卡）")
    private Integer cardType;
    @ApiModelProperty("银行卡类型描述")
    private String cardTypeStr;
    @ApiModelProperty("开户姓名")
    private String name;
    @ApiModelProperty("开户人证件号")
    private String idCard;
    @ApiModelProperty("开户银行")
    private String bankName;
    @ApiModelProperty("支行信息")
    private String branch;
    @ApiModelProperty("银行卡号")
    private String bankNum;
    @ApiModelProperty("绑定销售姓名")
    private String bdName;
    @ApiModelProperty("绑定销售")
    private String bd;
    @ApiModelProperty("绑定销售ERPID")
    private String erpId;
    @ApiModelProperty("销售所属部门")
    private String bdDept;
    @ApiModelProperty("绑卡时间")
    private Date createdAt;
    @ApiModelProperty("更新时间")
    private Date changedAt;
    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;
    @ApiModelProperty("意愿认证状态")
    private Integer auditStatus;
    @ApiModelProperty("财务状态")
    private Integer taxStatus;
}