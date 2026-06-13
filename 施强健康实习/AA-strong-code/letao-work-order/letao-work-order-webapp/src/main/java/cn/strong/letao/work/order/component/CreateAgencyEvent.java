package cn.strong.letao.work.order.component;

import cn.strong.common.enums.BaseCode;
import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.WorkOrderAgencyContent;
import cn.strong.letao.work.order.constants.WorkOrderType;
import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: dongzhengbei
 * @since: 2022.07.19 17:27
 */
@ToString
@Getter
@Setter
@Accessors(chain = true)
public class CreateAgencyEvent extends ApplicationEvent implements Serializable {
    /**
     * 待办消息类型： 1-回复工单，2-跟进工单，3-抄送工单
     *
     * @see {@link WorkOrderType#getCode()}
     */

    private Integer agencyType;

    /**
     * 工单ID
     */
    private Long workOrderId;

    /**
     * 接收人员
     */
    private List<Long> userIds;

    /**
     * 1。患者/bd名称   username
     * 2。会话参数/详情链接参数 ?未知
     * 3。超时时间 expiretime
     * 具体参数见{@link WorkOrderAgencyContent}枚举类中${}部分
     */
    private Map<String, String> params;

    /**
     * 来源名称
     */
    private String sourceName = "工单";

    /**
     * 状态名称
     */
    private String stateName;

    /**
     * 消息唯一主键
     */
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
    public CreateAgencyEvent(Object source) {
        super(source);
    }

    public CreateAgencyEvent setUserIds(Long... userIds) {
        this.userIds = Lists.newArrayList(userIds);
        return this;
    }

    public Map<String, String> getParams() {
        return params != null ? params : new HashMap<>();
    }

    public Boolean paramNotNull(){
        WorkOrderAgencyContent agencyContent = BaseCode.getByCode(WorkOrderAgencyContent.class, agencyType);
        return CollectionUtils.isNotEmpty(userIds) && workOrderId != null && agencyContent != null;
    }

}
