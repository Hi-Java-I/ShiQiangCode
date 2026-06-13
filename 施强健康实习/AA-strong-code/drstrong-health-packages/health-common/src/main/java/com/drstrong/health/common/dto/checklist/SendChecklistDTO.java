package com.drstrong.health.common.dto.checklist;

import com.drstrong.health.common.enums.UserTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;

/**
 * 随访发送
 *
 * @author xsh
 */
@Data
@Slf4j
@Accessors(chain = true)
public class SendChecklistDTO {

    @ApiModelProperty("医生Id")
    @NotNull(message = "医生Id不能为空")
    private Long doctorId;

    @ApiModelProperty("患者Id")
    @NotNull(message = "患者Id不能为空")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    @NotNull(message = "患者姓名不能为空")
    private String patientName;

    @ApiModelProperty("医生名字")
    private String doctorName;

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    @NotNull(message = "患者ucId不能为空")
    private Long ucPatientId;

    @ApiModelProperty("群聊id")
    @NotNull(message = "群聊id不能为空")
    private String groupId;

    @ApiModelProperty(value = "发送者 传ucUserId")
    @NotNull(message = "发送者不能为空")
    private String from;

    @ApiModelProperty(value = "发送者类型")
    @NotNull(message = "发送者类型不能为空")
    private UserTypeEnum fromType;

    @ApiModelProperty("参考 ChecklistSourceEnum 枚举类 来源：1-医助推送 2-病历(处方) 3-BD推送 4-医生推送 5-系统推送 6-平台随访 7-临观随访 8-医生随访")
    @NotNull(message = "检查单来源不能为空")
    private Integer checklistSource;

    @ApiModelProperty("对于医生随访来说 传的是 fuPlanExecutionInfoId")
    // @NotNull(message = "fuPlanRelationId不能为空")
    private Long fuPlanRelationId;

//    @ApiModelProperty("发送后的检查单id")
//    private Long checklistId;

}
