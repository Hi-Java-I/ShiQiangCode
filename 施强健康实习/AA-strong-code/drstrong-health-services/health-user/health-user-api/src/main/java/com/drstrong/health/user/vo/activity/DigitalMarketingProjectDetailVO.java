package com.drstrong.health.user.vo.activity;

import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/9 15:04
 * @ClassName: DigitalMarketingProjectDetailVO
 * @Description : 数字营销项目详情VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DigitalMarketingProjectDetailVO {

    @ApiModelProperty("项目详情")
    private ActivityInfoVO activityInfo;

    @ApiModelProperty("项目下医生列表")
    private List<ActivityProjectDoctorDetailResponse> activityProjectDoctorDetails;

}
