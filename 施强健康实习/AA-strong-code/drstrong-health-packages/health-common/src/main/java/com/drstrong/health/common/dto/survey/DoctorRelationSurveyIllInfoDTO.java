package com.drstrong.health.common.dto.survey;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liping
 * @since 2023/7/24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorRelationSurveyIllInfoDTO {

    /**
     * 是否选择
     */
    private Integer selectFlag = 0;

    /**
     * 疾病名称
     */
    private String illnessName;

    /**
     * 疾病关联量表id
     */
    private List<Long> surveyIdList;

}
