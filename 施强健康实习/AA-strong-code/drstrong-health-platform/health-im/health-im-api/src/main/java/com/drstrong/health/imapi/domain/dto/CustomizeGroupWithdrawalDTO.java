package com.drstrong.health.imapi.domain.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/8/5
 */
@Data
public class CustomizeGroupWithdrawalDTO {

    private List<String> groupIds;

    private List<Long> ucDoctorAssistantIds;

    private Map<Long, List<String>> daGroups;
}
