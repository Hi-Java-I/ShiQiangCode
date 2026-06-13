package com.drstrong.ai.assistant.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Author: zsy
 * @Date: 2025/11/20 09:44
 * 知识库关键词枚举，用于标识不同的知识库功能关键词
 */
@Getter
@AllArgsConstructor
public enum KnowledgeKeywordEnum {

    CHANGE_ADDRESS("{change_address}", "[修改收货地址]"),
    VIEW_ORDER("{view_order}", "[查看订单]"),
    INVOICE("{invoice}", "[开具发票]"),
    TRACK_SHIPMENT("{track_shipment}", "[查看物流]"),
    CONSULT_DOCTOR("{consult_doctor}", "[咨询医生]"),
    TRANSFER_LIVE_AGENT("{transfer_live_agent}", "[转人工]"),
    RE_INVOICE("{re_invoice}", "[重新开发票]"),
    ;

    private String code;
    private String desc;

    /**
     * 根据code获取枚举对象
     *
     * @param code 编码
     * @return 枚举对象
     */
    public static KnowledgeKeywordEnum getByCode(String code) {
        return Arrays.stream(KnowledgeKeywordEnum.values())
                .filter(item -> item.code.equals(code))
                .findFirst()
                .orElse(null);
    }

    /**
     * 将输入字符串中所有匹配枚举code的部分替换为对应的desc
     *
     * @param input 输入字符串
     * @return 替换后的字符串
     */
    public static String replaceCodeWithDesc(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        String result = input;
        for (KnowledgeKeywordEnum keyword : KnowledgeKeywordEnum.values()) {
            result = result.replace(keyword.getCode(), keyword.getDesc());
        }
        return result;
    }
}