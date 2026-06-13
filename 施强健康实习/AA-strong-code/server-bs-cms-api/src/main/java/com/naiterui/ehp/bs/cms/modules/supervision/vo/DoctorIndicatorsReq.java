package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/17
 * @Description:
 */
@Data
public class DoctorIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = -4973363307311348765L;
    @NotNull
    private String organID;
    @NotNull
    private String organName;
    @NotNull
    private String doctorID;
    @NotNull
    private String doctorName;
    @NotNull
    private String doctorCertID;
    private String mobile;
    private String sex;
    private Date birthday;
    private String national;
    private String doctorTileID;
    private String doctorTile;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    @NotNull
    private String deptID;
    @NotNull
    private String deptName;
    private String doctorCertCode;
    private String doctorWorkCode;
    @NotNull
    private String doctorUnitName;
    private String doctorAreaName;
    private String firstWorkUnitId;
    private String firstUnitName;
    private String firstAreaName;
    private String secondWorkUnitId;
    private String secondWordName;
    private String secondAreaName;
    private String thirdWorkUnitId;
    private String thirdWordName;
    private String thirdAreaName;
    private String doctorOrganName;
    private Date doctorWorkDate;
    private String doctorWorkType;
    private Integer doctorYears;
    private String policyNo;
    private Date policyStartDate;
    private Date policyEndDate;
    @NotNull
    private Date updateTime = new Date();
}