package cn.strong.letao.work.order.model.response.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "日程日期数据列表")
public class ScheduledDateListResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("所有日期列表")
    private Set<LocalDate> allDateList;

    @ApiModelProperty("待处理的日期列表")
    private Set<LocalDate> pendingDateList;
}
