package com.drstrong.health.common.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/14 15:39
 * @ClassName: SendSurveyVO
 * @Description : 发送量表VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("发送量表VO类")
public class SendSurveyVO {

    @ApiModelProperty("量表中心ID")
    private Long surveyId;

    /**
     * @see com.drstrong.health.user.enums.ScaleCenterTypeEnm
     */
    @ApiModelProperty("量表类型")
    private Integer surveyType;

    @ApiModelProperty("项目Code")
    private String projectCode;

    @ApiModelProperty(value = "是否临观")
    private Integer activityFlag;

    @ApiModelProperty("量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访")
    private Integer surveySource;

    @ApiModelProperty(value = "是否单病种随访 0：非单病种量表 1：单病种量表")
    private Integer followUpSurvey = 0;

    @ApiModelProperty(value = "是否免打扰")
    private Boolean ifNoDisturb = Boolean.FALSE;
}
