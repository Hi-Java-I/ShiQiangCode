package com.naiterui.ehp.bs.cms.common.json;


import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.utils.FileUrlUtil;
import com.naiterui.ehp.bs.cms.common.utils.SpringContextHolder;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;

public class UrlNewFieldDeserialize extends StdDeserializer<Object> implements ContextualDeserializer {

    private UrlNew url;

    private JavaType javaType;

    private UrlNewFieldDeserialize(UrlNew url, JavaType javaType) {
        this();
        this.url = url;
        this.javaType = javaType;
    }

    public UrlNewFieldDeserialize() {
        super(Object.class);
    }

    @Override
    public Object deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        Object obj = jp.getCodec().readValue(jp, javaType);
        if (obj instanceof String) {
            return this.getPath((String) obj);
        } else if (obj instanceof List) {
            List<String> uriList = (List) obj;
            List<String> url = Lists.newArrayList();
            for (String o : uriList) {
                url.add(this.getPath(o));
            }
            return url;
        }
        return obj;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) throws JsonMappingException {
        UrlNew url = property.getAnnotation(UrlNew.class);
        if (url != null) {
            return new UrlNewFieldDeserialize(url, property.getType());
        }
        return null;
    }

    private FileUrlUtil fileUrlUtil = SpringContextHolder.getBean(FileUrlUtil.class);

    private String getPath(String url) {
        String imgHost;
        if ("config".equals(this.url.type())){
            imgHost  =  fileUrlUtil.getHost(this.url.config());
        }else {
            imgHost = DictUtil.getNameByTypeAndCode(this.url.config(), this.url.code());
        }
        if (!imgHost.endsWith("/")) {
            imgHost += "/";
        }
        return url.replaceAll(imgHost, "/");
    }

}
