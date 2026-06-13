package com.drstrong.health.user.vo.scale;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/15 14:35
 * @ClassName: ScaleCenterPushDrugVO
 * @Description : 量表中心推荐药品VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("量表中心推荐药品VO类")
public class ScaleCenterPushDrugVO {

    @ApiModelProperty("关联量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("推荐药品标题")
    private String pushDrugTitle;

    @ApiModelProperty("诊断信息")
    private List<DiagnosisVO> diagnosisVOList;

    @ApiModelProperty("证型信息")
    private List<DiagnosisVO> chineseDiagnosisVOList;

    @ApiModelProperty("推荐药品List")
    private List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList;
}
