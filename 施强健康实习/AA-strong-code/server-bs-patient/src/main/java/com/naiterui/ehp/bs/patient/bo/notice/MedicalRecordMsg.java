package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 医生病历-医嘱模板
 *
 * @author gaoliangliang
 * @date 2019-07-12 15:44
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
public class MedicalRecordMsg extends BaseNotice {

    private static final long serialVersionUID = -845444713844373783L;

    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 内容详情
     */
    private String content;

    @Override
    public String getTemplateLabel() {
        return "MEDICALRECORD";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("DOCTOR_FULL_NAME", this.doctorName);
        formatMap.put("PROCESS_TIME", DateUtil.parseDateToString(new Date(),DateUtil.DATE_TIME));
        formatMap.put("CONTENT", this.content);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNoneBlank(doctorName);
    }

}
