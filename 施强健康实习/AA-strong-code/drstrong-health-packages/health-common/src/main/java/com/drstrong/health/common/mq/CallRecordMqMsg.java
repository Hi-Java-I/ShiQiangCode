package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description CallRecordMqMsg
 * @since 2024/11/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallRecordMqMsg extends BaseMessage {

    @ApiModelProperty("通话记录ID")
    private Long cdrId;

    @ApiModelProperty("主叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer callerType;

    @ApiModelProperty("主叫用户中心id")
    private Long callerUcUserId;

    @ApiModelProperty("被叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer calleeType;

    @ApiModelProperty("被叫方用户中心id")
    private Long calleeUcUserId;

    @ApiModelProperty("会话持续时长（结束时间 - 接听时间），单位秒")
    private Integer duration;

    @ApiModelProperty("业务类型 0:无，1:工单")
    private Integer businessType;

    @ApiModelProperty("业务信息，用JSON格式存储")
    private String businessInfo;

}
