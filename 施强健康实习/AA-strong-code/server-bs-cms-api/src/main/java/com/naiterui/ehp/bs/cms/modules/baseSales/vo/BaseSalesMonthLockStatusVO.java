package com.naiterui.ehp.bs.cms.modules.baseSales.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/2/16
 */
@Data
public class BaseSalesMonthLockStatusVO {

    @ApiModelProperty(value = "日期")
    private String queryDate;

    @ApiModelProperty(value = "日期状态")
    private String dateState;

    @ApiModelProperty(value = "数据量")
    private Integer dateNum;

}
