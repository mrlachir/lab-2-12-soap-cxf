package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import jakarta.jws.WebService;

@WebService(endpointInterface = "com.acme.cxf.api.HelloService",
        targetNamespace = "http://api.cxf.acme.com/")
public class HelloServiceImpl implements HelloService {
    @Override
    public String sayHello(String name) {
        return "Bonjour " + name;
    }

    @Override
    public Person findPerson(int id) {
        return id == 1 ? new Person(1, "Ada Lovelace", 36) : null;
    }
}
