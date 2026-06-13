package com.naiterui.ehp.bs.doctor.vo.visit;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 随访问题VO

 * @version 2016年11月10日 下午7:40:59
 *
 */
public class DrVisitQuestionVO {
    
    @JsonInclude(Include.NON_NULL)
    private String question;
    
    @JsonInclude(Include.NON_NULL)
    private Integer questionIndex;
    
    @JsonInclude(Include.NON_NULL)
    private Integer answerType;
    
    @JsonInclude(Include.NON_NULL)
    private List<DrVisitOptionVO> options;
    
    @JsonInclude(Include.NON_NULL)
    private String answer = "";

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public Integer getQuestionIndex() {
        return questionIndex;
    }

    public void setQuestionIndex(Integer questionIndex) {
        this.questionIndex = questionIndex;
    }

    public Integer getAnswerType() {
        return answerType;
    }

    public void setAnswerType(Integer answerType) {
        this.answerType = answerType;
    }

    public List<DrVisitOptionVO> getOptions() {
        return options;
    }

    public void setOptions(List<DrVisitOptionVO> options) {
        this.options = options;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
