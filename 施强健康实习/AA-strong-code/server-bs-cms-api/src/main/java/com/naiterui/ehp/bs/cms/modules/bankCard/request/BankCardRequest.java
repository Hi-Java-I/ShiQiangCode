package com.naiterui.ehp.bs.cms.modules.bankCard.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 银行卡管理入参
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/10/26
 */
@Data
@ApiModel(description = "银行卡管理入参")
public class BankCardRequest {

    private static final long serialVersionUID = 6882299310533695404L;
    @ApiModelProperty("医生Id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("银行卡类型（0：本人卡，1：亲属卡）")
    private Integer cardType;
    @ApiModelProperty("开户姓名")
    private String name;
    @ApiModelProperty("开户银行Id")
    private Integer bankId;
    @ApiModelProperty("银行卡号")
    private String bankNum;

    @ApiModelProperty(value = "当前页码")
    private Integer pageNo;
    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;
    @ApiModelProperty("绑卡开始时间")
    private Date createdAtFrom;
    @ApiModelProperty("绑卡结束时间")
    private Date createdAtTo;


    public Integer getPageNo() {
        return pageNo > 0 ? (pageNo - 1) * pageSize : 0;
    }
}