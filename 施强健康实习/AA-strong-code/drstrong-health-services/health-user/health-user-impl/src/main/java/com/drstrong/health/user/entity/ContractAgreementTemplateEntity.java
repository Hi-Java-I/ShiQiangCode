package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 合同协议模板表
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("contract_agreement_template")
public class ContractAgreementTemplateEntity implements Serializable {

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
     * 模板名称
     */
    private String templateName;

    /**
     * 模板URL
     */
    private String templateUrl;

    /**
     * 类型（0：未知，1：协议，2：合同）
     */
    private Integer templateType;

    /**
     * 场景类型 1: 委托授权协议 2:亲属卡协议
     */
    private Integer sceneType;

    /**
     * 版本号
     */
    private Integer templateVersion;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

}
