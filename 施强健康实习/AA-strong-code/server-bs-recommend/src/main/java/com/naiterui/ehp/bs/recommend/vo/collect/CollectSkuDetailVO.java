package com.naiterui.ehp.bs.recommend.vo.collect;



import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "病历数据收集药品详细说明")
public class CollectSkuDetailVO {

    /**
     * 药品全名
     */
    @ApiModelProperty(value = "药品全名")
    private String name;
    
    /**
     * 随机数（1-5）天数
     */
    @ApiModelProperty(value = "数量")
    private Integer quantity;
    
    /**
     * 疗程:单位（天）
     */
    @ApiModelProperty(value = "疗程")
    private String course;
    
    /**
     * 病历数据收集费
     */
    @ApiModelProperty(value = "病历数据收集费")
    private Integer reward;
    
    public CollectSkuDetailVO() {}
    
    public CollectSkuDetailVO(String name, Integer quantity, String course, Integer reward) {
        this.name = name;
        this.quantity = quantity;
        this.course = course;
        this.reward = reward;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public Integer getReward() {
        return reward;
    }

    public void setReward(Integer reward) {
        this.reward = reward;
    }
    

    public String toString() {
        return "CollectSkuDetailVO=[name="+name+","
                + "quantity="+quantity+",course="+course+",reward="+reward+"]";
    }
    
}
