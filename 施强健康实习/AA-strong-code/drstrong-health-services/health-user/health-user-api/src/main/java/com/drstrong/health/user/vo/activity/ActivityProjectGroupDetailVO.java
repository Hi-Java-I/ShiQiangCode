package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @ClassName ActivityProjectGroupInfoVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 17:44
 */
@Data
public class ActivityProjectGroupDetailVO {
    /**
     * 主键
     */
    @ApiModelProperty("主键，临观组id")
    private Long id;

    /**
     * 临观组名称
     */
    @ApiModelProperty("临观组名称")
    private String groupName;

    /**
     * 诊断信息
     */
    @ApiModelProperty("诊断信息")
    private List<String> diagnosisDescription;


    @ApiModelProperty("阶段信息")
    private List<ActivityStageSimpleVO> activityStageSimpleVOList;


}
