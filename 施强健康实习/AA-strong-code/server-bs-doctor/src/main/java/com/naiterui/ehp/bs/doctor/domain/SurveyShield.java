package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
* 问卷 医生屏蔽表
*
* @author lyc
* @date 2021-11-16 14:46:36
*/
@Data
@TableName("dr_survey_shield")
public class SurveyShield {
    /**
    * 主键
    */
    @ApiModelProperty(value = "主键" ,required = true)
    @NotNull(message = "主键不能为空")
    @TableId
    private Long id;

    /**
    * 问卷Id
    */
    @ApiModelProperty(value = "问卷Id",required = true)
    @NotNull(message = "问卷Id不能为空")
    @TableField("survey_id")
    private Long surveyId;

    /**
    * 医生Id
    */
    @ApiModelProperty(value = "医生Id",required = true)
    @NotNull(message = "医生Id不能为空")
    @TableField("doctor_id")
    private Long doctorId;

    /**
    * 删除标志 0未删除 1已删除
    */
    @ApiModelProperty(value = "删除标志 0未删除 1已删除",required = true)
    @NotNull(message = "删除标志 0未删除 1已删除不能为空")
    @TableField("delete_flag")
    private Integer deleteFlag;

    /**
    * 创建时间
    */
    @ApiModelProperty(value = "创建时间",required = true)
    @NotNull(message = "创建时间不能为空")
    @TableField("created_at")
    private Date createdAt;

    /**
    * 创建人
    */
    @ApiModelProperty(value = "创建人",required = true)
    @NotNull(message = "创建人不能为空")
    @TableField("created_by")
    private Long createdBy;

    /**
    * 修改时间
    */
    @ApiModelProperty(value = "修改时间",required = true)
    @NotNull(message = "修改时间不能为空")
    @TableField("changed_at")
    private Date changedAt;

    /**
    * 修改人
    */
    @ApiModelProperty(value = "修改人",required = true)
    @NotNull(message = "修改人不能为空")
    @TableField("changed_by")
    private Long changedBy;

}