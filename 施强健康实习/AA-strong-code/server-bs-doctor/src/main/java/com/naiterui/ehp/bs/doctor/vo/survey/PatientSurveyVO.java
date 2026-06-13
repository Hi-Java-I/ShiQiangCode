package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/29 下午6:03
 * @since 1.0.0
 */
@Data
public class PatientSurveyVO implements Serializable {
    private static final long serialVersionUID = -2546224115380135527L;

    private Long planSendId;
    private Date writingAt;
    private Date sendAt;
    private String surveyName;
}
