package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 
  * @Description 城市VO
 */
@ApiModel(value = "CityVO", description = "城市VO")
public class CityVO implements java.io.Serializable {

    private static final long serialVersionUID = 2080557554382194076L;

    @ApiModelProperty(value = "ID")
    private Integer id;

    @ApiModelProperty(value = "地址名称")
	private String name;

    @ApiModelProperty(value = "类型:0:全国 1:省 2;市 3:区")
	private Integer type;

    @ApiModelProperty(value = "父级ID")
	private Integer parentId;
	
    public Integer getId() {
        return this.id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Integer getType() {
        return this.type;
    }
    public void setType(Integer type) {
        this.type = type;
    }
    public Integer getParentId() {
        return this.parentId;
    }
    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }
}