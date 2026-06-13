package com.naiterui.ehp.bs.cms.modules.agency.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@ApiModel(value = "互联网医院药店关联VO")
public class AgencyPharmacyVO implements Serializable {

    private static final long serialVersionUID = 904538418287248796L;
    private Long agencyId;
    private Long pharmacyId;
    private Integer invalid;
    private Integer version;
    private Date changedAt;
    private String changedBy;
}
