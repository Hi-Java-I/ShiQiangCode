package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhangzhenwu
 * @description 小结日志查询
 * @since 2025/10/17
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryCommunicationDynamicReq implements Serializable {

    @ApiModelProperty("ID 主键")
    private Long id;

    @ApiModelProperty("客户ID")
    private Long acId;

    private String acType;

    @ApiModelProperty("提交日期")
    private Date addDatetime;

    @ApiModelProperty("创建人ID")
    private Long addUserid;

    private String addTruename;

    @ApiModelProperty("公司ID")
    private Long companyId;

    @ApiModelProperty("公司名")
    private String companyName;

    @ApiModelProperty("部门ID")
    private Long dptId;

    @ApiModelProperty("部门")
    private String dptName;

    private String jobName;

    private Long jobId;

    private String stage;

    private String target;

    private String content;

    private String style;

    private String guide;

    private Long flag;

    private String acSn;

    private String guideIdea;

    private String dataFrom;

    private String visit;

    private Long workreportDtlsid;

    private Long applyFormid;

    @ApiModelProperty("数据写入开始时间")
    private Date writeStartTime;

    @ApiModelProperty("数据写入结束时间")
    private Date writeEndTime;

    @ApiModelProperty("库名")
    private String searchDataBaseLibrary;

    @ApiModelProperty("排除拜访ID")
    private List<Long> excludeIds;
}
