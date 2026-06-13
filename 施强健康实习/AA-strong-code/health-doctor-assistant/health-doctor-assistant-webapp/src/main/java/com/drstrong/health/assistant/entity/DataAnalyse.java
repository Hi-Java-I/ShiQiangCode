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
 * 医生助手数据中心统计表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Data
@TableName("da_data_analyse")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "DataAnalyse对象", description = "医生助手数据中心统计表")
public class DataAnalyse implements Serializable {
    public final static Integer DAY= 1;
    public final static Integer WEEK= 2;
    public final static Integer MONTH= 3;
    public final static Integer ALL= 4;

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
      @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("用户中心的用户id")
    @TableField("uc_user_id")
    private Long ucUserId;

    @ApiModelProperty("真实姓名")
    @TableField("real_name")
    private String realName;

    @ApiModelProperty("ERP ID")
    @TableField("erp_id")
    private String erpId;

    @TableField("total_complete_work_num")
    @ApiModelProperty("完成工单数")
    private Long totalCompleteWorkNum;

    @ApiModelProperty("累计有效工单数量")
    @TableField("total_effective_work_num")
    private Long totalEffectiveWorkNum;

    @ApiModelProperty("累计积分数量")
    @TableField("total_points_num")
    private Long totalPointsNum;

    @ApiModelProperty("完善信息数量")
    @TableField("total_complete_data_num")
    private Long totalCompleteDataNum;

    @ApiModelProperty("工作时长(秒)")
    @TableField("total_working_seconds")
    private Long totalWorkingSeconds;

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
