package com.naiterui.ehp.bs.recommend.vo.examine;



import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "检查项信息", description = "检查项信息")
public class ExamineRecomItemVO {

    /** 检查项id */
    @ApiModelProperty(value = "检查项id", example = "3")
    private Long examineId;

    /** 检查项名称 */
    @ApiModelProperty(value = "检查项名称", example = "颅脑MRI检查")
    private String examineName;

    public Long getExamineId() {
        return examineId;
    }

    public void setExamineId(Long examineId) {
        this.examineId = examineId;
    }

    public String getExamineName() {
        return examineName;
    }

    public void setExamineName(String examineName) {
        this.examineName = examineName;
    }


    @Override
    public String toString() {
        return "ExamineRecomItemVO [examineId=" + examineId + ", examineName=" + examineName + "]";
    }

}
