package com.naiterui.ehp.bs.doctor.domain.activity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 临观组解散提醒信息表
 * </p>
 *
 * @author liping
 * @since 2023-04-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("activity_group_disband_remind")
public class ActivityGroupDisbandRemind implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 临观模块id
     */
    private Long activityTemplateId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 提醒标识：0-未提醒，1-已提醒
     */
    private Integer remindFlag;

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

}
