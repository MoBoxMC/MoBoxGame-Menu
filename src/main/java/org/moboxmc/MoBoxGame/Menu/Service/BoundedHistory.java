package org.moboxmc.MoBoxGame.Menu.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * 固定容量返回栈。
 */
final class BoundedHistory<T> {
    private final int maxSize;
    private final Deque<T> values = new ArrayDeque<T>();

    BoundedHistory(int maxSize) {
        this.maxSize = Math.max(1, maxSize);
    }

    void push(T value) {
        if (value == null) {
            return;
        }
        values.addLast(value);
        while (values.size() > maxSize) {
            values.removeFirst();
        }
    }

    T peek() {
        return values.peekLast();
    }

    T pop() {
        return values.pollLast();
    }

    List<T> snapshot() {
        return new ArrayList<T>(values);
    }

    void retain(List<T> retained) {
        values.clear();
        if (retained != null) {
            for (T value : retained) {
                push(value);
            }
        }
    }

    int size() {
        return values.size();
    }

    boolean isEmpty() {
        return values.isEmpty();
    }
}
