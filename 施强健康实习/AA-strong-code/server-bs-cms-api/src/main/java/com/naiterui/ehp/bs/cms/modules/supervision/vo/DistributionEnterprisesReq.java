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
public class DistributionEnterprisesReq extends BaseVO {
    private static final long serialVersionUID = 7915859068738829845L;

    @NotNull
    private String pharmEnterprisesCode;
    @NotNull
    private String pharmEnterprisesName;
    @NotNull
    private Integer isOwnLogistics;
    private String logisticsName;
    @NotNull
    private String validFlag;
    @NotNull
    private Date uploadTime = new Date();
}