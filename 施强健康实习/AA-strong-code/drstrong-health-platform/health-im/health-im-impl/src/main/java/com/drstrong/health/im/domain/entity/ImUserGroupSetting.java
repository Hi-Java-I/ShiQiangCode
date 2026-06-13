package com.drstrong.health.im.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * <p>
 * 个人群聊设置
 * </p>
 *
 * @author xushaohua
 * @since 2021-08-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class ImUserGroupSetting extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 环信username, 即用户id
     */
    private Long userId;

    /**
     * 1 医生，0患者，6医助
     */
    private Integer identityType;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 是否置顶  0：否  1 ：是
     */
    private Boolean topFlag;

    /**
     * 是否免打扰  0：否  1：是
     */
    private Boolean noDisturbing;

    /**
     * 置顶时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date topTime;

}
