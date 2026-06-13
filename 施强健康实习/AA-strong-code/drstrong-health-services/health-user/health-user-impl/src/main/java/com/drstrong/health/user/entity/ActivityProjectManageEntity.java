package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.drstrong.health.product.handler.mybatis.LongListTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "activity_project_manage", autoResultMap = true)
public class ActivityProjectManageEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 项目状态 0未开始 1进行中 2已结束
     */
    private Integer projectStatus;

    /**
     * 项目患者端banner图片
     */
    private String projectImgUrl;


    /**
     * 项目开始时间
     */
    private Date startTime;

    /**
     * 项目结束时间
     */
    private Date endTime;


    /**
     * 项目关联的新量表ids
     */
    //@TableField(typeHandler = JacksonTypeHandler.class)
    @TableField(value = "scale_ids", typeHandler = LongListTypeHandler.class)
    private List<Long> scaleIds;

    /**
     * 项目关联的老量表ids
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> surveyIds;

    /**
     * 项目关联的医生二维码
     */
    private String doctorQrcode;

    /**
     * 项目关联的患者二维码
     */
    private String patientQrcode;

    /**
     * 项目标题
     */
    private String title;

    /**
     * 项目类型 ActivityProjectTypeEnum
     */
    private Integer projectType;

    /**
     * 数字营销全平台待办开关 0关闭 1开启
     */
    private Integer allBacklogFlag;

    /**
     * 项目的通用配置，json 存储
     */
    private String projectCommonConfig;

    @Version
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    private Long changedBy;

    private Integer delFlag;
}
