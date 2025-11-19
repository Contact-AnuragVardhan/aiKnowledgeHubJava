package com.org;

import com.org.servlet.AppServlet;
import com.org.servlet.IngestServlet;
import com.org.servlet.QueryServlet;
import jakarta.servlet.MultipartConfigElement;
import org.apache.catalina.startup.Tomcat;
import java.io.File;

import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.catalina.core.StandardContext;

public class Main {
    //working code
    /*public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);

        var ctx = tomcat.addContext("", null);

        Tomcat.addServlet(ctx, "appServlet", new AppServlet());
        ctx.addServletMappingDecoded("/app", "appServlet");

        var ingest = Tomcat.addServlet(ctx, "ingestServlet", new IngestServlet());
        ctx.addServletMappingDecoded("/api/ingest", "ingestServlet");
        ingest.setMultipartConfigElement(new MultipartConfigElement((String) null));

        Tomcat.addServlet(ctx, "queryServlet", new QueryServlet());
        ctx.addServletMappingDecoded("/api/query", "queryServlet");

        tomcat.start();
        tomcat.getConnector();
        tomcat.getServer().await();
    }*/

    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.setBaseDir("tomcat.8080");

        StandardContext ctx =
                (StandardContext) tomcat.addContext("", new File(".").getAbsolutePath());

        File classesDir = new File("target/classes");
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(
                new DirResourceSet(resources, "/WEB-INF/classes",
                        classesDir.getAbsolutePath(), "/")
        );
        ctx.setResources(resources);
        ctx.setAddWebinfClassesResources(true);

        //disable default web.xml
        ctx.setDefaultWebXml("org/apache/catalina/startup/NO_DEFAULT_XML");
        //enables annotation scanning
        ctx.addLifecycleListener(new org.apache.catalina.startup.ContextConfig());

        tomcat.getConnector();

        tomcat.start();
        System.out.println("Server started on http://localhost:8080");
        tomcat.getServer().await();
    }
}