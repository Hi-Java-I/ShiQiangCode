package com.drstrong.health.common.dto.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "处方参考文献VO")
public class BibliographyDTO {
    @ApiModelProperty(value = "文献内容")
    private String content;

    @ApiModelProperty(value = "文献链接")
    private String linkUrl;
}
