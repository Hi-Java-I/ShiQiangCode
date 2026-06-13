package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 私聊消息类型
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 15:30.
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("私聊消息类型")
@Deprecated
public enum PrivateChatMessageType implements BaseCode<String, String> {
    TEXT("txt", "文本"),
    IMAGE("img", "图片"),
    VOICE("audio", "语音"),
    VIDEO("video", "视频");

    private final String code;
    private final String name;
}
