package ObjectTypeConversionEditors;

import java.awt.Component;

import javax.swing.JComboBox;

import ObjectTypeConversion.LocationRelative;
import Params.ParameterEditor;
import Properties.LoggingMessages;

public class LocationRelativeEditor extends JComboBox<LocationRelative> implements ParameterEditor
{

	private static final long serialVersionUID = 1L;

	public LocationRelativeEditor()
	{
		for(LocationRelative lr : LocationRelative.values())
		{
			this.addItem(lr);
		}
	}
	
	@Override
	public void destroy() {
		// TODO Auto-generated method stub
	}

	@Override
	public Component getComponentEditor() 
	{
		return this;
	}

	@Override
	public void setComponentValue(Object value) 
	{
		LoggingMessages.printOut(value+"");
		LocationRelative lr = (LocationRelative) value;
		this.setSelectedItem(lr);
		if(this.getSelectedItem() == null)
		{
			this.addItem(lr);
			this.setSelectedItem(lr);
		}
	}

	@Override
	public String[] getComponentValue() 
	{
		return this.getSelectedItem() == null
				? new String [] {""}
				: new String [] {((LocationRelative)this.getSelectedItem()).toString()};
	}

	@Override
	public Object getComponentValueObj() 
	{
		return this.getSelectedItem();
	}

	@Override
	public String getComponentXMLOutput() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getParameterDefintionString() 
	{
		return LocationRelative.class.getName();
	}

}
