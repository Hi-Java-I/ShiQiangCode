package com.naiterui.ehp.bs.cms.modules.user.bo.record;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/20
 * @Description:
 */
@Data
public class ModifyReson {
    private Long id;
    private String value;
    @ApiModelProperty("审核类型（ 1：认证 2：备案）")
    private Integer auditType;
}