package com.drstrong.health.common.request.bd;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.utils.DateUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BdAccompanyQueryReq extends PageRequestDTO {

    @ApiModelProperty("搜索框内容")
    private String content;

    @ApiModelProperty("1-今日，2-昨日，3-本周，4-上周，5-本月，6-上月 ")
    private Integer dateType;

    @ApiModelProperty("开始时间")
    private String startDate;

    @ApiModelProperty("结束时间")
    private String endDate;

    @ApiModelProperty("状态 0-待补充信息 1-已完善待绑定 2-已绑定待确认复诊 3-已确认复诊")
    private Integer patientStatus;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医助ucId")
    private Long bdUcUserId;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("查询全部标识")
    private Boolean queryAllFlag = Boolean.FALSE;

    public void dealTime() {
        if (ObjectUtil.isNotNull(dateType)) {
            Map<String, String> dataMap = DateUtil.typeChangeToDateMap(dateType);
            startDate = dataMap.get("startDate");
            endDate = dataMap.get("endDate");
            if (ObjectUtil.isNotNull(startDate)){
                DateTime formatStartDateTime = cn.hutool.core.date.DateUtil.parse(startDate, "yyyy-MM-dd");
                DateTime startDateTime = cn.hutool.core.date.DateUtil.beginOfDay(formatStartDateTime);
                startDate = startDateTime.toString();
            }
            if (ObjectUtil.isNotNull(endDate)){
                DateTime formatEndDateTime = cn.hutool.core.date.DateUtil.parse(endDate, "yyyy-MM-dd");
                DateTime endDateTime = cn.hutool.core.date.DateUtil.endOfDay(formatEndDateTime);
                endDate = endDateTime.toString();
            }
        }
    }

}
