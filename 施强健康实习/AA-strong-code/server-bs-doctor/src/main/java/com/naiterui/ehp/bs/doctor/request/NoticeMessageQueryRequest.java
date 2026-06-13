package com.naiterui.ehp.bs.doctor.request;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @Author: zsy
 * @Date: 2025/4/28 10:55
 */
@Data
public class NoticeMessageQueryRequest extends PageRequestDTO implements Serializable {

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "标题内容")
    private String title;

    @ApiModelProperty(value = "检索开始时间")
    private LocalDate startDate;

    @ApiModelProperty(value = "检索结束时间")
    private LocalDate endDate;

}
