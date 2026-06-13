package com.naiterui.ehp.bs.cms.modules.supervision.po;

import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/17
 * @Description:
 */
@Data
public class ConsultPO {
    private String bussID;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    //医师所属科室代码
    private String deptID;
    //医师所属科室名称
    private String deptName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    private String doctorName;
    private Long patientId;
    private String patientCertType = "1";
    private String patientName;
    @EncryptField
    private String patientCertID;
    private Integer age;
    private String sex;
    @EncryptField
    private String mobile;
    private String consultationType = "1";
    private String onsultationAttribute = "1";
    private Date applyDate;
    private Double consultationPrice = 0.00;
    private String content;
    @NotNull
    private String answerFlag = "1";
    @NotNull
    private Date updateTime = new Date();
    private String sessionId;
    private Long sqlDoctorId;
    //咨询开始时间
    private Date startDate;
    //咨询结束时间
    private Date endDate;
   
}