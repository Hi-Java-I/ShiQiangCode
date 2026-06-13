package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 联合用药request
 *
 * @author zhangzhenwu
 */
@Data
public class UnionUseDrugReq {

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("协定方编码列表")
    private List<String> prescriptionSns;

    @ApiModelProperty("联合用药列表")
    private List<UnionDrugCommonReq> unionUseDrugList;

    @ApiModelProperty(value = "操作人id")
    private Long operatorId;

    @ApiModelProperty("当前操作的联合用药列表ID")
    private Long unionUseDrugId;

}
