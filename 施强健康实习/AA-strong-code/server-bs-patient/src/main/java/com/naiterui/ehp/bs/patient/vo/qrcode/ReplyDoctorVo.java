package com.naiterui.ehp.bs.patient.vo.qrcode;

/**
 * 自动回复和Doctor关系Vo

 * @Date:2018/11/23
 * @Time:16:54
 * @Version:V1.0
 */
public class ReplyDoctorVo {

    private Long attentionReplyId;
    private Long userId;

    public Long getAttentionReplyId() {
        return attentionReplyId;
    }

    public void setAttentionReplyId(Long attentionReplyId) {
        this.attentionReplyId = attentionReplyId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
