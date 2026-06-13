package com.drstrong.health.third.party.model.followup.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName HospitalFollowupWorkOrderRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 12:03
 */
@Data
public class HospitalFollowupPlanCardRequest implements Serializable {

    private List<Long> ucPatientIdList;

    private List<Long> ucDoctorIdList;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private List<Integer> followStatusList;
}
