package WidgetComponents;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Point;
import java.awt.dnd.DropTarget;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

import ActionListeners.ArrayActionListener;
import ActionListenersImpl.LaunchUrlActionListener;
import ActionListenersImpl.NavigationButtonActionListener;
import Graphics2D.ColorTemplate;
import Graphics2D.GraphicsUtil;
import HttpDatabaseRequest.HttpJoystickFuctionRequest;
import HttpDatabaseRequest.HttpRequestHandler.ProcessType;
import HttpDatabaseRequest.HttpRequestProcessor;
import MouseListenersImpl.FrameMouseDragListener;
import MouseListenersImpl.ImageMouseAdapter;
import MouseListenersImpl.LookupOrCreateYoutube;
import MouseListenersImpl.MiddleClickLaunchUrlActionListener;
import MouseListenersImpl.MouseDragScrollListener;
import MouseListenersImpl.PicLabelMouseListener;
import ObjectTypeConversion.CommandBuild;
import ObjectTypeConversion.DirectorySelection;
import ObjectTypeConversion.FileSelection;
import ObjectTypeConversion.PageParserCollection;
import Params.KeepSelection;
import Properties.LoggingMessages;
import Properties.PathUtility;
import ShapeWidgetComponents.LoadingSpin;
import ShapeWidgetComponents.ShapeDrawingCollection;
import ShapeWidgetComponents.ShapeElement;
import ShapeWidgetComponents.ShapeImportExport;
import WidgetComponentDialogs.ShiftDialog;
import WidgetComponentDialogs.VideoBookMarksDialog;
import WidgetComponentInterfaces.ButtonArray;
import WidgetComponentInterfaces.ButtonArrayLoadingNotification;
import WidgetComponentInterfaces.CharacterLimited;
import WidgetComponentInterfaces.EditButtonArrayUrls;
import WidgetComponentInterfaces.LaunchUrlButton;
import WidgetComponentInterfaces.LinkDragAndDropSubscriber;
import WidgetComponentInterfaces.PostWidgetBuildProcessing;
import WidgetComponentInterfaces.RegisterArrayActionListener;
import WidgetExtensionDefs.ExtendedStringCollection;
import WidgetExtensionInterfaces.ButtonArrayLoadingNotifier;
import WidgetExtensionInterfaces.CloseActionExtension;
import WidgetExtensionInterfaces.CloseAllActionExtension;
import WidgetExtensionInterfaces.ComboListDialogSelectedListener;
import WidgetExtensionInterfaces.EditCollectionExtension;
import WidgetExtensionInterfaces.MinimizeActionExtension;
import WidgetExtensionInterfaces.MouseAdapterArrayExtension;
import WidgetExtensionInterfaces.OpenActionExtension;
import WidgetExtensionInterfaces.PageParserCollectionLoad;
import WidgetExtensionInterfaces.RestoreActionExtension;
import WidgetExtensionInterfaces.SaveActionExtension;
import WidgetExtensionInterfaces.ShiftFramesExtension;
import WidgetUtility.FileListOptionGenerator;
import WidgetUtility.WidgetBuildController;

/**
 * Holds a collection of JButtons of variable generated size
 * Builds a list of Buttons
 * 
 * TODO use a collection of inner panels and switch during toggle?
 */
