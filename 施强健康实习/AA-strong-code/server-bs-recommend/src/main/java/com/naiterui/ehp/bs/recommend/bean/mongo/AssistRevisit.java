package com.naiterui.ehp.bs.recommend.bean.mongo;

import java.util.Date;

import org.springframework.data.annotation.Id;

import lombok.Builder;
import lombok.Data;

/**
 * 复诊信息
 *
 * @author gaoliangliang
 * @date 2019-06-20 15:24
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
public class AssistRevisit {
    @Id
    private String id;
    private Long doctorId;
    private Long patientId;
    private Long ucDoctorId;
    private Long ucPatientId;
    private Long recomId;
    private Double drugCycle;
    private String drugCycleUnit;
    private Date createdAt;
    private Date startAt;
    private Date dueAt;
}


