package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 处方23小时未购即将失效通知模板
 * @author zhangzhenwu
 */
@Data
@Builder
@AllArgsConstructor
public class RecomInfoMsg extends BaseNotice{

    private static final long serialVersionUID = -6118745842631269901L;

    /**
     * 患者姓名
     */
    private String patientName;

    private String recomTime;

    private String department;

    private String hospital;


    @Override
    public String getTemplateLabel() {
        return "RECOM_INFO";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("PATIENT_NAME", this.patientName);
        formatMap.put("RECOM_TIME", this.recomTime);
        formatMap.put("DEPARTMENT", this.department);
        formatMap.put("HOSPITAL", this.hospital);
        super.formatData(contentList, formatMap);
    }
    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNoneBlank(patientName)
                && StringUtils.isNoneBlank(recomTime)
                && StringUtils.isNoneBlank(department)
                && StringUtils.isNoneBlank(hospital);
    }

}
