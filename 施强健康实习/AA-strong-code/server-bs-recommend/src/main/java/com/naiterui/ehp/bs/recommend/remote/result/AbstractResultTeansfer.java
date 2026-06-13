/**
 *
 */
package com.naiterui.ehp.bs.recommend.remote.result;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;

/**
 * HTTP结果转换
 * @author guoyongxiang
 * @since 2.9.0
 */
public abstract class AbstractResultTeansfer {

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractResultTeansfer.class);

    /**
     * HttpVO转bean,支持状态码与数据节点均在最外层的结构
     */

    @Deprecated
    public <T> T transferHttpVO2Bean(String url, Object params, HttpVO resultVO, Class<T> clazz) throws BusinessException {

        JsonNode dataNode = this.verifyCode(url, params, resultVO, clazz);
        T t = null;
        if (dataNode != null) {
            try {
                t = JacksonMapper.toObj(dataNode, clazz);
            } catch (IOException e) {
                LOGGER.error("json解析异常url:{}, paramsMap:{}, data:{}", url, params, dataNode, e);
                throw new BusinessException(ExceptionCodes.JSON_NODE_ERROR, e);
            }
        }
        return t;
    }

    /**
     * AbstractResultTeansfer.transferHttpVO2List()
     * @Author guoyongxiang
     * @Date 2017年9月20日
     * @since 2.11.0
     * @param url
     * @param params
     * @param resultVO
     * @param clazz
     * @return
     * @throws BusinessException
     */

    public <T> List<T> transferHttpVO2List(String url, Object params, HttpVO resultVO, Class<T> clazz) throws BusinessException {

        JsonNode dataNode = this.verifyCode(url, params, resultVO, null);
        List<T> t = null;
        if (dataNode != null) {
            try {
                t = JacksonMapper.toList(dataNode.toString(), clazz);
            } catch (IOException e) {
                LOGGER.error("json解析异常url:{}, paramsMap:{}, data:{}", url, params, dataNode, e);
                throw new BusinessException(ExceptionCodes.JSON_NODE_ERROR, e);
            }
        }
        return t;
    }

    /**
     * 返回结果转List
     * AbstractResultTeansfer.transferHttpVO2List()
     * @Date 2017年9月20日
     * @since 2.9.2
     * @param url
     * @param params
     * @param resultVO
     * @param successCode
     * @param dataNodeName
     * @param clazz
     * @return
     * @throws BusinessException
     */

    public <T> List<T> transferHttpVO2List(String url, Object params, HttpVO resultVO, int successCode, String dataNodeName, Class<T> clazz)
            throws BusinessException {

        if (resultVO == null || resultVO.getStatus() != HttpStatus.SC_OK) {
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        String resultStr = resultVO.getData();
        JsonNode resultNode;
        try {
            resultNode = JacksonMapper.toNode(resultStr);
        } catch (IOException e) {
            LOGGER.error("json解析异常url:{}, paramsMap:{}, data:{}", url, params, resultStr, e);
            throw new BusinessException(ExceptionCodes.JSON_NODE_ERROR, e);
        }

        int code = resultNode.get("code").intValue();
        if (code != successCode) {
            LOGGER.warn("业务请求失败url:{}, params:{}, code:{}, resultStr:{}", url, params, code, resultStr);
            throw new BusinessException(code);
        }

        JsonNode dataNode = resultNode.get(dataNodeName);
        List<T> resultList = null;
        if (dataNode != null) {

            try {
                resultList = JacksonMapper.toList(dataNode.toString(), clazz);
            } catch (IOException e) {
                LOGGER.error("json解析异常url:{}, paramsMap:{}, data:{}", url, params, dataNode, e);
                throw new BusinessException(ExceptionCodes.JSON_NODE_ERROR, e);
            }
        }
        return resultList;
    }

    /**
     * 返回结果转map
     * AbstractResultTeansfer.transferHttpVO2Map()
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param url
     * @param params
     * @param resultVO
     * @param clazzK
     * @param clazzV
     * @return
     * @throws BusinessException
     */

    public <K, V> Map<K, V> transferHttpVO2Map(String url, Object params, HttpVO resultVO, Class<K> clazzK, Class<V> clazzV)
            throws BusinessException {

        JsonNode dataNode = this.verifyCode(url, params, resultVO, clazzK);
        Map<K, V> resultMap = null;
        if (dataNode != null) {

            try {
                resultMap = JacksonMapper.toMap(dataNode.toString(), clazzK, clazzV);
            } catch (IOException e) {
                LOGGER.error("json解析异常url:{}, paramsMap:{}, data:{}", url, params, dataNode, e);
                throw new BusinessException(ExceptionCodes.JSON_NODE_ERROR, e);
            }
        }
        return resultMap;
    }

    /**
     * AbstractResultTeansfer.verifyCode()
     * @param <T>
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param url
     * @param params
     * @param resultVO
     * @param clazz
     * @return
     * @throws BusinessException
     */
    private <T> JsonNode verifyCode(String url, Object params, HttpVO resultVO, Class<T> clazz) throws BusinessException {
        if (resultVO == null || resultVO.getStatus() != HttpStatus.SC_OK) {
            throw new BusinessException(ExceptionCodes.HTTP_ERR);
        }
        String resultStr = resultVO.getData();
        JsonNode resultNode;
        try {
            resultNode = JacksonMapper.toNode(resultStr);
        } catch (IOException e) {
            LOGGER.error("json解析异常url:{}, paramsMap:{}, data:{}", url, params, resultStr, e);
            throw new BusinessException(ExceptionCodes.JSON_NODE_ERROR, e);
        }

        int code = this.getCode(resultNode);
        if (code != this.getSuccessCode()) {
            LOGGER.warn("业务请求失败url:{}, params:{}, code:{}, resultStr:{}", url, params, code, resultStr);
            throw new BusinessException(code);
        }
        return this.getData(resultNode, clazz);
    }

    /**
     * 获取成功返回码
     * HttpResultTemplete.getSuccessCode()
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @return
     */
    protected abstract int getSuccessCode();

    /**
     * 获取结果错误码-大白错误码映射
     * HttpResultTemplete.getErrorCodeMapping()
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param errorCode
     * @return
     */
    protected abstract int getErrorCodeMapping(int errorCode);

    /**
     * 获取业务code
     * HttpResultTemplete.getCode()
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param resultNode
     * @return
     */
    protected abstract int getCode(JsonNode resultNode);

    /**
     * 获取数据节点
     * HttpResultTemplete.getData()
     * @Author guoyongxiang
     * @Date 2017年8月16日
     * @since 2.9.0
     * @param resultNode
     * @param clazz
     * @return
     */
    protected abstract <T> JsonNode getData(JsonNode resultNode, Class<T> clazz);

}
