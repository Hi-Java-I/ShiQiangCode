package com.drstrong.health.im.domain.mongo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * @author zhangzhenwu
 */
@Data
public class ReadMsgMember implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 1 医生，0患者，6销售，7 医助
     */
    private Integer identityType;

    /**
     * 用户中心ID
     */
    private Long ucUserId;

    /**
     * 环信ID
     */
    private String emUserId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 已读时间
     */
    private Date readTime;

    /**
     * 头像地址
     */
    private String headUrl;

}
