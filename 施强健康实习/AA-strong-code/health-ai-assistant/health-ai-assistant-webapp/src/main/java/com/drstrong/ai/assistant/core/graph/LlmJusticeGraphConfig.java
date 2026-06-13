package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.drstrong.ai.assistant.model.constants.GraphConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 模型大法官graph
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:29 2025/7/5
 * @description ：模型大法官graph
 */
@Configuration
@Slf4j
public class LlmJusticeGraphConfig {
    @Bean(GraphConstant.LLM_JUSTICE_GRAPH)
    public StateGraph LlmJusticeGraph() throws GraphStateException {
        OverAllStateFactory stateFactory = () -> {
            OverAllState state = new OverAllState();
            //统一参数
            state.registerKeyAndStrategy(GraphParamConstant.REQUEST_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.RESPONSE_PARAM, new ReplaceStrategy());
            //模版相关参数
            state.registerKeyAndStrategy(GraphParamConstant.QUESTION_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.AGENT_REPLY_PARAM, new ReplaceStrategy());
            state.registerKeyAndStrategy(GraphParamConstant.BASELINE_REPLY_PARAM, new ReplaceStrategy());
            //节点相关参数
            state.registerKeyAndStrategy(NodeConstant.BASELINE_REPLY_NODE, new ReplaceStrategy());
            state.registerKeyAndStrategy(NodeConstant.LLM_JUSTICE_NODE, new ReplaceStrategy());
            return state;
        };

        StateGraph graph = new StateGraph(GraphConstant.LLM_JUSTICE_GRAPH_NAME,stateFactory);
        graph.addNode(NodeConstant.BASELINE_REPLY_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.BASELINE_REPLY_NODE)))
                .addNode(NodeConstant.LLM_JUSTICE_NODE, AsyncNodeAction.node_async(SpringUtil.getBean(NodeConstant.LLM_JUSTICE_NODE)))
                .addEdge(StateGraph.START, NodeConstant.BASELINE_REPLY_NODE)
                .addEdge(NodeConstant.BASELINE_REPLY_NODE, NodeConstant.LLM_JUSTICE_NODE)
                .addEdge(NodeConstant.LLM_JUSTICE_NODE, StateGraph.END);
        GraphRepresentation representation = graph.getGraph(GraphRepresentation.Type.MERMAID,
                GraphConstant.LLM_JUSTICE_GRAPH);
        log.info("==== " + GraphConstant.LLM_JUSTICE_GRAPH + "====");
        log.info(representation.content());
        return graph;
    }
}
