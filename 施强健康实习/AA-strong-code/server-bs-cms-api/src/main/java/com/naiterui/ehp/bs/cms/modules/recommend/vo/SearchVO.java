package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "搜索VO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SearchVO implements Serializable {
    private static final long serialVersionUID = 5522092221156103201L;

    @NotBlank(message = "关键词不能为空")
    @ApiModelProperty(value = "关键词")
    private String keyword;

    @NotNull(message = "是否中医不能为空")
    @ApiModelProperty("是否中医: 0-中西医混搜,1-西医,2-中医")
    private Integer chinese;

    @ApiModelProperty("从新页面查询的标记，1-是，其他值或者null不处理")
    private Integer newPageQuery;
}
