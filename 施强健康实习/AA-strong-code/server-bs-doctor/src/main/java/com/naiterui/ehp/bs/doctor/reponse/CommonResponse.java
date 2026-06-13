package com.naiterui.ehp.bs.doctor.reponse;

import com.drstrong.health.common.enums.ResultStatus;
import lombok.Data;

import java.io.Serializable;

@Data
public class CommonResponse<T> implements Serializable {

    private static final long serialVersionUID = -2488503289274392586L;

    /**
     * 状态码
     * 0：表示正常
     * 其余数值表示出现错误，该值对应ExceptionCode中定义的异常码
     */
    private String code;

    /**
     * 信息内容
     */
    private String msg;

    /**
     * 数据信息
     */
    private T data;

    public CommonResponse() {
    }

    public CommonResponse(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public CommonResponse(String code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public CommonResponse(ResultStatus resultStatus) {
        this.code = resultStatus.getCode();
        this.msg = resultStatus.getMessage();
        this.data = null;
    }

    public static <T> CommonResponse<T> success(){
        return new CommonResponse<>(ResultStatus.SUCCESS);
    }

    public static <T> CommonResponse<T> success(T data){
        CommonResponse<T> vo = CommonResponse.success();
        vo.setData(data);
        return vo;
    }

    public static <T> CommonResponse<T> fail(){
        return new CommonResponse<>(ResultStatus.FAIL);
    }

    public static <T> CommonResponse<T> fail(String msg) {
        return new CommonResponse<>("-1",msg,null);
    }

    public static <T> CommonResponse<T> fail(ResultStatus codeEnum) {
        return new CommonResponse<>(codeEnum.getCode(),codeEnum.getMessage(),null);
    }

    public CommonResponse<T> setResponseCode(ResultStatus responseCode){
        this.setCode(responseCode.getCode());
        this.setMsg(responseCode.getMessage());
        return this;
    }

    public CommonResponse<T> setFail(){
        this.setCode(ResultStatus.FAIL.getCode());
        this.setMsg(ResultStatus.FAIL.getMessage());
        this.setData(null);
        return this;
    }

    public CommonResponse<T> setSuccess(){
        this.setCode(ResultStatus.SUCCESS.getCode());
        this.setMsg(ResultStatus.SUCCESS.getMessage());
        return this;
    }

    public boolean isSuccess(){
        return this.code == ResultStatus.SUCCESS.getCode();
    }
}
