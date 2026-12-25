package com.acme.cxf.api;

import com.acme.cxf.Person;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(name = "HelloService", targetNamespace = "http://api.cxf.acme.com/")
public interface HelloService {
    @WebMethod(operationName = "SayHello")
    String sayHello(@WebParam(name = "name") String name);

    @WebMethod(operationName = "FindPerson")
    Person findPerson(@WebParam(name = "id") int id);
}
