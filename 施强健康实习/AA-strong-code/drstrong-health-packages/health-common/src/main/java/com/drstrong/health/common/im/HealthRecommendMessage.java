package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 健康辅助方 22003
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthRecommendMessage implements ImMessage {
    private String toDO;
}
