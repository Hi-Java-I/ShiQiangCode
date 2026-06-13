package com.naiterui.ehp.bs.cms.modules.bigData.request;

import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("处方有效率 大数据表查询")
public class DataAnalyseEffectivenessRequest extends PageParamsVO {

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断类型")
    private Integer diagnosisType;

    @ApiModelProperty("sku_id （药品id）")
    private Long skuId;

    @ApiModelProperty("sku_code （sku_编号）（药品编号）")
    private String skuCode;

    @ApiModelProperty("sku_name （SKU名称）（药品名称）")
    private String skuName;

    @ApiModelProperty("诊断ID list")
    private Set<Long> diagnosisIdList;

}
