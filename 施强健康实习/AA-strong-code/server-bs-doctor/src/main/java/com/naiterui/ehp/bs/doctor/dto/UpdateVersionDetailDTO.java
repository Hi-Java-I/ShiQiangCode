package com.naiterui.ehp.bs.doctor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/8/8 10:33
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("版本更新的详细信息")
public class UpdateVersionDetailDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("更新提醒资源类型 1-图片")
    private Integer updateResourceType;

    @ApiModelProperty("资源路径")
    private String resourceUrl;

    @ApiModelProperty("更新提醒标题")
    private String updateTitle;

    @ApiModelProperty("更新提醒内容")
    private String updateContent;
}
