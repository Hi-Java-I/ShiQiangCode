package com.drstrong.health.message.ai;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/5 13:57
 */
@Data
public class AIHistoryMsgResponse implements Serializable {
    private Long ddl;

    private List<AIHistoryMsgDetailResponse> messageList;
}
