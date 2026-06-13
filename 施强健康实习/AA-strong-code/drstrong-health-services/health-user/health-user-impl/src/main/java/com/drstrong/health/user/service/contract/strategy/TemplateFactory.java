package com.drstrong.health.user.service.contract.strategy;

import cn.hutool.core.text.StrFormatter;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/11/9
 */
@Component
public class TemplateFactory {

    private static final Map<Integer, ContractStrategy> CONTRACT_STRATEGY_MAP = Maps.newConcurrentMap();

    @Resource
    List<ContractStrategy> contractStrategyList;

    @PostConstruct
    public void postConstruct() {
        for (ContractStrategy contractStrategy : contractStrategyList) {
            Integer code = Optional.ofNullable(contractStrategy.getSceneTypeEnum())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明签署合同类型!!", contractStrategy.getClass()))).getCode();
            CONTRACT_STRATEGY_MAP.put(code, contractStrategy);
        }
    }

    /**
     * 根据合同类型 获取操作类
     */
    public ContractStrategy getContractStrategy(Integer code) {
        return Optional.ofNullable(CONTRACT_STRATEGY_MAP.get(code)).orElseThrow(() -> new BusinessException(StrFormatter.format("未找到code为{}的合同处理类!", code)));
    }


}
