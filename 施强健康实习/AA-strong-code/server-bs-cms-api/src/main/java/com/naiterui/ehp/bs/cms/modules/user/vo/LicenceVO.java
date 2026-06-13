package com.naiterui.ehp.bs.cms.modules.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Url;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class LicenceVO implements java.io.Serializable {

    private static final long serialVersionUID = -1036137734904624023L;

    @ApiModelProperty(value = "XX证号")
//    @SensitiveIdCard
    private String number;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "到期天数")
    private Integer expireDay;

    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer subType;

    @ApiModelProperty(value = "图片")
    @Url(config = "file.url.read-prefix.doctor", code = "0" ,type = "config")
    private List<String> urls;

    @ApiModelProperty(value = "有效开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date validStartTime;

    @ApiModelProperty(value = "有效结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date validEndTime;

}
