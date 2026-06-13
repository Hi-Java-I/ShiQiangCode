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
 * 用户与角色对应关系
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class UcUserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色ID
     */
    private Long roleId;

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


    public static UcUserRole initByUcUserIdAndRoleId(Long ucUserId, Long roleId) {
        UcUserRole ucUserRole = new UcUserRole();
        ucUserRole.setUserId(ucUserId);
        ucUserRole.setRoleId(roleId);
        ucUserRole.init();
        return ucUserRole;
    }

    public void init() {
        this.setCreatedBy(GlobalConstant.ADMIN);
        this.setChangedBy(GlobalConstant.ADMIN);
        this.setDelFlag(YesNoEnum.NO.getValue());
    }
}
