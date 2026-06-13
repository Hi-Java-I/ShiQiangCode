package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScaleNotFillReminder extends BaseNotice {

    private String doctorName;

    private String content;

    private String remark;

    @Override
    public String getTemplateLabel() {
        return "SCALE_NOT_FILL_REMINDER";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("content", this.getContent());
        super.formatData(contentList, formatMap);
    }
}
