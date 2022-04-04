package com.biit.drools.baseform.webservice;

import com.biit.plugins.PluginController;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class Info {

    private final Environment environment;
    private final ApplicationArguments applicationArguments;
    private final PluginController pluginController;

    @Autowired
    public Info(Environment environment, ApplicationArguments applicationArguments, PluginController pluginController) {
        this.environment = environment;
        this.applicationArguments = applicationArguments;
        this.pluginController = pluginController;
    }

    @Operation(summary = "Basic method to check if the server is online.")
    @GetMapping(value = "/health-check")
    @ResponseStatus(HttpStatus.OK)
    public void healthCheck(HttpServletRequest httpRequest) {

    }

    @Operation(summary = "Return a list of installed plugins.")
    @GetMapping(value = "/plugins/installed")
    @SecurityRequirement(name = "basicUserAndPassword")
    @ResponseStatus(HttpStatus.OK)
    public String plugins(HttpServletRequest httpRequest) {
        Map<Class<?>, List<?>> plugins = pluginController.getAllPluginsByClass();
        StringBuilder stringBuilder = new StringBuilder();
        for (Class<?> pluginType : plugins.keySet()) {
            stringBuilder.append(pluginType.getName()).append(" -> [").append(
                    plugins.get(pluginType).stream()
                            .map(a -> String.valueOf(a.toString()))
                            .collect(Collectors.joining(","))
            ).append("]\n");
        }
        return stringBuilder.toString();
    }

    @Hidden
    @Operation(summary = "Redirects root address to API web site.")
    @GetMapping(value = "/")
    @ResponseStatus(HttpStatus.OK)
    public void root(HttpServletResponse response, HttpServletRequest httpRequest) throws IOException {
        response.sendRedirect("./swagger-ui.html");
    }
}
