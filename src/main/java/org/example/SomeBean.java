package org.example;

/**
 * Класс, содержащий поля, в которые будут внедрены зависимости.
 */
public class SomeBean {

    @AutoInjectable
    private SomeInterface field1;

    @AutoInjectable
    private SomeOtherInterface field2;

    /**
     * Вызывает методы внедренных объектов для проверки работоспособности.
     */
    public void foo() {
        if (field1 != null) field1.doSomething();
        if (field2 != null) field2.doSomeOther();
    }
}