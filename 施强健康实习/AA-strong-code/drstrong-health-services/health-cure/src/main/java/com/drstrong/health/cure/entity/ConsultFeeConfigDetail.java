package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@Accessors(chain = true)
@TableName("consult_fee_config_detail")
@NoArgsConstructor
@AllArgsConstructor
public class ConsultFeeConfigDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ID_WORKER)
    private Long id;

    private Long consultId;
    /**
     * 付费问诊配置ID
     */
    private Long freeConfigId;

    private String orderNo;

    /**
     * 类型：0-开启问诊,1-续费问诊
     */
    @TableField("operate_type")
    private Integer type;

    /**
     * 收费金额（单位分）
     */
    private Long charge;

    /**
     * 问诊对话次数(-1表示无限次)
     */
    private Long times;

    private Long duration;

    /**
     * 问诊时长,以分为单位
     */
    private LocalDateTime createdAt;

    private Long createdBy;

    private LocalDateTime changedAt;

    private Long changedBy;

    private Integer delFlag;

    private Integer version;
}
