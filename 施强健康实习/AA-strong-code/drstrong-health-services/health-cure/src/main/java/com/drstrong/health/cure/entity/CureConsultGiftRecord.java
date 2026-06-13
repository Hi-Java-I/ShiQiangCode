package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @description 医生赠送记录表
 * @author huangpeng
 * @since 2025/10/29
 */
@Data
@Builder
@Accessors(chain = true)
@TableName("cure_consult_gift_record")
@NoArgsConstructor
@AllArgsConstructor
public class CureConsultGiftRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ID_WORKER)
    private Long id;

    private Long consultId;

    private Long ucDoctorId;

    private Long ucPatientId;

    private Integer giftTimes;

    private Integer giftDuration;

    private LocalDateTime giftTime;

    private LocalDateTime createdAt;

    private Long createdBy;

    private LocalDateTime changedAt;

    private Long changedBy;

    private Integer delFlag;

    private Integer version;
}
