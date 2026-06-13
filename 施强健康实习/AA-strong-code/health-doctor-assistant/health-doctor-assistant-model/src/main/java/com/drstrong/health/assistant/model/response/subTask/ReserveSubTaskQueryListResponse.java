package com.drstrong.health.assistant.model.response.subTask;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/2
 */
@Data
@ApiModel("父子任务列表响应")
public class ReserveSubTaskQueryListResponse {

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("操作日志")
    private List<String> operatorContent;

    @ApiModelProperty("任务状态")
    private Integer taskStatus;

    @ApiModelProperty("医生私聊群")
    private String doctorGroupId;

    @ApiModelProperty("时间限制")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date limitTime;

    @ApiModelProperty("上午统计汇总")
    private String morningContent;

    @ApiModelProperty("下午统计汇总")
    private String afternoonContent;

    @ApiModelProperty("子代办任务")
    private List<ReserveSubTaskRecordResponse> reserveSubTaskRecordResponse;

}

