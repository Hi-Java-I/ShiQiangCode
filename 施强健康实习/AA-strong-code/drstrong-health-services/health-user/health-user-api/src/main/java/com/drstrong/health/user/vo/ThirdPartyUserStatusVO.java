package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/4/7 10:58
 * @ClassName: ThirdPartyUserStatusVO
 * @Description : 三方用户审核状态VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ThirdPartyUserStatusVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 三方回调API-Key
     */
    @ApiModelProperty("三方回调API-Key")
    private String thirdPartyApiKey;

    /**
     * 三方类型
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
    private Integer delFlag;
}

