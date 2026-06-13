package com.drstrong.health.message.tccc.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 *  tccc通话记录结束状态枚举
 *  参考：https://cloud.tencent.com/document/product/679/67257
 *
 * @author lx
 * @date 2023/1/31 15:10
 */
@Getter
public enum  CdrEndStatusEnum {
    OK("ok", "正常结束"),
    UNCONNECTED("unconnected", "未接通"),
    ERROR("error", "异常结束"),
//    SEAT_GIVE_UP("seatGiveUp", "坐席未接"),
//    SEAT_FORWARD("seatForward", "坐席转接"),
//    OUT_BOUND_FORWARD("outboundForward", "外线转接"),
    IVR_GIVE_UP("ivrGiveUp", "语音播放期间挂断"),
    IVR_END("ivrEnd", "语音播放结束挂断"),
//    WAITING_GIVE_UP("waitingGiveUp", "会话排队期间用户放弃"),
    RINGING_GIVE_UP("ringingGiveUp", "振铃期间挂断"),
    NO_SEAT_ONLINE("noSeatOnline", "未接来电"),
//    NOT_WORK_TIME("notWorkTime", "非工作时间"),

    /** 以下为:呼出场景下特有结束状态 **/
//    UNKNOWN("unknown", "未知状态"),
    NOT_ANSWER("notAnswer", "未接听"),
    USER_REJECT("userReject", "拒接挂断"),
    POWER_OFF("powerOff", "关机"),
    NUMBER_NOT_EXIST("numberNotExist", "空号"),
    BUSY("busy", "通话中"),
    OUT_OF_CREDIT("outOfCredit", "欠费"),
//    OPERATOR_ERROR("operatorError", "运营商线路异常"),
//    CALLER_CANCEL("callerCancel", "主叫取消"),
//    NOT_IN_SERVICE("notInService", "不在服务区"),
    ;

    private final String code;
    private final String desc;

    CdrEndStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static CdrEndStatusEnum getByCode(String code){
        return Arrays.stream(values())
                .filter(cdrEndStatusEnum -> cdrEndStatusEnum.code.equals(code))
                .findFirst().orElse(null);
    }

    public static String getDescByCode(String code){
        return Arrays.stream(values())
                .filter(cdrEndStatusEnum -> cdrEndStatusEnum.code.equals(code))
                .map(CdrEndStatusEnum::getDesc)
                .findFirst().orElse("其他");
    }

    public static boolean isProcessing(String code) {
        return isErrorStatus(code);
    }

    public static boolean isDisplay(String code) {
        return !Objects.equals(OK.code, code) || !Objects.equals(NUMBER_NOT_EXIST.code, code);
    }

    public static boolean isErrorStatus(String code) {
        return Objects.equals(IVR_GIVE_UP.code, code) || Objects.equals(RINGING_GIVE_UP.code, code) || Objects.equals(NO_SEAT_ONLINE.code, code) || Objects.equals(IVR_END.code, code ) || Objects.equals(ERROR.code, code);
    }

    public static boolean isIvr(String code) {
        return Objects.equals(IVR_GIVE_UP.code, code) || Objects.equals(IVR_END.code, code);
    }
}
