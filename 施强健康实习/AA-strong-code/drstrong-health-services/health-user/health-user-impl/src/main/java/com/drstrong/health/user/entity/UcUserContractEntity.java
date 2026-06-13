package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户合同信息表
 * </p>
 *
 * @author liuqiuyi
 * @since 2022-09-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_user_contract")
public class UcUserContractEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模板编号
     */
    private String templateCode;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 合同地址
     */
    private String contractUrl;

    /**
     * 合同状态（0：待签名，1：签署中，2：签署成功，3：签署失败， 4：已过期）
     */
    private Integer contractStatus;

    /**
     * 平台类型（0：施强，1：霖珑云）
     */
    private Integer platformType;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 乙方
     */
    private String secondParty;

    /**
     * 集团ID（0：集团性质，1：海南互联网医院，2：桐庐互联网医院）
     */
    private Integer agencyId;

    /**
     * 甲方
     */
    private String firstParty;

    /**
     * 签署时间
     */
    private LocalDateTime signedTime;

    /**
     * 合同效力类型（0：永久有效，1：有效期限）
     */
    private Integer contractEffectType;

    /**
     * 合同生效时间
     */
    private LocalDateTime contractEffectTime;

    /**
     * 合同失效时间
     */
    private LocalDateTime contractLoseEffectTime;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 是否删除（0：未删除，1：删除）
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer delFlag;

    /**
     * 备注
     */
    private String remark;
}
