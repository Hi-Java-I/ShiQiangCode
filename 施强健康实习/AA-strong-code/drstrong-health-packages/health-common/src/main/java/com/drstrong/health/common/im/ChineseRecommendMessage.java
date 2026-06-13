package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 中药处方 22001
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChineseRecommendMessage implements ImMessage {

    private String toDO;
}

