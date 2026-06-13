package com.naiterui.ehp.bs.patient.prodocl.wechat;

import java.io.Serializable;
import java.util.List;

import javax.persistence.Id;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 微信模板消息
 *
 * @author zhoupeipei
 * @date 2019/4/8 下午6:08
 * @since 1.0.0
 */
public class Template implements Serializable {
    private static final long serialVersionUID = -374316457094545902L;
    @Id
    private String id;
    private String sn;
    /**
     * 微信模板id，发送时必须
     */
    private String templateId;
    /**
     * 模板名称
     */
    private String name;
    /**
     * 模板消息跳转地址
     */
    private String url;
    /**
     * 小程序模板消息目标小程序appid
     */
    private String mpAppId;
    /**
     * 小程序目标页面
     */
    private String mpPage;

    /**
     * 模板消息内容自定义参数列表
     */
    private List<DataItem> dataItems;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMpAppId() {
        return mpAppId;
    }

    public void setMpAppId(String mpAppId) {
        this.mpAppId = mpAppId;
    }

    public String getMpPage() {
        return mpPage;
    }

    public void setMpPage(String mpPage) {
        this.mpPage = mpPage;
    }

    public List<DataItem> getDataItems() {
        return dataItems;
    }

    public void setDataItems(List<DataItem> dataItems) {
        this.dataItems = dataItems;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

    /**
     * 模板消息自定义参数
     */
    public static class DataItem implements Serializable {
        private static final long serialVersionUID = 4172271864395865041L;
        /**
         * 参数名
         */
        private String key;
        /**
         * 文案内容
         */
        private String value;
        /**
         * 字体颜色
         */
        private String color;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return ToStringBuilder.reflectionToString(this);
        }
    }
}
