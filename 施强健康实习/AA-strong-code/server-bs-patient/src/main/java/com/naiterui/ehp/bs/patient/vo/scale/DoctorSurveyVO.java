package com.naiterui.ehp.bs.patient.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author liping
 * @since 2023/7/21
 */
@Data
public class DoctorSurveyVO implements Serializable {

    private static final long serialVersionUID = -8698223390860434309L;

    @ApiModelProperty("疾病名称")
    private String illnessName;

    @ApiModelProperty("关联量表id")
    private List<Long> surveyIdList;

}
