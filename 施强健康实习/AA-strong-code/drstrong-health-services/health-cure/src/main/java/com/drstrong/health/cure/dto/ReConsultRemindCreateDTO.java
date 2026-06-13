package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;
import java.util.List;

/**
 * @author lx
 * @date 2021/12/8 14:20
 */
@Data
public class ReConsultRemindCreateDTO {
    @ApiModelProperty("处方id")
    @NotEmpty(message = "处方ids不能为空")
    private List<Long> recomIds;

    @ApiModelProperty("患者id")
    @NotNull(message = "患者id不能为空")
    private Long patientId;

    @ApiModelProperty("就诊人id")
    private Long patientProfileId;

    @ApiModelProperty("提醒天数")
    @NotNull(message = "提醒天数不能为空")
    @Min(1)
    @Max(99)
    private Integer remindDays;

    @ApiModelProperty("提醒内容")
    private String remindContent;

    @ApiModelProperty("随访问卷id")
    private Long surveyId;

    @ApiModelProperty("复诊模板id")
    @NotNull(message = "复诊模板id不能为空")
    private Long templateId;
}
