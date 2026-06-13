package com.drstrong.health.common.request;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AddPlanEndTimeForRecommendRequest implements Serializable {

    private static final long serialVersionUID = 8839389533762232892L;

    @ApiModelProperty("处方笺流水号,保存处方不用填")
    private List<String> recommendSerialNumberList;

    @ApiModelProperty(value = "复诊提醒时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private LocalDateTime planEndDate;
}
