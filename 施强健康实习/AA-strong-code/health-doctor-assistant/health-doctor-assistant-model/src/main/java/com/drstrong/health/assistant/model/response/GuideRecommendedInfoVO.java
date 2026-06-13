package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author huangpeng
 * @description GuideRecommendedDoctorInfoVO
 * @since 2024/12/3
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GuideRecommendedInfoVO implements Serializable {

    @ApiModelProperty("是否通知监管")
    private Integer summaryInformFlag;

    @ApiModelProperty("导诊小结ID")
    private String summaryId;
}
