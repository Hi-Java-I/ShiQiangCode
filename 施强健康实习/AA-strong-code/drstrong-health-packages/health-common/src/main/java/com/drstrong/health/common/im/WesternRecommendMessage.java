package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 西药处方 22002
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WesternRecommendMessage implements ImMessage {
    private String toDO;
}
