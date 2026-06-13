package com.drstrong.health.common.uaa;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2023/3/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAssistant24hLogOutUserMessage extends BaseMessage {

    private Long ucUserId;

    private Integer roleId;

    private String token;

}
