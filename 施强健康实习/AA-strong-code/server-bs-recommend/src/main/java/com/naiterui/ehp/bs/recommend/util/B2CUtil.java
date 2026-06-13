package com.naiterui.ehp.bs.recommend.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.vo.bs.CmsB2cOrderDetailDataVO;

/**
 * B2C订单相关工具类
 *
 * @version 2015年11月19日 下午4:17:17 by Gaoll
 * @description <详细描述>
 * @see <接口/父类>
 */
public class B2CUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(B2CUtil.class);

    /**
     * 根据B2C请求token，获取附带加密信息请求参数
     *
     * @param requestUrl
     * @param paramMap
     * @param key
     *
     * @return
     *
     * @throws Exception
     * @history 2015年11月19日 下午7:43:15 by Gaoll
     */
    public static HttpVO postSignedB2cUrl(String requestUrl, Map<String, String> paramMap, String key) throws Exception {

        HttpVO resultVO;
        if (null != paramMap && !paramMap.isEmpty() && StringUtils.isNotEmpty(key)) {
            // 随机字符串
            String noncestr = RandomStringUtils.randomAlphabetic(16);
            // 时间戳 秒值
            String timestamp = (new Date()).getTime() / 1000 + "";

            paramMap.put("noncestr", noncestr);
            paramMap.put("timestamp", timestamp);

            // 参数ascii排序
            List<String> keyList = new ArrayList<>(paramMap.keySet());
            String[] keyArr = new String[keyList.size()];
            keyArr = keyList.toArray(keyArr);
            Arrays.sort(keyArr);
            // 排序后拼接
            StringBuilder unSignStr = new StringBuilder();
            for (String tempKey : keyArr) {
                unSignStr.append(tempKey).append("=").append(paramMap.get(tempKey)).append("&");
            }
            unSignStr.append("key=").append(key);
            // 生成签名字符串
            String sign = MD5.md5(unSignStr.toString()).toUpperCase();
            paramMap.put("sign", sign);

            resultVO = HttpClientUtil.doMapParamPost(requestUrl, paramMap);
        } else {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        return resultVO;
    }

    /**
     * 使用默认签名key，调用B2c订单接口
     *
     * @param b2cUrl
     * @param params
     *
     * @return
     *
     * @throws Exception
     * @history 2015年11月19日 下午5:37:57 by Gaoll
     */

    public static HttpVO postSignedB2cUrl(String b2cUrl, Map<String, String> params) throws Exception {
        String defaultKey = ConfigUtil.getString("b2cDefaultKey");
        if (StringUtils.isEmpty(defaultKey)) {
            defaultKey = "TU3jmqcEHoJTnhdWUcEKaw58fW7NLWf8";
        }
        return postSignedB2cUrl(b2cUrl, params, defaultKey);
    }

    /**
     * 是否数字
     *
     * @param source
     *
     * @return
     *
     * @history 2015年11月20日 上午10:49:00 by Gaoll
     */
    public static boolean isNum(String source) {
        Pattern pattern = Pattern.compile("[0-9]*");
        return pattern.matcher(source).matches();
    }

    /**
     * 根据订单ID调用B2C接口获取订单详情
     * SettleServiceImpl.getB2cOrderDetail()
     *
     * @param orderIds B2C订单ID集(逗号间隔)
     *
     * @return
     *
     * @Author fangguanhong
     * @Date 2015-12-5
     * @since 1.5.0
     */

    public static CmsB2cOrderDetailDataVO getB2cOrderDetail(String orderIds) {
        CmsB2cOrderDetailDataVO vo = null;
        try {
            orderIds = orderIds.replace(",", "_");
            // 访问B2C接口参数列表
            Map<String, String> params = new HashMap<>();
            params.put("timestamp", new Date().getTime() + "");
            params.put("noncestr", "123456");
            params.put("page_size", "500");
            params.put("ids", orderIds);
            String b2cOrderURL = ConfigUtil.getString("b2cOrderURL") + "search";

            // b2c接口
            LOGGER.info("调用B2C接口获取订单详情数据参数地址：{} 参数为：{}", b2cOrderURL, params);
            HttpVO httpVo = B2CUtil.postSignedB2cUrl(b2cOrderURL, params);
            if (httpVo == null) {
                LOGGER.error("调用B2C接口获取订单详情接口错误 请求地址：{} 参数为：{}", b2cOrderURL, params);
            } else {
                LOGGER.info("调用B2C接口获取订单详情数据参数地址,返回结果：{}", httpVo.getData());
                // 格式化接口返回数据
                vo = JacksonMapper.toObj(httpVo.getData(), CmsB2cOrderDetailDataVO.class);
            }
        } catch (Exception e) {
            LOGGER.error("调用B2C接口获取订单详错误orderIds：{} message:{}", orderIds, e.getMessage(), e);
        }
        return vo;
    }
}
