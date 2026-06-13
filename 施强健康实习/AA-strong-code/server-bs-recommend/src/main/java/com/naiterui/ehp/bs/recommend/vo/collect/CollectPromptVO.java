package com.naiterui.ehp.bs.recommend.vo.collect;



import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 描述：病历数据收集是否有同意提示VO
 * @author gongbaoqiang 
 * @since 3.1.0
 */
@ApiModel(value = "病历数据收集提示相关信息")
public class CollectPromptVO {
    
    /**
     * 是否提示病历数据收集标识： 0 不提示
     */
    public static final int COLLECT_TIPS_NO = 0;
    /**
     * 是否提示病历数据收集标识： 1 提示
     */
    public static final int COLLECT_TIPS_YES = 1;

    @ApiModelProperty(value = "是否提示病历数据收集标识： 0 不提示， 1 提示")
    private Integer flag;
    
    @ApiModelProperty(value = "平台补贴医事服务费")
    private Integer cost;
    
    @ApiModelProperty(value = "病历数据收集费")
    private Integer reward;
    
    public CollectPromptVO() {}
    
    public CollectPromptVO(Integer flag, Integer cost, Integer reward) {
        this.flag = flag;
        this.cost = cost;
        this.reward = reward;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public Integer getCost() {
        return cost;
    }

    public void setCost(Integer cost) {
        this.cost = cost;
    }

    public Integer getReward() {
        return reward;
    }

    public void setReward(Integer reward) {
        this.reward = reward;
    }
    

    public String toString() {
        return "CollectPromptVO=[flag="+flag+","
                + "cost="+cost+",reward="+reward+"]";
    }
    
}
