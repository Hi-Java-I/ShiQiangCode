package com.naiterui.ehp.bs.recommend.vo;

import java.util.Date;

/**
 * 药品vo
 * @author wangchuan
 * @Date 2017年8月3日
 * @since V2.9.0
 */
public class MedicationAddnumVO {
    private Long id;
    private Integer addNum;
    private Date createdAt;
    private Date changedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getAddNum() {
        return addNum;
    }

    public void setAddNum(Integer addNum) {
        this.addNum = addNum;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }
}
