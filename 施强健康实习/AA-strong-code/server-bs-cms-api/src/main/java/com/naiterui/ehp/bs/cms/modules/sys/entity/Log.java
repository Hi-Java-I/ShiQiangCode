package com.naiterui.ehp.bs.cms.modules.sys.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.SqlCondition;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统日志
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("log")
public class Log extends BaseEntity implements Serializable {
    private static final long serialVersionUID = -2403841789643813221L;
    /**
     * 用户名
     */
    @TableField(condition = SqlCondition.LIKE)
    private String username;
    /**
     * 用户操作
     */
    private String operation;
    /**
     * 请求方法
     */
    private String method;
    /**
     * 请求参数
     */
    private String params;
    /**
     * 执行时长(毫秒)
     */
    private Long time;
    /**
     * IP地址
     */
    private String ip;

    @TableLogic
    private Integer delFlag;

}
