package com.drstrong.health.datasync.model.mongodb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.Date;
import java.util.List;

/**
 * 用药提醒信息
 *
 * @author gaoliangliang
 * @date 2019-06-20 15:24
 * @since 1.0.0
 */
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AssistDrugRemind {
    @Id
    private String id;
    private Long doctorId;
    private Long patientId;
    private Long ucDoctorId;
    private Long ucPatientId;
    private Long patientProfileId;
    public static String UC_PATIENT_ID_NAME = "ucPatientId";
    private Long recomId;
    private List<AssistDrugRemindItem> remindItems;
    private Double duration;
    private Date createdAt;
    private Date startAt;
    private Date dueAt;
    public static String DUE_AT_NAME = "dueAt";
    private Boolean valid;

    private Long orderId;
    private Long orderItemId;
    private Long productId;
    private Date signAt;
    private Boolean light;
    private String imageUrl;
    private Boolean showFlag;
    private Integer day;
    private Boolean first;
}
