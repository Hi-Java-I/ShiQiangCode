package com.drstrong.health.common.response.cure;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/10/29 20:55
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生全局咨询费 响应值")
public class GlobalConsultFeeResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("咨询费ID")
    private Long consultFeeConfigId;
    @ApiModelProperty("收费金额，单位为：元")
    private Long charge;
    @ApiModelProperty("问诊对话次数(-1表示无限次)")
    private Long times;
    @ApiModelProperty("问诊时长，图文咨询单位为：小时，电话咨询单位为：分钟")
    private Long duration;
    @ApiModelProperty("服务类型 0-图文咨询,2-电话咨询")
    private Integer serviceType;
    @ApiModelProperty("配置状态 0-未启用,1-启用")
    private Integer configStatus;
}
