package com.drstrong.health.common.vo.team;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("时间与名字集合")
public class DateAndNameListResponse {

    @ApiModelProperty(value = "名字")
    private String name;

    @ApiModelProperty(value = "数量")
    private BigDecimal num = BigDecimal.ZERO;

    @ApiModelProperty(value = "环比")
    private BigDecimal QOQ;

    @ApiModelProperty(value = "环比str")
    private String QOQStr;

    public DateAndNameListResponse(String name, BigDecimal num) {
        this.name = name;
        this.num = num;
    }

    public DateAndNameListResponse(String name, BigDecimal num, BigDecimal QOQ) {
        this.name = name;
        this.num = num;
        this.QOQ = QOQ;
    }

    public String getQOQStr() {
        return Optional.ofNullable(QOQ).map(o -> String.format("%s%%", o.abs().toString())).orElse(StrUtil.EMPTY);
    }
}
