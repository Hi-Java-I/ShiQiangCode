package cn.strong.letao.work.order.core;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.WorkorderInfo;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;

import javax.annotation.Resource;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;

class GlobalCommonEventHandlerTest extends SpringBootTests {

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Test
    void testSetMessageDeleteStatus() {
        // Setup
        final WorkorderInfo info = new WorkorderInfo();
        info.setId(1554435596820437262L);
        info.setTitle("Mars工单新增测试");
        info.setBusinessType(20);
        info.setType(999);
        info.setPriority(0);
        info.setSource(0);
        info.setState(100);
        info.setSubState("subState");
        info.setParentId(0L);
        info.setSystemId(0L);

        // Run the test
        globalCommonEventHandler.setMessageDeleteStatus("01GJT23YQ694YVS7KF68QG58AJ", info, 6041735L, 600);

        // Verify the results
        verify(applicationEventPublisher).publishEvent(any(ApplicationEvent.class));
    }

}
