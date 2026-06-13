package cn.strong.letao.work.task.message.handler;

import cn.strong.letao.work.SpringBootTests;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

class ScheduleRemindHandlerTest extends SpringBootTests {

    @Resource
    private ScheduleRemindHandler scheduleRemindHandler;

    @Test
    void testDoHandle() {
        scheduleRemindHandler.doHandle(1L, true);
    }
}
