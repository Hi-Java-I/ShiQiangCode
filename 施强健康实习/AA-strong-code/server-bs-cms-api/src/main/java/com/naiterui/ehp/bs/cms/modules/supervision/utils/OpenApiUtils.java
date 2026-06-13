package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Iterator;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/6/18
 * @Description:
 */
public class OpenApiUtils {
    public OpenApiUtils() {
    }

    public static Response post(Request request) throws Exception {
        return convert(doPost(request));
    }

    private static HttpResponse doPost(Request request) throws Exception {
        HttpClient httpClient = wrapClient(request.getApiUrl());
        HttpPost httpPost = new HttpPost(request.getApiUrl());
        Iterator var3 = request.getHeaders().entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<String, String> e = (Map.Entry)var3.next();
            httpPost.addHeader((String)e.getKey(), (String)e.getValue());
        }

        if (request.getBodys() != null || StringUtils.isNotEmpty(request.getStringBody())) {
            if (StringUtils.isNotEmpty(request.getStringBody())) {
                httpPost.setEntity(new StringEntity(request.getStringBody(), ContentType.APPLICATION_JSON));
            } else {
                httpPost.setEntity(new StringEntity(JSONUtils.toString(request.getBodys()), ContentType.APPLICATION_JSON));
            }
        }

        return httpClient.execute(httpPost);
    }

    private static HttpClient wrapClient(String host) {
        HttpClient httpClient = new DefaultHttpClient();
        if (host.startsWith("https://")) {
            sslClient(httpClient);
        }

        return httpClient;
    }

    private static void sslClient(HttpClient httpClient) {
        try {
            SSLContext ctx = SSLContext.getInstance("TLS");
            X509TrustManager tm = new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }

                public void checkClientTrusted(X509Certificate[] xcs, String str) {
                }

                public void checkServerTrusted(X509Certificate[] xcs, String str) {
                }
            };
            ctx.init((KeyManager[])null, new TrustManager[]{tm}, (SecureRandom)null);
            SSLSocketFactory ssf = new SSLSocketFactory(ctx);
            ssf.setHostnameVerifier(SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);
            ClientConnectionManager ccm = httpClient.getConnectionManager();
            SchemeRegistry registry = ccm.getSchemeRegistry();
            registry.register(new Scheme("https", 443, ssf));
        } catch (KeyManagementException var6) {
            throw new RuntimeException(var6);
        } catch (NoSuchAlgorithmException var7) {
            throw new RuntimeException(var7);
        }
    }

    private static Response convert(HttpResponse response) throws IOException {
        Response res = new Response();
        if (null != response) {
            res.setStatusCode(response.getStatusLine().getStatusCode());
            Header[] var2 = response.getAllHeaders();
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                Header header = var2[var4];
                res.setHeader(header.getName(), MessageDigestUtil.iso88591ToUtf8(header.getValue()));
            }

            res.setContentType(res.getHeader("Content-Type"));
            res.setRequestId(res.getHeader("X-Ca-Request-Id"));
            res.setBody(EntityUtils.toString(response.getEntity()));
            res.setJsonResponseBean((JSONResponseBean)JSONUtils.parse(res.getBody(), JSONResponseBean.class));
            res.setCaErrorMsg(res.getHeader("X-Ca-Error-Message"));
        } else {
            res.setStatusCode(500);
            res.setErrorMessage("No Response");
        }

        return res;
    }
}