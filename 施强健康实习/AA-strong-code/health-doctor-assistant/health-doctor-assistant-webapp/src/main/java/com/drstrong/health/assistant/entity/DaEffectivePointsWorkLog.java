package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p> 包含JPA相关注解的entity
 * 工单有效积分变更记录日志表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-11-07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "DaEffectivePointsWorkLog对象", description = "工单有效积分变更记录日志表")
public class DaEffectivePointsWorkLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("医生助手id")
    private Long ucDoctorAssistantId;

    @ApiModelProperty("医生助手姓名")
    private String assistantName;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群id")
    private String assistantPatientGroupId;

    @ApiModelProperty("ERP ID")
    private String erpId;

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("变更原因对于java bean")
    private String reasonJavaClazz;

    @ApiModelProperty("积分有效变更原因")
    private String reason;

    @ApiModelProperty("达成类型")
    private String reasonType;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    private LocalDateTime changedAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Boolean delFlag;


}
