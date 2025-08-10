package com.thoyee.swing.reactive;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import java.util.function.Consumer;

public record SimpleTextDocumentListener(Consumer<String> stringConsumer) implements DocumentListener {

    void onTextChanged(DocumentEvent e) {
        String text;
        try {
            text = e.getDocument().getText(0, e.getDocument().getLength());
            stringConsumer.accept(text);
        } catch (BadLocationException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        onTextChanged(e);
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        onTextChanged(e);
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        onTextChanged(e);
    }
}
