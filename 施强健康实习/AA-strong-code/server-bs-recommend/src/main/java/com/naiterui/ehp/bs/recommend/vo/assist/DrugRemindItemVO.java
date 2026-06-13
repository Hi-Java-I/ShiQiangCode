package com.naiterui.ehp.bs.recommend.vo.assist;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author gaoliangliang
 * @date 2019-06-19 15:03
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "药品提醒明细")
public class DrugRemindItemVO {

    @ApiModelProperty(value = "时间，小时数")
    private Integer hour;
    @ApiModelProperty(value = "时间，分钟数")
    private Integer minite;
    @ApiModelProperty(value = "是否生效")
    private Boolean valid;
}
