package com.drstrong.health.assistant.model.request;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 满意度评价
 * </p>
 *
 * @author zzw
 * @since 2023-02-12
 */
@Data
@ApiModel("满意度评价请求实体类")
public class SatisfactionEvaluationRequest {

    private final static DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @ApiModelProperty("满意度id")
    private Long id;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("健管姓名")
    private String assistantName;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("健管id")
    private Long ucDoctorAssistantId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("评价状态")
    private Integer evaluateStatus;

    @ApiModelProperty("评价结果")
    private Integer evaluateResult;

    @ApiModelProperty("创建开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date createdAtStart;

    @ApiModelProperty("创建结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date createdAtEnd;

    @ApiModelProperty("评价开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date evaluateTimeStart;

    @ApiModelProperty("评价结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date evaluateTimeEnd;

    @ApiModelProperty("评价开始时间")
    private String evaluateTimeStartStr;

    @ApiModelProperty("评价结束时间")
    private String evaluateTimeEndStr;

    public String getEvaluateTimeStartStr() {
        return Objects.isNull(evaluateTimeStart) ?null:dateFormat.format(evaluateTimeStart);
    }

    public String getEvaluateTimeEndStr() {
        return Objects.isNull(evaluateTimeEnd) ?null:dateFormat.format(evaluateTimeEnd);
    }

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;

    @ApiModelProperty("2 降序，1升序")
    private Integer sortType;

    @ApiModelProperty("排序字段")
    private String sortFieldName;
}
