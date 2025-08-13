package com.unicard.tickets.monitoring;

import javax.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

@ApplicationScoped
public class AppLogBuffer {
    private static final int MAX = 200;
    private final Deque<String> buf = new LinkedList<>();

    public synchronized void add(String msg) {
        if (buf.size() >= MAX) buf.removeFirst();
        buf.addLast(Instant.now() + " | " + msg);
    }

    public synchronized List<String> last(int n) {
        List<String> list = new ArrayList<>(buf);
        int from = Math.max(0, list.size() - n);
        return list.subList(from, list.size());
    }
}
