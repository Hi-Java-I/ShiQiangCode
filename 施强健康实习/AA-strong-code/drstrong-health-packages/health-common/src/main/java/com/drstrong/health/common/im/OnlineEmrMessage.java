package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医生给病人开具的线上诊断病历 21003
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnlineEmrMessage implements ImMessage {
    private String toDO;
}
