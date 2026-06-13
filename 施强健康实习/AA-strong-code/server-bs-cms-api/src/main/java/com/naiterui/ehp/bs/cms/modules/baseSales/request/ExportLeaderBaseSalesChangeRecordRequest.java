package com.naiterui.ehp.bs.cms.modules.baseSales.request;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Optional;

/**
 * @author liping
 * @since 2023/2/28
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ExportLeaderBaseSalesChangeRecordRequest extends ExportPersonalBaseSalesChangeRecordRequest {

    @ApiModelProperty(value = "部门编号", required = true)
    private String deptCode;

    public String getDeptCode() {
        return Optional.ofNullable(deptCode).map(l -> deptCode.toUpperCase()).orElse(CharSequenceUtil.EMPTY);
    }

}
