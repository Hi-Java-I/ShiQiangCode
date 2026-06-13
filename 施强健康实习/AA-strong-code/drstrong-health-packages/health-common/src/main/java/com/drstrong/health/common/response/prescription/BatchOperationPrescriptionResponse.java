package com.drstrong.health.common.response.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author zzw
 */
@Data
@NoArgsConstructor
@ApiModel(value = "批量操作处方VO")
public class BatchOperationPrescriptionResponse implements Serializable {

    private static final long serialVersionUID = -3037795083455063399L;

    @ApiModelProperty(value = "全部数量")
    private Integer total;

    @ApiModelProperty(value = "成功数量")
    private Integer successCnt;

    @ApiModelProperty(value = "推荐处方失败信息")
    private List<OperationPrescriptionFailResponse> failInfoList;

    public BatchOperationPrescriptionResponse(Integer total, Integer successCnt) {
        this.total = total;
        this.successCnt = successCnt;
    }
}
