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
public class GuideRecommendedDoctorInfoVO implements Serializable {

    @ApiModelProperty("是否存在导诊推荐")
    @Builder.Default
    private Boolean hasGuideRecommendedFlag = Boolean.FALSE;

    @ApiModelProperty("意向就诊医生")
    private String intentionMedicalDoctor;

    @ApiModelProperty("现居住地ID(p_city)")
    private Long addressId;

    @ApiModelProperty("推荐就诊科室ID(dr_department)")
    private Long departmentId;

    public Long getAddressId() {
        return Objects.nonNull(addressId) && addressId > 0L ? addressId : null;
    }

    public Long getDepartmentId() {
        return Objects.nonNull(departmentId) && departmentId > 0L ? departmentId : null;
    }

    public String getIntentionMedicalDoctor() {
        return "无".equals(intentionMedicalDoctor) ? null : intentionMedicalDoctor;
    }
}
