package com.naiterui.ehp.bs.recommend.vo.chinese.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "中医常用方分组列表对象")
public class ChineseCustomGroupVO implements Serializable {
    private static final long serialVersionUID = -2911966445176340998L;

    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    @ApiModelProperty(value = "分组名称")
    private String groupName;
}
