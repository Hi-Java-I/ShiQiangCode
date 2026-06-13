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
 * @Description : 凭证审核日志记录表
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("workorder_quality_proof_log")
public class WorkOrderQualityProofLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "凭证ID")
    @TableField("quality_proof_id")
    private Long qualityProofId;

    @ApiModelProperty(value = "审核状态结果")
    @TableField("examine_status")
    private Integer examineStatus;

    @ApiModelProperty(value = "审核日志")
    @TableField("examine_content")
    private String examineContent;

    @ApiModelProperty(value = "操作人")
    private Long operatorId;

    @ApiModelProperty(value = "操作人类型")
    private Integer operatorRole;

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

    @ApiModelProperty(value = "备注")
    private String remark;

}
