package com.naiterui.ehp.bs.cms.modules.excel.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class AsyncExcelInfoVO {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("任务ID")
    private String taskId;

    @ApiModelProperty("文件名")
    private String fileName;

    @ApiModelProperty("状态0下载中，1已完成，2文件过期。3下载失败")
    private Integer status;

    @ApiModelProperty("错误信息")
    private String errorMessage;

    @ApiModelProperty("创建人ID")
    private Long createdId;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("文件下载地址")
    private String fileStoragePath;

    @ApiModelProperty("文件过期时间")
    private Date expirationTime;

    @ApiModelProperty("业务来源")
    private Integer businessSource;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
