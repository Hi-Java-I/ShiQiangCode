package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 工作日程
 * </p>
 *
 * @author lx
 * @since 2022-08-13
 */
@Data
@TableName("work_schedule")
public class WorkScheduleEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 提醒时间
     */
    private Date remindTime;

    /**
     * 日程拥有者类型,1 医生，0患者，6 bd  7 医助
     */
    private Integer ownerType;

    /**
     * 日程拥有者id 
     */
    private Long ownerId;

    /**
     * 日程拥有者用户中心id
     */
    private Long ucOwnerId;

    /**
     * 业务类型：0预约挂号，1在线问诊 2 签收日程
     */
    private Integer businessType;

    /**
     * 业务id：0预约挂号为记录id、1在线问诊为群组id
     */
    private String businessId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人类型：1 医生，0患者，6 bd  7 医助
     */
    private Integer createdByIdentity;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    @TableLogic
    private Integer deleteFlag;
}
