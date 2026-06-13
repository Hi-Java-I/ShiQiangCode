package com.drstrong.health.common.vo.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PortraitVO {

    @ApiModelProperty("数量")
    private Integer cnt;

    @ApiModelProperty("百分比")
    private String ratio;

    @ApiModelProperty("名称")
    private String name;
}
