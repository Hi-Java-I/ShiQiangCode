package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 应用基本信息主表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("app_base_information")
public class AppBaseInformationEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父ID
     */
    private Long parentId;

    /**
     * 应用终端CODE
     */
    private String appTerminalCode;

    /**
     * 应用CODE
     */
    private String appCode;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 应用图标
     */
    private String appIcon;

    /**
     * 应用备注
     */
    private String appDesc;

    /**
     * 应用级别
     */
    private Integer appLevel;

    /**
     * 应用类别
     */
    private Integer appType;

    /**
     * 启用状态 0：未启用，1：启用
     */
    private Integer appEnabledStatus;

    /**
     * 应用分类 0：未知，1：公共，2：项目
     */
    private Integer appClassification;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 最小支持版本号
     */
    private String minVersion;


}
