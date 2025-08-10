package com.thoyee.swing.reactive;

import javax.swing.*;
import java.util.function.BiConsumer;

public class ReactiveComponent extends JPanel {
    protected final ReactiveStore store;
    protected final BiConsumer<String, Object> emits;

    public ReactiveComponent(ReactiveStore store,
                             BiConsumer<String,Object> emits) {
        super();
        this.emits = emits;
        this.store = store;

    }

    public void emit(String key,Object obj) {
        if (emits != null) {
            emits.accept(key,obj);
        }
    }

    protected void created() {}
    protected void mounted() {}
    protected void setup() {}

    public void init() {
        setup();
        created();
        mounted();
    }
    protected void beforeUnmount() {}

    public void unmount() {
        beforeUnmount();
        if (store != null) {
            store.dispose();
        }
    }
}
