package com.naiterui.ehp.bs.cms.modules.security.config;

import com.naiterui.ehp.bs.cms.common.utils.JsonMapper;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.security.feign.UaaFeignPlusClient;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtAuthenticationEntryPoint;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtAuthorizationTokenFilter;
import com.naiterui.ehp.bs.cms.modules.security.utils.JwtTokenUtil;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * 自定义基于JWT的安全过滤器
     */
    @Autowired
    private JwtAuthorizationTokenFilter authenticationTokenFilter;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UaaFeignPlusClient uaaFeignPlusClient;

    @Value("${jwt.header}")
    private String tokenHeader;

    @Value("${jwt.route.authentication.path}")
    private String authenticationPath;

    @Value("${uc.token.header:Token}")
    private String ucTokenHeader;

    @Value("${cms.mq.path}")
    private String cmsMqPath;


    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(this.userDetailsService).passwordEncoder(UserUtils.PASSWORD_ENCODER);
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {

        httpSecurity.cors().and()
                    // we don't need CSRF because our token is invulnerable
                    .csrf().disable()

                    .exceptionHandling().authenticationEntryPoint(this.unauthorizedHandler).and()

                    // don't create session
                    .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()

                    .authorizeRequests()
                    .antMatchers(HttpMethod.POST, authenticationPath).anonymous()
                    .antMatchers(HttpMethod.POST, cmsMqPath).permitAll()
                    .antMatchers(HttpMethod.GET, "/verification/code").anonymous()

                    // swagger start
                    .antMatchers("/swagger-ui.html").anonymous()
                    .antMatchers("/swagger-resources/**").anonymous()
                    .antMatchers("/webjars/**").anonymous()
                    .antMatchers("/*/api-docs").anonymous()
                    // swagger end

                    .antMatchers("/**/favicon.ico", "/echo.jsp").anonymous()

                    .and().logout()
                    .logoutUrl("/logout")
                    .logoutSuccessHandler((request, response, authentication) -> {
                        try {
                            uaaFeignPlusClient.logout(request.getHeader("env"),request.getHeader(this.ucTokenHeader));
                        }catch (Exception e){
                            log.error("退出登录token注销失败:{}",request.getHeader(this.ucTokenHeader));
                        }
                        JsonMapper.toJson(response, ResponseEntity.ok());
                    })

                    // 防止iframe 造成跨域
                    .and()
                    .headers()
                    .frameOptions().sameOrigin()
                    .cacheControl();


        httpSecurity
                .addFilterBefore(this.authenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);

    }

    @Override
    public void configure(WebSecurity web) {
        //web.ignoring().antMatchers(HttpMethod.POST, this.authenticationPath);
    }


}
