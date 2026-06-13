package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 预警提醒信息表
 * </p>
 *
 * @author liping
 * @since 2023-11-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("da_warning_tip")
public class DaWarningTipEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 预警类型：1-超2小时工单未分配，2-超3次工单未处理
     */
    private Integer warningType;

    /**
     * 预警业务id：type-1为工单id，type-2为0
     */
    private Long warningBusinessId;

    /**
     * 预警头部内容
     */
    private String warningHeader;

    /**
     * 预警内容
     */
    private String warningContent;

    /**
     * 删除标记：0-正常未删除，1-已删除
     */
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private String changedBy;


}
