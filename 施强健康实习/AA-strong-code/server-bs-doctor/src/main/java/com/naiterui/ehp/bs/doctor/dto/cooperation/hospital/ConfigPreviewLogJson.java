package com.naiterui.ehp.bs.doctor.dto.cooperation.hospital;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author lsx
 * 预览日志json
 */
@Data
public class ConfigPreviewLogJson {

    /**
     * 公众号名称
     */
    private String officialAccountName;

    /**
     * 医院/科室/医生名称
     */
    private String name;

}
