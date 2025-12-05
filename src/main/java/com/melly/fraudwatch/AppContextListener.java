package com.melly.fraudwatch;

import com.melly.fraudwatch.persistence.Bootstrap;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        System.out.println("FraudWatch starting...");
        Bootstrap.seed();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // no-op
    }
}
