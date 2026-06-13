package com.drstrong.health.message.model.response.notice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 处方生成订阅消息
 * 处方23小时未购即将失效通知订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Data
@Builder
@AllArgsConstructor
public class RecomInfoMsg extends BaseNotice {

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 处方类别
     */
    private String recomType;

    /**
     * 价格
     */
    private String price;

    /**
     * 消息文案
     */
    private String remark;

    @Override
    public String getTemplateLabel() {
        return "RECOM_INFO";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("DOCTOR_NAME", this.doctorName);
        formatMap.put("RECOM_TYPE", this.recomType);
        formatMap.put("PRICE", this.price);
        formatMap.put("REMARK", this.remark);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNotBlank(doctorName);
    }

}
