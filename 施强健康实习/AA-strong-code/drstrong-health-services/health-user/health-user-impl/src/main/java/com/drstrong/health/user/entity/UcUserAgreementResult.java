package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户协议结果
 * </p>
 *
 * @author lx
 * @since 2022-08-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_user_agreement_result")
public class UcUserAgreementResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户类型：1患者、2医生、3销售、4医助
     */
    private Integer userType;

    /**
     * 用户中心id 
     */
    private Long ucUserId;

    /**
     * 用户是否同意：0默认值用户已知晓、1同意、2拒绝
     */
    private Integer result;

    /**
     * 模板编号
     */
    private String templateCode;

    /**
     * 协议版本
     */
    private Integer agreementVersion;

    /**
     * 备注
     */
    private String remark;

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

    @TableLogic
    private Integer deleteFlag;
}
