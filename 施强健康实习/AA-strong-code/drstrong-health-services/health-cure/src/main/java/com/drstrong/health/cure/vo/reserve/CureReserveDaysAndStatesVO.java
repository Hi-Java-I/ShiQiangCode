package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName CureReserveDaysAndStatesVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/8/19 20:08
 */
@Data
public class CureReserveDaysAndStatesVO implements Serializable {
    @ApiModelProperty("复诊日期")
    private String reserveDate;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty(value = "预约状态颜色 0：灰色 1：绿色")
    private Integer reserveStateColor;
}
