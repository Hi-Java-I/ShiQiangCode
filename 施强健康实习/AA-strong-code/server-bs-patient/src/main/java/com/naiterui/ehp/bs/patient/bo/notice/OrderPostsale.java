package com.naiterui.ehp.bs.patient.bo.notice;


import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OrderPostsale extends BaseNotice{

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 售后编号
     */
    private String salesSn;

    /**
     * 售后状态
     */
    private String salesStatusStr;

    /**
     * 发货时间 精确到分
     * @return
     */
    private String salesTime;


    @Override
    public String getTemplateLabel() {
        return "ORDER_POSTSALE";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("orderSn", this.getOrderSn());
        formatMap.put("salesSn", this.getSalesSn());
        formatMap.put("salesStatusStr", this.getSalesStatusStr());
        formatMap.put("salesTime", this.getSalesTime());
        super.formatData(contentList, formatMap);
    }
}
