package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.utils.UserUtil;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户微信openId
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("uc_weixin_openid")
@Slf4j
public class UcWeixinOpenidEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 微信openId
     */
    private String openId;

    /**
     * 微信唯一标识
     */
    private String unionId;

    /**
     * 账号类型 1 患者 2 医生
     */
    private Integer accountType;

    /**
     * 平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝
     */
    private Integer platformType;

    /**
     * 微信appid
     */
    private String appId;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

    public void init() {
        try {
            this.setCreatedBy(UserUtil.getUserId());
        } catch (Exception e) {
            this.setCreatedBy(GlobalConstant.ADMIN);
        }
        this.setDelFlag(DelFlagEnum.NO.getValue());
    }
}
