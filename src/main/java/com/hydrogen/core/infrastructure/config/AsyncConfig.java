package com.hydrogen.core.infrastructure.config;

import com.hydrogen.core.infrastructure.context.ClientRequestContext;
import com.hydrogen.core.infrastructure.context.ClientRequestContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@EnableAsync
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AsyncConfig.class);

    @Value("${spring.application.name:application}")
    private String applicationName;

    @Bean(name = "applicationTaskExecutor")
    public ThreadPoolTaskExecutor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix(applicationName + "-async-");
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(200);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.setTaskDecorator(contextCopyingTaskDecorator());
        executor.initialize();
        return executor;
    }

    @Bean
    public TaskDecorator contextCopyingTaskDecorator() {
        return task -> {
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();
            Optional<ClientRequestContext> requestContext = ClientRequestContextHolder.get();
            return () -> {
                Map<String, String> previousMdcContext = MDC.getCopyOfContextMap();
                Optional<ClientRequestContext> previousRequestContext = ClientRequestContextHolder.get();
                try {
                    setMdcContext(mdcContext);
                    requestContext.ifPresent(ClientRequestContextHolder::set);
                    task.run();
                } finally {
                    ClientRequestContextHolder.clear();
                    previousRequestContext.ifPresent(ClientRequestContextHolder::set);
                    setMdcContext(previousMdcContext);
                }
            };
        };
    }

    @Override
    public Executor getAsyncExecutor() {
        return applicationTaskExecutor();
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (exception, method, parameters) ->
                log.error("异步任务执行失败，方法：{}", method.toGenericString(), exception);
    }

    private void setMdcContext(Map<String, String> context) {
        MDC.clear();
        if (context != null) {
            MDC.setContextMap(context);
        }
    }
}
