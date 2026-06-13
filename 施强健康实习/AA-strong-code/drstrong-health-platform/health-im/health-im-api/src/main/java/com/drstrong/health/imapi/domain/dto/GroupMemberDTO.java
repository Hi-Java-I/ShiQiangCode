package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 群成员信息
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Accessors(chain = true)
@Data
public class GroupMemberDTO implements Serializable {

    @Value("${url.default.patientHeadUrl}")
    private String defaultPatientHeadUrl;

    private static final long serialVersionUID = 1L;

    /**
     * 群组id 添加群成员时必传，创建群聊时不用传
     */
    @ApiModelProperty(value = "群组id 添加群成员时必传，创建群聊时不用传",required = true)
    private String groupId;

    /**
     *   1 医生，0患者，6 bd， 7 医助
     */
    @ApiModelProperty(value = "群成员类型  1 医生，0患者，6 bd， 7 医助",required = true)
    @NotNull(message = "群成员类型不能为空")
    private Integer identityType;

    /**
     * 环信id
     */
    @ApiModelProperty(value = "群成员环信id，即用户中心id",required = true)
    @NotNull(message = "群成员环信id不能为空")
    private Long userId;

    /**
     * 群成员姓名
     */
    @ApiModelProperty(value = "群成员姓名",required = true)
    @NotEmpty(message = "群成员姓名不能为空")
    private String username;

    /**
     * 群成员头像
     */
    @ApiModelProperty(value = "群成员头像",required = true)
    private String headUrl;

    /**
     * 重写set方法
     * @param headUrl
     */
    public GroupMemberDTO setHeadUrl(String headUrl) {
        if (StringUtils.isNotEmpty(headUrl)) {
            this.headUrl = headUrl;
            return this;
        }

        // 当头像为空，且是患者的时候 设置默认头像
        if (identityType != null && identityType == 0) {
            this.headUrl = defaultPatientHeadUrl;
        } else {
            this.headUrl = "";
        }
        return this;
    }

    /**
     * 用户非用户中心id，旧id
     */
    private Long oldUserId;

    /**
     * 群角色：1成员，2管理员，3群主
     * @date 2021/11/4 19:13
     */
    private Integer groupRole;
}
