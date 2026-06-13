package com.naiterui.ehp.bs.cms.modules.agency.vo;

import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "关联药房/药店VO")
public class WarehousePharmacyVO implements Serializable {
    private static final long serialVersionUID = -3791366564792017513L;
    @ApiModelProperty(value = "已关联药房")
    private String relatedWarehouse;
    @ApiModelProperty(value = "所有药店列表")
    private List<PharmacyVO> allPharmacyList;
    @ApiModelProperty(value = "已关联药店列表")
    private List<PharmacyVO> relatedPharmacyList;
}

