package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OrderNoBuy extends BaseNotice {

    /**
     * 订单id
     */
    private String id;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 提醒时间
     * @return
     */
    private String time;


    @Override
    public String getTemplateLabel() {
        return "ORDER_NO_BUY";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("id", this.getId());
        formatMap.put("orderSn", this.getOrderSn());
        formatMap.put("time", this.getTime());
        super.formatData(contentList, formatMap);
    }
}
