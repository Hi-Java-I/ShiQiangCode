package com.drstrong.health.common.request.newfivedata;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.utils.DateUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MyDataDoctorRequest {

    @ApiModelProperty("时间类型 1：今日(默认)，2：昨日，3：本周，4：上周，5：本月，6：上月")
    private Integer dateType;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("开始时间")
    private String startDate;

    @ApiModelProperty("结束时间")
    private String endDate;

    public void dealTime() {
        if (ObjectUtil.isNotNull(dateType)) {
            Map<String, String> dataMap = DateUtil.typeChangeToDateMap(dateType);
            startDate = dataMap.get("startDate");
            endDate = dataMap.get("endDate");
        }
    }

}
