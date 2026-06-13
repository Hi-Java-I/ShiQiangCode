package com.drstrong.health.message.model.weChat;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.Map;


/**
 * 【微信接口协议】 小程序订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Data
public class SubscribeMsg implements Serializable {
    private static final long serialVersionUID = -3948836397887985323L;

    @JsonProperty("touser")
    private String toUser;

    @JsonProperty("template_id")
    private String templateId;

    @JsonProperty("page")
    private String page;

    private Map<String, Data> data;

    public SubscribeMsg(String openId, String templateId, String page) {
        this.toUser = openId;
        this.templateId = templateId;
        this.page = page;
    }

    public static class Data {
        private Object value;
        private String color;

        public Data(Object value, String color) {
            this.value = value;
            this.color = color;
        }

        public Object getValue() {
            return value;
        }

        public void setValue(Object value) {
            this.value = value;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }

        @Override
        public String toString() {
            return ToStringBuilder.reflectionToString(this);
        }
    }

}
