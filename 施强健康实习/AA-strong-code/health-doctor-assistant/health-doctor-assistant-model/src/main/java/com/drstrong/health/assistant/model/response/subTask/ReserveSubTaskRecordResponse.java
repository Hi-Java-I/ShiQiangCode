package com.drstrong.health.assistant.model.response.subTask;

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
@ApiModel("待办个数统计VO")
public class ReserveSubTaskRecordResponse {

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("业务id（预约单ID）")
    private String businessId;

    @ApiModelProperty("预约单时间")
    private Date reserveDate;

    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("任务状态")
    private Integer taskStatus;

    @ApiModelProperty("日志信息")
    private List<String> operatorContent;

    @ApiModelProperty("三方群聊")
    private String thirdGroupId;

    @ApiModelProperty("患者私聊群")
    private String privateGroupId;

    @ApiModelProperty("1:患者已门诊挂号，但未填写挂号时间，2:患者已门诊挂号(日期)")
    private Integer reserveDataFlag;

    @ApiModelProperty("新的预约日(挂号时间)")
    private Date newReserveDate;

    @ApiModelProperty("新的预约日，1:上午，2:下午")
    private Integer newRevisitDateType;

    @ApiModelProperty("BD端/健管端增加预约单来源显示")
    private String sourceDisplayContent;
}
