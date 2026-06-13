package com.drstrong.ai.assistant.core.chatmodel;

import cn.hutool.extra.spring.SpringUtil;
import com.drstrong.ai.assistant.model.enums.ChatModelEnum;
import org.springframework.ai.chat.model.ChatModel;

/**
 * 模型抽象工厂
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:16 2025/7/3
 * @description ：模型抽象工厂
 */
public class ChatModelFactory {

    public static ChatModel getChatModel(String modelCode) {
        ChatModelEnum chatModelEnum = ChatModelEnum.getByCode(modelCode);
        return SpringUtil.getBean(chatModelEnum.getCode());
    }
}
