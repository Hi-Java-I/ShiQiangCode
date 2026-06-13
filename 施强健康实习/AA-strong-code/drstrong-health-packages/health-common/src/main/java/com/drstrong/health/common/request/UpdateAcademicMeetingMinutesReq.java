package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;


/**
 * @author zhangzhenwu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateAcademicMeetingMinutesReq {

    @ApiModelProperty("客户编号")
    private String customerSn;

    @ApiModelProperty("学术会议申请ID（关联申请表）")
    @NotNull(message = "学术会议申请ID不能为空")
    private Long applyId;

    @ApiModelProperty("会议类型")
    private Integer meetingType;

    @ApiModelProperty("会议纪要内容")
    @NotBlank(message = "会议纪要内容不能为空")
    private String minutesContent;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("更新人")
    private Long changedBy;

}
