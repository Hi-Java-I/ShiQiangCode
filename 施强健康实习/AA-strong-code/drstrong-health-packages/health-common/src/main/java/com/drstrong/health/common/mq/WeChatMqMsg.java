package com.drstrong.health.common.mq;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.mq.support.IMqMessage;
import com.drstrong.health.common.utils.UserUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * im转发到微信公众号消息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeChatMqMsg extends BaseMessage {


    /**
     * 环信消息id，也可作为mq消息唯一标识
     */
    private String msgId;

    /**
     * 发送者（医生或医助）id，用户中心id，也是环信的用户名
     */
    private Long fromId;

    /**
     * 发送者类型 ,0患者，1医生，6医助
     * @see UserTypeEnum
     */
    private Integer fromType;

    /**
     * 接收者（患者）id，用户中心id，也是环信的用户名
     */
    private Long toId;

    /**
     * 消息类型,普通消息统一使用编码：20000
     * @see com.drstrong.health.common.enums.MsgTypeEnum
     */
    private Integer msgType;

    /**
     * 环信消息内容转发到微信公众号
     */
    private Map<String,Object> data;

    @Override
    public String getSerialNumber() {
        return this.msgId;
    }
}
