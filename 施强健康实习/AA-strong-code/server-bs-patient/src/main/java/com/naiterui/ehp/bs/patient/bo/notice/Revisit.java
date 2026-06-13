package com.naiterui.ehp.bs.patient.bo.notice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;

/**
 * 随访提醒
 *
 * @author zhoupeipei
 * @date 2019-06-19 15:44
 * @since 1.0.0
 */
@Data
public class Revisit extends BaseNotice {
    private static final long serialVersionUID = -2706770397358774531L;
    /**
     * 医生
     */
    private String doctorName;

    public Revisit(String openId, String doctorName) {
        super.setOpenId(openId);
        this.doctorName = doctorName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    @Override
    public String getTemplateLabel() {
        return "REVISIT";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("DOCTOR_NAME", this.getDoctorName());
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
