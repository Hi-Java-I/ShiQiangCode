package com.drstrong.health.common.vo.workBench;

import com.drstrong.health.common.model.PageResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 复诊信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconsultDoctorVO extends FiveItemDataDoctorInfoVO{

    @ApiModelProperty("线上复诊数")
    private Integer onlineReconsultCnt;

    @ApiModelProperty("线下复诊数")
    private Integer offlineReconsultCnt;

    @ApiModelProperty("线上复诊无开方")
    private Integer reconsultNoPreCnt;

}
