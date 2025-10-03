package com.org;

import com.org.servlet.AppServlet;
import org.apache.catalina.startup.Tomcat;
import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);

        // Location of webapp (just an empty dir if no JSP)
        //String webAppDir = new File("src/main/webapp/").getAbsolutePath();
        //var ctx = tomcat.addWebapp("", webAppDir);
        var ctx = tomcat.addContext("", null);

        Tomcat.addServlet(ctx, "appServlet", new AppServlet());
        ctx.addServletMappingDecoded("/app", "appServlet");

        // Register Servlet
        /*ctx.addServletContainerInitializer((c, ctx1) -> {
            var servlet = ctx1.addServlet("appServlet", new AppServlet());
            servlet.addMapping("/app");
        }, null);*/

        tomcat.start();
        tomcat.getConnector();
        tomcat.getServer().await();
    }
}