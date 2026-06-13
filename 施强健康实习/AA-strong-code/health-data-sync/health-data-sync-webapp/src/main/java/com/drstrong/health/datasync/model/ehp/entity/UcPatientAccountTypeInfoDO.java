package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author liuqiuyi
 * @date 2023/1/18 16:01
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("uc_patient_account_type_info")
public class UcPatientAccountTypeInfoDO implements Serializable {
    private static final long serialVersionUID = 5239754742661210248L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户中心id
     */
    private Long ucUserId;

    /**
     * 患者 0：微信 1：支付宝
     */
    private int accountType;

    /**
     * 平台唯一标识
     */
    private String platformId;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记 1：已删除 0 ：正常未删除
     */
    private Integer delFlag;
}
