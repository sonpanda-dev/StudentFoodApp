package com.pandafood.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.ApiResponse;
import com.pandafood.common.AppConstants;
import com.pandafood.common.ErrorCode;
import com.pandafood.common.UserStatus;
import com.pandafood.entity.User;
import com.pandafood.repository.UserRepository;
import com.pandafood.service.AuthRedisService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthRedisService authRedisService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String jwt = getJwtFromRequest(request);

        if (StringUtils.hasText(jwt)) {
            try {
                if (jwtService.validateToken(jwt)) {
                    Claims claims = jwtService.getClaimsFromToken(jwt);
                    String userId = claims.getSubject();
                    String jti = claims.getId();
                    long issuedAt = claims.getIssuedAt() != null ? claims.getIssuedAt().getTime() : 0;

                    // 1. Kiểm tra Blacklist trên Redis
                    if (authRedisService.isAccessTokenBlacklisted(jti)) {
                        writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, ErrorCode.TOKEN_REVOKED);
                        return;
                    }

                    // 2. Kiểm tra mốc thu hồi user-revoked-before
                    Long revokedBefore = authRedisService.getUserRevokedBefore(userId);
                    if (revokedBefore != null && issuedAt < revokedBefore) {
                        writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, ErrorCode.TOKEN_REVOKED);
                        return;
                    }

                    // 3. Nạp thông tin người dùng & kiểm tra trạng thái BANNED
                    User user = userRepository.findById(userId).orElse(null);
                    if (user != null) {
                        if (user.getStatus() == UserStatus.BANNED) {
                            writeErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, ErrorCode.ACCOUNT_BANNED);
                            return;
                        }

                        CustomUserDetails userDetails = CustomUserDetails.create(
                                user.getUserId(),
                                user.getUsername(),
                                user.getEmail(),
                                user.getPasswordHash() != null ? user.getPasswordHash() : "",
                                "ROLE_" + user.getRole().name(),
                                user.getStatus() == UserStatus.ACTIVE
                        );

                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception ex) {
                log.error("Could not set user authentication in security context: {}", ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AppConstants.AUTH_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(AppConstants.TOKEN_PREFIX)) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private void writeErrorResponse(HttpServletResponse response, int status, ErrorCode errorCode) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ApiResponse<Object> apiResponse = ApiResponse.error(errorCode.name(), errorCode.getMessage());
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}
