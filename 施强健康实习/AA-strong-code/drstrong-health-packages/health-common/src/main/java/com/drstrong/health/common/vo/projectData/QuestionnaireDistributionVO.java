package com.drstrong.health.common.vo.projectData;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireDistributionVO {

    private String questionnaireName;

    private Integer cnt;
}
