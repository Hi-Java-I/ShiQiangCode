package cn.strong.letao.work.order.service.impl;

import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.request.base.CustomExtraInfo;
import cn.strong.letao.work.order.service.WorkOrderService;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.compress.utils.Lists;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WorkOrderServiceImplTest extends SpringBootTests {

    @Resource
    private WorkOrderService workOrderService;

    @Test
    @DisplayName("工单新增测试5")
    void testP2pCreateEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pCreateOrUpdateEvent");
        request.put("title", "Mars工单新增测试5");
        request.put("businessType", 20);
        request.put("priority", 20);
        request.put("belongUserId", 6041737L);
        request.put("startTime", "2022-11-25 00:00:00");
        request.put("timeoutTime", "2022-11-30 00:00:00");
        request.put("remark", "Mars开发测试5");

        CustomExtraInfo extraInfo = new CustomExtraInfo();
        List<CustomExtraInfo.Message> messages = Lists.newArrayList();
        CustomExtraInfo.Message m1 = new CustomExtraInfo.Message();
        m1.setUrl("https://file.leke.cn/localhost/2022-11-24/BS/G8XX/KYU2FO03R3REGXTPOSODJ3OARVVSKY.png");
        m1.setTitle("Mars附件5");
        messages.add(m1);
        extraInfo.setMessages(messages);
        extraInfo.setRemark("Mars开发测试5");
        extraInfo.setNeedVoucher(false);

        request.put("extraInfo", extraInfo);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041735L);
        userInfo.setUsername("张微1");
        userInfo.setLoginName("3040840");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("工单修改测试5")
    void testP2pUpdateEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pCreateOrUpdateEvent");
        request.put("workOrderId", 1554435596820437284L);
        request.put("title", "Mars工单编辑测试5");
        request.put("businessType", 20);
        request.put("priority", 20);
        request.put("belongUserId", 6041737L);
        request.put("startTime", "2022-11-25 00:00:00");
        request.put("timeoutTime", "2022-11-30 00:00:00");
        request.put("remark", "Mars开发测试5");

        CustomExtraInfo extraInfo = new CustomExtraInfo();
        List<CustomExtraInfo.Message> messages = Lists.newArrayList();
        CustomExtraInfo.Message m1 = new CustomExtraInfo.Message();
        m1.setUrl("https://file.leke.cn/localhost/2022-11-24/BS/G8XX/KYU2FO03R3REGXTPOSODJ3OARVVSKY.png");
        m1.setTitle("Mars附件5");
        messages.add(m1);
        extraInfo.setMessages(messages);
        extraInfo.setRemark("Mars开发测试5");
        extraInfo.setNeedVoucher(true);

        request.put("extraInfo", extraInfo);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041735L);
        userInfo.setUsername("张微1");
        userInfo.setLoginName("3040840");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(1554435596820437284L);
    }

    @Test
    @DisplayName("工单删除测试5")
    void testP2pDeleteEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pDeleteEvent");
        request.put("workOrderId", 1554435596820437284L);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041735L);
        userInfo.setUsername("张微1");
        userInfo.setLoginName("3040840");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(true);
    }

    @Test
    @DisplayName("工单认领测试")
    void testP2pConfirmEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pConfirmEvent");
        request.put("workOrderId", 1554435596820437262L);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041737L);
        userInfo.setUsername("郑爽1");
        userInfo.setLoginName("3041434");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(1554435596820437262L);
    }

    @Test
    @DisplayName("工单认领测试4")
    void testP2pConfirmEventHandler4() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pConfirmEvent");
        request.put("workOrderId", 1554435596820437267L);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041737L);
        userInfo.setUsername("郑爽1");
        userInfo.setLoginName("3041434");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(1554435596820437267L);
    }

    @Test
    @DisplayName("工单拒绝测试2")
    void testP2pDenyEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pDenyEvent");
        request.put("workOrderId", 1554435596820437265L);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041737L);
        userInfo.setUsername("郑爽1");
        userInfo.setLoginName("3041434");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(1554435596820437265L);
    }

    @Test
    @DisplayName("工单完成测试4")
    void testP2pCompleteEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pCompleteEvent");
        request.put("workOrderId", 1554435596820437267L);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041737L);
        userInfo.setUsername("郑爽1");
        userInfo.setLoginName("3041434");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(1554435596820437267L);
    }

    @Test
    @DisplayName("工单撤回测试3")
    void testP2pRevokeEventHandler() {
        // Setup
        final JSONObject request = new JSONObject();
        request.put("eventName", "p2pRevokeEvent");
        request.put("workOrderId", 1554435596820437266L);

        // 工单处理人
        final BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(6041735L);
        userInfo.setUsername("张微1");
        userInfo.setLoginName("3040840");

        // Run the test
        final Object result = workOrderService.eventHandler(request, userInfo);

        // Verify the results
        assertThat(result).isEqualTo(1554435596820437266L);
    }
}
