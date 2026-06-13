/**
 *
 */
package com.naiterui.ehp.bs.cms.modules.supervision.vo.emr;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;

/**

 * @since 2.16
 */
@ApiModel(value = "AmcResultVO", description = "AMC结果VO")
public class AmcResultVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -8543198001761471122L;

    @ApiModelProperty(value = "问诊记录")
    @JsonInclude(Include.NON_NULL)
    private String inquirySymptom;

    @ApiModelProperty(value = "预诊建议")
    @JsonInclude(Include.NON_NULL)
    private List<ConclusionVO> conclusions;

    public String getInquirySymptom() {
        return this.inquirySymptom;
    }

    public void setInquirySymptom(String inquirySymptom) {
        this.inquirySymptom = inquirySymptom;
    }

    public List<ConclusionVO> getConclusions() {
        return this.conclusions;
    }

    public void setConclusions(List<ConclusionVO> conclusions) {
        this.conclusions = conclusions;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
