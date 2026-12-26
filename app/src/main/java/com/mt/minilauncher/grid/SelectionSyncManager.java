package com.mt.minilauncher.grid;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javax.swing.JList;

public class SelectionSyncManager {
    private final List<JList<InstanceItem>> groupLists = new ArrayList<>();
    private InstanceItem currentSelection = null;
    private Consumer<InstanceItem> onSelectionChanged;

    public void setOnSelectionChanged(Consumer<InstanceItem> listener) {
        this.onSelectionChanged = listener;
    }

    public void registerList(JList<InstanceItem> list) {
        groupLists.add(list);
        list.addListSelectionListener(e -> {
            if(e.getValueIsAdjusting() || list.isSelectionEmpty()) return;

            currentSelection = list.getSelectedValue();

            groupLists.forEach(otherList -> {
                if(!Objects.equals(otherList, list)) {
                    otherList.clearSelection();
                }

                if(onSelectionChanged != null) {
                    onSelectionChanged.accept(currentSelection);
                }
            });
        });
    }

    public void clearAllSelections() {
        currentSelection = null;
        groupLists.forEach(JList::clearSelection);
        if(onSelectionChanged != null) {
            onSelectionChanged.accept(null);
        }
    }

    public InstanceItem getCurrentSelection() {
        return currentSelection;
    }
}
