package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/4/8 17:32
 * @ClassName: OpenVerificationDigitalVO
 * @Description : 数字营销应用打开校验VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OpenVerificationDigitalVO {

    @ApiModelProperty("跳转三方URL")
    private String thirdPartyUrl;

}
