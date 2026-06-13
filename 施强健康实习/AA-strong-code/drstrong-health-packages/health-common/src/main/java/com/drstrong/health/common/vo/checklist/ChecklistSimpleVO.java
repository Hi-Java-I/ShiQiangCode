package com.drstrong.health.common.vo.checklist;

import com.drstrong.health.common.dto.FileDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 检查表单详情数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChecklistSimpleVO implements Serializable {

    @ApiModelProperty(value = "检查单记录ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "检查单图片")
    private List<String> checklistUrls;

    @ApiModelProperty("量表图片文件")
    private List<FileDTO> pictureFileList;

    @ApiModelProperty(value = "检查单上传时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    /*@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")*/
    private Date uploadTime;

    @ApiModelProperty(value = "检查单推送时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    /*@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")*/
    private Date sendTime;

    @ApiModelProperty(value = "检查单录入时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    /*@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")*/
    private Date editTime;

    /**
     * 检查单状态 0 未上传 1 未录入 2 已录入
     */
    @ApiModelProperty(value = "检查单状态 0 未上传 1 未录入 2 已录入")
    private Integer checklistStatus;
}
