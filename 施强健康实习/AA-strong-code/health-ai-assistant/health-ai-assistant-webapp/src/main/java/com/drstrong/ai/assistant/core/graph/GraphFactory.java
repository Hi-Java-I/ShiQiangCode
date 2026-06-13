package com.drstrong.ai.assistant.core.graph;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.drstrong.ai.assistant.core.chatmodel.AbstractChatModel;
import com.drstrong.ai.assistant.model.enums.BizTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * graph 工厂
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:49 2025/7/4
 * @description ：graph 工厂
 */
@Slf4j
public class GraphFactory {

    private static Map<String, CompiledGraph> compiledGraphMap = new ConcurrentHashMap<>();

    public static CompiledGraph getGraphByBizType(String bizType) {
        //traceId 添加
        AbstractChatModel.setTraceId(MDC.get("traceId"));
//        CompiledGraph cachedGraph = compiledGraphMap.get(bizType);
//        if (cachedGraph != null) {
//            return cachedGraph;
//        }
        BizTypeEnum bizTypeEnum = BizTypeEnum.getByBizType(bizType);
        StateGraph graph = SpringUtil.getBean(bizTypeEnum.getGraphName());
        CompiledGraph compiledGraph = null;
        try {
            compiledGraph = graph.compile();
            compiledGraphMap.put(bizType, compiledGraph);
        } catch (GraphStateException e) {
            log.error("编译图失败", e);
            throw new RuntimeException("编译图失败");
        }
        return compiledGraph;
    }
}
