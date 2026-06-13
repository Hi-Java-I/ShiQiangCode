package com.drstrong.health.third.party.his.model;

import cn.hutool.extra.validation.BeanValidationResult;
import cn.hutool.extra.validation.ValidationUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.stream.Collectors;

/**
 * his 统一的调用入参
 *
 * @author liuqiuyi
 * @date 2023/2/27 16:47
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HisRequest implements Serializable {
    private static final long serialVersionUID = -6710919367351867473L;
    public static final String NO = "NO";

    private String appId;

    private String timestamp;

    private String encryptMethod;

    @NotBlank(message = "请求的参数内容不能为空")
    private String encrypt;

    private String signMethod;

    private String sign;

    private String version;

    public <T> T convert(Class<T> tClass) {
        T bean = JSONUtil.toBean(this.getEncrypt(), tClass);
        BeanValidationResult beanValidationResult = ValidationUtil.warpValidate(bean);
        if (!beanValidationResult.isSuccess()) {
            String errorMessage = beanValidationResult.getErrorMessages().stream().map(BeanValidationResult.ErrorMessage::getMessage).collect(Collectors.joining(","));
            throw new BusinessException(errorMessage);
        }
        return bean;
    }
}
