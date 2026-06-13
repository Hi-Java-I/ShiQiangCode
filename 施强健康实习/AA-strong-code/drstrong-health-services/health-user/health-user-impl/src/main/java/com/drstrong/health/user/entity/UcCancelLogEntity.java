package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 用户注销日志表-临时注销方案，适配注销需要恢复数据
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-12-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_cancel_log")
public class UcCancelLogEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 用户中心ID
     */
    private Long ucUserId;

    /**
     * 修改前JSON字段
     */
    private String beforeInfo;

    /**
     * 修改后JSON字段
     */
    private String afterInfo;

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
    @TableLogic
    private Integer delFlag;


}
