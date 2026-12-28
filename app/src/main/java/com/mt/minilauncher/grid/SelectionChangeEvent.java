package com.mt.minilauncher.grid;

import java.beans.PropertyChangeEvent;

public class SelectionChangeEvent extends PropertyChangeEvent {
    private final SelectionSyncManager source;
    private final String propertyName;
    private final InstanceItem oldValue;
    private final InstanceItem newValue;
    public SelectionChangeEvent(SelectionSyncManager source, String propertyName, InstanceItem oldValue, InstanceItem newValue) {
        super(source, propertyName, oldValue, newValue);
        this.source = source;
        this.propertyName = propertyName;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }
    
    @Override
    public SelectionSyncManager getSource() {
        return source;
    }

    @Override
    public InstanceItem getOldValue() {
        return oldValue;
    }
    
    @Override
    public InstanceItem getNewValue() {
        return newValue;
    }

    @Override
    public String getPropertyName() {
        return propertyName;
    }
}
