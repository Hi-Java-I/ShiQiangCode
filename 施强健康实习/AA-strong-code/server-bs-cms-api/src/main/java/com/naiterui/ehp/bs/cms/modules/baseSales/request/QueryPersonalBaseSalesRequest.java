package com.naiterui.ehp.bs.cms.modules.baseSales.request;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Optional;

/**
 * @author liping
 * @since 2023/2/10
 */
@Data
public class QueryPersonalBaseSalesRequest {

    @ApiModelProperty(value = "当前页码", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "查询月份", required = true)
    private String queryDate;

    @ApiModelProperty(value = "员工名")
    private String staffName;

    @ApiModelProperty(value = "员工ERP编号")
    private String erpId;

    public String getErpId() {
        return Optional.ofNullable(erpId).map(l -> erpId.toUpperCase()).orElse(CharSequenceUtil.EMPTY);
    }

}
