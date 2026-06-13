package com.naiterui.ehp.bs.doctor.domain;

import static javax.persistence.GenerationType.IDENTITY;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 随访计划表
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:30
 * @since 1.0.0
 */
@Data
@Entity
@Table(name = "dr_plan")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class Plan {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;
    @Column(name = "name")
    private String name;
    @Column(name = "parent_id")
    private Long parentId;
    @Column(name = "survey_id")
    private Long surveyId;
    @Column(name = "type")
    private Integer type;
    @Column(name = "remark")
    private String remark;
    @Column(name = "available")
    private Boolean available;
    @Column(name = "doctor_id")
    private Long doctorId;

    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 修改人
     */
    @Column(name = "changed_by")
    private String changedBy;

    /**
     * 修改时间
     */
    @Column(name = "changed_at")
    private Date changedAt;

    /**
     * 乐观锁
     */
    @Version
    private Integer version;
}
