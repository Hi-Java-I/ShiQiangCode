package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lsx
 * 预览日志request
 */
@Data
@Builder
public class ConfigPreviewLogRequest {


    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    @NotNull(message = "合作模式不能为空")
    private Integer configType;

    /**
     * 真实医院 id
     */
    @NotNull(message = "真实医院ID不能为空")
    private Long realHospitalId;

    /**
     * 公众号名称
     */
    @NotBlank(message = "公众号名称不能为空")
    private String officialAccountName;

    /**
     * 医院/科室/医生名称
     */
    @NotBlank(message = "名称不能为空")
    private String name;

}
