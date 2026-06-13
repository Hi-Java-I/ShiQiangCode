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
public class BussAfterInfoReq extends BaseVO {
    private static final long serialVersionUID = -2898799845620863929L;
    @NotNull
    private String businessType;
    @NotNull
    private String bussID;
    @NotNull
    private String evaluateID;
    private String deptName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    private String doctorName;
    private Integer satisfaction;
    private Double scoring;
    private String evaluation;
    private String complaints;
    private String evaluationPeople;
    @NotNull
    private Date evaluationTime;
    @NotNull
    private Date updateTime = new Date();
}