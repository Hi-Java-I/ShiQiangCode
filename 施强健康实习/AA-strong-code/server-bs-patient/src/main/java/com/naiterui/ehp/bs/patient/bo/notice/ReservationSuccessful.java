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
public class ReservationSuccessful extends BaseNotice {

    private String reserveDate;

    private String content;

    private String reserveId;

    @Override
    public String getTemplateLabel() {
        return "RESERVATION_SUCCESSFUL";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("reserveDate", this.getReserveDate());
        formatMap.put("content", this.getContent());
        formatMap.put("reserveId", this.getReserveId());
        super.formatData(contentList, formatMap);
    }
}
