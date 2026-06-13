package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ActivityInnerWomenReachMsgRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/8/27 10:09
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityInnerWomenReachMsgRequest implements Serializable {
    private static final long serialVersionUID = 202508271009523523L;

    @ApiModelProperty(value = "患者用户中心id")
    private List<Long> patientIds;

    @ApiModelProperty(value = "量表模板id")
    private Long scaleId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "抑郁")
    private Integer phqRes;

    @ApiModelProperty(value = "焦虑")
    private Integer gadRes;

    @ApiModelProperty(value = "睡眠")
    private Integer psqiRes;

    @ApiModelProperty(value = "地区")
    private Integer addressArea;

}
