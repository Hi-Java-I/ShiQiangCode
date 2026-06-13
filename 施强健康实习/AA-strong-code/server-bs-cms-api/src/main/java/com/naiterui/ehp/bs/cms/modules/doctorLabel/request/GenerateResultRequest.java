package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class GenerateResultRequest {

//    private String labelId;

//    private List<String> labelId;

//    private List<Integer> labelTemplateList;

    private Integer labelTemplate;

    private Date nowLabelDate;

    private Date beforeLabelDate;

}
