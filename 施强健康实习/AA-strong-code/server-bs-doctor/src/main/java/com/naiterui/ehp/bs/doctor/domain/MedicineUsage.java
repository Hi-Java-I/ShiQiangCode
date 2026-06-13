package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
* 
*
* @author lyc
* @date 2021-12-08 10:03:36
*/
@Data
@TableName("medicine_usage")
public class MedicineUsage {
    /**
    * 主键
    */
    @ApiModelProperty(value = "主键" ,required = true)
    @NotNull(message = "主键不能为空")
    @TableId
    private Long id;

    /**
    * 医生Id
    */
    @ApiModelProperty(value = "医生Id",required = true)
    @NotNull(message = "医生Id不能为空")
    @TableField("doctor_id")
    private Long doctorId;

    /**
    * 用户中心Id
    */
    @ApiModelProperty(value = "用户中心Id",required = true)
    @NotNull(message = "用户中心Id不能为空")
    @TableField("uc_doctor_id")
    private Long ucDoctorId;

    /**
    * 是否全局配置 1全局 2医生
    */
    @ApiModelProperty(value = "是否全局配置 1全局 2医生",required = true)
    @NotNull(message = "是否全局配置 1全局 2医生不能为空")
    @TableField("global_flag")
    private Integer globalFlag;

    /**
    * 1.服用时间 2.服用方式 3.用量 4.单位 5.用药周期
    */
    @ApiModelProperty(value = "1.服用时间 2.服用方式 3.用量 4.单位 5.用药周期",required = true)
    @NotNull(message = "1.服用时间 2.服用方式 3.用量 4.单位 5.用药周期不能为空")
    @TableField("usage_type")
    private Integer type;

    /**
    * 用量或用药周期 天数
    */
    @ApiModelProperty(value = "用量或用药周期 天数",required = true)
    @NotNull(message = "用量或用药周期 天数不能为空")
    @TableField("dateNumber")
    private Integer datenumber;

    /**
    * 用量或用药周期  时间单位
    */
    @ApiModelProperty(value = "用量或用药周期  时间单位",required = true)
    @NotNull(message = "用量或用药周期  时间单位不能为空")
    @TableField("dataUnit")
    private String dataunit;

    /**
    * 用量或用药周期  数量
    */
    @ApiModelProperty(value = "用量或用药周期  数量",required = true)
    @NotNull(message = "用量或用药周期  数量不能为空")
    @TableField("frequency")
    private Integer frequency;

    /**
    * 用量全拼英语
    */
    @ApiModelProperty(value = "用量全拼英语",required = true)
    @NotNull(message = "用量全拼英语不能为空")
    @TableField("full_name")
    private String fullName;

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

    /**
    * 删除标记：0-未删除，1-已删除
    */
    @ApiModelProperty(value = "删除标记：0-未删除，1-已删除",required = true)
    @NotNull(message = "删除标记：0-未删除，1-已删除不能为空")
    @TableField("delete_flag")
    private Integer deleteFlag;

    /**
    * 乐观锁
    */
    @ApiModelProperty(value = "乐观锁",required = true)
    @NotNull(message = "乐观锁不能为空")
    @TableField("version")
    private Integer version;

}