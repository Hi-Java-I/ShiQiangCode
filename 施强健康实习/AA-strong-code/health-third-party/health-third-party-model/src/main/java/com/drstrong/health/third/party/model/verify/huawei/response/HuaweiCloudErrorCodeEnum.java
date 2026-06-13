package com.drstrong.health.third.party.model.verify.huawei.response;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;


@Getter
@AllArgsConstructor
public enum HuaweiCloudErrorCodeEnum {
    IVS_0001("IVS.0001", "请求体参数为null或空。"),
    IVS_0002("IVS.0002", "请求体参数冗余，req_data的元素数量大于1。"),
    IVS_0003("IVS.0003", "请求参数有一些必要的参数为null。"),
    IVS_0004("IVS.0004", "图像的base64数据量大于4MB或小于10KB。"),
    IVS_0006("IVS.0006", "输入的人脸图像不合法。"),
    IVS_0007("IVS.0007", "输入的身份证图像错误，请换张图像重试。"),
    IVS_0009("IVS.0009", "人脸检测失败，请检查输入。"),
    IVS_0010("IVS.0010", "人脸比对失败，请检查输入。"),
    IVS_0011("IVS.0011", "请求参数有错误格式，uuid超过64位。"),
    IVS_0012("IVS.0012", "缺少请求头或请求头为空。"),
    IVS_0013("IVS.0013", "Token异常。"),
    IVS_0014("IVS.0014", "服务已冻结。"),
    IVS_0015("IVS.0015", "服务未开通。"),
    IVS_0101("IVS.0101", "服务内部错误。");
    private final String code;
    private final String message;


    public static String getMessageByCode(String code) {
        return Arrays.stream(HuaweiCloudErrorCodeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(HuaweiCloudErrorCodeEnum::getMessage).orElse(CharSequenceUtil.EMPTY);
    }
}
