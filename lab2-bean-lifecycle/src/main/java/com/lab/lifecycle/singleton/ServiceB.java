package com.lab.lifecycle.singleton;

import org.springframework.stereotype.Service;

/**
 * Bean singleton (mac dinh). ServiceA phu thuoc vao ServiceB, nen ServiceB
 * phai duoc tao TRUOC ServiceA -> quan sat qua log [INIT].
 */
@Service
public class ServiceB {
    public ServiceB() {
        System.out.println("[INIT] ServiceB created");
    }

    public void assist() {
        System.out.println("  ServiceB.assist() called");
    }
}
