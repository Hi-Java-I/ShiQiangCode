package com.drstrong.health.common.response.projectData;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireStatisticsResponse<T> {

    protected List<T> questionnaireStatistics;

}
