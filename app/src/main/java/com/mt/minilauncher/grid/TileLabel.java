package com.mt.minilauncher.grid;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class TileLabel extends JLabel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private boolean selected;
	
	public TileLabel() {
		setOpaque(false);
		setHorizontalTextPosition(SwingConstants.CENTER);
		setVerticalTextPosition(SwingConstants.BOTTOM);
		setHorizontalAlignment(SwingConstants.CENTER);
		setVerticalAlignment(SwingConstants.TOP);
		setIconTextGap(8);
		setBorder(BorderFactory.createEmptyBorder(10,6,6,6));
	}
	
	public void setSelected(boolean selected) {
		this.selected=selected;
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		if(selected) {
			Graphics2D g2 = (Graphics2D)g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			
			int margin=4;
			int w = getWidth() - margin * 2;
			int h = getHeight() - margin * 2;
			
			g2.setColor(new Color(51,153,255,50));
			g2.fillRoundRect(margin, margin, w, h, 10, 10);
			
			g2.setColor(new Color(51,153,255));
			g2.drawRoundRect(margin, margin, w-1, h-1, 10, 10);
			
			g2.dispose();
		}
		super.paintComponent(g);
	}
}
