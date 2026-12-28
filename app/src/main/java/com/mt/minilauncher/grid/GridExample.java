package com.mt.minilauncher.grid;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class GridExample {
	
	void createFrame() {
		JFrame frame = new JFrame("Launcher");
		
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(800, 600);
		frame.setMinimumSize(new Dimension(800,600));

		Icon sampleIcon = UIManager.getIcon("OptionPane.informationIcon");

		String[] names = { "1.20.4 Vanilla", "Fabulously Optimized", "All the Mods 9", "Create: Astral", "RLCraft",
				"SkyFactory 4", "GT: New Horizons", "Another Mod", "Yet Another Mod", "One More Mod" };
		GroupedTileView groupedTileView = new GroupedTileView();

		List<InstanceItem> items = new ArrayList<>();
		for(String name : names) {
			items.add(new InstanceItem(name, sampleIcon));
		}
		groupedTileView.addGroupSection("Games", items);
		groupedTileView.addGroupSection("Mods", items);
		groupedTileView.addGroupSection("Mods 2", items);


		JScrollPane scrollPane = new JScrollPane(groupedTileView);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		
		groupedTileView.addPropertyChangeListener("instanceLaunched", e -> System.out.println(e.getNewValue()));
		frame.add(scrollPane);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	public static void main(String[] args) {
		
		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (ClassNotFoundException | InstantiationException | IllegalAccessException
					| UnsupportedLookAndFeelException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			new GridExample().createFrame();
		});
	}
}
