package com.naiterui.ehp.bs.cms.modules.activity.dto;

import lombok.Data;

import java.util.Date;

@Data
public class CheckListDTO {
    private Date uploadTime;
    private Long patientId;
    private String answerDetail;
    private String checklistId;
}
