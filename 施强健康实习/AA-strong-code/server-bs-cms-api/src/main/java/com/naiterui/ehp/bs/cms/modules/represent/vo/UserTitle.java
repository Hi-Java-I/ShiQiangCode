package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/11/9
 * @Description:
 */
@Data
@ApiModel(value = "员工职位")
public class UserTitle implements Serializable{
    private static final long serialVersionUID = 7991509416045781279L;
    
    @ApiModelProperty(value = "职位id")
    private Long id;
    @ApiModelProperty(value = "职位名称")
    private String titleName;
    @ApiModelProperty(value = "是否可以添加管辖部门,0否，1是")
    private Integer managementFlag;
}