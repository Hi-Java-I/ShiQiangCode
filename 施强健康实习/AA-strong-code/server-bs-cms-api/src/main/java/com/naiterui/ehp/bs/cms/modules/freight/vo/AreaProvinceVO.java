package com.naiterui.ehp.bs.cms.modules.freight.vo;

import com.naiterui.ehp.bs.cms.modules.freight.bo.AreaBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@Data
@ApiModel(description = "保存配送费")
public class AreaProvinceVO implements Serializable{
    private static final long serialVersionUID = -949995056758412530L;
    
    @ApiModelProperty("区域")
    private String areaName;
    @ApiModelProperty("区域所对应的省")
    private List<AreaBO> provinceList;
}