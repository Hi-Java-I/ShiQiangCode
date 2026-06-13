package com.naiterui.ehp.bs.patient.vo.message;

import java.io.Serializable;
import java.util.Map;

/**

 * @Date:2018/11/1
 * @Time:13:24
 * @Version:V1.0
 */
public class MessageTest implements Serializable {

    private static final long serialVersionUID = -5137766001523452540L;


    private Integer platformId;//平台id

    private Integer templateId;//模板id

    private Map<String,String> paramData;//模板参数对象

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

    public Map<String, String> getParamData() {
        return paramData;
    }

    public void setParamData(Map<String, String> paramData) {
        this.paramData = paramData;
    }
}
