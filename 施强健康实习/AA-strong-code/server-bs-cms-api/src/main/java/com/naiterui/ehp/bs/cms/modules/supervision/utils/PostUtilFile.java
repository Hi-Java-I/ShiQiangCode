package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 *
 </dependency>
 <dependency>
 <groupId>org.apache.httpcomponents</groupId>
 <artifactId>httpclient</artifactId>
 <version>4.4.1</version>
 </dependency>
 <dependency>
 <groupId>org.apache.httpcomponents</groupId>
 <artifactId>httpmime</artifactId>
 <version>4.4.1</version>
 </dependency>
 <dependency>
 <groupId>org.apache.httpcomponents</groupId>
 <artifactId>httpcore</artifactId>
 <version>4.4.1</version>
 </dependency>

 */
public class PostUtilFile {

/*
 *
  *
  *
  *
  文件上传返回
{
    "success": true,
    "record": {
        "fileId": "5eb2816b0342f6c100e18523",
        "fileName": "2.PDF",
        "contentType": "application/pdf",
        "owner": "ngaridev",
        "catalog": "other-doc",
        "manageUnit": "eh",
        "mode": 0,
        "fileSize": 44365,
        "uploadTime": "2020-05-06 17:20:42",
        "path": "/eh/ngaridev/20200506/1587715289686.PDF",
        "lastModify": "2020-05-06 17:20:42",
        "properties": {
            "token": "1588760443:ngaridev:OLtemDIkjbUkYu0bmNjij01J6MA="
        },
        "contentLength": 44365
    }
}

1588761154:ngaridev:KqSQe28gq3IXRZHzicRxIS3mDKs=
  * */
    public static void main(String[] args) {
        FileAuth fileAuth = new FileAuth("ngaridev","rBR7D3up3Z0haALvaHY7");
        Map<String, Object> res = uploadFileByHTTP(fileAuth,"D:/2.PDF");
        System.out.println(res);
        //从res拿到fileId
        String token=fileAuth.createToken("5eb2816b0342f6c100e18523",3600L);
        //生成浏览token
        System.out.println(token);
        //浏览地址拼接
        //https://yypt.zjsfat.ngarihealth.com/ehealth-fileserver-ZJS-BQ-FAT/auth/view/5eb2816b0342f6c100e18523?token=1588761154:ngaridev:KqSQe28gq3IXRZHzicRxIS3mDKs=

    }
//    {
//        OrganProtocolReq req = new OrganProtocolReq();
//        req.setOrganID("749FC81F-5E63-20190516A0927");
//        req.setUnitID("010F87BF-2D0E-43EB-99B3-86A2F2F107D8");
//        req.setOrganName("测试机构-101503");
//        req.setAction("创建");
//        req.setFileId("5eb2816b0342f6c100e18523");
//        req.setProtocolType("1");
//        req.setStatus("1");
//        req.setUpdateTime(new Date());
//        req.setReleaseDate(new Date());
//        HisResponseTO res = service.pushUserAgreement(req);
//    }


    public static Map<String,Object> uploadFileByHTTP(FileAuth fileAuth, String filePath){

        //生成上传token,指定上传空间，默认有效期为1h
        String uptk = fileAuth.createUploadToken("other-doc");
        System.out.printf("上传token:%s%n", uptk);

        File postFile=new File(filePath);
        String filename=postFile.getName();
        long length=postFile.length();
        String lengths = Long.toString(length);
        Map<String,String>postParam=new HashMap<String,String>();
        postParam.put("chunk_offset","0");
        postParam.put("chunk_size",lengths);
        String postUrl="https://yypt.zjsfat.ngarihealth.com/ehealth-fileserver-ZJS-BQ-FAT/auth/upload/";
        Map<String,Object> resultMap = new HashMap<String,Object>();
        CloseableHttpClient httpClient = HttpClients.createDefault();
        try{
            //把一个普通参数和文件上传给下面这个地址    是一个servlet
            HttpPost httpPost = new HttpPost(postUrl);
            httpPost.addHeader("X-Authorization", uptk);
            //把文件转换成流对象FileBody
            FileBody fundFileBin = new FileBody(postFile);
            //设置传输参数
            MultipartEntityBuilder multipartEntity = MultipartEntityBuilder.create();
            multipartEntity.addPart("chunk", fundFileBin);//相当于<input type="file" name="media"/>
            //设计文件以外的参数
            Set<String> keySet = postParam.keySet();
            HttpEntity reqEntity =  multipartEntity.build();
            httpPost.setEntity(reqEntity);
            //发起请求   并返回请求的响应
            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                resultMap.put("statusCode", response.getStatusLine().getStatusCode());
                //获取响应对象
                HttpEntity resEntity = response.getEntity();
                if (resEntity != null) {
                    //打印响应内容
                    resultMap.put("data", EntityUtils.toString(resEntity, Charset.forName("UTF-8")));
                }
                //销毁
                EntityUtils.consume(resEntity);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                response.close();
            }
        } catch (ClientProtocolException e1) {
            e1.printStackTrace();
        } catch (IOException e1) {
            e1.printStackTrace();
        } finally{
            try {
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return resultMap;
    }

}
