package com.naiterui.ehp.bs.patient.bo.notice;

import cn.hutool.core.text.CharSequenceUtil;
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
 * @data 2023/8/31 15:17
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReserveNotice extends BaseNotice {
    /**
     * 医生
     */
    private String doctorName;

    /**
     * 取消时间
     */
    private String reserveDate;

    /**
     * 取消原因
     */
    private String content;

    @Override
    public String getTemplateLabel() {
        return "OFFLINE_CASE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("doctorName", this.getDoctorName());
        formatMap.put("content", this.getContent());
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return CharSequenceUtil.isNotEmpty(getDoctorName()) && CharSequenceUtil.isNotEmpty(getContent());
    }
}
