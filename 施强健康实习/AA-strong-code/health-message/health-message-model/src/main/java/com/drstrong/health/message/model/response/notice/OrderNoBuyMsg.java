package com.drstrong.health.message.model.response.notice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 处方未购订阅消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/24
 */
@Data
@Builder
@AllArgsConstructor
public class OrderNoBuyMsg extends BaseNotice {

    /**
     * 价格
     */
    private String price;


    @Override
    public String getTemplateLabel() {
        return "ORDER_NO_BUY";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("PRICE", this.price);
        super.formatData(contentList, formatMap);
    }
}
