package com.drstrong.health.assistant.model.request;

import com.drstrong.health.assistant.PageVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Set;

@Data
@ApiModel("医生助手端数据中心列表请求类")
public class DataAnalyseRequest  extends PageVO implements Serializable {

    /**
     * 累计有效工单数量
     */
    public final static Integer ORDER_TYPE_TOTAL_EFFECTIVE_WORK_NUM = 1;

    /**
     * 累计积分数量
     */
    public final static Integer ORDER_TYPE_TOTAL_POINTS_NUM = 2;

    /**
     * 完善信息数量
     */
    public final static Integer ORDER_TYPE_TOTAL_COMPLETE_DATA_NUM = 3;

    /**
     * 工作时长
     */
    public final static Integer ORDER_TYPE_TOTAL_WORKING_SECONDS_NUM = 4;

    /**
     * 完成工单数量
     */
    public final static Integer ORDER_TYPE_TOTAL_COMPLETE_WORK_NUM = 5;

    /**
     * @see com.drstrong.health.assistant.entity.DataAnalyse
     */
    @ApiModelProperty("排序方式 正数升序号 负数降序")
    private Integer orderType;

    @ApiModelProperty("ERP ID")
    private String erpId;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天) 开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate statDateBegin;

    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天) 结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate statDateEnd;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("工单Id")
    private Long workOrderId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("uc患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;

    @ApiModelProperty("ErpSn set")
    private Set<String> erpIdSet;

}
