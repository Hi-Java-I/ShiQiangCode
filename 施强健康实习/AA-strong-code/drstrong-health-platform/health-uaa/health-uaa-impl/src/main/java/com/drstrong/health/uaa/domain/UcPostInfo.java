package com.drstrong.health.uaa.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 岗位表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class UcPostInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * (ERP)岗位ID
     */
    private Integer postId;

    /**
     * 岗位名称
     */
    private String postName;

    /**
     * 公司ID
     */
    private Integer companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    public void init() {
        setCreatedBy(GlobalConstant.ADMIN);
        setChangedBy(GlobalConstant.ADMIN);
        setChangedAt(LocalDateTime.now());
        setCreatedAt(LocalDateTime.now());
        setDelFlag(YesNoEnum.NO.getValue());
    }
}
