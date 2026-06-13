package com.drstrong.health.im.domain.message;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 定向消息
 *
 * @Author: zsy
 * @Date: 2024/11/20 16:53
 */
@Data
public class DirectedMessage {

    /**
     * 发送者
     */
    private String from;

    /**
     * 接收群聊的id，只能传一个！但是环信的入参是List
     */
    private List<String> to;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 自定义消息体
     */
    private MessageBody body;

    /**
     * 扩展字段
     */
    private DirectedExt ext;

    /**
     * 在群聊内可接受到消息的用户
     */
    private List<String> users;

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class DirectedBody extends MessageBody {
        /**
         * 业务类型
         */
        private String customEvent;

        /**
         * 业务类型
         */
        private Map<String, Object> customExts;
    }

    @Data
    public static class DirectedExt {
        /**
         * 是否发送静默消息：
         * true：是；
         * （默认）false：否。
         * 发送静默消息指用户离线时，环信即时通讯 IM 服务不会通过第三方厂商的消息推送服务向该用户的设备推送消息通知。
         * 因此，用户不会收到消息推送通知。当用户再次上线时，会收到离线期间的所有消息。发送静默消息和免打扰模式下均为
         * 不推送消息，区别在于发送静默消息为发送方设置不推送消息，而免打扰模式为接收方设置在指定时间段内不接收推送通知。
         */
        private Boolean em_ignore_notification = Boolean.TRUE;
        private List<String> fake_direct_users;

        /**
         * 各端消息是否可见
         */
        private List<Integer> imVisibleSetting;

        /**
         * 各端红点是否可见
         */
        private List<Integer> imRedDotReminderSetting;
    }

}
