package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/13 9:39
 */
@Data
public class RecommendPrescriptionReferenceVO {
    @ApiModelProperty(value = "文献内容")
    private String content;

    @ApiModelProperty(value = "文献链接")
    private String linkUrl;
}
