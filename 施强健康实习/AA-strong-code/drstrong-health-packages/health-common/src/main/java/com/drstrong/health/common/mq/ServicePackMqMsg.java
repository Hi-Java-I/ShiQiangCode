package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xialiang
 * @Description
 * @date Created in 20:25 2021/9/13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServicePackMqMsg extends BaseMessage {
    /**
     * 用户id
     */
    private Long ucPatientId;
    /**
     * 服务包id
     */
    private Long packId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.packId);
    }
}
