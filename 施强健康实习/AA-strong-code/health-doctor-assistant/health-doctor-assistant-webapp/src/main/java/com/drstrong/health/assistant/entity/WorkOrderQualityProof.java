package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/18 10:20
 * @ClassName: WorkOrderQualityProof
 * @Description : 工单质检凭证
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("workorder_quality_proof")
public class WorkOrderQualityProof {

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "关联工单id")
    @TableField("relation_workorder_id")
    private Long relationWorkOrderId;

    @ApiModelProperty(value = "关联子代办id")
    @TableField("relation_business_id")
    private Long relationBusinessId;

    /**
     * @see com.drstrong.health.common.enums.WorkOrderInspectionEnum
     */
    @ApiModelProperty(value = "操作行为：com.drstrong.health.common.enums.WorkOrderInspectionEnum")
    private Integer behavior;

    @ApiModelProperty(value = "凭证图片，逗号隔开")
    @TableField(value = "proof_urls", typeHandler = JacksonTypeHandler.class)
    private List<String> proofUrls;

    @ApiModelProperty(value = "补充说明备注")
    private String remark;

    @ApiModelProperty(value = "操作人")
    private Long operatorId;

    @ApiModelProperty(value = "操作人类型")
    private Integer operatorRole;

    @ApiModelProperty(value = "审核状态，1通过，2未通过")
    private Integer examineStatus;

    @ApiModelProperty(value = "审核人")
    private Long examineId;

    @ApiModelProperty(value = "审核时间")
    private Date examineTime;

    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date changedAt;

    @ApiModelProperty(value = "修改人")
    private Long changedBy;

    @ApiModelProperty(value = "删除标识：0-未删除  1-删除")
    @TableLogic
    private Boolean delFlag;

}
