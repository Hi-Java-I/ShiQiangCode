package com.drstrong.health.common.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * @author zzw
 * @description CancelAdvanceMedicalRecordVO
 * @since 2025/5/08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("待处理预病历VO")
public class PendingProcessingAmrVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("预病历ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty("下一个预病历ID")
    private Long nextAdvanceMedicalRecordId;

    @ApiModelProperty("下一个预病历的类型(1-西药联合,2-配方颗粒)")
    private Integer medicalRecordType;

}
