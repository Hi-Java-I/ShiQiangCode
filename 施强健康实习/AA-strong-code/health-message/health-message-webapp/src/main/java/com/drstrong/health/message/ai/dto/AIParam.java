package com.drstrong.health.message.ai.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/26
 */
@Data
@NoArgsConstructor
public class AIParam {

    private String m = "question_answer";
    private Problem p;


    @Data
    public static class Problem {

        private String prompt;

        private String conversation_id = "0";

        private String model_provider;

        @ApiModelProperty("AI风格")
        private Integer style;

        @ApiModelProperty("是否流式")
        private Boolean streaming;

        @ApiModelProperty("是否刷新")
        private Boolean refresh;

        @ApiModelProperty("诊断")
        private String diagnosis;

        @ApiModelProperty("性别")
        private String sex;

        @ApiModelProperty("诊断时间")
        private String diagnosis_time;

        @ApiModelProperty("年龄")
        private String age;

        public Problem(String prompt) {
            this.prompt = prompt;
        }

        public Problem(String prompt, Integer style, Boolean streaming, Boolean refresh) {
            this.prompt = prompt;
            this.style = style;
            this.streaming = streaming;
            this.refresh = refresh;
        }
    }

    public AIParam(String question) {
        this.p = new Problem(question);
    }

    public AIParam(String version, String question, Integer style, Boolean streaming, Boolean refresh) {
        this.p = new Problem(question, style, streaming, refresh);
        this.m = version;
    }


}
