package com.drstrong.health.uaa.mq.support;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqMsg<T> {
    private String topic;

    private String tags;

    private T content;

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getTags() {
        return StringUtils.isEmpty(tags) ? StringUtils.EMPTY : ":" + tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getContent() {
        return JSON.toJSONString(content);
    }

    public void setContent(T content) {
        this.content = content;
    }
}
