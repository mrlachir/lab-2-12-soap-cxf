package com.acme.cxf;

import java.util.HashMap;
import java.util.Map;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.UnsupportedCallbackException;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;
import org.apache.wss4j.common.ext.WSPasswordCallback;
import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;

public class Server {
    public static void main(String[] args) throws Exception {
        String username = System.getenv("SOAP_USERNAME");
        String password = System.getenv("SOAP_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("Set SOAP_USERNAME and SOAP_PASSWORD before starting the server.");
        }
        String port = System.getenv().getOrDefault("SOAP_PORT", "8080");
        String baseUrl = "http://localhost:" + port + "/services/hello";

        JaxWsServerFactoryBean publicEndpoint = new JaxWsServerFactoryBean();
        publicEndpoint.setServiceBean(new HelloServiceImpl());
        publicEndpoint.setAddress(baseUrl);
        publicEndpoint.create();

        Map<String, Object> security = new HashMap<>();
        security.put(WSHandlerConstants.ACTION, WSHandlerConstants.USERNAME_TOKEN);
        security.put(WSHandlerConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
        security.put(WSHandlerConstants.PW_CALLBACK_REF, (javax.security.auth.callback.CallbackHandler) callbacks -> {
            for (Callback callback : callbacks) {
                if (!(callback instanceof WSPasswordCallback token) || !username.equals(token.getIdentifier())) {
                    throw new UnsupportedCallbackException(callback, "Unknown SOAP user");
                }
                token.setPassword(password);
            }
        });

        JaxWsServerFactoryBean secureEndpoint = new JaxWsServerFactoryBean();
        secureEndpoint.setServiceBean(new HelloServiceImpl());
        secureEndpoint.setAddress(baseUrl + "-secure");
        secureEndpoint.getInInterceptors().add(new WSS4JInInterceptor(security));
        secureEndpoint.create();
        System.out.println("SOAP endpoints ready on port " + port);
        Thread.currentThread().join();
    }
}
