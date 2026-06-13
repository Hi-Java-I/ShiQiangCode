package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 问卷调查编辑/新增参数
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
public class SurveyParamVO implements Serializable {
    private static final long serialVersionUID = 3545574111120705851L;
    @ApiModelProperty(value = "问卷ID")
    private Long id;
    @ApiModelProperty(value = "名称")
    private String name;
    @ApiModelProperty(value = "url")
    private String url;
    @ApiModelProperty(value = "科室ID信息")
    private List<Integer> departmentIds;
    @ApiModelProperty(value = "临观标识")
    private Boolean clinicalFlag;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
