package com.drstrong.ai.assistant.pojo.DO;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ai关键词DO
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:36 2025/8/11
 * @description ：ai关键词DO
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("ai_key_word")
public class AiKeyWordDO extends BaseDO {

    /**
     * 关键词类型
     */
    private String keyWordType;

    /**
     * 关键词
     */
    private String keyWord;
}
