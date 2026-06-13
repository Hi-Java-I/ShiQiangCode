package com.naiterui.ehp.bs.cms.modules.user.bo.record;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/16
 * @Description:
 */
@Data
@ApiModel(value = "ExistFailureReasonsBO",description = "认证备案未通过原因VO")
public class ExistFailureReasonsBO {
    @ApiModelProperty(value = "未通过原因id,编辑使用")
    private Long id;
    @ApiModelProperty(value = "未通过原因")
    private String value;
}