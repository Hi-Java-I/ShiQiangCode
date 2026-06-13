package com.drstrong.health.datasync.constants.domain.model.supervision.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author huangpeng
 * @description OnlineOrderRequest
 * @since 2024/6/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("在线处方订单请求对象")
public class OnlineOrderRequest implements Serializable {

    @ApiModelProperty("机构唯一号")
    private String organID;

    @ApiModelProperty("监管平台机构ID")
    private String unitID;

    @ApiModelProperty("机构名称")
    private String organName;

    @ApiModelProperty("处方对应的复诊ID")
    private String bussID;

    @ApiModelProperty("处方编号")
    private String recipeUniqueID;

    @ApiModelProperty("处方编号")
    private String recipeID;

    @ApiModelProperty("处方核销方式（配送方式或自动失效）")
    private String deliveryType;

    @ApiModelProperty("上传时间")
    private Date updateTime;
}
