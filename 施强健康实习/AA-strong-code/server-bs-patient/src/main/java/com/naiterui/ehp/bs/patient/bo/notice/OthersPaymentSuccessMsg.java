package com.naiterui.ehp.bs.patient.bo.notice;

import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 他人代付成功通知模板
 *
 * @author zkp
 */
@Data
@Builder
public class OthersPaymentSuccessMsg extends BaseNotice {
    /**
     * 付款人
     */
    private String payUserName;

    /**
     * 付款金额
     */
    private String amount;

    /**
     * 付款时间
     */
    private String payTime;

    /**
     * 服务类型
     */
    private String serviceType;


    @Override
    public String getTemplateLabel() {
        return "OTHERS_PAYMENT_SUCCESS";
    }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("PAY_USER_NAME", this.getPayUserName());
        formatMap.put("PAY_TIME", this.getPayTime());
        formatMap.put("SERVICE_TYPE", this.getServiceType());
        formatMap.put("AMOUNT", this.getAmount());
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() &&
                StringUtils.isNotBlank(amount) &&
                StringUtils.isNotBlank(payUserName) &&
                StringUtils.isNotBlank(payTime);
    }

}
