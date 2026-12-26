package ObjectTypeConversion;

import java.awt.Container;

import Graphics2D.GraphicsUtil;
import Properties.LoggingMessages;

public enum LocationRelative 
{
	centerWindow(),
	centerHeightOnlyWindow(),
	centerReferenceOnlyWindow(),
	centerOnScreen(),
	rightEdgeTopWindow(),
	rightEdgeCenterWindow();
	
	private static String [] 
		vals = new String [values().length];
	static 
	{
		int count = 0;
		for(LocationRelative lr : values())
		{
			vals[count++] = lr.name();
		}
	}
	
	public static String [] getValues()
	{
		return vals;
	}
	
	public static LocationRelative getLocationRelative(String arg)
	{
		for(LocationRelative lr : values())
		{
			if(lr.name().equals(arg))
			{
				return lr;
			}
		}
		return null;
	}
	
	@Override
	public String toString()
	{
		return this.name();
	}
	
	public void setLocation(Container ref, Container comp)
	{
		switch(this)
		{
		case centerWindow:
			GraphicsUtil.centerWindow(ref, comp);
			break;
		case centerHeightOnlyWindow:
			GraphicsUtil.centerHeightOnlyWindow(ref, comp);
			break;
		case centerOnScreen:
			GraphicsUtil.centerOnScreen(comp);
			break;
		case centerReferenceOnlyWindow:
			GraphicsUtil.centerReferenceOnlyWindow(ref, comp);
			break;
		case rightEdgeCenterWindow:
			GraphicsUtil.rightEdgeCenterWindow(ref, comp);
			break;
		case rightEdgeTopWindow:
			GraphicsUtil.rightEdgeTopWindow(ref, comp);
			break;
		default:
			break;
		}
	}
	
	public static void main(String [] args)
	{
		LoggingMessages.printOut(LocationRelative.getValues());
		LoggingMessages.printOut(LocationRelative.class.getName());
	}
	
}
