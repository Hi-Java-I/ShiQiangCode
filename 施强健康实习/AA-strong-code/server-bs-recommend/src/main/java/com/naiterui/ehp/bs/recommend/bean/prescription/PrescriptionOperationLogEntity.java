package com.naiterui.ehp.bs.recommend.bean.prescription;


import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;


@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("prescription_operation_log")
public class PrescriptionOperationLogEntity implements Serializable {

    @TableId
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "业务ID")
    private String businessId;

    @ApiModelProperty(value = "业务类型 1 推荐处方 2 协定方")
    private Integer businessType;

    @ApiModelProperty(value = "操作类型 1:新增 2:编辑 3:删除 4：使用 5：不使用 6：审核")
    private Integer operateType;

    @ApiModelProperty(value = "操作行为")
    private String operateAction;

    @ApiModelProperty(value = "操作内容")
    private String operateContent;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(value = "修改人")
    private String changedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(value = "修改时间")
    private Date changedAt;

}
