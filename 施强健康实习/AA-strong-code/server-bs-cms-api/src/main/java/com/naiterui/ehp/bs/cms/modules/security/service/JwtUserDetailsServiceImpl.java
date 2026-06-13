package com.naiterui.ehp.bs.cms.modules.security.service;

import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.security.exception.AuthenticationException;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Role;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.lang.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JwtUserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private IUserService userService;

    @Override
    @Cacheable(value = CacheConstants.USER, key = "#username")
    @Transactional(readOnly = true, rollbackFor = Exception.class)
    public UserDetails loadUserByUsername(@NonNull String username) {
        User user;
        try {
            user = userService.loadUserByUsername(username);
        } catch (BusinessException e) {
            throw new AuthenticationException(e.getMessage(), e);
        }
        List<Role> roles = user.getRoles();
        return JwtUser.builder()
                      .id(user.getId())
                      .username(user.getUsername())
                      .name(user.getName())
                      .erpId(user.getErpId())
                      .password(user.getPassword())
                      .avatar("")
                      .email(user.getEmail())
                      .mobile(user.getMobile())
                      .deptName(user.getDeptName())
                      .roles(roles.stream().map(Role::getRoleName).collect(Collectors.toList()))
                      .roleIdList(user.getRoleIdList())
                      .permissions(user.getPermissions())
                      .authorities(roles.stream()
                                        .map(r -> new SimpleGrantedAuthority(r.getRoleName()))
                                        .collect(Collectors.toSet()))
                      .enabled(user.getStatus() != 0)
                      .lastPasswordResetDate(user.getLastPasswordResetDate())
                      .build();
    }
}
