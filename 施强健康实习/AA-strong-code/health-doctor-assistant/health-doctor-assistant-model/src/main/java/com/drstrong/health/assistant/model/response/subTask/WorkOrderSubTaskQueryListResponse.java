package com.drstrong.health.assistant.model.response.subTask;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @ClassName WorkOrderSubTaskQueryListResponse
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/30 15:47
 */
@Data
@ApiModel("工单列表，复诊提醒工单子工单弹窗查询VO")
public class WorkOrderSubTaskQueryListResponse {

    @ApiModelProperty("子工单ID")
    private Long id;

    @ApiModelProperty("父工单id-子工单id")
    private String showSubWorkId;

    @ApiModelProperty("父ID")
    private Long parentTaskId;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("子工单类型")
    private Integer followBusinessType;

    @ApiModelProperty("子工单类型名称")
    private String followBusinessName;

    @ApiModelProperty("提醒人")
    private String reminder;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("操作人")
    private Long operatorId;

    @ApiModelProperty("操作人类型")
    private Integer operatorRole;

    @ApiModelProperty("群聊id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群id")
    private String assistantPatientGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;

    @ApiModelProperty("默认0-0，目前有三位0-0-0，第一个0代表确认已知晓，第二个0代表复诊日期修改，第三个0代表确认无法联系；当某个动作触发时相对应位置的值变更为1，代表该动作触发；例如：点击确认已知晓，则从0-0变更为1-0；点击复诊日期修改，则从0-0变更为0-1；点击无法联系/触达按钮，则从0-0变更为0-0-1")
    private String conditionStatus;

    @ApiModelProperty("修改时间")
    private LocalDateTime changedAt;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty("医院名称")
    private String hospitalFollowName = "杭州桐庐施强互联网医院";

    @ApiModelProperty("医院图片")
    private String hospitalFollowUrl = "https://file.drstrong.cn/frontend/hospital-zj/strong.png";

}
