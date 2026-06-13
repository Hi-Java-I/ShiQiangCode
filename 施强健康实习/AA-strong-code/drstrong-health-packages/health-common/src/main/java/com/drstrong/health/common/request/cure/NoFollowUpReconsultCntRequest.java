package com.drstrong.health.common.request.cure;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class NoFollowUpReconsultCntRequest extends PageRequestDTO implements Serializable {
    private static final long serialVersionUID = 5702959291984733643L;

    @ApiModelProperty("开始时间")
    private String startDate;

    @ApiModelProperty("结束时间")
    private String endDate;

    @ApiModelProperty("医生ucId列表")
    private List<Long> doctorUcIds;


}
