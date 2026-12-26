package WidgetExtensions;

import javax.swing.AbstractButton;

import ActionListenersImpl.OpenVideoChannelsUpdaterActionListener;
import ObjectTypeConversion.FileSelection;
import ObjectTypeConversion.NameId;
import WidgetComponents.JButtonArray;
import WidgetExtensionDefs.ExtendedAttributeParam;
import WidgetUtility.WidgetBuildController;
import WidgetUtility.WidgetCreatorProperty;

public class ExtendedOpenVideoChannelsUpdater implements ExtendedAttributeParam
{
	public void applyMethod(NameId nameId, FileSelection fs, WidgetCreatorProperty widgetProperties)
	{
		JButtonArray ba = (JButtonArray) WidgetBuildController.getInstance().findRefByName(nameId.getNameId()).getInstance();
		
		AbstractButton ab = (AbstractButton) widgetProperties.getInstance();
		OpenVideoChannelsUpdaterActionListener oval = new OpenVideoChannelsUpdaterActionListener(ba, fs);
		ab.addActionListener(oval);
	}
}
