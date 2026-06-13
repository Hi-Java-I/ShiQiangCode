package com.naiterui.ehp.bs.doctor.vo.record;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/13
 */
@Data
@Accessors(chain = true)
public class NoticePush implements Serializable {

    private static final long serialVersionUID = -6832331351641818041L;

    /**
     * 发送人用户中心id
     */
    private Long sendUcUserId;

    /**
     * 发送人类型
     */
    private Integer sendUcUserType;


    /**
     * 接收人用户中心id
     */
    private Long ucUserId;

    /**
     * 接收人类型：1患者 2医生 3销售 4医助 5合作医院
     */
    private Integer accountType;

    /**
     * 来源
     */
    private String source;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 是否已读：0未读 1已读'
     */
    private Integer isRead;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changeAt;

    /**
     * 更新人
     */
    private Long changeBy;

    /**
     * 删除标记：0-未删除，1-已删除
     */
    private Integer deleteFlag;

}
