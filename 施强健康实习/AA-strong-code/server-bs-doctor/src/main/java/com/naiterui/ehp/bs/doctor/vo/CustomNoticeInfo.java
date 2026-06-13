package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;

public class CustomNoticeInfo {
    // cms公告
    public static final int TABLE_TYPE_CMS = 1;
    // 医生自定义公告
    public static final int TABLE_TYPE_DR = 2;

    /** id */
    private Long id;
    /** 公告时间 */
    private Date startTime;
    /** 公告主题 */
    private Long topicId;
    /** 表类型1:cms_notice_info,2:dr_notice_info */
    private Integer tableType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public Integer getTableType() {
        return tableType;
    }

    public void setTableType(Integer tableType) {
        this.tableType = tableType;
    }

}
