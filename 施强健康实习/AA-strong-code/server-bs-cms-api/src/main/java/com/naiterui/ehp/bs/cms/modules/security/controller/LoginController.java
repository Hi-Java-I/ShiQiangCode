package com.naiterui.ehp.bs.cms.modules.security.controller;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.uaa.dto.response.login.InternalLoginResponse;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.security.LoginCacheManager;
import com.naiterui.ehp.bs.cms.modules.security.exception.AuthenticationException;
import com.naiterui.ehp.bs.cms.modules.security.feign.UaaFeignPlusClient;
import com.naiterui.ehp.bs.cms.modules.security.security.*;
import com.naiterui.ehp.bs.cms.modules.security.utils.JwtTokenUtil;
import com.naiterui.ehp.bs.cms.modules.security.utils.RsaUtil;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.security.utils.VerifyCodeUtils;
import com.naiterui.ehp.bs.cms.modules.sys.service.code.MobileCodeCacheManager;
import com.naiterui.ehp.bs.cms.modules.sys.utils.SmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
public class LoginController {

    @Value("${jwt.header}")
    private String tokenHeader;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UaaFeignPlusClient uaaFeignPlusClient;

    @Resource
    private LoginCacheManager loginCacheManager;

    @Resource
    private MobileCodeCacheManager mobileCodeCacheManager;

    @Resource
    private SmsUtil smsUtil;

    @Value("${cms.double.inspection:true}")
    private Boolean doubleInspection;

    /**
     * 登录授权
     */
    @PostMapping(value = "${jwt.route.authentication.path}")
    public ResponseEntity login(@Validated @RequestBody AuthorizationUser authorizationUser) throws BusinessException {
        JwtUser jwtUser = this.authenticate(authorizationUser);
        // 生成令牌
        String token = jwtTokenUtil.generateToken(jwtUser);

        InternalLoginResponse internal = uaaFeignPlusClient.internal(jwtUser.getId());

        AuthenticationInfo authenticationInfo = new AuthenticationInfo(tokenHeader, token, jwtUser, Optional.ofNullable(internal).map(InternalLoginResponse::getToken).orElse(CharSequenceUtil.EMPTY));

        if (doubleInspection) {

            if (StrUtil.isEmpty(jwtUser.getMobile())) {
                throw new BusinessException("用户手机号为空，请联系管理员添加");
            }

            if (!mobileCodeCacheManager.getVerify(jwtUser.getId())) {

                loginCacheManager.setCaptcha(jwtUser.getId(), authenticationInfo);

                return ResponseEntity.ok(new AuthenticationInfoVO(jwtUser.getId(), jwtUser.getMobile()));
            }
        }
        // 返回 token
        return ResponseEntity.ok(authenticationInfo);
    }

    @GetMapping(value = "/sendValidateMobile")
    public ResponseEntity sendValidateMail(@RequestParam(value = "userId", required = false) Long userId, @RequestParam(value = "mobile", required = true) String mobile) throws BusinessException {

        userId = userId == null ? UserUtils.getUser().getId() : userId;

        if (StrUtil.isEmpty(mobileCodeCacheManager.getCaptcha(userId))) {

            String code = mobileCodeCacheManager.getRandomCode();

            smsUtil.sendMobileSms(mobile, code);

            mobileCodeCacheManager.setCaptcha(userId, code);

        } else {

            smsUtil.sendMobileSms(mobile, mobileCodeCacheManager.getCaptcha(userId));
        }
        return ResponseEntity.ok();
    }

    @GetMapping(value = "/validateMobileCode")
    public ResponseEntity validateMobileCode(@RequestParam(value = "userId", required = true) Long userId, @RequestParam(value = "code", required = true) String code) throws BusinessException {

        if (Boolean.FALSE.equals(mobileCodeCacheManager.verify(userId, code))) {

            throw new BusinessException(8000012, "验证码校验错误");

        } else {

            AuthenticationInfo authenticationInfo = (AuthenticationInfo) loginCacheManager.getCaptcha(userId);

            if (authenticationInfo != null) {

                mobileCodeCacheManager.setVerify(userId);

                return ResponseEntity.ok(authenticationInfo);
            } else {

                throw new AuthenticationException("登录信息已过期，请重新登录");
            }
        }
    }

    /**
     * 获取验证码
     */
    @GetMapping(value = "/verification/code")
    public ResponseEntity getCode() throws IOException {
        //生成随机字串
        String verifyCode = VerifyCodeUtils.generateVerifyCode(4);

        String uuid = UUID.randomUUID().toString();
        String key = CacheConstants.VERIFY_CODE + uuid;
        RedisUtil.valueOps().setString(key, verifyCode);
        RedisUtil.keyOps().expire(key, 2 * 60);
        // 生成图片
        int w = 111, h = 36;
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        VerifyCodeUtils.outputImage(w, h, stream, verifyCode);
        try {
            return ResponseEntity.ok(new ImgResult(new String(Base64.encodeBase64(stream.toByteArray())), uuid));
        } catch (Exception e) {
            log.error("生成验证码失败");
            return null;
        } finally {
            stream.close();
        }
    }

    private JwtUser authenticate(AuthorizationUser authorizationUser) {

        // 查询验证码
        String key = CacheConstants.VERIFY_CODE + authorizationUser.getUuid();
        String code = RedisUtil.valueOps().getString(key);
        // 清除验证码
        RedisUtil.keyOps().delete(key);
        if (StringUtils.isBlank(code)) {
            throw new AuthenticationException("验证码已过期");
        }
        if (!authorizationUser.getCode().equalsIgnoreCase(code)) {
            throw new AuthenticationException("验证码错误");
        }

        String username = authorizationUser.getUsername();
        String password = authorizationUser.getPassword();
        // 账户密码错误
        String loginErrorRedisKey = CacheConstants.USER_LOGIN_ERROR + username;
        Long llen = RedisUtil.keyOps().incr(loginErrorRedisKey);
        // 判断是否大于5次
        if (llen >= 5) {
            log.error("{} 次登录失败，账户被禁用30分钟", username);
            throw new DisabledException("账户被禁用!");
        }
        RedisUtil.keyOps().expire(loginErrorRedisKey, 30 * 60);
        try {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(username, RsaUtil.decryptData(password));
            log.debug("用户登录 username:{} password:{}", username, RsaUtil.decryptData(password));
            Authentication authenticate = this.authenticationManager.authenticate(token);
            RedisUtil.keyOps().delete(loginErrorRedisKey);
            return (JwtUser) authenticate.getPrincipal();
        } catch (DisabledException e) {
            throw new DisabledException("User is disabled!", e);
        } catch (BadCredentialsException e) {
            log.error("{} 账户连续{}次登录失败", username, llen);
            //您输入的用户名或者密码不正确，为保证账户安全，连续5次输入错误，系统将锁定您的账户30分钟
            throw new AuthenticationException("您输入的用户名或者密码不正确，为保证账户安全，连续5次输入错误，系统将锁定您的账户30分钟", e);
        }
    }
}
