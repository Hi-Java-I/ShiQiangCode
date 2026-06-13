package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/8
 */
@Data
@ApiModel("通话记录查询Request")
public class CallRecordQueryRequest {
    @ApiModelProperty(value = "第几页", required = true)
    @NotNull(message = "页码不能为空")
    private Integer pageNo;

    @ApiModelProperty(value = "每页多少条", required = true)
    @NotNull(message = " 每页多少条不能为空")
    private Integer pageSize;

    @ApiModelProperty(value = "通话记录ID")
    private Long cdrId;

    @ApiModelProperty(value = "通话记录ID")
    private List<Long> cdrIds;

    @ApiModelProperty(value = "健管姓名")
    private List<String> doctorAssistantName;

    @ApiModelProperty(value = "BD姓名")
    private List<String> assistantName;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "BD用户中心Id")
    private Long ucBdId;

    @ApiModelProperty(value = "起始查询时间")
    private Date startQueryTime;

    @ApiModelProperty(value = "结束查询时间")
    private Date endQueryTime;

    @ApiModelProperty(value = "会话结束状态：ok正常结束、unconnected未接通、error系统错误、unknown未知状态、notAnswer未接听、userReject拒接挂断、powerOff关机、numberNotExist空号、busy通话中、outOfCredit欠费、operatorError运营商线路异常、callerCancel主叫取消、notInService不在服务区")
    private String endStatus;

    @ApiModelProperty(value = "查询类型：1近7天、2近1月、3全部")
    private Integer queryType;

    @ApiModelProperty(value = "工单维度")
    private Long workOrderId;

    @ApiModelProperty(value = "0被动服务 1主动服务")
    private Integer serviceFlag;


    @ApiModelProperty(value = "所有uc用户ID",hidden = true)
    private List<Long> allUcUserId;

    @ApiModelProperty(value = "是否是当前工单")
    private Boolean isCurrentWorkOrder=false;

    @ApiModelProperty(value = "工单集合")
    private List<Long> workOrderIds;

    @ApiModelProperty(value = "预患者")
    private Long prePatientId;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "处理标识 0:未处理,1:已处理")
    private Integer processingFlag;
}
