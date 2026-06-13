package com.drstrong.ai.assistant.pojo.DO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
@ToString
@TableName("ai_llm_justice")
public class AiLlmJusticeDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String chatId;

    private String question; // 用户问题

    @JsonProperty("agent_reply")
    private String agentReply; // 测试组回复

    @JsonProperty("baseline_reply")
    private String baselineReply; // 基准回复

    private String winner; // 胜者

    @JsonProperty("score_difference")
    private Double scoreDifference;

    @JsonProperty("dimension_comparison")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, DimensionScore> dimensionComparison;

    private String analysis;

    private String recommendation;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Data
    public static class DimensionScore {
        @JsonProperty("A")
        private Double a;

        @JsonProperty("B")
        private Double b;

        private String winner;

        @Override
        public String toString() {
            return String.format("{A=%.1f, B=%.1f, winner=%s}", a, b, winner);
        }
    }
}