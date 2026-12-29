package com.mt.minilauncher.windows;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.xml.parsers.ParserConfigurationException;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.xml.sax.SAXException;

import com.mt.minilauncher.Debug;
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
			if (selected.isLive()) {
				loadLiveChannel(selected);
				this.dispose();
				return;
			}
			try {
				Path filePath = Paths.get(Initializer.indexPath.toString(),
						selected.target);
				Util.downloadUsingNIO(selected.channelFile, filePath.toString());
				DefaultTreeModel dtm = new DefaultTreeModel(XMLConverter.fromXML(filePath.toString()));
				LauncherWindow.instance.getTree().setModel(dtm);
				LauncherWindow.instance.getTree().updateUI();
				LauncherWindow.instance.updateUI();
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

	private void loadLiveChannel(ChannelObject selected) {
		Thread worker = new Thread(() -> {
			try {
				DefaultMutableTreeNode root = new DefaultMutableTreeNode("MiniCraft+");
				DefaultMutableTreeNode releaseNode = new DefaultMutableTreeNode("Releases");
				DefaultMutableTreeNode preReleaseNode = new DefaultMutableTreeNode("Pre-Releases");
				root.add(releaseNode);
				root.add(preReleaseNode);

				// The releases list already contains the tag, body, prerelease flag and assets
				// of every release. Use it directly so one page (100 releases) costs one request,
				// instead of extra requests for every release and every asset.
				HttpClient client = HttpClient.newBuilder()
						.connectTimeout(Duration.ofSeconds(15))
						.build();
				JSONParser parser = new JSONParser();
				int page = 1;
				while (true) {
					URI uri = URI.create(String.format(
							"https://api.github.com/repos/%s/%s/releases?per_page=100&page=%d",
							selected.liveUsername, selected.liveRepoName, page));
					HttpRequest request = HttpRequest.newBuilder(uri)
							.header("User-Agent", "MiniCraftLauncher")
							.header("Accept", "application/vnd.github+json")
							.timeout(Duration.ofSeconds(20))
							.GET()
							.build();
					HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
					if (response.statusCode() == 403 || response.statusCode() == 429) {
						throw new IOException("GitHub rate limit reached (HTTP " + response.statusCode() + ").");
					}
					if (response.statusCode() != 200) {
						throw new IOException("GitHub returned HTTP " + response.statusCode() + ".");
					}

					JSONArray releases = (JSONArray) parser.parse(response.body());
					for (Object item : releases) {
						JSONObject release = (JSONObject) item;
						VersionObject vo = new VersionObject();
						vo.canEdit = false;
						Object body = release.get("body");
						if (body != null) {
							vo.description = body.toString();
						}
						Object tag = release.get("tag_name");
						if (tag != null) {
							vo.version = tag.toString();
						}
						JSONArray assets = (JSONArray) release.get("assets");
						if (assets != null) {
							for (Object assetItem : assets) {
								JSONObject asset = (JSONObject) assetItem;
								Object name = asset.get("name");
								Object url = asset.get("browser_download_url");
								if (name == null || url == null) {
									continue;
								}
								String assetName = name.toString();
								if (assetName.contains(".jar") && vo.url.isEmpty()) {
									vo.url = url.toString();
								} else if (assetName.equalsIgnoreCase("changelog.txt")) {
									vo.changelogURL = url.toString();
								}
							}
						}
						DefaultMutableTreeNode tmpNode = new DefaultMutableTreeNode();
						tmpNode.setUserObject(vo);
						if (Boolean.TRUE.equals(release.get("prerelease"))) {
							preReleaseNode.add(tmpNode);
						} else {
							releaseNode.add(tmpNode);
						}
					}

					if (releases.size() < 100) {
						break;
					}
					page++;
				}

				DefaultTreeModel dtm = new DefaultTreeModel(root);
				SwingUtilities.invokeLater(() -> {
					LauncherWindow.instance.getTree().setModel(dtm);
					LauncherWindow.instance.getTree().updateUI();
					LauncherWindow.instance.updateUI();
				});
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				e.printStackTrace();
				showLiveError(e);
			} catch (IOException | ParseException | RuntimeException e) {
				e.printStackTrace();
				showLiveError(e);
			}
		}, "GitHub releases loader");
		worker.setDaemon(true);
		worker.start();
	}

	private static void showLiveError(Throwable e) {
		String raw = e.getMessage();
		String lower = raw == null ? "" : raw.toLowerCase();
		String text = "Could not load releases from GitHub.";
		if (lower.contains("rate limit") || lower.contains("403")) {
			text += "\nGitHub rate limit reached. Wait a while and try again.";
		} else if (raw != null && !raw.isBlank()) {
			text += "\n" + raw;
		}
		String message = text;
		SwingUtilities.invokeLater(() -> Debug.callCrashDialog("GitHub Error", message, Debug.ERR));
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
