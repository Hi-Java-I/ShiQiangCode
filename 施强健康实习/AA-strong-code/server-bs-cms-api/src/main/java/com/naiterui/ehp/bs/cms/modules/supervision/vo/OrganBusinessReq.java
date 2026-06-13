package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description: 诊疗科目开通备案接口
 */
@Data
public class OrganBusinessReq extends BaseVO {
    private static final long serialVersionUID = 5479885064548452382L;
    
    @NotNull
    private String businessType;
    @NotNull
    private Date applyDate = new Date();
}