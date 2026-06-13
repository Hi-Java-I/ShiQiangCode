package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/7 10:53
 */

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpReminder extends BaseNotice {

    private String doctorName;

    private String content;

    private String remark;

    @Override
    public String getTemplateLabel() {
        return "FOLLOW_UP_REMINDER";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("content", this.getContent());
        formatMap.put("remark", this.getRemark());
        super.formatData(contentList, formatMap);
    }
}
