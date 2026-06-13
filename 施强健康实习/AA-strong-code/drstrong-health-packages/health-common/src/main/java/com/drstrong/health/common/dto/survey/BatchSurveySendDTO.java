package com.drstrong.health.common.dto.survey;

import com.drstrong.health.common.enums.UserTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;

/**
 * 随访发送
 *
 * @author xsh
 */
@Data
@Slf4j
@Accessors(chain = true)
public class BatchSurveySendDTO {

    @ApiModelProperty("医生Id")
    @NotNull(message = "医生Id不能为空")
    private Long doctorId;

    @ApiModelProperty("患者Id")
    @NotNull(message = "患者Id不能为空")
    private Long patientId;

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
    // @NotNull(message = "发送者不能为空")
    private String from;

    @ApiModelProperty(value = "发送者类型")
    // @NotNull(message = "发送者类型不能为空")
    private UserTypeEnum fromType;

    @ApiModelProperty("问卷ID，批量发送量表使用")
    @NotNull(message = "问卷ID不能为空")
    private Set<Long> surveyIds;

    @ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
    @NotNull(message = "量表来源不能为空")
    private Integer surveySource;

    @ApiModelProperty("对于医生随访来说 传的是 fuPlanExecutionInfoId")
    @NotNull(message = "fuPlanRelationId不能为空")
    private Long fuPlanRelationId;

    @ApiModelProperty("响应值  key surveyId, value  surveySendId")
    private Map<Long, Long> surveyIdSurveySendIdMap;

}
