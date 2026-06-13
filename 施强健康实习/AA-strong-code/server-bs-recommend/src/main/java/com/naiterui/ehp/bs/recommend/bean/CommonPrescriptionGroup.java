package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
* 西药常用方分组
*
* @author lyc
* @date 2021-12-08 17:56:03
*/
@Data
@TableName("dr_common_prescription_group")
public class CommonPrescriptionGroup {
    /**
    * 主键
    */
    @ApiModelProperty(value = "主键" ,required = true)
    @NotNull(message = "主键不能为空")
    @TableId
    private Long id;

    /**
    * 医生ID
    */
    @ApiModelProperty(value = "医生ID",required = true)
    @NotNull(message = "医生ID不能为空")
    @TableField("doctor_id")
    private Long doctorId;

    /**
    * 分组名称
    */
    @ApiModelProperty(value = "分组名称",required = true)
    @NotNull(message = "分组名称不能为空")
    @TableField("group_name")
    private String groupName;

    /**
    * 创建时间
    */
    @ApiModelProperty(value = "创建时间",required = true)
    @NotNull(message = "创建时间不能为空")
    @TableField("created_at")
    private Date createdAt;

    /**
    * 修改时间
    */
    @ApiModelProperty(value = "修改时间",required = true)
    @NotNull(message = "修改时间不能为空")
    @TableField("changed_at")
    private Date changedAt;

    /**
    * 乐观锁
    */
    @ApiModelProperty(value = "乐观锁",required = true)
    @NotNull(message = "乐观锁不能为空")
    @TableField("version")
    private Integer version;

    /**
    * 作废状态：0 正常  1 作废
    */
    @ApiModelProperty(value = "作废状态：0 正常  1 作废",required = true)
    @NotNull(message = "作废状态：0 正常  1 作废不能为空")
    @TableField("delete_flag")
    private Integer deleteFlag;

    /**
    * 用户中心的医生用户id
    */
    @ApiModelProperty(value = "用户中心的医生用户id",required = true)
    @NotNull(message = "用户中心的医生用户id不能为空")
    @TableField("uc_doctor_id")
    private Long ucDoctorId;

}