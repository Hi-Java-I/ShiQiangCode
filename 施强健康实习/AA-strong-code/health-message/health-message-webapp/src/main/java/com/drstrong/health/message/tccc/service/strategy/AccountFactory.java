package com.drstrong.health.message.tccc.service.strategy;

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
 * @date 2023/6/12
 */
@Component
public class AccountFactory {

    @Resource
    List<UserStrategy> userStrategyList;

    private static final Map<Integer, UserStrategy> USER_STRATEGY_MAP = Maps.newConcurrentMap();

    @PostConstruct
    public void postConstruct() {
        for (UserStrategy userStrategy : userStrategyList) {
            Integer value = Optional.ofNullable(userStrategy.getAccountTypeEnum())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明用户类型!!", userStrategy.getClass()))).getValue();
            USER_STRATEGY_MAP.put(value, userStrategy);
        }
    }

    /**
     * 根据合同类型 获取操作类
     */
    public UserStrategy getUserStrategy(Integer value) {
        return Optional.ofNullable(USER_STRATEGY_MAP.get(value)).orElseThrow(() -> new BusinessException(StrFormatter.format("未找到value为{}的用户处理类!", value)));
    }


}
