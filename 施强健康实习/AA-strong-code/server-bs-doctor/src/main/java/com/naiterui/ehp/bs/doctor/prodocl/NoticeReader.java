package com.naiterui.ehp.bs.doctor.prodocl;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 公告阅读记录PO

 * @since 2.5.0
 */
public class NoticeReader {

    /**
     * <主键>
     */
    @Id
    @JsonInclude(Include.NON_NULL)
    private String id;

    /**
     * 公告ID：<code>noticeId</code>
     */
    private Long noticeId;
    /**
     * 阅读UserId：<code>readers</code>
     */
    private Long reader;
    /**
     * 阅读时间：<code>ReadTime</code>
     */
    private String readTime;

    /**
     * @return String 取得域 id 的方法。
     */
    public String getId() {
        return id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * @return Long 取得域 noticeId 的方法。
     */
    public Long getNoticeId() {
        return noticeId;
    }

    /**
     * @param noticeId 对域 noticeId 的设置方法.
     */
    public void setNoticeId(Long noticeId) {
        this.noticeId = noticeId;
    }

    /**
     * @return Long 取得域 reader 的方法。
     */
    public Long getReader() {
        return reader;
    }

    /**
     * @param reader 对域 reader 的设置方法.
     */
    public void setReader(Long reader) {
        this.reader = reader;
    }

    /**
     * @return String 取得域 readTime 的方法。
     */
    public String getReadTime() {
        return readTime;
    }

    /**
     * @param readTime 对域 readTime 的设置方法.
     */
    public void setReadTime(String readTime) {
        this.readTime = readTime;
    }

}
