package cn.strong.letao.work.order.exception;

import cn.strong.common.enums.CommonErrorCode;
import cn.strong.common.exception.BusinessRequestException;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/15 16:46.
 */
public class NoMatchUserByErpSnException extends BusinessRequestException {
    public NoMatchUserByErpSnException(String erpSn) {
        super(CommonErrorCode.REQUEST_PARAM_ERROR.getCode(), String.format("通过ERP档案号[%s]没有找到对应的用户", erpSn));
    }
}
