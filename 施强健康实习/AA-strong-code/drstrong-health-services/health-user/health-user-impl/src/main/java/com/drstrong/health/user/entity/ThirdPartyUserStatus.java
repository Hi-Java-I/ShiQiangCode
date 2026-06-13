package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/3/31 14:49
 * @ClassName: ThirdPartyUserStatus
 * @Description : 三方用户审核状态表
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("third_party_user_status")
public class ThirdPartyUserStatus implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 三方回调API-Key
     */
    @ApiModelProperty("三方回调API-Key")
    private String thirdPartyApiKey;

    /**
     * 三方类型
     * @see com.drstrong.health.third.party.enums.ThirdPartyEnum
     */
    @ApiModelProperty("三方类型，101健康之路，102慧医道")
    private Integer thirdPartyType;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String phone;

    /**
     * 审核用户状态，0审核通过，1审核失败
     */
    @ApiModelProperty("审核用户状态，0审核通过，1审核失败")
    private Integer userStatus;

    /**
     * 审核备注（可填失败原因）
     */
    @ApiModelProperty("审核备注（可填失败原因）")
    private String examineRemark;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Integer createdBy;

    /**
     * 修改时间
     */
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
