package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DealCategoryDTO {

    @ApiModelProperty("业务类型 0推荐处方 1协定方")
    private Integer type;
    @ApiModelProperty("分类对应List")
    private Map<Long,List<Long>> map;


}
