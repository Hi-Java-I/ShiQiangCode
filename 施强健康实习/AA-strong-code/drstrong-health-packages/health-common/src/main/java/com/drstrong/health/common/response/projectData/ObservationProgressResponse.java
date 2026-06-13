package com.drstrong.health.common.response.projectData;

import com.drstrong.health.common.vo.projectData.ObservationProgressVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObservationProgressResponse {

    private ObservationProgressVO observationTotalProgress;

    private List<ObservationProgressVO> observationProgress;
}
