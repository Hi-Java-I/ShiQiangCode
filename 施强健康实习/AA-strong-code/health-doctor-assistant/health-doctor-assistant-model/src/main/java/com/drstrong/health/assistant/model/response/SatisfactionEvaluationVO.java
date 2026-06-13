package com.drstrong.health.assistant.model.response;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 满意度评价
 * </p>
 *
 * @author zzw
 * @since 2023-02-12
 */
@Data
public class SatisfactionEvaluationVO {

    @ApiModelProperty("满意度id")
    private Long id;

    @ApiModelProperty("工单信息")
    private List<Long> workOrderList;

    private String workOrderIds;

    @ApiModelProperty("健管姓名")
    private List<String> assistantNameList;

    private String assistantNames;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("健管姓名")
    private String patientName;

    @ApiModelProperty("评价状态")
    private Integer evaluateStatus;

    @ApiModelProperty("评价结果")
    private Integer evaluateResult;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty("评价时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date evaluateTime;
}
