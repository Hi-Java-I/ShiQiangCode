package com.naiterui.ehp.bs.doctor.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * @Auther: lw
 * @Date: 2020/6/6
 * @Description:
 */
@Table(name = "bs_user_doctor")
@Entity
public class BsUserDoctor {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;
    private Long business_id;
    private Long doctor_id;
    private Integer ud_status;
    private Date created_at;
    private String created_by;
    private Date changed_at;
    private String changed_by;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBusiness_id() {
        return business_id;
    }

    public void setBusiness_id(Long business_id) {
        this.business_id = business_id;
    }

    public Long getDoctor_id() {
        return doctor_id;
    }

    public void setDoctor_id(Long doctor_id) {
        this.doctor_id = doctor_id;
    }

    public Integer getUd_status() {
        return ud_status;
    }

    public void setUd_status(Integer ud_status) {
        this.ud_status = ud_status;
    }

    public Date getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Date created_at) {
        this.created_at = created_at;
    }

    public String getCreated_by() {
        return created_by;
    }

    public void setCreated_by(String created_by) {
        this.created_by = created_by;
    }

    public Date getChanged_at() {
        return changed_at;
    }

    public void setChanged_at(Date changed_at) {
        this.changed_at = changed_at;
    }

    public String getChanged_by() {
        return changed_by;
    }

    public void setChanged_by(String changed_by) {
        this.changed_by = changed_by;
    }
}