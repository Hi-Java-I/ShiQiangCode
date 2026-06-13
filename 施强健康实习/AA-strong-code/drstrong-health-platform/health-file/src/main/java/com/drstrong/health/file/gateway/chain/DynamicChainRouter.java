package com.drstrong.health.file.gateway.chain;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.file.gateway.handler.FileValidationHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/15 10:16
 */
@Component
public class DynamicChainRouter {
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private Map<String, Chain> chainMap = new ConcurrentHashMap<>();
    private final ApplicationContext context;

    @Value("#{${security.chainMap}}")
    private Map<String, String> security = new HashMap<>();

    public Map<String, List<String>> getChainConfig() {
        Map<String, List<String>> map = new HashMap<>();
        security.keySet().forEach(key -> map.put(key, CharSequenceUtil.split(security.getOrDefault(key, ""), ",")));
        return map;
    }

    @Autowired
    public DynamicChainRouter(ApplicationContext context) {
        this.context = context;
    }

    private void rebuildChains() {
        Map<String, Chain> newChains = new ConcurrentHashMap<>();
        Map<String, List<String>> chainConfig = getChainConfig();
        if (chainConfig != null) {
            chainConfig.forEach((path, handlerNames) -> {
                List<FileValidationHandler> handlers = handlerNames.stream()
                        .map(name -> context.getBean(name, FileValidationHandler.class))
                        .sorted(Comparator.comparingInt(this::resolveOrder))
                        .collect(Collectors.toList());
                newChains.put(path, new DefaultChain(handlers));
            });
        }

        this.chainMap = newChains;
    }

    private int resolveOrder(FileValidationHandler handler) {
        return (handler instanceof Ordered) ?
                ((Ordered) handler).getOrder() :
                Ordered.LOWEST_PRECEDENCE;
    }

    public Chain getMatchedChain(String requestURI) {
        rebuildChains();
        return chainMap.entrySet().stream()
                .filter(entry -> pathMatcher.match(entry.getKey(), requestURI))
                .max(Comparator.comparingInt(e -> e.getKey().length()))
                .map(Map.Entry::getValue)
                .orElse(null);
    }
}