package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zws
 * 活动详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class ActivityRecordDetailInfoVO implements Serializable {

    @ApiModelProperty("临观活动id")
    private Long id;

    @ApiModelProperty("临观活动名")
    private String activityTemplateName;

    @ApiModelProperty("临观平台组名称")
    private String activityGroupName;

    @ApiModelProperty("临观活动分组名")
    private String activityGroupIntroduction;

    @ApiModelProperty("临观开始时间")
    private Date beginTime;

    @ApiModelProperty("临观结束时间")
    private Date endTime;

    @ApiModelProperty("入组方式:0-综合入组,1-自动入组")
    private Integer groupingMode;

    @ApiModelProperty("推荐处方/活动套餐")
    private List<PrescriptionRecomInfoVO> prescriptionRecomInfoVOList;
}
