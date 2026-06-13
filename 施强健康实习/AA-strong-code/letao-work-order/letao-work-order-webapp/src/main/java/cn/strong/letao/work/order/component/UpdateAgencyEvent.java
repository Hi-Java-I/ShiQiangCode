package cn.strong.letao.work.order.component;

import cn.strong.leke.common.utils.CollectionUtils;
import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.util.List;

/**
 * @author: dongzhengbei
 * @since: 2022.07.19 17:27
 */
@Getter
@Setter
@Accessors(chain = true)
public class UpdateAgencyEvent extends ApplicationEvent implements Serializable {
    //待办消息类型： 1-回复工单，2-跟进工单，3-抄送工单
    private Integer agencyType;

    //工单id
    private Long workOrderId;

    //接收人员
    private List<Long> userIds;

    //更新状态
    private Integer status;

    // 消息唯一主键
    private String msgKey;

    /**
     * 消息类型：100-处理待办 600-拒绝待办 300-超时待办
     */
    private Integer stateCode;


    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public UpdateAgencyEvent(Object source) {
        super(source);
    }

    public UpdateAgencyEvent setUserIds(Long... userIds) {
        this.userIds = Lists.newArrayList(userIds);
        return this;
    }

    public Boolean paramNotNull(){
        return CollectionUtils.isNotEmpty(userIds) && workOrderId != null;
    }

    @Override
    public String toString() {
        return "UpdateAgencyEvent{" +
                "agencyType=" + agencyType +
                ", workOrderId=" + workOrderId +
                ", userIds=" + userIds +
                ", status=" + status +
                ", msgKey='" + msgKey + '\'' +
                ", stateCode=" + stateCode +
                '}';
    }
}
