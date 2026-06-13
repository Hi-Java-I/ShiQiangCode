package com.drstrong.health.assistant.service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName IHospitalFollowupService
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 10:45
 */
public interface IHospitalFollowupService {


    void createHospitalFollowupWorkOrderJob(LocalDateTime localDateTime, List<Long> ucPatientIds);
}
