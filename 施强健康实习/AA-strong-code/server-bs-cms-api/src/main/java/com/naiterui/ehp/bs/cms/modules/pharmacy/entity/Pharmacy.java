package com.naiterui.ehp.bs.cms.modules.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.SqlCondition;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 三方药房
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_pharmacy")
public class Pharmacy extends BaseEntity {
    private static final long serialVersionUID = -8192713281738336518L;
    /**
     * 商家编码
     */
    private String code;
    /**
     * 商家名称
     */
    @TableField(condition = SqlCondition.LIKE)
    private String name;
    /**
     * 商家联系人
     */
    private String linkman;
    /**
     * 商家联系电话
     */
    private String phone;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 合作商品数
     */
    private Integer number;

    /**
     * 城市ID
     */
    private Long cityId;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    private Integer status;
}
