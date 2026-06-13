package com.drstrong.health.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivityOrgDTO {

    private Long projectId;

    private Long orgId;

    private Integer scaleCount;

    private Integer rangeScaleCount;
}
