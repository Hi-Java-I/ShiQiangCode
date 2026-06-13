package com.naiterui.ehp.bs.recommend.vo;

import com.drstrong.health.common.vo.MedicationRecommendationQrcodeVO;
import com.drstrong.health.common.vo.MedicationRecommendationWeiXinVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/5/27 14:40
 * @ClassName: ShareMedicationRecommendationVO
 * @Description : 分享用药建议VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShareMedicationRecommendationVO {

    @ApiModelProperty("分享—二维码返回")
    private MedicationRecommendationQrcodeVO medicationRecommendationQrcodeVO;

    @ApiModelProperty("分享—微信分享返回")
    private MedicationRecommendationWeiXinVO medicationRecommendationWeiXinVO;
}
