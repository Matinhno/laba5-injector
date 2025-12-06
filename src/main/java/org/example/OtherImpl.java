package org.example;

/**
 * Альтернативная реализация интерфейса {@link SomeInterface}.
 * Выводит "B".
 */
public class OtherImpl implements SomeInterface {
    @Override
    public void doSomething() {
        System.out.print("B");
    }
}