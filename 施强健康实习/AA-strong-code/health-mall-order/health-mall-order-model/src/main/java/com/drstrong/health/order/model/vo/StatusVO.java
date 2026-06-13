package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: StatusVO
 * @Author:fant
 * @Description: 筛选状态
 * @Date:Create in 20:28 2021/12/30
 * @version: v1.0
 */
@Data
@ApiModel("筛选状态")
public class StatusVO implements Serializable {
    private static final long serialVersionUID = 5241670300639314151L;
    /**
     * 状态码
     */
    @ApiModelProperty("状态码")
    private Integer code;
    /**
     * 值名称
     */
    @ApiModelProperty("值名称")
    private String value;
    /**
     * 图片，一般为空
     */
    @ApiModelProperty("图片，一般为空")
    private String url;
}
