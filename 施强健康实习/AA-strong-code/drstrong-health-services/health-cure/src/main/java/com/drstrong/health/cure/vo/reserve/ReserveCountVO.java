package com.drstrong.health.cure.vo.reserve;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/6
 */
@Data
public class ReserveCountVO {

    @ApiModelProperty(value = "待联系数量")
    private Integer toBeContactedCount;

    @ApiModelProperty(value = "已联系数量")
    private Integer contactedCount;

    @ApiModelProperty(value = "已取消数量")
    private Integer cancelledCount;

}
