
package com.hairstylist.salonbooking.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.hairstylist.salonbooking.interceptor.LoginInterceptor;
import com.hairstylist.salonbooking.interceptor.AdminInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final AdminInterceptor adminInterceptor;
    
    private final CsrfInterceptor csrfInterceptor;

    public WebConfig(
            LoginInterceptor loginInterceptor,
            AdminInterceptor adminInterceptor,
            CsrfInterceptor csrfInterceptor) {

        this.loginInterceptor = loginInterceptor;
        this.adminInterceptor = adminInterceptor;
        this.csrfInterceptor = csrfInterceptor;
    }
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

    	registry.addInterceptor(csrfInterceptor)
        .addPathPatterns("/**");
    	
    	registry.addInterceptor(csrfInterceptor)
        .addPathPatterns("/**")
        .excludePathPatterns(
                "/css/**",
                "/js/**",
                "/images/**",
                "/webjars/**",
                "/favicon.ico"
        );
        // Customer login protection
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns(
                        "/booking",
                        "/booking/**",
                        "/appointments",
                        "/appointments/**",
                        "/my-appointments",
                        "/profile",
                        "/profile/**",
                        "/reviews/**",
                        "/notifications",
                        "/notifications/**"
                );

        // Admin role protection
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/admin",
                        "/admin/**"
                );
    }
    
   
}
