package com.naiterui.ehp.bs.doctor.handler;

import cn.hutool.json.JSONObject;
import com.ctrip.framework.apollo.model.ConfigChangeEvent;
import com.ctrip.framework.apollo.spring.annotation.ApolloConfigChangeListener;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/5/14 11:31
 * @ClassName: AirPharmacySearchSortHandler
 * @Description : 空中药房/智能处方搜索排序handler
 */
@Component
@Slf4j
public class AirPharmacySearchSortHandler {

    @Value("${air-pharmacy.search.sort.rule}")
    private String airPharmacySearchSortRule;

    /**
     * 使用线程安全的刷新容器
     */
    private volatile Map<Integer, Map<Set<Integer>, Integer>> ruleCache = new HashMap<>();

    /**
     * 初始化加载配置
     */
    @PostConstruct
    public void init() {
        refresh();
    }

    /**
     * Apollo 监听配置变更（明确指定监听的 key）
     */
    @ApolloConfigChangeListener(interestedKeys = {"air-pharmacy.search.sort.rule"})
    public void onConfigChange(ConfigChangeEvent changeEvent) {
        if (changeEvent.isChanged("air-pharmacy.search.sort.rule")) {
            refresh();
        }
    }

    private void refresh() {
        Map<Integer, Map<Set<Integer>, Integer>> newCache = new HashMap<>();
        try {
            JSONObject json = new JSONObject(airPharmacySearchSortRule);
            for (String key : json.keySet()) {
                int searchType = Integer.parseInt(key);
                JSONObject typeRules = json.getJSONObject(key);

                Map<Set<Integer>, Integer> ruleMap = new LinkedHashMap<>();
                for (String ruleKey : typeRules.keySet()) {
                    Set<Integer> medicineTypes = Arrays.stream(ruleKey.split(","))
                            .map(String::trim)
                            .map(Integer::parseInt)
                            .collect(Collectors.toSet());
                    ruleMap.put(medicineTypes, typeRules.getInt(ruleKey));
                }
                newCache.put(searchType, ruleMap);
            }
            ruleCache = newCache;
        } catch (Exception e) {
            // 记录错误日志，保持旧配置
            log.error("空中药房/智能处方搜索排序handler解析优先级配置失败", e);
        }
    }

    public int getPriority(Integer searchType, Integer medicineType) {
        Map<Set<Integer>, Integer> rules = ruleCache.getOrDefault(searchType, Maps.newHashMap());
        for (Map.Entry<Set<Integer>, Integer> entry : rules.entrySet()) {
            if (entry.getKey().contains(medicineType)) {
                return entry.getValue();
            }
        }
        return 0;
    }
}
