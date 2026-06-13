package com.naiterui.ehp.bs.patient.domain.qrcode;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

/**被关注回复与标签关系表
 * 被关注回复

 * Date:2018/9/12
 * Time:11:02
 */
@Entity
@Table(name = "patient_attention_reply_label_relation", schema = "", catalog = "")
public class PatientAttentionReplyLabelRelation {

    private Long id;
    private Long attentionReplyId;
    private Long labelId;
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    @Basic
    @Column(name = "attention_reply_id", nullable = true)
    public Long getAttentionReplyId() {
        return attentionReplyId;
    }

    public void setAttentionReplyId(Long attentionReplyId) {
        this.attentionReplyId = attentionReplyId;
    }
    @Basic
    @Column(name = "label_id", nullable = true)
    public Long getLabelId() {
        return labelId;
    }

    public void setLabelId(Long labelId) {
        this.labelId = labelId;
    }
}
