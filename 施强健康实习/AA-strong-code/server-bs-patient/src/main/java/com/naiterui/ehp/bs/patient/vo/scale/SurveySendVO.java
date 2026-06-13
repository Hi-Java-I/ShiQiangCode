package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/28 下午6:32
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendVO implements Serializable {
    private static final long serialVersionUID = 4965842057221513950L;

    private String aimUrl;
    private Boolean answered;
    private Long doctorId;
    private Long patientId;
    private Long planId;
    private Long surveyId;
    private Long surveyUrl;
    private Boolean surveyNew;
    private Integer status;
    private Date sendAt;
    private Long recomId;
    private Long sessionId;
    private Integer planDay;
    private Integer planNumber;
    private Long planSendId;
    private Date writingAt;
    private Date referenceAt;

}
