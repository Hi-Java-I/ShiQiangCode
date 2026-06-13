package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 随访提醒
 *
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsultRemindContentMsg extends BaseNotice {
    private static final long serialVersionUID = -2706770397358774531L;
    /**
     * 医生
     */
    private String doctorName;


    /**
     * 内容时间
     */
    private String remindTime;


    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public String getTemplateLabel() {
        return "CONSULT_REMIND_CONTENT";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("remindTime", this.getRemindTime());
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        if (super.validate() && StringUtils.isNotBlank(doctorName)) {
            return true;
        } else {
            return false;
        }
    }
}
