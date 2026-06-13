package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * <p>
 * 医生助手数据完善统计表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("da_data_complete")
@ApiModel(value = "DataComplete对象", description = "医生助手数据完善统计表")
public class DataComplete implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("用户中心的用户id")
    @TableField("uc_user_id")
    private Long ucUserId;

    @ApiModelProperty("数据完善类型（1基本信息、2病史信息、3生活方式、4线下病历、5检查表单）")
    @TableField("business_type")
    private Integer businessType;

    @ApiModelProperty("完善数量")
    @TableField("total_complete_data_num")
    private Long totalCompleteDataNum;

    @ApiModelProperty("时间类型（1-日 2-周 3-月 4-累积）")
    @TableField("stat_type")
    private Integer statType;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天)")
    @TableField("stat_date")
    private LocalDate statDate;

    @ApiModelProperty("创建时间")
    @TableField("created_at")
    private LocalDateTime createdAt;

    @ApiModelProperty("创建人")
    @TableField("created_by")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    @TableField("changed_at")
    private LocalDateTime changedAt;

    @ApiModelProperty("修改人")
    @TableField("changed_by")
    private Long changedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    @TableField("del_flag")
    private Integer delFlag;


}
