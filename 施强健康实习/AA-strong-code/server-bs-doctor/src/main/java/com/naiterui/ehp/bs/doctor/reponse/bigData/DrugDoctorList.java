package com.naiterui.ehp.bs.doctor.reponse.bigData;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/24
 */
@Data
@ApiModel("大数据-用药榜单")
public class DrugDoctorList {

    @ApiModelProperty("SKU ID")
    private Long skuId;

    @ApiModelProperty("skuCode")
    private String skuCode;

    @ApiModelProperty("SKU名字")
    private String skuName;

    @ApiModelProperty("医生名字")
    private String doctorName;

    @ApiModelProperty("数量")
    private BigDecimal num;

}
