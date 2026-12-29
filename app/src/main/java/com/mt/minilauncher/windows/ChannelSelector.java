package com.mt.minilauncher.windows;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import com.mt.minilauncher.Initializer;
import com.mt.minilauncher.LauncherWindow;
import com.mt.minilauncher.objects.ChannelObject;
import com.mt.minilauncher.objects.VersionObject;
import com.mt.minilauncher.util.Util;
import com.mt.minilauncher.util.XMLConverter;

import javax.swing.JScrollPane;
import javax.swing.JList;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import com.jcabi.github.Coordinates;
import com.jcabi.github.GitHub;
import com.jcabi.github.Release;
import com.jcabi.github.Repo;
import com.jcabi.github.RtGitHub;

public class ChannelSelector extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private JList<ChannelObject> list;
	private JButton okButton;
	private JButton cancelButton;
	private JButton refreshListBtn;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		try {
			ChannelSelector dialog = new ChannelSelector();
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public ChannelSelector() {
		setTitle("Channel Selector");
		setBounds(100, 100, 450, 300);
		getContentPane().setLayout(new BorderLayout());
		setIconImage(Toolkit.getDefaultToolkit().getImage(LauncherWindow.class.getResource("/minicraftplus.png")));
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(new BorderLayout(0, 0));
		{
			JScrollPane scrollPane = new JScrollPane();
			contentPanel.add(scrollPane, BorderLayout.CENTER);
			{
				list = new JList<ChannelObject>();
				scrollPane.setViewportView(list);
			}
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				refreshListBtn = new JButton("Refresh List");
				refreshListBtn.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						list.updateUI();
					}
				});
				buttonPane.add(refreshListBtn);
			}
			{
				okButton = new JButton("OK");
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
			{
				cancelButton = new JButton("Cancel");
				cancelButton.setActionCommand("Cancel");
				buttonPane.add(cancelButton);
			}
		}
		okButton.addActionListener(l -> {
			ChannelObject selected = this.getList().getSelectedValue();
			if (selected == null) {
				return;
			}
			try {
				if (selected.isLive()) {
					DefaultMutableTreeNode root = new DefaultMutableTreeNode("MiniCraft+");
					DefaultTreeModel dtm = new DefaultTreeModel(root);
					DefaultMutableTreeNode releaseNode = new DefaultMutableTreeNode("Releases");
					DefaultMutableTreeNode preReleaseNode = new DefaultMutableTreeNode("Pre-Releases");
					root.add(releaseNode);
					root.add(preReleaseNode);

					GitHub github = new RtGitHub();
					Repo repo = github.repos()
							.get(new Coordinates.Simple(									selected.liveUsername,
									selected.liveRepoName));

					try {
						Map<Boolean, List<Release>> releaseMap = Util.stream(repo.releases().iterate())
								.collect(Collectors.partitioningBy(Util.uncheckedPredicate(r -> r.json().getBoolean("prerelease"))));

						releaseMap.get(false).forEach(r -> {
							Release.Smart smart = new Release.Smart(r);
							VersionObject vo = new VersionObject();
							vo.canEdit = false;
							vo.description = Util.uncheckedSupplier(smart::body).get();
							vo.version = Util.uncheckedSupplier(smart::tag).get();
							
							Util.stream(smart.assets().iterate()).filter(Util.uncheckedPredicate(a -> a.json().getString("name").contains(".jar"))).findFirst().ifPresent(ra -> {
								vo.url = Util.uncheckedSupplier(() -> ra.json().getString("browser_download_url")).get();
							});
							Util.stream(smart.assets().iterate()).filter(Util.uncheckedPredicate(a -> a.json().getString("name").equalsIgnoreCase("changelog.txt"))).findFirst().ifPresent(ra -> {
								vo.changelogURL = Util.uncheckedSupplier(() -> ra.json().getString("browser_download_url")).get();
							});

							DefaultMutableTreeNode tmpNode = new DefaultMutableTreeNode();
							tmpNode.setUserObject(vo);
							releaseNode.add(tmpNode);
						});
						releaseMap.get(true).forEach(r -> {
							Release.Smart smart = new Release.Smart(r);
							VersionObject vo = new VersionObject();
							vo.canEdit = false;
							vo.description = Util.uncheckedSupplier(smart::body).get();
							vo.version = Util.uncheckedSupplier(smart::tag).get();

							Util.stream(r.assets().iterate()).filter(Util.uncheckedPredicate(a -> a.json().getString("name").contains(".jar"))).findFirst().ifPresent(ra -> {
								vo.url = Util.uncheckedSupplier(() -> ra.json().getString("browser_download_url")).get();
							});
							Util.stream(r.assets().iterate()).filter(Util.uncheckedPredicate(a -> a.json().getString("name").equalsIgnoreCase("changelog.txt"))).findFirst().ifPresent(ra -> {
								vo.changelogURL = Util.uncheckedSupplier(() -> ra.json().getString("browser_download_url")).get();
							});

							DefaultMutableTreeNode tmpNode = new DefaultMutableTreeNode();
							tmpNode.setUserObject(vo);
							preReleaseNode.add(tmpNode);
						});
					} catch (UncheckedIOException e) {
						//TODO better error handling?
						e.getCause().printStackTrace();
					} catch (AssertionError | RuntimeException e) {
						// jcabi-github throws AssertionError on non-200 HTTP responses (for example a 403 rate limit)
						// and JSON getters throw RuntimeException on unexpected/missing values
						e.printStackTrace();
					}

					LauncherWindow.instance.getTree().setModel(dtm);
					LauncherWindow.instance.getTree().updateUI();
					LauncherWindow.instance.updateUI();
				} else {
					Path filePath = Paths.get(Initializer.indexPath.toString(),
							selected.target);
					Util.downloadUsingNIO(selected.channelFile, filePath.toString());
					DefaultTreeModel dtm = new DefaultTreeModel(XMLConverter.fromXML(filePath.toString()));
					LauncherWindow.instance.getTree().setModel(dtm);
					LauncherWindow.instance.getTree().updateUI();
					LauncherWindow.instance.updateUI();
				}

			} catch (IOException | ParserConfigurationException | SAXException | AssertionError | RuntimeException e1) {
				e1.printStackTrace();
			}
			this.dispose();
		});
		cancelButton.addActionListener(l -> {
			this.dispose();
		});
		List<ChannelObject> channels = new ArrayList<>();
		ChannelObject liveObject = new ChannelObject();
		liveObject.setLive(true);
		liveObject.setChannelName("MinicraftPlus");
		liveObject.setLiveUsername("MinicraftPlus");
		liveObject.setLiveRepoName("minicraft-plus-revived");
		channels.add(liveObject);
		DefaultListModel<ChannelObject> model = new DefaultListModel<>();
		model.addAll(channels);
		list.setModel(model);
		list.setSelectedIndex(0);
		list.updateUI();
	}

	public JList<ChannelObject> getList() {
		return list;
	}

	public JButton getOkButton() {
		return okButton;
	}

	public JButton getCancelButton() {
		return cancelButton;
	}

}
