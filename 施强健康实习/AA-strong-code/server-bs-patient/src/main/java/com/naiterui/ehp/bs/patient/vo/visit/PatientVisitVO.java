package com.naiterui.ehp.bs.patient.vo.visit;

/**
 * 用户回答记录

 * @version 2016年11月10日 下午4:28:29
 */
public class PatientVisitVO {
    private Integer questionIndex;
    private Integer answerType;
    private Integer[] selection;
    private String answer;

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

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Integer[] getSelection() {
        return selection;
    }

    public void setSelection(Integer[] selection) {
        this.selection = selection;
    }

}
