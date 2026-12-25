package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import java.util.HashMap;
import java.util.Map;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.UnsupportedCallbackException;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.apache.wss4j.common.ext.WSPasswordCallback;
import org.apache.wss4j.dom.WSConstants;
import org.apache.wss4j.dom.handler.WSHandlerConstants;

public class Client {
    public static void main(String[] args) {
        boolean secure = args.length > 0 && args[0].equals("secure");
        String port = System.getenv().getOrDefault("SOAP_PORT", "8080");
        String endpoint = "http://localhost:" + port + "/services/hello" + (secure ? "-secure" : "");
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setWsdlURL(endpoint + "?wsdl");
        factory.setAddress(endpoint);
        HelloService service = (HelloService) factory.create();

        if (secure) {
            String username = System.getenv("SOAP_USERNAME");
            String password = System.getenv("SOAP_PASSWORD");
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                throw new IllegalStateException("Set SOAP_USERNAME and SOAP_PASSWORD for the secure client.");
            }
            Map<String, Object> security = new HashMap<>();
            security.put(WSHandlerConstants.ACTION, WSHandlerConstants.USERNAME_TOKEN);
            security.put(WSHandlerConstants.USER, username);
            security.put(WSHandlerConstants.PASSWORD_TYPE, WSConstants.PW_TEXT);
            security.put(WSHandlerConstants.PW_CALLBACK_REF, (javax.security.auth.callback.CallbackHandler) callbacks -> {
                for (Callback callback : callbacks) {
                    if (!(callback instanceof WSPasswordCallback token)) {
                        throw new UnsupportedCallbackException(callback);
                    }
                    token.setPassword(password);
                }
            });
            ClientProxy.getClient(service).getOutInterceptors().add(new WSS4JOutInterceptor(security));
        }

        System.out.println(service.sayHello("Ada"));
        Person person = service.findPerson(1);
        System.out.println(person.getName() + " : " + person.getAge());
    }
}
