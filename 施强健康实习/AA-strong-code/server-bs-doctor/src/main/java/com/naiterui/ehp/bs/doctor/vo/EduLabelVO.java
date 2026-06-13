package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

import com.naiterui.ehp.bp.bo.search.edu.EduLabelBO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "EduLabelVO", description = "医生宣教标签VO")
public class EduLabelVO {

    @ApiModelProperty(value = "1 更新  0 不更新")
    private Integer isExistLabel;

    @ApiModelProperty(value = "标签")
    private List<EduLabelBO> eduLabelList;

    public Integer getIsExistLabel() {
        return isExistLabel;
    }

    public void setIsExistLabel(Integer isExistLabel) {
        this.isExistLabel = isExistLabel;
    }

    public List<EduLabelBO> getEduLabelList() {
        return eduLabelList;
    }

    public void setEduLabelList(List<EduLabelBO> eduLabelList) {
        this.eduLabelList = eduLabelList;
    }

}
