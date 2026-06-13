package com.naiterui.ehp.bs.recommend.vo.activity;

import com.naiterui.ehp.bp.domain.activity.GroupPatientVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2023/4/17
 */
@Data
public class ActivityGroupDetailVO {

    @ApiModelProperty(value = "平台活动id")
    private Long activityId;

    @ApiModelProperty(value = "平台组名称")
    private String activityGroupName;

    @ApiModelProperty(value = "平台组简介")
    private String activityGroupIntroduction;

    @ApiModelProperty(value = "活动开始时间")
    private Date beginTime;

    @ApiModelProperty(value = "活动结束时间")
    private Date endTime;

    @ApiModelProperty(value = "组内患者成员")
    private List<GroupPatientVO> patientList;

}
