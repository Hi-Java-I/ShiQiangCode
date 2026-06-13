package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
@Data
public class RecipeIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = -6884624083845739954L;

    private String hosCode;
    private String hosName;
    @NotNull
    private String bussID;
    private String bussSource;
    @NotNull
    private String originalDiagnosis;
    @NotNull
    private String subjectCode;
    private String subjectName;
    private String deptID;
    private String deptName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    private String doctorName;
    private String auditDoctorId;
    @NotNull
    private String auditDoctorCertID;
    private String auditDoctor;
    private Date checkDate;
    private String patientCardType = "1";
    private String patientId;
    @NotNull
    @EncryptField
    private String patientCertID;
    private String patientName;
    private Integer age;
    private String sex;
    @EncryptField
    private String mobile;
    private String costType;
    private String cardType;
    private String cardNo;
    private String guardianCertID;
    private String guardianName;
    private String allergyInfo;
    private String diseasesHistory;
    @NotNull
    private String recipeUniqueID;
    @NotNull
    private String recipeID;
    private String recipeRecordNo;
    private String rationalFlag = "1";
    private String rationalDrug = "审核通过";
    private String CAInfo;
    private String icdCode;
    private String icdName;
    private String recipeType;
    private Integer packetsNum;
    @NotNull
    private Date datein;
    private Integer effectivePeriod;
    private Date startDate;
    private Date endDate;
    private Double totalFee;
    private String isPay;
    private String tradeNo;
    private String verificationStatus = "1";
    private Date verificationTime;
    @NotNull
    private Date updateTime = new Date();
    private Long recommid;
    private Long sqlDoctorId;
    @ExcelIgnore
    private List<RecipeDetailIndicatorsReq> orderList;
}