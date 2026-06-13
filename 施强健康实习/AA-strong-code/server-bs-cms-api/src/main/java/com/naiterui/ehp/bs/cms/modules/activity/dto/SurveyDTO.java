package com.naiterui.ehp.bs.cms.modules.activity.dto;


import lombok.Data;

import java.util.Date;

@Data
public class SurveyDTO {
    private Date writingAt;
    private String name;
    private Integer surveyScore;
    private Long patientId;
    private Integer surveyShape;
    private String answerDetail;
}
