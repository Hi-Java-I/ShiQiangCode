package com.drstrong.health.common.dto.projectData;

import com.drstrong.health.common.enums.ClinicalDataStatisticsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClinicalDataDTO {

    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * @see ClinicalDataStatisticsEnum
     */
    @ApiModelProperty("统计对象 1:参与患者数,2:有效病历数,3:问卷收集数,4:扫码患者数")
    private Integer category;

    @ApiModelProperty("统计对象数量")
    private Integer categoryCnt;
}
