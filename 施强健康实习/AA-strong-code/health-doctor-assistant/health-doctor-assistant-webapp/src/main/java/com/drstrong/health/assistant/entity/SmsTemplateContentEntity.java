package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 短信内容配置表
 *
 * @Author: zsy
 * @Date: 2024/10/9 10:55
 */
@Data
@TableName("sms_template_content")
public class SmsTemplateContentEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 分类名称
     */
    @TableField("config_name")
    private String name;

    /**
     * 父id
     */
    private Long parentId;

    /**
     * 层级 从父到子
     */
    @TableField("config_level")
    private Integer level;

    /**
     * 类型 1:患者 2:医生
     */
    @TableField("user_type")
    private Integer type;

    /**
     * 短信模板ID
     */
    private String templateId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 内容值
     */
    @TableField("config_value")
    private String value;

    /**
     * 组件类型
     */
    private String componentType;
}