public class JButtonArray extends JPanel implements ArrayActionListener, CharacterLimited, 
SaveActionExtension, OpenActionExtension, CloseActionExtension, CloseAllActionExtension, MinimizeActionExtension, RestoreActionExtension, ShiftFramesExtension,
ComboListDialogSelectedListener, MouseAdapterArrayExtension, LinkDragAndDropSubscriber, PageParserCollectionLoad, EditButtonArrayUrls, EditCollectionExtension,
PostWidgetBuildProcessing, ButtonArray, ButtonArrayLoadingNotifier
{
	private static final long serialVersionUID = 1883L;
	
	public static final String 
		CHARACTER_LIMIT_TEXT= "..",
		IMAGES_RELATIVE_FILE_LOCATION= "/images/",
		PROPERTIES_FILE_OPEN_TITLE = "Open Properties",
		PROPERTIES_FILE_OPEN_FILTER = "txt",
		PROPERTIES_FILE_EXTENSION = "\\.txt",
		PROPERTIES_FILE_ARG_DELIMITER = "@",
		PROPERTIES_FILE_DELIMITER = "=",
		EDIT_COLLECTION_DIALOG_TITLE = "Edit Collection | <arg0> |",
		EDIT_COLLECTION_ADD_TEXT = "Enter New Url: ";
	
	public static String
		DEFAULT_IMG = "./Properties/shapes/Default-Play-Image.xml";
	
	private static Dimension
		DIM_DEFAULT_PIC = new Dimension(279,150),
		SCALED_DEFAULT_PIC = new Dimension(279, 150);
	private static int
		BUTTON_ICON_HEIGHT = 20,
		SCALED_WIDTH = 279,
		SCALED_WIDTH_PREVIEW = SCALED_WIDTH;
	private static File 
		MOVIE_IMAGE_FILE_LOCATION = new File(PathUtility.getCurrentDirectory() + "/src/ApplicationBuilder/film-movies-icon.png");
	private static Image
		moviesImageIcon = null;
	private static boolean
		SHOW_JAVA_SWING_FILE_CHOOSER = false,
		SHOW_TITLE_ON_POSTER = true,
		SHOW_PREVIEW = true;
	static {
		setJavaSwingFileChooser(SHOW_JAVA_SWING_FILE_CHOOSER);
		setJavaSwingFileChooser(SHOW_TITLE_ON_POSTER);
		setShowPreview(SHOW_PREVIEW);
	}
	
	private DirectorySelection 
		keepsFileLocation;
	public Color []
		foregroundAndBackgroundColor = new Color [] {new JButton().getForeground(), new JButton().getBackground()},
		highlightForegroundAndBackgroundColor = new Color [] {foregroundAndBackgroundColor[0], foregroundAndBackgroundColor[1]};
	private JButton 
		highlightButton = null;
	private ShiftDialog 
		shiftDialog;
	private HashMap<String, ArrayList<JButtonLengthLimited>> 
		collectionJButtons = new HashMap<String, ArrayList<JButtonLengthLimited>>();
	private HashMap<String, MouseListener> 
		pathAndMouseAdapter;
	private ArrayList<String> 
		stripFilter = new ArrayList<String>();
	private boolean 
		isHighlight = true;
	private LinkDragAndDropListener 
		linkDropListener;
	private PageParserCollection 
		pageParserCollection;
	private CollectionEditor 
		abce;
	private VideoBookMarksDialog 
		vbmd = null;
	private ActionListener 
		actionListener = null;
	private JFrame 
		loadingFrame;
	private ArrayList<ButtonArrayLoadingNotification> 
		loadingNofications = new ArrayList<ButtonArrayLoadingNotification>();
	
	private int 
		characterLimit=0;
	
	public JButtonArray()
	{
		
	}
	public static void setVideoPlayerXml(FileSelection fs)
	{
		FrameMouseDragListener.setVideoChannelPlayerXml(fs);
	}
	public static void setLauncherRootPort(int rootPort)
	{
		HttpRequestProcessor.setPortNumber(rootPort);
	}
	public static void setLeftStickCommand(CommandBuild cb)
	{
		HttpJoystickFuctionRequest.setLeftStickCommand(cb);
	}
	public static void setRightStickCommand(CommandBuild cb)
	{
		HttpJoystickFuctionRequest.setRightStickCommand(cb);
	}
	public static void setLeftTriggerCommand(CommandBuild cb)
	{
		HttpJoystickFuctionRequest.setLeftTriggerCommand(cb);
	}
	public static void setRightTriggerCommand(CommandBuild cb)
	{
		HttpJoystickFuctionRequest.setRightTriggerCommand(cb);
	}
	public static void setLeftTriggerCommandWaitMillis(int millis)
	{
		HttpJoystickFuctionRequest.setLeftTriggerCommandWaitMillis(millis);
	}
	public static void setRightTriggerCommandWaitMillis(int millis)
	{
		HttpJoystickFuctionRequest.setRightTriggerCommandWaitMillis(millis);
	}
	
	public static void setPostExecuteCommandWait(int waitMillis)
	{
		LaunchUrlActionListener.setPostExecuteCommandWait(waitMillis);
	}
	
	public static void setIsBootCheckRunningProcess(boolean isCheckRunningProcess)
	{
		if(isCheckRunningProcess) LaunchUrlActionListener.bootCheckRunningProcess();
	}
	public static void setAutoCommandEnabled(boolean isAutoCommandEnabled)
	{
		LaunchUrlActionListener.setAutoCommandEnabled(isAutoCommandEnabled);
	}
	public static void setAutoLaunchCommand(CommandBuild cb)
	{
		LaunchUrlActionListener.setAutoCommand(cb);
	}
	
	public static void setVideoChannelPlayerMinSize(Dimension minSize)//TODO.
	{
		VideoChannelPlayer.setMinSize(minSize);
	}
	
	public static void setChannelLimit(int limit)//TODO.
	{
		VideoChannelListView.setChannelLimitGlobal(limit);
	}
	
	public static void setMouseDragUnitIncrementAdjustment(int unitInc)
	{
		MouseDragScrollListener.setUnitIncrementAdjustment(unitInc);
	}
	public static void setMouseDragDelay(int delay)
	{
		MouseDragScrollListener.setMouseDragDelay(delay);
	}
	
	public static void setMouseWheelSpin(int spin)
	{
		MouseDragScrollListener.setMouseWheelSpin(spin);
	}
	
	public static void setDragScrollChannelsUpdater(boolean isDragScroll)
	{
		OpenVideoChannelsUpdater.setIsDragScroll(isDragScroll);
	}
	
	public static void setControllerPlaceHome(Point loc)
	{
		HttpJoystickFuctionRequest.setMainWindowPlaceHome(loc);
	}
	public static void setControllerShiftAmount(int shiftPixel)
	{
		HttpJoystickFuctionRequest.setShiftAmount(shiftPixel);
	}
	
	public static void setAltFontSize(int size)
	{
		VideoChannelPlayerJoy.setAltFontSize(size);
	}
	
	public static void setIsTouch(boolean isTouch)
	{
		FrameMouseDragListener.setIsTouch(isTouch);
	}
	
	public static void setMinimumMinuteChannelViewJoystick(int minMinute)
	{
		VideoChannelListViewJoy.setMinimumMinute(minMinute);
	}
	
	public static void setImageIconHeight(int height)
	{
		KeepSelection.setImageIconHeight(height);
	}
	
	public static void setDefaultVideoListViewMinute(int minute)//TODO.
	{
		VideoChannelPlayer.setDefaultMinuteSetting(minute);
	}
	
	public static void setBorderColorVideoChannelListView(Color c)
	{
		VideoChannelListView.setBorderColor(c);
	}
	
	public static void setHighlightForegroundBackgroundColorVideoChannelListView(Color cForeground, Color cBackground)
	{
		VideoChannelListView.setHighlightForegroundBackgroundColor(cForeground, cBackground);
	}
	
	public static void setForegroundBackgroundColorVideoChannelListView(Color cForeground, Color cBackground)
	{
		VideoChannelListView.setForegroundBackgroundColor(cForeground, cBackground);
	}
	
	public static void setButtonIconHeight(int height)
	{
		BUTTON_ICON_HEIGHT = height;
	}
	
	public static int getButtonIconHeight()
	{
		return BUTTON_ICON_HEIGHT;
	}
	
	public static void setFrameHightlightColor(Color c)
	{
		PicLabelMouseListener.setFrameHighlightColor(c);
	}
	
	public static void setFrameSelectionColor(Color c)
	{
		PicLabelMouseListener.setFrameSelectionColor(c);
	}
	
	public static void setSqlType(String sqlType)
	{
		LookupOrCreateYoutube.setSqlType(sqlType);
	}
	
	public static void setYoutubeApiKeyPath(FileSelection fs)
	{
		LookupOrCreateYoutube.setKeyPath(fs.getFullPath());
	}
	
	public static void setIsKiosk(boolean isKiosk)
	{
		LaunchUrlActionListener.setIsKiosk(isKiosk);
	}
	
	public static void setDeleteForegroundColor(Color c)
	{
		ColorTemplate.setDeleteForegroundColor(c);
	}
	public static void setDeleteBackgroundColor(Color c)
	{
		ColorTemplate.setDeleteBackgroundColor(c);
	}
	
	public static void setShiftSliderMaxSettingXY(Point p)
	{
		ShiftDialog.setShiftSliderMaxSettingXY(p);
	}

	public static void setJavaSwingFileChooser(boolean isSwingFileChooser)
	{
		SHOW_JAVA_SWING_FILE_CHOOSER = isSwingFileChooser;
		ImageMouseAdapter.setJavaSwingFileChooser(SHOW_JAVA_SWING_FILE_CHOOSER);
	}
	
	public static void setShowTitleOnPoster(boolean showTitle)
	{
		SHOW_TITLE_ON_POSTER = showTitle;
		ImageMouseAdapter.setShowTitleOnPoster(SHOW_TITLE_ON_POSTER);
	}
	
	public static void setRightClickPreview(boolean preview)
	{
		FrameMouseDragListener.setShowRightClickPreview(preview);
	}
	
	public static void setShowPreview(boolean showPreview)
	{
		SHOW_PREVIEW = showPreview;
		ImageMouseAdapter.setShowPreview(showPreview);
	}
	
	public String getDefaultImagePath()
	{
		return DEFAULT_IMG;
	}
	
	public void setMoviesIcon(FileSelection f)
	{
		MOVIE_IMAGE_FILE_LOCATION = new File(f.getFullPath());
	}
	public static Image getMoviesIcon()
	{
		if(moviesImageIcon == null)
		{
			moviesImageIcon = GraphicsUtil.getImageFromFile(MOVIE_IMAGE_FILE_LOCATION);
		}
		return moviesImageIcon;
	}
	
	public void setSingleClick(boolean singleClick)
	{
		for(String key : pathAndMouseAdapter.keySet())
		{
			MouseListener ml = pathAndMouseAdapter.get(key);
			if(ml instanceof ImageMouseAdapter)
			{
				((ImageMouseAdapter) ml).setSingleClick(singleClick);
			}
		}
	}
	
	@Override
	public void setScaledDefaultPic(Dimension scaledDefaultPicDimension) 
	{
		SCALED_DEFAULT_PIC = scaledDefaultPicDimension;
	}

	@Override
	public void setDefaultPicSize(Dimension defaultPicDimension) 
	{
		DIM_DEFAULT_PIC = defaultPicDimension;
	}

	@Override
	public void setDefaultImageXmlPath(FileSelection fs)
	{
		DEFAULT_IMG = fs.getRelativePath();
	}
	
	public void setScaledWidth(int width)
	{
		SCALED_WIDTH = width;
	}
	
	@Override
	public Dimension getDefaultPicSize() 
	{
		return DIM_DEFAULT_PIC;
	}
	
	@Override
	public Dimension getScaledDefaultPic() 
	{
		return SCALED_DEFAULT_PIC;
	}

	@Override
	public int getScaledWidth() 
	{
		return SCALED_WIDTH;
	}
	
	@Override
	public int getScaledWidthPreview() 
	{
		return SCALED_WIDTH_PREVIEW;
	}
	
	private void performLoadingNotify(int count, int total)
	{
		for(ButtonArrayLoadingNotification baln : loadingNofications)
		{
			baln.updateCount(count, total);
		}
	}
	
	public void setScaledWidthPreview(int width) 
	{
		SCALED_WIDTH_PREVIEW = width;
	}
	
	public void setSkipImageLoading(boolean skip)
	{
		KeepSelection.skip = skip;
	}
	
	public VideoBookMarksDialog getVideoBookMarksDialog()
	{
		return vbmd;
	}
	
	public final ActionListener highlightActionListener = new ActionListener() 
	{
		@Override
		public void actionPerformed(ActionEvent e) 
		{
			if(highlightButton != null)//return and set new selected 
			{
				setHighlightForegroundAndBackground(false);
			}
			
			JButtonLengthLimited source = (JButtonLengthLimited) e.getSource();
			highlightButton = (JButton) source.getHighlightButton();
			LoggingMessages.printOut(highlightButton +" jbutton selected highlightbutton");
			
			setHighlightForegroundAndBackground(true);
		}
	};
	
	public final ActionListener highlightLabelActionListener = new ActionListener() 
	{
		@Override
		public void actionPerformed(ActionEvent e) 
		{
			if(e.getSource() instanceof JButtonLengthLimited)//TODO
			{
				JButtonLengthLimited ab = (JButtonLengthLimited) e.getSource();
				PicLabelMouseListener.highLightLabel(ab, e.getID() == (ActionEvent.ACTION_PERFORMED));
			}
		}
	};
	
	public void setExpandedArrangementFileRelativeLocation(DirectorySelection directorySelection)
	{
		keepsFileLocation = directorySelection;
	}
	
	public static ExtendedStringCollection getExtendedStringCollection(Component c)
	{
		Component tmp = c;
		while(tmp.getParent() != null)
		{
			if(tmp.getParent() instanceof ExtendedStringCollection)
			{
				return (ExtendedStringCollection) tmp.getParent();
			}
			tmp = tmp.getParent();
		}
		return null;
	}
	
	public void setHighlight(boolean isHighlight)
	{
		this.isHighlight = isHighlight;
	}
	
	public void setHighlightForegroundColor(Color c)
	{
		highlightForegroundAndBackgroundColor[0] = c;
	}
	
	public void setHighlightBackgroundColor(Color c)
	{
		highlightForegroundAndBackgroundColor[1] = c;
	}
	
	public void addHighlightButtonActionListener(JButton but)
	{
		if(isHighlight)
		{
			but.addActionListener(highlightActionListener);
		}
	}
	
	private void clearJButtons()
	{
		this.removeAll();
	}
	
	private void rebuildButtons()
	{
		clearJButtons();
		for(AbstractButton ab : collectionJButtons.get(SwappableCollection.indexPaths.get(
				NavigationButtonActionListener.getCurPosition())))
		{
			if(ab.isVisible())
			{
				this.add(ab);
			}
		}
		JFrame f = WidgetBuildController.getInstance().getFrame();
		f.paintComponents(f.getGraphics());
	}
	
	@Override
	public void addActionListener(ActionListener actionListener) 
	{
		int indexPos = NavigationButtonActionListener.getCurPosition();
		this.actionListener = actionListener;
		if(collectionJButtons.size()-1 >= indexPos)
		{
			addActionListeners(collectionJButtons.get(SwappableCollection.indexPaths.get(indexPos)));
		}
	}
	
	private void addActionListeners(ArrayList<JButtonLengthLimited> jButtons)
	{
		if(!jButtons.isEmpty())
		{
			for(JButtonLengthLimited button : jButtons)
			{
				addActionListeners(button);
			}
		}
	}
	private void addActionListeners(JButtonLengthLimited jButton)
	{
		if(this.actionListener != null)
		{
			jButton.addActionListener(actionListener);
		}
		jButton.addMouseListener(new MiddleClickLaunchUrlActionListener(jButton));//TODO.
		jButton.addActionListener(highlightLabelActionListener);
		addHighlightButtonActionListener(jButton);
	}
	
	public void setArrayForeground(Color c)
	{
		setArrayColor(c, 0);
	}
	
	public void setArrayBackground(Color c)
	{
		setArrayColor(c, 1);
	}
	
	public void setArrayForegroundAndBackground(Color cF, Color cB)
	{
		setArrayColor(new Color [] {cF, cB}, new int [] {0,1});
	}
	
	private void setArrayColor(Color c, int backgroundOrForeground )
	{
		setArrayColor(new Color [] {c}, new int [] {backgroundOrForeground});
	}
	
	private void setArrayColor(Color [] c, int [] backgroundOrForeground )
	{
		for(int i = 0; i < backgroundOrForeground.length; i++)
		{
			foregroundAndBackgroundColor[backgroundOrForeground[i]] = c[i];
		}
		
		for(List<JButtonLengthLimited> buts : collectionJButtons.values())
		{
			for(Component but : buts)
			{
				for(int bof : backgroundOrForeground)
				{
					if(bof == 1) but.setForeground(foregroundAndBackgroundColor[bof]);
					else but.setBackground(foregroundAndBackgroundColor[bof]);
				}
			}
		}
	}
	
	private void setHighlightForegroundAndBackground(boolean highlight)
	{
		if(highlightButton == null)
			return;
		
		Color [] color = highlight ? highlightForegroundAndBackgroundColor : foregroundAndBackgroundColor;
		highlightButton.setForeground(color[0]);
		highlightButton.setBackground(color[1]);
	}
	
	@Override
	public boolean isHighlightButton(AbstractButton ab)//TODO.?
	{
		if(highlightButton == null || ab == null)
			return false;
		
		if(highlightButton instanceof JButtonLengthLimited)
		{
			if(ab instanceof JButtonLengthLimited)
			{
				if(((JButtonLengthLimited) highlightButton).getFullLengthText().equals(
						((JButtonLengthLimited) ab).getFullLengthText())) 
				{
					return true; 
				}
			}
		}
		else
		{
			if(highlightButton.getText().equals(ab.getText()))
			{
				return true;
			}
		}
		return false;
	}
	
	@Override
	public void addJButtons(String path, List<String> listOf, int index)
	{
		addJButtons(path, listOf, index, -1);
	}
	public void addJButtons(String path, List<String> listOf, int index, int indexPlace)
	{
		LoggingMessages.printOut("load buttons." + listOf.size() + " " + index);
		ArrayList<JButtonLengthLimited> jbuts = new ArrayList<JButtonLengthLimited>();
		
		clearJButtons();
		
		if(!SwappableCollection.indexPaths.contains(path))
		{
//			if(buttonImageReader == null)
//			{
//				buttonImageReader = new ImageReader(this, true);
//			}
			collectionJButtons.put(path, jbuts);
//			int fileCount = listOf.size(),
//				count = 1;
			for(Component comp : FileListOptionGenerator.buildComponents(path, listOf, JButtonLengthLimited.class))
			{
//				performLoadingNotify(count++, fileCount);
				
				JButtonLengthLimited jbl = (JButtonLengthLimited)comp;
				addJButton(jbl, path);
				
//				DirectorySelection ds = new DirectorySelection(path);
//				File f = new File(ds.getFullPath() + "/images/" + jbl.getFullLengthText() + ".png");
//				LoggingMessages.printOut(f.toString());
//				ImageIcon icon = buttonImageReader.getImageIcon(f);
//				if(icon != null)
//				{
//					jbl.setIcon(icon);
//				}
			}
			Collections.sort(jbuts, new JButtonLengthLimited());
			if(indexPlace == -1)
			{
				SwappableCollection.indexPaths.add(path);
			}
			else
			{
				SwappableCollection.indexPaths.add(indexPlace, path);
			}
		}
		else
		{
			rebuildButtons();
		}
		
		ExtendedStringCollection esc = getExtendedStringCollection(this);
		if(esc != null)	esc.setPathSelected(path);
		
		JFrame f = WidgetBuildController.getInstance().getFrame();
		f.paintComponents(f.getGraphics());
	}
	public void addJButton(JButtonLengthLimited jbl, String path)
	{
		ArrayList<JButtonLengthLimited> jbuts = collectionJButtons.get(path);
		
		if(characterLimit != 0)
		{
			jbl.setCharacterLimit(characterLimit);
		}
		filterText(jbl);
		jbl.setForeground(foregroundAndBackgroundColor[0]);
		jbl.setBackground(foregroundAndBackgroundColor[1]);
		jbuts.add(jbl);
		addActionListeners(jbl);
		this.add(jbl);
		
		collectionJButtons.put(path, jbuts);
	}
	
	public void removeJButton(JButtonLengthLimited jbl, String path)
	{
		ArrayList<JButtonLengthLimited> jbuts = collectionJButtons.get(path);
		jbuts.remove(jbl);
	}
	
	public void refreshJButtons(String path, List<String> listOf, int index, int indexPl)
	{
		AbstractButton ab = LaunchUrlActionListener.getLastButtonOrigin();
		String 
			text = (ab != null) ? ab.getText() : "",
			highlightText = (highlightButton != null) ? highlightButton.getText() : "";
		
		collectionJButtons.get(path).clear();
		addJButtons(path, listOf, index, indexPl);
		rebuildButtons();
		refreshAllMouseListeners();
		
		
		ArrayList<JButtonLengthLimited> jblls = null;
		//move state over to new buttons.
		if(!text.isBlank())
		{
			jblls = findButtonFromUrl(text);
			if(!jblls.isEmpty())
			{
				LaunchUrlActionListener.setLastButtonOrigin(jblls.get(0));//TODO? just first.
			}
		}
		if(!highlightText.isBlank())
		{
			jblls = findButtonFromUrl(highlightText);
			if(!jblls.isEmpty())
			{
				highlightButton = jblls.get(0);
			}
		}
		urlSelect(LaunchUrlActionListener.getLastButtonOrigin());
	}
	
	public void filterText(JButtonLengthLimited jbl)
	{
		String txt = jbl.getFullLengthText();
		for(String s : stripFilter)
		{
			txt = txt.replace(s, "");
		}
		jbl.setText(txt);
	}
	
	private ArrayList<JButtonLengthLimited> findButtonFromUrl(String url)
	{
		if(url == null)
			return null;
		
		ArrayList<JButtonLengthLimited> matches = new ArrayList<JButtonLengthLimited>();
		
		for(String key : collectionJButtons.keySet())
		{
			for(JButtonLengthLimited jbll : collectionJButtons.get(key))
			{
				if(jbll.getName().equals(url))
				{
					matches.add(jbll);
				}
			}
		}
		return matches;
	}

	@Override
	public void urlSelect(AbstractButton newButton) 
	{
		if(newButton != null)
		{
			AbstractButton hlButton = newButton; 
			ArrayList<JButtonLengthLimited> matches = findButtonFromUrl(hlButton.getName());//TODO
			if(matches.isEmpty())
			{
				if(hlButton instanceof LaunchUrlButton)
				{
					matches = findButtonFromUrl(((LaunchUrlButton) hlButton).getHighlightButton().getName());
				}
			}
			
			if(matches != null && !matches.isEmpty())
			{
				setHighlightForegroundAndBackground(false);
				highlightButton = matches.get(0);//TODO. multi match
				setHighlightForegroundAndBackground(true);
			}
			else
			{
				setHighlightForegroundAndBackground(false);
				highlightButton = null;
			}
		}
		else
		{
			setHighlightForegroundAndBackground(false);
			highlightButton = null;
		}
		this.repaint();
		this.validate();
	}

	@Override
	public void addStripFilter(String filter) 
	{
		stripFilter.add(filter);
	}
	
	@Override
	public void setCharacterLimit(int characterLimit)
	{
		this.characterLimit = characterLimit;
	}

	
	@Override
	public void performSave() 
	{
		performCancelAll();
		int indexPos = NavigationButtonActionListener.getCurPosition();
		for(MouseListener ml : collectionJButtons.get(SwappableCollection.indexPaths.get(indexPos)).get(0).getMouseListeners())
		{
			if(ml instanceof ImageMouseAdapter)
			{
				((ImageMouseAdapter) ml).writeSave();
				return;
			}
		}
	}
	
	private void performCancelAll()
	{
		if(vbmd != null)
		{
			vbmd.performSelect(false);
		}
		int indexPos = NavigationButtonActionListener.getCurPosition();
		for(MouseListener ml : collectionJButtons.get(SwappableCollection.indexPaths.get(indexPos)).get(0).getMouseListeners())
		{
			if(ml instanceof ImageMouseAdapter)
			{
				((ImageMouseAdapter) ml).closeSaveDialog();
				return;
			}
		}
	}
	
	public void performOpenAltFont()
	{
		performPropertiesOpen(true);
	}
	
	@Override
	public void performOpen()
	{
		performPropertiesOpen(false);
	}
	
	private void performPropertiesOpen(boolean altText)
	{
		if(!SHOW_JAVA_SWING_FILE_CHOOSER)
		{
			performCancelAll();
			vbmd = new VideoBookMarksDialog(keepsFileLocation, this, WidgetBuildController.getInstance().getFrame(), false, altText);
		}
		else
		{
			HashMap<String, String> props = null;
			
			JFileChooser jfc = new JFileChooser();
			File f = new File(keepsFileLocation.getFullPath());
			jfc.setFileFilter(new FileNameExtensionFilter(PROPERTIES_FILE_OPEN_TITLE, PROPERTIES_FILE_OPEN_FILTER));
			jfc.setSelectedFile(f);
			
			int choice = jfc.showOpenDialog(this);
			File chosenFile = jfc.getSelectedFile();
			if(chosenFile != null && choice == JFileChooser.APPROVE_OPTION)
			{
				props = PathUtility.readProperties(chosenFile.getAbsolutePath(), PROPERTIES_FILE_DELIMITER);
				openKeeps(props);
			}
		}
	}
	
	public boolean isVideoBookmarksOpen()
	{
		return (vbmd != null && vbmd.isVisible());
	}
	
	public void focusButtonArray()
	{
		JFrame f = ((JFrame) this.getTopLevelAncestor());
		f.setFocusableWindowState(true);
		f.setExtendedState(Frame.NORMAL);
		if(vbmd != null && vbmd.isVisible())
		{
			vbmd.toFront();
			vbmd.requestFocus();
			vbmd.fileListFocus();
		}
	}
	public void toggleFocusButtonArray()
	{
		JFrame f = ((JFrame) this.getTopLevelAncestor());
		int state = f.getExtendedState();
		f.setExtendedState( (state == Frame.NORMAL)
				?Frame.ICONIFIED
				:Frame.NORMAL
		);
		
		if(vbmd != null && vbmd.isVisible())
		{
			vbmd.toFront();
			vbmd.requestFocus();
			vbmd.fileListFocus();
		}
	}
	
	@Override
	public void openKeeps(HashMap<String, String> props)
	{
		if(props == null)
			return;
		
		for(String s : collectionJButtons.keySet())//search entire collection. issue with duplicates when link is in more than one folder
		{
			if(collectionJButtons.get(s).isEmpty())
			{
				continue;
			}
			for(MouseListener ml : collectionJButtons.get(s).get(0).getMouseListeners())
			{
				if(ml instanceof ImageMouseAdapter)
				{
					for(String key : props.keySet())
					{
						String [] k = key.split(PROPERTIES_FILE_ARG_DELIMITER);
						for(Component b : collectionJButtons.get(s))
						{
							if(((JButtonLengthLimited) b).getFullLengthText().equals(k[0]))//TODO
							{
								for(MouseListener al : b.getMouseListeners())
								{
									if(al instanceof ImageMouseAdapter)
									{
										((ImageMouseAdapter) al).setupKeepFrame(b, Integer.parseInt(k[1]), Integer.parseInt(k[2]));
									}
								}
							}
						}
					}
				}
			}
		}
	}
	
	public ArrayList<KeepSelection> getKeepSelection()
	{
		return ((ImageMouseAdapter)getAMouseListener()).getKeeps();
	}

	@Override
	public List<String> getSelectionValues() 
	{
		@SuppressWarnings("unchecked")
		List<KeepSelection> cloned = (List<KeepSelection>) getKeepSelection().clone();
		Collections.sort(cloned, new KeepSelection());
		return KeepSelection.getTextOnlyConversion(cloned);
	}

	
	public ImageMouseAdapter getAMouseListener() 
	{
		int indexPos = NavigationButtonActionListener.getCurPosition();
		for(MouseListener ml : collectionJButtons.get(SwappableCollection.indexPaths.get(indexPos)).get(0).getMouseListeners())
		{
			if(ml instanceof ImageMouseAdapter)
			{
				return (ImageMouseAdapter) ml;
			}
		}
		return null;//shouldn't.
	}

	@Override
	public void selectionChosen(List<String> chosenSelection) 
	{
		if(chosenSelection == null)
			return;
		
		//Change to array to avoid concurrent issue
		for(KeepSelection ks : getKeepSelection().toArray(new KeepSelection[getKeepSelection().size()]))
		{
			if(chosenSelection.contains(ks.getText()))
			{
				ks.getFrame().dispatchEvent(new WindowEvent(ks.getFrame(), WindowEvent.WINDOW_CLOSING));
			}
		}
	}

	@Override
	public Object getCloseListener() 
	{
		return this;
	}

	@Override
	public void closeAll() 
	{
		for(KeepSelection ks : getKeepSelection().toArray(new KeepSelection[] {}))
		{
			ks.getFrame().dispatchEvent(new WindowEvent(ks.getFrame(), WindowEvent.WINDOW_CLOSING));
		}
	}

	@Override
	public void postExecute() //perform mouse listener adapter add as post processing TODO include in xml.
	{
		JFrame f = WidgetBuildController.getInstance().getFrame();
		refreshAllMouseListeners();
		f.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				closeAll();
			}
		});
		addDragAndDropListener(this);
		RegisterArrayActionListener.addListener(this);
		HttpRequestProcessor hrp = new HttpRequestProcessor(this, ProcessType.parent);
		hrp.listenHttp();
		
		if(loadingFrame != null)
		{
			loadingFrame.dispose();
		}
		
		urlSelect(LaunchUrlActionListener.getLastButtonOrigin());
		
	}

	private void addDragAndDropListener(Component target)
	{
		linkDropListener = new LinkDragAndDropListener(this, pageParserCollection);
		new DropTarget(target, linkDropListener);
	}
	
	private void refreshAllMouseListeners()
	{
		if(pathAndMouseAdapter == null || pathAndMouseAdapter.isEmpty())
		{
			return;
		}
		for(String key : collectionJButtons.keySet())
		{
			LoggingMessages.printOut(key + " " + pathAndMouseAdapter.size() + " " + collectionJButtons.get(key).size());
			ImageMouseAdapter ima = (ImageMouseAdapter) pathAndMouseAdapter.get(key);
			ima.setupKeepsSelection(collectionJButtons.get(key));
			outer:
			for(Component c : collectionJButtons.get(key))
			{
				
				for(MouseListener ml : c.getMouseListeners())//TODO patch fix...need to get away from static
				{
					if(ml instanceof ImageMouseAdapter)
					{
						c.removeMouseListener(ml);
						c.addMouseListener(ima);
						continue outer;
					}
				}
				c.addMouseListener(ima);
			}
		}
	}
	
	@Override
	public void setPathAndMouseListenerAdapter(HashMap<String, MouseListener> pathAndMouseAdapter) 
	{
		this.pathAndMouseAdapter = pathAndMouseAdapter;
	}

	@Override
	public void adjustVisibility(String searchPattern)
	{
		for(String key : collectionJButtons.keySet())
		{
			for(AbstractButton ab : collectionJButtons.get(key))
			{
				ab.setVisible(ab.getText().toLowerCase().contains(searchPattern.toLowerCase()));//case insensitive
			}
		}
		rebuildButtons();
	}

	@Override
	public void performMinimize() 
	{
		for(KeepSelection ks : getKeepSelection().toArray(new KeepSelection[] {}))
		{
			LoggingMessages.printOut(ks.getFrame().getExtendedState() + "");
			ks.getFrame().setExtendedState(Frame.ICONIFIED);
		}
	}

	@Override
	public void performRestore() 
	{
		LoggingMessages.printOut(FrameMouseDragListener.getVideoChannelPlayers().size()+" ");
		
		if(getKeepSelection().size() > 0)
		{		
			for(KeepSelection ks : getKeepSelection())
			{
				ks.getFrame().setExtendedState(JFrame.NORMAL);
				ks.getFrame().toFront();
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void buildLoadingFrame() 
	{
		loadingFrame = new JFrame();//TODO.
		loadingFrame.setResizable(false);
		loadingFrame.setLocation(WidgetBuildController.getInstance().getFrame().getLocation());
		loadingFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		loadingFrame.setVisible(true);
		
		if(SwappableCollection.IS_LOADING_GRAPHIC)
		{
			loadingFrame.setMinimumSize(SwappableCollection.LOADING_DIMENSION);
			ShapeImportExport sie = new ShapeImportExport();
			ShapeDrawingCollection sdc = new ShapeDrawingCollection();
			LoadingSpin spin = new LoadingSpin(SwappableCollection.LOADING_BACKGROUND, SwappableCollection.LOADING_FOREGROUND);
			ArrayList<ShapeElement> shapes = (ArrayList<ShapeElement>) sie.openXml(
					new File(SwappableCollection.LOADING_GRAPHIC.getRelativePath())
			);
			sdc.addShapeImports(shapes, spin);
			spin.addShapeDrawingCollection(sdc);
			spin.postExecute();
			this.addButtonArrayLoadingSubscriber(spin);
			loadingFrame.add(spin);
		}
		else
		{
			loadingFrame.setMinimumSize(SwappableCollection.LOADING_DIMENSION_NO_GRAPHIC);
			LoadingLabel label = new LoadingLabel();
			this.addButtonArrayLoadingSubscriber(label);
			loadingFrame.add(label);
		}
	}

	@Override
	public void openShiftFramesDialog() 
	{
		if(shiftDialog == null || !shiftDialog.isVisible())
		{
			shiftDialog = new ShiftDialog(this, getKeepSelection());
		}
	}

	@Override
	public void saveKeeps(File saveFile, String [] [] props) 
	{
		if(saveFile == null)
			return;
		
		int indexPos = NavigationButtonActionListener.getCurPosition();
		for(MouseListener ml : collectionJButtons.get(SwappableCollection.indexPaths.get(indexPos)).get(0).getMouseListeners())
		{
			if(ml instanceof ImageMouseAdapter)
			{
				ImageMouseAdapter iml = ((ImageMouseAdapter) ml);
				iml.setSaveFile(saveFile.getAbsolutePath());
				iml.getSaveSelections();
				break;
			}
		}
	}

	@Override
	public void linkTitleAndImageUrlNotification(String [] linkTitleAndImageUrl) 
	{
		int indexPos = NavigationButtonActionListener.getCurPosition();
		String path = SwappableCollection.indexPaths.get(indexPos);
		String channelName = linkTitleAndImageUrl[1];
		
		if(channelName.isBlank())
			return;
		
		JButtonLengthLimited jbl = (JButtonLengthLimited) FileListOptionGenerator.buildComponent(
				path, channelName, linkTitleAndImageUrl[0], JButtonLengthLimited.class);
		filterText(jbl);
		if(collectionJButtons.get(path).contains(jbl))
		{
			return;
		}
		addJButton(jbl, path);
		Collections.sort(collectionJButtons.get(path), new JButtonLengthLimited());
		rebuildButtons();
		DirectorySelection ds = new DirectorySelection(path);
		
		String 
			contents = "[InternetShortcut]" + "\n" + "URL=" + linkTitleAndImageUrl[0],
			urlFilename = channelName + ".url",
			pngFilename = channelName + ".png",
			imgUrl = linkTitleAndImageUrl[2],
			savePathUrl = ds.getPathLinux(),
			savePathImg = ds.getPathLinux() + "/images";
		
		PathUtility.imageDownloadAndSave(imgUrl, savePathImg + "/" + pngFilename, "png");
		PathUtility.writeStringToFile(new File(savePathUrl + "/" + urlFilename), contents);
		refreshAllMouseListeners();
		if(abce != null && abce.isVisible())
		{
			performEditCollection();//TODO?
		}
	}

	@Override
	public void addPageParserCollection(PageParserCollection pageParserCollection) 
	{
		this.pageParserCollection = pageParserCollection;
	}

	@Override
	public void updateButtonArrayCollection(String path, ArrayList<String> addUrls, ArrayList<?> remove) 
	{
		if(addUrls != null)
		{
			for(String url : addUrls)
			{
				linkDropListener.processUrl(url);
			}
		}
		if(remove != null)
		{
			for(Object ab : remove)
			{
				if(ab instanceof JButtonLengthLimited)//TODO
				{
					//remove.
					JButtonLengthLimited jbl = (JButtonLengthLimited) ab;
					String filename = jbl.getFullLengthText() + ".url";//TODO.
					PathUtility.deleteIfExits(path + "/" + filename);
					removeJButton(jbl, path);
				}
			}
		}
		Collections.sort(collectionJButtons.get(path), new JButtonLengthLimited());
		rebuildButtons();
	}

	@Override
	public void performEditCollection() 
	{
		int indexPos = NavigationButtonActionListener.getCurPosition();
		String path = SwappableCollection.indexPaths.get(indexPos);
		ArrayList <JButtonLengthLimited> currentCollection = collectionJButtons.get(path);
		if(abce != null)
		{
			abce.dispose();
		}
		String titlePath = PathUtility.filterPathToFilename(path);
		abce = new CollectionEditor(path,
				currentCollection, this, EDIT_COLLECTION_DIALOG_TITLE.replace("<arg0>", titlePath), EDIT_COLLECTION_ADD_TEXT);
		
		GraphicsUtil.rightEdgeTopWindow(WidgetBuildController.getInstance().getFrame(), abce);
	}
	
	@Override
	public void addArrayActionListener() 
	{
		LaunchUrlActionListener.addArrayActionListener(this);
	}

	@Override
	public void removeArrayActionListener() 
	{
		LaunchUrlActionListener.removeArrayActionListener(this);
	}

	@Override
	public void addButtonArrayLoadingSubscriber(ButtonArrayLoadingNotification baln) 
	{
		loadingNofications.add(baln);
	}

}
