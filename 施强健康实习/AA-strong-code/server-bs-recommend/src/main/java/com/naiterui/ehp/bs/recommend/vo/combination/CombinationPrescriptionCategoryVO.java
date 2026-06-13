package com.naiterui.ehp.bs.recommend.vo.combination;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/5/8 17:04
 * @ClassName: CombinationPrescriptionCategoryVO
 * @Description : 组合方关联分类VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CombinationPrescriptionCategoryVO {

    @ApiModelProperty("科室ID")
    private Long departmentId;

    @ApiModelProperty("科室名称")
    private String departmentName;

    @ApiModelProperty("科室关联banner")
    private String departmentBannerUrl;

    @ApiModelProperty("banner关联跳转链接（医生端）")
    private String bannerJumpLink;

    @ApiModelProperty("banner关联跳转链接（BD端）")
    private String bannerJumpLinkBD;

    @ApiModelProperty("科室关联常用诊断列表")
    private List<DiagnosisVO> diagnosisVOList;

    @ApiModelProperty("当前科室是否展示（不隐藏）")
    private Boolean showFlag;
}
