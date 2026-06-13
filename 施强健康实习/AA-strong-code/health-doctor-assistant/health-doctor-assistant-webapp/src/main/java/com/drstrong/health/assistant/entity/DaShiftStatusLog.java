package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.Date;

import lombok.*;

/**
 * <p>
 * 医生助手坐班状态日志表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DaShiftStatusLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 部门信息包含兼职，多个用,分割
     */
    private String departmentIds;

    /**
     * 原始坐班状态0:坐班中，1:休息
     */
    private Integer originalShiftStatus;

    /**
     * 当前坐班状态0:坐班中，1:休息
     */
    private Integer currentShiftStatus;

    /**
     * 工作时长(秒)
     */
    private Long workingSeconds;

    /**
     * 切换原因
     */
    private String switchReason;

    /**
     * 切换坐班类型 0自动切换 1手动切换（指包含健管手动切换坐班的情况）
     */
    private Integer switchShiftType;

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
}
