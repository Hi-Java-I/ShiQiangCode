package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CombinationPrescriptionInfoDTO {

    @ApiModelProperty("推荐方编号")
    private String combinationSn;

    @ApiModelProperty("推荐方名称")
    private String combinationPrescriptionName;

    @ApiModelProperty("有效状态 0-无效 1-有效")
    private Integer efficientStatus;

    @ApiModelProperty("使用状态:0-未使用(自动),1-使用(自动),2-未使用(手动),3-使用(手动)")
    private Integer useState;

    /**
     * @link {com.drstrong.health.product.model.enums.ProductTypeEnum}
     */
    @ApiModelProperty("药品类型（1协定方，5健康用品，7中西药品")
    private Integer medicationType;

    @ApiModelProperty("药品编码")
    private String medicineCode;

    @ApiModelProperty("药品数量")
    private Integer medicineNum;


}
