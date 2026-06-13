package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author huangpeng
 * @description PushBacklogNoticeMqMsg
 * @since 2025/6/18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PushBacklogNoticeMqMsg extends BaseMessage {

    private List<Long> backlogIdList;

    private Boolean refreshFlag;

    /**
     * 是否自动续方
     */
    private Boolean isAutoRequire = Boolean.FALSE;

}
