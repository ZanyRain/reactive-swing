package com.thoyee.swing.reactive;

import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import org.greenrobot.eventbus.EventBus;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class ReactiveStore {
    private final EventBus eventBus;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final Map<String, BehaviorSubject<Object>> states = new ConcurrentHashMap<>();
    private final Map<String, BiConsumer<Map<String, BehaviorSubject<Object>>,Object>> mutations = new ConcurrentHashMap<>();
    private final Map<String, Function<Object,Object>> actions = new ConcurrentHashMap<>();

    public ReactiveStore(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void defineState(String key, Object initialValue) {
        states.put(key, BehaviorSubject.createDefault(initialValue));
    }

    public <T> BehaviorSubject<T> state(String key) {
        return (BehaviorSubject<T>) states.get(key);
    }
    public boolean containsState(String key) {
        return states.containsKey(key);
    }

    public void defineMutation(String mutation, BiConsumer<Map<String, BehaviorSubject<Object>>,Object> consumer) {
        mutations.put(mutation,consumer);
    }

    public void commit(String mutation, Object payload) {
        if (mutations.containsKey(mutation)) {
            mutations.get(mutation).accept(states,payload);
        }
    }

    public EventBus getEventBus() {
        return eventBus;
    }

    public <T,R> void defineDispatch(String action, Function<T,R> function) {
        actions.put(action, (Function<Object, Object>) function);
    }

    public <T,V> void dispatch(String action,Object payload,Consumer<List<V>> consumer) {
        if (!actions.containsKey(action)) {
            return;
        }
        Function<Object, Object> objectObjectFunction = actions.get(action);
        SwingWorker<T,V> swingWorker = new SwingWorker<>() {
            @Override
            protected T doInBackground() {
                T apply = (T) objectObjectFunction.apply(payload);
                if (apply != null) {
                    publish((V) apply);
                }
                return apply;
            }

            @Override
            protected void process(List<V> chunks) {
                consumer.accept(chunks);
            }
        };
        swingWorker.execute();
    }

    public <T> void watch(String key, BiConsumer<String,BehaviorSubject<?>> consumer) {
        BehaviorSubject<T> obj = state(key);
        if (obj != null) {
            disposables.add(obj.subscribe(value -> {
                SwingUtilities.invokeLater(() -> consumer.accept(key, obj));
            }));
        }
    }

    public void dispose() {
        disposables.dispose();
        states.clear();
        mutations.clear();
        actions.clear();
    }


}
