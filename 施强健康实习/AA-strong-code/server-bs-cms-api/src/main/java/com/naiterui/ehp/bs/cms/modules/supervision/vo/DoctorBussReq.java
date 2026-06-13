package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description: 药师诊疗业务开通接口
 */
@Data
public class DoctorBussReq extends BaseVO {
    private static final long serialVersionUID = -4362649663663459231L;
    private String doctorID;
    private String doctorName;
    @NotNull
    private String doctorCertID;
    //1医生，2护士，3药师
    private String doctorWorkType;
    @NotNull
    private String businessType;
    @NotNull
    private Date applyDate = new Date();
}