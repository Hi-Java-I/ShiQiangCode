package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
@Data
public class FuzhenIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = 7207986288304616300L;
    @NotNull
    private String bussID;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    private String deptID;
    private String deptName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    @NotNull
    private String doctorName;
    private String patientCertType = "1";
    @NotNull
    private String patientCertID;
    @NotNull
    private String patientName;
    @NotNull
    private Integer age;
    private String sex;
    private String mobile;
    private String returnVisitType;
    private String cardType;
    private String cardNo;
    private String guardianCertID;
    private String guardianName;
    private String diseasesHistory;
    private Date applyDate;
    private Date startDate;
    private Date endDate;
    private String paymentChannel;
    private Double returnVisitPrice;
    @NotNull
    private String answerFlag = "1";
    private Date refuseTime;
    private String refuseReason;
    private String refuseType;
    private String processDataURL;
    @NotNull
    private Date updateTime = new Date();
    private String originalDiagnosis;
    @NotNull
    private String thisDiagnosis;
}