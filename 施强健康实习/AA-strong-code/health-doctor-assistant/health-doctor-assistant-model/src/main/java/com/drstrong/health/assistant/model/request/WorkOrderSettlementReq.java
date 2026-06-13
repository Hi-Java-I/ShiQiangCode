package com.drstrong.health.assistant.model.request;

import com.drstrong.health.assistant.PageVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @Author: zsy
 * @Date: 2024/8/31 15:13
 */
@Data
public class WorkOrderSettlementReq extends PageVO implements Serializable {

    @ApiModelProperty("erpId")
    private String erpId;

    @ApiModelProperty("健管userId")
    private Long userId;

    @ApiModelProperty("工单类型")
    private Integer workOrderType;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

}
