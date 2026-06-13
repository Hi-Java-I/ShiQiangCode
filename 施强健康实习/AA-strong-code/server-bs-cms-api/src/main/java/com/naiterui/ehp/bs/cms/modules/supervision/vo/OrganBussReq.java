package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description: 机构诊疗业务备案接口
 */
@Data
public class OrganBussReq extends BaseVO {
    private static final long serialVersionUID = -1886022397265418774L;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    private String desc;
    private String note;
    @NotNull
    private Date applyDate = new Date();
}