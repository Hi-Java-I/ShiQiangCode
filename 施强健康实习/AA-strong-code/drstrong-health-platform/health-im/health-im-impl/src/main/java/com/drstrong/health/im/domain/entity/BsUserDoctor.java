package com.drstrong.health.im.domain.entity;

import com.drstrong.health.im.domain.entity.BaseEntity;
import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 商务代表-医生关系
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-12
 */
@Data
public class BsUserDoctor {

    private static final long serialVersionUID = 1L;

    /**
     * 目前用的自增id
     */
    private Long id;

    /**
     * 医药代表ID
     */
    private Long businessId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 状态0:正常，1:禁用，2删除
     */
    private Integer udStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

}
