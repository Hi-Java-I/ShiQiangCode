package com.naiterui.ehp.bs.cms.common.json;

import java.io.IOException;
import java.util.List;

import com.naiterui.ehp.bs.cms.common.utils.FileUrlUtil;
import com.naiterui.ehp.bs.cms.common.utils.SpringContextHolder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;

public class UrlNewFieldSerializer extends StdSerializer<Object> implements ContextualSerializer {
    private static final long serialVersionUID = 95121672334433624L;
    private UrlNew url;

    private UrlNewFieldSerializer(UrlNew url) {
        this();
        this.url = url;
    }

    @SuppressWarnings("WeakerAccess")
    public UrlNewFieldSerializer() {
        super(Object.class);
    }

    @Override
    public JsonSerializer<Object> createContextual(SerializerProvider prov, BeanProperty property) {
        UrlNew url = property.getAnnotation(UrlNew.class);
        if (url != null) {
            return new UrlNewFieldSerializer(url);
        }
        return null;
    }

    @Override
    public void serialize(Object obj, JsonGenerator gen, SerializerProvider provider) throws IOException {
        if (obj instanceof String) {
            String value = (String) obj;
            if (value.startsWith("http")) {
                gen.writeString(value);
                return;
            }
            gen.writeString(this.getUrl(value));
        } else if (obj instanceof List) {
            List<Object> url = Lists.newArrayList();
            List<Object> uriList = (List) obj;
            for (Object uri : uriList) {
                if (uri instanceof String) {
                    url.add(this.getUrl((String) uri));
                } else {
                    url.add(uri);
                }
            }
            gen.writeObject(url);
        }
    }

    private FileUrlUtil fileUrlUtil = SpringContextHolder.getBean(FileUrlUtil.class);

    private String getUrl(String uri) {
        String imgHost;
        if ("config".equals(this.url.type())){
            imgHost  =  fileUrlUtil.getHost(this.url.config());
        }else {
            imgHost = DictUtil.getNameByTypeAndCode(this.url.config(), this.url.code());
        }
        String host = StringUtils.isNotEmpty(this.url.host()) ? this.url.host() : imgHost;
        return UriComponentsBuilder.fromUriString(host + "/" + uri).toUriString();
    }
}
