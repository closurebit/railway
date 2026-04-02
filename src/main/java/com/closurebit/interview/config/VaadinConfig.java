package com.closurebit.interview.config;

import org.springframework.context.annotation.Configuration;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;

@Push
@Configuration
public class VaadinConfig implements AppShellConfigurator {
    
}
