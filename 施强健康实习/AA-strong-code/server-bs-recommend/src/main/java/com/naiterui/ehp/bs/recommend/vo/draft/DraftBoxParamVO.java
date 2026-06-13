package com.naiterui.ehp.bs.recommend.vo.draft;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author wanglin
 * @date 2018/11/15 14:45
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DraftBoxParamVO implements Serializable {

    private static final long serialVersionUID = -8435720796181653465L;
    /**
     * 临床诊断字段：
     */
    @ApiModelProperty(value = "诊断信息列表")
    private List<String> diagnosis;

    /**
     * 药品pids列表
     */
    @ApiModelProperty(value = "药品pId列表")
    private List<Long> pids;


    public List<String> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(List<String> diagnosis) {
        this.diagnosis = diagnosis;
    }

    public List<Long> getPids() {
        return pids;
    }

    public void setPids(List<Long> pids) {
        this.pids = pids;
    }


    @Override
    public String toString() {
        return "DraftBoxParamVO{" +
                "diagnosis=" + diagnosis +
                ", pids=" + pids +
                '}';
    }
}
