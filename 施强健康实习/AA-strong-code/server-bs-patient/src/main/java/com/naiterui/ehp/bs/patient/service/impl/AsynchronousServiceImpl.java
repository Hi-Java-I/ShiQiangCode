package com.naiterui.ehp.bs.patient.service.impl;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.patient.dao.IDrConsultReportDao;
import com.naiterui.ehp.bs.patient.dao.IDrConsultReportFileDao;
import com.naiterui.ehp.bs.patient.dao.mongo.CouponLogDao;
import com.naiterui.ehp.bs.patient.service.IAsynchronousService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

/**
 * <异步业务逻辑实现>
 *
 * @version 2015年7月15日 下午6:08:13 by Amber
 */
@Service
public class AsynchronousServiceImpl implements IAsynchronousService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AsynchronousServiceImpl.class);
    private static final String SYN_B2C_REGISTER_URL = ConfigKeyUtil.getString(PatientConstant.SYN_B2C_REGISTER_URL);
    private static final String B2C_COUPON_RECIVE_URL = ConfigKeyUtil.getString(PatientConstant.B2C_COUPON_RECIVE_URL);
    private static final String PC_IM_UPLOAD_FILE_URL = ConfigKeyUtil.getString(PatientConstant.PC_IM_UPLOAD_FILE_URL);
    private static final String PC_IM_SEND_MSG_URL = ConfigKeyUtil.getString(PatientConstant.PC_IM_SEND_MSG_URL);

    @Autowired
    private TaskExecutor taskExecutor;
    @Autowired
    private CouponLogDao couponLogDao;
    @Autowired
    private IDrConsultReportDao consultReportDao;
    @Autowired
    private IDrConsultReportFileDao consultReportFileDao;

    @Override
    public void sendMessageToPatient(String type, String openId) {
        try {
            Long convertDate = DateUtil.convertDate(new Date()).getTime() / DateUtil.MILLISECOND_UNIT;
            String key = MD5.md5("coupon" + convertDate);
            String url = ConfigKeyUtil.getString(ConfigKeyUtil.SEND_COUPON_MESSAGE_URL);
            Map<String, String> params = new HashMap<>();
            params.put("type", type);
            params.put("key", key);
            params.put("openid", openId);
            // 发送通知
            LOGGER.info("{}--{}", convertDate, JacksonMapper.toJson(params));
            String result = RpcHttpUtils.syncCallPost(url, JacksonMapper.toJson(params)).getData();
            ;
            LOGGER.info("send message result {}", result);
        } catch (Exception e) {
            LOGGER.error("send message error ", e);
        }
    }

    public static Map<String, String> convertBean(Object bean) throws IntrospectionException, IllegalAccessException, InvocationTargetException {
        Class type = bean.getClass();
        Map<String, String> returnMap = new HashMap<>();
        BeanInfo beanInfo = Introspector.getBeanInfo(type);
        PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
        for (PropertyDescriptor descriptor : propertyDescriptors) {
            String propertyName = descriptor.getName();
            if (!propertyName.equals("class")) {
                Method readMethod = descriptor.getReadMethod();
                Object result = readMethod.invoke(bean, new Object[0]);
                if (result != null) {
                    returnMap.put(propertyName, String.valueOf(result));
                } else {
                    returnMap.put(propertyName, "");
                }
            }
        }
        return returnMap;
    }

}
