package com.drstrong.health.message.model.response.notice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 处方待购提醒 + 处方生成
 * @author wuheng
 */
@Data
@Builder
@AllArgsConstructor
public class NewRecomInfoMsg extends BaseNotice {

    /**
     * 医生姓名
     */
    private String doctorName;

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
        return "NEW_RECOM_EXPIRY_NOTICE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("DOCTOR_NAME", this.doctorName);
        formatMap.put("PRICE", this.price);
        formatMap.put("REMARK", this.remark);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNotBlank(doctorName);
    }

}
