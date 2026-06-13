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
public class UnitIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = 4170321415069195965L;
    private String secondName;
    private String introduction;
    @NotNull
    private String internetPermit;
    private String registerNumber;
    private String levelId;
    private String categoryId;
    private String grade;
    private String doctorProtocol;
    private String userProtocol;
    private String legalRepresentative;
    private String chargeRepresentative;
    @NotNull
    private String areaCode;
    private String address;
    private String postcode;
    private String areaName;
    private String authority;
    private Date passDate;
    private String passCode;
    private Date beginDate;
    private Date endDate;
    private String telNum;
    @NotNull
    private Date updateTime = new Date();
}