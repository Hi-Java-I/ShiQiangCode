package com.drstrong.health.file.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author zws
 * 文件类
 */
@Data
@Accessors(chain = true)
@Builder
@AllArgsConstructor
public class FileVO {
    @ApiModelProperty("文件路径")
    private String path;

    @ApiModelProperty("文件默认名")
    private String name;
}
