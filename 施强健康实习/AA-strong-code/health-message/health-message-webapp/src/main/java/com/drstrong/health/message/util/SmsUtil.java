package com.drstrong.health.message.util;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.common.vo.sms.MessageResponseVO;
import com.drstrong.health.common.vo.sms.SendInfoParamVO;
import com.drstrong.health.message.model.sms.request.SendSmsRequest;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.remote.SmsRemotePlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.security.MessageDigest;
import java.util.Random;

/**
 * 短信工具类
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/28
 */
@Slf4j
@Component
public class SmsUtil {
    private SmsUtil() {

    }

    @Autowired
    private SmsProperties smsProperties;

    @Resource
    private SmsRemotePlus smsRemotePlus;

    /**
     * 单条短信发送
     */
    public void sendSms(String phone, String templateId, Object[] datas) {
        if (!MobileUtil.isMobileNum(phone)) {
            log.warn("[发送短信]--非法的手机号电话号码:{} 模板ID:{} 参数：{}", phone, templateId, datas);
            return;
        }
        try {
            SendInfoParamVO vo = new SendInfoParamVO();
            vo.setAppId(smsProperties.getAppId());
            vo.setPhone(phone);
            vo.setTemplateId(Integer.valueOf(templateId));
            if (datas != null) {
                vo.setDatas((String[]) datas);
            }
            log.info("调用发送短信接口1： params: {}", JSONObject.toJSONString(vo));
            MessageResponseVO responseVO = smsRemotePlus.sendSms(vo);
            log.info("[发送短信]1--发送短信出参：{}", responseVO);
        } catch (Exception e) {
            log.error("[发送短信]--发送短信失败,电话号码:{} 模板ID:{} 参数：{}", phone, templateId, datas, e);
        }

    }

    public MessageResponseVO sendSms(SendSmsRequest request) {
        if (!MobileUtil.isMobileNum(request.getPhone())) {
            log.warn("[发送短信]--参数：{}", JSONObject.toJSONString(request));
            throw new BusinessException("手机号格式错误");
        }
        // 对data数据进行特殊字符校验和处理
        if (ArrayUtil.isNotEmpty(request.getDatas())) {
            String[] requestDatas = request.getDatas();
            for (int i = 0; i < requestDatas.length; i++) {
                if (ObjectUtil.isNotNull(requestDatas[i])) {
                    requestDatas[i] = sanitizeName(requestDatas[i]);
                }
            }
        }

        SendInfoParamVO vo = new SendInfoParamVO();
        vo.setAppId(smsProperties.getAppId());
        vo.setPhone(request.getPhone());
        vo.setTemplateId(request.getTemplateId());
        if (request.getDatas() != null) {
            vo.setDatas(request.getDatas());
        }
        vo.setExtend(request.getExtend());
        log.info("调用发送短信接口2： params: {}", JSONObject.toJSONString(vo));
        MessageResponseVO responseVO = smsRemotePlus.sendSms(vo);
        log.info("[发送短信]2--发送短信出参：{}", responseVO);
        return responseVO;
    }


    public String generateSmsCode() {
        return generateCode(smsProperties.getLength(), smsProperties.getBaseCode());
    }

    public String generateCode(int length, String code) {
        Random random = new Random(System.currentTimeMillis());
        StringBuilder randomCode = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int start = random.nextInt(code.length());
            String strRand = code.substring(start, start + 1);
            randomCode.append(strRand);
        }
        return randomCode.toString();
    }

    public String getShortLink(String longUrl) {
        log.info("长链接：{}", longUrl);
        //将产生4组6位字符串
        String[] aResult = shortUrl(longUrl);
        Random random = new Random();
        //产成4以内随机数
        int j = random.nextInt(4);
        //随机取一个作为短链
        log.info("短链接：{}", aResult[j]);
        return aResult[j];
    }

    public String[] shortUrl(String url) {
        // 要使用生成 URL 的字符
        String[] chars = new String[]{"a", "b", "c", "d", "e", "f", "g", "h",
                "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t",
                "u", "v", "w", "x", "y", "z", "0", "1", "2", "3", "4", "5",
                "6", "7", "8", "9", "A", "B", "C", "D", "E", "F", "G", "H",
                "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
                "U", "V", "W", "X", "Y", "Z"
        };
        // 对传入网址进行 MD5 加密
        String hex = this.md5ByHex(url);
        // 默认产生4组6位字符串
        String[] resUrl = new String[4];
        for (int i = 0; i < 4; i++) {

            // 把加密字符按照 8 位一组 16 进制与 0x3FFFFFFF 进行位与运算
            String sTempSubString = hex.substring(i * 8, i * 8 + 8);

            // 这里需要使用 long 型来转换，因为 Inteper .parseInt() 只能处理 31 位 , 首位为符号位 , 如果不用long ，则会越界
            long lHexLong = 0x3FFFFFFF & Long.parseLong(sTempSubString, 16);
            StringBuilder outChars = new StringBuilder();
            for (int j = 0; j < 6; j++) {
                // 把得到的值与 0x0000003D 进行位与运算，取得字符数组 chars 索引
                long index = 0x0000003D & lHexLong;
                // 把取得的字符相加
                outChars.append(chars[(int) index]);
                // 每次循环按位右移 5 位
                lHexLong = lHexLong >> 5;
            }
            // 把字符串存入对应索引的输出数组
            resUrl[i] = outChars.toString();
        }
        return resUrl;
    }

    public String md5ByHex(String src) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] b = src.getBytes();
            md.reset();
            md.update(b);
            byte[] hash = md.digest();
            StringBuilder hs = new StringBuilder();
            String stmp = "";
            for (byte value : hash) {
                stmp = Integer.toHexString(value & 0xFF);
                if (stmp.length() == 1) {
                    hs.append("0").append(stmp);
                } else {
                    hs.append(stmp);
                }
            }
            return hs.toString().toUpperCase();
        } catch (Exception e) {
            return "";
        }
    }

    public String sanitizeName(String name) {
        log.info("名字校验：{}", name);
        if (name == null || name.isEmpty()) {
            return name;
        }

        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (c != '.' && c != '。' && c != '/' && c != '\'' &&
                    c != '<' && c != '>' && c != '{' && c != '}') {
                sb.append(c);
            }
        }
        log.info("最终名字：{}", name);
        return sb.toString();
    }
}