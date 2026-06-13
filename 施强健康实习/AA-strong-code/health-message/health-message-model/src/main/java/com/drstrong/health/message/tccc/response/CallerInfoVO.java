package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/25
 */
@Data
@ApiModel("呼叫人信息VO")
@AllArgsConstructor
public class CallerInfoVO {

    @ApiModelProperty("主叫方id，如果有")
    private Long callerId;

    @ApiModelProperty("主叫方ucUserId，如果有")
    private Long callerUcUserId;

    @ApiModelProperty("主叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer callerType;

    @ApiModelProperty("主叫方姓名")
    private String callerName;

    @ApiModelProperty("扩展信息")
    private Map<String, Object> extendInfo;
}
