package com.drstrong.health.user.dto.response;

import com.drstrong.health.common.sensitive.annotation.SensitiveIdCard;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class UcUserResponse {
    /**
     * 主键
     */
    private Long id;
    /**
     * 用户名
     */
    private String nickname;
    /**
     * 用户真实姓名
     */
    private String realName;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 身份证
     */
    @SensitiveIdCard
    private String idCard;
    /**
     * 性别 0：男性 1：女性 2：未知
     */
    private Integer gender;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 微信唯一标识
     */
    private String unionId;
    /**
     * 苹果唯一标识
     */
    private String appleId;
    /**
     * 密码
     */
    @JsonIgnore
    private String pwd;
    /**
     * 盐
     */
    @JsonIgnore
    private String salt;
    /**
     * 头像地址
     */
    private String headUrl;

    /**
     * 状态  0：禁用   1：正常
     */
    private Integer accountStatus;
    /**
     * 创建时间
     */
//    @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss.SSS")
    private Date createdAt;
    /**
     * 创建人
     */
    private Integer createdBy;
    /**
     * 修改时间
     */
//    @JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss.SSS")
    private Date changedAt;
    /**
     * 修改人
     */
    private Integer changedBy;
    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    private List<UcRoleResponse> ucRoleList;

    private boolean isNewRoleUser;

    private String username;
}
