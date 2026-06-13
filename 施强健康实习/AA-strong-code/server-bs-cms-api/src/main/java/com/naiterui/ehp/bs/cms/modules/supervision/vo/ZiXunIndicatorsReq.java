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
public class ZiXunIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = 2679518579667315946L;
    @NotNull
    private String bussID;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    private String doctorName;
    private String patientCertType;
    private String patientCertID;
    private String patientName;
    private Integer age;
    //1男 2女 3未知
    private String sex;
    private String mobile;
    private String consultationType;
    private String onsultationAttribute;
    private Date applyDate;
    private Date startDate;
    private Date endDate;
    private String paymentChannel;
    private Double consultationPrice;
    private String content;
    @NotNull
    private String answerFlag;
    private Date refuseTime;
    private String refuseReason;
    private String refuseType;
    private String processDataURL;
    @NotNull
    private Date updateTime = new Date();
    private String deptID;
    private String deptName;
}