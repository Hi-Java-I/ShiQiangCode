package com.naiterui.ehp.bs.cms.modules.security.security;

import java.io.IOException;
import java.io.Serializable;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.google.common.base.Charsets;
import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

    private static final long serialVersionUID = -8970718410437077606L;


    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(Charsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_UTF8_VALUE);
        ResponseEntity<Void> responseEntity = ResponseEntity.error(HttpServletResponse.SC_UNAUTHORIZED, "权限不足！");
        response.getWriter().print(JsonMapper.toJson(responseEntity));
    }

}
