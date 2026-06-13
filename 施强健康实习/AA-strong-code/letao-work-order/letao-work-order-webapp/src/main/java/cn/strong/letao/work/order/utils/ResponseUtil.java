package cn.strong.letao.work.order.utils;

import cn.strong.common.base.Result;
import cn.strong.common.exception.SystemErrorException;
import com.alibaba.fastjson.JSON;

import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * servlet 响应工具类
 */
public class ResponseUtil {
    private ResponseUtil() {}

    public static void response(ServletResponse response, Result result) {
        try {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setCharacterEncoding("utf-8");
            httpResponse.setHeader("Cache-Control", "no-cache");
            httpResponse.setContentType("text/json; charset=utf-8");
            PrintWriter out = httpResponse.getWriter();
            out.print(JSON.toJSONString(result));
            out.flush();
        } catch (IOException var4) {
            throw new SystemErrorException();
        }
    }
}
