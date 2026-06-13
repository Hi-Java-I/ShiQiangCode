package com.drstrong.health.third.party.route.parse;

import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description 解析请求
 * @author qiaojie
 **/
@Service
@Slf4j
public class ParseContext {

    @Autowired
    Map<String, IParseStrategy> strategies = new ConcurrentHashMap<>();

    public IParseStrategy getStrategy(String callbackType) {
        IParseStrategy strategy = strategies.get(callbackType + "Parse");
        if (strategy == null) {
            log.error("根据callbackType未找到对应的规则{}", callbackType);
            throw new BusinessException("根据callbackType未找到对应的规则");
//            return null;
        }
        return strategy;
    }

}
