package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

public class CommentListVo {
    
    private Long sysTime;
    private List<CommentVo> commentList;
    public Long getSysTime() {
        return sysTime;
    }
    public void setSysTime(Long sysTime) {
        this.sysTime = sysTime;
    }
    public List<CommentVo> getCommentList() {
        return commentList;
    }
    public void setCommentList(List<CommentVo> commentList) {
        this.commentList = commentList;
    }
    
}
