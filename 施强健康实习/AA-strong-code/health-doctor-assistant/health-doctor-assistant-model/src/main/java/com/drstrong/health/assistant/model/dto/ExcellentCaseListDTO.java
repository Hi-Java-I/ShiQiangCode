package com.drstrong.health.assistant.model.dto;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class ExcellentCaseListDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int maxPageSize = 2000;

    @ApiModelProperty(value = "优秀案例ID")
    private Long excellentCaseId;

    @ApiModelProperty(value = "上传开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date createdAtMin;

    @ApiModelProperty(value = "上传结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date createdAtMax;

    @ApiModelProperty(value = "审核完成开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date auditTimeMin;

    @ApiModelProperty(value = "审核完成结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date auditTimeMax;

    @ApiModelProperty(value = "工单ID")
    private List<Long> workOrderIds;

    @ApiModelProperty(value = "工单业务类型：WorkOrderBusinessType")
    private List<Integer> workOrderTypes;

    @ApiModelProperty(value = "健管名")
    private String  daName;

    @ApiModelProperty(value = "健管用户id")
    private Long  excellentUserId;

    @ApiModelProperty(value = "部门集合")
    private List<Long>  deptIds;

    @ApiModelProperty(value = "BD宣广处")
    private String dptName;

    @ApiModelProperty(value = "BD分公司（快照）")
    private String branchCompanyName;

    @ApiModelProperty(value = "大区")
    private String majorAreaName;

    @ApiModelProperty(value = "是否需要区分权限")
    private Boolean whetherSelectPower = true;

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;

}
