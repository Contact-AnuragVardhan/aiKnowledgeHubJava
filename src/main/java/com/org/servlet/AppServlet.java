package com.org.servlet;

import com.org.servlet.base.BaseServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;

@WebServlet(name = "appServlet", value = "/app")
public class AppServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain");
        resp.getWriter().write("Hello from Embedded Tomcat + Servlet!");
    }
}
