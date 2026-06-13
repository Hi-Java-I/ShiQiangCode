package com.naiterui.ehp.bs.cms.modules.maintain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "CmsCityVO",description = "cmsCity")
public class CmsCityVO implements Serializable{

    private static final long serialVersionUID = 8568696998660998711L;
  
    @ApiModelProperty(value = "省市区id")
    private Long value;

    @ApiModelProperty(value = "省市区名称")
    private String label;

    @ApiModelProperty(value = "所有字节点集合")
    private List<CmsCityVO> children;
}
