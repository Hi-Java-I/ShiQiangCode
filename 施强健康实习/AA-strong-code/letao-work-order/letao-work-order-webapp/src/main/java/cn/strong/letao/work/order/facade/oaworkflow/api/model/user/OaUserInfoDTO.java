package cn.strong.letao.work.order.facade.oaworkflow.api.model.user;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:38
 */
@EqualsAndHashCode
@Accessors(chain = true)
@Data
public class OaUserInfoDTO implements Serializable {

    private static final long serialVersionUID = -7497299037543874646L;

    private Long orgId;
    private String orgName;
    private Long oaUserId;
    private String name;
    /**
     * leke userId
     */
    private Long userId;
    private String lekeNo;
    private String ticket;
}
