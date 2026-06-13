package com.drstrong.health.assistant.model.request.dataStatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/30 18:46
 */
@Data
public class PerformanceStatisticsReq implements Serializable {

    @ApiModelProperty("排序方式 asc升序 desc降序")
    private String orderType;

    @ApiModelProperty("ERP ID")
    private String erp_id;

    @ApiModelProperty("真实姓名")
    private String user_name;

    @ApiModelProperty("部门id")
    private List<Long> department_id;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天) 开始时间")
    private String startDate;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天) 结束时间")
    private String endDate;

    @ApiModelProperty("条数")
    private Integer limit;

    @ApiModelProperty("页码")
    private Integer offset;

    @ApiModelProperty("排序字段")
    private String orderField;

    @ApiModelProperty("当前登陆人ucUserId")
    private String uc_user_id;

}
