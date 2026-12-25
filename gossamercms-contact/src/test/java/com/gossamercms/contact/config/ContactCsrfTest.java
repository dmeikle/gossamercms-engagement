package com.gossamercms.contact.config;

import com.gossamercms.contact.adapters.inbound.ContactFormsController;
import com.gossamercms.contact.handlers.ContactFormFieldsHandler;
import com.gossamercms.contact.handlers.ContactFormsHandler;
import com.gossamercms.security.config.SecurityAutoConfig;
import com.gossamercms.security.csrf.CsrfProtectionRule;
import com.gossamercms.security.csrf.LoginCsrfProperties;
import com.gossamercms.security.filters.JwtAuthenticationFilter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.method.annotation.CsrfTokenArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class ContactCsrfTest {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withUserConfiguration(TestConfig.class);

    @Test
    void defaultsToDisabledAndStillIssuesTokens() {
        runner.run(context -> {
            MockMvc mvc = mvc(context.getBean("springSecurityFilterChain", Filter.class));
            mvc.perform(submission()).andExpect(status().isOk());
            mvc.perform(get("/contact-forms/csrf"))
                    .andExpect(status().isOk())
                    .andExpect(cookie().exists("XSRF-TOKEN"))
                    .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                    .andExpect(jsonPath("$.token").isNotEmpty());
        });
    }

    @Test
    void explicitFalseAcceptsMissingAndInvalidTokens() {
        runner.withPropertyValues("security.csrf.engagement=false").run(context -> {
            MockMvc mvc = mvc(context.getBean("springSecurityFilterChain", Filter.class));
            mvc.perform(submission()).andExpect(status().isOk());
            mvc.perform(submission().cookie(new Cookie("XSRF-TOKEN", "expected"))
                    .header("X-XSRF-TOKEN", "wrong")).andExpect(status().isOk());
        });
    }

    @Test
    void enabledRequiresTheCookieAndMatchingHeader() {
        runner.withPropertyValues("security.csrf.engagement=true").run(context -> {
            MockMvc mvc = mvc(context.getBean("springSecurityFilterChain", Filter.class));
            mvc.perform(submission()).andExpect(status().isForbidden());
            var response = mvc.perform(get("/contact-forms/csrf"))
                    .andExpect(status().isOk()).andReturn().getResponse();
            Cookie token = response.getCookie("XSRF-TOKEN");
            assertThat(token).isNotNull();
            var issued = new ObjectMapper().readValue(response.getContentAsString(),
                    ContactFormsController.CsrfTokenResponse.class);
            assertThat(issued.headerName()).isEqualTo("X-XSRF-TOKEN");
            assertThat(issued.token()).isEqualTo(token.getValue());
            mvc.perform(submission().cookie(token)).andExpect(status().isForbidden());
            mvc.perform(submission().header("X-XSRF-TOKEN", token.getValue()))
                    .andExpect(status().isForbidden());
            mvc.perform(submission().cookie(token).header("X-XSRF-TOKEN", "wrong"))
                    .andExpect(status().isForbidden());
            mvc.perform(submission().cookie(token).header(issued.headerName(), issued.token()))
                    .andExpect(status().isOk());
            mvc.perform(post("/auth/login").servletPath("/auth/login")).andExpect(status().isOk());
            mvc.perform(post("/unrelated").servletPath("/unrelated")).andExpect(status().isOk());
        });
    }

    @Test
    void loginAndAdditionalModuleRulesRemainIndependent() {
        runner.withPropertyValues("security.csrf.login.enabled=true")
                .withBean("anotherModule", CsrfProtectionRule.class,
                        () -> (method, path) -> "POST".equals(method) && "/unrelated".equals(path))
                .run(context -> {
                    MockMvc mvc = mvc(context.getBean("springSecurityFilterChain", Filter.class));
                    mvc.perform(submission()).andExpect(status().isOk());
                    mvc.perform(post("/auth/login").servletPath("/auth/login"))
                            .andExpect(status().isForbidden());
                    mvc.perform(post("/unrelated").servletPath("/unrelated"))
                            .andExpect(status().isForbidden());
                    mvc.perform(get("/contact-forms/csrf")).andExpect(status().isOk());
                });
    }

    @Test
    void invalidBooleanFailsConfiguration() {
        runner.withPropertyValues("security.csrf.engagement=invalid")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void ruleMatchesOnlySubmissionPostsAndIgnoresContextPath() {
        CsrfProtectionRule rule = new ContactAutoConfig().contactSubmissionCsrfProtectionRule(true);
        assertThat(rule.requiresProtection("POST", "/contact-submissions/example")).isTrue();
        assertThat(rule.requiresProtection("POST", "/contact-submissions/example/")).isTrue();
        assertThat(rule.requiresProtection("GET", "/contact-submissions/example")).isFalse();
        assertThat(rule.requiresProtection("POST", "/contact-submissions/example/restore")).isFalse();
        assertThat(rule.requiresProtection("POST", "/admin/contact-submissions/example")).isFalse();
    }

    private static MockHttpServletRequestBuilder submission() {
        return post("/site/contact-submissions/example")
                .contextPath("/site").servletPath("/contact-submissions/example");
    }

    private static MockMvc mvc(Filter securityFilter) {
        return standaloneSetup(new SubmissionEndpoints(),
                new ContactFormsController(mock(ContactFormsHandler.class), mock(ContactFormFieldsHandler.class)))
                .setCustomArgumentResolvers(new CsrfTokenArgumentResolver())
                .addFilters(securityFilter).build();
    }

    @RestController
    static class SubmissionEndpoints {
        @PostMapping({"/contact-submissions/{form}", "/auth/login", "/unrelated"})
        public String submit() {
            return "accepted";
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebSecurity
    static class TestConfig {
        @Bean
        CsrfProtectionRule contactRule(@Value("${security.csrf.engagement:false}") boolean enabled) {
            return new ContactAutoConfig().contactSubmissionCsrfProtectionRule(enabled);
        }

        @Bean
        CsrfProtectionRule loginRule(@Value("${security.csrf.login.enabled:false}") boolean enabled) {
            LoginCsrfProperties properties = new LoginCsrfProperties();
            properties.setEnabled(enabled);
            return new SecurityAutoConfig().loginCsrfProtectionRule(properties);
        }

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                ObjectProvider<CsrfProtectionRule> rules) throws Exception {
            JwtAuthenticationFilter jwtFilter = mock(JwtAuthenticationFilter.class);
            doAnswer(invocation -> {
                invocation.getArgument(2, FilterChain.class).doFilter(
                        invocation.getArgument(0, ServletRequest.class),
                        invocation.getArgument(1, ServletResponse.class));
                return null;
            }).when(jwtFilter).doFilter(any(), any(), any());
            return new SecurityAutoConfig().securityFilterChain(http, jwtFilter, rules);
        }
    }
}
