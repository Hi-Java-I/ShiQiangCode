package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.*;

/**
 * <p>
 * 用户微信信息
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
@TableName("uc_weixin_info")
public class UcWeixinInfoEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 唯一标识
     */
    private String unionId;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 语言
     */
    private String wxLanguage;

    /**
     * 性别 0 未知 1 男性 2 女性
     */
    private Integer sex;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 国家
     */
    private String country;

    /**
     * 头像地址
     */
    private String headImg;

    /**
     * 关注时间
     */
    private String subscribeTime;

    /**
     * 备注名
     */
    private String remark;

    /**
     * 在公众号内分组id
     */
    private String groupId;

    /**
     * 用户被打上的标签ID列
     */
    private String tagidList;

    /**
     * 是否绑定 0 未绑定 1 绑定
     */
    private Integer subscribe;

    /**
     * 绑定微信提醒标记 0 无需提醒 1 需要提醒
     */
    private Integer noticeBindFlag;

    /**
     * 用户关注的渠道来源
     */
    private String subscribeScene;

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

    public static UcWeixinInfoEntity initDefault(Long ucUserId, String unionId) {
        UcWeixinInfoEntity ucWeixinInfoEntity = new UcWeixinInfoEntity();
        ucWeixinInfoEntity.setUserId(ucUserId);
        ucWeixinInfoEntity.setUnionId(unionId);
        ucWeixinInfoEntity.setCreatedAt(LocalDateTime.now());
        ucWeixinInfoEntity.setCreatedBy(GlobalConstant.ADMIN);
        ucWeixinInfoEntity.setDelFlag(DelFlagEnum.NO.getValue());
        ucWeixinInfoEntity.setSubscribe(YesNoEnum.NO.getValue());
        return ucWeixinInfoEntity;
    }


}
