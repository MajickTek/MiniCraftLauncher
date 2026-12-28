package com.mt.minilauncher.grid;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class GroupedTileView extends JPanel implements Scrollable {
    private final SelectionSyncManager selectionSyncManager;
    private final PropertyChangeSupport support;

    public GroupedTileView() {
        selectionSyncManager = new SelectionSyncManager();
        support = new PropertyChangeSupport(this);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        // setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);
    }

    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        support.addPropertyChangeListener(propertyName, listener);
    }

    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        support.removePropertyChangeListener(propertyName, listener);
    }

    public GroupedTileView addGroupSection(String groupTitle, List<InstanceItem> items) {
        JPanel section = new JPanel(new BorderLayout());
        TileLabel label = new TileLabel();
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem launchItem = new JMenuItem("Launch");
        JMenuItem editItem = new JMenuItem("Edit");
        JMenuItem renameItem = new JMenuItem("Rename");
        JMenuItem deleteItem = new JMenuItem("Delete");
        contextMenu.add(launchItem);
        contextMenu.add(editItem);
        contextMenu.add(renameItem);
        contextMenu.add(deleteItem);

        section.setOpaque(false);
        // section.setMaximumSize(new Dimension(Integer.MAX_VALUE,
        // section.getPreferredSize().height));

        JButton headerButton = new JButton(MessageFormat.format("{0} {1}({2})", "\u25bc", groupTitle, items.size()));
        headerButton.setHorizontalAlignment(SwingConstants.LEFT);

        headerButton.setFont(headerButton.getFont().deriveFont(Font.BOLD, 13f));
        headerButton.setFocusPainted(false);
        headerButton.setContentAreaFilled(false);
        headerButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(8, 10, 6, 10)));

        DefaultListModel<InstanceItem> model = new DefaultListModel<>();
        items.forEach(model::addElement);

        JList<InstanceItem> list = new JList<>(model);
        list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        list.setVisibleRowCount(-1);
        list.setFixedCellWidth(110);
        list.setFixedCellHeight(100);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer((jlist, value, index, isSelected, cellHasFocus) -> {
            label.setText("<html><center>" + value.name() + "</center></html>");
            label.setIcon(value.icon());
            label.setForeground(jlist.getForeground());
            label.setSelected(isSelected);
            return label;
        });

        launchItem.addActionListener(e -> {
            InstanceItem selected = selectionSyncManager.getCurrentSelection();
            if (!Objects.isNull(selected)) {
                support.firePropertyChange("instanceLaunched", null, selected);
            }
        });

        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                Rectangle cellBounds = (index != -1) ? list.getCellBounds(index, index) : null;

                if (cellBounds == null || !cellBounds.contains(e.getPoint())) {
                    selectionSyncManager.clearAllSelections();

                    e.consume();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                if (e.isPopupTrigger()) {
                    if (index != -1 && list.getCellBounds(index, index).contains(e.getPoint())) {
                        list.setSelectedIndex(index);
                        contextMenu.show(list, e.getX(), e.getY());
                    }
                }

            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    InstanceItem selected = selectionSyncManager.getCurrentSelection();
                    if (!Objects.isNull(selected)) {
                        support.firePropertyChange("instanceLaunched", null, selected);
                    }
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                selectionSyncManager.clearAllSelections();
            }
        });
        headerButton.addActionListener(e -> {
            boolean isVisible = !list.isVisible();
            list.setVisible(isVisible);

            headerButton.setText(
                    MessageFormat.format("{0} {1}({2})", (isVisible ? "\u25bc" : "\u25b6"), groupTitle, items.size()));
            section.revalidate();
            section.repaint();
        });

        section.add(headerButton, BorderLayout.NORTH);
        section.add(list, BorderLayout.CENTER);
        //section.setBorder(BorderFactory.createTitledBorder(groupTitle));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, section.getPreferredSize().height));
        add(section);

        selectionSyncManager.registerList(list);
        add(Box.createVerticalGlue());
        return this;
    }

    public SelectionSyncManager getSelectionSyncManager() {
        return selectionSyncManager;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
