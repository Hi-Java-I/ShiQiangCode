package com.naiterui.ehp.bs.doctor.utils;

import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.encypt.RSAUtil;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;

public class ChackPasswordUtils {

    /**
     * 密码规则校验
     *
     * @param password pw
     *
     * @return true-success
     */
    public static boolean validatePassword(String password) {
//        String regex = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\u4e00-\u9fa5]{0,}$).{9,}$";
        String regex = "^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9]).{6,}";
        return password.matches(regex);
    }

    public static String validPwd(String phoneNum, String password) throws BusinessException {

        // 1.密码非空判断
        if (StringUtils.isEmpty(password)) {
            //            LOGGER.error("密码空，phoneNum=" + phoneNum + ",password=" + password);
            throw new BusinessException(ExceptionCodes.REGIST_PWD_NULL);
        }

        // 2.密码解密
        String pwd = "";
        try {
            password = password.replaceAll(" ", "+");
            pwd = RSAUtil.decryptByPrivateKey(password);
        } catch (Exception e) {
            e.printStackTrace();
            //            LOGGER.error("密码解密异常，phoneNum=" + phoneNum);
            throw new BusinessException(ExceptionCodes.FAILED);
        }

        // 3.解密后密码是否为空
        if (pwd == null || "".equals(pwd)) {
            throw new BusinessException(ExceptionCodes.REGIST_PWD_NULL);
        }

        pwd = pwd.trim();
        if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_PASSWORD, pwd)) {
            throw new BusinessException(ExceptionCodes.REGIST_PWD_ERROR);
        }
        return pwd;
    }
}
