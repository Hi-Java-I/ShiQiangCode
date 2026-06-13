package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 创建群聊返回群聊id
 * @author xushaohua
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class MemberInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户中心账号
     */
    @ApiModelProperty(value = "用户中心id",required = true)
    private Long userId;

    /**
     * 环信账号
     */
    @ApiModelProperty(value = "环信账号",required = true)
    private String emUserId;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名",required = true)
    private String username;

    /**
     * 头像
     */
    @ApiModelProperty(value = "头像",required = true)
    private String headUrl;

    /**
     *   1 医生，0患者，6销售 7 医助
     */
    @ApiModelProperty(value = "群成员类型不能为空 1 医生，0患者，6医助 7 医助",required = true)
    private Integer identityType;

    /**
     * 是否被删除
     */
    @ApiModelProperty(value = "是否被删除",required = true)
    private boolean deleteFlag;
}
