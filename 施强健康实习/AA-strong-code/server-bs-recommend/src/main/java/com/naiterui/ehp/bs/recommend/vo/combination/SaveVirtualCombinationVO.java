package com.naiterui.ehp.bs.recommend.vo.combination;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/8/7 13:48
 * @ClassName: SaveVirtualCombinationVO
 * @Description : 保存虚拟推荐方VO类 （跟推荐方关联关系）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("保存虚拟推荐方VO类 （跟推荐方关联关系）")
public class SaveVirtualCombinationVO {

    @ApiModelProperty("上一次治疗方案SN")
    private String parentInstanceSn;

    @ApiModelProperty("推荐方编码")
    private String combinationSn;

    @ApiModelProperty("虚拟推荐方编码")
    private String virtualCombinationSn;
}
