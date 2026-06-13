/**
 *
 */
package com.naiterui.ehp.bs.recommend.remote.result;


import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;

/**
 * 
 *
 * @author guoyongxiang
 * @since 2.9.0
 */
@Service
public class CrmResultTeansfer extends AbstractResultTeansfer {

    /**
     * 获取成功返回CODE
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @see AbstractResultTeansfer#getSuccessCode()
     * @since 2.9.0
     */
    @Override
    protected int getSuccessCode() {
        return 200;
    }

    /**
     * 获取错误码映射
     *
     * @param errorCode
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @see AbstractResultTeansfer#getErrorCodeMapping(int)
     * @since 2.9.0
     */
    @Override
    protected int getErrorCodeMapping(int errorCode) {
        int mappingCode = this.getSuccessCode();
        switch (errorCode) {

            default:
                mappingCode = ExceptionCodes.HTTP_ERR;
                break;
        }
        return mappingCode;
    }

    /**
     * 获取业务返回状态码
     *
     * @param resultNode
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @see AbstractResultTeansfer#getCode(com.fasterxml.jackson.databind.JsonNode)
     * @since 2.9.0
     */
    @Override
    protected int getCode(JsonNode resultNode) {
        return resultNode.get("code").intValue();
    }

    /**
     * 获取数据节点
     *
     * @param resultNode
     * @param clazz
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @see AbstractResultTeansfer#getData(com.fasterxml.jackson.databind.JsonNode,
     * java.lang.Class)
     * @since 2.9.0
     */
    @Override
    protected <T> JsonNode getData(JsonNode resultNode, Class<T> clazz) {
        return resultNode.get("result");
    }

}
