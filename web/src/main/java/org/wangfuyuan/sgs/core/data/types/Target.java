package org.wangfuyuan.sgs.core.data.types;

import java.util.ArrayList;
import java.util.List;

public class Target<T> {
    private List<T> list;

    public Target() {
        this.list = new ArrayList<T>();
    }

    public Target(List<T> list) {
        this.list = list;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public void add(T item) {
        this.list.add(item);
    }

    public void remove(T item) {
        this.list.remove(item);
    }

    public void clear() {
        this.list.clear();
    }

    public boolean isEmpty() {
        return this.list.isEmpty();
    }

    public int size() {
        return this.list.size();
    }

    public T get(int index) {
        if (index >= 0 && index < list.size()) {
            return list.get(index);
        }
        return null;
    }
}
