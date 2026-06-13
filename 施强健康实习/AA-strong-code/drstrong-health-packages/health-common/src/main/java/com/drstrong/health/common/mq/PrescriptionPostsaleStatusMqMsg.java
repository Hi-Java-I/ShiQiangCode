package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionPostsaleStatusMqMsg extends BaseMessage {

    private static final long serialVersionUID = -5803495839228492067L;
    private Long postsaleId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(postsaleId);
    }
}
