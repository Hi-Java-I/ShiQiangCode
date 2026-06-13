package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 职业女性触达
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WomenReachRequestMqMsg extends BaseMessage {

    @ApiModelProperty("患者用户中心id")
    private List<Long> patientIds;
    @ApiModelProperty("量表模板id")
    private Long scaleId;
    @ApiModelProperty("开始时间")
    private String startTime;
    @ApiModelProperty("结束时间")
    private String endTime;
    @ApiModelProperty("抑郁")
    private Integer phqRes;
    @ApiModelProperty("焦虑")
    private Integer gadRes;
    @ApiModelProperty("睡眠")
    private Integer psqiRes;
    @ApiModelProperty("地区")
    private Integer addressArea;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
