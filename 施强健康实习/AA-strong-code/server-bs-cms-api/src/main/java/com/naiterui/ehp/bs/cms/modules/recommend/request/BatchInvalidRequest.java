package com.naiterui.ehp.bs.cms.modules.recommend.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "批量使用/不使用")
@Accessors(chain = true)
public class BatchInvalidRequest {

    @ApiModelProperty(value = "推荐处方ID列表")
    @NotNull(message = "推荐处方ID列表不能为空")
    List<Long> preIds;

    @ApiModelProperty("作废状态：0:正常 1:作废")
    @NotNull(message = "使用状态不能为空")
    private Integer invalid;
}
