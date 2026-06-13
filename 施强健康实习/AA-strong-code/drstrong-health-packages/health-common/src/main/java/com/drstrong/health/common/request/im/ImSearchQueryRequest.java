package com.drstrong.health.common.request.im;

import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Accessors(chain = true)
@Data
public class ImSearchQueryRequest {

    @ApiModelProperty("群组ID")
    private String imGroupId;

    @ApiModelProperty("医生ucId")
    private Long doctorUcId;

    @ApiModelProperty("BD ucId")
    private Long bdUcUserId;

    @ApiModelProperty("搜索字段")
    private String searchKey;

    @ApiModelProperty("BD端群聊名称")
    private String imGroupNameBd;

    @ApiModelProperty("医生端群聊名称")
    private String imGroupNameDoctor;

    @ApiModelProperty("页数")
    private Integer pageNum = 1;

    @ApiModelProperty("当前页条数")
    private  Integer pageSize = 10;

    @ApiModelProperty("起始位置")
    private Integer offset;

    @ApiModelProperty(value = "dw库名")
    private String dwFiveItemDataLibrary;

    @ApiModelProperty(value = "ods库名")
    private String odsMongoHuihui;

    @ApiModelProperty(value = "ehp库名")
    private String ehpLibrary;

    @ApiModelProperty("起始日期（后端处理成按月） 格式: yyyy-MM-dd HH:mm:ss")
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",
            timezone = "GMT+8"
    )
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginDate;


    @ApiModelProperty("终止日期（后端处理成按月） 格式: yyyy-MM-dd HH:mm:ss")
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",
            timezone = "GMT+8"
    )
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    @ApiModelProperty("起始时间戳")
    private Long beginTimestamp;

    @ApiModelProperty("终止时间戳")
    private Long endTimestamp;

    // TODO  待补充
}


