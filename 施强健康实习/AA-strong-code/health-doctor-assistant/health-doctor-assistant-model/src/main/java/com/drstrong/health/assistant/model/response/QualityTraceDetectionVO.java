package com.drstrong.health.assistant.model.response;

import com.drstrong.health.common.vo.QualityInspectionRequireVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/15 15:04
 * @ClassName: QualityTraceDetectionVO
 * @Description : 查询痕迹结果VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("查询痕迹结果VO类")
public class QualityTraceDetectionVO {

    @ApiModelProperty("是否可完成，整个业务的总结过，true可以直接完成（底部按钮），默认不可完成")
    private Boolean ifCanFinish = Boolean.FALSE;

    @ApiModelProperty("是否有痕迹，质检的总结果，false展示上传凭证，true不展示，默认不展示")
    private Boolean hasTrace = Boolean.FALSE;

    @ApiModelProperty("是否需要补充诊疗记录，false不需要，true需要（展示补充诊疗记录入口），默认不需要")
    private Boolean hasNeedMedicalRecords = Boolean.FALSE;

    @ApiModelProperty("凭证列表，图片URL，配合hasTrace字段[workorder_quality_proof]")
    private List<String> qualityProofList;

    @ApiModelProperty("凭证的补充说明")
    private String qualityProofRemark;

    @ApiModelProperty("痕迹质检要求")
    private List<QualityInspectionRequireVO> qualityInspectionRequireList;

    @ApiModelProperty("当前子待办的用户信息")
    private SimpleUcUserVO simpleUcUserVO;
}
