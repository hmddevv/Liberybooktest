package com.lab.lifecycle.singleton;

import org.springframework.stereotype.Service;

/**
 * Bean singleton phu thuoc ServiceB qua constructor injection.
 * Vi can ServiceB de khoi tao -> Spring tao ServiceB truoc, roi tiem vao day.
 */
@Service
public class ServiceA {
    private final ServiceB serviceB;

    public ServiceA(ServiceB serviceB) {
        this.serviceB = serviceB;
        System.out.println("[INIT] ServiceA created (ServiceB injected)");
    }

    public void doWork() {
        System.out.println("ServiceA.doWork() ->");
        serviceB.assist();
    }
}
