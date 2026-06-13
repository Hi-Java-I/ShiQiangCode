package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 患者上传的线下门诊病历 21002
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OffLineEmrMessage implements ImMessage {
    private String toDO;
}
