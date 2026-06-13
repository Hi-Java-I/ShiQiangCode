/**
 *
 */
package com.naiterui.ehp.bs.emr.vo.patient;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 患者基本病情初始化vo
 *

 * @since 2.16
 */
@ApiModel(value = "DocumentInitVO", description = "患者基本病情初始化VO")
public class DocumentInitVO {
    @ApiModelProperty(value = "是否显示怀孕状态")
    private Boolean showPregnancy;
    @ApiModelProperty(value = "请求惠美唯一标识")
    private String amcSeqNum;
    @ApiModelProperty(value = "基本病情")
    private DocumentVO documentVO;

    private FamilyVO familyVO;

    public Boolean isShowPregnancy() {
        return this.showPregnancy;
    }


    public void setShowPregnancy(Boolean showPregnancy) {
        this.showPregnancy = showPregnancy;
    }

    public DocumentVO getDocumentVO() {
        return this.documentVO;
    }

    public void setDocumentVO(DocumentVO documentVO) {
        this.documentVO = documentVO;
    }

    public String getAmcSeqNum() {
        return this.amcSeqNum;
    }

    public void setAmcSeqNum(String amcSeqNum) {
        this.amcSeqNum = amcSeqNum;
    }

    public FamilyVO getFamilyVO() {
        return this.familyVO;
    }

    public void setFamilyVO(FamilyVO familyVO) {
        this.familyVO = familyVO;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
