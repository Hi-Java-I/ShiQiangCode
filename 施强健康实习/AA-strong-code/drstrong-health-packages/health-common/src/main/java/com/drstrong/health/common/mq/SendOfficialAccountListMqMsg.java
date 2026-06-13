package com.drstrong.health.common.mq;

import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/11/14 18:02
 */
@Data
public class SendOfficialAccountListMqMsg extends BaseMessage {
    private List<SendOfficialAccountMqMsg> list;
}
