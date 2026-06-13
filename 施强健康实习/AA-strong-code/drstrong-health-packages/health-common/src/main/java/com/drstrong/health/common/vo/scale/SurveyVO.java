package com.drstrong.health.common.vo.scale;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author Zan
 * @Create 2025/10/14 17:17
 * @ClassName: SurveyVO
 * @Description : 量表VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SurveyVO implements Serializable {

    private static final long serialVersionUID = 222744331384714207L;

    @ApiModelProperty(value = "问卷ID")
    private Long surveyId;

    /**
     * @see com.drstrong.health.user.enums.ScaleCenterTypeEnum
     */
//    @ApiModelProperty(value = "量表类型 0-老量表 1-新量表（动态表单）")
    @ApiModelProperty(value = "量表类型，1-老随访量表，2-量表中心，3-项目量表")
    private Integer surveyType = 0;
}
