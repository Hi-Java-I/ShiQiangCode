package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

@Api("处理事件处理器枚举")
@Getter
public enum DealEventHandlerEnum implements BaseCode<Integer, String> {
    /**
     * 工单业务类型-处理事件处理器枚举类
     */
    PRIVATE_CHAT(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),"privateChatDealEventHandler"),
    BUILD_RECORD(WorkOrderBusinessType.BUILD_RECORD.getCode(),"buildRecordDealEventHandler"),
    FOLLOW_UP_CONFIRM(WorkOrderBusinessType.FOLLOW_UP_CONFIRM.getCode(),"followUpConfirmDealEventHandler"),
    FOLLOWING(WorkOrderBusinessType.FOLLOWING.getCode(),"followingDealEventHandler")
    ;

    private final Integer code;
    private final String name;

    DealEventHandlerEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
