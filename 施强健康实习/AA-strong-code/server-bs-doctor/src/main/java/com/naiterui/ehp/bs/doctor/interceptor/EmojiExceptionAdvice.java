package com.naiterui.ehp.bs.doctor.interceptor;

import java.sql.SQLException;

import org.hibernate.exception.GenericJDBCException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.ThrowsAdvice;
import org.springframework.orm.hibernate5.HibernateJdbcException;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;


/**
 * 对service层的异常中因字符保存出错的异常进行转换
 *
 * @author chenlin
 * @since 1.5.0
 */
public class EmojiExceptionAdvice implements ThrowsAdvice {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmojiExceptionAdvice.class);

    /**
     * 将异常异常类型进行转换(emoji的符合进行转换)s
     * EmojiExceptionAdvice.afterThrowing()
     *
     * @param e
     *
     * @throws Throwable
     * @Author chenlin
     * @Date 2015年12月14日
     * @since 1.0.0
     */
    public void afterThrowing(Exception e) throws Throwable {
        if (e instanceof HibernateJdbcException) {
            HibernateJdbcException jdbcEx = (HibernateJdbcException) e;
            SQLException sqlEx = jdbcEx.getSQLException();
            int code = sqlEx.getErrorCode();
            if (code == 1366 || code == 1267) {// 字符集错误
                LOGGER.error("HibernateJdbcException--1366" + e.getMessage());
                throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
            }
        } else if (e instanceof GenericJDBCException) {
            GenericJDBCException jdbcEx = (GenericJDBCException) e;
            SQLException sqlEx = jdbcEx.getSQLException();
            int code = sqlEx.getErrorCode();
            if (code == 1366 || code == 1267) {// 字符集错误
                LOGGER.error("GenericJDBCException--1267" + e.getMessage());
                throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
            }

        }
        throw e;
    }
}
