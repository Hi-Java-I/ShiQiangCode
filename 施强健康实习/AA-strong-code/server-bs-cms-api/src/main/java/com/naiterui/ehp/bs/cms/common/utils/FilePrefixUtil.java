package com.naiterui.ehp.bs.cms.common.utils;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author JiaoYuSheng
 * @date 2022-03-14 14:27
 * @program server-bs-cms-api
 */
@Component
public class FilePrefixUtil {

    private List<String>  getUrl(String host,List<String> imgs){
        List<String> s = new ArrayList<>();
        for (String i : imgs) {
            s.add( UriComponentsBuilder.fromUriString(host + "/" + i).toUriString());
        }
        return s;
    }

    public static List<String> processImages(List<String> images,String imgHost,String tempUploadPath){
        if (images ==null){
            return  images;
        }
        List<String> replaceImages = images.stream().map(s -> s.replace(imgHost, tempUploadPath)).collect(Collectors.toList());
        return  replaceImages;
    }

    public static List<String> processImagesQiniu(List<String> images,String imgHost,String tempUploadPath,String qiniuDomain)throws BusinessException {
        // 根据 url host 判断 文件来源（服务器/七牛云）
        List<String> replaceImages = new ArrayList<>();
        for (String url : images){
            // 如果文件来源为七牛云，则不做处理
            if (url.contains(qiniuDomain)){
                replaceImages.add(url);
            }else {
                url = url.replace(imgHost,tempUploadPath);
                replaceImages.add(url);
            }
        }
        return  replaceImages;
    }

}
