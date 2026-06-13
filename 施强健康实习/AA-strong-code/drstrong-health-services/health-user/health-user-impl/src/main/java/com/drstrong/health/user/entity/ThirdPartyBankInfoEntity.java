package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("third_party_bank_info")
public class ThirdPartyBankInfoEntity {


    /**
     * 主键id
     */
    private Long id;

    /**
     * 银行类型
     */
    private String bankType;

    /**
     * 银行全称
     */
    private String bankFullName;

    /**
     * 银行简称
     */
    private String bankShortName;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Integer createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Integer changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

}
