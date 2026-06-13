package com.drstrong.health.assistant.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Author: zsy
 * @Date: 2024/8/31 15:05
 */
@Data
public class WorkOrderSettlementVo {

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("工单类型")
    private Integer workOrderType;

    @ApiModelProperty("工单类型名称")
    private String workOrderTypeName;

    @ApiModelProperty("生成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createdAt;

    @ApiModelProperty("完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String completeTime;

    @ApiModelProperty("是否自动完成")
    private boolean whetherAutoComplete;

    @ApiModelProperty("是否有痕迹")
    private boolean whetherTrace;

    @ApiModelProperty("满意数")
    private BigDecimal satisfiedCnt;

    @ApiModelProperty("不满意数")
    private BigDecimal dissatisfiedCnt;

    @ApiModelProperty("处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String dealTimeStart;

    @ApiModelProperty("处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String dealTimeEnd;

    @ApiModelProperty("优秀案例id")
    private Long excellentCaseId;

    @ApiModelProperty("收益金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal benefitAmount;

    @ApiModelProperty(value = "上传人-创建人姓名")
    private String createdByName;
    private Long createdBy;

    @ApiModelProperty(value = "上传时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String uploadAt;

    @ApiModelProperty("处理顺序")
    private Integer dealOrder;


}
