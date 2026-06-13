package com.naiterui.ehp.bs.cms.modules.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <pre>
 *      药师基本信息
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-07-29 15:13
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("pharmacist")
public class Pharmacist extends BaseEntity {

    private static final long serialVersionUID = 88767382657553577L;

    private String name;

    private Integer gender;

    private String ethnicity;

    private Integer titleId;

    private String phone;

    private String cardNo;

    private String licenseNo;

    private String licenseUrl;

    private String skill;

    private String introduction;

}
