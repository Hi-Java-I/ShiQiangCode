package com.drstrong.health.third.party.tccc.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author zkp
 * @Date 2023 02 23 10 39
 * 关于回调接口返回值
 * 返回格式需为 json 类型，格式参考接口文档。如果成功，ErrCode 字段需要置为0。否则 TCCC 会尝试重推数据，最大重试次数为3次。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CallBackResponse {

    private String ErrMsg;

    private Integer ErrCode;

    public static CallBackResponse ok(){
        return new CallBackResponse(null, 0);
    }

    public static CallBackResponse fail(String errMsg){
        return new CallBackResponse(errMsg, -1);
    }
}
