package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @ClassName: CmsOrderLogInfoVO
 * @Author:fant
 * @Description: cms日志信息
 * @Date:Create in 11:07 2021/12/29
 * @version: V1.0
 */
@Data
@ApiModel("cms订单详情日志信息对象")
public class CmsOrderLogInfoVO implements Serializable {
    private static final long serialVersionUID = 8078787885698083759L;

    @ApiModelProperty("操作状态")
    private Integer operateStatus;

    @ApiModelProperty("操作人id")
    private Long userId;

    @ApiModelProperty("操作人名称")
    private String userName;

    @ApiModelProperty("操作时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createAt;

    @ApiModelProperty("备注")
    private String remark;
}
