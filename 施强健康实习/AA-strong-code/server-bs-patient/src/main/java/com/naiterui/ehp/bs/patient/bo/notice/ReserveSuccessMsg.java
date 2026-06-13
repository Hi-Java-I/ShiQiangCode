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
 *
 * @author zhangzhenwu
 */
@Data
@Builder
@AllArgsConstructor
public class ReserveSuccessMsg extends BaseNotice {


    /**
     * 预约订单id
     */
    private String reserveId;
    /**
     * 联系方式
     */
    private String mobile;
    /**
     * 预约时间
     */
    private String reserveDate;
    /**
     * 预约状态
     */
    private String reserveStatus;

    @Override
    public String getTemplateLabel() {
        return "RESERVE_SUCCESS";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("RESERVE_ID", this.reserveId);
        formatMap.put("MOBILE", this.mobile);
        formatMap.put("RESERVE_DATE", this.reserveDate);
        formatMap.put("RESERVE_STATUS", this.reserveStatus);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() &&
                StringUtils.isNotBlank(reserveId) &&
                StringUtils.isNotBlank(mobile) &&
                StringUtils.isNotBlank(reserveDate) &&
                StringUtils.isNotBlank(reserveStatus);
    }

}
