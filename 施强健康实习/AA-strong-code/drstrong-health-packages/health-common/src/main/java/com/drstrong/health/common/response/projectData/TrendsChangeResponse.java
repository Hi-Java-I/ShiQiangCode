package com.drstrong.health.common.response.projectData;

import com.drstrong.health.common.vo.projectData.TrendsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrendsChangeResponse {

    @ApiModelProperty("本周新增")
    private Integer weekNew;

    @ApiModelProperty("近七日新增/近一个月新增/近三个月新增")
    private Integer phaseNew;

    @ApiModelProperty("参与患者数/有效病历数/问卷收集数")
    private Integer joinCnt;

    @ApiModelProperty("趋势")
    private List<TrendsVO> trends;

}
