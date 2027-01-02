package WidgetUtility;

import java.util.ArrayList;

import ActionListenersImpl.LaunchUrlActionListener;
import Graphics2D.ColorTemplate;
import HttpDatabaseRequest.HttpJoystickFuctionRequest;
import HttpDatabaseRequest.HttpRequestProcessor;
import MouseListenersImpl.FrameMouseDragListener;
import MouseListenersImpl.ImageMouseAdapter;
import MouseListenersImpl.LookupOrCreateYoutube;
import MouseListenersImpl.MouseDragScrollListener;
import MouseListenersImpl.PicLabelMouseListener;
import Params.KeepSelection;
import WidgetComponentDialogs.ShiftDialog;
import WidgetComponents.OpenVideoChannelsUpdater;
import WidgetComponents.VideoChannelListView;
import WidgetComponents.VideoChannelListViewJoy;

/*
 * use edit collection dialog w/tree to include classes.
 */
public class ClassSettingsReader 
{
	public static final ArrayList<Class<?>> 
		COMPONENT_CLASSES = new ArrayList<Class<?>>();
	static {
		COMPONENT_CLASSES.add(FrameMouseDragListener.class);
		COMPONENT_CLASSES.add(HttpRequestProcessor.class);
		COMPONENT_CLASSES.add(HttpJoystickFuctionRequest.class);
		COMPONENT_CLASSES.add(LaunchUrlActionListener.class);
		COMPONENT_CLASSES.add(MouseDragScrollListener.class);
		COMPONENT_CLASSES.add(OpenVideoChannelsUpdater.class);
		COMPONENT_CLASSES.add(VideoChannelListViewJoy.class);
		COMPONENT_CLASSES.add(VideoChannelListView.class);
		COMPONENT_CLASSES.add(KeepSelection.class);
		COMPONENT_CLASSES.add(PicLabelMouseListener.class);
		COMPONENT_CLASSES.add(LookupOrCreateYoutube.class);
		COMPONENT_CLASSES.add(ColorTemplate.class);
		COMPONENT_CLASSES.add(ShiftDialog.class);
		COMPONENT_CLASSES.add(ImageMouseAdapter.class);
	}
	
	public ClassSettingsReader()
	{
		
	}
}
