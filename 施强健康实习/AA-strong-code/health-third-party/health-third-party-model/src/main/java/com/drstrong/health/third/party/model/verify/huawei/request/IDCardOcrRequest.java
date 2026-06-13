package com.drstrong.health.third.party.model.verify.huawei.request;

import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/25 16:01
 */
@Data
@Valid
public class IDCardOcrRequest implements Serializable {
    private static final long serialVersionUID = 8005256012089050340L;

    @NotBlank(message = "身份证头像面base64文件不能为空")
    private String idCardUp;

    @NotBlank(message = "身份证国徽面base64文件不能为空")
    private String idCardDown;

    @NotNull(message = "用户id不能为空")
    private Long ucUserId;
}
