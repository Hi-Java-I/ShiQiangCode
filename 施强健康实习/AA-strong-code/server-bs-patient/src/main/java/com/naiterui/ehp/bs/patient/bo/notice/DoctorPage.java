package com.naiterui.ehp.bs.patient.bo.notice;


import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DoctorPage extends BaseNotice{

    /**
     * 患者姓名
     */
//    private String patientName;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 时间
     */
    private String time;


    @Override
    public String getTemplateLabel() {
        return "BIND_DOCTOR_PAGE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
//        formatMap.put("patientName", this.getPatientName());
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("time", this.getTime());
        super.formatData(contentList, formatMap);
    }
}
