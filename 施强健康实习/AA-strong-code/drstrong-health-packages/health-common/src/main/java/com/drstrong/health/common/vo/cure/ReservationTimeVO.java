package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReservationTimeVO {

    @ApiModelProperty("日期")
    private LocalDate localDate;

    @ApiModelProperty("时间范围")
    private List<TimeRange> timeRanges;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TimeRange {

        @ApiModelProperty("开始时间")
        private String start;

        @ApiModelProperty("结束时间")
        private String end;

        @ApiModelProperty("状态：0无效，1有效")
        private Integer status;
    }

}
