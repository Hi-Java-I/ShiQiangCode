package com.drstrong.health.cure.bo.old;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xialiang
 * @Description 新支付服务 内部接口调用下单返回结果
 * @date Created in 17:17 2021/12/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class NewUnifiedOrderResultBO {
    /**
     *应用编号
     */
    @ApiModelProperty(value = "应用编号", required = true)
    private String appId;
    /**
     *时间戳
     */
    @ApiModelProperty(value = "时间戳", required = true)
    private String timeStamp;
    /**
     *签名盐 随机数 使用时间戳
     */
    @ApiModelProperty(value = "签名盐 随机数 使用时间戳", required = true)
    private String nonceStr;
    /**
     *预支付id字段
     * 签名时字段名称使用package
     */
    @ApiModelProperty(value = "预支付id字段", required = true)
    private String packageStr;
    /**
     *签名方式
     */
    @ApiModelProperty(value = "签名方式", required = true)
    private String signType;
    /**
     *签名
     */
    @ApiModelProperty(value = "签名", required = true)
    private String paySign;
    /**
     *签名
     */
    @ApiModelProperty(value = "支付单号", required = true)
    private String tradeSn;

    public List<String> buildSignList() {
        //参与签名的参数：appId  timeStamp  nonceStr package
        List<String> signMsg = new ArrayList<>();
        signMsg.add(appId);
        signMsg.add(timeStamp);
        signMsg.add(nonceStr);
        signMsg.add(packageStr);
        return signMsg;
    }
}
