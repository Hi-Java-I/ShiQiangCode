package com.drstrong.health.common.response.projectData;

import com.drstrong.health.common.vo.projectData.AbnormalVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AbnormalResponse {

    private List<AbnormalVO> abnormal;
}
