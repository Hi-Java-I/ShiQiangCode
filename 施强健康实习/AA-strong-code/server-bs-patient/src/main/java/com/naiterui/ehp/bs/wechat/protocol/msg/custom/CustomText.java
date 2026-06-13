package com.naiterui.ehp.bs.wechat.protocol.msg.custom;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 文本消息
 *
 * @author zhoupeipei
 * @date 2019/3/4 下午2:36
 * @since 1.0.0
 */
public class CustomText implements Serializable {

    private static final long serialVersionUID = 2088885419156160076L;
    /**
     * 文本内容
     */
    private String content;

    public CustomText(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
