package com.naiterui.ehp.bs.doctor.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 银行卡修改添加入参
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/26
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BankCardRequest {

    @ApiModelProperty("医生银行卡Id（编辑时）")
    private Long bankCardId;
    @ApiModelProperty("银行卡类型（0：本人卡，1：亲属卡）")
    private Integer cardType = 0;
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
