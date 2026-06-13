package cn.strong.letao.work.order.model.request.stat;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.Data;

import java.util.List;

/**
 * 健康部门工单统计参数
 * @author wangjie
 * 2023/4/12 15:08
 */
@Data
@ApiOperation("健康部门工单统计参数")
public class HealthDeptWorkOrderStatReq {
    @ApiModelProperty("erp员工号")
    private String erpSn;

    @ApiModelProperty("时间段类型：1-今日；2-本周；3-本月 4-昨日 5-上周 6-上月")
    private Integer statType;

    @ApiModelProperty("工单类型：1-私聊 2-建档 5-待购 6-复诊提醒 13-续方 14-签收 null-全部")
    private Integer businessType;

    @ApiModelProperty("工单类型列表，可选值：1-私聊 2-建档 5-待购 6-复诊提醒 13-续方 14-签收")
    private List<Integer> businessTypes;

    @ApiModelProperty("部门id列表")
    private List<Long> deptIdList;
}
