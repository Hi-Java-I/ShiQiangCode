package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author liping
 * @since 2023/8/21
 */
@Data
@Builder
public class ReserveDoctorAdviceRemindMsg extends BaseNotice {

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 医嘱内容
     */
    private String content;

    @Override
    public String getTemplateLabel() {
        // todo 待替换为正确的模板消息
        return "OFFLINE_CASE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("content", this.getContent());
        super.formatData(contentList, formatMap);
    }

}
