package com.drstrong.health.order.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.ware.enums.QyWeixinUserEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class QiWeiMessageUtil {
    /**
     * 企微最大能接收2048个字节，大约1024个汉字
     */
    private static final Integer MAX_MESSAGE_LENGTH = 1000;

    private static final String BASE_MESSAGE = "【{}】";

    /**
     * 供应商系统取消订单
     */
    public static final String SUPPLIER_CANCEL_ORDER = "供应商取消了订单,请及时关注,订单编号为:{}";

    /**
     * 订单推送三方失败
     */
    public static final String ORDER_PUSH_FAILED = "订单推送供应商失败,请及时关注,订单编号:{}";

    public static final String CREATE_ORDER_FAILED = "订单创建失败,请及时关注,用户ID为:{},购物车ID信息:{}";

    public static final String ORDER_PAY_CALL_BACK_PRICE_ERROR = "订单支付回调价格异常,请及时关注,虚拟父订单编号:{}";

    public static final String QUERY_RECOMMEND_FAILED = "查询患者治疗方案失败,请及时关注,用户ID为:{},购物车ID信息:{}";

    public static final String COMPUTE_RECOMMEND_FAILED = "计算购物车价格失败,请及时关注,用户ID为:{},购物车ID信息:{}";

    public static final String ADD_CART_FAILED = "处方加入购物车失败,请及时关注,处方ID为:{},处方类型为:{}";

    /**
     * 中宝对接运营后台回调接口，订单 or 物流信息是否发生变化
     */
    public static final String CALLBACK_ORDER_NOT_MATCHING = "中宝回调订单状态不符，当前订单编号为：{}，订单子状态为：{}";

    public static final String CALLBACK_LOGISTICS_NOT_MATCHING = "原物流信息不匹配->{}";

    public static final String ORDER_STATUS_EXCEPTION = "订单状态异常,请及时检查,涉及到的订单编号为:{}";

    /**
     * 默认的告警机器人，从配置文件中获取
     */
    private String defaultOrderRobot;

    /**
     * 当前环境，从配置文件中获取
     */
    private String env;

    /**
     * 推荐使用下面的方法
     *
     * @author liuqiuyi
     * @date 2023/11/16 9:42
     */
    @Deprecated
    public static void send(List<String> listUser, String content, String url) throws JSONException {
        RestTemplate restTemplate = new RestTemplate();
        //"https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=e5fa1698-9775-49d3-8a9b-87cef4d9bc11";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject sendObj = new JSONObject();
        sendObj.put("msgtype", "text");
        JSONObject textObj = new JSONObject();
        textObj.put("content", content);
        textObj.put("mentioned_mobile_list", listUser);
        sendObj.put("text", textObj);
        HttpEntity<String> entity = new HttpEntity<>(sendObj.toString(), headers);
        ResponseEntity<JSONObject> body = restTemplate.postForEntity(url, entity, JSONObject.class);
        log.info("推送企微机器人的结果为:{}", JSONUtil.toJsonStr(body));
    }

    /**
     * 推荐使用这个方法
     *
     * @param listUser 可以看com.drstrong.health.order.constants.enums.QyWeixinUserEnum
     * @param content  消息内容
     * @author liuqiuyi
     * @date 2023/11/16 9:42
     */
    public void sendQwMessage(List<String> listUser, String content, String... params) {
        if (CollectionUtil.isEmpty(listUser)) {
            listUser = Lists.newArrayList(QyWeixinUserEnum.ALL.getCode());
        }
        if (StrUtil.isBlank(content)) {
            log.warn("发送企微告警消息内容为空，不处理");
            return;
        }
        content = StrUtil.format(BASE_MESSAGE + content, Lists.asList(env, params).toArray());
        if (content.length() > MAX_MESSAGE_LENGTH) {
            content = StrUtil.sub(content, 0, MAX_MESSAGE_LENGTH);
        }
        send(listUser, content, defaultOrderRobot);
    }

    /**
     * 设置参数默认值
     *
     * @author liuqiuyi
     * @date 2023/11/16 9:41
     */
    @PostConstruct
    public void buildParamDefaultValue() {
        if (StrUtil.isBlank(defaultOrderRobot)) {
            defaultOrderRobot = SpringUtil.getBean(OrderConfig.class).getOrderRobot();
        }
        if (StrUtil.isBlank(env)) {
            env = StrUtil.blankToDefault(SpringUtil.getProperty("spring.profiles.active"), "未知环境");
        }
    }
}
