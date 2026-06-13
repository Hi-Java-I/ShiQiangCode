package com.naiterui.ehp.bs.wechat.protocol.msg.template;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 跳url的小程序
 * @author zhoupeipei
 * @date 2019-06-18 19:54
 * @since 1.0.0
 */
public class TemplateUrl extends TemplateMsg {
    private static final long serialVersionUID = 1626585790953146079L;
    private String url;

    public TemplateUrl(String openId,String templateId,String url){
        super(openId,templateId);
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
