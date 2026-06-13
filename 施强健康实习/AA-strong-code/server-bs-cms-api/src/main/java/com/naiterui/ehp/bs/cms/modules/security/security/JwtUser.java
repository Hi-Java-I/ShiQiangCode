package com.naiterui.ehp.bs.cms.modules.security.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Builder
public class JwtUser implements UserDetails {

    private static final long serialVersionUID = -2826784849287340587L;

    @JsonIgnore
    private final Long id;

    private final String username;

    private final String name;
    private final String erpId;

    @JsonIgnore
    private final String password;

    private final String avatar;

    private final String email;

    private final String mobile;

    private final String deptName;
    @JsonIgnore
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean enabled;
    @JsonIgnore
    private final Date lastPasswordResetDate;
    private List<String> roles;
    /**
     * 角色ID列表
     */
    private List<Long> roleIdList;
    private Set<String> permissions;

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

}
