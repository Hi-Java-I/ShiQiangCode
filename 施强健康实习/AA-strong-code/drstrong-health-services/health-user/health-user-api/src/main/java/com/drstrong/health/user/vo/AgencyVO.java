package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: AgencyVO
 * @Author:fant
 * @Description: 机构vo
 * @Date:Create in 15:11 2022/9/20
 * @version: v1.0临税
 */
@Data
@ApiModel("互联网备案机构基础表")
public class AgencyVO implements Serializable {
    @ApiModelProperty("agencyId")
    private Integer id;
    @ApiModelProperty("医院名称")
    private String name;
    @ApiModelProperty("优先级，默认为0，最低优先级，")
    private Integer level;
    @ApiModelProperty("关联实体医院")
    private String physicalHospital;
}
