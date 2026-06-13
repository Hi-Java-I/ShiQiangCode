package com.drstrong.health.assistant.model.response;

import com.baomidou.mybatisplus.annotation.IdType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/26 13:54
 * @ClassName: WorkOrderQualityProofResponse
 * @Description : 质检凭证response
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderQualityProofResponse {

    private Long id;

    @ApiModelProperty(value = "关联工单id")
    private Long relationWorkOrderId;

    @ApiModelProperty(value = "关联子代办id")
    private Long relationBusinessId;

    /**
     * @see com.drstrong.health.common.enums.WorkOrderInspectionEnum
     */
    @ApiModelProperty(value = "操作行为：com.drstrong.health.common.enums.WorkOrderInspectionEnum")
    private Integer behavior;

    @ApiModelProperty(value = "凭证图片，逗号隔开")
    private List<String> proofUrls;

    @ApiModelProperty(value = "补充说明备注")
    private String remark;

    @ApiModelProperty(value = "操作人")
    private Long operatorId;

    @ApiModelProperty(value = "操作人类型")
    private Integer operatorRole;

    @ApiModelProperty(value = "审核状态，0通过，1未通过")
    private Integer examineStatus;

    @ApiModelProperty(value = "审核人")
    private Long examineId;

    @ApiModelProperty(value = "审核时间")
    private Date examineTime;

}
