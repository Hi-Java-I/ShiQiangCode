package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "RecordPastVO", description = "既往史的列表项")
public class RecordPastVO implements Serializable {

    @ApiModelProperty(value = "名称：（如：常用输入，药过敏）")
    private String name;

    @ApiModelProperty(value = "项目列表")
    private List<String> itemList;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getItemList() {
        return itemList;
    }

    public void setItemList(List<String> itemList) {
        this.itemList = itemList;
    }

}
