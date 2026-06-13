package com.drstrong.health.common.vo.team;

import cn.hutool.core.date.DateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("数据与时间集合")
public class DateAndNumListResponse {

    @ApiModelProperty(value = "时间")
    private String time;

    @ApiModelProperty(value = "数量")
    private BigDecimal num = BigDecimal.ZERO;

    public String getTime() {
        try {
            DateTime dateTime = new DateTime(time);
            return String.format("%s/%s", dateTime.monthBaseOne(), dateTime.dayOfMonth());
        } catch (Exception e) {
            return time;
        }
    }
}
