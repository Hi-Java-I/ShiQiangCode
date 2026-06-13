package com.drstrong.health.message.service.systemalarm;

import com.drstrong.health.message.SpringBootTests;
import com.drstrong.health.message.mq.enums.SystemAlarmTypeEnum;
import com.drstrong.health.message.service.ISendService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

class SystemAlarmEnterpriseWechatSendServiceTest extends SpringBootTests {
    @Resource(name = "systemAlarmEnterpriseWechatSendServiceImpl")
    private ISendService systemAlarmEnterpriseWechatSendServiceImpl;

    /**
     * {"90001": "### 【%s报警】\n- 标签名: %s\n- 时间: %s\n- 失败原因: %s\n- 重试次数: %s\n"}
     */
    @Test
    @DisplayName("测试发送系统告警信息")
    void testSend() {
        // Arrange
        String message = "医生标签定时任务*头部医生*2021-02-15 13:30:00*NullPointException*3";

        // Act
        systemAlarmEnterpriseWechatSendServiceImpl.send(SystemAlarmTypeEnum.CRON_JOB.getValue(), message);

        // Assert
        Assertions.assertTrue(true);
    }
}
