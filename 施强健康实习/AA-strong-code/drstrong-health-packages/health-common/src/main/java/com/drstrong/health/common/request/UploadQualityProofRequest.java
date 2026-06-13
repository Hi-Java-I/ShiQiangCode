package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/18 9:04
 * @ClassName: UploadQualityProofRequest
 * @Description : 上传凭证request
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("上传凭证request")
public class UploadQualityProofRequest {

    @ApiModelProperty("凭证URL")
    private List<String> proofUrls;

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("子待办ID")
    private Long adSubTaskId;

    @ApiModelProperty("补充说明备注")
    private String remark;

    @ApiModelProperty("操作行为")
    private Integer behavior;
}
