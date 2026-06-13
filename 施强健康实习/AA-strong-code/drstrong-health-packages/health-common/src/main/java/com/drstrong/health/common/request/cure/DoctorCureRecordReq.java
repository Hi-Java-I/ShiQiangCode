package com.drstrong.health.common.request.cure;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DoctorCureRecordReq
 * @since 2025/9/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生端问诊记录请求参数")
public class DoctorCureRecordReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("类型(0-全部,1-已接诊,2-未接诊)")
    private Integer status;

    @ApiModelProperty("1-今日,2-昨日,3-本周,4-上周,5-本月,6-上月")
    private Integer dateType;

    @ApiModelProperty("自定义开始时间")
    private String startTime;

    @ApiModelProperty("自定义结束时间")
    private String endTime;

    @ApiModelProperty("搜索关键字")
    private String searchKey;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;
}
