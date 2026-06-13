package com.naiterui.ehp.bs.cms.modules.baseSales.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/2/16
 */
@Data
public class ImportBaseSalesExcelRequest {

    @ApiModelProperty(value = "导入批次号", required = true)
    private String excelBatchId;

    @ApiModelProperty(value = "导入月份", required = true)
    private String date;

}
