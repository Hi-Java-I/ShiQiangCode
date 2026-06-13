package com.naiterui.ehp.bs.cms.modules.wms.vo;

import java.util.List;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/6/23 16:37
 * @since 1.0.0
 */
@Builder
@Data
public class UsageUnitVO {

    @ApiModelProperty(value = "用药周期单位")
    private List<String> dosageCycleUnits;

    @ApiModelProperty(value = "用药单位")
    private List<String> eachDoseUnits;

    @ApiModelProperty(value = "用药时间")
    private List<String> usageTimes;

    @ApiModelProperty(value = "用药方式")
    private List<String> usageMethods;
}
