package com.drstrong.health.common.vo.eventProcessor;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName ActionConfigVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/24 10:54
 */
@Data
public class ActionConfigVO implements Serializable {
    private static final long serialVersionUID = 202504241054523523L;

    /**
     * 动作ID：唯一标识动作的ID。
     */
    private Long id;

    /**
     * 动作编码：唯一标识动作的编码。
     */
    private String actionCode;

    /**
     * 动作名称：动作的名称。
     */
    private String actionName;

    /**
     * 订阅者名称：动作所属的订阅者名称。
     */
    private String subscriber;

    /**
     * 动作类型：动作的类型
     */
    private Integer actionType;

    /**
     * 动作实现方法：动作的具体实现方法。
     */
    private String actionMethod;

    /**
     * 触发时机：动作触发的时机（1、当天  2、次日  延时发送： 1、天     2、小时   3、分钟）。
     */
    private Integer triggerTiming;

    /**
     * 触达时机类型：1-延迟时间(秒), 2-cron表达式。
     */
    private Integer triggerOpportunityType;

    /**
     * 触达时机值：具体的时间值或cron表达式。
     */
    private String triggerOpportunityValue;

    /**
     * 动作参数：以JSON格式存储的动态参数。
     */
    private String parameters;

    /**
     * 是否启用：1 表示启用，0 表示禁用。
     */
    private Integer enabled;

    /**
     * 创建人：记录创建该动作的用户ID。
     */
    private Long createdBy;

    /**
     * 创建时间：记录动作创建的时间戳。
     */
    private Date createdAt;

    /**
     * 修改人：记录最后修改该动作的用户ID。
     */
    private Long changedBy;

    /**
     * 修改时间：记录动作最后修改的时间戳。
     */
    private Date changedAt;

    /**
     * 备注：用于记录额外的说明信息。
     */
    private String remarks;

    /**
     * 删除标志：0 表示未删除，1 表示已删除。
     */
    private Integer delFlag;
}
