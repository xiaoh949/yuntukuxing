package cn.cloudtuku.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // All routes require login except public endpoints
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/v1/**")
                .excludePathPatterns(
                        "/v1/auth/**",
                        "/v1/auth-status",
                        "/v1/destinations/**",
                        "/v1/itineraries/public",
                        "/v1/itineraries/*",
                        "/v1/itineraries/*/status",
                        "/v1/itineraries/*/html",
                        "/v1/itineraries/*/pdf",
                        "/v1/itineraries/*/favorite/status",
                        "/v1/maps/**",
                        "/v1/weather/**",
                        "/v1/images/**"
                );
    }
}
