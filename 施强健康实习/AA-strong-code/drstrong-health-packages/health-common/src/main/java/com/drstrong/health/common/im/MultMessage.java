package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多选消息卡片 29999
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MultMessage implements ImMessage {
    /**
     * id
     */
    private String multMsgId;

    /**
     * 标题
     */
    private String title;

    /**
     * 默认展示三条，json字符串
     * 例子：'["患者：好的谢谢医生，吃完之后感觉好多了","患者：[图片]", "王二：好的及时复诊"]'
     */
    private String messages;

    /**
     * 消息源类型：1群聊、2单聊（2023.3.16暂无）
     */
    private Integer resourceType;

    /**
     * 消息源，例如存储groupId表示从哪个群里转发出来的
     */
    private String resource;

}
