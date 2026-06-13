package com.drstrong.health.assistant.model.request.bonus;

import com.drstrong.health.assistant.PageVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class BonusRequest extends PageVO {
    @ApiModelProperty("排序—当期待购工单完成数")
    public static final Integer ORDER_TYPE_COMPLETE = 1;
    @ApiModelProperty("排序—当期待购工单已购数")
    public static final Integer ORDER_TYPE_BUY = 2;
    @ApiModelProperty("排序—当期待购工单转化率")
    public static final Integer ORDER_TYPE_CHANGE_RATE = 3;
    @ApiModelProperty("排序—当期计提销售额（元）")
    public static final Integer ORDER_TYPE_SALE = 4;
    @ApiModelProperty("排序—当期提成金额（元）")
    public static final Integer ORDER_TYPE_BONUS = 5;
    @ApiModelProperty("排序方式 正数升序号 负数降序")
    private Integer orderType;
    @ApiModelProperty("ERP ID")
    private String erpId;
    @ApiModelProperty("健管姓名")
    private String manageName;
    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天) 开始时间")
    @JsonFormat(
            pattern = "yyyy-MM-dd"
    )
    private LocalDate statDateBegin;
    @ApiModelProperty("统计时间(周即周一，月即月的第一天，累积即当天) 结束时间")
    @JsonFormat(
            pattern = "yyyy-MM-dd"
    )
    private LocalDate statDateEnd;
    @ApiModelProperty("工单Id")
    private Long workOrderId;
    @ApiModelProperty("处方ID")
    private Long recomId;
    @ApiModelProperty("处方编号")
    private String serialNumber;
    @ApiModelProperty("用户中心的用户id")
    private Long ucUserId;

    @ApiModelProperty("ErpSn set")
    private Set<String> erpIdSet;

    @ApiModelProperty("时间类型（1-日 2-周 3-月 4-累积）")
    private Integer statType;

}
