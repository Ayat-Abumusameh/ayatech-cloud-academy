package com.ayatech.academy.config;

import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.repository.UserPreferenceRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Web settings to register request interceptors and load user preferences on every page
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final RequestLoggingInterceptor loggingInterceptor;
    private final UserPreferenceRepository preferenceRepository;

    // Constructor injection for logging interceptor and MongoDB preferences repository
    public WebMvcConfig(RequestLoggingInterceptor loggingInterceptor, UserPreferenceRepository preferenceRepository) {
        this.loggingInterceptor = loggingInterceptor;
        this.preferenceRepository = preferenceRepository;
    }

    // Register two interceptors: one for logging requests, and one for loading user theme/settings
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. Log every request URL and time
        registry.addInterceptor(loggingInterceptor).addPathPatterns("/**");

        // 2. Load user preferences (like Dark Mode) from MongoDB and send them to every HTML page
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {
                if (modelAndView != null && !modelAndView.getViewName().startsWith("redirect:")) {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                        UserPreference pref = preferenceRepository.findByUserEmail(auth.getName())
                                .orElse(new UserPreference(auth.getName()));
                        modelAndView.addObject("userPref", pref);
                        modelAndView.addObject("currentUserEmail", auth.getName());
                    }
                }
            }
        }).excludePathPatterns("/css/**", "/js/**");
    }
}
