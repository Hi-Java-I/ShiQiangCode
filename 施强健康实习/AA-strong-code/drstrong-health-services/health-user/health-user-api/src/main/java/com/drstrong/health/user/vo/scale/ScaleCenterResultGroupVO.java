package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/24 17:49
 * @ClassName: ScaleCenterResultGroupVO
 * @Description : 量表测评结果关联群组信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterResultGroupVO {

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("群组类别")
    private Integer groupType;

    @ApiModelProperty("医生名称")
    private String doctorName;
}
