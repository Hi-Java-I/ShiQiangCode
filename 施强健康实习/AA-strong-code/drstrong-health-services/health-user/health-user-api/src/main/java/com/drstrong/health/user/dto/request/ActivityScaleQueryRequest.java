package com.drstrong.health.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityScaleQueryRequest {
    private List<Long> projectIds;
    private List<Long> orgIds;
    private Date startTime;
    private Date endTime;
}
