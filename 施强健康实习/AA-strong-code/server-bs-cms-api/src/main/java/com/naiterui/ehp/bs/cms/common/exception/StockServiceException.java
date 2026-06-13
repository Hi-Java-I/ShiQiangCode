package com.naiterui.ehp.bs.cms.common.exception;

import com.naiterui.ehp.bp.support.exception.BaseException;

/**
 * 库存业务异常
 *
 * @author zhouyanxin
 * @date 2019/1/12 下午9:33
 * @since 1.0.0
 */
@SuppressWarnings("unused")
public class StockServiceException extends BaseException {

    private static final long serialVersionUID = 6038524150076099692L;

    public StockServiceException(String msg) {
        super(msg);
    }

    public StockServiceException(int code) {
        super(code);
    }

    public StockServiceException(int code, String msg) {
        super(code, msg);
    }

    public StockServiceException(String msg, Throwable cause) {
        super(msg, cause);
    }

}
