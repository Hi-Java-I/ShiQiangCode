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
 * 处方作废消息模板通知
 * @author zhangzhenwu
 */
@Data
@Builder
@AllArgsConstructor
public class RecomInvalidMsg extends BaseNotice {

    private static final long serialVersionUID = -6804999755770215969L;
    /**
     * 处方单号
     */
    private String serialNumber;
    /**
     * 金额
     */
    private String price;
    /**
     * 作废备注
     */
    private String remark;

    /**
     * 医生姓名
     */
    private String doctorName;

    @Override
    public String getTemplateLabel() { return "RECOM_INVALID"; }

    @Override
    public void handleContent(List<TemplateProperties.Content> contentList) {
        Map<String, String> formatMap = new HashMap<>();
        formatMap.put("SERIAL_NUMBER", this.serialNumber);
        formatMap.put("PRICE", this.price);
        formatMap.put("REMARK", this.remark);
        formatMap.put("DOCTOR_NAME", this.doctorName);
        super.formatData(contentList, formatMap);
    }

    @Override
    public boolean validate() {
        return super.validate() && StringUtils.isNoneBlank(serialNumber)
                && StringUtils.isNoneBlank(price)
                && StringUtils.isNoneBlank(remark)
                && StringUtils.isNoneBlank(doctorName);
    }

}
