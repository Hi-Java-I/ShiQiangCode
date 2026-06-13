package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/12 15:19
 * @ClassName: TcccInspectionRequest
 * @Description : 通话记录质检Request
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("通话记录质检Request")
public class TcccInspectionRequest {

    @ApiModelProperty("通话列表")
    private List<Long> idList;

    @ApiModelProperty("业务信息，这里指代工单ID、问诊ID")
    private Long businessId;

    @ApiModelProperty("业务信息List")
    private List<Long> businessIdList;

    @ApiModelProperty("业务类型，1工单，2问诊")
    private Integer businessType;

    @ApiModelProperty("主叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer callerType;

    @ApiModelProperty("主叫用户中心id")
    private String callerUcUserId;

    @ApiModelProperty("被叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer calleeType;

    @ApiModelProperty("被叫方用户中心id")
    private String calleeUcUserId;

    @ApiModelProperty("筛选开始时间")
    private Date startTime;

    @ApiModelProperty("筛选结束时间")
    private Date endTime;
}
