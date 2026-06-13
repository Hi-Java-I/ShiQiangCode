package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 咨询预约信息确认记录表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2025-11-12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("consult_reservation_confirm_record")
public class ConsultReservationConfirmRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 咨询预约信息Id
     */
    private Long consultReservationInfoId;

    /**
     * 新确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 原确认时间
     */
    private LocalDateTime sourceConfirmTime;

    /**
     * 确认人类型
     */
    private Integer confirmerRole;

    /**
     * 确认人ucId
     */
    private Long confirmerUcId;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

}
