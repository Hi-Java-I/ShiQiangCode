package com.naiterui.ehp.bs.cms.modules.baseSales.request;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Optional;

/**
 * @author liping
 * @since 2023/2/20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ExportLeaderBaseSalesRequest extends ExportPersonalBaseSalesRequest {

    @ApiModelProperty(value = "部门编号")
    private String deptCode;

    @ApiModelProperty(value = "部门名")
    private String deptName;

    public String getDeptCode() {
        return Optional.ofNullable(deptCode).map(l -> deptCode.toUpperCase()).orElse(CharSequenceUtil.EMPTY);
    }

}