package com.yupi.yuaiagent.tools;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

public class debug {
    debug l;
    public static void main(String[] args) {
        // 双向链表
        Deque<Integer> deque = new ArrayDeque<>();
        deque.addFirst(1);
        LRUCache lruCache = new LRUCache(2);
        System.out.println("hello world");

    }
}

class LRUCache extends LinkedHashMap<Integer, Integer> {
    private int capacity;

    public LRUCache(int capacity) {
        super(capacity, 0.75F, true);
        this.capacity = capacity;
    }

    public int get(int key) {
        return super.getOrDefault(key, -1);
    }

    public void put(int key, int value) {
        super.put(key, value);
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
        return size() > capacity;
    }
}
