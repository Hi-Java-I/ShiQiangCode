/**
 *
 */
package com.naiterui.ehp.bs.recommend.remote.result;

import java.util.Collection;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;

/**
 *
 * @author guoyongxiang
 * @since 2.9.0
 */
@Service
public class NaiteruiResultTeansfer extends AbstractResultTeansfer {

    /**
     * 获取成功返回CODE
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @return
     * @see AbstractResultTeansfer#getSuccessCode()
     */
    @Override
    protected int getSuccessCode() {
        return ExceptionCodes.SUCCESS;
    }

    /**
     * 获取错误码映射
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param errorCode
     * @return
     * @see AbstractResultTeansfer#getErrorCodeMapping(int)
     */
    @Override
    protected int getErrorCodeMapping(int errorCode) {
        return errorCode;
    }

    /**
     * 获取业务返回状态码
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param resultNode
     * @return
     * @see AbstractResultTeansfer#getCode(com.fasterxml.jackson.databind.JsonNode)
     */
    @Override
    protected int getCode(JsonNode resultNode) {
        return resultNode.get("code").intValue();
    }

    /**
     * 获取数据节点
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param resultNode
     * @param clazz
     * @return
     * @see AbstractResultTeansfer#getData(com.fasterxml.jackson.databind.JsonNode,
     *      java.lang.Class)
     */
    @Override
    protected <T> JsonNode getData(JsonNode resultNode, Class<T> clazz) {
        JsonNode dataNode = resultNode.get("data");
        if (dataNode != null) {
            // 如果数据节点为数组，则获取第一个元素
            if (dataNode.isArray() && clazz != null && !Collection.class.isAssignableFrom(clazz)) {
                dataNode = dataNode.get(0);
            }
        }
        return dataNode;
    }

}
