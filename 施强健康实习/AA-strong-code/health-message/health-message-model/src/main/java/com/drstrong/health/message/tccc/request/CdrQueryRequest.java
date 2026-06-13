package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2023/2/1 10:50
 */
@Data
@ApiModel("通话记录查询Request")
public class CdrQueryRequest {
    @ApiModelProperty(value = "第几页", required = true)
    @NotNull(message = "页码不能为空")
    private Integer pageNo;

    @ApiModelProperty(value = "每页多少条", required = true)
    @NotNull(message = " 每页多少条不能为空")
    private Integer pageSize;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "员工erp编号")
    private String assistantErpId;

    @ApiModelProperty(value = "员工姓名")
    private String assistantName;

    @ApiModelProperty(value = "通话开始时间，起始查询时间")
    private String startQueryBeginTime;
    @ApiModelProperty(value = "通话开始时间，结束查询时间")
    private String startQueryEndTime;

    @ApiModelProperty(value = "通话结束时间，起始查询时间")
    private String endQueryBeginTime;
    @ApiModelProperty(value = "通话结束时间，结束查询时间")
    private String endQueryEndTime;

    @ApiModelProperty(value = "会话结束状态：ok正常结束、unconnected未接通、error系统错误、unknown未知状态、notAnswer未接听、userReject拒接挂断、powerOff关机、numberNotExist空号、busy通话中、outOfCredit欠费、operatorError运营商线路异常、callerCancel主叫取消、notInService不在服务区")
    private String endStatus;

    @ApiModelProperty(value = "查询类型：1近7天、2近1月、3全部")
    private Integer queryType;

    @ApiModelProperty(value = "患者id")
    private Integer patientId;

}
