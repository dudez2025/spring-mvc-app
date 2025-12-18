package ru.netology;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;
import javax.servlet.ServletContext;

public class Main {
    public static void main(String[] args) throws LifecycleException {
        // Создаем embedded Tomcat
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(9999);
        
        // Создаем контекст
        Context context = tomcat.addContext("", null);
        
        // Создаем Spring context
        AnnotationConfigWebApplicationContext appContext = new AnnotationConfigWebApplicationContext();
        appContext.register(ru.netology.config.WebConfig.class);
        
        // Создаем DispatcherServlet и регистрируем его в Tomcat
        DispatcherServlet dispatcherServlet = new DispatcherServlet(appContext);
        Wrapper servlet = Tomcat.addServlet(context, "dispatcherServlet", dispatcherServlet);
        servlet.setLoadOnStartup(1);
        servlet.addMapping("/");
        
        // Запускаем Tomcat
        tomcat.start();
        System.out.println("Spring MVC application started on port 9999");
        System.out.println("API available at: http://localhost:9999/api/posts");
        
        // Ждем пока сервер работает
        tomcat.getServer().await();
    }
}