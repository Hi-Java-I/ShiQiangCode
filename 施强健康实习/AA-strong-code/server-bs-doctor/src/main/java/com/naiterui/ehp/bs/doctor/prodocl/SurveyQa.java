package com.naiterui.ehp.bs.doctor.prodocl;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author gaoliangliang
 * @date 2020/6/24 10:19 上午
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "随访量表问卷明细")
public class SurveyQa implements java.io.Serializable {

    /**
     * 问题类型:1.文字，2.图片链接
     */
    private int type;
    private String question;
    private String key;
    private List<String> answers;

}
