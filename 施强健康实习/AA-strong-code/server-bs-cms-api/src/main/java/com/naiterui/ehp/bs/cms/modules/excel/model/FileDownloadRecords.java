package com.naiterui.ehp.bs.cms.modules.excel.model;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;

import java.io.Serializable;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

/**
 * @description 文件下载记录
 * @author liuyi
 */
@Data
@TableName("file_download_records")
@Accessors(chain = true)
public class FileDownloadRecords implements Serializable {

    /**
    * 主键
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    /**
    * 任务ID
    */
    @NotBlank(message="[任务ID]不能为空")
    @ApiModelProperty("任务ID")
    private String taskId;
    /**
    * 文件名
    */
    @NotBlank(message="[文件名]不能为空")
    @Size(max= 100,message="编码长度不能超过100")
    @ApiModelProperty("文件名")
    @Length(max= 100,message="编码长度不能超过100")
    private String fileName;
    /**
    * 状态0下载中，1已完成，2文件过期。3下载失败
    */
    @ApiModelProperty("状态0下载中，1已完成，2文件过期。3下载失败")
    private Integer status;
    /**
    * 错误信息
    */
    @Size(max= 100,message="编码长度不能超过100")
    @ApiModelProperty("错误信息")
    @Length(max= 100,message="编码长度不能超过100")
    private String errorMessage;

    @NotBlank(message="[创建人ID]不能为空")
    @ApiModelProperty("创建人ID")
    private Long createdId;

    /**
    * 创建人
    */
    @NotBlank(message="[创建人]不能为空")
    @Size(max= 50,message="编码长度不能超过50")
    @ApiModelProperty("创建人")
    @Length(max= 50,message="编码长度不能超过50")
    private String createdBy;
    /**
    * 文件下载地址
    */
    @Size(max= 500,message="编码长度不能超过500")
    @ApiModelProperty("文件下载地址")
    @Length(max= 500,message="编码长度不能超过500")
    private String fileStoragePath;
    /**
    * 文件过期时间
    */
    @ApiModelProperty("文件过期时间")
    private Date expirationTime;
    /**
    * 业务来源
    */
    @NotNull(message="[业务来源]不能为空")
    @ApiModelProperty("业务来源")
    private Integer businessSource;
    /**
    * 创建时间
    */
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
    * 更新时间
    */
    @ApiModelProperty("更新时间")
    private Date updatedAt;
    /**
    * 0正常，1删除
    */
    @NotNull(message="[0正常，1删除]不能为空")
    @ApiModelProperty("0正常，1删除")
    private Integer delFlag;

}
