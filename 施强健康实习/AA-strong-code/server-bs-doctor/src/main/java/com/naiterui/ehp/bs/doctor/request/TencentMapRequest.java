package com.naiterui.ehp.bs.doctor.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/7 15:46
 */
@Data
public class TencentMapRequest {
    @ApiModelProperty(value = "城市名")
    private String region;
    @ApiModelProperty(value = "搜索关键字")
    private String keyword;
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;
    @ApiModelProperty(value = "每页数量")
    private Integer pageSize = 20;
}
