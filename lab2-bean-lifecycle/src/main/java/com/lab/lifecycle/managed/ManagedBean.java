package com.lab.lifecycle.managed;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Minh hoa vong doi bean qua 3 moc:
 *   [1] Constructor      -> object vua duoc tao (chua tiem dependency xong)
 *   [2] @PostConstruct   -> chay SAU constructor + DI hoan tat (init cache, DB...)
 *   [3] @PreDestroy      -> chay TRUOC khi huy bean luc context.close() (dong resource)
 */
@Component
public class ManagedBean {
    public ManagedBean() {
        System.out.println("  [1] Constructor: object duoc tao");
    }

    @PostConstruct
    public void init() {
        System.out.println("  [2] @PostConstruct: bean san sang");
    }

    public void doWork() {
        System.out.println("  [*] doWork() duoc goi");
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("  [3] @PreDestroy: don dep truoc khi huy");
    }
}
