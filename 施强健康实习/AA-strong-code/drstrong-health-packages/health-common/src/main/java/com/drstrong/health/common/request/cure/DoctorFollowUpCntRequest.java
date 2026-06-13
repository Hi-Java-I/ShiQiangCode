package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/2/19 15:50
 */
@Data
public class DoctorFollowUpCntRequest implements Serializable {
    @ApiModelProperty("开始日期")
    private LocalDateTime startDateTime;
    @ApiModelProperty("结束日期")
    private LocalDateTime endDateTime;
    @ApiModelProperty("随机查询数量")
    private Long randNumber;
    @ApiModelProperty("医生id")
    private List<Long> doctorIds;
}
