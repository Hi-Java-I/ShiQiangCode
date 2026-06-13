package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liping
 * @version 1.0
 * @title ListWorkOrderVO
 * @description
 * @create 2023/11/14
 */
@Data
@ApiModel("列表工单VO")
public class ListWorkOrderVO implements Serializable {

    @ApiModelProperty("工单id")
    private String workOrderId;

    @ApiModelProperty("创建时间")
    private Date createAt;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("工单名称")
    private String workOrderName;

    @ApiModelProperty("工单类型")
    private Integer workOrderType;

    @ApiModelProperty("工单类型")
    private String workOrderTypeDesc;

    @ApiModelProperty("群聊id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群id")
    private String assistantPatientGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("头像")
    private String heardUrl;

    @ApiModelProperty("转交：0-未转交，1-转交")
    private Integer transferFlag;

    @ApiModelProperty("工单优先级")
    private Integer priority;

    @ApiModelProperty("提醒人类型")
    private Integer beRemindedType;

    @ApiModelProperty("提醒人姓名")
    private String reminder;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("工单任务")
    private String workOrderTask;

    @ApiModelProperty("是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty("预约单编号")
    private String reserveSn;

    @ApiModelProperty("分配次数")
    private Integer allocatedNum;

    @ApiModelProperty("工单状态标签")
    private Integer stateTag;

    @ApiModelProperty("医院名称")
    private String hospitalFollowName = "杭州桐庐施强互联网医院";

    @ApiModelProperty("医院图片")
    private String hospitalFollowUrl = "https://file.drstrong.cn/frontend/hospital-zj/strong.png";

}
