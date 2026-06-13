package com.drstrong.health.assistant.model.response;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.assistant.enums.WorkOrderStatusMapEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Data
@ApiModel("【监管端】BD工单信息")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BdWorkOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单Id")
    private String workOrderId;

    @ApiModelProperty("所属人")
    private String belongErpSn;

    @ApiModelProperty("所属人名字")
    private String acceptorName;

    @ApiModelProperty("相关联健管工单id")
    private Long daWorkOrderId;

    @ApiModelProperty("岗位")
    private String position;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("工单类型描述")
    private String businessTypeDesc;

    @ApiModelProperty("工单状态")
    private Integer workOrderStatus;

    @ApiModelProperty("工单状态描述")
    private String workOrderStatusDesc;

    @ApiModelProperty("工单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ApiModelProperty("工单处理时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTime;

    @ApiModelProperty("工单过期时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("工单完成时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @ApiModelProperty("工单失效时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime failureTime;

    public LocalDateTime getCompleteTime() {
        if (ObjectUtil.equals(WorkOrderStatusMapEnum.FINISHED_STR.getCode(), workOrderStatus)) {
            return completeTime;
        } else {
            return null;
        }
    }

    public LocalDateTime getFailureTime() {
        if (ObjectUtil.equals(WorkOrderStatusMapEnum.INVALID_STR.getCode(), workOrderStatus)) {
            return failureTime;
        } else {
            return null;
        }
    }

    public LocalDateTime getTimeoutTime() {
        if (Objects.nonNull(timeoutTime) && timeoutTime.isBefore(LocalDateTime.now())) {
            return timeoutTime;
        } else {
            return null;
        }
    }

    public String getPosition() {
        return "BD";
    }

}
