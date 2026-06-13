package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024/6/11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperationPrescriptionFailVO {

    @ApiModelProperty(value = "推荐处方ID")
    public Long id;

    @ApiModelProperty(value = "推荐处方名称")
    public String name;

    @ApiModelProperty(value = "失败原因")
    public String failReason;
}
