package com.drstrong.health.common.vo.team;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("团队数据明细集合出参")
public class TeamDataInfoListResponse {

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "总数")
    private BigDecimal count = BigDecimal.ZERO;

    @ApiModelProperty(value = "环比")
    private BigDecimal QOQ;

    @ApiModelProperty(value = "环比Str")
    private String QOQStr;

    @ApiModelProperty(value = "数据与数量集合")
    private List<DateAndNumListResponse> dateAndNumList;

    public String getQOQStr() {
        return Optional.ofNullable(QOQ).map(o -> String.format("%s%%", o.abs().toString())).orElse(StrUtil.EMPTY);
    }
}
