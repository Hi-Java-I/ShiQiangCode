package com.naiterui.ehp.bs.patient.bo.notice;


import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OrderRefund extends BaseNotice{

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 订单id
     */
    private String refundPrice;

    /**
     * 发货时间 精确到分
     * @return
     */
    private String refundTime;


    @Override
    public String getTemplateLabel() {
        return "ORDER_REFUND";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("orderSn", this.getOrderSn());
        formatMap.put("refundPrice", this.getRefundPrice());
        formatMap.put("refundTime", this.getRefundTime());
        super.formatData(contentList, formatMap);
    }
}
