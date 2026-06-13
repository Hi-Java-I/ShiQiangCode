package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.fastjson.JSON;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.model.constants.*;
import com.google.common.primitives.Ints;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 年龄判断edge
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:15 2025/8/27
 * @description ：年龄判断edge
 */
@Component(value = EdgeConstant.AGE_JUDGE_EDGE)
@Slf4j
public class AgeJudgeEdge extends AbstractEdgeAction {


    public AgeJudgeEdge(@Qualifier(ChatModelConstant.STRONG_7B_CHAT_MODEL) AbstractChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String apply(OverAllState overAllState) throws Exception {
        return null;
    }
}
