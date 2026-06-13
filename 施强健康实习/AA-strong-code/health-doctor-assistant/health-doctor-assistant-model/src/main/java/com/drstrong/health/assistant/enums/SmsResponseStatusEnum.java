package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.Arrays;

/**
 *  短信响应状态枚举
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:42 2024/10/10
 * @Description： 短信响应状态枚举
 * @Modified By：
 */
@Getter
@AllArgsConstructor
public enum SmsResponseStatusEnum {

    /**
     *  短信状态枚举
     */
    DELIVRD("DELIVRD", "用户已成功收到短信。"),
    EXPIRED("EXPIRED", "短信已超时。"),
    DELETED("DELETED", "短信已删除。"),
    UNDELIV("UNDELIV", "短信递送失败。"),
    ACCEPTD("ACCEPTD", "短信已接收。"),
    UNKNOWN("UNKNOWN", "短信状态未知。"),
    REJECTD("REJECTD", "短信被拒绝。"),
    E200018("E200018", "国内短信发送方通道校验失败。"),
    E200019("E200019", "国内短信发送方匹配通道失败。"),
    E200020("E200020", "国内短信签名通道校验失败。"),
    E200021("E200021", "国内短信签名匹配通道失败。"),
    E200022("E200022", "国内短信接收方通道校验失败。"),
    E200023("E200023", "国内短信接收方匹配通道失败。"),
    E200025("E200025", "国际短信接收方通道校验失败。"),
    E200026("E200026", "国际短信接收方匹配通道失败。"),
    E200027("E200027", "匹配网关失败。"),
    E200032("E200032", "短信需要模板。"),
    E200034("E200034", "短信重传超时。"),
    E200035("E200035", "短信协议字段替换失败。"),
    E200036("E200036", "南向速率管控配置为0。"),
    E200038("E200038", "接收长短信超时。"),
    MILIMIT("MILIMIT", "号码达到分钟下发限制。"),
    LIMIT("LIMIT", "号码达到下发限制。"),
    BEYONDN("BEYONDN", "短信关键字拦截。"),
    BLACK("BLACK", "号码黑名单。"),
    DJ_0255("DJ:0255", "运营商拦截，一般是因为短信内容不允许发送。"),
    CODE_1("1", "此类错误码多为手机号码问题，如手机为空号，关机，停机等。"),
    CODE_24("24", "此类错误码多为手机号码问题，如手机为空号，关机，停机等。"),
    MK("MK:*", "此类错误码多为手机号码问题，如手机为空号，关机，停机等。"),
    MN("MN:*", "此类错误码多为手机号码问题，如手机为空号，关机，停机等。"),
    LT0001("LT:0001", "此类错误码多为手机号码问题，如手机为空号，关机，停机等。"),
    MA("MA:*", "SMSC未返回响应消息。"),
    MB("MB:*", "SMSC返回错误响应消息。"),
    MC("MC:*", "未从SMSC处接收到状态报告。"),
    CA("CA:*", "SCP未返回响应消息。"),
    CB("CB:*", "SCP返回错误响应消息。"),
    DA("DA:*", "DSMP未返回响应消息。"),
    DB("DB:*", "DSMP返回错误响应消息。"),
    SA("SA:*", "SP未返回响应消息。"),
    SB("SB:*", "SP返回错误响应消息。"),
    IA("IA:*", "下一级ISMG未返回响应消息。"),
    IB("IB:*", "下一级ISMG返回错误响应消息。"),
    IC("IC:*", "没有从下一级ISMG处接收到状态报告。"),
    SC_0001("SC:0001", "人工审核拦截。"),
    SC_0002("SC:0002", "人工审核告警拦截。"),
    SC_0003("SC:0003", "黑名单拦截。"),
    SC_0004("SC:0004", "红名单拦截。"),
    SC_0005("SC:0005", "投诉黑名单。"),
    SC_0006("SC:0006", "禁用关键字拦截。"),
    SC_0007("SC:0007", "特征关键字拦截。"),
    SC_0008("SC:0008", "管控关键字拦截。"),
    SC_0009("SC:0009", "缺失必备关键字。"),
    SC_0010("SC:0010", "短信超频拦截。"),
    SC_0011("SC:0011", "时段管控拦截。"),
    SC_0012("SC:0012", "人工审核超时处理。"),
    SC_0013("SC:0013", "签名黑名单拦截。"),
    SC_0014("SC:0014", "免审核模板匹配。"),
    SC_0015("SC:0015", "拦截模板匹配。"),
    SC_0016("SC:0016", "退订黑名单拦截。"),
    SC_0017("SC:0017", "非报备模板拦截。"),
    SC_0018("SC:0018", "非报备签名拦截。");

    private String code;
    private String desc;

    public static String getDescByCode(String code) {
        return Arrays.stream(SmsResponseStatusEnum.values())
                .filter(item -> new PathPatternParser().parse(item.code).matches(PathContainer.parsePath(code)))
                .findFirst()
                .map(SmsResponseStatusEnum::getDesc)
                .orElse("未知异常");
    }

    public static Boolean isSuccess(String code) {
        return DELIVRD.getCode().equals(code) || ACCEPTD.getCode().equals(code);
    }

}
