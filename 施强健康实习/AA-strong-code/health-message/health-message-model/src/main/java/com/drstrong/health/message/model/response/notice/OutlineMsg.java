package com.drstrong.health.message.model.response.notice;

import lombok.*;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 患者消息默认订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Data
@Builder
@AllArgsConstructor
public class OutlineMsg extends BaseNotice {

    /**
     * 提醒内容
     */
    private String consultMsg;
    /**
     * 医生姓名
     */
    private String doctorName;


    @Override
    public String getTemplateLabel() {
        return "OUTLINE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("CONSULT_MSG", this.consultMsg);
        formatMap.put("DOCTOR_NAME", this.doctorName);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNotBlank(doctorName);
    }

}


