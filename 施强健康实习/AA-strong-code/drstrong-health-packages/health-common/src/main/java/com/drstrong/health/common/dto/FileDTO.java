package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zws
 * 文件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "文件")
public class FileDTO implements Serializable {
    @ApiModelProperty(value = "关联的业务id")
    private Long businessId;

    @ApiModelProperty(value = "路径")
    private String filePath;

    @ApiModelProperty(value = "文件名")
    private String fileName;
}
