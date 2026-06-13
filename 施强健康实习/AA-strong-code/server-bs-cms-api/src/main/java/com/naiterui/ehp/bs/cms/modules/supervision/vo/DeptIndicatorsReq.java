package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
@Data
public class DeptIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = -8761460434189295973L;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    @NotNull
    private String deptID;
    @NotNull
    private String deptName;
    private String deptType;
    private String desc;
    private String note;
    @NotNull
    private Date updateTime = new Date();
    private String deputyDoctorCertID;
    private String deputyDoctorName;
    private String principalDoctorCertID;
    private String principalDoctorName;
}