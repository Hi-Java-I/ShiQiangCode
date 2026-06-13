package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2021/11/10 16:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NoticeMqMsg extends BaseMessage {

    /**
     * 操作记录id
     */
    private Long operateRecordId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(operateRecordId);
    }
}
