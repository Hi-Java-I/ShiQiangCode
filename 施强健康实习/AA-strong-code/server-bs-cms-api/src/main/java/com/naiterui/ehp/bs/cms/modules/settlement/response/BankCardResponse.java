package com.naiterui.ehp.bs.cms.modules.settlement.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/13 19:10
 */
@Data
@ApiModel(value = "BankCardResponse", description = "银行卡信息响应体")
public class BankCardResponse implements Serializable {
    private static final long serialVersionUID = 7262207257152281188L;
    @ApiModelProperty("银行卡类型 0 本人卡")
    private Integer cardType;
    @ApiModelProperty("银行卡类型描述")
    private String cardTypeStr;
    @ApiModelProperty("银行卡姓名")
    private String name;
    @ApiModelProperty("银行")
    private String bankName;
    @ApiModelProperty("开户行")
    private String branch;
    @ApiModelProperty("银行卡号")
    private String bankCardNum;
    @ApiModelProperty("绑定时间")
    private Date createdAt;
}
