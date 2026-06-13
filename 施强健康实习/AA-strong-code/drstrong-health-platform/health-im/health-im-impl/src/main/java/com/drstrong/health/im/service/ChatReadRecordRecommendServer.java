package com.drstrong.health.im.service;

import com.drstrong.health.im.domain.vo.ChatRecordVO;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/8/27 14:38
 */
public interface ChatReadRecordRecommendServer {

    /**
     * 处理历史消息中的处方过期字段
     *
     * @author liuqiuyi
     * @date 2025/8/27 14:40
     */
    void buildMsgExpireStatusByMsgType(List<ChatRecordVO> chatRecordVOList);
}
