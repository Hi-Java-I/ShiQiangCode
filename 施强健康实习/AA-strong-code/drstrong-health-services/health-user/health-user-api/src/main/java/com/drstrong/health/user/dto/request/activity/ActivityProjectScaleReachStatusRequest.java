package com.drstrong.health.user.dto.request.activity;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ActivityProjectScaleReachStatusRequest
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:29
 */
@Accessors(chain = true)
@Data
public class ActivityProjectScaleReachStatusRequest implements Serializable {
    private static final long serialVersionUID = 202509011119523523L;
    private List<Long> scaleRecordIdList;
}
