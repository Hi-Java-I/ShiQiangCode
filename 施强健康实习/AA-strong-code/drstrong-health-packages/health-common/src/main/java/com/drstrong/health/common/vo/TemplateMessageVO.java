package com.drstrong.health.common.vo;

import java.io.Serializable;

/**
 * 消息推送bo

 * @Date:2018/10/31
 * @Time:14:12
 * @Version:V1.0
 */
public class TemplateMessageVO implements Serializable {

    private static final long serialVersionUID = -5137766001523452540L;

    private Integer platformId;//平台id

    private Integer templateId;//模板id

    private Object paramData;//模板参数对象

    public TemplateMessageVO() {

    }

    public TemplateMessageVO(Integer platformId, Integer templateId, Object paramData) {
        this.platformId = platformId;
        this.templateId = templateId;
        this.paramData = paramData;
    }

    public Integer getPlatformId() {
        return platformId;
    }

    public void setPlatformId(Integer platformId) {
        this.platformId = platformId;
    }

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }

    public Object getParamData() {
        return paramData;
    }

    public void setParamData(Object paramData) {
        this.paramData = paramData;
    }


}
