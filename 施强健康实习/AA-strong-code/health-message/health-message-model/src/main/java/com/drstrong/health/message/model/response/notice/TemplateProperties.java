package com.drstrong.health.message.model.response.notice;

import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.List;


public class TemplateProperties {
    private String label;
    private String templateId;
    private List<Content> content;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }


    /**
     * 模板配置内存共享，每次发送拷贝模板内容做格式化处理
     *
     * @return
     */
    public List<Content> cloneContent() {
        List<Content> contentList = new ArrayList<>();
        BeanUtil.copyList(content, contentList, TemplateProperties.Content.class);
        return contentList;
    }

    public void setContent(List<Content> content) {
        this.content = content;
    }

    public static class Content {
        private String key;
        private String value;
        private String color;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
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


