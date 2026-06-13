package com.drstrong.health.common.uaa;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMessage extends BaseMessage {
    private Long ucUserId;

    private Integer roleId;
}
