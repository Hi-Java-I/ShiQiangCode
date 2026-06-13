package com.naiterui.ehp.bs.patient.bo.notice;


import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OfflineCase extends BaseNotice{

    /**
     * 患者姓名
     */
//    private String patientName;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 内容
     */
    private String content;


    @Override
    public String getTemplateLabel() {
        return "OFFLINE_CASE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
//        formatMap.put("patientName", this.getPatientName());
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("content", this.getContent());
        super.formatData(contentList, formatMap);
    }
}
