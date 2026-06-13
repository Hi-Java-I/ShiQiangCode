package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zzw
 */
@Data
@ApiModel(value = "批量操作处方request")
@Accessors(chain = true)
public class BatchOperationPrescriptionRequest {

    @ApiModelProperty(value = "推荐处方ID列表")
    private List<Long> preIds;

    @ApiModelProperty("作废状态：0:正常 1:作废")
    private Integer invalid;

    @ApiModelProperty(value = "处方编码list")
    private List<String> prescriptionSnList;

    @ApiModelProperty("使用状态")
    private Integer useState;

    @ApiModelProperty("操作人userId")
    private Long operatorUserId;

    @ApiModelProperty("操作人姓名")
    private String operatorUserName;
}
