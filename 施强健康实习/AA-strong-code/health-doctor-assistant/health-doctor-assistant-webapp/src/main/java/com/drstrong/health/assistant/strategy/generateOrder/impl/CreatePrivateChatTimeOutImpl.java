package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.dao.DaWorkOrderRelationDao;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/2/11
 */
@Slf4j
@Component("CreatePrivateChatTimeOutGenerateOrder")
public class CreatePrivateChatTimeOutImpl extends GenerateOrderParent implements IGenerateOrderStrategy {

    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
        return super.commonGenerateOrderForLeTao(request);
    }
}
