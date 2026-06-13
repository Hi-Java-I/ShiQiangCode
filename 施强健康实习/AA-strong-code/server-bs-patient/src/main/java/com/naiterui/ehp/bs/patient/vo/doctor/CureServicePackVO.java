package com.naiterui.ehp.bs.patient.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:21 2021/9/8
 */
@ApiModel(value = "CureServicePackVO", description = "服务包信息")
@Data
@Builder
public class CureServicePackVO {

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
