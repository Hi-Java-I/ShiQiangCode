package com.drstrong.health.order.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.conn.util.InetAddressUtils;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class IPUtil {

    private static Pattern pattern = Pattern.compile("([1-9]|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3}");
    private static Pattern IPV4_PATTERN = Pattern.compile("^(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3}$");

    /**
     * 获取点分IP地址
     * IPManager.isDottedIp()<BR>
     * <P>Author : wugaoping </P>
     * <P>Date : 2013-4-7 </P>
     * @param ipString IP地址字符串
     * @return 返回IP地址字符串
     */
    private static String isDottedIp(String ipString) {
        if (ipString != null) {
            Matcher matcher = pattern.matcher(ipString);
            if (matcher.matches()) {
                return matcher.group();
            }
        }

        return null;
    }

    /**
     * 是否是ipv4
     * @param ip
     * @return
     */
    private static boolean isIpv4(String ip) {
        return IPV4_PATTERN.matcher(ip).matches();
    }

    /**
     * 获取IP地址
     * IPManager.getIp()<BR>
     * <P>Author : wugaoping </P>
     * <P>Date : 2013-4-7 </P>
     * @param request http请求头
     * @return 提取IP地址信息
     */
    public static String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if ((ip == null) || (ip.length() == 0) || ("unknown".equalsIgnoreCase(ip))) {
            ip = isDottedIp(request.getHeader("Proxy-Client-IP"));
            if (ip != null) {
                return ip;
            }
        } else {
            if (ip.indexOf(",") != -1) {
                String[] s = ip.split(",");
                for (String value : s) {
                    if (value != null && !"".equals(value) && !"unknown".equals(value)) {
                        ip = isDottedIp(value.trim());
                        if (ip != null) {
                            return ip;
                        }
                    }
                }
            } else if (ip.indexOf(";") != -1) {
                String[] s = ip.split(";");
                for (String value : s) {
                    if (value != null && !"".equals(value) && !"unknown".equals(value)) {
                        ip = isDottedIp(value.trim());
                        if (ip != null) {
                            return ip;
                        }
                    }
                }
            } else {
                if ("unknown".equals(ip)) {
                    ip = isDottedIp(ip.trim());
                    if (ip != null) {
                        return ip;
                    }
                }
            }
        }

        if ((ip == null) || (ip.length() == 0) || ("unknown".equalsIgnoreCase(ip))) {
            ip = isDottedIp(request.getHeader("WL-Proxy-Client-IP"));
            if (ip != null) {
                return ip;
            }
        }

        if ((ip != null) && (ip.indexOf(' ') != -1)) {
            ip = isDottedIp(ip.substring(0, ip.indexOf(' ')));
            if (ip != null) {
                return ip;
            }
        }

        if (ip == null) {
            if ((request.getHeader("x-forwarded-for") != null) || (request.getHeader("Proxy-Client-IP") != null)
                    || (request.getHeader("WL-Proxy-Client-IP") != null)) {
                Enumeration headers = request.getHeaderNames();
                while (headers.hasMoreElements()) {
                    String headerName = headers.nextElement().toString();
                    log.debug(headerName + " --> " + request.getHeader(headerName));
                }

                log.debug("request.getRemoteAddr:{}", request.getRemoteAddr());
            }

            ip = request.getRemoteAddr();
        }

        return ip;
    }

    /**
     * 获取真实IP
     * IPUtil.getRealIP()
     * @Author Gaoll
     * @Date 2016年8月24日
     * @since HZD-1.0.0
     * @return
     */
    public static String getRealIP() {

        String ipaddress = "";
        try {
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            // 遍历所用的网络接口
            while (en.hasMoreElements()) {
                NetworkInterface nif = en.nextElement();// 得到每一个网络接口绑定的所有ip
                Enumeration<InetAddress> inet = nif.getInetAddresses();
                // 遍历每一个接口绑定的所有ip
                while (inet.hasMoreElements()) {
                    InetAddress ip = inet.nextElement();
                    if (!ip.isLoopbackAddress() && InetAddressUtils.isIPv4Address(ip.getHostAddress()) && ip.isSiteLocalAddress()) {
                        return ip.getHostAddress();
                    }
                }

            }
        } catch (SocketException e) {
            log.error(e.getMessage(), e);
        }
        return ipaddress;

    }


    private static boolean isInner(long userIp, long begin, long end) {
        return userIp >= begin && userIp <= end;
    }

    /**
     * Long转ipv4
     * @param longIP
     * @return
     */
    public static String longToIpv4(long longIP) {
        StringBuilder sb = new StringBuilder();
        sb.append(longIP >>> 24);
        sb.append(".");
        sb.append((longIP & 16777215L) >>> 16);
        sb.append(".");
        sb.append((longIP & 65535L) >>> 8);
        sb.append(".");
        sb.append(longIP & 255L);
        return sb.toString();
    }

    /**
     * ipv4转Long
     * @param strIP
     * @return
     */
    public static long ipv4ToLong(String strIP) {
        if (isIpv4(strIP)) {
            long[] ip = new long[4];
            int position1 = strIP.indexOf(".");
            int position2 = strIP.indexOf(".", position1 + 1);
            int position3 = strIP.indexOf(".", position2 + 1);
            ip[0] = Long.parseLong(strIP.substring(0, position1));
            ip[1] = Long.parseLong(strIP.substring(position1 + 1, position2));
            ip[2] = Long.parseLong(strIP.substring(position2 + 1, position3));
            ip[3] = Long.parseLong(strIP.substring(position3 + 1));
            return (ip[0] << 24) + (ip[1] << 16) + (ip[2] << 8) + ip[3];
        } else {
            return 0L;
        }
    }
}