package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/11/3 11:28
 * @ClassName: BatchOperationResponse
 * @Description : 批量操作VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "批量操作VO")
public class BatchOperationResponse implements Serializable {

    private static final long serialVersionUID = -3037795083455063399L;

    @ApiModelProperty(value = "全部数量")
    private Integer total;

    @ApiModelProperty(value = "成功数量")
    private Integer successCnt;

    @ApiModelProperty(value = "失败信息")
    private List<OperationFailResponse> failInfoList;
}
