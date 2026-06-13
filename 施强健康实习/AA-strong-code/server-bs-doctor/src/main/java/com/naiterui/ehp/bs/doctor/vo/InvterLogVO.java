package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 医生推广记录
 * @author : linhf
 * @Date : 2016年9月2日 上午10:45:59
 */
public class InvterLogVO implements Serializable {

    private static final long serialVersionUID = -5285373815834702968L;
    /**
     * id : 主键
     */
    private Long id;
    /**
     * inviterId : 邀请人ID
     */
    private Long inviterId;
    /**
     * inviter : 邀请人推广码
     */
    private String inviter;
    /**
     * inviteeId : 被邀人ID
     */
    private Long inviteeId;
    /**
     * invitee : 被邀人推广码
     */
    private String invitee;
    /**
     * createdAt : 创建时间
     */
    private Date createdAt;
    /**
     * inviteeType : 被邀请人类型(0商务代表，1医生)
     */
    private Integer inviterType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getInviterId() {
        return inviterId;
    }

    public void setInviterId(Long inviterId) {
        this.inviterId = inviterId;
    }

    public String getInviter() {
        return inviter;
    }

    public void setInviter(String inviter) {
        this.inviter = inviter;
    }

    public Long getInviteeId() {
        return inviteeId;
    }

    public void setInviteeId(Long inviteeId) {
        this.inviteeId = inviteeId;
    }

    public String getInvitee() {
        return invitee;
    }

    public void setInvitee(String invitee) {
        this.invitee = invitee;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getInviterType() {
        return inviterType;
    }

    public void setInviterType(Integer inviterType) {
        this.inviterType = inviterType;
    }

}
