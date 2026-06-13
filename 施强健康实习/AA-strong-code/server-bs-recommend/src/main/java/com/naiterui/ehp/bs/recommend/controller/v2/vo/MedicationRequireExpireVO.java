package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2022/11/5 20:30
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(description = "续方申请失效VO")
public class MedicationRequireExpireVO {

    @ApiModelProperty(value = "是否失效，0否1是")
    private Integer expire;

    @ApiModelProperty(value = "错误提示")
    private String msg;
}
