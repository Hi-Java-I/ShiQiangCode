/**
 *
 */
package com.naiterui.ehp.bs.cms.modules.supervision.vo.emr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;

/**

 * @since 2.16
 */
@ApiModel(value = "ConclusionVO", description = "预诊建议VO")
public class ConclusionVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7438730778193607702L;

    @ApiModelProperty(value = "诊断结论")
    private String conclusion;

    @ApiModelProperty(value = "可能结果")
    private String title;

    @ApiModelProperty(value = "解释")
    private String content;

    @ApiModelProperty(value = "建议措施")
    private List<String> items;

    public String getConclusion() {
        return this.conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getItems() {
        return this.items;
    }

    public void setItems(List<String> items) {
        this.items = items;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
