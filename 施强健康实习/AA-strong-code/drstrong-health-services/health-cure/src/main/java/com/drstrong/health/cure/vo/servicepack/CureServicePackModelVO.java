package com.drstrong.health.cure.vo.servicepack;

import com.drstrong.health.common.annotation.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 服务包字典详情
 * @author xialiang
 * @Description
 * @date Created in 10:44 2021/9/7
 */
@Data
@ApiModel
public class CureServicePackModelVO {

    @ApiModelProperty("服务包id")
    private Long id;
    /**
     * 服务包名称
     */
    @ApiModelProperty("服务包名称")
    private String name;
    /**
     * 服务包价格
     */
    @ApiModelProperty("服务包价格")
    @Fen2Yuan
    private Integer price;
    /**
     * 是否已购买
     * 0 已购买
     * 1 未购买
     */
    @ApiModelProperty("是否已购买")
    private Integer paid;
    /**
     * 服务包描述
     */
    @ApiModelProperty("服务包描述")
    private String description;
}
