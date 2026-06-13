package com.naiterui.ehp.bs.doctor.dto;

import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 随访列表
 *
 * @author guoyongxiang
 * @since 2.12.0
 */
@Data
public class SurveyListDTO {

    @ApiModelProperty(value = "页码")
    private Integer current = 1;

    @ApiModelProperty(value = "条数")
    private Integer size = 10;

    @ApiModelProperty(value = "医生ucId")
    private Long doctorId;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;



    @ApiModelProperty(value = "患者ucId")
    private Long patientId;

    private Integer status;

    @ApiModelProperty(value = "0 普通量表，1 图片量表，2 全部类型")
    private Integer surveyShape;

    public void setPatientId(String patientId) {
        this.patientId = UserUtil.getUcUserIdByEmUserId(patientId);
    }

    {
        surveyShape = 0;
    }

    /**
     * 获取图片量表类型
     */
    public List<Integer> listSurveyShape() {
        List<Integer> surveyShapeList = new ArrayList<>();
        switch (surveyShape) {
            case 0:
                surveyShapeList.add(0);
                break;
            case 1:
                surveyShapeList.add(1);
                break;
            default:
                surveyShapeList.add(0);
                surveyShapeList.add(1);
                break;
        }
        return surveyShapeList;
    }
}
