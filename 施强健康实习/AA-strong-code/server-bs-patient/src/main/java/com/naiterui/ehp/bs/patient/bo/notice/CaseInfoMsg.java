package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: zkp
 * @date: 2021/9/28
 */

@Data
@Builder
public class CaseInfoMsg extends BaseNotice{

    /**
     * 医生姓名
     */
    private String doctorName;

    @Override
    public String getTemplateLabel() {
        return "CASE_INFO";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("DOCTOR_NAME", this.doctorName);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNoneBlank(doctorName);
    }
}
