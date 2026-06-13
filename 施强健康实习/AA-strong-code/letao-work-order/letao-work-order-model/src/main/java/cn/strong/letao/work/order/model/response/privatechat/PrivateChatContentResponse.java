package cn.strong.letao.work.order.model.response.privatechat;

import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.request.prviatechat.PrivateChatContent;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 私聊工单内容 继续保留使用
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 13:44.
 */
@Data
public class PrivateChatContentResponse implements Serializable {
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

    public String getStateName() {
        return BaseCode.getNameByCode(WorkOrderState.class, getState());
    }

    public Integer getState() {
        if (StringUtils.isNotBlank(this.subState) && isPending(this.state)) {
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
