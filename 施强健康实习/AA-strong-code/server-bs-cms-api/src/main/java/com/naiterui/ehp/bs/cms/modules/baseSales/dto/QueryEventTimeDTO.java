package com.naiterui.ehp.bs.cms.modules.baseSales.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2023/2/15
 */
@Data
public class QueryEventTimeDTO {

    @ApiModelProperty("基础销售额类型")
    private Integer salesType;

    @ApiModelProperty("erp编号集合")
    private List<String> erpIdList;

    @ApiModelProperty("部门编号集合")
    private List<Long> deptIdList;

    @ApiModelProperty("开始时间")
    private String startDate;

    @ApiModelProperty("结束时间")
    private String endDate;

}
