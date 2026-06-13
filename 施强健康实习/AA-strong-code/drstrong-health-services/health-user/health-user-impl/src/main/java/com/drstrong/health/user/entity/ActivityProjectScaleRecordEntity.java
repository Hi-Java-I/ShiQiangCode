package com.drstrong.health.user.entity;


import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@TableName(value = "activity_project_scale_record", autoResultMap = true)
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class ActivityProjectScaleRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 项目id
     */
    private Long projectId;
    /**
     * 机构id
     */
    private Long orgId;

    /**
     *  就诊人ID
     */
    private Long patientProfileId;

    /**
     * 用户类型 AccountTypeEnum
     */
    private Integer userType;
    /**
     * 平台用户id
     */
    private Long ucUserId;

    /**
     * 填写量表时间
     */
    private Date writingAt;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 推送用户类型 0-系统，1-患者，2-医生，3-BD 4-健管
     */
    private Integer pushUserType;

    /**
     * 推送用户ID（根据类型指向医生/患者表）
     */
    private Long pushUcUserId;

    /**
     * 量表id
     */
    private Long scaleId;
    /**
     * 量表结果id
     */
    private Long scaleResultId;
    /**
     * 量表状态
     */
    private Integer scaleStatus;

    /**
     * 量表识别图片
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> scaleImages;

    /**
     * 推荐医生用户中心ID
     */
    private Long recommendUcDoctorId;
    /**
     * 推荐医生的key
     */
    private String recommendKey;

    /**
     * 推送IM的群组号
     */
    private String imGroupId;

    /**
     * 触达状态：0-未触达，1-已触达
     */
    private Integer reachStatus;

    @ApiModelProperty("额外字段")
    @TableField(value = "extra_info", typeHandler = JacksonTypeHandler.class)
    private ExtraInfo extraInfo;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;
    @TableLogic
    private Integer delFlag;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("额外字段对象")
    public static class ExtraInfo {

        @ApiModelProperty("医助随访计划Id：随访子计划ID")
        private Long adPlanId;
    }
}
