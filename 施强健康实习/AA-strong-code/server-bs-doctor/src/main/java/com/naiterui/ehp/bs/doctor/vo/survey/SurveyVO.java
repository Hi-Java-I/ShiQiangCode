package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;

/**
 * <pre>
 * 问卷调查信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午2:06
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyVO implements Serializable {

    private static final long serialVersionUID = 222744331384714207L;
    
    @ApiModelProperty(value = "问卷ID")
    private Long id;
    
    @ApiModelProperty(value = "名称")
    private String name;

    /**
     * @see com.drstrong.health.user.enums.ScaleCenterTypeEnum
     */
//    @ApiModelProperty(value = "量表类型 0-老量表 1-新量表（动态表单）")
    @ApiModelProperty(value = "量表类型，1-老随访量表，2-量表中心，3-项目量表")
    private Integer surveyType = 0;
    
    @ApiModelProperty(value = "问卷链接地址")
    private String url;

    @ApiModelProperty(value = "0:普通量表 1-图片量表")
    private Integer surveyShape;

    @ApiModelProperty(value = "0:普通量表 1-临观量表")
    private Integer clinicalFlag;

    @ApiModelProperty(value = "0:普通量表（老量表），1-健康量表中心量表（新量表）")
    @Builder.Default
    private Integer healthScaleCenterFlag = 0;

    @ApiModelProperty(value = "业务类型，0-科室量表，1-项目量表")
    private Integer businessType;

    @ApiModelProperty(value = "业务编码List，科室ID or 项目编码")
    private List<String> businessCodeList;

    @ApiModelProperty(value = "量表使用次数")
    @Builder.Default
    private Integer sendCount = 0;

    @ApiModelProperty(value = "排序值")
    @Builder.Default
    private Integer scaleSort = 0;
}
