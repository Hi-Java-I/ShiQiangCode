package com.drstrong.health.assistant.model.request.dataStatistics;

import cn.strong.common.base.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/19 18:59
 */
@Data
public class CalculateResultQuery extends PageRequest implements Serializable {

    @ApiModelProperty("开始时间")
    private LocalDate startDate;

    @ApiModelProperty("结束时间")
    private LocalDate endDate;

    @ApiModelProperty("健管ucUserId")
    private Long daUcUserId;

    @ApiModelProperty("指标类型")
    private String calculateType;

    @ApiModelProperty("业务id")
    private Long businessId;

    @ApiModelProperty("业务id")
    private List<Long> businessIds;

    @ApiModelProperty("工单类型")
    private Integer workOrderBusinessType;

    @ApiModelProperty("管辖部门")
    private List<Long> userDepts;

    /**
     * 结算结果表数据库
     */
    private String digDataCalculateResultDatabase;
    private String digDataWorkOrderDatabase;
    private String digDataEhpDatabase;
    private String bigDataMallPostsaleDatabase;
    private String bigDataMallOrderDatabase;

}
