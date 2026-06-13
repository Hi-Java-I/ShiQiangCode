package com.drstrong.health.consumer;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.consumer.feign.FileFeignClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Unit test for simple App.
 */
@SpringBootTest
class HealthConsumerApplicationTest {

    @Autowired
    FileFeignClient feignClient;

//    @Autowired
//    private RocketMqSupport rocketMqSupport;

    @Test
    public void shouldAnswerWithTrue() {
        CommonResponse ping = feignClient.ping("downloadUrl", "uploadUrl");
        System.out.println(ping.getCode());
        System.out.println(ping.getData());
        System.out.println(ping);
    }

//    @Test
//    public void testMq() {
//        // 发送mq处理图片视频文件的下载和上传  七牛云
//        MqMsg mqMsg = new MqMsg();
//        mqMsg.setTopic("testTopic");
//        mqMsg.setContent("就。。。。测一下嘛");
//        //rocketMqSupport.send(mqMsg);
//    }
}
