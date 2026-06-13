package com.drstrong.health.user.vo.scale;

import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.drstrong.health.user.enums.ScaleCenterResultSceneStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/16 14:08
 * @ClassName: ScaleCenterRecordFillVO
 * @Description : 填写量表结果VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterRecordFillVO {

    @ApiModelProperty("量表填写完成场景，0-异常缺省页 1-未申请 2-提交申请后 3-医生处理预病历开具处方 4-患者已购买 5-医生取消预病历 6-医生超时未处理预病历 7-医生作废处方/处方失效")
    @Builder.Default
    private Integer scaleResultSceneStatus = 0;

    @ApiModelProperty("关联推荐药品")
    private ScaleCenterPushDrugVO scaleCenterPushDrugVO;

    @ApiModelProperty("关联填写结果场景")
    private ScaleCenterResultSceneVO scaleCenterResultSceneVO;

    @ApiModelProperty("关联购买结果信息")
    private ScaleCenterResultBuyVO scaleCenterResultBuyVO;

    @ApiModelProperty("关联预病历信息")
    private SimpleAdvanceMedicalRecordInfoVO simpleAdvanceMedicalRecordInfoVO;

    @ApiModelProperty("关联群聊信息")
    private ScaleCenterResultGroupVO scaleCenterResultGroupVO;

    @ApiModelProperty("关联AI话术信息")
    private ScaleCenterResultAiVO scaleCenterResultAiVO;


    /**
     * 封装赋值关联填写结果场景方法
     */
    public void buildScaleCenterResultSceneVO() {
        ScaleCenterResultSceneStatusEnum scaleCenterResultSceneStatusEnum = ScaleCenterResultSceneStatusEnum.getByValue(this.scaleResultSceneStatus);
        ScaleCenterResultSceneVO vo = new ScaleCenterResultSceneVO();
        vo.setButtonDisplay(scaleCenterResultSceneStatusEnum.getButtonDisplay());
        vo.setButtonText(scaleCenterResultSceneStatusEnum.getButtonText());
        vo.setSceneStatusText(scaleCenterResultSceneStatusEnum.getSceneStatusText());
        this.scaleCenterResultSceneVO = vo;
    }
}
