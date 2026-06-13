package com.naiterui.ehp.bs.patient.vo.visit;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 随访问题+答案选项

 * @version 2016年11月10日 下午3:16:49
 */
public class PatientVisitQuestionVO {

    @JsonInclude(Include.NON_NULL)
    private String question;

    @JsonInclude(Include.NON_NULL)
    private Integer questionIndex;

    @JsonInclude(Include.NON_NULL)
    private Integer answerType;

    @JsonInclude(Include.NON_NULL)
    private List<PatientVisitOptionVO> options;

    @JsonInclude(Include.NON_NULL)
    private String answer = "";

    public String getQuestion() {
        return this.question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public Integer getQuestionIndex() {
        return this.questionIndex;
    }

    public void setQuestionIndex(Integer questionIndex) {
        this.questionIndex = questionIndex;
    }

    public Integer getAnswerType() {
        return this.answerType;
    }

    public void setAnswerType(Integer answerType) {
        this.answerType = answerType;
    }

    public List<PatientVisitOptionVO> getOptions() {
        return this.options;
    }

    public void setOptions(List<PatientVisitOptionVO> options) {
        this.options = options;
    }

    public String getAnswer() {
        return this.answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
