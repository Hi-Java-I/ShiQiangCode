package com.drstrong.health.assistant.model.request;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/8/5
 */
@Data
public class ProcessHistoricalDataRequest {

    private Date startTime;

    private Date endTime;

    private List<String> groupIds;

    private List<Long> ucDoctorAssistantIds;
}
