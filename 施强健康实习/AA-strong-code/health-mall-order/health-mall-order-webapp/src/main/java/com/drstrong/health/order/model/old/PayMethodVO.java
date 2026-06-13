package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * 支付方式信息
 *
 * @Author zhouyanxin
 * @Date 2019/1/11 下午5:33
 * @Version 1.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@ApiModel(value = "PayMethodVO", description = "支付方式")
public class PayMethodVO {

    @ApiModelProperty(value = "支付方式Id")
    private Long id;

    @ApiModelProperty(value = "支付方式名称")
    private String name;

    @ApiModelProperty(value = "支付方式说明提示")
    private String tips;

}