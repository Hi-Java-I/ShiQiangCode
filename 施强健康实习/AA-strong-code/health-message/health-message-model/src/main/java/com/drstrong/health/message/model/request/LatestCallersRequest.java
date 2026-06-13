package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

@Data
@Accessors(chain = true)
public class LatestCallersRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户中心ID")
    @NotEmpty(message = "用户中心ID不能为空")
    private Set<Long> ucUserIds;

    @ApiModelProperty(value = "用户类型 1患者、2医生、3销售bd、4医生助手")
    @NotNull(message = "用户类型不能为空")
    private Integer accountType;

    @ApiModelProperty("基准时间戳 毫秒 必传")
    @NotNull(message = "基准时间戳不能为空")
    private Long baseTime;
}
