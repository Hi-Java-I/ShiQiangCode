package com.drstrong.health.order.config;

import com.drstrong.health.order.constants.enums.OrderStatusChangeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.persist.DefaultStateMachinePersister;
import org.springframework.statemachine.persist.StateMachinePersister;

/**
 * @ClassName: PersisterConfig
 * @Author:fant
 * @Description: 持久化配置类汇总，所有的状态机persist在此配置
 * @Date:Create in 14:55 2022/1/12
 * @version: v1.0
 */
@Configuration
public class PersisterConfig {

    @Autowired
    private OrderStateMachinePersist orderStateMachinePersist;

    @Bean(name = "orderPersister")
    public StateMachinePersister<OrderStatusEnum, OrderStatusChangeEnum, OrderStatusDTO> orderPersister() {
        return new DefaultStateMachinePersister<>(orderStateMachinePersist);
    }

}
