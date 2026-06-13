package com.drstrong.ai.assistant.core.node.edge;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.domain.Chat;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.pojo.DO.AiPromptTemplateDO;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import reactor.core.publisher.Flux;

/**
 * 抽象路由节点
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:12 2025/7/5
 * @description ：抽象路由节点
 */
public abstract class AbstractEdgeAction implements EdgeAction {

    protected AbstractChatModel chatModel;

}
