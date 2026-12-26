package ObjectTypeConversion;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Point;

public class ContainerLocationAndDimensionToString extends Container 
{
	private static final long serialVersionUID = 1L;
	
	private static final String
		ARG_DELIMIT = ",";
	private Point
		locOnScreen;
	private Dimension
		size; 
	
	public ContainerLocationAndDimensionToString(Container c)
	{
		locOnScreen = c.getLocationOnScreen();
		size = c.getSize();
	}
	
	@Override
	public Point getLocationOnScreen()
	{
		return locOnScreen;
	}
	
	@Override
	public int getWidth()
	{
		return size.width;
	}
	
	@Override
	public int getHeight()
	{
		return size.height;
	}
	
	@Override
	public String toString()
	{
		return locOnScreen.x + ARG_DELIMIT + 
				locOnScreen.y + ARG_DELIMIT + 
				size.width + ARG_DELIMIT + 
				size.height;
	}
	
	public ContainerLocationAndDimensionToString(String str)
	{
		String [] args = str.split(ARG_DELIMIT);
		locOnScreen = ( new Point( Integer.parseInt(args[0]), Integer.parseInt(args[1]) ) );
		size = ( new Dimension( Integer.parseInt(args[2]), Integer.parseInt(args[3]) ) );
	}

}
