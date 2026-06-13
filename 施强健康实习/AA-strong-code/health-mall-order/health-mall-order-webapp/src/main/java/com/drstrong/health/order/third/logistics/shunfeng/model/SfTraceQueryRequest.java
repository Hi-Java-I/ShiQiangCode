package com.drstrong.health.order.third.logistics.shunfeng.model;

import com.google.common.base.Joiner;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

@Data
public class SfTraceQueryRequest{

    private List<String> trackingNumber;

    private String clientCode;

    /**
     * 收件人手机号后四位
     */
    private String phone;

    public void setCode(String clientCode) {
        this.clientCode = clientCode;
    }

    public String getXml() {
        String xml = "<Request service='RouteService' lang='zh-CN'>\n" +
                "<Head>" + clientCode + "</Head>\n" +
                "<Body>\n" +
                "<RouteRequest\n" +
                "tracking_type='1'\n" +
                "method_type='1'\n" +
                "tracking_number='" + Joiner.on(",").join(trackingNumber) + "'/>\n" +
                "</Body>\n" +
                "</Request>";
        //桐庐增加手机号加面单查询
        if(StringUtils.isNotEmpty(phone)){
            xml = "<Request service='RouteService' lang='zh-CN'>\n" +
                    "<Head>" + clientCode + "</Head>\n" +
                    "<Body>\n" +
                    "<RouteRequest\n" +
                    "tracking_type='1'\n" +
                    "method_type='1'\n" +
                    "check_phoneNo=" + "'" + phone + "'\n" + 
                    "tracking_number='" + Joiner.on(",").join(trackingNumber) + "'/>\n" +
                    "</Body>\n" +
                    "</Request>";
        }
        return xml;
    }
}
