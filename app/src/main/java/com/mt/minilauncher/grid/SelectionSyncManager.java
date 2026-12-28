package com.mt.minilauncher.grid;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.JList;

public class SelectionSyncManager {
    private final List<JList<InstanceItem>> groupLists = new ArrayList<>();
    private InstanceItem currentSelection = null;
    
    private final PropertyChangeSupport support;

    public SelectionSyncManager() {
        this.support = new PropertyChangeSupport(this);
    }

    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        support.addPropertyChangeListener(propertyName, listener);
    }
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        support.removePropertyChangeListener(propertyName, listener);
    }

    public void registerList(JList<InstanceItem> list) {
        groupLists.add(list);
        list.addListSelectionListener(e -> {
            if(e.getValueIsAdjusting() || list.isSelectionEmpty()) return;

            InstanceItem oldSelection = currentSelection;
            currentSelection = list.getSelectedValue();

            groupLists.forEach(otherList -> {
                if(!Objects.equals(otherList, list)) {
                    otherList.clearSelection();
                }

                support.firePropertyChange(new SelectionChangeEvent(this, "selectionChanged", oldSelection, currentSelection));
            });
        });
    }

    public void clearAllSelections() {
        InstanceItem oldSelection = currentSelection;
        currentSelection = null;
        groupLists.forEach(JList::clearSelection);
        support.firePropertyChange(new SelectionChangeEvent(this, "selectionChanged", oldSelection, currentSelection));
    }

    public InstanceItem getCurrentSelection() {
        return currentSelection;
    }
}
