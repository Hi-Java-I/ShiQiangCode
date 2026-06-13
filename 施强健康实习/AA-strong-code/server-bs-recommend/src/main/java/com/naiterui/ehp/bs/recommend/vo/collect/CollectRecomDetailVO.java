package com.naiterui.ehp.bs.recommend.vo.collect;



import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 病历数据收集邀请通知页返回数据
 * @author gongbaoqiang 
 * @since 3.1.0
 */
@ApiModel(value = "邀请通知页数据")
public class CollectRecomDetailVO {
    
    public static final  Integer COLLECT_MESSAGE_AGREE_DEFAULT = 0; //未点击按钮
    
    public static final  Integer COLLECT_MESSAGE_AGREE_YES = 1;  //已选择同意收集
    
    public static final  Integer COLLECT_MESSAGE_AGREE_NEVER = 2;  //已选择暂不同意收集
    
    public static final  Integer COLLECT_MESSAGE_TIMEOUT = 3;  //消息已超时

    
    @ApiModelProperty(value = "消息标识：0 显示按钮， 1 已同意， 2 暂不同意 ， 3 已超时")
    private Integer agreeFlag;
    
    @ApiModelProperty(value = "处方奖励金额")
    private Integer reward;
    
    public CollectRecomDetailVO() {}
    
    public CollectRecomDetailVO(Integer agreeFlag, Integer reward) {
        this.agreeFlag = agreeFlag;
        this.reward = reward;
    }

    public Integer getAgreeFlag() {
        return agreeFlag;
    }

    public void setAgreeFlag(Integer agreeFlag) {
        this.agreeFlag = agreeFlag;
    }

    public Integer getReward() {
        return reward;
    }

    public void setReward(Integer reward) {
        this.reward = reward;
    }
    

    public String toString() {
        return "CollectRecomDetailVO=[agreeFlag="+agreeFlag+",reward="+reward+"]";
    }
}
