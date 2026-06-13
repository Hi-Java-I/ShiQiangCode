package com.naiterui.ehp.bs.recommend.bean;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * @author huangpeng
 * @description MessagePushHistory
 * @since 2024/5/7
 */
@Data
@Table(name = "dr_message_push_history")
@Entity
public class MessagePushHistory implements Serializable {


    private static final long serialVersionUID = 1563128978053455808L;

    public static final int DINAMIC_INFO = 1;
    public static final int FOLLOW_UP_INFO = 2;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "doctor_id")
    private Long doctorId;

    @Column(name = "notice")
    private String notice;

    @Column(name = "content")
    private String content;

    @Column(name = "record_id")
    private Long recordId;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "type")
    private Integer type;

    /**
     * 是否已读：0未读 1已读
     */
    @Column(name = "is_read")
    private Integer isRead = 0;
    /**
     * 标题
     */
    @Column(name = "title")
    private String title;


}
