package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 协定方联合药品表
 */
@Data
@TableName("prescription_union_use_drug")
public class PrescriptionUnionUseDrug implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("业务类型1:协定方 4:推荐处方")
    @TableField("business_type")
    private Integer businessType;

    @ApiModelProperty("处方编号（业务编号）")
    @TableField("business_code")
    private String businessCode;

    @ApiModelProperty("关联联合用药ID（逗号隔开Ids）")
    @TableField("business_relation_id")
    private String businessRelationId;

    @ApiModelProperty("联合用药名称")
    @TableField("business_relation_name")
    private String businessRelationName;

    @ApiModelProperty("排序编号")
    @TableField("sort_number")
    private Integer sortNumber;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    @TableField("source_type")
    private Integer sourceType;

    @ApiModelProperty("处方来源人uc_Id")
    @TableField("source_uc_id")
    private Long sourceUcId;

    @ApiModelProperty("互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    @TableField("agency_id")
    private Integer agencyId;

    @ApiModelProperty("创建时间")
    @TableField("created_at")
    private Date createdAt;

    @ApiModelProperty("创建人")
    @TableField("created_by")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    @TableField("changed_at")
    private Date changedAt;

    @ApiModelProperty("修改人")
    @TableField("changed_by")
    private Long changedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    @TableField("del_flag")
    @TableLogic
    private Integer delFlag;
}
