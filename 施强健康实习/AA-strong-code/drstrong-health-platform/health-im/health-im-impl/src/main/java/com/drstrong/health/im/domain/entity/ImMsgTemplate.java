package com.drstrong.health.im.domain.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 快速回复设置
 * </p>
 *
 * @author xushaohua
 * @since 2021-08-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class ImMsgTemplate extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户id  即环信username
     */
    private Long userId;

    /**
     * 模板类型，0患者，1医生，6医助，2自定义
     */
    private Integer templateType;

    /**
     * 模板内容
     */
    private String content;

    /**
     * 序号
     */
    private Integer sequence;

}
