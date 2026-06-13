package com.naiterui.ehp.bs.patient.bo.notice;


import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.Builder;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OrderDelivery  extends BaseNotice{

    /**
     * 订单id
     */
    private String id;

    /**
     * 订单编码
     */
    private String orderSn;

    /**
     * 物流编号
     */
    private String deliveryId;
    /**
     * 物流公司
     */

    private String logisticseCompany;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 发货时间 精确到分
     * @return
     */
    private String time;


    @Override
    public String getTemplateLabel() {
        return "ORDER_DELIVERY";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("id", this.getId());
        formatMap.put("orderSn", this.getOrderSn());
        formatMap.put("deliveryId", this.getDeliveryId());
        formatMap.put("logisticseCompany", this.getLogisticseCompany());
        formatMap.put("userName", this.getUserName());
        formatMap.put("time", this.getTime());
        super.formatData(contentList, formatMap);
    }
}
