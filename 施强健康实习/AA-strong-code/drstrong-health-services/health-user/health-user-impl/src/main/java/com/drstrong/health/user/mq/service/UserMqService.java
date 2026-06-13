package com.drstrong.health.user.mq.service;

import com.drstrong.health.common.mq.AgentStatusInquiryMsg;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
public interface UserMqService {

    void realNameInformationAuthentication(AgentStatusInquiryMsg msg);

    void signProtocol(AgentStatusInquiryMsg msg);
}
