package cn.strong.letao.work.order.model.response.auth;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.request.prviatechat.PrivateChatContent;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.google.common.base.Strings;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author Mars
 * @date 2022/10/24 18:08
 */
@ApiModel("用户工单流程内容")
@Data
public class AuthContentResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "私聊会话id", required = true)
    private String sessionId;

    @ApiModelProperty(value = "标题", required = true)
    private String title;

    @ApiModelProperty(value = "创建时间", required = true)
    private LocalDateTime createTime;

    @ApiModelProperty(value = "工单状态，可选值 100:待处理;200:已完成;300:已过期;400:已失效;", required = true)
    private Integer state;

    @ApiModelProperty(value = "工单状态名称")
    private String stateName;

    @ApiModelProperty(value = "子状态 secondState:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期")
    private String subState;

    @ApiModelProperty(value = "用户信息，事件的触发者", notes = "事件为【BD回复患者私聊消息超时】，为患者\n事件为【BD处理回复工单超时】，为BD；其他完成事件，表示完成者", required = true)
    private User user;

    @ApiModelProperty(value = "消息列表，取事件触发时最多前5条聊天内容", required = true)
    private List<Message> messages;

    @ApiModelProperty("工单类型")
    private Integer type;

    @ApiModelProperty("业务工单类型 1-私聊工单 2-建档工单 3-随访确认工单 4-疗效追踪工单 20-自定义工单")
    private Integer businessType;

    @JsonIgnore
    @ApiModelProperty("事件类型")
    private Integer processEventType;

    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("流程关联的工单id")
    private Long workorderId;

    @ApiModelProperty("内容信息")
    private String content;

    public String getStateName() {
        return BaseCode.getNameByCode(WorkOrderState.class, getState());
    }

    public Integer getState() {
        if (Objects.equals(WorkOrderBusinessType.CUSTOM.getCode(), businessType)) {
            if (Objects.equals(WorkOrderEventType.P2P_OVERDUE_EVENT.getCode(), processEventType)) {
                return WorkOrderState.EXPIRED.getCode();
            }
        } else if (StringUtils.isNotBlank(this.subState) && isPending(this.state)) {
            SubStateBo subStateBo = JSON.parseObject(this.subState, SubStateBo.class);
            if (Objects.nonNull(subStateBo) && Objects.equals(SecondStateEnum.EXPIRED.getCode(), subStateBo.getSecondState())) {
                return WorkOrderState.EXPIRED.getCode();
            }
        }
        return state;
    }

    private boolean isPending(Integer state) {
        return Objects.equals(WorkOrderState.PENDING.getCode(), state);
    }

    @Data
    public static class User extends PrivateChatContent.User implements Serializable {

    }

    @Data
    public static class Message extends PrivateChatContent.Message implements Serializable {

        @ApiModelProperty(value = "消息发送者，会进行格式拼接", required = true)
        private String showUsername;

        public String getShowUsername() {
            String n;
            if ("1".equals(getRoleId()) && Strings.isNullOrEmpty(getUsername())) {
                n = "患者";
            } else {
                n = renamePatientName(getUsername());
            }
            setUsername(n);
            return n;
        }

    }

    public static String renamePatientName(String name) {
        String rename;
        if (Strings.isNullOrEmpty(name)) {
            rename = "xx";
        } else {
            rename = name.substring(0, 1);
            rename += name.length() <= 2 ? "X" : "XX";
        }
        return rename;
    }
}
