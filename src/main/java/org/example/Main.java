package org.example;

/**
 * Главный класс приложения для демонстрации работы Injector.
 */
public class Main {
    public static void main(String[] args) {
        Injector injector = new Injector();
        SomeBean sb = injector.inject(new SomeBean());
        sb.foo(); // Ожидаемый вывод: AC
    }
}