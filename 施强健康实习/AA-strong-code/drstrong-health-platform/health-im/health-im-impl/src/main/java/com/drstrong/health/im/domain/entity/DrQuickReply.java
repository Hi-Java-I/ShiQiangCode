package com.drstrong.health.im.domain.entity;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 快捷回复
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-10
 */
@Data
public class DrQuickReply {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Long id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 内容
     */
    private String content;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;
}
