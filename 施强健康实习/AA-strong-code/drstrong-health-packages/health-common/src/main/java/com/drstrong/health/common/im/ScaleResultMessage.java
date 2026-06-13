package com.drstrong.health.common.im;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.im.support.ImMessage;
import com.drstrong.health.common.vo.doctor.RecommendDoctorInfoVO;
import com.drstrong.health.common.vo.scale.ProfessionalWomenScaleResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScaleResultMessage implements ImMessage, Serializable {
    private static final long serialVersionUID = 2091062412304784674L;

    @ApiModelProperty(value = "医生用户中心ID")
    private String ucDoctorId;

    @ApiModelProperty(value = "患者用户中心ID")
    private String ucPatientId;

    @ApiModelProperty(value = "项目ID")
    private String projectId;

    @ApiModelProperty(value = "机构ID")
    private String orgId;

    @ApiModelProperty(value = "中台用户ID")
    private String middlePlatformUserId;

    @ApiModelProperty(value = "推荐医生VO")
    private RecommendDoctorInfoVO recommendDoctorInfoVO;

    @ApiModelProperty("职业女性量表结果")
    private ProfessionalWomenScaleResult professionalWomenScaleResult;

    public String getRecommendDoctorInfoVO() {
        if (ObjectUtil.isNotNull(recommendDoctorInfoVO)) {
            return JSONUtil.toJsonStr(recommendDoctorInfoVO);
        }
        return StrUtil.EMPTY;
    }

    public String getProfessionalWomenScaleResult() {
        if (ObjectUtil.isNotNull(professionalWomenScaleResult)) {
            return JSONUtil.toJsonStr(professionalWomenScaleResult);
        }
        return StrUtil.EMPTY;
    }

}

