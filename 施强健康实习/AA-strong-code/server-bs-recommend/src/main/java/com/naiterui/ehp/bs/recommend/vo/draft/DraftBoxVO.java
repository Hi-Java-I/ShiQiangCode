package com.naiterui.ehp.bs.recommend.vo.draft;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author wanglin
 * @date 2018/11/15 14:45
 * @since 1.0.0
 */
public class DraftBoxVO implements Serializable {

    private static final long serialVersionUID = 4749646301486248253L;


    /**
     * 诊断信息
     */
    @ApiModelProperty(value = "诊断信息")
    private List<String> diagnoseList;

    @ApiModelProperty(value = "非标准诊断自动删除提示")
    private String diagnoseDeleteTip;

    /**
     * 药品信息
     */
    @ApiModelProperty(value = "药品信息")
    private List<DraftBoxItemVO> itemList;

    public List<DraftBoxItemVO> getItemList() {
        return itemList;
    }

    public void setItemList(List<DraftBoxItemVO> itemList) {
        this.itemList = itemList;
    }

    public String getDiagnoseDeleteTip() {
        return diagnoseDeleteTip;
    }

    public void setDiagnoseDeleteTip(String diagnoseDeleteTip) {
        this.diagnoseDeleteTip = diagnoseDeleteTip;
    }


    public List<String> getDiagnoseList() {
        return diagnoseList;
    }

    public void setDiagnoseList(List<String> diagnoseList) {
        this.diagnoseList = diagnoseList;
    }


    @Override
    public String toString() {
        return "DraftBoxVO{" +
                "diagnoseList=" + diagnoseList +
                ", diagnoseDeleteTip='" + diagnoseDeleteTip + '\'' +
                ", itemList=" + itemList +
                '}';
    }
}
