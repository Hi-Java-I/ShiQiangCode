package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 待办日程表
 * </p>
 *
 * @author xushaohua
 * @since 2022-06-30
 */
@Data
@Accessors(chain = true)
@TableName("backlog")
public class BacklogEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 待办人id：医生：doctorId 
     */
    private Long ownerId;

    /**
     * 待办人ucId：医生：ucDoctorId
     */
    private Long ucOwnerId;

    /**
     * 待办类型  0：医生的待办   1 : 医助的待办 
     */
    private Integer backlogOwnerType;

    /**
     * 业务类型：0：医生预约挂号  1：医生续方申请  2：正常问诊待接诊提醒  3：预约问诊待接诊提醒   4：医生的日程  101：医助的日程
     */
    private Integer businessType;

    /**
     * 优先级：-1 ： 过期  0  1  2  
     */
    private Integer priority;

    /**
     * 待办状态 0：待处理  1：已处理 2：失效
     */
    private Integer backlogStatus;

    /**
     * 业务状态 0：无状态 默认值    根据不同业务设定
     * 预约挂号时：1：待确认  2：待就诊  3：待开方
     * 团队医生抢单时：1：拒绝接诊
     */
    private Integer businessStatus;

    /**
     * 待办标题
     */
    private String backlogTitle;

    /**
     * 待办子标题
     */
    private String backlogSubTitle;

    /**
     * 待办跳转链接（三方）
     */
    private String backlogUrl;

    /**
     * 待办内容
     */
    private String backlogContent;

    /**
     * 待办业务id：预约挂号记录id 或者问诊id 等
     */
    private Long businessId;

    /**
     * 待办对象账号类型：1 医生，0患者，6 bd  7 医助
     */
    private Integer backlogToIdentity;

    /**
     * 待办对象用户中心id
     */
    private Long backlogToUserId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 过期时间
     */
    private Date expiredTime;

    /**
     * 完成时间
     */
    private Date completeTime;

    /**
     * 提醒时间
     */
    private Date remindTime;

    /**
     * 创建人类型 1 医生，0患者，6 bd  7 医助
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
    private Boolean deleteFlag;

}
